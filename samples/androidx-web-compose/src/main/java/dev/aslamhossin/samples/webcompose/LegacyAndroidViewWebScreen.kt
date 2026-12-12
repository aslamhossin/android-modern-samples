package dev.aslamhossin.samples.webcompose

import android.annotation.SuppressLint
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

/**
 * Legacy pattern: wrapping [WebView] directly inside [AndroidView] binds the browser engine
 * to the Activity/View hierarchy, losing scroll, form input, and JS state when recreated
 * on rotation, fold/unfold, or tab switches.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun LegacyAndroidViewWebScreen(
    url: String,
    modifier: Modifier = Modifier,
) {
    var currentTitle by remember { mutableStateOf("Legacy AndroidView { WebView }") }
    var isLoading by remember { mutableStateOf(true) }

    Column(modifier = modifier.fillMaxSize()) {
        Surface(
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = currentTitle,
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = "Engine lifecycle is tied to AndroidView — rotation or tab removal resets page state.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (isLoading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                WebView(context).apply {
                    settings.javaScriptEnabled = true
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?,
                        ): Boolean {
                            val target = request?.url?.toString().orEmpty()
                            return !WebHostPolicy.isAllowedUrl(target)
                        }

                        override fun onPageFinished(view: WebView?, loadedUrl: String?) {
                            isLoading = false
                            currentTitle = view?.title ?: loadedUrl.orEmpty()
                        }
                    }
                    if (WebHostPolicy.isAllowedUrl(url)) {
                        loadUrl(url)
                    }
                }
            },
        )
    }
}
