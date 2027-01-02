# `:samples:mlkit-genai-speech`

**Verdict:** 🟡 **Beta** (`com.google.mlkit:genai-speech-recognition:1.0.0-beta1`, Dec 8, 2026)

On-device streaming speech recognition sample covering `checkStatus()` -> `download()` -> `warmup()` -> `startRecognition()`, `WordTiming` (coerced safely to `STREAMING` only), and cold `channelFlow` `ParcelFileDescriptor` streaming via `AudioSource.Mode.STREAMING` with nonblocking writes and cancellation checks. Supply nonblocking chunks. Test cancellation with a stalled reader and stop upstream capture separately.

## APIs Verified
- `SpeechRecognition.getClient`, `speechRecognizerOptions`, `speechRecognizerRequest`
- `SpeechRecognizerResponse` (`PartialTextResponse`, `FinalTextResponse`, `AudioLevelResponse`, `CompletedResponse`, `ErrorResponse.e`, `WordTiming`)
- `AudioSource.fromPfd(..., AudioSource.Mode.STREAMING, audioFormat)`

## Build & Test

```bash
./gradlew :samples:mlkit-genai-speech:assembleDebug :samples:mlkit-genai-speech:testDebugUnitTest
```
