package dev.aslamhossin.samples.media3compose

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import androidx.media3.common.util.ExperimentalApi
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.compose.SURFACE_TYPE_SURFACE_VIEW
import androidx.media3.ui.compose.material3.Player
import androidx.media3.ui.compose.material3.PlayerDefaults

/**
 * Full-bleed Compose video player built on Media3 1.12.0-rc02.
 *
 * Uses the ExperimentalApi overload of Player so topControls, centerControls,
 * and bottomControls animate smoothly via Player's internal transition.
 * Note: Media3 1.12.0 raised minSdk to 24 and removed the `visible` parameter
 * from PlayerDefaults.TopControls, CenterControls, and BottomControls.
 */
@androidx.annotation.OptIn(UnstableApi::class, ExperimentalApi::class)
@Composable
fun AdaptiveVideoPlayer(
    player: Player?,
    title: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
) {
    var showControls by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }

    // Note: Player's default `subtitles` lambda is internal (`Subtitles(player)`).
    // Omit the `subtitles` argument to keep the default renderer, or pass a
    // custom composable slot like SubtitleCueOverlay below to replace it.
    Player(
        player = player,
        modifier = modifier
            .fillMaxSize()
            .clickable(
                interactionSource = interactionSource,
                indication = null,
            ) { showControls = !showControls },
        surfaceType = SURFACE_TYPE_SURFACE_VIEW,
        contentScale = contentScale,
        alignment = Alignment.Center,
        keepContentOnReset = false,
        showControls = showControls,
        subtitles = { SubtitleCueOverlay(player = player, bottomInset = if (showControls) 112.dp else 32.dp) },
        topControls = {
            PlayerDefaults.TopControls(
                player = player,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                    )
                }
            }
        },
        centerControls = {
            PlayerDefaults.CenterControls(
                player = player,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        bottomControls = {
            PlayerDefaults.BottomControls(player = player)
        },
        errorOverlay = {
            PlayerDefaults.ErrorOverlay(player = player)
        },
    )
}
