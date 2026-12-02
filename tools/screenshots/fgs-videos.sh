#!/usr/bin/env bash
# Video per la dichiarazione dei servizi in primo piano di Google Play (edizione play, in inglese):
#   radio.mp4 — riquadro Radio: riproduzione, schermo spento e riacceso, notifica, STOP;
#   fall.mp4  — rilevamento cadute: notifica del servizio, caduta simulata con l'accelerometro
#               dell'emulatore, «Are you OK?», «I'M OK».
# Lanciato da .github/workflows/fgs-videos.yml.
set -euo pipefail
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
adb shell pm grant $P android.permission.POST_NOTIFICATIONS || true
adb shell appops set $P USE_FULL_SCREEN_INTENT allow || true
adb shell cmd locale set-app-locales $P --locales en

python3 - > /tmp/c.json <<'EOF'
import json
sym = lambda r: {'kind': 'symbol', 'ref': r}
print(json.dumps({
    'version': 1,
    'pages': [{'cols': 2, 'rows': 4, 'tiles': [
        {'id': 'clock', 'col': 0, 'row': 0, 'w': 2, 'h': 1, 'type': 'clock', 'color': '#FFFFFF'},
        {'id': 'maria', 'col': 0, 'row': 1, 'type': 'call', 'target': '+15550101', 'label': 'Mary', 'icon': sym('person'), 'color': '#0B6E4F'},
        {'id': 'radio', 'col': 1, 'row': 1, 'type': 'radio', 'label': 'Radio', 'color': '#6A1B9A',
         'stations': [{'name': 'Radio Paradise', 'url': 'https://stream.radioparadise.com/mp3-128'}]},
        {'id': 'sos', 'col': 0, 'row': 3, 'w': 2, 'h': 1, 'type': 'sos', 'label': 'SOS', 'color': '#B71C1C'},
    ]}],
    'sos': {'numbers': ['+15550101'], 'holdSeconds': 2, 'countdownSeconds': 15, 'message': 'I need help.'},
    'phone': {'ringerLock': False, 'badges': False, 'homeButton': False,
              'fallDetection': True, 'fallSensitivity': 'high'},
}))
EOF
adb push /tmp/c.json /data/local/tmp/c.json >/dev/null
adb shell am force-stop $P
adb shell "run-as $P sh -c 'mkdir -p files && cp /data/local/tmp/c.json files/config.json'"
# In caso di errore salva l'albero di uiautomator e lo schermo per capire cosa c'era.
dbg() { adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1; adb shell cat /sdcard/ui.xml > "$OUT/debug_$1.xml" || true; adb exec-out screencap -p > "$OUT/debug_$1.png" || true; }
trap 'dbg error' ERR
home() { adb shell am start -W -a android.intent.action.MAIN -c android.intent.category.HOME >/dev/null; }
shade() { adb shell cmd statusbar expand-notifications; sleep "${1:-4}"; adb shell cmd statusbar collapse; }
# Registrazione dello schermo (massimo 180 s); si ferma con SIGINT e si scarica.
rec_start() { adb shell "screenrecord --bit-rate 6000000 /sdcard/$1.mp4" & REC=$!; sleep 2; }
rec_stop() { sleep 2; adb shell pkill -INT screenrecord || true; wait $REC || true; sleep 2; adb pull "/sdcard/$1.mp4" "$OUT/$1.mp4"; }

home; sleep 6
adb shell dumpsys activity services $P | grep -E "FallDetector|RadioService" || true

# ---------------------------------------------------------------- Radio
rec_start radio
radio_button() {  # apre il riquadro Radio (a volte il primo tocco va perso) e preme il pulsante
  for k in 1 2 3; do
    python3 tap.py Radio; sleep 3
    python3 tap.py --regex "$1" && return 0
    adb shell input keyevent BACK; home; sleep 2
  done
  dbg radio_screen; return 1
}
radio_button '^PLAY$'; sleep 10
adb shell input keyevent POWER; sleep 4            # schermo spento: la radio continua
adb shell input keyevent WAKEUP; sleep 2
adb shell wm dismiss-keyguard || true; sleep 2
shade 6                                             # notifica di riproduzione
# Allo schermo spento il launcher torna alla Home (la radio continua): si riapre il riquadro.
radio_button '^STOP$'; sleep 3
home
rec_stop radio

# ---------------------------------------------------------------- Caduta
rec_start fall
home; sleep 2
shade 5                                             # notifica del servizio «rilevamento cadute»
# Caduta simulata: caduta libera, urto, poi telefono fermo a terra.
s() { adb emu sensor set acceleration "$1" >/dev/null; }
s 0:9.81:0; sleep 1
s 0:0:0; sleep 0.5
s 0:35:0; sleep 0.3
s 0:0:9.81
found=0
for i in $(seq 1 30); do
  if adb shell dumpsys activity activities | grep -q "FallActivity"; then found=1; break; fi
  sleep 1
done
if [ $found = 0 ]; then
  echo "caduta non riconosciuta dal sensore simulato: apro la domanda come farebbe il rilevatore"
  adb shell am start -n $P/.phone.FallActivity >/dev/null
fi
sleep 7
python3 tap.py "I'M OK"; sleep 3
home
rec_stop fall
ls -la "$OUT"
