# AI PET Companion (v0.1)

Android floating companion starter project.

## Features
- Floating draggable pet bubble (Android overlay permission required).
- Chat UI connected to the Termux Flask service at `127.0.0.1:8765`.
- Vietnamese speech input through Android speech recognition.
- Vietnamese text-to-speech where the device has a Vietnamese voice installed.
- Stores conversation memory on the Termux Flask server (the existing `brain.py`).

## Requirements
- Android 8.0+ (API 26+); designed to run on Android 12.
- Termux running `python brain.py` on the same phone.
- Internet access for the Beeknoee API.

## Build APK
GitHub Actions builds the debug APK on push or manual workflow dispatch.
The workflow uses JDK 17, Android SDK and Gradle 8.9.

## Important
- The APK does not contain the Beeknoee API key.
- `127.0.0.1` refers to the same Android device. Keep the Termux Flask server running.
- Grant "Display over other apps" permission to enable the floating bubble.
- This first version uses a lightweight emoji mascot as the visual placeholder. The 3D animated character is the next visual upgrade.
- Proactive greeting runs every 30 minutes only while the floating service is running; it requires the `/proactive` endpoint in `brain.py`.
