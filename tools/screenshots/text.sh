#!/usr/bin/env bash
# Prova delle scritte: telefono stretto (360 dp) e carattere di sistema grande (130%), nelle 5 lingue,
# con «Scritte maiuscole» spenta e accesa. Fallisce se:
#   - una scritta adattata (pulsanti, titoli, riquadri) va a capo a metà parola o viene troncata
#     (l'app lo annota nel registro con l'etichetta TextAudit quando esiste files/text-audit);
#   - con le maiuscole spente compare una parola tutta maiuscola che non è una sigla.
# Schermate: Home, conto alla rovescia SOS, impostazioni (tutte le voci), telefono, copia di sicurezza,
# configurazione guidata. Lanciato da .github/workflows/checks.yml (job «text»).
set -uo pipefail
cd "$(dirname "$0")"
APK=$1; OUT=$2; mkdir -p "$OUT"
P=app.semplicephone
RES=../../app/src/main/res
FAILS=0

adb root >/dev/null; adb wait-for-device; sleep 2
adb install -r "$APK"
adb shell settings put system screen_off_timeout 1800000
adb shell svc power stayon true
# Subito dopo l'avvio lo schermo può essere spento o bloccato: i tocchi andrebbero persi.
adb shell input keyevent WAKEUP; adb shell wm dismiss-keyguard; sleep 2
adb shell cmd role add-role-holder android.app.role.HOME $P 0 || true
for L0 in com.google.android.apps.nexuslauncher com.android.launcher3; do adb shell pm disable-user --user 0 $L0 >/dev/null 2>&1 || true; done
adb shell settings put global hide_error_dialogs 1 || true
for perm in POST_NOTIFICATIONS CALL_PHONE READ_CONTACTS ACCESS_FINE_LOCATION ACCESS_COARSE_LOCATION SEND_SMS; do
  adb shell pm grant $P android.permission.$perm 2>/dev/null || true
done
# 1080 px a 480 dpi = 360 dp di larghezza; carattere al 130%.
adb shell wm size 1080x2400
adb shell wm density 480
adb shell settings put system font_scale 1.3

home() { adb shell am start -W -a android.intent.action.MAIN -c android.intent.category.HOME >/dev/null; }
back() { adb shell input keyevent KEYCODE_BACK; sleep 1; }
down() { adb shell input swipe 540 1900 540 600 400; sleep 1; }
up() { for _ in 1 2 3 4 5; do adb shell input swipe 540 600 540 1900 200; done; sleep 1; }
str() {  # testo di una stringa dell'app nella lingua $L
  python3 - "$RES" "$L" "$1" <<'EOF'
import sys, re, html
res, lang, name = sys.argv[1:]
for d in ([f'values-{lang}'] if lang != 'en' else []) + ['values']:
    try: s = open(f'{res}/{d}/strings.xml', encoding='utf-8').read()
    except FileNotFoundError: continue
    m = re.search(r'<string name="%s"[^>]*>(.*?)</string>' % re.escape(name), s, re.S)
    if m:
        t = html.unescape(m.group(1)).replace("\\'", "'").replace('\\"', '"')
        print(re.sub(r'%\d\$[sd]', '.*', t)); break
EOF
}
N=0
dump() {  # salva albero e schermata
  N=$((N + 1)); local f="$OUT/$TAG-$(printf %02d $N)-$1"
  for _ in 1 2 3 4 5; do
    adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
    adb shell cat /sdcard/ui.xml > "$f.xml" 2>/dev/null
    grep -q '<hierarchy' "$f.xml" && break; sleep 1
  done
  adb exec-out screencap -p > "$f.png" || true
  LAST="$f.xml"
}
shows() {  # l'ultima schermata contiene la stringa $1 (es. il titolo): se no, la schermata non si è aperta (o l'app si è chiusa)
  python3 -c 'import html, sys; sys.exit(0 if html.unescape(sys.argv[1]).casefold() in html.unescape(open(sys.argv[2], encoding="utf-8").read()).casefold() else 1)' "$(str "$1")" "$LAST"
}
tapt() { python3 tap.py --regex "^$(str "$1")\$" >/dev/null 2>&1; }
taps() { up; python3 tap.py --scroll --regex "^$(str "$1")\$" >/dev/null 2>&1; }  # dall'alto, scorrendo
pin() {  # nessun PIN: si sceglie 1234 (due volte)
  dump pin
  for _ in 1 2; do for d in 1 2 3 4; do python3 tap.py "$d" >/dev/null 2>&1; done; python3 tap.py --scroll --regex "^$(str action_confirm)\$" >/dev/null 2>&1 || echo "::error::[$TAG] PIN: «$(str action_confirm)» non raggiungibile"; up; sleep 1; done
}

