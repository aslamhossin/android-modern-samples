# `:samples:mlkit-genai-speech`

**Verdict:** 🟡 **Beta** (`com.google.mlkit:genai-speech-recognition:1.0.0-beta1`, Dec 8, 2026)

On-device streaming speech recognition sample covering `checkStatus()` -> `download()` -> `warmup()` -> `startRecognition()`, `WordTiming`, and `ParcelFileDescriptor` streaming via `AudioSource.Mode.STREAMING` with proper `closeWithError` and `.onCompletion { source.close() }` cleanup.

## APIs Verified
- `SpeechRecognition.getClient`, `speechRecognizerOptions`, `speechRecognizerRequest`
- `SpeechRecognizerResponse` (`PartialTextResponse`, `FinalTextResponse`, `AudioLevelResponse`, `CompletedResponse`, `ErrorResponse.e`, `WordTiming`)
- `AudioSource.fromPfd(..., AudioSource.Mode.STREAMING, audioFormat)`

## Build & Test

```bash
./gradlew :samples:mlkit-genai-speech:assembleDebug :samples:mlkit-genai-speech:testDebugUnitTest
```
