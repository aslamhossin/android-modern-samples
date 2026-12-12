# Android Modern Samples

Runnable, CI-compiled Android and Jetpack Compose reference implementations backing technical articles by [@aslam.iit.ju41](https://medium.com/@aslam.iit.ju41).

## Modules

| Module | Topic | Key APIs | Article |
| :--- | :--- | :--- | :--- |
| [`:samples:androidx-web-compose`](samples/androidx-web-compose) | Official Jetpack Compose Web integration (`1.0.0-alpha02`) | `retainWebContent`, `WebSurface`, `WebFeature`, `WebViewBridge`, `WebChromeClientBridge` | *Goodbye `AndroidView { WebView }`: Inside Jetpack’s Official `androidx.web-compose`* |

## Build & Verify

```bash
./gradlew :samples:androidx-web-compose:assembleDebug :samples:androidx-web-compose:testDebugUnitTest
```
