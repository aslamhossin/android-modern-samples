package dev.aslamhossin.samples.webcompose

import android.annotation.SuppressLint
import android.content.Context
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.web.WebFeature
import androidx.web.compose.WebChromeClientBridge
import androidx.web.compose.WebSurface
import androidx.web.compose.WebViewBridge
import androidx.web.compose.retainWebContent

/**
 * Bridge class extending [WebViewBridge] to configure [WebView] APIs not yet exposed directly on WebContent.
 * Layout/sizing remain governed by Compose [Modifier] on [WebSurface].
 */
@SuppressLint("ViewConstructor")
class SampleWebViewBridge(context: Context) : WebViewBridge(context) {
    var configuredUrl: String? = null
}

/**
 * Chrome bridge for progress & title callbacks. Fullscreen custom View callbacks are deprecated
 * and unsupported under WebSurface presentation.
 */
class SampleWebChromeClientBridge(
    private val onProgressChangedCallback: (Int) -> Unit,
    private val onTitleChangedCallback: (String) -> Unit,
) : WebChromeClientBridge() {
    override fun onProgressChanged(view: WebView?, newProgress: Int) {
        onProgressChangedCallback(newProgress)
    }

    override fun onReceivedTitle(view: WebView?, title: String?) {
        if (!title.isNullOrBlank()) {
            onTitleChangedCallback(title)
        }
    }
}

/**
 * Persisted JS bridge stored on WebContent across detached/reattached views.
 */
class ComposeWebTelemetryBridge(
    private val onPingFromWeb: (String) -> Unit,
) {
    @JavascriptInterface
    fun reportReadProgress(section: String) {
        onPingFromWeb(section)
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ModernWebSurfaceScreen(
    url: String,
    recreationCount: Int,
    modifier: Modifier = Modifier,
) {
    val capability = remember {
        resolveWebComposeCapability(
            webContentSupported = WebFeature.isFeatureSupported(WebFeature.WEB_CONTENT),
            webSurfaceSupported = WebFeature.isFeatureSupported(WebFeature.WEB_SURFACE),
        )
    }

    when (capability) {
        is WebComposeCapability.FallbackRequired -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Device WebView needs an update for ${capability.missingFeatures.joinToString()}",
                    style = MaterialTheme.typography.titleMedium,
                )
                LegacyAndroidViewWebScreen(url = url, modifier = Modifier.fillMaxSize())
            }
        }

        WebComposeCapability.Supported -> {
            var loadProgress by rememberSaveable { mutableIntStateOf(0) }
            var pageTitle by rememberSaveable { mutableStateOf("androidx.web.compose WebSurface") }
            var bridgeAttachCount by rememberSaveable { mutableIntStateOf(0) }

            // Retain WebContent across configuration changes (e.g. rotation) and transient compositions.
            val webContent = retainWebContent()

            Column(modifier = modifier.fillMaxSize()) {
                Surface(
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = pageTitle,
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = "Activity recreations: $recreationCount | Bridge attaches: $bridgeAttachCount",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (loadProgress in 1..99) {
                    LinearProgressIndicator(
                        progress = { loadProgress / 100f },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                // WebSurface has no intrinsic size — always provide explicit sizing via Modifier.
                WebSurface(
                    content = webContent,
                    modifier = Modifier.fillMaxSize(),
                    bridgeFactory = { bridgeContext ->
                        bridgeAttachCount += 1
                        SampleWebViewBridge(bridgeContext).apply {
                            settings.javaScriptEnabled = true
                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                ): Boolean {
                                    val target = request?.url?.toString().orEmpty()
                                    return !WebHostPolicy.isAllowedUrl(target)
                                }
                            }
                            setWebChromeClient(
                                SampleWebChromeClientBridge(
                                    onProgressChangedCallback = { progress -> loadProgress = progress },
                                    onTitleChangedCallback = { title -> pageTitle = title },
                                ),
                            )
                            // Persisted on WebContent across WebContentView reattachments (added 1.0.0-alpha02)
                            addJavascriptInterface(
                                ComposeWebTelemetryBridge(onPingFromWeb = { /* track section */ }),
                                "AndroidHost",
                            )
                        }
                    },
                    bridgeUpdate = { bridge ->
                        if (bridge.configuredUrl != url && WebHostPolicy.isAllowedUrl(url)) {
                            bridge.configuredUrl = url
                            if (bridge.url.isNullOrBlank()) {
                                bridge.loadUrl(url)
                            }
                        }
                    },
                    bridgeRelease = { bridge ->
                        // Release Compose-side callbacks without destroying the retained WebContent session.
                        bridge.setWebChromeClient(null as WebChromeClientBridge?)
                    },
                )
            }
        }
    }
}
