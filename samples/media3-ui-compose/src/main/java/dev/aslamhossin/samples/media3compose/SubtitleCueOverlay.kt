package dev.aslamhossin.samples.media3compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.compose.state.rememberCuesState

/**
 * Custom subtitle slot powered by rememberCuesState (Media3 1.12.0-rc02).
 *
 * Media3's default internal Subtitles composable renders horizontal text and
 * bitmap cues only (no RubySpan or TextEmphasisSpan yet). Supplying a custom
 * `subtitles` slot inside ContentFrame or Player keeps subtitles layered above
 * both the shutter and artwork.
 */
@androidx.annotation.OptIn(UnstableApi::class)
@Composable
fun SubtitleCueOverlay(
    player: Player?,
    modifier: Modifier = Modifier,
    bottomInset: androidx.compose.ui.unit.Dp = 32.dp,
) {
    val cuesState = rememberCuesState(player)
    val textCues = cuesState.cues.mapNotNull { cue -> cue.text?.toString() }
    if (textCues.isEmpty()) return

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(start = 24.dp, end = 24.dp, top = 32.dp, bottom = bottomInset),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            for (line in textCues) {
                Text(
                    text = line,
                    color = Color.White,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .background(
                            color = Color.Black.copy(alpha = 0.72f),
                            shape = RoundedCornerShape(6.dp),
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
    }
}
