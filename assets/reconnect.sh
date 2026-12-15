#!/data/data/com.termux/files/usr/bin/bash
set -u
umask 077
export PATH="/data/data/com.termux/files/usr/bin:$PATH"
base="$HOME/.android-commander-app"
cache="$base/port"
source "$base/adb-common.sh" || exit 2
if ! command -v adb >/dev/null || ! timeout 3 adb version >/dev/null 2>&1; then echo 'ADB no instalado o no operativo. Usa Reparar solo ADB.'; exit 2; fi
if ! command -v flock >/dev/null; then echo 'Falta un componente de preparación. Usa Reparar solo ADB.'; exit 2; fi
if [[ "${AC_RECONNECT_LOCKED:-}" != 1 ]]; then
  AC_RECONNECT_LOCKED=1 flock -n -E 75 -o "$base/reconnect.lock" bash "$0" "$@"
  result=$?
  if (( result == 75 )); then echo 'Ya hay una reconexión en curso. Espera a que termine.'; exit 3; fi
  exit "$result"
fi
unset AC_RECONNECT_LOCKED
manual=''
case "${1:-}" in
  '') [[ $# == 0 ]] || exit 2;;
  --port) [[ $# == 2 ]] && valid_port "$2" || { echo 'Puerto no válido.'; exit 2; }; manual=$((10#$2));;
  *) echo 'Opción no válida.'; exit 2;;
esac
if ! timeout 5 adb start-server >/dev/null 2>&1; then echo 'No se pudo iniciar el servidor ADB. Prueba Reparar solo ADB.'; exit 2; fi
save_ready() {
  local serial="$1" tmp
  if tmp=$(mktemp "$base/port.XXXXXX"); then
    if ! printf '%s\n' "${serial##*:}" > "$tmp" || ! mv -f "$tmp" "$cache"; then rm -f "$tmp"; fi
  fi
  echo 'ADB conectado y autorizado.'
  return 0
}
try_port() {
  local port="$1" serial listing
  valid_port "$port" || return 1
  serial="127.0.0.1:$((10#$port))"
  timeout 5 adb connect "$serial" >/dev/null 2>&1 || true
  if timeout 3 adb -s "$serial" shell true >/dev/null 2>&1; then save_ready "$serial"; return 0; fi
  # Only refresh this exact loopback transport when explicitly reported offline.
  # Never disconnect another target, restart adb globally or remove pairing keys.
  listing=$(timeout 3 adb devices 2>/dev/null || true)
  if local_serials offline <<< "$listing" | grep -Fxq "$serial"; then
    timeout 3 adb disconnect "$serial" >/dev/null 2>&1 || true
    timeout 5 adb connect "$serial" >/dev/null 2>&1 || true
  fi
  sleep 1
  if timeout 3 adb -s "$serial" shell true >/dev/null 2>&1; then save_ready "$serial"; return 0; fi
  return 1
}
if [[ -n "$manual" ]]; then
  echo 'Comprobando el puerto de conexión indicado...'
  if try_port "$manual"; then exit 0; fi
else
  echo 'Comprobando conexiones locales existentes...'
  listing=$(timeout 3 adb devices 2>/dev/null || true)
  if serial=$(verified_serial "$listing"); then save_ready "$serial"; exit 0; fi
  declare -A tried=()
  candidate() {
    local p="$1"
    valid_port "$p" || return 1
    p=$((10#$p))
    [[ -z "${tried[$p]:-}" ]] || return 1
    tried[$p]=1
    try_port "$p"
  }
  echo 'Probando el último puerto verificado...'
  port=$(cat "$cache" 2>/dev/null || true)
  if candidate "$port"; then exit 0; fi
  if command -v node >/dev/null && [[ -r "$base/find-port.js" ]]; then
    echo 'Buscando servicios ADB del propio móvil...'
    ports=$(timeout 4 adb mdns services 2>/dev/null | timeout 4 node "$base/find-port.js" --mdns || true)
    n=0
    while read -r port; do
      valid_port "$port" || continue
      n=$((n+1)); (( n <= 3 )) || break
      if candidate "$port"; then exit 0; fi
    done <<< "$ports"
    echo 'Comprobación alternativa en loopback (127.0.0.1)...'
    port=$(timeout 20 node "$base/find-port.js" --scan 2>/dev/null || true)
    if candidate "$port"; then exit 0; fi
  fi
fi
echo 'No hay una conexión ADB autorizada. Comprueba Wi-Fi y Depuración inalámbrica.'
echo 'Prueba el puerto de conexión de la pantalla principal. Solo vuelve a vincular si Android rechaza la autorización con ese puerto.'
exit 1
