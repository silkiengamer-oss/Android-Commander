#!/usr/bin/env bash
# All adb, pkg and node discovery calls are faked; no Android device/network access.
set -euo pipefail
root=$(cd "$(dirname "$0")/.." && pwd)
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
export HOME="$tmp/home" LOG="$tmp/adb.log" STATE="$tmp/state" SCENARIO=existing
base="$HOME/.android-commander-app"
mkdir -p "$base" "$tmp/bin"
cp "$root"/assets/* "$base/"
export REAL_NODE=$(command -v node)
export PATH="$tmp/bin:$PATH"
cat > "$tmp/bin/adb" <<'MOCK'
#!/usr/bin/env bash
printf '%s\n' "$*" >> "$LOG"
case "$1" in
 version) [[ "$SCENARIO" != missing ]];;
 start-server) [[ "$SCENARIO" != server ]];;
 devices)
  [[ "$SCENARIO" != server ]] || exit 1
  echo 'List of devices attached'
  if [[ "$SCENARIO" == existing || "$SCENARIO" == manual ]]; then
   printf '192.168.1.8:42300\tdevice\n127.0.0.1:41000\tdevice\n127.0.0.1:42424\tdevice\n'
  elif [[ "$SCENARIO" == offline ]]; then
   printf '127.0.0.1:41999\toffline\n'
   [[ -f "$STATE" ]] || printf '127.0.0.1:41234\toffline\n'
  fi
  if [[ -f "$STATE" ]]; then printf '%s\tdevice\n' "$(cat "$STATE")"; fi
  ;;
 mdns) printf 'external _adb-tls-connect._tcp 192.0.2.1:41111\nour _adb-tls-pairing._tcp 127.0.0.1:41112\nour _adb-tls-connect._tcp 127.0.0.1:41234\n';;
 connect)
  if [[ "$SCENARIO" == mdns || "$SCENARIO" == fallback ]]; then
   [[ "$2" == 127.0.0.1:41234 ]] && printf '%s\n' "$2" > "$STATE"
  fi
  exit 0;;
 disconnect)
  if [[ "$SCENARIO" == offline && "$2" == 127.0.0.1:41234 ]]; then printf '%s\n' "$2" > "$STATE"; fi
  ;;
 -s)
  if [[ "$3 $4" == 'shell true' ]]; then
   if [[ "$SCENARIO" == existing || "$SCENARIO" == manual ]]; then [[ "$2" == 127.0.0.1:42424 ]]; else [[ -f "$STATE" && "$2" == "$(cat "$STATE")" ]]; fi
  elif [[ "$3 $4" == 'shell dumpsys' ]]; then echo 'Thermal Status: 0'; else exit 1; fi
  ;;
 *) exit 1;;
esac
MOCK
cat > "$tmp/bin/node" <<'MOCK'
#!/usr/bin/env bash
printf 'node %s\n' "$*" >> "$LOG"
case "${2:-}" in
 --mdns) if [[ "$SCENARIO" == fallback ]]; then cat >/dev/null; else "$REAL_NODE" "$@"; fi;;
 --scan) [[ "$SCENARIO" == fallback ]] && echo 41234;;
 remote) exit 0;;
 *) "$REAL_NODE" "$@";;
esac
MOCK
cat > "$tmp/bin/pkg" <<'MOCK'
#!/usr/bin/env bash
printf 'pkg %s\n' "$*" >> "$LOG"
exit 0
MOCK
cat > "$tmp/bin/npm" <<'MOCK'
#!/usr/bin/env bash
printf 'npm %s\n' "$*" >> "$LOG"
exit 1
MOCK
chmod +x "$tmp/bin/"*
fail() { echo "FAILED: $*" >&2; exit 1; }
reset() { rm -f "$STATE" "$base/port"; : > "$LOG"; export SCENARIO="$1"; }
reconnect() { mkdir -p "$base"; bash "$base/reconnect.sh" "$@"; }
probe() { cat "$base/adb-common.sh" "$base/session-common.sh" "$base/probe.sh" | bash; }

reset existing
reconnect
[[ "$(cat "$base/port")" == 42424 ]] || fail existing
grep -q '127.0.0.1:41000 shell true' "$LOG"
! grep -q '192.168.1.8:42300 shell' "$LOG" || fail external-shell
probe | grep -q '^ADB=1$'

reset mdns
printf '65536\n' > "$base/port"
reconnect
[[ "$(cat "$base/port")" == 41234 ]] || fail mdns
! grep -Eq 'connect 127.0.0.1:(65536|41111|41112)' "$LOG" || fail untrusted-port
! grep -q -- '--scan' "$LOG" || fail unnecessary-scan

reset manual
if reconnect --port 41234; then fail wrong-target; fi
[[ ! -e "$base/port" ]] || fail cached-wrong-target
! grep -q '42424 shell' "$LOG" || fail manual-fallback
! grep -q 'mdns services' "$LOG" || fail manual-discovery
if reconnect --port 65536; then fail bad-port; fi

reset offline
printf '41234\n' > "$base/port"
reconnect
grep -qx 'disconnect 127.0.0.1:41234' "$LOG"
! grep -q 'disconnect 127.0.0.1:41999' "$LOG" || fail unrelated-disconnect

reset fallback
reconnect
grep -q -- '--scan' "$LOG"
[[ "$(cat "$base/port")" == 41234 ]] || fail scan-cache

reset missing
if reconnect; then fail missing-adb; fi
output=$(probe);grep -q '^ADB_TOOL=0$' <<< "$output";grep -q '^ADB_SERVER=0$' <<< "$output"
reset server
if reconnect; then fail missing-server; fi
output=$(probe);grep -q '^ADB_TOOL=1$' <<< "$output";grep -q '^ADB_SERVER=0$' <<< "$output"

reset existing
(
 flock -n 7
 set +e; reconnect; rc=$?; set -e
 [[ "$rc" == 3 ]] || fail lock
) 7>"$base/reconnect.lock"
! grep -q 'start-server' "$LOG" || fail lock-start

reset existing
bash "$base/setup.sh" --adb-only
[[ -e "$base/ready-adb-v6" && ! -e "$base/ready-rdc-v6" ]] || fail adb-mode
! grep -q '^npm ' "$LOG" || fail npm-adb-only
rm -f "$base/ready-adb-v6"
reset missing
rdc="$base/rdc/node_modules/@wonderwhy-er/desktop-commander/dist/index.js"
mkdir -p "$(dirname "$rdc")"; touch "$rdc"
bash "$base/setup.sh" --without-adb
[[ ! -e "$base/ready-adb-v6" && -e "$base/ready-rdc-v6" ]] || fail recovery-mode
! grep -Eq '^(version|start-server|devices|connect|pkg .*android-tools)' "$LOG" || fail recovery-adb
echo RECONNECT_TESTS_OK