printf '<?xml version="1.0" encoding="utf-8" standalone="yes" ?>\n<map>\n    <boolean name="skipped" value="true" />\n</map>\n' > /tmp/wizard.xml
adb push /tmp/wizard.xml /data/local/tmp/wizard.xml >/dev/null

for CAPS in false true; do
  python3 - "$CAPS" > /tmp/t.json <<'EOF'
import json, sys, datetime
sym = lambda r: {'kind': 'symbol', 'ref': r}
day = lambda n: (datetime.date.today() + datetime.timedelta(days=n)).isoformat()
print(json.dumps({
    'version': 1,
    'pages': [{'cols': 2, 'rows': 5, 'tiles': [
        {'id': 'clock', 'col': 0, 'row': 0, 'w': 2, 'h': 1, 'type': 'clock', 'color': '#FFFFFF'},
        {'id': 'anna', 'col': 0, 'row': 1, 'type': 'call', 'target': '+15550101', 'label': 'Anna', 'icon': sym('person'), 'color': '#0B6E4F'},
        {'id': 'missed', 'col': 1, 'row': 1, 'type': 'missed_calls', 'color': '#FFD54F'},
        {'id': 'msg', 'col': 0, 'row': 2, 'type': 'messages', 'color': '#1565C0'},
        {'id': 'album', 'col': 1, 'row': 2, 'type': 'photos', 'label': 'Album', 'color': '#37474F', 'photos': ['media:' + 'a' * 64, 'media:' + 'b' * 64]},
        {'id': 'mag', 'col': 0, 'row': 3, 'type': 'magnifier', 'color': '#4E342E'},
        {'id': 'agenda', 'col': 1, 'row': 3, 'type': 'agenda', 'color': '#1F4FA8'},
        {'id': 'sos', 'col': 0, 'row': 4, 'type': 'sos', 'label': 'SOS', 'color': '#B71C1C'},
        {'id': 'search', 'col': 1, 'row': 4, 'type': 'search', 'color': '#1A1A1A'},
    ]}],
    'sos': {'numbers': ['+15550101'], 'holdSeconds': 2, 'countdownSeconds': 30, 'message': 'Help'},
    'reminders': [{'id': 'r1', 'time': '08:00', 'days': [], 'title': 'Pill', 'enabled': True, 'icon': 'pill'},
                  {'id': 'r2', 'time': '09:30', 'days': [1, 4], 'title': 'Gym', 'detail': 'Community centre, room 2', 'icon': 'walk'},
                  {'id': 'r3', 'time': '15:00', 'date': day(0), 'title': 'Doctor', 'icon': 'doctor'},
                  {'id': 'r4', 'time': '10:00', 'date': day(1), 'title': 'Hairdresser', 'icon': 'cards'},
                  {'id': 'r5', 'time': '11:15', 'date': day(2), 'title': 'Shopping', 'icon': 'cart'},
                  {'id': 'r6', 'time': '17:45', 'date': day(9), 'title': 'Birthday party', 'icon': 'cake'}],
    'phone': {'uppercase': sys.argv[1] == 'true', 'ringerLock': False, 'homeButton': True, 'fallDetection': False},
}))
EOF
  adb push /tmp/t.json /data/local/tmp/t.json >/dev/null
  # Due foto per l'album (una larga e una alta), come se le avesse mandate il portale.
  python3 - <<'PNG'
