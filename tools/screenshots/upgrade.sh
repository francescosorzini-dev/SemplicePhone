#!/usr/bin/env bash
# Aggiornamento come sul telefono: versione vecchia configurata (config di prova), poi la nuova sopra.
# Salva schermate, albero dell'interfaccia e log dei crash; esce con errore se l'app va in crash.
set -uo pipefail
cd "$(dirname "$0")"
OLD=$1; NEW=$2; OUT=$3; mkdir -p "$OUT"
P=app.semplicephone
adb wait-for-device; sleep 2
adb shell settings put system screen_off_timeout 1800000; adb shell svc power stayon true
home() { adb shell am start -W -a android.intent.action.MAIN -c android.intent.category.HOME >/dev/null; }
shot() { sleep "${2:-3}"; adb exec-out screencap -p > "$OUT/$1.png"; adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1; adb shell cat /sdcard/ui.xml > "$OUT/$1.xml" 2>/dev/null || true; }

adb install "$OLD" || { echo "::error::installazione vecchia fallita"; exit 1; }
adb shell cmd role add-role-holder android.app.role.HOME $P 0 || true
for L0 in com.google.android.apps.nexuslauncher com.android.launcher3; do adb shell pm disable-user --user 0 $L0 >/dev/null 2>&1 || true; done
for perm in POST_NOTIFICATIONS CALL_PHONE READ_CONTACTS READ_PHONE_STATE ACCESS_FINE_LOCATION; do adb shell pm grant $P android.permission.$perm 2>/dev/null || true; done
adb shell cmd locale set-app-locales $P --locales it
python3 demo_config.py it > /tmp/c.json
adb push /tmp/c.json /data/local/tmp/c.json >/dev/null
adb shell "run-as $P sh -c 'mkdir -p files && cp /data/local/tmp/c.json files/config.json'" || echo "::warning::run-as non riuscito"
home; shot 1_vecchia 8
adb shell dumpsys package $P | grep -m1 versionName | tee "$OUT/old-version.txt"

adb logcat -c; adb logcat -b crash -c || true
adb install -r "$NEW" || { echo "::error::aggiornamento rifiutato"; exit 1; }
adb shell dumpsys package $P | grep -m1 versionName | tee "$OUT/new-version.txt"
home; shot 2_nuova 10
home; shot 3_nuova_riaperta 5
adb logcat -b crash -d > "$OUT/crash.txt" || true
adb logcat -d -v time "*:E" > "$OUT/errors.txt" || true
if grep -q "$P" "$OUT/crash.txt"; then
  echo "::error::❌ crash dopo l'aggiornamento"; sed -n 1,60p "$OUT/crash.txt"; exit 1
fi
echo "✅ aggiornamento senza crash"
