#!/usr/bin/env bash
set -euo pipefail
export PATH="$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$ANDROID_HOME/cmdline-tools/latest/bin:$PATH"
export ANDROID_USER_HOME="$HOME/.android"
export ANDROID_AVD_HOME="$ANDROID_USER_HOME/avd"
mkdir -p "$ANDROID_AVD_HOME"
api=${1:-35}
image="system-images;android-$api;google_apis;x86_64"
sudo chmod 666 /dev/kvm
sdkmanager "emulator" "platform-tools" "$image" >/dev/null
echo no | avdmanager create avd --force --name av --package "$image"
avdmanager list avd
find "$HOME" -name av.ini -print 2>/dev/null || true
"$ANDROID_HOME/emulator/emulator" -list-avds | grep -Fx av
"$ANDROID_HOME/emulator/emulator" @av -no-window -no-boot-anim -no-audio -no-snapshot -gpu swiftshader -camera-back none -camera-front none > emulator.log 2>&1 &
emulator_pid=$!
adb start-server
for i in {1..90}; do
    kill -0 "$emulator_pid" || { tail -60 emulator.log; exit 1; }
    if adb get-state 2>/dev/null | grep -qx device; then break; fi
    sleep 2
done
for i in {1..150}; do
    if [[ $(adb shell getprop sys.boot_completed | tr -d '\r') == 1 ]]; then
        adb shell input keyevent 82
        bash ci/recovery.sh
        exit 0
    fi
    sleep 2
done
tail -60 emulator.log
exit 1
