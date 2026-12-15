#!/data/data/com.termux/files/usr/bin/bash
set -e
umask 077
base="$HOME/.android-commander-app"
mkdir -p "$base/rdc"
need_adb=1; need_rdc=1
case "${1:-}" in
  '') ;;
  --without-adb) need_adb=0;;
  --adb-only) need_rdc=0;;
  *) echo 'Modo de preparación no válido.'; exit 2;;
esac
(( ! need_adb )) || rm -f "$base/ready-adb-v6"
(( ! need_rdc )) || rm -f "$base/ready-rdc-v6"
packages=()
command -v flock >/dev/null || packages+=(util-linux)
if (( need_adb )) && ! command -v adb >/dev/null; then packages+=(android-tools); fi
if (( need_rdc )) && { ! command -v node >/dev/null || ! command -v npm >/dev/null; }; then packages+=(nodejs-lts); fi
if (( ${#packages[@]} )); then
  pkg update
  pkg install -y "${packages[@]}"
fi
command -v flock >/dev/null
for s in start.sh stop.sh reconnect.sh toolkit.sh adb-common.sh session-common.sh probe.sh; do bash -n "$base/$s"; done
if (( need_adb )); then
  if ! timeout 3 adb version >/dev/null 2>&1; then
    echo 'ADB existe pero no responde; reparando android-tools...'
    pkg reinstall -y android-tools
  fi
  timeout 5 adb version >/dev/null
  touch "$base/ready-adb-v6"
  echo 'ADB preparado. No se ha modificado la vinculación.'
fi
if (( need_rdc )); then
  node --check "$base/find-port.js"
  rdc="$base/rdc/node_modules/@wonderwhy-er/desktop-commander/dist/index.js"
  if [[ ! -r "$rdc" ]] || ! timeout 20 node "$rdc" remote --help >/dev/null 2>&1; then
    echo 'Instalando Desktop Commander...'
    npm install --prefix "$base/rdc" --no-audit --no-fund @wonderwhy-er/desktop-commander@0.3.4
  fi
  timeout 20 node "$rdc" remote --help >/dev/null
  touch "$base/ready-rdc-v6"
fi
echo 'Preparación terminada. No se ha iniciado acceso remoto.'
