#!/bin/bash
# CI only: boot an Android emulator, install the demo APK and run the UI tour. Everything is logged into tour/.
mkdir -p tour
exec > tour/emulator-setup.log 2>&1
set -x
export ANDROID_SDK_ROOT="$ANDROID_HOME"
BIN="$ANDROID_HOME/cmdline-tools/latest/bin"
IMG="system-images;android-30;default;x86_64"
export ANDROID_AVD_HOME="$HOME/.android/avd"
mkdir -p "$ANDROID_AVD_HOME"
env | grep -i android
ls -l /dev/kvm || true
# hosted runners are tight on disk: drop toolchains we don't need
sudo rm -rf /usr/share/dotnet /opt/ghc /usr/local/.ghcup /opt/hostedtoolcache/CodeQL "$ANDROID_HOME/ndk" /usr/local/share/boost /usr/local/lib/node_modules || true
df -h / "$HOME"
yes | "$BIN/sdkmanager" --licenses > /dev/null
"$BIN/sdkmanager" "$IMG" "emulator" "platform-tools" > tour/sdk.log 2>&1
echo no | "$BIN/avdmanager" create avd -n demo -k "$IMG" -d pixel_6 --force -p "$ANDROID_AVD_HOME/demo.avd"
ls -la "$ANDROID_AVD_HOME"
printf 'disk.dataPartition.size=2048M\nhw.ramSize=2048\nhw.keyboard=yes\n' >> "$ANDROID_AVD_HOME/demo.avd/config.ini"
"$ANDROID_HOME/emulator/emulator" -list-avds
export PATH="$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$PATH"
nohup emulator -avd demo -no-window -gpu swiftshader_indirect -noaudio -no-boot-anim -no-snapshot -camera-back none -camera-front none -no-metrics -partition-size 2048 > tour/emulator.log 2>&1 &
sleep 20
timeout 300 adb wait-for-device
for i in $(seq 1 180); do
  [ "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = "1" ] && adb shell pm path android > /dev/null 2>&1 && break
  sleep 5
done
sleep 30
adb shell getprop sys.boot_completed
adb shell settings put global window_animation_scale 0
adb shell settings put global transition_animation_scale 0
adb shell settings put global animator_duration_scale 0
adb shell input keyevent 82
bash tools/run_tour.sh
adb emu kill || true
