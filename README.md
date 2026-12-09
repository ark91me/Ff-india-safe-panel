# FF India Safe Panel V2

A small Android Studio starter project for a user-controlled floating gaming dashboard and game launcher.

> **Important:** This is a community/unofficial companion app, not an official Garena product. It does not modify Free Fire game data or provide cheats.

## Features

- User-enabled Android floating overlay
- Drag the blue header to move the overlay
- Minimize/expand and close controls
- Remembers the last overlay position
- Sensitivity profile labels (informational only; they do not change in-game sensitivity)
- Local HUD/sensitivity notes
- Manual shot and headshot counters
- Battery and available RAM display
- Launches the installed game through Android's package launch intent

## Not included

- Enemy ESP or wall tracking
- Aim-lock, aimbot, or automated firing
- Game-memory modification
- Anti-cheat bypass or ban-evasion features

## Build locally

1. Install Android Studio with Android SDK Platform 35.
2. Open this repository as a project.
3. Allow Gradle sync to complete.
4. Select **Build → Build Bundle(s) / APK(s) → Build APK(s)**.

The debug APK is generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Build using GitHub Actions

1. Create a new GitHub repository.
2. Upload/push all files from this project to the repository's `main` branch.
3. Open the repository's **Actions** tab.
4. Select **Build Android APK** and run it with **Run workflow**, or push a commit.
5. When the workflow finishes successfully, open the workflow run.
6. Download the `FFIndiaSafePanelV2-debug-apk` artifact.

GitHub Actions builds the APK automatically and stores it as a downloadable workflow artifact.

## Configuration notes

- The launcher currently looks for package ID `com.dts.freefireth`. If the official game installed on your device uses another package ID, update `gamePackage` in `MainActivity.kt`.
- Android requires the user to grant **Display over other apps** permission before the overlay can appear.
- FPS is not reliably available to ordinary third-party overlay apps, so the dashboard does not fabricate an FPS reading.
- Test on a spare device/profile before relying on the app.

## Project structure

```text
FFIndiaSafePanelV2/
├── .github/
│   └── workflows/
│       └── build-apk.yml
├── app/
│   ├── build.gradle
│   └── src/main/
│       ├── AndroidManifest.xml
│       └── java/com/example/ffindiasafepanel/
│           ├── MainActivity.kt
│           └── OverlayService.kt
├── .gitignore
├── LICENSE
├── build.gradle
├── gradle.properties
└── settings.gradle
```

## License

MIT. See [LICENSE](LICENSE).
