package dev.aslamhossin.samples.webcompose

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WebHostPolicyTest {

    @Test
    fun resolveCapability_returnsSupportedOnlyWhenBothFeaturesPass() {
        assertEquals(
            WebComposeCapability.Supported,
            resolveWebComposeCapability(webContentSupported = true, webSurfaceSupported = true),
        )
        assertEquals(
            WebComposeCapability.FallbackRequired(listOf("WEB_SURFACE")),
            resolveWebComposeCapability(webContentSupported = true, webSurfaceSupported = false),
        )
        assertEquals(
            WebComposeCapability.FallbackRequired(listOf("WEB_CONTENT", "WEB_SURFACE")),
            resolveWebComposeCapability(webContentSupported = false, webSurfaceSupported = false),
        )
    }

    @Test
    fun isAllowedUrl_enforcesHttpsAndAllowlistedDomains() {
        assertTrue(WebHostPolicy.isAllowedUrl("https://developer.android.com/jetpack/androidx/releases/web"))
        assertTrue(WebHostPolicy.isAllowedUrl("https://kotlinlang.org/docs/home.html"))
        assertFalse(WebHostPolicy.isAllowedUrl("http://developer.android.com/jetpack"))
        assertFalse(WebHostPolicy.isAllowedUrl("javascript:alert(1)"))
        assertFalse(WebHostPolicy.isAllowedUrl("https://evil.example.com/phish"))
    }
}
