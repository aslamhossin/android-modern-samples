# Adaptive Compose Sample (Google Play Adaptive App Quality Tiers 1–3)

Reference implementation for responsive Jetpack Compose layouts, foldable postures, and state continuity (`rememberSaveable`, `resizeableActivity="true"`, breakpoint policy) aligned with Google Play's Adaptive App Quality guidelines.

## What It Demonstrates

- Canonical `Compact` (`<600dp`), `Medium` (`600–839dp`), and `Expanded` (`>=840dp`) width-class classification (`AdaptiveLayoutPolicy`)
- Foldable book posture (`HALF_OPENED_BOOK`) dual-pane switching
- Configuration-safe selection, posture, and draft input preservation (`rememberSaveable`)
- Pure Kotlin unit tests (`AdaptiveLayoutPolicyTest`) covering breakpoints, posture transitions, and quality tier rules

## Verify Locally

```bash
./gradlew :samples:androidx-adaptive-compose:assembleDebug :samples:androidx-adaptive-compose:testDebugUnitTest
```
