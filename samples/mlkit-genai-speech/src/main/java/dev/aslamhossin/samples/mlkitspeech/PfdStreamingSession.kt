package dev.aslamhossin.samples.mlkitspeech

import android.media.AudioFormat
import android.os.Build
import android.os.ParcelFileDescriptor
import android.system.ErrnoException
import android.system.Os
import android.system.OsConstants
import com.google.mlkit.genai.common.audio.AudioSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.io.InterruptedIOException

/**
 * Streams raw PCM audio into ML Kit genai-speech-recognition:1.0.0-beta1 via
 * ParcelFileDescriptor + AudioSource.Mode.STREAMING.
 *
 * Allocates the OS pipe only when collected (preventing 2-FD leaks on cold Flows)
 * and runs writer + collector concurrently. On collector exit or cancellation,
 * cancels the writer before releasing the source. Nonblocking writes check
 * cancellation even if another process retains a reader. Sequence iteration
 * must itself be nonblocking. Stop live capture independently.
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
        val writer = launch(Dispatchers.IO) {
            writeChunkAndClose(writeEnd, pcmChunks)
        }
        // The writer owns its descriptor, including cancellation before launch.
        writer.invokeOnCompletion { runCatching { writeEnd.close() } }
        try {
            transcriber.transcribe(
                audioSource = source,
                enableWordTiming = true,
            ).collect { send(it) }
        } finally {
            writer.cancel()
            runCatching { source.close() }
            runCatching { readEnd.close() }
        }
    }

    suspend fun writeChunkAndClose(
        writeEnd: ParcelFileDescriptor,
        pcmChunks: Sequence<ByteArray>,
    ) = withContext(Dispatchers.IO) {
        writeEnd.use {
            val fd = it.fileDescriptor
            try {
                // Os.fcntlInt requires API 30+; on API 26-29, writes stay blocking until
                // the reader closes or is released during teardown.
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    val flags = Os.fcntlInt(fd, OsConstants.F_GETFL, 0)
                    Os.fcntlInt(fd, OsConstants.F_SETFL, flags or OsConstants.O_NONBLOCK)
                }
                for (chunk in pcmChunks) {
                    currentCoroutineContext().ensureActive()
                    var offset = 0
                    while (offset < chunk.size) {
                        currentCoroutineContext().ensureActive()
                        try {
                            val written = Os.write(fd, chunk, offset, chunk.size - offset)
                            if (written == 0) delay(5) else offset += written
                        } catch (e: ErrnoException) {
                            when (e.errno) {
                                OsConstants.EAGAIN -> delay(5)
                                OsConstants.EINTR -> continue
                                // Reader closed first (e.g. after ErrorResponse/CompletedResponse).
                                OsConstants.EPIPE -> return@withContext
                                else -> throw e
                            }
                        }
                    }
                }
            } catch (e: ErrnoException) {
                currentCoroutineContext().ensureActive()
                if (e.errno == OsConstants.EPIPE) return@withContext
                throw IOException("PCM pipe write failed", e)
            } catch (e: InterruptedIOException) {
                currentCoroutineContext().ensureActive()
                throw IOException("PCM pipe write failed", e)
            }
        }
    }
}
