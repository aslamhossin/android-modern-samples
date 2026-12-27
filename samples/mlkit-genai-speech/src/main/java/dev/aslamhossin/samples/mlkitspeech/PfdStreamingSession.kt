package dev.aslamhossin.samples.mlkitspeech

import android.media.AudioFormat
import android.os.ParcelFileDescriptor
import com.google.mlkit.genai.common.audio.AudioSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.withContext
import java.io.IOException

/**
 * Streams raw PCM audio into ML Kit genai-speech-recognition:1.0.0-beta1 via
 * ParcelFileDescriptor + AudioSource.Mode.STREAMING.
 *
 * Useful for custom audio pipelines (e.g. WebRTC, AudioRecord effects, or
 * pre-recorded streams decoded faster than real time) where fromMic() is
 * too rigid.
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

    fun openPipeAndTranscribe(): Pair<ParcelFileDescriptor, Flow<TranscriptEvent>> {
        val pipe = ParcelFileDescriptor.createPipe()
        val readEnd = pipe[0]
        val writeEnd = pipe[1]
        val source = AudioSource.fromPfd(
            readEnd,
            AudioSource.Mode.STREAMING,
            audioFormat,
        )
        val flow = transcriber.transcribe(
            audioSource = source,
            enableWordTiming = true,
        ).onCompletion {
            source.close()
        }
        return writeEnd to flow
    }

    suspend fun writeChunkAndClose(
        writeEnd: ParcelFileDescriptor,
        pcmChunks: Sequence<ByteArray>,
    ) = withContext(Dispatchers.IO) {
        val out = ParcelFileDescriptor.AutoCloseOutputStream(writeEnd)
        var failed = false
        try {
            for (chunk in pcmChunks) {
                out.write(chunk)
            }
            out.flush()
        } catch (ioe: IOException) {
            failed = true
            // Signal error to the reader before closing the descriptor.
            writeEnd.closeWithError(ioe.message ?: "PCM write failed")
            throw ioe
        } finally {
            if (!failed) {
                out.close()
            }
        }
    }
}
