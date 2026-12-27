package dev.aslamhossin.samples.corepip

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ContentPipHandoffActivity() {
    private var pipStatus by mutableStateOf("Full screen")
    private lateinit var pipController: VideoPipController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pipController = VideoPipController(this) { inPip, hideOverlays, stashed ->
            pipStatus = when {
                stashed -> "PiP stashed"
                inPip && hideOverlays -> "In PiP (overlays hidden)"
                hideOverlays -> "Animating to PiP"
                else -> "Full screen"
            }
        }
        setContent {
            MaterialTheme {
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Core PiP 1.0.0-beta01",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(text = "State: $pipStatus", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }

    override fun isEligibleForPip(): Boolean = true
    override fun detachPlayerFromHost(): Boolean = true
    override fun attachPlayerToProxyActivity(pipActivity: ComponentActivity) = Unit
    override fun reclaimPlayerToHost(shouldPausePlayback: Boolean) {
        pipController.setPlaybackActive(!shouldPausePlayback)
    }
}
