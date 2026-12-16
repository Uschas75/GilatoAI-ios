# GilatoAI iOS project

This is the first native iOS wrapper for the existing GilatoAI Android/WebView app.
It reuses the existing Android app's bundled `index.html` frontend without redesigning its pages. The iOS shell uses Swift + WKWebView and the persistent default WKWebsiteDataStore, so the existing JavaScript storage fallback (`localStorage`) is used on iOS. The Android app and backend files are retained unchanged.

## Build through GitHub Actions from Windows

1. Extract the repository ZIP.
2. Create a new GitHub repository (or use your existing GilatoAI repository).
3. Upload the **contents of the `GilatoAI-main` folder** to the repository root, preserving folders.
4. Open the repository's **Actions** tab.
5. Select **Build GilatoAI for iOS** and choose **Run workflow**. A push changing `GilatoAI/ios/**` also triggers it.
6. When the workflow finishes, open its run and download the `GilatoAI-iOS-builds` artifact.

## What the workflow produces

- `GilatoAI-iOS-Simulator.zip`: simulator `.app` build for automated/simulator validation; it cannot be installed on a physical iPhone.
- `GilatoAI-iOS-unsigned-archive.zip`: unsigned iOS device archive. It proves the device target was compiled, but it is **not installable on an iPhone until code-signed**.

## Physical iPhone / TestFlight

A real iPhone installation or TestFlight release requires Apple code signing: an Apple Developer Program team, an App ID matching the bundle identifier `com.gilatoai.ios`, an Apple Distribution certificate, and a provisioning profile. These credentials must be stored as protected GitHub Actions secrets and used in a separate signing/export workflow. Do not commit certificates, private keys, provisioning profiles, Apple passwords, or API keys to this repository.

## iOS-specific notes

- Minimum deployment target: iOS 15.
- Microphone permission text is configured in `GilatoAI/Info.plist`.
- WKWebView requests native microphone permission before allowing browser `getUserMedia`.
- Gemini Live still connects to the existing HTTPS backend; no Gemini API key is embedded in the iOS app.
- Settings/profile/learning values use WKWebView's persistent localStorage fallback on iOS. Android continues using its existing `GilatoSettings` bridge.
- The first build still needs real-device validation for WebRTC microphone capture, audio routing, Gemini Live playback, and session lifecycle. A successful CI compile does not prove those runtime behaviours.

## Bundle identifier

Current placeholder: `com.gilatoai.ios`. Change it before signing if you want to use a different App ID.

## Build configuration update

The GitHub Actions workflow now installs XcodeGen and generates a standard Xcode project from `project.yml` before building. This avoids relying on the hand-authored project file and uploads diagnostic logs if a build fails.
