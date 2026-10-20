#!/bin/bash
# Called by the emulator step in CI: install the demo APK and run the UI tour.
mkdir -p tour
{
  for i in 1 2 3 4 5; do adb install -r apk/app-debug.apk && break; sleep 20; done
  adb shell settings put system screen_off_timeout 1800000
  python tools/demo_tour.py tour
} > tour/run.log 2>&1 || true
exit 0
