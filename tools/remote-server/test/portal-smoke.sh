#!/usr/bin/env bash
# Prova completa del portale, come lo usano famiglia e telefono:
#   installazione (password) → primo contatto del telefono → pubblicazione dal pannello →
#   il telefono scarica la busta e la firma Ed25519 si verifica con la chiave pubblica →
#   rapporto e avviso dal telefono → il pannello mostra l'avviso e l'accesso mancante.
# Usa il portale del repository con le lingue incorporate, su php -S. Esce con errore al primo passo
# che non va. Lanciato da .github/workflows/checks.yml.
set -euo pipefail
ROOT=$(cd "$(dirname "$0")/../../.." && pwd)
W=$(mktemp -d); trap 'kill $SRV 2>/dev/null || true; [ -n "${KEEP:-}" ] || rm -rf "$W"' EXIT
# Come nella release: un file unico con le lingue incorporate.
cp "$ROOT/tools/remote-server/index.php" "$W/index.php"
php "$ROOT/tools/remote-server/embed-langs.php" "$W/index.php" "$ROOT/tools/remote-server/lang" >/dev/null
cd "$W"
php -S 127.0.0.1:8099 index.php >"$W/server.log" 2>&1 & SRV=$!
sleep 1
U=http://127.0.0.1:8099/index.php
J="$W/cookies"
step() { echo "▶ $1"; }
fail() { echo "::error::❌ $1"; tail -20 "$W/server.log"; exit 1; }

# La CSP ammette solo script con nonce: un attributo onclick/onsubmit… non funzionerebbe (pulsante morto).
if grep -nE '<[a-z][^>]* on(click|submit|change|input|load|keyup|keydown)="' "$ROOT/tools/remote-server/index.php"; then
  echo "::error::❌ gestori in linea nel portale: bloccati dalla CSP"; exit 1
fi
csrf() { grep -oP 'name="csrf" value="\K[0-9a-f]+' | head -1; }

step "installazione: scelta della password"
C=$(curl -s -c "$J" -b "$J" "$U" | csrf); [ -n "$C" ] || fail "pagina di installazione senza csrf"
curl -s -c "$J" -b "$J" -o /dev/null -w '%{http_code}' --data-urlencode "csrf=$C" --data "act=setup" \
  --data-urlencode "password=prova-lunga-123" --data-urlencode "password2=prova-lunga-123" "$U" | grep -q 302 || fail "installazione"
PUB=$(curl -s -c "$J" -b "$J" "$U?devices" | grep -oP 'id="k">\K[A-Za-z0-9+/=]{40,}' | head -1)
[ -n "$PUB" ] || PUB=$(php -r 'echo base64_encode(sodium_crypto_sign_publickey(file_get_contents("data/signing.key")));')
[ -n "$PUB" ] || fail "chiave pubblica non trovata"

DEV=abc123def456
SECRET=$(head -c 24 /dev/urandom | base64 | tr -d '+/=' )$(head -c 24 /dev/urandom | base64 | tr -d '+/=')
H=(-H "X-Device-Secret: $SECRET")

step "primo contatto del telefono (segreto registrato)"
code=$(curl -s -o /dev/null -w '%{http_code}' "${H[@]}" "$U?device=$DEV")
[[ "$code" =~ ^(200|204|404)$ ]] || fail "primo contatto: HTTP $code"
code=$(curl -s -o /dev/null -w '%{http_code}' -H "X-Device-Secret: ${SECRET}x" "$U?device=$DEV")
[ "$code" = 403 ] || fail "segreto sbagliato accettato (HTTP $code)"

step "pubblicazione dal pannello"
C=$(curl -s -c "$J" -b "$J" "$U?edit=$DEV" | csrf); [ -n "$C" ] || fail "editor senza csrf"
CFG='{"version":1,"pages":[{"cols":2,"rows":4,"tiles":[{"id":"clock","col":0,"row":0,"w":2,"h":1,"type":"clock","color":"#FFFFFF"},{"id":"sos","col":0,"row":3,"w":2,"h":1,"type":"sos","label":"SOS","color":"#B71C1C"}]}],"sos":{"numbers":["+393331234567"],"holdSeconds":2,"countdownSeconds":10,"message":"Aiuto"}}'
curl -s -c "$J" -b "$J" -o "$W/pub.html" --data-urlencode "csrf=$C" --data "act=publish" --data "id=$DEV" \
  --data-urlencode "config=$CFG" --data-urlencode "name=Nonna" --data "pin=1234" "$U?edit=$DEV"
grep -q 'class="err' "$W/pub.html" && fail "pubblicazione rifiutata: $(grep -oP 'class="err[^>]*>\K[^<]+' "$W/pub.html" | head -1)"

step "il telefono scarica la busta e verifica la firma"
curl -s "${H[@]}" "$U?device=$DEV" > "$W/env.json"
php -r '
$e = json_decode(file_get_contents($argv[1]), true) ?: exit("busta non JSON\n");
$p = base64_decode($e["payload"] ?? ""); $s = base64_decode($e["sig"] ?? "");
if (!sodium_crypto_sign_verify_detached($s, $p, base64_decode($argv[2]))) { fwrite(STDERR, "firma NON valida\n"); exit(1); }
$d = json_decode($p, true);
if (($d["device"] ?? "") !== $argv[3] || ($d["config"]["sos"]["numbers"][0] ?? "") !== "+393331234567") { fwrite(STDERR, "contenuto inatteso\n"); exit(1); }
echo "  firma valida, seq ", $d["seq"], "\n";
' "$W/env.json" "$PUB" "$DEV" || fail "busta non valida"
ETAG=$(curl -s -D - -o /dev/null "${H[@]}" "$U?device=$DEV" | grep -i '^etag:' | cut -d' ' -f2 | tr -d '\r')
if [ -n "$ETAG" ]; then
  code=$(curl -s -o /dev/null -w '%{http_code}' "${H[@]}" -H "If-None-Match: $ETAG" "$U?device=$DEV")
  [ "$code" = 304 ] || fail "senza novità atteso 304, ricevuto $code"