import struct, zlib
def png(path, w, h, rgb):
    raw = b''.join(b'\0' + bytes(rgb) * w for _ in range(h))
    chunk = lambda t, d: struct.pack('>I', len(d)) + t + d + struct.pack('>I', zlib.crc32(t + d))
    open(path, 'wb').write(b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', w, h, 8, 2, 0, 0, 0)) + chunk(b'IDAT', zlib.compress(raw)) + chunk(b'IEND', b''))
png('/tmp/a.img', 800, 500, (70, 130, 180)); png('/tmp/b.img', 500, 800, (200, 140, 60))
PNG
  adb push /tmp/a.img /data/local/tmp/a.img >/dev/null; adb push /tmp/b.img /data/local/tmp/b.img >/dev/null
  HA=$(printf 'a%.0s' $(seq 64)); HB=$(printf 'b%.0s' $(seq 64))
  for L in en it de fr es; do
    TAG="$L-caps_$CAPS"; N=0
    echo "== $TAG"
    adb shell am force-stop $P
    adb shell "run-as $P sh -c 'mkdir -p files shared_prefs && cp /data/local/tmp/t.json files/config.json && cp /data/local/tmp/wizard.xml shared_prefs/wizard.xml && rm -f shared_prefs/pin.xml && touch files/text-audit && mkdir -p files/media && cp /data/local/tmp/a.img files/media/$HA.img && cp /data/local/tmp/b.img files/media/$HB.img'"
    adb shell cmd locale set-app-locales $P --locales $L
    adb shell am force-stop $P
    adb logcat -c; adb logcat -c -b crash
    adb shell input keyevent WAKEUP; home; sleep 5; dump home
    # Conto alla rovescia SOS, poi annulla.
    python3 tap.py --long 3000 SOS >/dev/null 2>&1; sleep 2; dump sos
    tapt sos_cancel || back; sleep 2; home; sleep 2
    # Cerca un'app: campo vuoto (il testo d'esempio deve stare su una riga) e con una parola senza risultati.
    if tapt label_search; then sleep 2; dump search
      shows search_title || { echo "::error::[$TAG] ricerca: la schermata non si è aperta (l'app si è chiusa?)"; FAILS=$((FAILS + 1)); }
      adb shell input text hh; sleep 1; dump search_none; back; sleep 1; tapt action_close || back; sleep 2
    else echo "::error::[$TAG] ricerca non aperta"; FAILS=$((FAILS + 1)); fi
    home; sleep 2
    # Impegni in sola lettura, divisi per sezioni.
    if tapt label_agenda; then sleep 2; dump agenda
      shows agenda_today || { echo "::error::[$TAG] impegni: la schermata non si è aperta"; FAILS=$((FAILS + 1)); }
      tapt action_close || back; sleep 2
    else echo "::error::[$TAG] impegni non aperti"; FAILS=$((FAILS + 1)); fi
    home; sleep 2
    # Album a tutto schermo: in verticale e col telefono girato (comandi ai lati), poi la X.
    if python3 tap.py --regex '(?i)^[aá]lbum$' >/dev/null 2>&1; then
      sleep 3; dump album
      adb shell settings put system accelerometer_rotation 0; adb shell settings put system user_rotation 1; sleep 3; dump album_land
      adb shell settings put system user_rotation 0; sleep 2
      tapt action_close || back; sleep 2
    else echo "::error::[$TAG] album non aperto"; FAILS=$((FAILS + 1)); fi
    home; sleep 2
    # Impostazioni: 5 tocchi sull'orologio (senza PIN).
    python3 tap.py --times 5 --regex '^\d{1,2}:\d\d(\s?[ap]\.?m\.?)?$' >/dev/null; sleep 2
    pin; sleep 2
    dump settings; down; dump settings2; down; dump settings3; down; dump settings4
    if taps layout_phone_settings; then sleep 2; dump phone; down; dump phone2; down; dump phone3; back; fi
    if taps backup_title; then sleep 2; dump backup; down; dump backup2; back; fi
    if taps wiz_rerun; then
      sleep 2; dump wizard
      for i in 1 2 3; do tapt wiz_next; sleep 1; dump wizard_$i; done
    fi
    # La prova vale solo se ha davvero visto le schermate.
    for x in settings phone backup wizard; do
      ls "$OUT/$TAG"-*-"$x".xml >/dev/null 2>&1 || { echo "::error::[$TAG] schermata $x non raggiunta"; FAILS=$((FAILS + 1)); }
    done
    adb logcat -d -s TextAudit:I | grep RETRY | sed "s/^/[$TAG] /" >> "$OUT/retry.txt" || true
    adb logcat -d -s TextAudit:W | grep -E 'BROKEN|CUT' | sed "s/^/[$TAG] /" >> "$OUT/textaudit.txt" || true
    # L'app non deve mai chiudersi per un errore durante il giro.
    # (solo la nostra app: anche l'interfaccia di sistema dell'emulatore a volte si chiude da sola).
    if adb logcat -d -b crash | grep -q "Process: $P,"; then
      echo "::error::[$TAG] l'app si è chiusa per un errore:"; adb logcat -d -b crash | grep -A12 "Process: $P," | head -25
      adb logcat -d -b crash > "$OUT/$TAG-crash.txt"; FAILS=$((FAILS + 1))
    fi
    home
  done
done

# Esito: scritte spezzate o troncate.
if [ -s "$OUT/textaudit.txt" ]; then
  sort -u "$OUT/textaudit.txt" | sed 's/^/::error::/'
  FAILS=$((FAILS + $(sort -u "$OUT/textaudit.txt" | wc -l)))
fi
# Esito: parole tutte maiuscole con l'opzione spenta (sigle ammesse).
CAPSERR=$(python3 - "$OUT" <<'EOF'
import sys, glob, re, xml.etree.ElementTree as ET
OK = {'SOS', 'SIM', 'PIN', 'SMS', 'OK', 'GPS', 'PDF', 'QR', 'USB', 'URL', 'TV', 'AI', 'IA', 'KI', 'WLAN', 'WIFI', 'WI', 'FI',
      'ZIP', 'JSON', 'HTTPS', 'HTTP', 'RSS', 'SD', 'PC', 'LED', 'ID', 'EU', 'UE', 'UK', 'USA', 'APK', 'NFC', 'PHP', 'DNS', 'IP',
      'GB', 'MB', 'KB', 'AM', 'PM', 'TTS', 'RAI', 'BBC', 'NHS', 'CET', 'UTC', 'II', 'III', 'IV', 'XL'}
bad = set()
for f in sorted(glob.glob(sys.argv[1] + '/*-caps_false-*.xml')):
    try:
        x = open(f, encoding='utf-8').read()
        root = ET.fromstring(x[x.index('<hierarchy'):])
    except Exception: continue
    for n in root.iter('node'):
        if n.get('package') != 'app.semplicephone': continue
        for v in (n.get('text') or '', n.get('content-desc') or ''):
            for w in re.findall(r"[^\W\d_]+", v):
                if len(w) >= 2 and w.isupper() and w not in OK:
                    bad.add(f"{f.rsplit('/', 1)[1]}: «{w}» in «{v[:80]}»")
print('\n'.join(sorted(bad)))
EOF
)
if [ -n "$CAPSERR" ]; then
  echo "$CAPSERR" > "$OUT/caps.txt"
  echo "$CAPSERR" | sed 's/^/::error::maiuscole senza opzione: /'
  FAILS=$((FAILS + 1))
fi

adb shell wm size reset; adb shell wm density reset; adb shell settings put system font_scale 1.0
if [ "$FAILS" -gt 0 ]; then echo "❌ $FAILS problemi di scritte"; exit 1; fi
echo "✅ Scritte: nessuna parola spezzata o troncata, maiuscole solo con l'opzione"
