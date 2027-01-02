package dev.aslamhossin.samples.mlkitspeech

import com.google.mlkit.genai.common.DownloadStatus
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.common.GenAiException
import com.google.mlkit.genai.common.audio.AudioSource
import com.google.mlkit.genai.speechrecognition.SpeechRecognition
import com.google.mlkit.genai.speechrecognition.SpeechRecognizer
import com.google.mlkit.genai.speechrecognition.SpeechRecognizerOptions
import com.google.mlkit.genai.speechrecognition.SpeechRecognizerResponse
import com.google.mlkit.genai.speechrecognition.speechRecognizerOptions
import com.google.mlkit.genai.speechrecognition.speechRecognizerRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.Closeable
import java.util.Locale
import java.util.concurrent.Executor

sealed interface TranscriptEvent {
    data class DownloadPercent(val downloadedBytes: Long, val totalBytes: Long) : TranscriptEvent
    data class Partial(val text: String) : TranscriptEvent
    data class Final(
        val text: String,
        val words: List<SpeechRecognizerResponse.WordTiming>,
    ) : TranscriptEvent
    data class AudioLevel(val level: Int) : TranscriptEvent
    data object Completed : TranscriptEvent
    data class Failed(val error: GenAiException) : TranscriptEvent
    data object Unavailable : TranscriptEvent
}

/**
 * Manages the full ML Kit genai-speech-recognition:1.0.0-beta1 lifecycle:
 * checkStatus() -> download() -> warmup() -> startRecognition() -> close().
 */
class OnDeviceTranscriber(
    locale: Locale = Locale.US,
    preferredMode: Int = SpeechRecognizerOptions.Mode.MODE_BASIC,
    executor: Executor? = null,
) : Closeable {

    private val recognizer: SpeechRecognizer = SpeechRecognition.getClient(
        speechRecognizerOptions {
            this.locale = locale
            this.preferredMode = preferredMode
            if (executor != null) {
                this.executor = executor
            }
        },
    )

    suspend fun ensureReady(
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit = { _, _ -> },
    ): Boolean {
        return when (recognizer.checkStatus()) {
            FeatureStatus.AVAILABLE -> {
                recognizer.warmup()
                true
            }
            FeatureStatus.DOWNLOADABLE, FeatureStatus.DOWNLOADING -> {
                var totalBytes = 0L
                var completed = false
                recognizer.download().collect { status ->
                    when (status) {
                        is DownloadStatus.DownloadStarted -> totalBytes = status.bytesToDownload
                        is DownloadStatus.DownloadProgress ->
                            // Note: totalBytes stays 0L if attached mid-transfer under DOWNLOADING.
                            if (totalBytes > 0L) {
                                onProgress(status.totalBytesDownloaded, totalBytes)
                            } else {
                                onProgress(status.totalBytesDownloaded, -1L)
                            }
                        DownloadStatus.DownloadCompleted -> completed = true
                        is DownloadStatus.DownloadFailed -> throw status.e
                    }
                }
                if (completed) recognizer.warmup()
                completed
            }
            else -> false
        }
    }

    fun transcribe(
        audioSource: AudioSource,
        enableWordTiming: Boolean = true,
    ): Flow<TranscriptEvent> {
        // SDK throws IllegalArgumentException if enableWordTiming=true with ONE_SHOT (incl. fromFile/fromUri).
        val allowWordTiming = enableWordTiming && audioSource.mode == AudioSource.Mode.STREAMING
        val request = speechRecognizerRequest {
            this.audioSource = audioSource
            recognitionOptions {
                this.enableWordTiming = allowWordTiming
            }
        }
        return recognizer.startRecognition(request).map { response ->
            when (response) {
                is SpeechRecognizerResponse.PartialTextResponse ->
                    TranscriptEvent.Partial(response.text)
                is SpeechRecognizerResponse.FinalTextResponse ->
                    TranscriptEvent.Final(response.text, response.wordTimings)
                is SpeechRecognizerResponse.AudioLevelResponse ->
                    TranscriptEvent.AudioLevel(response.audioLevel)
                SpeechRecognizerResponse.CompletedResponse ->
                    TranscriptEvent.Completed
                is SpeechRecognizerResponse.ErrorResponse ->
                    TranscriptEvent.Failed(response.e)
            }
        }.catch { error ->
            if (error is GenAiException) {
                emit(TranscriptEvent.Failed(error))
            } else {
                throw error
            }
        }
    }

    suspend fun stop() {
        recognizer.stopRecognition()
    }

    override fun close() {
        recognizer.close()
    }
}
