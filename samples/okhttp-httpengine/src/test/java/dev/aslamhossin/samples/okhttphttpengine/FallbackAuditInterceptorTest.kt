package dev.aslamhossin.samples.okhttphttpengine

import com.google.net.okhttphttpengine.HttpEngineInterceptor
import okhttp3.CertificatePinner
import okhttp3.Dns
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.net.InetAddress

class FallbackAuditInterceptorTest {

    @Test
    fun recordsFallbackReasonsFromRealHttpEngineInterceptor() {
        val auditor = FallbackAuditInterceptor()
        val interceptor = HttpEngineInterceptor.Builder()
            .setOnIntercept(auditor)
            .build()

        // Running on JVM without Android HttpEngine triggers HttpEngineUnavailable
        // alongside any incompatible OkHttpClient configuration options.
        val client = OkHttpClient.Builder()
            .dns(object : Dns {
                override fun lookup(hostname: String): List<InetAddress> =
                    throw IOException("Offline unit test DNS")
            })
            .certificatePinner(
                CertificatePinner.Builder()
                    .add("api.example.com", "sha256/AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=")
                    .build(),
            )
            .addInterceptor(interceptor)
            .addNetworkInterceptor { chain ->
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body("ok".toResponseBody())
                    .build()
            }
            .build()

        val request = Request.Builder().url("https://api.example.com/v1/items").build()
        try {
            client.newCall(request).execute().close()
        } catch (_: IOException) {
            // Expected offline failure after HttpEngineInterceptor evaluated the request.
        }

        val snapshot = auditor.snapshot()
        assertEquals(1, snapshot["http_engine_unavailable"])
        assertEquals(1, snapshot["custom_dns"])
        assertEquals(1, snapshot["certificate_pinning"])

        val rollout = auditor.rolloutSnapshot()
        assertEquals(1, rollout.totalCalls)
        assertEquals(0, rollout.httpEngineCalls)
        assertEquals(1, rollout.fallbackCalls)
    }

    @Test
    fun manualHostBypassRecordsOverrideMetric() {
        val auditor = FallbackAuditInterceptor(shouldBypassHost = { it == "legacy.example.com" })
        val interceptor = HttpEngineInterceptor.Builder()
            .setOnIntercept(auditor)
            .build()

        val client = OkHttpClient.Builder()
            .dns(object : Dns {
                override fun lookup(hostname: String): List<InetAddress> =
                    throw IOException("Offline unit test DNS")
            })
            .addInterceptor(interceptor)
            .build()

        val request = Request.Builder().url("https://legacy.example.com/status").build()
        try {
            client.newCall(request).execute().close()
        } catch (_: IOException) {
            // Expected offline failure after onIntercept ran.
        }

        val snapshot = auditor.snapshot()
        assertEquals(1, snapshot["ManualHostBypass"])
        assertTrue(snapshot.containsKey("ManualHostBypass"))

        val rollout = auditor.rolloutSnapshot()
        assertEquals(1, rollout.totalCalls)
        assertEquals(0, rollout.httpEngineCalls)
        assertEquals(1, rollout.fallbackCalls)
    }

    @Test
    fun removingOneBlockerKeepsPerCallFallbackCountUnchanged() {
        val beforeAuditor = FallbackAuditInterceptor()
        val beforeClient = OkHttpClient.Builder()
            .dns(object : Dns {
                override fun lookup(hostname: String): List<InetAddress> =
                    throw IOException("Offline unit test DNS")
            })
            .certificatePinner(
                CertificatePinner.Builder()
                    .add("api.example.com", "sha256/AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=")
                    .build(),
            )
            .addInterceptor(HttpEngineInterceptor.Builder().setOnIntercept(beforeAuditor).build())
            .addInterceptor { chain ->
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body("ok".toResponseBody())
                    .build()
            }
            .build()

        val afterAuditor = FallbackAuditInterceptor()
        val afterClient = OkHttpClient.Builder()
            .certificatePinner(
                CertificatePinner.Builder()
                    .add("api.example.com", "sha256/AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=")
                    .build(),
            )
            .addInterceptor(HttpEngineInterceptor.Builder().setOnIntercept(afterAuditor).build())
            .addInterceptor { chain ->
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body("ok".toResponseBody())
                    .build()
            }
            .build()

        val request = Request.Builder().url("https://api.example.com/v1/items").build()
        beforeClient.newCall(request).execute().close()
        afterClient.newCall(request).execute().close()

        val beforeRollout = beforeAuditor.rolloutSnapshot()
        assertEquals(1, beforeRollout.totalCalls)
        assertEquals(0, beforeRollout.httpEngineCalls)
        assertEquals(1, beforeRollout.fallbackCalls)

        val beforeReasons = beforeAuditor.snapshot()
        assertEquals(3, beforeReasons.size)
        assertEquals(1, beforeReasons["http_engine_unavailable"])
        assertEquals(1, beforeReasons["custom_dns"])
        assertEquals(1, beforeReasons["certificate_pinning"])

        val afterRollout = afterAuditor.rolloutSnapshot()
        assertEquals(1, afterRollout.totalCalls)
        assertEquals(0, afterRollout.httpEngineCalls)
        assertEquals(1, afterRollout.fallbackCalls)

        val afterReasons = afterAuditor.snapshot()
        assertEquals(2, afterReasons.size)
        assertNull(afterReasons["custom_dns"])
        assertEquals(1, afterReasons["http_engine_unavailable"])
        assertEquals(1, afterReasons["certificate_pinning"])
    }
}
