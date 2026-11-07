#!/usr/bin/env bash
# Runs the Pleos Connect emulator outside Android Studio.
set -euo pipefail

case "$(uname -s)" in
  Darwin) DEFAULT_SDK="$HOME/Library/Android/sdk" ;;
  *) DEFAULT_SDK="$HOME/Android/Sdk" ;;
esac
SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$DEFAULT_SDK}}"
AVD="${PLEOS_AVD:-}"
EMULATOR="$SDK/emulator/emulator"
ADB="$SDK/platform-tools/adb"
LOG="${TMPDIR:-/tmp}/pleos-emulator.log"
CONSOLE_PORT="${PLEOS_CONSOLE_PORT:-8282}"
GPU="${PLEOS_GPU:-host}"

pick_avd() {
  [ -n "$AVD" ] || AVD="$("$EMULATOR" -list-avds | grep -i pleos | head -n 1 || true)"
  if [ -z "$AVD" ]; then
    echo "No Pleos AVD found. Create one in Android Studio or set PLEOS_AVD."; exit 1
  fi
}

open_url() {
  if command -v open >/dev/null; then open "$1"; elif command -v xdg-open >/dev/null; then xdg-open "$1"; fi
}

case "${1:-}" in
  start)
    if "$ADB" devices | grep -q '^emulator-'; then
      echo "Emulator already running."; exit 0
    fi
    pick_avd
    # -no-snapshot: always cold boot (required for VHAL) and never write a RAM snapshot to disk
    nohup "$EMULATOR" -avd "$AVD" -no-snapshot -no-boot-anim -gpu "$GPU" >"$LOG" 2>&1 &
    echo "Started $AVD (pid $!). Log: $LOG"
    ;;
  wait)
    "$ADB" wait-for-device
    until [ "$("$ADB" shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = "1" ]; do sleep 2; done
    echo "Boot completed."
    ;;
  stop)
    "$ADB" emu kill 2>/dev/null || echo "No emulator running."
    ;;
  status)
    "$ADB" devices -l
    ;;
  console)
    # The Virtual Console listens on 8088 inside the guest; only the host side is configurable.
    "$ADB" forward "tcp:$CONSOLE_PORT" tcp:8088 >/dev/null
    echo "Virtual Console: http://127.0.0.1:$CONSOLE_PORT"
    open_url "http://127.0.0.1:$CONSOLE_PORT"
    ;;
  launch)
    "$ADB" shell am start -n io.github.rulecade/.MainActivity
    ;;
  *)
    echo "usage: $0 {start|wait|stop|status|console|launch}"; exit 1
    ;;
esac
