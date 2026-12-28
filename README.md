# Muse Multi Account (unofficial)

Android app scaffold for up to five independent Muse AI WebView sessions.

## Included
- Five account slots, each in a separate Android process with a unique WebView data directory suffix.
- Renameable local account labels.
- Opens `https://muse.ai/` directly; credentials are entered by the user on the official site.
- Optional HTTP/HTTPS proxy override when supported by Android System WebView.
- No credential scraping, token export, or remote account storage.

## Important limitations
- This is an independent implementation, not a copy of the supplied APK.
- Proxy support here is a WebView HTTP proxy setting. It is **not** an Xray/VPN client and does not include VLESS/VMess/Trojan configuration.
- WebView's proxy override support depends on the installed Android System WebView version.
- The app currently offers five fixed isolated slots. Data is local to the app and is removed if app data is cleared/uninstalled.
- Muse may change its website or terms; multi-account use must comply with Muse's terms.

## Build
Open this folder in Android Studio (Giraffe or newer), install Android SDK Platform 35 and Build Tools, then choose:
Build > Build Bundle(s) / APK(s) > Build APK(s)

Minimum configuration: JDK 17+, Android Gradle Plugin 8.7.3, Kotlin 2.0.21.
