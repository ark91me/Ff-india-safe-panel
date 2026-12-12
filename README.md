# REX Gaming Companion

A standalone Android floating companion panel with a draggable glass-style window and a five-hour session timer.

## Included
- Kotlin Android project
- Android overlay permission flow
- Draggable floating panel
- Companion-only switches
- Five-hour automatic session shutdown
- Persistent foreground-service notification

## Safety and scope
This app does not inspect, modify, hook, automate, or inject into Free Fire India. It does not implement aim assistance, enemy tracking, wallhacks, anti-cheat evasion, or modified game files. Switches only represent local companion UI states.

## Build
1. Open this folder in Android Studio (Giraffe or newer recommended).
2. Allow Gradle sync to complete.
3. Build > Build Bundle(s) / APK(s) > Build APK(s).
4. Install the APK on your own Android device.
5. Open REX and grant "Display over other apps" permission.
6. Tap "Enable Floating REX Panel".

## Notes
- The project targets SDK 35 and requires Android Studio with a compatible JDK (17).
- The five-hour timer runs while the foreground service remains active. Android may stop services under battery restrictions; test on your device.
- This is starter source code, not a precompiled APK.
