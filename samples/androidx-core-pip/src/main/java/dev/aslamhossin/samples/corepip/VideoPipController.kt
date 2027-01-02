package dev.aslamhossin.samples.corepip

import android.app.RemoteAction
import android.content.res.Configuration
import android.util.Rational
import android.view.View
import androidx.activity.ComponentActivity
import androidx.core.content.ContextCompat
import androidx.core.pip.PictureInPictureDelegate
import androidx.core.pip.VideoPlaybackPictureInPicture
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/**
 * Wraps androidx.core:core-pip:1.0.0-beta01 VideoPlaybackPictureInPicture.
 *
 * - Offloads setPictureInPictureParams IPC onto a single background executor.
 * - Uses ViewBoundsTracker internally to keep sourceRectHint synced with layout.
 * - Unifies API 24-35 PiP mode and UI state transitions through one listener.
 */
class VideoPipController(
    private val activity: ComponentActivity,
    private val onPipUiChanged: (inPip: Boolean, hideOverlays: Boolean, stashed: Boolean) -> Unit,
) : DefaultLifecycleObserver {

    private val pipExecutor: ExecutorService = Executors.newSingleThreadExecutor()
    private val pipDelegate = VideoPlaybackPictureInPicture(activity, pipExecutor)

    private val eventListener = object : PictureInPictureDelegate.OnPictureInPictureEventListener {
        override fun onPictureInPictureEvent(
            event: PictureInPictureDelegate.Event,
            config: Configuration?,
        ) {
            when (event) {
                PictureInPictureDelegate.Event.ENTER_ANIMATION_START ->
                    onPipUiChanged(false, true, false)
                PictureInPictureDelegate.Event.ENTER_ANIMATION_END ->
                    onPipUiChanged(true, true, false)
                PictureInPictureDelegate.Event.ENTERED ->
                    onPipUiChanged(true, true, false)
                PictureInPictureDelegate.Event.STASHED ->
                    onPipUiChanged(true, true, true)
                PictureInPictureDelegate.Event.UNSTASHED ->
                    onPipUiChanged(true, true, false)
                PictureInPictureDelegate.Event.EXITED -> {
                    val isVisible = activity.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
                    onPipUiChanged(false, !isVisible, false)
                }
            }
        }
    }

    init {
        activity.lifecycle.addObserver(this)
        pipDelegate.addOnPictureInPictureEventListener(
            ContextCompat.getMainExecutor(activity),
            eventListener,
        )
    }

    fun bindPlayerView(
        playerView: View?,
        aspectRatio: Rational = Rational(16, 9),
        isPlaying: Boolean,
        actions: List<RemoteAction> = emptyList(),
    ) {
        if (pipExecutor.isShutdown) return
        pipDelegate
            .setAspectRatio(aspectRatio)
            .setActions(actions)
            .setEnabled(isPlaying)
        pipDelegate.setPlayerView(playerView)
        pipDelegate.commit()
    }

    fun setPlaybackActive(isPlaying: Boolean) {
        if (pipExecutor.isShutdown) return
        pipDelegate.setEnabled(isPlaying).commit()
    }

    override fun onDestroy(owner: LifecycleOwner) {
        owner.lifecycle.removeObserver(this)
        pipDelegate.removeOnPictureInPictureEventListener(eventListener)
        pipDelegate.close()
        pipExecutor.shutdown()
    }
}
