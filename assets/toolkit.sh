#!/data/data/com.termux/files/usr/bin/bash
set -euo pipefail
export PATH="/data/data/com.termux/files/usr/bin:$PATH"
base="$HOME/.android-commander-app"
umask 077
mkdir -p "$base"
usage() {
cat <<'HELP'
Android Commander Toolkit 1.0
  status           ADB and phone status
  gaming           thermal, battery, CPU, RAM, storage and display diagnostics
  fps PACKAGE      Android HWUI frame statistics (not reliable for native games)
  screen           capture current screen into private Termux storage
  ui               export accessible UI tree into private Termux storage
  tap X Y          touch screen at supplied coordinates
  swipe X Y X Y MS swipe screen
  back             Back
  home             Home
  open PACKAGE     launch installed application
  help             this help
All operations are on the locally paired Android device only.
HELP
}
case "${1:-help}" in help|-h|--help) usage; exit 0;; esac
source "$base/adb-common.sh"
command -v adb >/dev/null || { echo "ADB no instalado. Usa Reparar solo ADB."; exit 2; }
serial=$(verified_serial "$(timeout 3 adb devices 2>/dev/null || true)") || true
if [[ -z "$serial" ]]; then
  bash "$base/reconnect.sh" >&2 || true
  serial=$(verified_serial "$(timeout 3 adb devices 2>/dev/null || true)") || true
fi
[[ -n "$serial" ]] || { echo "ADB desconectado. Activa Depuración inalámbrica."; exit 1; }
a() { adb -s "$serial" "$@"; }
pkg() { [[ "${1:-}" =~ ^[a-zA-Z0-9_]+(\.[a-zA-Z0-9_]+)+$ ]] || { echo "Paquete no válido"; exit 2; }; }
num() { [[ "$1" =~ ^[0-9]{1,6}$ ]] || { echo "Coordenada o duración no válida"; exit 2; }; }
case "$1" in
status)
  echo "ADB: $serial"; a shell getprop ro.product.model; a shell getprop ro.build.version.release; a shell wm size
  ;;
gaming)
  echo '=== BATERIA ==='
  a shell dumpsys battery | grep -E 'level:|temperature:|status:|voltage:|AC powered:|USB powered:' || true
  echo '=== ESTADO TERMICO ==='
  a shell dumpsys thermalservice | grep -E 'Thermal Status|ThermalStatus|Temperature\{' | head -35 || true
  echo '=== MEMORIA ==='
  a shell cat /proc/meminfo | grep -E 'MemTotal:|MemAvailable:|SwapTotal:|SwapFree:' || true
  echo '=== CPU (carga media, no porcentaje) ==='
  a shell cat /proc/loadavg || true
  echo '=== ALMACENAMIENTO ==='
  a shell df -h /data || true
  echo '=== PANTALLA ==='
  a shell wm size
  a shell dumpsys display | grep -E 'mActiveModeId=|mActiveSfDisplayMode=|mActiveRenderFrameRate=' | cut -c1-250 | head -8 || true
  ;;
fps)
  pkg "${2:-}"; a shell dumpsys gfxinfo "$2" | grep -E 'Total frames rendered|Janky frames|percentile|HISTOGRAM' | head -20 || true
  echo 'HWUI statistics only; native/Vulkan games may not be measured correctly.'
  ;;
screen)
  tmp=$(mktemp "$base/screen.XXXXXX")
  if a exec-out screencap -p > "$tmp" && [[ "$(od -An -tx1 -N8 "$tmp" | tr -d ' \n')" == '89504e470d0a1a0a' ]]; then
    mv "$tmp" "$base/screen.png"; printf '%s\n' "$base/screen.png"
  else rm -f "$tmp"; exit 1; fi
  ;;
ui)
  a shell uiautomator dump /data/local/tmp/ac-toolkit-ui.xml >/dev/null
  a exec-out cat /data/local/tmp/ac-toolkit-ui.xml > "$base/ui.xml"
  a shell rm -f /data/local/tmp/ac-toolkit-ui.xml
  printf '%s\n' "$base/ui.xml"
  ;;
tap)
  [[ $# == 3 ]] || exit 2; num "$2"; num "$3"; a shell input tap "$2" "$3";;
swipe)
  [[ $# == 6 ]] || exit 2; for n in "${@:2}"; do num "$n"; done; a shell input swipe "${@:2}";;
back) a shell input keyevent KEYCODE_BACK;;
home) a shell input keyevent KEYCODE_HOME;;
open)
  pkg "${2:-}"; a shell monkey -p "$2" -c android.intent.category.LAUNCHER 1;;
*) usage; exit 2;;
esac
