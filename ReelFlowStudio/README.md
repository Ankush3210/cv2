# ReelFlow Studio

An original Android video player starter project using Java 17, AndroidX, Material 3 and Media3 ExoPlayer 1.5.1.

## Project configuration
- Package: `com.ankush.reelflow`
- minSdk 24 / targetSdk 35 / compileSdk 35
- Java 17
- Media3 ExoPlayer + Media3 UI 1.5.1

## Open and build
1. Extract the ZIP.
2. Open the `ReelFlowStudio` folder in Android Studio (Ladybug or newer recommended).
3. Allow Gradle sync and install the Android SDK Platform 35 if prompted.
4. Connect an Android device or start an emulator and run the `app` configuration.

The repository includes a GitHub Actions workflow at `.github/workflows/build-apk.yml`. Push the project to GitHub and run the workflow (or push to `main`/`master`) to build and upload `app-debug.apk` as an artifact.

## Included functionality
- Device video folder discovery through MediaStore.
- Folder video listing and playback.
- Media3 ExoPlayer playback with standard controller.
- Horizontal swipe seeking; vertical left-side brightness and right-side volume gestures.
- Audio track selection, external subtitle file selection (SRT/VTT/SSA/ASS MIME handling), subtitle off, and playback speed.
- Recent playback position persistence in SQLite.
- Appearance setting (system/light/dark).
- Adaptive launcher icon and raster launcher icons for legacy density targets.

## Important implementation notes
- Android's scoped-storage permission flow is used; this app does not request broad file-system access.
- External subtitle support depends on the subtitle format/codec supported by Media3 and the selected media.
- Track selection shows supported audio tracks exposed by the active Media3 renderer. Some containers expose only one track.
- The current UI is a functional foundation, not a finished commercial player: the recent-history table currently persists positions but does not yet have a dedicated history screen; the action dock is intentionally compact; there is no custom subtitle styling/editor, video thumbnail extraction, folder pinning, or in-app diagnostics screen.
- Build verification must be performed in Android Studio or GitHub Actions. This generated source package has not been run through a remote Android Gradle build in this environment.
