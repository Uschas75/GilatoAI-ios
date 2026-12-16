# GilatoAI Android app — updated interface

This project keeps the original Android/Kotlin and Gemini Live implementation from `GilatoAI-main` and replaces the WebView interface with the supplied `GilatoAI-newInterface` screens.

## Preserved
- Kotlin Android application and WebView setup
- Gemini Live WebSocket connection and backend protocol
- Microphone capture, PCM conversion, and audio playback
- Backend URL and access-code storage through the existing `GilatoSettings` bridge / localStorage fallback
- Existing Gradle configuration and GitHub Actions APK workflow

## Updated interface
- Landing → Connecting → Home
- Home → Practice → Chat
- Settings opens as an overlay over the current screen
- Save Settings validates and stores the backend URL/access code, then closes the overlay
- The close button and scrim dismiss the overlay
- The chat screen has microphone and end controls connected to the original Gemini Live functions
- Tapping the Home connection status opens Chat and starts the voice session

## Build with GitHub
1. Upload the contents of this project to the same GitHub repository, replacing the previous project files.
2. Keep the `.github/workflows/android.yml` workflow.
3. Open the repository's **Actions** tab.
4. Select the Android build workflow and run it (or push a commit to trigger it).
5. Download the generated APK from the workflow run's Artifacts section.

## Backend
The app still expects the existing GilatoAI backend to be deployed and its HTTPS URL configured in Settings. The Gemini API key remains on the backend; do not put it in the Android app.

## iOS build

An initial Swift/WKWebView iOS project is available in [`ios/`](ios/README-iOS.md). GitHub Actions can build the iOS Simulator app and an unsigned iOS device archive on a macOS runner. Physical iPhone installation and TestFlight distribution require Apple code signing; see the iOS README.
