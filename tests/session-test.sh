#!/usr/bin/env bash
# Isolated processes only: a tiny Node test service, not RDC or a real Android device.
set -euo pipefail
root=$(cd "$(dirname "$0")/.." && pwd)
tmp=$(mktemp -d)
export HOME="$tmp/home" SESSION_TEST_LOG="$tmp/wake.log"
base="$HOME/.android-commander-app"
mkdir -p "$base" "$tmp/bin"
cp "$root"/assets/* "$base/"
export PATH="$tmp/bin:$PATH"
source "$base/session-common.sh"
runner=''
cleanup(){
 set +e
 bash "$base/stop.sh" >/dev/null 2>&1
 if [[ -n "$runner" ]]; then wait "$runner" 2>/dev/null; fi
 rm -rf "$tmp"
}
trap cleanup EXIT
cat > "$tmp/bin/termux-wake-lock" <<'MOCK'
#!/usr/bin/env bash
echo lock >> "$SESSION_TEST_LOG"
MOCK
cat > "$tmp/bin/termux-wake-unlock" <<'MOCK'
#!/usr/bin/env bash
echo unlock >> "$SESSION_TEST_LOG"
MOCK
cat > "$tmp/bin/adb" <<'MOCK'
#!/usr/bin/env bash
exit 1
MOCK
chmod +x "$tmp/bin/"*
mkdir -p "$(dirname "$rdc_entry")"
cat > "$rdc_entry" <<'MOCK'
if(process.env.MOCK_EXIT==='1')process.exit(7);
process.on('SIGTERM',()=>process.exit(0));
setInterval(()=>{},1000);
MOCK
cat > "$base/reconnect.sh" <<'MOCK'
#!/usr/bin/env bash
sleep 2
MOCK
await_state(){
 local want="$1"
 for i in $(seq 1 80); do
  session_read_status
  [[ "$session" == "$want" ]] && return 0
  sleep 0.1
 done
 echo "expected session $want, got $session" >&2
 return 1
}
assert(){ "$@" || { echo "Assertion failed: $*" >&2;exit 1; }; }
run_start(){ bash "$base/start.sh" "$@" > "$tmp/start.log" 2>&1 & runner=$!; }
# No server is launched if a request is cancelled while preparation is still pending.
request_open before-prep "$BASHPID"
await_state 1
bash "$base/stop.sh" | grep -q 'Inicio cancelado'
! request_live before-prep
bash "$base/start.sh" --request before-prep --without-adb
await_state 0
# A normal start cancelled while reconnecting must never launch its child.
run_start
await_state 1
bash "$base/stop.sh"
wait "$runner";runner=''
await_state 5
[[ ! -f "$SESSION_TEST_LOG" ]]
# Active local service can only be stopped by its verified identity.
run_start --without-adb
await_state 2
output=$(cat "$base/adb-common.sh" "$base/session-common.sh" "$base/probe.sh" | bash)
grep -q '^RDC=1$' <<< "$output"
grep -q '^SESSION=2$' <<< "$output"
session_read
original="$st_child";born="$st_child_born"
assert is_child "$original" "$born"
set +e
bash "$base/start.sh" --without-adb > "$tmp/duplicate.log" 2>&1
rc=$?
set -e
[[ "$rc" == 3 ]]
bash "$base/stop.sh"
wait "$runner";runner=''
await_state 5
! is_child "$original" "$born"
[[ "$(cat "$SESSION_TEST_LOG")" == $'lock\nunlock' ]]
# Unexpected exit is exposed without restarting it.
MOCK_EXIT=1 bash "$base/start.sh" --without-adb > "$tmp/exit.log" 2>&1 & runner=$!
set +e;wait "$runner";rc=$?;set -e;runner=''
[[ "$rc" == 7 ]]
await_state 4
# A forged/reused PID is never signalled, even if a stale record refers to it.
sleep 20 & unrelated=$!
unrelated_born=$(proc_start "$unrelated")
atomic_line "$base/session.state" "stale $unrelated $unrelated_born $unrelated $unrelated_born"
atomic_line "$base/rdc.pid" "$unrelated"
bash "$base/stop.sh"
kill -0 "$unrelated"
kill "$unrelated";wait "$unrelated" || true
await_state 4
echo SESSION_TESTS_OK
