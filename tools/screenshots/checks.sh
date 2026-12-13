#!/usr/bin/env bash
# Prove automatiche delle schermate critiche sull'emulatore (edizione indicata, in inglese):
#   1. SOS: tenuto premuto parte il conto alla rovescia; «CANCEL» lo ferma e si torna alla Home.
#   2. Promemoria: suona all'ora impostata, a schermo intero; «TAKEN» lo chiude.
#   3. Caduta: dall'accelerometro simulato compare «Are you OK?»; «I'M OK» la chiude.
#   0. Wizard di primo avvio: percorso del familiare fino alla configurazione salvata e all'SOS di prova.
#   4. Chiamate perse: il riquadro c'è e, senza filtro chiamate, invita ad aprire il registro.
#   5. Permesso mancante: senza CALL_PHONE la Home avvisa; un tocco chiede il permesso e l'avviso sparisce.
#   6. SOS a cascata: se la chiamata al primo numero finisce subito, parte la chiamata al secondo.
# Ogni prova che fallisce lascia uno screenshot e l'albero dell'interfaccia in $OUT e fa fallire
# il job. Lanciato da .github/workflows/checks.yml.
set -uo pipefail
cd "$(dirname "$0")"
APK=$1; OUT=$2; mkdir -p "$OUT"
P=app.semplicephone
FAILS=0

adb root >/dev/null; adb wait-for-device; sleep 2
adb install -r "$APK"
adb shell settings put system screen_off_timeout 1800000
adb shell svc power stayon true
# Subito dopo l'avvio l'emulatore può avere lo schermo spento o il blocco schermo: i tocchi andrebbero persi.
adb shell input keyevent WAKEUP; adb shell wm dismiss-keyguard; sleep 2
adb shell cmd role add-role-holder android.app.role.HOME $P 0 || true
for L0 in com.google.android.apps.nexuslauncher com.android.launcher3; do adb shell pm disable-user --user 0 $L0 >/dev/null 2>&1 || true; done
adb shell settings put global hide_error_dialogs 1 || true
for perm in POST_NOTIFICATIONS CALL_PHONE READ_CONTACTS ACCESS_FINE_LOCATION ACCESS_COARSE_LOCATION SEND_SMS READ_PHONE_STATE; do
  adb shell pm grant $P android.permission.$perm 2>/dev/null || true
done
adb shell appops set $P USE_FULL_SCREEN_INTENT allow || true
adb shell appops set $P SCHEDULE_EXACT_ALARM allow || true
adb shell cmd locale set-app-locales $P --locales en

home() { adb shell am start -W -a android.intent.action.MAIN -c android.intent.category.HOME >/dev/null; }
dbg() { adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1; adb shell cat /sdcard/ui.xml > "$OUT/$1.xml" || true; adb exec-out screencap -p > "$OUT/$1.png" || true; }
ok() { echo "✅ $1"; }
ko() { echo "::error::❌ $1"; dbg "fail_$2"; FAILS=$((FAILS + 1)); }
has() {  # il testo c'è nell'albero dell'interfaccia (il primo dump dopo l'avvio a volte non riesce)
  for _ in 1 2 3 4 5; do
    adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
    X=$(adb shell cat /sdcard/ui.xml 2>/dev/null)
    case "$X" in *"<hierarchy"*) echo "$X" | grep -qi "$1"; return;; esac
    sleep 2
  done; return 1
}

# ---------------------------------------------------------------- 0. Wizard di primo avvio
# Telefono appena installato, senza configurazione: parte il wizard. Percorso del familiare con vista
# ridotta, persona che vive da sola (avviso cadute accettato), medicine due volte al giorno.
home; sleep 8
wiz() { python3 tap.py "$@" >/dev/null; }
step_now() { adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1; adb shell cat /sdcard/ui.xml 2>/dev/null | grep -o 'Step [0-9]* of [0-9]*' | head -1; }
nxt() {  # «Next» e verifica che il passo sia cambiato (sull'emulatore un tocco ogni tanto va perso)
  local before; before=$(step_now)
  for _ in 1 2 3 4 5; do
    adb shell input keyevent WAKEUP
    wiz Next; sleep 2
    [ "$(step_now)" != "$before" ] && return 0
  done
  # Diagnosi (prova instabile su Android 14): finestra col fuoco, tocchi arrivati all'app, registro.
  { echo "passo: $before"; adb shell dumpsys window | grep -E 'mCurrentFocus|mFocusedApp|mInputMethodTarget'
    adb shell dumpsys input | grep -iE 'FocusedWindow|FocusedApplication|PointerCaptureFocused' | head -5
    adb logcat -d -t 300; } > "$OUT/wizard_next_diag.txt" 2>&1
  return 1
}
if has 'text="Languages"'; then
  # Il primo tocco dopo l'avvio a volte va perso: si riprova «Next» se la domanda non è cambiata.
  wiz Next; has 'A family member' || wiz Next
  wiz "A family member" && nxt && nxt \
    && wiz "Poor sight" && nxt && nxt && wiz Alone && nxt && nxt && nxt && nxt \
    && wiz "Yes, turn it on" && nxt && wiz "Reminders at set times" && wiz 2 && nxt && nxt && nxt
  sleep 2; dbg wizard_summary
  if has 'High contrast' && has '08:00, 20:00'; then
    wiz Save; sleep 4; dbg wizard_finish
    CFG=$(adb shell "run-as $P cat files/config.json" 2>/dev/null); echo "$CFG" > "$OUT/wizard_config.json"
    if has 'Almost done' && echo "$CFG" | grep -q '"contrast"' && echo "$CFG" | grep -q 'wiz-med1' && echo "$CFG" | grep -Eq '"fallDetection": *true'; then
      # Il pulsante può stare sotto la barra «Fatto»: prima si scorre in fondo.
      adb shell input swipe 540 1700 540 700 300; sleep 1
      python3 tap.py --long 4000 "SOS (TEST)" >/dev/null; sleep 1
      if has 'It works'; then ok "Wizard: percorso del familiare, configurazione salvata, SOS di prova"; else ko "Wizard: SOS di prova senza esito" wizard_sos; fi
      wiz "Done: go to the Home"; sleep 2
    else ko "Wizard: configurazione non salvata o schermata finale assente" wizard_save; fi
  else ko "Wizard: riepilogo senza le scelte fatte" wizard_summary; fi
