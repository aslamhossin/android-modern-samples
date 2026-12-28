# `:samples:okhttp-httpengine`

**Verdict:** 🟡 **Experiment** (`com.google.net:okhttp-httpengine:1.0.0-alpha01`, Alpha, Dec 21, 2026)

Minimal OkHttp + Android platform `HttpEngine` sample showing `Config.setContext`, `HttpEngineInterceptor.Builder`, `InterceptionLogger`, and auditing all 14 `UnsupportedReason` fallback cases. Requires **`compileSdk 37`** (via `okhttp-android:5.5.0`) and **AGP 9.2+ / Gradle 9.4+**.

## APIs Verified
- `Config.setContext(applicationContext)`
- `HttpEngineInterceptor.Builder().setOnIntercept(...)`
- `HttpEngineInterceptor.Interception` (`chain`, `unsupportedReasons`, `useHttpEngine`)
- All 14 `UnsupportedReason` `object` singletons (`internal` constructors)
- `FallbackAuditInterceptor.rolloutSnapshot()` (per-call rollout counts vs multi-label `snapshot()` diagnostic reasons)

## Article
- [okhttp-httpengine alpha01: Catch Silent OkHttp Fallbacks (ProAndroidDev)](https://proandroiddev.com/okhttp-httpengine-alpha01-catch-silent-okhttp-fallbacks-23522ec813fc)

## Build & Test

```bash
./gradlew :samples:okhttp-httpengine:assembleDebug :samples:okhttp-httpengine:testDebugUnitTest
```
