#!/data/data/com.termux/files/usr/bin/bash
set -e
umask 077
base="$HOME/.android-commander-app"
mkdir -p "$base/rdc"
rm -f "$base/ready-v3"
if ! command -v node >/dev/null || ! command -v npm >/dev/null || ! command -v adb >/dev/null; then
  pkg update
  pkg install -y nodejs-lts android-tools
fi
rdc="$base/rdc/node_modules/@wonderwhy-er/desktop-commander/dist/index.js"
if [[ ! -r "$rdc" ]] || ! node "$rdc" remote --help >/dev/null 2>&1; then
  echo 'Instalando Desktop Commander...'
  npm install --prefix "$base/rdc" --no-audit --no-fund @wonderwhy-er/desktop-commander@0.3.4
fi
node "$rdc" remote --help >/dev/null
for s in start.sh stop.sh reconnect.sh toolkit.sh; do bash -n "$base/$s"; done
node --check "$base/find-port.js"
touch "$base/ready-v3"
echo 'Preparación terminada. Android Commander listo para iniciar.'
