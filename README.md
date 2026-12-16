# Android Commander

**Connect · Control · Diagnose**

Android Commander is an independent, unofficial Android application for authorized remote access to your own Android device using Termux, wireless ADB and Desktop Commander Remote.

**Status:** experimental beta (0.9.10-beta, release candidate in development). Android 11+; 0.9.9 tested on a REDMAGIC running Android 16. Other manufacturers and fresh installations require testing.

[Español](README.es.md) · [Security](SECURITY.md) · [Build and release](RELEASE.md)

## Features
- Guided Termux setup and automatic dependency installation.
- Local wireless ADB reconnection, targeted ADB-only repair and Quick Settings guidance.
- User-initiated start and stop of a Desktop Commander session.
- Local connection checks, battery, memory, storage and thermal diagnostics.
- Spanish and English interface, optional time-limited status notices.
- Automatic update checks against the official GitHub repo by default, with APK downloads requiring approval, with package, signing certificate and version checks before saving; previously downloaded updates can be verified again from Settings.

## Installation
1. Download the signed APK from this project's Releases (the latest public beta is 0.8; 0.9.10 is not published). Android may ask you to allow installation from the selected source.
2. Install official Termux from F-Droid: https://f-droid.org/packages/com.termux/
3. Open Android Commander > Setup and follow every step. The first Termux integration command must be pasted manually, and RUN_COMMAND must be granted.
4. Set Termux battery usage to Unrestricted / Don't optimize, allow background activity and notifications. Vendor-specific restrictions may also need adjustment.
5. Enable Developer options and wireless debugging. Pair locally using the Android-generated code. Do not share it.
6. Start Android Commander and complete the Desktop Commander account authorization if requested.

Remote access does not start at boot. When finished, stop the session, disable wireless debugging, and revoke the device from the Desktop Commander device manager if necessary.

## Limitations
Termux is required. The app does not bypass Android's security controls. The RDC indicator checks the local process, not remote server connectivity. The alternative ADB tile opens settings rather than toggling debugging. Native FPS are not measured. Online updates need a configured public repository; end-to-end testing is pending.

## Third-party components
The application uses Android's platform APIs and installs Node.js, Android platform tools and @wonderwhy-er/desktop-commander@0.3.4 through their respective distribution channels. These are not bundled in the APK and retain their own licenses. Desktop Commander is an independent project: https://github.com/wonderwhy-er/DesktopCommanderMCP

No affiliation with Android, Termux or Desktop Commander is claimed.
