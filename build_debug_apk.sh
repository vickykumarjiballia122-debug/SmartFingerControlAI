#!/usr/bin/env bash
set -euo pipefail
if [ ! -f app/src/main/assets/hand_landmarker.task ]; then
  echo "Missing app/src/main/assets/hand_landmarker.task; download the official MediaPipe Hand Landmarker model first."
  exit 1
fi
gradle assembleDebug
echo "APK: app/build/outputs/apk/debug/app-debug.apk"
