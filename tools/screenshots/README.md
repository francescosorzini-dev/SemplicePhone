# Screenshot per gli store

1. Avvia il workflow **screenshots** (Actions › screenshots › Run workflow). Su un emulatore
   Android 14 installa l'app, carica una configurazione dimostrativa e scatta 8 schermate in
   ogni lingua (Home, SOS, promemoria, editor, modifica riquadro, pulsante «Casa», strumenti,
   collegamento col QR). Le immagini grezze finiscono
   sul ramo `screenshots`.
2. Impagina le immagini per gli store (sfondo, didascalia, cornice del telefono, 1080×1920):

   ```
   git fetch origin screenshots && mkdir -p /tmp/shots
   for f in $(git ls-tree --name-only origin/screenshots); do git show origin/screenshots:$f > /tmp/shots/$f; done
   python3 tools/screenshots/frame.py /tmp/shots fastlane/metadata/android
   ```

**Edizione play** (per la scheda di Google Play): scegli «play» in *Run workflow*, oppure fai un
push sul ramo `screenshots-run-play`. Le immagini grezze finiscono sul ramo `screenshots-play`:

```
git fetch origin screenshots-play && mkdir -p /tmp/shots-play
for f in $(git ls-tree --name-only origin/screenshots-play); do git show origin/screenshots-play:$f > /tmp/shots-play/$f; done
python3 tools/screenshots/frame.py /tmp/shots-play tools/play/listing
```

Le didascalie stanno in `frame.py`, la configurazione dimostrativa in `demo_config.py`.
Gli screenshot del portale nel README (`docs/images/portal-*.png`: editor, QR di collegamento,
pagina «Accesso», pagina aperta dal QR) si fanno con il portale in locale e Playwright, in 5 lingue,
con i telefoni dimostrativi «Nonna Maria», «Grandma Mary», «Oma Maria», «Mamie Marie», «Abuela
María» (configurazione da `demo_config.py`), servito come `https://famiglia.example.org/semplicephone/`.
Da rifare quando cambia l'aspetto delle schermate.
