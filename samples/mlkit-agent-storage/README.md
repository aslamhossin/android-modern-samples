# Agent session storage regression sample

This standalone Kotlin/JVM example tests the file layer used by the [Android AgentSessionStore example](https://gist.github.com/aslamhossin/d4dd20ef86d4adbcbe006d2efef75263). It runs without AICore or an Android device. It does not implement the SDK or encryption.

From this directory with Kotlin and a JDK installed:

```sh
kotlinc SessionFiles.kt SessionFilesTest.kt -include-runtime -d sessions.jar
java -jar sessions.jar
```

The old staging path for abc collided with the saved path for .tmp_abc. This example reserves .session for committed data and creates unique .pending files. It tests replacement, cancellation leftovers, invalid IDs, concurrent instances, deletion failure and clearing. Do not sweep legacy .tmp_*.session files by prefix.

Use only encrypted bytes in a private, account-specific directory on case-sensitive storage. Android integration requires API 26+ for java.nio.file. Serialize logout with new turns and verify recovery after key or account changes. The lock is process-local and the filesystem must support atomic moves. Run blocking work off the UI thread.
