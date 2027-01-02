# Android Modern Samples

Runnable, CI-compiled Android and Jetpack Compose reference implementations backing technical articles by **Aslam Hossin** — Senior Android Engineer at Rakuten (Tokyo) with 9+ years of Android/KMP experience, currently open to Senior Android, Mobile Platform & AI Workflow roles worldwide (no location preference) ([Medium](https://medium.com/@aslam.iit.ju41) · [LinkedIn](https://www.linkedin.com/in/aslamhossin/) · [Portfolio](https://aslamhossin.github.io)).

## Release Radar Index

| Module | Maven Artifact & Version | Verdict | Key APIs Proven | Medium Article |
| :--- | :--- | :--- | :--- | :--- |
| [`:samples:androidx-web-compose`](samples/androidx-web-compose) | `androidx.web:web-compose:1.0.0-alpha02` | 🟡 Experiment | `retainWebContent`, `WebSurface`, `WebFeature`, `WebViewBridge`, `WebChromeClientBridge` | [*Goodbye AndroidView WebView: Inside Jetpack’s Official androidx.web-compose*](https://medium.com/@aslam.iit.ju41/7d80aaa76a14) |
| [`:samples:androidx-biometric-compose`](samples/androidx-biometric-compose) | `androidx.biometric:biometric-compose:1.4.0` | 🟢 Ship Now | `rememberAuthenticationLauncher`, `AuthenticationRequest.biometricRequest`, `Strength.Class3` / `Class2`, `CustomFallbackSelected` | [*Biometric Compose 1.4.0 Is Stable: Zero-Boilerplate Auth Tested on Android*](https://medium.com/@aslam.iit.ju41/eb6eec13c1a9) |
| [`:samples:androidx-adaptive-compose`](samples/androidx-adaptive-compose) | Compose BOM `2026.03.01` + Material 3 | 🟢 Ship Now | `AdaptiveLayoutPolicy`, `WidthClass`, `FoldPosture`, `rememberSaveable`, `resizeableActivity` | Google Play Adaptive App Quality (Tier 1–3) |
| [`:samples:okhttp-httpengine`](samples/okhttp-httpengine) | `com.google.net:okhttp-httpengine:1.0.0-alpha01` | 🟡 Experiment | `Config.setContext`, `HttpEngineInterceptor.Builder`, `InterceptionLogger`, 14 `UnsupportedReason` cases (`compileSdk 37`) | [*okhttp-httpengine alpha01: Catch Silent OkHttp Fallbacks* (ProAndroidDev)](https://proandroiddev.com/okhttp-httpengine-alpha01-catch-silent-okhttp-fallbacks-23522ec813fc) |
| [`:samples:media3-ui-compose`](samples/media3-ui-compose) | `androidx.media3:media3-ui-compose:1.12.0-rc02` | 🟡 RC | `Player`, `PlayerDefaults.*Controls` (no `visible`), `rememberCuesState`, `@androidx.annotation.OptIn`, `65520` buffer size (`compileSdk 37`) | *Week of Jan 4, 2027 (Wed Jan 6)* |
| [`:samples:androidx-core-pip`](samples/androidx-core-pip) | `androidx.core:core-pip:1.0.0-beta01` | 🟡 Beta | `VideoPlaybackPictureInPicture`, `PictureInPictureDelegate.Event`, `enablePipOnAppSwitch`, `ContentPipCallback` (`compileSdk 37`) | *Week of Jan 4, 2027 (Fri Jan 8)* |
| [`:samples:mlkit-genai-speech`](samples/mlkit-genai-speech) | `com.google.mlkit:genai-speech-recognition:1.0.0-beta1` | 🟡 Beta | `SpeechRecognition.getClient`, `checkStatus`/`download`/`warmup`, `AudioSource.fromPfd` streaming, `WordTiming`, `ErrorResponse.e` | *Week of Jan 4, 2027 (Sun Jan 10)* |

## Build & Verify All Modules

```bash
./gradlew :samples:androidx-web-compose:assembleDebug :samples:androidx-web-compose:testDebugUnitTest :samples:androidx-biometric-compose:assembleDebug :samples:androidx-biometric-compose:testDebugUnitTest :samples:androidx-adaptive-compose:assembleDebug :samples:androidx-adaptive-compose:testDebugUnitTest :samples:okhttp-httpengine:assembleDebug :samples:okhttp-httpengine:testDebugUnitTest :samples:media3-ui-compose:assembleDebug :samples:media3-ui-compose:testDebugUnitTest :samples:androidx-core-pip:assembleDebug :samples:androidx-core-pip:testDebugUnitTest :samples:mlkit-genai-speech:assembleDebug :samples:mlkit-genai-speech:testDebugUnitTest :samples:mlkit-genai-speech:lintDebug :samples:mlkit-agent-storage:test
```

## Agent storage regression test

[`:samples:mlkit-agent-storage`](samples/mlkit-agent-storage) runs JUnit 4 file-store tests for session ID collisions, concurrent access, and failed cleanup as part of the Gradle build and Android CI.
