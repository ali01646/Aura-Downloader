# Aura Downloader

Aura Downloader is an Android app for downloading online audio and video with [yt-dlp](https://github.com/yt-dlp/yt-dlp). It provides a native interface for configuring downloads and managing them on an Android device.

## Requirements

- Android Studio with Android SDK 36
- JDK 17
- An Android device or emulator running Android 7.0 (API 24) or newer

The Gradle wrapper downloads Gradle 8.13 when needed.

## Build

Open this project in Android Studio and let Gradle sync, then choose a build variant. The app defines three product flavors: `github`, `foss`, and `izzy`.

You can also build from a terminal:

```powershell
.\gradlew.bat assembleGithubDebug
```

To install the GitHub debug variant on a connected device or emulator:

```powershell
.\gradlew.bat installGithubDebug
```

Replace `Github` with `Foss` or `Izzy` to build another flavor.

## Project layout

- `app/` — Android application source, resources, and flavor-specific dependencies
- `gradle/` — Gradle wrapper configuration
- `scripts/` — project helper scripts

The Android application uses the package name `com.deniscerri.ytdl` and supports Android API 24 and newer.
