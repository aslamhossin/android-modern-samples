# Agent session storage regression sample

Gradle-wired Kotlin/JVM module testing the file layer used by the [Android AgentSessionStore example](https://gist.github.com/aslamhossin/d4dd20ef86d4adbcbe006d2efef75263). It runs in Android CI without AICore or an Android device and does not implement the SDK or encryption.

## Verify

```bash
./gradlew :samples:mlkit-agent-storage:test
```

The old staging path for `abc` collided with the saved path for `.tmp_abc`. This module reserves `.session` for committed data and creates unique `write-*.pending` files. JUnit 4 tests verify collision isolation, atomic replacement, stale-file cleanup, ID validation, concurrent write and sweep safety, single deletion, cleanup error propagation, and full clearing. Do not sweep legacy `.tmp_*.session` files by prefix.

Use only encrypted bytes in a private, account-specific directory on case-sensitive storage. Android integration requires API 26+ for `java.nio.file`. Serialize logout with new turns and verify recovery after key or account changes. The lock is process-local and the filesystem must support atomic moves. Run blocking work off the UI thread.
