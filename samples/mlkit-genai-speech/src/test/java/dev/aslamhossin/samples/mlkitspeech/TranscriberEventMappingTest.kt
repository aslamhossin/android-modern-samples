package dev.aslamhossin.samples.mlkitspeech

import com.google.mlkit.genai.common.audio.AudioSource
import com.google.mlkit.genai.speechrecognition.SpeechRecognizerOptions
import com.google.mlkit.genai.speechrecognition.SpeechRecognizerResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class TranscriberEventMappingTest {

    @Test
    fun wordTimingRetainsTextAndTimestamp() {
        val word = SpeechRecognizerResponse.WordTiming("hello", 420L)
        assertEquals("hello", word.text)
        assertEquals(420L, word.timestampMs)
    }

    @Test
    fun finalTextResponseWrapsIntoTranscriptEvent() {
        val words = listOf(SpeechRecognizerResponse.WordTiming("test", 100L))
        val response = SpeechRecognizerResponse.FinalTextResponse("test", words)
        val event = TranscriptEvent.Final(response.text, response.wordTimings)
        assertEquals("test", event.text)
        assertEquals(1, event.words.size)
        assertEquals(100L, event.words.first().timestampMs)
    }

    @Test
    fun modesAreDistinctConstants() {
        assertNotEquals(
            SpeechRecognizerOptions.Mode.MODE_BASIC,
            SpeechRecognizerOptions.Mode.MODE_ADVANCED,
        )
        assertNotEquals(
            AudioSource.Mode.STREAMING,
            AudioSource.Mode.ONE_SHOT,
        )
    }
}