else ko "Wizard: non parte al primo avvio" wizard_start; fi

# Promemoria tra 2 minuti (ora dell'emulatore).
WHEN=$(adb shell date -d @$(( $(adb shell date +%s | tr -d '\r') + 120 )) +%H:%M 2>/dev/null | tr -d '\r')
[ -n "$WHEN" ] || WHEN=$(adb shell "toybox date -D %s -d $(( $(adb shell date +%s | tr -d '\r') + 120 )) +%H:%M" | tr -d '\r')
echo "promemoria alle $WHEN"

python3 - "$WHEN" > /tmp/c.json <<'EOF'
import json, sys
sym = lambda r: {'kind': 'symbol', 'ref': r}
print(json.dumps({
    'version': 1,
    'pages': [{'cols': 2, 'rows': 4, 'tiles': [
        {'id': 'clock', 'col': 0, 'row': 0, 'w': 2, 'h': 1, 'type': 'clock', 'color': '#FFFFFF'},
        {'id': 'maria', 'col': 0, 'row': 1, 'type': 'call', 'target': '+15550101', 'label': 'Mary', 'icon': sym('person'), 'color': '#0B6E4F'},
        {'id': 'missed', 'col': 1, 'row': 1, 'type': 'missed_calls', 'label': 'Missed calls', 'color': '#FFD54F'},
        {'id': 'sos', 'col': 0, 'row': 3, 'w': 2, 'h': 1, 'type': 'sos', 'label': 'SOS', 'color': '#B71C1C'},
    ]}],
    'sos': {'numbers': ['+15550101'], 'holdSeconds': 2, 'countdownSeconds': 15, 'message': 'I need help.'},
    'reminders': [{'id': 'r1', 'time': sys.argv[1], 'days': [], 'title': 'Blood pressure pill', 'detail': '1 tablet',
                   'snoozeMinutes': 10, 'repeatMinutes': 5, 'maxRepeats': 2, 'enabled': True, 'icon': 'pill'}],
    'phone': {'ringerLock': False, 'badges': False, 'homeButton': False,
              'fallDetection': True, 'fallSensitivity': 'high'},
}))
EOF
adb push /tmp/c.json /data/local/tmp/c.json >/dev/null
adb shell am force-stop $P
adb shell "run-as $P sh -c 'mkdir -p files && cp /data/local/tmp/c.json files/config.json'"
activity() { adb shell dumpsys activity activities | grep -q "$1"; }
wait_for() {  # attende un'Activity per al massimo N secondi
  for _ in $(seq 1 "$2"); do activity "$1" && return 0; sleep 1; done; return 1
}

home; sleep 6
dbg home

# ---------------------------------------------------------------- 1. SOS
# A volte il primo tocco dopo l'avvio va perso: si riprova una volta la pressione lunga.
sos_cancel() { python3 tap.py --long 3500 SOS && sleep 2 && python3 tap.py --regex '^CANCEL$'; }
if sos_cancel || { home; sleep 3; sos_cancel; }; then
  sleep 3
  if adb shell dumpsys activity activities | grep -q "mResumedActivity.*SosActivity"; then ko "SOS: dopo CANCEL la schermata resta aperta" sos_cancel
  else ok "SOS: conto alla rovescia e annullamento"; fi
else ko "SOS: niente pulsante CANCEL dopo la pressione lunga" sos; fi
home; sleep 2

