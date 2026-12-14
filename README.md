# Fair Rummy - Android WebView App

This repository contains the Android Studio project and GitHub Actions workflow for building the Fair Rummy Android APK.

## App details

- App name: Fair Rummy
- Android package/application ID: `com.games.fairrummy`
- Start URL: `https://onlineexamvzm25.github.io/fairgamesind/`
- Orientation: Landscape
- Build type in the current workflow: Debug APK

## Build an APK using GitHub Actions

1. Open the repository's **Actions** tab.
2. Select **Build Fair Rummy APK**.
3. Click **Run workflow** and confirm.
4. Wait for the workflow to complete successfully.
5. Open the completed workflow run and download the `FairRummy-APK` artifact.
6. Extract the downloaded artifact ZIP to obtain the APK.

The workflow is manually triggered (`workflow_dispatch`). It validates the Android manifest, builds with JDK 17 and Gradle 8.7, and uploads the Debug APK as a workflow artifact. It does not currently create a GitHub Release.

## Project files

- `.github/workflows/build-apk.yml` - GitHub Actions APK build workflow
- `app/` - Android application source, manifest and resources
- `build.gradle`, `settings.gradle`, `gradle.properties` - Gradle project configuration

## Important update compatibility note

Keep `applicationId` (`com.games.fairrummy`) unchanged. To update an app already installed on users' phones, the new APK must also be signed with the same signing key as the installed APK. The current workflow builds a Debug APK; do not assume it is compatible with a previously distributed signed Release APK unless its signing identity matches.
