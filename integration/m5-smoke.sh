#!/usr/bin/env bash
# For an ephemeral CI emulator only. Does not change the user's launcher or device settings.
set -euo pipefail
[[ "${GITHUB_ACTIONS:-}" == true && "$(adb shell getprop ro.kernel.qemu | tr -d '\r')" == 1 ]]
pkg=fi.palonkorpi.sidehome.m5.debug
activity=$pkg/fi.palonkorpi.sidehome.MainActivity
mkdir -p smoke-output
trap 'adb logcat -b crash -d | tee smoke-output/crash.txt' EXIT
adb install -r android/app/build/outputs/apk/debug/app-debug.apk
adb shell wm size 480x640
adb shell wm density 320
adb shell input keyevent KEYCODE_WAKEUP
adb shell wm dismiss-keyguard
adb shell cmd package set-home-activity "$activity"
adb shell am start -W -a android.intent.action.MAIN -c android.intent.category.HOME -n "$activity"
snapshot() {
  sleep 2
  adb exec-out screencap -p > "smoke-output/$1.png"
  adb shell uiautomator dump /sdcard/window.xml
  adb exec-out cat /sdcard/window.xml > "smoke-output/$1.xml"
  grep -Fq "package=\"$pkg\"" "smoke-output/$1.xml"
}
snapshot intro
# Back dismisses the coach, then declines the optional wallpaper feature.
adb shell input keyevent KEYCODE_BACK
sleep 1
adb shell input keyevent KEYCODE_BACK
snapshot home
adb shell input keyevent KEYCODE_0
snapshot drawer
grep -iq 'search' smoke-output/drawer.xml
adb shell input keyevent KEYCODE_DPAD_DOWN
adb shell input keyevent KEYCODE_BACK
snapshot returned
! grep -iq 'text="Search"' smoke-output/returned.xml
adb shell settings put system font_scale 1.3
snapshot large-text
echo "Android 13 smoke checks passed at 240x320 dp."
