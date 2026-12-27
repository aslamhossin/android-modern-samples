package dev.aslamhossin.samples.okhttphttpengine

import com.google.net.okhttphttpengine.HttpEngineInterceptor
import com.google.net.okhttphttpengine.UnsupportedReason
import java.util.concurrent.ConcurrentHashMap

/**
 * Tracks why OkHttpClient requests fall back from platform HttpEngine to OkHttp.
 * Covers all 14 UnsupportedReason subclasses in okhttp-httpengine:1.0.0-alpha01.
 *
 * Also supports a kill-switch predicate for bypassing HttpEngine on specific
 * hosts during phased rollouts.
 */
class FallbackAuditInterceptor(
    private val shouldBypassHost: (host: String) -> Boolean = { false },
) : HttpEngineInterceptor.OnInterceptCallback {

    private val countsByReason = ConcurrentHashMap<String, Int>()

    override fun onIntercept(interception: HttpEngineInterceptor.Interception) {
        val host = interception.chain.request().url.host
        if (shouldBypassHost(host)) {
            interception.useHttpEngine = false
            record("ManualHostBypass")
            return
        }

        for (reason in interception.unsupportedReasons) {
            record(classify(reason))
        }
    }

    fun snapshot(): Map<String, Int> = countsByReason.toMap()

    private fun record(label: String) {
        countsByReason.merge(label, 1, Int::plus)
    }

    private fun classify(reason: UnsupportedReason): String = when (reason) {
        is UnsupportedReason.CacheConfigured -> "cache_configured"
        is UnsupportedReason.CertificatePinning -> "certificate_pinning"
        is UnsupportedReason.CustomDns -> "custom_dns"
        is UnsupportedReason.CustomHostnameVerifier -> "custom_hostname_verifier"
        is UnsupportedReason.CustomProxyAuthenticator -> "custom_proxy_authenticator"
        is UnsupportedReason.CustomProxySelector -> "custom_proxy_selector"
        is UnsupportedReason.CustomSocketFactory -> "custom_socket_factory"
        is UnsupportedReason.DuplexRequestBody -> "duplex_request_body"
        is UnsupportedReason.ExplicitAcceptEncodingHeader -> "explicit_accept_encoding"
        is UnsupportedReason.ExplicitProxy -> "explicit_proxy"
        is UnsupportedReason.HttpEngineUnavailable -> "http_engine_unavailable"
        is UnsupportedReason.OnlyIfCachedRequest -> "only_if_cached_request"
        is UnsupportedReason.RetryOnConnectionFailureDisabled -> "retry_disabled"
        is UnsupportedReason.TlsDisabled -> "tls_disabled"
        else -> reason.toString()
    }
}
