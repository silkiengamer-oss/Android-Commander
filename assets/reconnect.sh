#!/data/data/com.termux/files/usr/bin/bash
set -u
export PATH="/data/data/com.termux/files/usr/bin:$PATH"
cache="$HOME/.android-commander-app/port"
local_ready() {
  adb devices | awk '$1 ~ /^127[.]0[.]0[.]1:[0-9]+$/ && $2=="device" {print $1}' | while read -r serial; do
    if timeout 4 adb -s "$serial" shell true >/dev/null 2>&1; then printf '%s\n' "$serial"; break; fi
  done
}
save_ready() {
  local serial="$1" stale
  printf '%s\n' "${serial##*:}" > "$cache"
  chmod 600 "$cache"
  while read -r stale; do
    [[ "$stale" != "$serial" ]] && adb disconnect "$stale" >/dev/null 2>&1
  done < <(adb devices | awk '$1 ~ /^127[.]0[.]0[.]1:[0-9]+$/ && $2=="offline" {print $1}')
  return 0
}
adb start-server >/dev/null 2>&1
serial=$(local_ready)
if [[ -n "$serial" ]]; then save_ready "$serial"; exit 0; fi
port=$(cat "$cache" 2>/dev/null || true)
if [[ "$port" =~ ^[0-9]{1,5}$ ]]; then
  timeout 5 adb connect "127.0.0.1:$port" >/dev/null 2>&1 || true
  serial=$(local_ready)
  if [[ -n "$serial" ]]; then save_ready "$serial"; exit 0; fi
fi
port=$(timeout 25 node "$HOME/.android-commander-app/find-port.js" 2>/dev/null || true)
if [[ "$port" =~ ^[0-9]{1,5}$ ]]; then
  timeout 8 adb connect "127.0.0.1:$port" >/dev/null 2>&1 || true
  for i in 1 2 3; do
    serial=$(local_ready)
    if [[ -n "$serial" ]]; then save_ready "$serial"; echo "Puerto ADB detectado: $port"; exit 0; fi
    sleep 1
  done
fi
exit 1
