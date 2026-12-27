package dev.aslamhossin.samples.okhttphttpengine

import android.content.Context
import com.google.net.okhttphttpengine.Config
import com.google.net.okhttphttpengine.HttpEngineInterceptor
import com.google.net.okhttphttpengine.InterceptionLogger
import com.google.net.okhttphttpengine.UnsupportedReason
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

/**
 * Builds an OkHttpClient that routes supported requests through Android's
 * platform HttpEngine stack (API 34+ or API 31-33 with S extension 7+)
 * and falls back to standard OkHttp when a request or client option is
 * incompatible.
 *
 * Artifact: com.google.net:okhttp-httpengine:1.0.0-alpha01 (Alpha)
 */
object HttpEngineClientFactory {

    @Volatile
    private var initialized = false

    fun create(
        context: Context,
        appInterceptors: List<Interceptor> = emptyList(),
        enableVerboseLogging: Boolean = false,
        onFallback: (url: String, reasons: Set<UnsupportedReason>) -> Unit = { _, _ -> },
    ): OkHttpClient {
        if (!initialized) {
            synchronized(this) {
                if (!initialized) {
                    Config.setContext(context.applicationContext)
                    initialized = true
                }
            }
        }

        val httpEngineInterceptor = HttpEngineInterceptor.Builder()
            .setOnIntercept { interception ->
                if (enableVerboseLogging) {
                    InterceptionLogger.logToLogcat(interception)
                }
                val reasons = interception.unsupportedReasons
                if (reasons.isNotEmpty() || !interception.useHttpEngine) {
                    onFallback(interception.chain.request().url.toString(), reasons)
                }
            }
            .build()

        return OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .apply {
                // Keep auth, header, and retry interceptors BEFORE HttpEngineInterceptor.
                // Any app interceptor added after it is bypassed on HttpEngine requests.
                appInterceptors.forEach(::addInterceptor)
            }
            .addInterceptor(httpEngineInterceptor)
            .build()
    }
}
