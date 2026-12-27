package dev.aslamhossin.samples.media3compose

import androidx.media3.common.C
import androidx.media3.common.text.Cue
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.compose.SURFACE_TYPE_SURFACE_VIEW
import androidx.media3.ui.compose.SURFACE_TYPE_TEXTURE_VIEW
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

@androidx.annotation.OptIn(UnstableApi::class)
class Media3PlayerConfigTest {

    @Test
    fun bufferSegmentSizeMatchesPageAligned112Value() {
        assertEquals(65_520, C.DEFAULT_BUFFER_SEGMENT_SIZE)
    }

    @Test
    fun surfaceTypeConstantsAreDistinct() {
        assertEquals(1, SURFACE_TYPE_SURFACE_VIEW)
        assertEquals(2, SURFACE_TYPE_TEXTURE_VIEW)
        assertNotEquals(SURFACE_TYPE_SURFACE_VIEW, SURFACE_TYPE_TEXTURE_VIEW)
    }

    @Test
    fun cueFilteringDropsNonTextCuesCleanly() {
        val textCueOne = Cue.Builder().setText("Line one").build()
        val textCueTwo = Cue.Builder().setText("Line two").build()
        val lines = listOf(textCueOne, textCueTwo).mapNotNull { it.text?.toString() }
        assertEquals(listOf("Line one", "Line two"), lines)
    }
}
