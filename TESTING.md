# Beta acceptance tests / Pruebas de aceptación

This checklist applies to Android Commander 0.8.0-beta and future release candidates. A successful build is not proof of runtime compatibility. Perform tests on a device you own or are authorized to manage; never publish pairing codes, credentials, device identifiers, or private logs.

## Current evidence

- Android 16, REDMAGIC: existing installation, local ADB and RDC process status, setup checklist, metrics screen, language switching, APK installation and signature verified.
- GitHub Actions: unsigned source compilation and script syntax checks passed ([run 46354564341](https://github.com/silkiengamer-oss/Android-Commander/actions/runs/46354564341)).
- Local update verifier (UPD-01): selecting the installed 0.8 beta APK correctly returns “La versión no es más reciente” without installing it. The older-version case remains unverified.
- UPD-02: the distribution-signed installation rejected the development-signed 0.8 APK in its local update verifier with “Paquete diferente o firma no coincidente.” No APK was installed.
- Distribution candidate 0.8.0-beta: owner reports successful installation and operation on REDMAGIC Android 16. Installed APK independently verified against the signed distribution candidate (matching SHA-256 and distribution certificate). ADB and RDC connectivity confirmed after installation. Termux was already present. Beta scope assumes Termux is installed and prepared; end-to-end online updates remain unverified.
- Stop/revoke tests must be performed by the device owner or with their explicit approval, because they disconnect remote access.

## Compatibility matrix

| Platform / manufacturer | Clean setup | Start and stop | Reconnect | Updates |
|---|---|---|---|---|
| REDMAGIC, Android 16 | Prepared Termux; in-place installation verified, fresh setup pending | Start/stop/restart observed on 0.9.9 | Wireless debug off/on and reconnect verified on 0.9.9 | GitHub detection, real download, matching saved/installed SHA-256 and in-place 0.9.9→0.9.10 verified; receipt recheck and failures pending |
| Pixel, Android 11–16 | Pending | Pending | Pending | Pending |
| Samsung, Android 11–16 | Pending | Pending | Pending | Pending |
| Xiaomi / POCO, Android 11–16 | Pending | Pending | Pending | Pending |
| Motorola, Android 11–16 | Pending | Pending | Pending | Pending |

These are target test platforms, not claims that every model is supported.

## Test cases

| ID | Action | Expected result |
|---|---|---|
| SET-01 (optional, outside beta release gate) | Launch without Termux | Setup explains the missing prerequisite; no remote session starts. |
| SET-02 | Deny RUN_COMMAND | The app reports missing authorization and does not execute commands. |
| SET-03 | Grant permissions and follow preparation | Components are installed; the preparation checklist reports actual status. |
| ADB-01 | Pair locally using Android's displayed code | User authorization succeeds; connection is reported only when ADB responds. |
| ADB-02 | Disable wireless debugging | The next explicit check reports disconnected or unconfirmed. |
| ADB-03 | Re-enable debugging after port changes | Reconnect using the existing authorized pairing, or report a clear failure. |
| RDC-01 | Start a session manually | RDC process starts and account authorization remains user-controlled. |
| RDC-02 | Stop the session with owner approval | Only the app-managed RDC process stops; a new status check reflects this. |
| RDC-03 | Revoke the device in the RDC manager | Remote access is no longer available; local process status alone is not treated as proof of remote availability. |
| UI-01 | Change Spanish/English and reopen app | Selected interface language persists. |
| UI-02 | Deny notification permission | App remains usable and reports missing permission. |
| UI-03 | Enable notifications and check active session | Status notice appears; it expires without a fresh result. |
| UPD-01 | Select same/older signed APK | Application rejects it as not newer. |
| UPD-02 | Select APK with a different package or certificate | Application rejects it. |
| UPD-03 | Query official repository without releases | No APK offered; no crash. |
| UPD-04 | Download a valid newer release | Package, signature and version checked; manual Android installer required. |
| UPD-05 | Interrupt network download | No incomplete APK published to Downloads. |

## Reporting / Informar de resultados

Report Android version, manufacturer/model, app version, test ID, expected and observed result, and whether the installation is fresh or an upgrade. Remove personal information, pairing codes, credentials and device IDs. Report security concerns privately.

Para informar de un fallo: indica versión de Android, fabricante/modelo, versión de la aplicación, prueba realizada, resultado esperado y resultado real. No adjuntes códigos de vinculación, credenciales ni datos privados.

## 0.9 guided setup acceptance (pending device validation)
- Check the progress bar and next-step action with missing Termux permission, battery optimization enabled, unknown/stale telemetry, missing dependencies and disconnected ADB.
- Confirm the next-step action never starts RDC or grants permissions without user interaction; all original manual controls remain available.
- Check Spanish and English, and manufacturer-specific guidance on REDMAGIC and other available test devices.

## 0.9.1 acceptance
- Verify four navigation tabs in both languages and state preservation on recreation.
- Verify only newer update assets are proposed, with stable builds ordered above beta builds of the same version. Run `UpdateVersionTest` on a JDK.
- Verify Downloads shortcut and setup status refresh on returning from settings.

## 0.9.2 status acceptance
- Run ProbeStateTest and UpdateVersionTest on a JDK. Test returning from Termux after start/stop, and missing permission or interrupted ADB. No old result should be shown as a new verified reading.

## 0.9.3 automatic updates acceptance
- Run AutoUpdatePolicyTest alongside the previous pure Java tests.
- Fresh installation and upgrade from 0.9.2: auto check enabled by default. Launch with network, verify official repo, last successful check and no prompt for older APKs. Reopen and verify throttling.
- Disable auto checks; manual check still works. Switch channel and restore official channel. Test no network, later retry, newer published beta, dismiss prompt, manual download, and Android installer approval.
- Test an update result arriving while the activity is paused, and ensure download does not start without explicit consent. No draft or unsigned artifact should be offered.

## 0.9.4 ADB recovery acceptance
- Enter a six-digit code instead of a port: dialog remains open with specific guidance. Test IP:port, whitespace, invalid port and Cancel.
- Test pairing with the current port and code, and verify a failed manual connection returns nonzero. Verify reconnect succeeds only when the authorized local shell responds.
- Verify ordinary start fails on disconnected ADB; recovery start requires explicit confirmation, leaves ADB authorization unchanged, and can be stopped normally.
- Upgrade from 0.9.3: old scripts replaced on first preparation/start/reconnect, pairing keys and RDC account unchanged. Run all four pure Java tests.

## 0.9.5 connection help acceptance
- Run ConnectionHealthTest and all previous tests.
- Open Diagnostics with Termux absent, denied permission, stale/invalid telemetry, missing preparation, ADB disconnected, RDC-only, ADB-only, and both local checks passing; verify matching guidance and action.
- Copy diagnostic summary and verify it contains no addresses, raw logs, keys or pairing codes. Check English and Spanish. Do not equate local readiness with cloud connectivity.

## 0.9.6 dashboard and telemetry acceptance

- Clean installation without Termux: Home displays missing Termux and unverified checks; the preparation action opens Setup.
- With Termux authorized, test each connection state, and confirm the timestamp and pending label during refresh. Previous data expires after 30 seconds; command dispatch invalidates it immediately. Duplicate and late responses cannot overwrite a newer check.
- Rapidly switch tabs, rotate, background/resume and tap refresh. At most one probe is pending for 20 seconds; no periodic probes in Settings, Setup or background. Live mode is off by default and retains the user's choice. No automatic remote start.
- In portrait, landscape and split-screen, verify system bar insets, button labels and scroll; with system animations disabled, tabs transition without animation.
- On Diagnostics, compare battery, memory, storage and display rate with Android settings. Chart shows a maximum of 45 timestamped readings, no duplicate samples or connecting lines across gaps, labelled temperature scale. Display Hz is not game FPS.
- Confirm upgrades retain pairing and settings; run all six pure Java tests, full Android compile and physical-device acceptance before publication.

## 0.9.7 recovery acceptance

- Run `node tests/FindPortTest.js` and `bash tests/reconnect-test.sh` (isolated mock executables, no real device or network). Also run all six pure Java suites.
- On a real paired handset, toggle wireless debugging off/on and use Reconnect. Verify the last port is reused only if an authorized shell responds; when it changes, try own-device mDNS, local fallback, or the manually entered connection port. Do not enter the pairing port or code as a connection port.
- Test missing or nonresponding ADB, inaccessible ADB server and missing Node.js separately. Repair ADB only and confirm RDC data, ADB keys and any unrelated transport remain unchanged.
- Choose recovery mode without ADB and confirm Node/RDC preparation can complete without installing android-tools. Full start still requires an authorized ADB shell and explicit user approval.
- While reconnect/start is running, repeat the action in another Termux session: the new request should report that one is already in progress. Stop the app-owned session normally and confirm subsequent starts work.
- Simulate restrictive mDNS/network interface access: only confirmed local advertisements are used, and manual connection is always available. Device and manufacturer behaviour remains to be verified.

## 0.9.8 session and update acceptance

- Run `bash tests/session-test.sh` (isolated Node fixture, no real RDC or Android access). Verify cancel-before-preparation and cancel-during-reconnect, one start at a time, confirmed stop, unexpected exit, wakelock release, and rejection of an unrelated PID.
- On the physical device, cancel a pending start in split-screen, stop after a successful start, and try an interrupted connection. Verify the dashboard shows starting/stopping/interrupted/ended as appropriate and does not infer a working remote connection from a local process. No automatic restart after interruption or reboot. While Home/Diagnostics is visible, check that start/stop transitions are polled briefly even when continuous mode is off.
- Upgrade from 0.9.7 with old scripts or a pre-existing app-owned session. Keep the keys and account, and verify that the legacy process is shown as such and can be stopped only when its exact command line matches.
- Run all seven Java suites plus the shell and JS tests. ReleasePolicyTest exercises draft/unuploaded assets, stable/beta selection, size and digest, exact repository/tag/asset URL and redirect hosts, versionName and versionCode mismatch.
- On a disposable signed installation, verify downloaded APK identity, certificate, advertised version and new versionCode; wrong signer, altered bytes, wrong name, incomplete transfer and downgraded APK must be rejected. Check with an actual release asset before distribution.

The install-and-upgrade CI workflow exercises the actual 0.9.7 source followed by the current APK using ephemeral test certificates in an Android API 35 emulator. It verifies Android rejection of the wrong signer and a downgrade; this does not replace testing the online app downloader or a real signed distribution upgrade.

## 0.9.9 release candidate acceptance (pending real-device test)

- Run all eight Java suites, the isolated shell/Node tests and `python3 tests/CandidateTest.py`. Verify the unsigned candidate's version, source commit, APK hash, exact package and alignment.
- On Windows, run the signing helper with `-VerifyOnly`; modified receipt, checksum or APK must be rejected. The original signer must match; test a disposable incorrect signer separately, without accessing distribution credentials. Signing is local and owner-controlled.
- Install a compatible signed build over the previous beta in an emulator with disposable keys, and on a real device with the distribution identity. Confirm preservation of settings, pairing and account data. The 0.9.8 emulator run timed out during Android boot; 0.9.9 records boot diagnostics and remains unverified until the tests execute.
- On a real device, download a newer signed release with consent; the finalized Downloads copy must match the verified APK. Reopen Settings and verify the saved receipt; an unchanged APK can be checked without network. Delete or modify the saved file and recheck: reject and forget its receipt, without deleting user files.
- Rotate or switch apps during a check/download/recheck; ensure no second update job starts. Test channel changes, manual download cancellation, stable-versus-beta filtering, and Android installer confirmation. No automatic installation.

### 0.9.9 Android integration gate

- [GitHub validation 49678314221](https://github.com/silkiengamer-oss/Android-Commander/actions/runs/49678314221) passed source tests and generated the unsigned candidate. The earlier smoke run 49678314133 failed before boot: avdmanager and the native emulator did not agree on the AVD directory.
- The smoke workflow now uses an explicit isolated AVD configuration directory and verifies that the emulator lists the AVD before attempting boot. It targets only emulator-5554.
- The separate CI-only instrumentation APK seeds and checks a real preference across an in-place upgrade, calls the installed app's archive verifier and version policy with same/older/newer, wrong-signer and invalid APK fixtures, and exercises Android MediaStore pending/finalized content, the receipt policy and tampered-file detection. Fixtures use disposable certificates; none are public or installable release candidates.
- End-to-end GitHub network download and physical REDMAGIC acceptance remain separate tests. A passing build alone does not mark them complete.

## 0.9.10 release candidate acceptance

- Physical 0.9.9 evidence: in-place distribution-signed installation on REDMAGIC Android 16, exact installed APK digest, five preparation checks, RDC stop/start, ADB disabled while RDC stayed connected, and successful wireless ADB recovery after re-enabling it without a new pairing. The same/older and deliberately truncated APKs were rejected on the handset. Official online query completed; no actual public newer release download tested yet.
- Diagnostics: refresh must appear once when the primary action already refreshes (unknown, ready or stopping); preserve a separate refresh action when the primary action performs a different recovery/navigation step. Run the state regression test, inspect the real UI after updating, and switch between states/tabs.
- The smoke workflow now uses the real 0.9.9 source as the previous fixture and checks upgrade to the candidate with the same disposable signer, same/older, wrong signer, saved update receipt and altered file rejection. The earlier 0.9.7→0.9.9 evidence remains historical.
- Real-device online acceptance: keep 0.9.9 installed; offer the approved 0.9.10 signed prerelease from GitHub, accept the download, verify the saved digest and receipt, then explicitly confirm an in-place installation through Android. Compare installed APK SHA-256, confirmed ADB/RDC connectivity, settings, and the corrected Diagnostics UI. No automatic release or installation.

### 0.9.10 physical-device online acceptance results

- Source validation [49687035133](https://github.com/silkiengamer-oss/Android-Commander/actions/runs/49687035133) and emulator upgrade [49687035121](https://github.com/silkiengamer-oss/Android-Commander/actions/runs/49687035121) passed. Local distribution signing verified against the pinned original certificate; [approved release job 49688929236](https://github.com/silkiengamer-oss/Android-Commander/actions/runs/49688929236) verified the signed package and uploaded draft assets byte-for-byte before publishing the experimental [0.9.10-beta prerelease](https://github.com/silkiengamer-oss/Android-Commander/releases/tag/v0.9.10-beta).
- One REDMAGIC (Android 16) running 0.9.9-beta queried the official repo and displayed the actual 0.9.10-beta update/download confirmation. The owner downloaded and installed it using Android's installer and reported success. The saved Downloads APK, installed package, and published release asset all independently matched SHA-256 `8ee54dc8d31f497f4535edba99cae9285906e1464be59dc9e6adb32866800f7e`. Installed versionCode 20, versionName 0.9.10-beta; first install time remained unchanged. Existing RUN_COMMAND/notification grants, automatic update preference and official channel were retained; both actual ADB shell and remote RDC commands succeeded after installation.
- Real Diagnostics screen in READY state displayed exactly one clickable Refresh status action; the context-dependent visibility policy passed the state regression test. The physical-device UI in every other state has not been exercised for 0.9.10.
- The owner installed before a separate observed manual saved-receipt recheck could be performed, so no claim of that test passing on physical hardware is made. The actual saved-file digest and installed digest were verified after installation. Keep physical pre-install/offline receipt recheck, file tampering/interruption, denial, revoke, fresh setup and cross-device tests open. The isolated emulator receipt tests passed, but are not a substitute for these physical cases.
