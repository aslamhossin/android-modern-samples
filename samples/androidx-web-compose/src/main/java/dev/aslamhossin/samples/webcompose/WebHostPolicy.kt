package dev.aslamhossin.samples.webcompose

import java.net.URI

/**
 * Capability gate state derived from [androidx.web.WebFeature.isFeatureSupported].
 */
sealed interface WebComposeCapability {
    data object Supported : WebComposeCapability
    data class FallbackRequired(val missingFeatures: List<String>) : WebComposeCapability
}

/**
 * Resolves runtime feature availability before calling RequiresFeature-annotated WebSurface APIs.
 */
fun resolveWebComposeCapability(
    webContentSupported: Boolean,
    webSurfaceSupported: Boolean,
): WebComposeCapability {
    val missing = buildList {
        if (!webContentSupported) add("WEB_CONTENT")
        if (!webSurfaceSupported) add("WEB_SURFACE")
    }
    return if (missing.isEmpty()) {
        WebComposeCapability.Supported
    } else {
        WebComposeCapability.FallbackRequired(missing)
    }
}

/**
 * Validates navigation targets before loading URLs or exposing JS bridges inside WebContent.
 */
object WebHostPolicy {
    private val allowedHosts = setOf(
        "developer.android.com",
        "android.com",
        "kotlinlang.org",
    )

    fun isAllowedUrl(rawUrl: String): Boolean {
        val parsed = runCatching { URI(rawUrl.trim()) }.getOrNull() ?: return false
        if (!parsed.scheme.equals("https", ignoreCase = true)) return false
        val host = parsed.host?.lowercase() ?: return false
        return allowedHosts.any { allowed ->
            host == allowed || host.endsWith(".$allowed")
        }
    }
}
