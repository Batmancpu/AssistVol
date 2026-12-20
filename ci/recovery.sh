#!/usr/bin/env bash
set -Eeuo pipefail
pkg=com.mangoloads.assistvol
tile=$pkg/.features.quicktile.RestoreTileService
diagnose() {
  adb shell dumpsys activity services "$pkg" | head -100 || :
  adb shell dumpsys window windows | grep -A25 'package=com.mangoloads.assistvol appop=SYSTEM_ALERT_WINDOW' || :
  adb shell dumpsys window windows | grep -E 'mCurrentFocus|AssistVol|assistvol|APPLICATION_OVERLAY' || :
  adb logcat -d | grep -E 'AndroidRuntime|assistvol|FATAL EXCEPTION' | tail -90 || :
}
trap diagnose ERR
set -x
adb shell input keyevent 82
sleep 3
adb root
adb wait-for-device
adb install -r AssistVol.apk
adb shell am start -W -n "$pkg/.home.HomeActivity"
adb shell am start -W -a android.settings.SETTINGS
sleep 1
adb shell cmd statusbar add-tile "$tile"
# Limit the disposable emulator to one page. Older SystemUI opens on the last page.
adb shell "settings put secure sysui_qs_tiles 'custom($tile),bt,flashlight'"
sleep 2
adb shell settings get secure sysui_qs_tiles
adb shell settings get secure sysui_qs_tiles | grep -q assistvol
adb logcat -b all -c
# SystemUI drops synthetic click-tile requests to an unbound, non-listening tile.
# Reproduce opening the shade before a user tap. Never retry the click.
open_shade() {
  adb shell cmd statusbar expand-settings
  sleep 1
  for i in {1..15}; do
    # Android 17 may ignore expansion while a collapse animation finishes.
    # Reopen only the shade, never send a second recovery tap.
    if (( i % 3 == 0 )); then
      adb shell cmd statusbar expand-settings
      sleep 1
    fi
    if adb shell 'uiautomator dump /data/local/tmp/qs.xml >/dev/null && cat /data/local/tmp/qs.xml' | grep -E 'AssistVol|Tap to restore|Allow display over other apps|Button visible' >/dev/null; then
      return 0
    fi
    # Some images asynchronously repopulate default tiles and jump to the last page.
    if adb shell cat /data/local/tmp/qs.xml | grep -E 'Page [2-9] of' >/dev/null; then
      size=$(adb shell wm size | tail -1 | tr -d '\r' | awk '{print $NF}')
      width=${size%x*}
      height=${size#*x}
      adb shell input swipe "$((width / 5))" "$((height / 3))" "$((width * 4 / 5))" "$((height / 3))" 300
      sleep .5
    fi
    sleep .3
  done
  adb shell cat /data/local/tmp/qs.xml
  return 1
}
tap() {
  adb shell cmd statusbar click-tile "$tile"
}
close_shade() {
  adb shell cmd statusbar collapse
  sleep 1.5
}
overlays() {
  adb shell dumpsys window windows | awk '/Window #[0-9]+ Window\{/ {ours=0} /package=com\.mangoloads\.assistvol appop=SYSTEM_ALERT_WINDOW/ {ours=1} ours && /ty=APPLICATION_OVERLAY/ {count++; ours=0} END {print count+0}'
}
foreground() {
  adb shell dumpsys activity activities | grep -E '(topResumedActivity|mResumedActivity).*com.android.settings' >/dev/null
}
check() {
  open_shade
  local start=$(date +%s%3N)
  tap
  for i in {1..40}; do
    if [[ $(overlays) == 1 ]]; then break; fi
    sleep .15
  done
  echo "Overlay check after $(( $(date +%s%3N) - start )) ms including ADB overhead"
  [[ $(overlays) == 1 ]]
  close_shade
  foreground
}
foreground
open_shade
tap
close_shade
sleep 1
[[ $(overlays) == 0 ]]
foreground
adb shell appops set "$pkg" SYSTEM_ALERT_WINDOW allow
check
open_shade
adb shell "for i in \$(seq 1 100); do cmd statusbar click-tile $tile; done"
close_shade
sleep 2
[[ $(overlays) == 1 ]]
foreground
adb shell wm size 1920x1080
sleep 2
[[ $(overlays) == 1 ]]
adb shell wm size reset
sleep 2
# Android 13 introduced the foreground service task manager.
if (( $(adb shell getprop ro.build.version.sdk | tr -d '\r') >= 33 )); then
  adb shell cmd activity stop-app "$pkg"
  sleep 1
  [[ $(overlays) == 0 ]]
  check
fi
pid=$(adb shell pidof "$pkg" | tr -d '\r')
adb shell kill -9 "$pid"
sleep .3
check
adb shell appops set "$pkg" SYSTEM_ALERT_WINDOW deny
sleep 2
open_shade
tap
close_shade
sleep 1
[[ $(overlays) == 0 ]]
adb shell appops set "$pkg" SYSTEM_ALERT_WINDOW allow
check
adb logcat -b events -d > events.log
if grep -E 'wm_(create|resume|restart|new_intent)_activity.*com.mangoloads.assistvol' events.log; then exit 1; fi
adb shell dumpsys meminfo "$pkg" | grep -E 'TOTAL PSS|TOTAL RSS|TOTAL:|TOTAL +[0-9]'
adb shell dumpsys cpuinfo | grep assistvol || :
adb install -r AssistVol.apk
adb shell am start -W -n "$pkg/.home.HomeActivity"
sleep 2
[[ $(overlays) == 1 ]]
echo "Overlay setting persisted across reinstall"
