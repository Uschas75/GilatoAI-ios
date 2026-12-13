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


## iOS app (iPhone 17)

An initial native iOS wrapper is included in `ios/`. It uses SwiftUI + `WKWebView` to load the same bundled frontend used by Android, while retaining the existing hosted Node.js/Gemini backend.

### Open and build
1. Open `ios/GilatoAI.xcodeproj` in Xcode on a Mac.
2. Select the **GilatoAI** scheme and an iPhone 17 simulator.
3. For a physical iPhone, select your Apple Developer team under **Signing & Capabilities**. The bundle identifier is `com.gilatoai.app`; change it if that identifier is already registered to another developer.
4. Build and run. On first voice use, iOS asks for microphone permission.
5. In GilatoAI Settings, confirm the deployed HTTPS backend URL and access code (if configured). Settings are stored separately on iOS and Android.

### GitHub build check
The `iOS Simulator Build` workflow builds an unsigned simulator app on GitHub Actions. This verifies compilation but does not create an installable iPhone IPA or perform App Store signing. Device installation and microphone/Gemini testing still require Xcode signing and a physical iPhone.

### Notes
- Android source and its existing workflow are retained unchanged.
- The iOS app uses the Android bundled `index.html` as its frontend source to keep the interface and Gemini protocol shared.
- iOS microphone permission is declared in `Info.plist` and granted through the WebKit media-capture delegate.
- The iOS project has not been built with Xcode in this environment; run the GitHub iOS Simulator Build workflow or build locally on a Mac before device distribution.
