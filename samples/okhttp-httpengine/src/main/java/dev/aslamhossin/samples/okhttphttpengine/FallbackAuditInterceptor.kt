package dev.aslamhossin.samples.okhttphttpengine

import com.google.net.okhttphttpengine.HttpEngineInterceptor
import com.google.net.okhttphttpengine.UnsupportedReason
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

/**
 * Tracks why OkHttpClient requests fall back from platform HttpEngine to OkHttp.
 * Covers all 14 UnsupportedReason subclasses in okhttp-httpengine:1.0.0-alpha01.
 *
 * Separates telemetry into two layers:
 * - [rolloutSnapshot]: mutually exclusive per-call counts for rollout dashboards
 *   (one call increments either `httpEngineCalls` or `fallbackCalls`).
 * - [snapshot]: multi-label diagnostic reason counts for inspecting stacked blockers.
 *
 * Also supports a kill-switch predicate for bypassing HttpEngine on specific
 * hosts during phased rollouts.
 */
class FallbackAuditInterceptor(
    private val shouldBypassHost: (host: String) -> Boolean = { false },
) : HttpEngineInterceptor.OnInterceptCallback {

    data class RolloutSnapshot(
        val httpEngineCalls: Int,
        val fallbackCalls: Int,
    ) {
        val totalCalls: Int get() = httpEngineCalls + fallbackCalls
    }

    private val httpEngineCalls = AtomicInteger(0)
    private val fallbackCalls = AtomicInteger(0)
    private val countsByReason = ConcurrentHashMap<String, Int>()

    override fun onIntercept(interception: HttpEngineInterceptor.Interception) {
        val host = interception.chain.request().url.host
        if (shouldBypassHost(host)) {
            interception.useHttpEngine = false
            fallbackCalls.incrementAndGet()
            record("ManualHostBypass")
            return
        }

        val reasons = interception.unsupportedReasons
        if (reasons.isNotEmpty() || !interception.useHttpEngine) {
            fallbackCalls.incrementAndGet()
            for (reason in reasons) {
                record(classify(reason))
            }
        } else {
            httpEngineCalls.incrementAndGet()
        }
    }

    fun rolloutSnapshot(): RolloutSnapshot = RolloutSnapshot(
        httpEngineCalls = httpEngineCalls.get(),
        fallbackCalls = fallbackCalls.get(),
    )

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
