#!/data/data/com.termux/files/usr/bin/bash
set -e
umask 077
base="$HOME/.android-commander-app"
source "$base/session-common.sh"
command -v flock >/dev/null || { echo 'Falta preparación.'; exit 2; }
if [[ "${AC_START_LOCKED:-}" != 1 ]]; then
  result=0
  AC_START_LOCKED=1 flock -n -E 75 -o "$base/start.lock" bash "$0" "$@" || result=$?
  if (( result == 75 )); then echo 'Ya hay un inicio o sesión propia en curso.'; exit 3; fi
  exit "$result"
fi
unset AC_START_LOCKED
token=''
if [[ "${1:-}" == --request ]]; then
  [[ $# -ge 2 ]] && valid_token "$2" || exit 2
  token="$2";shift 2
fi
case "${1:-}" in
  '') [[ $# == 0 ]] || exit 2; recovery=0;;
  --without-adb) [[ $# == 1 ]] || exit 2; recovery=1;;
  *) echo 'Modo de inicio no válido.'; exit 2;;
esac
[[ -r "$rdc_entry" ]] || { echo 'Primero ejecuta Preparar automáticamente.'; exit 1; }
session_read_status
if (( rdc_active )); then echo 'Ya hay una sesión RDC activa. Detén esa sesión antes de iniciar otra.'; exit 3; fi
for pid in $(pgrep -x node || true); do
  args=()
  mapfile -d '' -t args < "/proc/$pid/cmdline" 2>/dev/null || continue
  if [[ "${args[1]:-}" == */node_modules/@wonderwhy-er/desktop-commander/dist/index.js && "${args[2]:-}" == remote ]]; then
    echo 'Ya hay una sesión RDC activa. Si procede del widget anterior, ciérrala con Exit en Termux.'
    exit 3
  fi
done
owner=$BASHPID
born=$(proc_start "$owner")
if [[ -z "$token" ]]; then
 token="manual-$owner-$born";request_open "$token" "$owner"
fi
request_live "$token" || { echo 'Inicio cancelado.'; exit 0; }
child=0; child_born=0; wake=0
cleanup(){
 local result=$? last=FAILED
 trap - EXIT INT TERM HUP
 set +e
 if ! request_live "$token"; then last=STOPPED; elif (( result == 0 )); then last=ENDED; fi
 # Only signal a child whose exact command and start time still match.
 if is_child "$child" "$child_born"; then
   kill -TERM "$child" 2>/dev/null || true
   for i in 1 2 3 4 5; do
    is_child "$child" "$child_born" || break
    sleep 1
   done
 fi
 if ! proc_matches "$child" "$child_born"; then
   rm -f "$base/session.state" "$base/rdc.pid"
 else
   # Leave the verified identity available for a later explicit stop.
   last=FAILED
 fi
 atomic_line "$base/session.last" "$last" || true
 request_close "$token" || true
 if (( wake )); then termux-wake-unlock || true; fi
}
trap cleanup EXIT
trap 'exit 130' INT
trap 'exit 143' TERM HUP
atomic_line "$base/session.state" "$token $owner $born 0 0"
rm -f "$base/session.last"
if (( recovery )); then
 echo 'Modo de recuperación autorizado: RDC en Termux; ADB no se conecta ni se autoriza desde este modo.'
elif ! bash "$base/reconnect.sh"; then
 if ! request_live "$token"; then echo 'Inicio cancelado.'; exit 0; fi
 echo 'No se pudo conectar ADB. Revisa la vinculación o usa el modo de recuperación.'
 exit 1
fi
request_live "$token" || { echo 'Inicio cancelado.'; exit 0; }
if termux-wake-lock; then wake=1; else echo 'No se pudo adquirir el wakelock; Android puede suspender Termux.'; fi
request_live "$token" || { echo 'Inicio cancelado.'; exit 0; }
cd "$HOME"
node "$rdc_entry" remote &
child=$!
child_born=$(proc_start "$child" || printf '0')
atomic_line "$base/session.state" "$token $owner $born $child $child_born"
atomic_line "$base/rdc.pid" "$child"
# A freshly forked process may not have exec'd Node yet. Resolve its identity before acting.
for i in 1 2 3 4 5 6 7 8 9 10; do
 is_child "$child" "$child_born" && break
 proc_matches "$child" "$child_born" || break
 sleep 0.05
done
if ! request_live "$token"; then
 # Stop was requested during the launch; cleanup handles the verified child.
 echo 'Inicio cancelado.';exit 0
fi
result=0
wait "$child" || result=$?
if ! request_live "$token"; then echo 'Sesión detenida.'; exit 0; fi
if (( result != 0 )); then echo "RDC finalizó con error ($result). Puedes revisar Termux y volver a iniciar manualmente."; else echo 'RDC finalizó. No se reiniciará automáticamente.'; fi
exit "$result"
