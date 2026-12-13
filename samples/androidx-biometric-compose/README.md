# `:samples:androidx-biometric-compose`

**Verdict:** 🟢 **Ship Now** (`androidx.biometric:biometric:1.4.0` & `androidx.biometric:biometric-compose:1.4.0`, Stable — Dec 2, 2026)

Minimal Jetpack Compose sample showing how `biometric-compose:1.4.0` eliminates `FragmentActivity` / `BiometricPrompt.PromptInfo` boilerplate using `ComponentActivity` and `rememberAuthenticationLauncher`.

## APIs Verified
- `rememberAuthenticationLauncher` (`androidx.biometric.compose`)
- `AuthenticationRequest.biometricRequest` with `Fallback.DeviceCredential` and `Fallback.CustomOption`
- `AuthenticationRequest.Biometric.Strength.Class3` vs `Class2`
- `AuthenticationResult.Success`, `CustomFallbackSelected`, and `Error`
- `BiometricManager.canAuthenticate(...)` capability & enrollment checks

## Build & Test

```bash
./gradlew :samples:androidx-biometric-compose:assembleDebug :samples:androidx-biometric-compose:testDebugUnitTest
```