fi

step "rapporto del telefono con un accesso mancante (batteria)"
curl -s -o /dev/null "${H[@]}" -H 'Content-Type: application/json' \
  --data '{"battery":55,"appVersion":"0.21.0","edition":"play","lang":"it","access":{"battery":false,"callLog":false}}' "$U?device=$DEV&report"
step "avviso «app chiusa per un errore»"
NOW=$(( $(date +%s) * 1000 ))
curl -s -o /dev/null "${H[@]}" -H 'Content-Type: application/json' \
  --data "{\"events\":[{\"type\":\"app_error\",\"text\":\"SemplicePhone si è chiusa\",\"at\":$NOW,\"lang\":\"it\",\"key\":\"app_error_event\",\"args\":[\"IllegalStateException\"],\"detail\":\"TileView.draw:42\"}]}" \
  "$U?device=$DEV&event"

step "il pannello mostra avviso e accesso mancante"
curl -s -c "$J" -b "$J" "$U?edit=$DEV" > "$W/edit.html"
curl -s -c "$J" -b "$J" "$U?edit=$DEV&tab=log" >> "$W/edit.html"
grep -q "risparmio batteria\|battery saving\|Energiesparen\|économie de batterie\|ahorro de batería" "$W/edit.html" || fail "avviso batteria assente nel pannello"
grep -q "IllegalStateException" "$W/edit.html" || fail "evento app_error assente nel pannello"
grep -q "IllegalStateException" "$W/data/events/$DEV.jsonl" || fail "evento non salvato"

step "foglio da stampare e percorso del primo telefono"
curl -s -c "$J" -b "$J" "$U?edit=$DEV&sheet" > "$W/sheet.html"
grep -q "+393331234567" "$W/sheet.html" || fail "foglio senza i numeri SOS"
grep -q "Nonna" "$W/sheet.html" || fail "foglio senza il nome"
grep -q 'class="path"' "$W/edit.html" || fail "percorso del primo telefono assente"

step "telefono nuovo che sostituisce il vecchio"
NEW=fed654cba321
SECRET2=$(head -c 24 /dev/urandom | base64 | tr -d '+/=' )$(head -c 24 /dev/urandom | base64 | tr -d '+/=')
H2=(-H "X-Device-Secret: $SECRET2")
curl -s -o /dev/null "${H2[@]}" "$U?device=$NEW"
# Dalla 0.23 il telefono appena installato manda subito la sua configurazione (wizard): la sostituzione
# deve restare possibile finché il portale non l'ha mai configurato.
curl -s -o /dev/null "${H2[@]}" -H 'Content-Type: application/json' \
  --data '{"battery":80,"appVersion":"0.25.0","lang":"it","configSource":"local","configAt":1,"config":{"version":1,"pages":[{"cols":2,"rows":4,"tiles":[]}]}}' "$U?device=$NEW&report"
[ -f "$W/data/devices/$NEW.config.json" ] || fail "configurazione mandata dal telefono nuovo non salvata"
curl -s -c "$J" -b "$J" "$U?edit=$NEW" > "$W/new.html"
grep -q 'name="act" value="replace"' "$W/new.html" || fail "proposta di sostituzione assente sul telefono nuovo"
C=$(csrf < "$W/new.html")
code=$(curl -s -c "$J" -b "$J" -o /dev/null -w '%{http_code}' --data-urlencode "csrf=$C" --data "act=replace" --data "id=$NEW" --data "from=$DEV" "$U?edit=$NEW")
[ "$code" = 302 ] || fail "sostituzione: HTTP $code"
curl -s "${H2[@]}" "$U?device=$NEW" > "$W/env2.json"
php -r '
$e = json_decode(file_get_contents($argv[1]), true) ?: exit("busta non JSON\n");
$p = base64_decode($e["payload"] ?? ""); $s = base64_decode($e["sig"] ?? "");
if (!sodium_crypto_sign_verify_detached($s, $p, base64_decode($argv[2]))) { fwrite(STDERR, "firma NON valida\n"); exit(1); }
$d = json_decode($p, true);
if (($d["device"] ?? "") !== $argv[3] || ($d["config"]["sos"]["numbers"][0] ?? "") !== "+393331234567" || $d["seq"] <= (int)$argv[4] || empty($d["pinHash"])) { fwrite(STDERR, "contenuto inatteso\n"); exit(1); }
echo "  busta del nuovo telefono valida, seq ", $d["seq"], "\n";
' "$W/env2.json" "$PUB" "$NEW" "$(php -r 'echo json_decode(base64_decode(json_decode(file_get_contents($argv[1]),true)["payload"]),true)["seq"];' "$W/env.json")" || fail "busta del telefono nuovo non valida"
[ -z "$(ls "$W/data/devices/$DEV".* 2>/dev/null)" ] || fail "il vecchio telefono è ancora nell'elenco"
grep -q "IllegalStateException" "$W/data/events/$NEW.jsonl" || fail "storico avvisi non passato al nuovo"
grep -q '"replaced"' "$W/data/events/$NEW.jsonl" || fail "evento di sostituzione assente"
grep -q '"name":"Nonna"' "$W/data/devices/$NEW.meta.json" || fail "nome non passato al nuovo"
code=$(curl -s -o /dev/null -w '%{http_code}' "${H[@]}" "$U?device=$DEV")
[[ "$code" =~ ^(200|204|404)$ ]] || fail "vecchio telefono: HTTP $code"

echo "✅ portale: tutte le prove passate"
