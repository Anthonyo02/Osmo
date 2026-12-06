# ATA Osmo Camera

Android prototype targeting Redmi Note 8 Pro (Android 9+).

## Build

GitHub Actions builds a debug APK on every push to `main`. Download it from the workflow run's **Artifacts** section (`ATA-Osmo-Camera-debug`).

Local build: `gradle assembleDebug` with JDK 17 and Gradle 8.9.

## Current functionality

- Full-screen landscape video player.
- Configurable RTSP/HTTP stream URL.
- Connect and stop playback controls.

## Important DJI Action 4 compatibility note

This is an initial generic RTSP viewer, not yet a verified DJI Action 4 Wi-Fi client. DJI's Action 4 Wi-Fi live-view/control protocol is not exposed as a documented standard RTSP endpoint. The example URL in the app is illustrative only. A real DJI integration requires a verified stream/protocol or supported SDK/API and testing against the camera firmware.
