#!/data/data/com.termux/files/usr/bin/bash
set -e
base="$HOME/.android-commander-app"
if ! declare -F session_read >/dev/null; then source "$base/session-common.sh"; fi
cancelled=0
# Removing only our own pending request files also cancels starts still preparing dependencies.
for path in "$base"/request.*; do
 [[ -f "$path" ]] || continue
 token="${path##*.}";valid_token "$token" || continue
 if request_live "$token"; then cancelled=1; fi
 request_close "$token"
done
session_read_status
pid='' born=''
if session_read && is_child "$st_child" "$st_child_born"; then
 pid="$st_child";born="$st_child_born"
elif legacy_child; then
 pid="$legacy_pid";born="$legacy_born"
fi
if [[ -n "$pid" ]]; then
 if is_child "$pid" "$born"; then kill -TERM "$pid" 2>/dev/null || true; fi
 for i in 1 2 3 4 5; do
  if ! proc_matches "$pid" "$born"; then echo 'Proceso RDC detenido y comprobado.';exit 0;fi
  sleep 1
 done
 echo 'Cierre solicitado, pero el proceso sigue activo. Revisa Termux o vuelve a intentar detenerlo.'
 exit 1
fi
if (( session == 1 || session == 3 || cancelled )); then
 echo 'Inicio cancelado. Si estaba preparando componentes, terminará esa operación sin lanzar RDC.'
else
 echo 'No hay una sesión propia activa. Para cerrar una sesión anterior utiliza Exit en Termux.'
fi
