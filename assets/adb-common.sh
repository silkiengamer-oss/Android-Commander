#!/data/data/com.termux/files/usr/bin/bash
# Shared strict loopback-only parsing and bounded shell verification.
valid_port() {
  [[ "${1:-}" =~ ^[0-9]{1,5}$ ]] && (( 10#$1 >= 1 && 10#$1 <= 65535 ))
}
local_serials() {
  local serial state rest
  while read -r serial state rest; do
    [[ "$serial" =~ ^127[.]0[.]0[.]1:([0-9]{1,5})$ ]] || continue
    valid_port "${BASH_REMATCH[1]}" || continue
    [[ "$state" == "${1:-device}" ]] && printf '%s\n' "$serial"
  done
  return 0
}
verified_serial() {
  local serial count=0
  while read -r serial; do
    [[ -n "$serial" ]] || continue
    (( count < 3 )) || break
    count=$((count+1))
    if timeout 2 adb -s "$serial" shell true >/dev/null 2>&1; then
      printf '%s\n' "$serial"
      return 0
    fi
  done < <(local_serials device <<< "$1")
  return 1
}
