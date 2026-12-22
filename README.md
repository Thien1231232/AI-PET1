# AI PET Companion v0.2

Android companion starter project for Android 12+.

## Included
- Floating draggable mascot overlay with the included AI PET artwork.
- Chat UI connected to the Termux Flask service at `127.0.0.1:8765`.
- Vietnamese speech input using Android speech recognition.
- Vietnamese text-to-speech when a Vietnamese voice is installed.
- Proactive greeting request every 30 minutes while the floating service is active.
- GitHub Actions workflow to build a debug APK.

## Important limitations
- The mascot artwork is a static image in this version, not a rigged/animated 3D model yet.
- Keep `python brain.py` running in Termux on the same phone.
- The APK does not contain the Beeknoee API key.
- Android may restrict background services; keep the app/service active while testing.

## Build
Push to `main` or run the `Build AI PET APK` workflow manually.
Download `AI-PET-debug-apk` from a successful GitHub Actions run.
