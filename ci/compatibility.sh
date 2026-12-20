#!/usr/bin/env bash
set -euo pipefail
api=$1
# Android 10 and 12 do not expose the Android 13 foreground task manager.
# Kill the process via emulator ADB for the cold-start case on older images.
if (( api < 33 )); then
    sed -i '/^adb shell cmd activity stop-app/,/^check$/d' ci/recovery.sh
fi
bash ci/start-emulator.sh "$api"
