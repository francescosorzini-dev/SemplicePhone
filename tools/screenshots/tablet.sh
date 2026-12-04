#!/usr/bin/env bash
# Prova su tablet: da Android 16 (target 36+) i tablet ignorano il blocco in verticale, quindi la
# Home deve reggere anche in orizzontale. Screenshot della Home in verticale e in orizzontale,
# del conto alla rovescia SOS in orizzontale e della Home dopo la rotazione; fallisce se l'app va in
# crash. Lanciato da .github/workflows/tablet.yml (le immagini finiscono sul ramo «screenshots-tablet»).
set -uo pipefail
cd "$(dirname "$0")"
APK=$1; OUT=$2; mkdir -p "$OUT"
P=app.semplicephone

adb root >/dev/null; adb wait-for-device; sleep 2
adb install -r "$APK"
adb shell settings put system screen_off_timeout 1800000
adb shell svc power stayon true
adb shell cmd role add-role-holder android.app.role.HOME $P 0 || true
for L0 in com.google.android.apps.nexuslauncher com.android.launcher3; do adb shell pm disable-user --user 0 $L0 >/dev/null 2>&1 || true; done
adb shell settings put global hide_error_dialogs 1 || true
for perm in POST_NOTIFICATIONS CALL_PHONE READ_CONTACTS; do adb shell pm grant $P android.permission.$perm 2>/dev/null || true; done
adb shell cmd locale set-app-locales $P --locales it
python3 demo_config.py it > /tmp/c.json
adb push /tmp/c.json /data/local/tmp/c.json >/dev/null
adb shell am force-stop $P
adb shell "run-as $P sh -c 'mkdir -p files && cp /data/local/tmp/c.json files/config.json'"
adb logcat -b crash -c || true

home() { adb shell am start -W -a android.intent.action.MAIN -c android.intent.category.HOME >/dev/null; }
rotate() { adb shell settings put system accelerometer_rotation 0; adb shell settings put system user_rotation "$1"; sleep 3; }
shot() { sleep "${2:-2}"; adb exec-out screencap -p > "$OUT/$1.png"; adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1; adb shell cat /sdcard/ui.xml > "$OUT/$1.xml" || true; echo "  $1"; }
size() { adb shell wm size | tail -1; }

rotate 0; home; shot 1_verticale 5
echo "schermo: $(size)"
rotate 1; shot 2_orizzontale 3
home; shot 3_orizzontale_riaperta 3
# SOS tenuto premuto in orizzontale: le coordinate del riquadro dall'albero dell'interfaccia.
B=$(python3 - "$OUT/3_orizzontale_riaperta.xml" <<'PY'
import re, sys
x = open(sys.argv[1], encoding='utf-8', errors='ignore').read()
for m in re.finditer(r'<node [^>]*>', x):
    n = m.group(0)
    if re.search(r'(text|content-desc)="SOS', n):
        a, b, c, d = map(int, re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', n).groups())
        print((a + c) // 2, (b + d) // 2); break
PY
)
if [ -n "$B" ]; then
  adb shell input swipe $B $B 3500; shot 4_sos_orizzontale 1
  adb shell input keyevent BACK; sleep 1

else
  echo "::warning::riquadro SOS non trovato in orizzontale"
fi
rotate 0; home; shot 5_di_nuovo_verticale 3

if adb logcat -b crash -d | grep -q "$P"; then
  adb logcat -b crash -d > "$OUT/crash.txt"
  echo "::error::❌ crash dell'app sul tablet"; exit 1
fi
echo "✅ tablet: nessun crash"
