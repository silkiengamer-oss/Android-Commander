#!/data/data/com.termux/files/usr/bin/bash
set -e
umask 077
base="$HOME/.android-commander-app"
rdc="$base/rdc/node_modules/@wonderwhy-er/desktop-commander/dist/index.js"
[[ -r "$rdc" ]] || { echo 'Primero ejecuta Preparar automáticamente.'; exit 1; }
for pid in $(pgrep -x node || true); do
  args=()
  mapfile -d '' -t args < "/proc/$pid/cmdline" 2>/dev/null || continue
  if [[ "${args[1]:-}" == */node_modules/@wonderwhy-er/desktop-commander/dist/index.js && "${args[2]:-}" == remote ]]; then
    echo 'Ya hay una sesión RDC activa. Si procede del widget anterior, ciérrala con Exit en Termux antes de iniciar desde esta APK.'
    exit 0
  fi
done
if ! bash "$base/reconnect.sh"; then
 echo 'No se encontró ADB. Activa la depuración inalámbrica o conecta el puerto manualmente.'
 echo 'RDC puede funcionar con los archivos de Termux, pero no controlará Android sin ADB.'
 exit 1
fi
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

