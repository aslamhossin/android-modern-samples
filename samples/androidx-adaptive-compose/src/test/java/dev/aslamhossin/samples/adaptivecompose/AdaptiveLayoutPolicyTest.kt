package dev.aslamhossin.samples.adaptivecompose

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdaptiveLayoutPolicyTest {

    @Test
    fun classifiesCanonicalWindowWidthBreakpoints() {
        assertEquals(WidthClass.COMPACT, AdaptiveLayoutPolicy.classifyWidth(360))
        assertEquals(WidthClass.COMPACT, AdaptiveLayoutPolicy.classifyWidth(599))
        assertEquals(WidthClass.MEDIUM, AdaptiveLayoutPolicy.classifyWidth(600))
        assertEquals(WidthClass.MEDIUM, AdaptiveLayoutPolicy.classifyWidth(839))
        assertEquals(WidthClass.EXPANDED, AdaptiveLayoutPolicy.classifyWidth(840))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNegativeViewportWidth() {
        AdaptiveLayoutPolicy.classifyWidth(-1)
    }

    @Test
    fun resolvesCompactSinglePaneVsBookFoldDualPane() {
        val compactPhone = AdaptiveLayoutPolicy.resolveSpec(
            widthDp = 412,
            posture = FoldPosture.FLAT,
            preservesStateOnResize = true,
            supportsExternalInput = false,
        )
        assertFalse(compactPhone.useDualPane)
        assertFalse(compactPhone.useNavigationRail)
        assertEquals(1, compactPhone.paneColumns)
        assertEquals(AdaptiveQualityTier.TIER_3_READY, compactPhone.achievedTier)

        val compactBookFold = AdaptiveLayoutPolicy.resolveSpec(
            widthDp = 520,
            posture = FoldPosture.HALF_OPENED_BOOK,
            preservesStateOnResize = true,
            supportsExternalInput = false,
        )
        assertTrue(compactBookFold.useDualPane)
        assertEquals(2, compactBookFold.paneColumns)
        assertEquals(AdaptiveQualityTier.TIER_2_OPTIMIZED, compactBookFold.achievedTier)
    }

    @Test
    fun resolvesTier1DifferentiatedOnExpandedWidthWithInputAndStateContinuity() {
        val tablet = AdaptiveLayoutPolicy.resolveSpec(
            widthDp = 1024,
            posture = FoldPosture.FLAT,
            preservesStateOnResize = true,
            supportsExternalInput = true,
        )
        assertTrue(tablet.useDualPane)
        assertTrue(tablet.useNavigationRail)
        assertEquals(3, tablet.paneColumns)
        assertEquals(AdaptiveQualityTier.TIER_1_DIFFERENTIATED, tablet.achievedTier)
    }

    @Test
    fun capsQualityTierWhenStateIsNotPreservedAcrossResize() {
        val unpreserved = AdaptiveLayoutPolicy.resolveSpec(
            widthDp = 1024,
            posture = FoldPosture.FLAT,
            preservesStateOnResize = false,
            supportsExternalInput = true,
        )
        assertEquals(AdaptiveQualityTier.TIER_3_READY, unpreserved.achievedTier)
    }
}
