# Android Commander

**Connect · Control · Diagnose**

Android Commander is an independent, unofficial Android application for authorized remote access to your own Android device using Termux, wireless ADB and Desktop Commander Remote.

**Status:** experimental [0.9.10-beta prerelease](https://github.com/silkiengamer-oss/Android-Commander/releases/tag/v0.9.10-beta). Android 11+; the real GitHub download and in-place upgrade from 0.9.9 to 0.9.10 were verified on one REDMAGIC running Android 16. Other manufacturers and fresh installations require testing.

[Español](README.es.md) · [Security](SECURITY.md) · [Build and release](RELEASE.md)

## Features
- Guided Termux setup and automatic dependency installation.
- Local wireless ADB reconnection, targeted ADB-only repair and Quick Settings guidance.
- User-initiated start and stop of a Desktop Commander session.
- Local connection checks, battery, memory, storage and thermal diagnostics.
- Spanish and English interface, optional time-limited status notices.
- Automatic update checks against the official GitHub repo by default, with APK downloads requiring approval, with package, signing certificate and version checks before saving; previously downloaded updates can be verified again from Settings.

## Installation
1. Download the signed APK from this project's Releases (the latest public experimental prerelease is 0.9.10-beta). Existing compatible signed installations can use the in-app update check. Android may ask you to allow installation from the selected source.
2. Install official Termux from F-Droid: https://f-droid.org/packages/com.termux/
3. Open Android Commander > Setup and follow every step. The first Termux integration command must be pasted manually, and RUN_COMMAND must be granted.
4. Set Termux battery usage to Unrestricted / Don't optimize, allow background activity and notifications. Vendor-specific restrictions may also need adjustment.
5. Enable Developer options and wireless debugging. Pair locally using the Android-generated code. Do not share it.
6. Start Android Commander and complete the Desktop Commander account authorization if requested.

Remote access does not start at boot. When finished, stop the session, disable wireless debugging, and revoke the device from the Desktop Commander device manager if necessary.

## Limitations
Termux is required. The app does not bypass Android's security controls. The RDC indicator checks the local process, not remote server connectivity. The alternative ADB tile opens settings rather than toggling debugging. Native FPS are not measured. Online updates need a configured public repository. Detection, download, matching APK digest and in-place installation were verified once on REDMAGIC Android 16. Physical-device receipt recheck before installation, corrupted/interrupted downloads and other devices still need additional testing.

## Third-party components
The application uses Android's platform APIs and installs Node.js, Android platform tools and @wonderwhy-er/desktop-commander@0.3.4 through their respective distribution channels. These are not bundled in the APK and retain their own licenses. Desktop Commander is an independent project: https://github.com/wonderwhy-er/DesktopCommanderMCP

No affiliation with Android, Termux or Desktop Commander is claimed.
