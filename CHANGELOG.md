# 0.9.10-beta — release candidate / candidata

- Show only one “Refresh status” action in Diagnostics when the contextual primary action already refreshes the connection; retain a separate refresh action when the primary action provides recovery guidance.
- Keep the existing package, distribution certificate, permissions, Termux scripts and update policy. Increment versionCode to 20 for an in-place update from 0.9.9-beta.
- Add regression coverage for all diagnostic connection states; exercise the actual 0.9.9-to-0.9.10 upgrade in the disposable Android emulator.
- This candidate is intended for the real-device GitHub download, saved receipt and user-confirmed installer acceptance test. Do not treat the end-to-end online flow as verified until that test succeeds.

# 0.9.9-beta — release candidate / candidata

- Save verified update receipts and recheck downloaded APKs without downloading them again; validate the final MediaStore copy before exposing it in Downloads.
- Serialize update operations across activity recreation, without automatic installation.
- Produce unsigned build candidates tied to their source commit and SHA-256, with a local, certificate-pinned signing helper.
- Keep publication manual, with a draft-only release workflow and a stricter emulator boot diagnostic.

# 0.9.8-beta — unreleased / en desarrollo

- Track an explicitly requested RDC start through preparation and connection; stop cancels pending requests, including starts that have not yet launched Node.
- Separate local starting/running/stopping/interrupted/ended/legacy states; verify PID start time and exact process arguments before signalling. Confirm exit rather than merely reporting that a signal was sent.
- Keep minimal private session outcome metadata and expose the local state in diagnostics; release the wakelock on supervisor exit. Never automatically restart RDC or bypass ADB authorization.
- Validate release asset state, size, URL/repo/tag, digest format and version before presenting a GitHub update. Match the downloaded APK version with the advertised version, verify package/signers/versionCode, and check final saved byte count.
- Stable installs see only stable releases; beta installs can advance to either channel. Add isolated session, update policy and digest tests to CI.

# 0.9.7-beta — unreleased / en desarrollo

- Distinguish missing/unusable ADB, missing Node.js/npm, failed ADB server and a disconnected or unverified Android connection. Show a targeted repair action.
- Reconnect using verified local transports, the last confirmed port, local mDNS connect advertisements and a time-bounded loopback TLS fallback. Ignore pairing advertisements and remote IPs; manual mode verifies only the entered port.
- Cache only a port with a responding authorized shell; refresh only the exact offline loopback transport. Serialize concurrent reconnect/start attempts without stopping the global ADB server or removing pairing keys.
- Independent ADB-only and RDC-only preparation; recovery sessions no longer require ADB installation, and repairing ADB does not reinstall RDC. Bundled scripts are atomically refreshed with separate version markers.
- Add isolated shell and JavaScript tests for reconnection, discovery, dependency failure and recovery. No new Android permissions or automatic remote start.

# 0.9.6-beta — unreleased / en desarrollo

- Redesigned Home with individual preparation, ADB and local RDC checks, contextual actions and a timestamp; keep explicit start and stop controls.
- Respect Android window insets and use brief reduced-motion-aware tab transitions, including split-screen layouts.
- Keep the last accepted reading visible during polling (maximum 30 seconds), label refreshes, reject duplicate/expired results and prevent overlapping probes. Live mode persists but polls only in foreground on Home or Diagnostics.
- Time-based bounded battery temperature history with labelled scale and gaps between samples, and display refresh rate clearly distinguished from game FPS.
- Add polling lifecycle and metric history tests. No changes to permissions, pairing keys, credentials or automatic GitHub update defaults.

# 0.9.5-beta — unreleased / en desarrollo

- Connection help center with eight locally derived states, specific recovery guidance and a context-sensitive action.
- Copy a minimal diagnostic summary with app, OS, manufacturer and verified check states; no pairing codes, IPs, credentials or private logs.
- Do not infer remote server availability from local process status. Add connection state tests.

# 0.9.4-beta — unreleased / en desarrollo

- Clarify pairing port vs six-digit code; accept IPv4:port text while connecting only to loopback. Keep the dialog open on invalid input.
- Manual ADB connection reports failure unless an authorized shell actually responds.
- Explicit, user-confirmed RDC recovery mode without ADB; ordinary startup still requires ADB. Reconnect action does not start RDC.
- Refresh bundled scripts via ready-v4 marker on existing installations without deleting pairing or account data.
- Add port parser tests and run pure Java tests in CI.

# 0.9.3-beta — unreleased / en desarrollo

- Automatic foreground GitHub release checks enabled by default, using the official repository unless a custom channel was selected.
- Daily successful-check interval, one-hour retry after failure, per-channel and installed-version tracking, one automatic prompt per release asset.
- Settings switch, last successful check, available version and release-page shortcut. Downloads and Android installation still require user approval.

# 0.9.2-beta — unreleased / en desarrollo

- Refresh local connection state on Home, Setup and Diagnostics navigation/resume, with rate limiting.
- Reject incomplete, duplicate, stale and superseded probe responses; invalidate cached readings after commands or probe failures.
- Cancel stale or invalid connection notifications. Add pure Java status tests.

# 0.9.1-beta — unreleased / en desarrollo

- Dedicated settings tab for language, notification and update controls.
- Select the newest matching APK version instead of prompting for old releases; retain signed package and versionCode verification.
- Refresh setup status on navigation and return to app, with existing rate limit.
- Open Downloads after a verified update is saved.

# 0.9.0-beta — unreleased / en desarrollo

- Default official GitHub update channel; preserve explicitly configured alternatives and allow reset.
- Check SHA-256 asset digest when GitHub provides it, in addition to existing package, certificate and version verification.
- Promote preparation guide on the home screen.
- Guided setup progress (five checks) and a next-step action based on the verified device state.
- Manufacturer-aware battery guidance; no automatic permission grants or remote connection.
- Keep the existing application ID; increase version code to 10. Distribution signing and in-place upgrade tests remain required.

# Changelog

## 0.8.0-beta
- Configurable GitHub Releases channel, HTTPS downloads and local package/signature/version checks.
- Spanish and English interface.
- Guided setup with verified prerequisites, ADB reconnection and repair.
- Local status notices, connection dashboard, battery/memory/storage diagnostics and temperature history.
- Adaptive app icon and alternative Quick Settings shortcut.

## Known limitations
- Official update channel uses public GitHub releases; end-to-end online upgrades still need device validation.
- Fresh installations on other manufacturers and online update installation are unverified.
- Session status reflects the local process.
