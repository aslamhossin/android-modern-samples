# `:samples:media3-ui-compose`

**Verdict:** 🟡 **RC** (`androidx.media3:media3-ui-compose:1.12.0-rc02` & `media3-ui-compose-material3:1.12.0-rc02`, Dec 21, 2026)

Compose video player sample using Media3 1.12.0's animated `Player` control slots, removed `visible` params on `PlayerDefaults.*Controls`, and custom `subtitles` slot via `rememberCuesState`. Requires **`compileSdk 37`**, `minSdk 24+`, and **`@androidx.annotation.OptIn`** (not Kotlin's `@OptIn`) for Media3's `@UnstableApi` and `@ExperimentalApi`.

## APIs Verified
- `Player` (`@ExperimentalApi` overload with `showControls`)
- `PlayerDefaults.TopControls`, `CenterControls`, `BottomControls`, `ErrorOverlay`
- `rememberCuesState(player)` + `C.DEFAULT_BUFFER_SEGMENT_SIZE == 65_520`

## Build & Test

```bash
./gradlew :samples:media3-ui-compose:assembleDebug :samples:media3-ui-compose:testDebugUnitTest
```

The text-only caption example raises the bottom inset while controls are visible. The example values are illustrative. Measure your actual controls and window insets, and test large fonts, bitmap captions, protected playback and HDR on supported hardware.
