package dev.aslamhossin.samples.adaptivecompose

/** Canonical Material 3 / Android adaptive width buckets in dp. */
enum class WidthClass {
    /** Phone portrait (< 600dp): single-pane navigation. */
    COMPACT,

    /** Large foldable / small tablet (600dp..839dp): dual-pane list-detail when unfolded. */
    MEDIUM,

    /** Tablet / desktop window (>= 840dp): full persistent multi-pane + rail layout. */
    EXPANDED,
}

/** Device posture signal simulated or read from Jetpack WindowManager folding features. */
enum class FoldPosture {
    FLAT,
    HALF_OPENED_BOOK,
    HALF_OPENED_TABLETOP,
}

/** Google Play Adaptive App Quality classification. */
enum class AdaptiveQualityTier(val label: String) {
    TIER_3_READY("Tier 3 — Adaptive Ready"),
    TIER_2_OPTIMIZED("Tier 2 — Adaptive Optimized"),
    TIER_1_DIFFERENTIATED("Tier 1 — Adaptive Differentiated"),
}

data class AdaptiveItem(
    val id: Int,
    val title: String,
    val summary: String,
    val checklist: List<String>,
)

data class AdaptiveLayoutSpec(
    val widthClass: WidthClass,
    val useDualPane: Boolean,
    val useNavigationRail: Boolean,
    val paneColumns: Int,
    val achievedTier: AdaptiveQualityTier,
)

/**
 * Pure Kotlin layout & Google Play Adaptive App Quality (Tier 1-3) policy.
 * Evaluates breakpoints, posture handling, and state-continuity guarantees
 * deterministically without Android framework dependencies.
 */
object AdaptiveLayoutPolicy {

    const val MEDIUM_MIN_DP = 600
    const val EXPANDED_MIN_DP = 840

    fun classifyWidth(widthDp: Int): WidthClass {
        require(widthDp >= 0) { "widthDp must be non-negative, got $widthDp" }
        return when {
            widthDp < MEDIUM_MIN_DP -> WidthClass.COMPACT
            widthDp < EXPANDED_MIN_DP -> WidthClass.MEDIUM
            else -> WidthClass.EXPANDED
        }
    }

    fun resolveSpec(
        widthDp: Int,
        posture: FoldPosture,
        preservesStateOnResize: Boolean,
        supportsExternalInput: Boolean,
    ): AdaptiveLayoutSpec {
        val widthClass = classifyWidth(widthDp)
        val useDualPane = widthClass != WidthClass.COMPACT || posture == FoldPosture.HALF_OPENED_BOOK
        val useNavigationRail = widthClass == WidthClass.EXPANDED
        val paneColumns = when {
            widthClass == WidthClass.EXPANDED -> 3
            useDualPane -> 2
            else -> 1
        }
        val tier = evaluateQualityTier(
            widthClass = widthClass,
            useDualPane = useDualPane,
            preservesStateOnResize = preservesStateOnResize,
            supportsExternalInput = supportsExternalInput,
        )
        return AdaptiveLayoutSpec(
            widthClass = widthClass,
            useDualPane = useDualPane,
            useNavigationRail = useNavigationRail,
            paneColumns = paneColumns,
            achievedTier = tier,
        )
    }

    private fun evaluateQualityTier(
        widthClass: WidthClass,
        useDualPane: Boolean,
        preservesStateOnResize: Boolean,
        supportsExternalInput: Boolean,
    ): AdaptiveQualityTier {
        if (!preservesStateOnResize) return AdaptiveQualityTier.TIER_3_READY
        return when {
            widthClass == WidthClass.EXPANDED && useDualPane && supportsExternalInput ->
                AdaptiveQualityTier.TIER_1_DIFFERENTIATED
            useDualPane -> AdaptiveQualityTier.TIER_2_OPTIMIZED
            else -> AdaptiveQualityTier.TIER_3_READY
        }
    }

    val sampleItems: List<AdaptiveItem> = listOf(
        AdaptiveItem(
            id = 1,
            title = "Resizable Activity & Zero Letterboxing",
            summary = "Allow full multi-window & foldable resizing without fixed screenOrientation locks.",
            checklist = listOf(
                "Set resizeableActivity=\"true\" on Activity/Application",
                "Remove fixed portrait orientation locks on main flows",
                "Handle edge-to-edge WindowInsets across all postures",
            ),
        ),
        AdaptiveItem(
            id = 2,
            title = "State Continuity Across Fold & Rotation",
            summary = "Preserve active selection, draft input, and scroll state across configuration changes.",
            checklist = listOf(
                "Hoist selected ID & filter state with rememberSaveable / ViewModel",
                "Retain user text drafts across fold/unfold transitions",
                "Avoid re-fetching active media or network payloads on resize",
            ),
        ),
        AdaptiveItem(
            id = 3,
            title = "Multi-Pane & External Input Optimization",
            summary = "Scale cleanly from compact single-pane to dual-pane foldable & desktop windows.",
            checklist = listOf(
                "Switch from single pane (<600dp) to dual-pane list-detail (>=600dp)",
                "Promote bottom bar to NavigationRail on expanded (>=840dp) widths",
                "Support keyboard navigation, focus rings, and mouse/trackpad scroll",
            ),
        ),
    )
}
