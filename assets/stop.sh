#!/data/data/com.termux/files/usr/bin/bash
set -e
base="$HOME/.android-commander-app"
p=$(cat "$base/rdc.pid" 2>/dev/null || true)
if [[ "$p" =~ ^[0-9]+$ ]] && [[ -r "/proc/$p/cmdline" ]] && tr '\0' '\n' < "/proc/$p/cmdline" | grep -Fxq "$base/rdc/node_modules/@wonderwhy-er/desktop-commander/dist/index.js"; then
 kill -TERM "$p"
 echo 'Sesión RDC de esta aplicación detenida.'
else
 echo 'No hay una sesión propia activa. Para cerrar una sesión anterior utiliza Exit en Termux.'
fi

