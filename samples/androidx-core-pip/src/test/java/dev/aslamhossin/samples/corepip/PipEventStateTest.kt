package dev.aslamhossin.samples.corepip

import androidx.core.pip.PictureInPictureDelegate
import androidx.core.pip.contentpip.ContentPipCallback
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PipEventStateTest {

    @Test
    fun finishReasonMapsPausePolicySafely() {
        assertTrue(shouldPauseOnFinish(ContentPipCallback.FinishReason.DISMISSED))
        assertFalse(shouldPauseOnFinish(ContentPipCallback.FinishReason.RESTORED))
        assertTrue(shouldPauseOnFinish(ContentPipCallback.FinishReason.UNKNOWN))
    }

    @Test
    fun delegateEventsHaveDistinctDescriptions() {
        val events = listOf(
            PictureInPictureDelegate.Event.ENTER_ANIMATION_START,
            PictureInPictureDelegate.Event.ENTER_ANIMATION_END,
            PictureInPictureDelegate.Event.ENTERED,
            PictureInPictureDelegate.Event.STASHED,
            PictureInPictureDelegate.Event.UNSTASHED,
            PictureInPictureDelegate.Event.EXITED,
        )
        assertEquals(6, events.map { it.toString() }.toSet().size)
    }

    private fun shouldPauseOnFinish(reason: ContentPipCallback.FinishReason): Boolean =
        when (reason) {
            ContentPipCallback.FinishReason.DISMISSED -> true
            ContentPipCallback.FinishReason.RESTORED -> false
            else -> true
        }
}
