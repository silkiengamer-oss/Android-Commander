#!/data/data/com.termux/files/usr/bin/bash
# Invoked with the bundled adb-common.sh functions, even before setup.
base="$HOME/.android-commander-app"
adb_tool=0; node_tool=0; server=0; connected=0; prep=0; rdc=0
if command -v adb >/dev/null && timeout 2 adb version >/dev/null 2>&1; then adb_tool=1; fi
if command -v node >/dev/null && command -v npm >/dev/null; then node_tool=1; fi
if [[ -f "$base/ready-adb-v5" && -f "$base/ready-rdc-v5" && -r "$base/adb-common.sh" && -r "$base/start.sh" && -r "$base/reconnect.sh" && -r "$base/rdc/node_modules/@wonderwhy-er/desktop-commander/dist/index.js" ]] && command -v flock >/dev/null && (( adb_tool && node_tool )); then prep=1; fi
p=$(cat "$base/rdc.pid" 2>/dev/null || true)
if [[ "$p" =~ ^[0-9]+$ ]] && kill -0 "$p" 2>/dev/null && tr '\0' '\n' < "/proc/$p/cmdline" | grep -Fxq "$base/rdc/node_modules/@wonderwhy-er/desktop-commander/dist/index.js"; then rdc=1; fi
if (( adb_tool )) && listing=$(timeout 3 adb devices 2>/dev/null); then
  server=1
  if serial=$(verified_serial "$listing"); then
    connected=1
    timeout 2 adb -s "$serial" shell dumpsys thermalservice 2>/dev/null | grep -m1 '^Thermal Status:' | sed 's/Thermal Status: */THERMAL=/' || true
  fi
fi
printf 'PREP=%s\nRDC=%s\nADB=%s\nADB_TOOL=%s\nNODE_TOOL=%s\nADB_SERVER=%s\n' "$prep" "$rdc" "$connected" "$adb_tool" "$node_tool" "$server"
exit 0