# ---------------------------------------------------------------- 4. Chiamate perse
if python3 tap.py --regex 'Missed calls' >/dev/null 2>&1; then home; ok "Chiamate perse: riquadro presente"
else ko "Chiamate perse: riquadro non trovato" missed; fi
home; sleep 2

# ---------------------------------------------------------------- 3. Caduta
s() { adb emu sensor set acceleration "$1" >/dev/null; }
s 0:9.81:0; sleep 1; s 0:0:0; sleep 0.5; s 0:35:0; sleep 0.3; s 0:0:9.81
if wait_for FallActivity 30; then
  sleep 3
  if python3 tap.py "I'M OK"; then ok "Caduta: domanda e risposta"; else ko "Caduta: pulsante I'M OK non trovato" fall_button; fi
else ko "Caduta: «Are you OK?» non comparsa" fall; fi
home; sleep 2

# ---------------------------------------------------------------- 2. Promemoria
# Con lo schermo acceso e sbloccato Android mostra il promemoria come notifica in alto: l'allarme a
# schermo intero si apre a telefono bloccato, come succede davvero quando suona. Si spegne lo schermo.
adb shell input keyevent SLEEP
if wait_for ReminderActivity 200; then
  adb shell input keyevent WAKEUP; sleep 2
  sleep 3
  if python3 tap.py --regex '^TAKEN$'; then
    sleep 3
    if adb shell dumpsys activity activities | grep -q "mResumedActivity.*ReminderActivity"; then ko "Promemoria: resta aperto dopo TAKEN" reminder_close
    else ok "Promemoria: suona e si conferma"; fi
  else ko "Promemoria: pulsante TAKEN non trovato" reminder_button; fi
else ko "Promemoria: non è suonato entro 3 minuti" reminder; fi

# ---------------------------------------------------------------- 5. Permesso mancante
# Senza «Telefono» l'SOS aprirebbe solo il tastierino: la Home lo dice, un tocco chiede il permesso.
adb shell pm revoke $P android.permission.CALL_PHONE 2>/dev/null
home; sleep 4
# Sull'emulatore mancano anche accessi speciali (filtro chiamate, batteria): conta la voce «SOS call».
if has "missing for:.*SOS call"; then
  python3 tap.py --regex 'missing for:' >/dev/null 2>&1; sleep 3
  # Richiesta di Android; oppure concesso subito (stesso gruppo «Telefono» già concesso); oppure, se Android
  # non la mostra più, la pagina «Informazioni app».
  if python3 tap.py --regex '(?i)^(allow|while using the app)$' >/dev/null 2>&1 || \
     adb shell dumpsys package $P | grep -q "android.permission.CALL_PHONE: granted=true" || \
     { has "App info" && adb shell pm grant $P android.permission.CALL_PHONE; }; then
    sleep 2; home; sleep 3
    if has "missing for:.*SOS call"; then ko "Permessi: chiamata SOS ancora nell'avviso dopo «Allow»" perm_after
    else ok "Permessi: avviso in Home, richiesta e avviso sparito"; fi
  else ko "Permessi: toccando l'avviso non compare la richiesta di Android" perm_dialog; fi
else ko "Permessi: senza CALL_PHONE l'avviso in Home non nomina la chiamata SOS" perm_banner; fi
adb shell pm grant $P android.permission.CALL_PHONE 2>/dev/null

# ---------------------------------------------------------------- 6. SOS a cascata
# Due numeri: il primo «chiude» subito (gsm cancel = nessuno risponde) → deve partire il secondo.
python3 - <<'PY'
import json
c = json.load(open('/tmp/c.json'))
c['sos']['numbers'] = ['+15550101', '+15550102']
c['sos']['countdownSeconds'] = 3
c['phone']['fallDetection'] = False
json.dump(c, open('/tmp/c6.json', 'w'))
PY
adb push /tmp/c6.json /data/local/tmp/c6.json >/dev/null
adb shell am force-stop $P
adb shell "run-as $P sh -c 'cp /data/local/tmp/c6.json files/config.json'"
home; sleep 4; adb logcat -c
python3 tap.py --long 3500 SOS >/dev/null; sleep 12
calls() { adb emu gsm list 2>/dev/null | tr -d '\r'; }
# Sull'emulatore la chiamata a volte fallisce da sola in un attimo: anche quello è «nessuno risponde».
# Si chiude il primo se è ancora attivo (il numero va scritto come in «gsm list», con il +).
calls | grep -q 15550101 && adb emu gsm cancel +15550101 >/dev/null
sleep 10
if adb logcat -d -s SosCascade:I | grep -q "chiamo 2/2"; then ok "SOS a cascata: il primo non risponde, parte il secondo"
else ko "SOS a cascata: dopo il primo numero non è partito il secondo ($(calls | tr '\n' ' '))" sos_cascade; fi
adb emu gsm cancel +15550102 >/dev/null 2>&1
adb logcat -d -s SosCascade:I | tail -20
sleep 3; home

echo "Prove fallite: $FAILS"
[ "$FAILS" -eq 0 ]
