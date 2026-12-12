# `:samples:androidx-web-compose`

Side-by-side comparison showing why `androidx.web:web-compose:1.0.0-alpha02` replaces fragile `AndroidView { WebView(it) }` wrappers in Jetpack Compose:

1. **Runtime feature gate (`WebFeature.isFeatureSupported`):** Verifies both `WebFeature.WEB_CONTENT` and `WebFeature.WEB_SURFACE` before attaching `WebSurface`, falling back cleanly on outdated WebView builds.
2. **State survival (`retainWebContent`):** Decouples the `WebContent` browser session from `WebContentView` so rotation, fold/unfold, or switching tabs does not wipe page state.
3. **Explicit Compose sizing (`Modifier.fillMaxSize()`):** `WebSurface` has no intrinsic size—always supply size constraints via `Modifier`.
4. **Scoped WebView escape hatch (`WebViewBridge` + `WebChromeClientBridge`):** Wires `WebViewClient`, `WebChromeClient`, and persisted JS interfaces cleanly via `bridgeFactory`, `bridgeUpdate`, and `bridgeRelease`.

## Verify Locally

```bash
./gradlew :samples:androidx-web-compose:assembleDebug :samples:androidx-web-compose:testDebugUnitTest
```
