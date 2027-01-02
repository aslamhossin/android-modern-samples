package dev.aslamhossin.samples.corepip

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.core.pip.contentpip.ContentPipCallback
import androidx.core.pip.contentpip.ContentPipToken
import androidx.core.pip.contentpip.disablePipOnAppSwitch
import androidx.core.pip.contentpip.enablePipOnAppSwitch

/**
 * Demonstrates Content PiP app-switch fallback in core-pip:1.0.0-beta01.
 *
 * enablePipOnAppSwitch hooks Activity exit hints when native Auto-Enter PiP
 * is suppressed (e.g. Quick Switch on API 31+). On devices below API 31 or
 * lacking FEATURE_PICTURE_IN_PICTURE, it returns a no-op ContentPipToken.
 */
abstract class ContentPipHandoffActivity : ComponentActivity() {

    private var contentPipToken: ContentPipToken? = null

    private var detached = false

    private fun reclaim(pause: Boolean) {
        if (!detached) return
        detached = false
        reclaimPlayerToHost(pause)
    }

    protected abstract fun isEligibleForPip(): Boolean
    protected abstract fun detachPlayerFromHost(): Boolean
    protected abstract fun attachPlayerToProxyActivity(pipActivity: ComponentActivity)
    protected abstract fun reclaimPlayerToHost(shouldPausePlayback: Boolean)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        contentPipToken = enablePipOnAppSwitch(
            object : ContentPipCallback {
                override fun onInit(): Boolean = !detached && !isFinishing && !isDestroyed &&
                    !isInPictureInPictureMode && isEligibleForPip()

                override fun onPrepare(): Boolean =
                    onInit() && detachPlayerFromHost().also { detached = it }

                override fun onAttach(pipActivity: ComponentActivity) {
                    if (!detached || isDestroyed) return
                    attachPlayerToProxyActivity(pipActivity)
                }

                override fun onFinish(reason: ContentPipCallback.FinishReason) {
                    when (reason) {
                        ContentPipCallback.FinishReason.DISMISSED ->
                            reclaim(pause = true)
                        ContentPipCallback.FinishReason.RESTORED ->
                            reclaim(pause = false)
                        else ->
                            reclaim(pause = true)
                    }
                }

                override fun onError(throwable: Throwable) {
                    // Entry can fail before or after attachment.
                    reclaim(pause = true)
                }
            },
        )
    }

    override fun onDestroy() {
        contentPipToken?.let(::disablePipOnAppSwitch)
        contentPipToken = null
        reclaim(pause = true)
        super.onDestroy()
    }
}
