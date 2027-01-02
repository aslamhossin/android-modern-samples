package dev.aslamhossin.samples.mlkitspeech

import android.media.AudioFormat
import android.os.ParcelFileDescriptor
import com.google.mlkit.genai.common.audio.AudioSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Streams raw PCM audio into ML Kit genai-speech-recognition:1.0.0-beta1 via
 * ParcelFileDescriptor + AudioSource.Mode.STREAMING.
 *
 * Allocates the OS pipe only when collected (preventing 2-FD leaks on cold Flows)
 * and runs writer + collector concurrently. On collector exit or cancellation,
 * closes [AudioSource] BEFORE cancelling/joining the writer so a blocked
 * `out.write()` on a full 64 KB pipe unblocks immediately instead of deadlocking.
 */
class PfdStreamingSession(
    private val transcriber: OnDeviceTranscriber,
    sampleRateHz: Int = 16_000,
) {
    private val audioFormat: AudioFormat = AudioFormat.Builder()
        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
        .setSampleRate(sampleRateHz)
        .setChannelMask(AudioFormat.CHANNEL_IN_MONO)
        .build()

    fun stream(pcmChunks: Sequence<ByteArray>): Flow<TranscriptEvent> = channelFlow {
        val pipe = ParcelFileDescriptor.createPipe()
        val readEnd = pipe[0]
        val writeEnd = pipe[1]
        val source = AudioSource.fromPfd(
            readEnd,
            AudioSource.Mode.STREAMING,
            audioFormat,
        )
        coroutineScope {
            val writer = launch(Dispatchers.IO) {
                writeChunkAndClose(writeEnd, pcmChunks)
            }
            try {
                transcriber.transcribe(
                    audioSource = source,
                    enableWordTiming = true,
                ).collect { send(it) }
            } finally {
                // Close read end first so any blocked write() on a full 64 KB pipe unblocks immediately.
                runCatching { source.close() }
                writer.cancel()
            }
        }
    }

    suspend fun writeChunkAndClose(
        writeEnd: ParcelFileDescriptor,
        pcmChunks: Sequence<ByteArray>,
    ) = withContext(Dispatchers.IO) {
        // Note: createPipe() cannot propagate closeWithError() to the reader (only
        // createReliablePipe() + reader-side checkError() can). Track failure locally
        // and surface it via the coroutine exception instead of assuming AICore detects it.
        var failedWithError = false
        try {
            ParcelFileDescriptor.AutoCloseOutputStream(writeEnd).use { out ->
                for (chunk in pcmChunks) {
                    currentCoroutineContext().ensureActive()
                    out.write(chunk)
                }
                out.flush()
            }
        } catch (cancel: CancellationException) {
            throw cancel
        } catch (error: Throwable) {
            failedWithError = true
            runCatching { writeEnd.closeWithError(error.message ?: "PCM write failed") }
            throw error
        } finally {
            if (!failedWithError) {
                runCatching { writeEnd.close() }
            }
        }
    }
}
