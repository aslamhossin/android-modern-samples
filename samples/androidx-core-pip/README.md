# `:samples:androidx-core-pip`

**Verdict:** 🟡 **Beta** (`androidx.core:core-pip:1.0.0-beta01`, Dec 16, 2026)

Unified Jetpack Picture-in-Picture sample combining `VideoPlaybackPictureInPicture` (`ViewBoundsTracker` + background `Executor`) and `enablePipOnAppSwitch` Content PiP fallback callbacks. Requires **`compileSdk 37`** and **AGP 9.2+ / Gradle 9.4+**.

## APIs Verified
- `VideoPlaybackPictureInPicture` & `PictureInPictureDelegate.Event` (6 constants)
- `ComponentActivity.enablePipOnAppSwitch` / `disablePipOnAppSwitch`
- `ContentPipCallback` & `ContentPipCallback.FinishReason` (`UNKNOWN`, `DISMISSED`, `RESTORED`)

## Build & Test

```bash
./gradlew :samples:androidx-core-pip:assembleDebug :samples:androidx-core-pip:testDebugUnitTest
```
