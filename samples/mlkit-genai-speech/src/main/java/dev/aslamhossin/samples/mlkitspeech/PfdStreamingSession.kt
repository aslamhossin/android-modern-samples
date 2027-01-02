package dev.aslamhossin.samples.mlkitspeech

import android.media.AudioFormat
import android.os.ParcelFileDescriptor
import com.google.mlkit.genai.common.audio.AudioSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException

/**
 * Streams raw PCM audio into ML Kit genai-speech-recognition:1.0.0-beta1 via
 * ParcelFileDescriptor + AudioSource.Mode.STREAMING.
 *
 * Allocates the OS pipe only when collected (preventing 2-FD leaks on cold Flows)
 * and runs writer + collector concurrently. On collector exit or cancellation,
 * cancels the writer FIRST (flipping `isActive = false`), then closes [AudioSource]
 * so a blocked `out.write()` on a full 64 KB pipe unblocks without failing
 * `coroutineScope` with EPIPE.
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
        val source = try {
            AudioSource.fromPfd(
                readEnd,
                AudioSource.Mode.STREAMING,
                audioFormat,
            )
        } catch (error: Throwable) {
            runCatching { readEnd.close() }
            runCatching { writeEnd.close() }
            throw error
        }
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
                // Cancel first so expected EPIPE from closing readEnd is ignored cleanly.
                writer.cancel()
                runCatching { source.close() }
                runCatching { writeEnd.close() }
            }
        }
    }

    suspend fun writeChunkAndClose(
        writeEnd: ParcelFileDescriptor,
        pcmChunks: Sequence<ByteArray>,
    ) = withContext(Dispatchers.IO) {
        // createPipe() cannot propagate closeWithError() to the reader (only
        // createReliablePipe() + reader-side checkError() can). AutoCloseOutputStream
        // closes writeEnd on exit or failure; active-state check swallows expected
        // EPIPE triggered by intentional cancellation.
        try {
            ParcelFileDescriptor.AutoCloseOutputStream(writeEnd).use { out ->
                for (chunk in pcmChunks) {
                    currentCoroutineContext().ensureActive()
                    out.write(chunk)
                }
                out.flush()
            }
        } catch (ioe: IOException) {
            if (currentCoroutineContext().isActive) {
                throw ioe
            }
        }
    }
}
