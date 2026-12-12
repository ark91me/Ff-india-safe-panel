# REX Android 13 crash-fix update

Changes:
- Builds the Activity UI before requesting Android 13 notification permission.
- Adds safe error handling for opening overlay settings and starting the panel service.
- Handles overlay creation failure without crashing the process.
- Sets target SDK to 33 for this Android 13-focused starter build.

Build with Android Studio and JDK 17: Sync Gradle, then Build > Build APK(s).

If it still crashes, send the Logcat `FATAL EXCEPTION` block and its `Caused by` lines. The exact runtime cause cannot be confirmed from a crash description alone.
