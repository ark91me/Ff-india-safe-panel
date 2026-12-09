# FF India Safe Panel (Android Studio project)

This is a starter Android project, not a compiled APK.

## Features
- Android dashboard app
- User-enabled floating overlay
- Button to launch the installed game using package id `com.dts.freefireth`
- Simple manual session/accuracy dashboard placeholder

## Safety boundaries
No enemy ESP/wall tracking, aim-lock, aimbot, game-memory modification, anti-cheat bypass, or anti-ban evasion is implemented.

## Build
1. Open this folder in Android Studio.
2. Allow Gradle sync (Android Gradle Plugin 8.6.1; compile SDK 35).
3. Build > Build Bundle(s) / APK(s) > Build APK(s).
4. The APK will be generated under `app/build/outputs/apk/debug/`.

The game package id may differ by region/release. If the installed official FF India app uses another package id, update `gamePackage` in `MainActivity.kt`.
