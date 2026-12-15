#!/data/data/com.termux/files/usr/bin/bash
set -e
umask 077
base="$HOME/.android-commander-app"
rdc="$base/rdc/node_modules/@wonderwhy-er/desktop-commander/dist/index.js"
command -v flock >/dev/null || { echo 'Falta preparación.'; exit 2; }
if [[ "${AC_START_LOCKED:-}" != 1 ]]; then
  result=0
  AC_START_LOCKED=1 flock -n -E 75 -o "$base/start.lock" bash "$0" "$@" || result=$?
  if (( result == 75 )); then echo 'Ya hay un inicio o sesión propia en curso.'; exit 3; fi
  exit "$result"
fi
unset AC_START_LOCKED
[[ -r "$rdc" ]] || { echo 'Primero ejecuta Preparar automáticamente.'; exit 1; }
for pid in $(pgrep -x node || true); do
  args=()
  mapfile -d '' -t args < "/proc/$pid/cmdline" 2>/dev/null || continue
  if [[ "${args[1]:-}" == */node_modules/@wonderwhy-er/desktop-commander/dist/index.js && "${args[2]:-}" == remote ]]; then
    echo 'Ya hay una sesión RDC activa. Si procede del widget anterior, ciérrala con Exit en Termux antes de iniciar desde esta APK.'
    exit 0
  fi
done
case "${1:-}" in
 --without-adb) echo 'Modo de recuperación autorizado: RDC en Termux; ADB no se conecta ni se autoriza desde este modo.';;
 '') if ! bash "$base/reconnect.sh"; then
   echo 'No se pudo conectar ADB. Revisa la vinculación, o usa Iniciar RDC sin ADB en Diagnóstico si deseas una sesión de recuperación.'
   exit 1
 fi;;
 *) echo 'Modo de inicio no válido.'; exit 2;;
esac
termux-wake-lock
child=''
cleanup(){ [[ -z "$child" ]] || kill "$child" 2>/dev/null || true; rm -f "$base/rdc.pid"; termux-wake-unlock; }
trap cleanup EXIT
trap 'exit 130' INT TERM HUP
cd "$HOME"
node "$rdc" remote &
child=$!
printf '%s\n' "$child" > "$base/rdc.pid"
wait "$child"

