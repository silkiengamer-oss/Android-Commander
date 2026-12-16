#!/data/data/com.termux/files/usr/bin/bash
# State is local, private, and contains only process identity and exit categories.
base="$HOME/.android-commander-app"
rdc_entry="$base/rdc/node_modules/@wonderwhy-er/desktop-commander/dist/index.js"
valid_token(){ [[ "${1:-}" =~ ^[a-zA-Z0-9-]{1,80}$ ]]; }
proc_start(){
 local pid="${1:-}" raw rest; local -a fields
 [[ "$pid" =~ ^[1-9][0-9]{0,9}$ ]] || return 1
 raw=$(cat "/proc/$pid/stat" 2>/dev/null) || return 1
 rest="${raw##*) }"; read -r -a fields <<< "$rest"
 [[ "${fields[0]:-}" != Z && "${fields[19]:-}" =~ ^[0-9]+$ ]] || return 1
 printf '%s\n' "${fields[19]}"
}
proc_matches(){
 local actual
 [[ "${2:-}" =~ ^[0-9]+$ ]] || return 1
 actual=$(proc_start "$1") && [[ "$actual" == "$2" ]]
}
is_child(){
 local -a args=();local executable
 proc_matches "$1" "$2" || return 1
 mapfile -d '' -t args < "/proc/$1/cmdline" 2>/dev/null || return 1
 executable="${args[0]:-}"
 [[ "${executable##*/}" == node && "${args[1]:-}" == "$rdc_entry" && "${args[2]:-}" == remote ]]
}
is_supervisor(){
 local -a args=();local executable
 proc_matches "$1" "$2" || return 1
 mapfile -d '' -t args < "/proc/$1/cmdline" 2>/dev/null || return 1
 executable="${args[0]:-}"
 [[ "${executable##*/}" == bash && "${args[1]:-}" == "$base/start.sh" ]]
}
atomic_line(){
 local target="$1" line="$2" tmp
 tmp=$(mktemp "$base/write.XXXXXX") || return 1
 if ! printf '%s\n' "$line" > "$tmp" || ! mv -f "$tmp" "$target"; then rm -f "$tmp"; return 1; fi
}
request_open(){
 local token="$1" pid="$2" born
 valid_token "$token" && born=$(proc_start "$pid") || return 1
 mkdir -p "$base" || return 1
 atomic_line "$base/request.$token" "$pid $born"
}
request_live(){
 local token="$1" pid born extra
 valid_token "$token" || return 1
 [[ -r "$base/request.$token" ]] || return 1
 read -r pid born extra 2>/dev/null < "$base/request.$token" || return 1
 [[ -z "$extra" ]] && proc_matches "$pid" "$born"
}
request_close(){ valid_token "$1" && rm -f -- "$base/request.$1"; }
any_request(){
 local path token
 for path in "$base"/request.*; do
  [[ -f "$path" ]] || continue
  token="${path##*.}"
  if request_live "$token"; then return 0; fi
 done
 return 1
}
session_read(){
 local extra
 st_token='' st_pid='' st_born='' st_child='' st_child_born=''
 [[ -r "$base/session.state" ]] || return 1
 read -r st_token st_pid st_born st_child st_child_born extra < "$base/session.state" || return 1
 valid_token "$st_token" && [[ -z "$extra" && "$st_pid" =~ ^[1-9][0-9]{0,9}$ && "$st_born" =~ ^[0-9]+$ && "$st_child" =~ ^[0-9]{1,10}$ && "$st_child_born" =~ ^[0-9]+$ ]]
}
legacy_child(){
 legacy_pid=$(cat "$base/rdc.pid" 2>/dev/null || true)
 legacy_born=$(proc_start "$legacy_pid") || return 1
 is_child "$legacy_pid" "$legacy_born"
}
session_read_status(){
 # SESSION: 0=idle,1=starting,2=running,3=stopping,4=interrupted,5=ended,6=unmanaged/legacy.
 session=0; rdc_active=0
 if session_read; then
  if is_child "$st_child" "$st_child_born"; then
   rdc_active=1
   if ! is_supervisor "$st_pid" "$st_born"; then session=6
   elif request_live "$st_token"; then session=2
   else session=3; fi
   return
  fi
  if is_supervisor "$st_pid" "$st_born"; then
   if request_live "$st_token"; then session=1; else session=3; fi
   return
  fi
 fi
 if legacy_child; then session=6;rdc_active=1;return;fi
 if any_request; then session=1;return;fi
 if [[ -f "$base/session.state" ]]; then session=4;return;fi
 case "$(cat "$base/session.last" 2>/dev/null || true)" in
  FAILED) session=4;;
  STOPPED|ENDED) session=5;;
 esac
}
