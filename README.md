# Android Modern Samples

Runnable, CI-compiled Android and Jetpack Compose reference implementations backing technical articles by **Aslam Hossin** — Senior Android Engineer at Rakuten (Tokyo) with 9+ years of Android/KMP experience, currently open to Senior Android, Mobile Platform & AI Workflow roles worldwide (no location preference) ([Medium](https://medium.com/@aslam.iit.ju41) · [LinkedIn](https://www.linkedin.com/in/aslamhossin/) · [Portfolio](https://aslamhossin.github.io)).

## Release Radar Index

| Module | Maven Artifact & Version | Verdict | Key APIs Proven | Medium Article |
| :--- | :--- | :--- | :--- | :--- |
| [`:samples:androidx-web-compose`](samples/androidx-web-compose) | `androidx.web:web-compose:1.0.0-alpha02` | 🟡 Experiment | `retainWebContent`, `WebSurface`, `WebFeature`, `WebViewBridge`, `WebChromeClientBridge` | [*Goodbye AndroidView WebView: Inside Jetpack’s Official androidx.web-compose*](https://medium.com/@aslam.iit.ju41/7d80aaa76a14) |
| [`:samples:androidx-biometric-compose`](samples/androidx-biometric-compose) | `androidx.biometric:biometric-compose:1.4.0` | 🟢 Ship Now | `rememberAuthenticationLauncher`, `AuthenticationRequest.biometricRequest`, `Strength.Class3` / `Class2`, `CustomFallbackSelected` | [*Biometric Compose 1.4.0 Is Stable: Zero-Boilerplate Auth Tested on Android*](https://medium.com/@aslam.iit.ju41/eb6eec13c1a9) |
| [`:samples:androidx-adaptive-compose`](samples/androidx-adaptive-compose) | Compose BOM `2026.03.01` + Material 3 | 🟢 Ship Now | `AdaptiveLayoutPolicy`, `WidthClass`, `FoldPosture`, `rememberSaveable`, `resizeableActivity` | Google Play Adaptive App Quality (Tier 1–3) |

## Build & Verify All Modules

```bash
./gradlew :samples:androidx-web-compose:assembleDebug :samples:androidx-web-compose:testDebugUnitTest :samples:androidx-biometric-compose:assembleDebug :samples:androidx-biometric-compose:testDebugUnitTest :samples:androidx-adaptive-compose:assembleDebug :samples:androidx-adaptive-compose:testDebugUnitTest
```
