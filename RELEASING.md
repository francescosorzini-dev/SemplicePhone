# Checklist di release

Da seguire a **ogni** versione, su tutti i livelli di pubblicazione.

## 1. Codice e versione
- [ ] `app/build.gradle.kts`: `versionName = "X.Y.Z"`, `versionCode` +10.
- [ ] `fastlane/metadata/android/<lingua>/changelogs/<versionCode>.txt` per **tutte** le lingue
  (it-IT, en-US, de-DE, fr-FR, es-ES). Massimo 500 caratteri.
- [ ] Testi nuovi dell'app tradotti in tutte le `values-*/strings.xml` (il test `I18nTest` blocca
  la build se ne manca uno).
- [ ] Testi nuovi del portale in tutti i `tools/remote-server/lang/*.json` (`embed-langs.php`
  blocca la release se ne manca uno).
- [ ] Sul ramo della versione (`vX.Y`) devono essere verdi anche **preflight** (edizioni, permessi, riproducibilità),
  **tablet** e **upgrade** (aggiornamento da una versione vecchia con build release R8); il workflow **checks** deve essere verde: prove sull'emulatore
  (SOS anche a cascata, promemoria, caduta, chiamate perse, permessi mancanti, edizioni standard e play), prova dei testi
  in 5 lingue con carattere grande (scritte spezzate o tagliate, schermate che non si aprono, chiusure dell'app per errore:
  se si aggiunge una schermata, va aggiunta anche lì) e prova completa del portale
  (`tools/remote-server/test/portal-smoke.sh`, si lancia anche in locale). Se è cambiato l'aspetto, anche **smoke**
  (push sul ramo `smoke-run`) e controllo delle schermate.
- [ ] Commit e push su `main`. La CI di build deve essere verde.

## 2. GitHub Release (workflow «release», versione = `X.Y.Z`)
Il workflow pubblica e verifica:
- APK standard e Avanzata (file `-completo`), con i nomi fissi per i link `latest/download/...`;
- AAB per Google Play;
- `update.json` e `update-completo.json` per l'aggiornamento interno;
- `index.php` del portale con versione e lingue incorporate;
- firma con la chiave di SemplicePhone, permessi delle edizioni e riproducibilità (come F-Droid).

## 3. Portale
- [ ] Sui siti dove è installato, sostituire `index.php` con quello della release
  (`.../releases/latest/download/index.php`), **mai** quello del repository. `data/` resta.

## 4. F-Droid
- [ ] `tools/fdroid/app.semplicephone.yml`: nel blocco `Builds` lasciare solo la nuova versione
  (`versionName`, `versionCode`, `commit` = **hash completo** del tag), più `CurrentVersion` e
  `CurrentVersionCode`. Finché l'app non è su F-Droid basta l'ultima: alla prima inclusione
  F-Droid compila ogni voce del blocco. Dopo l'inclusione le voci si accumulano da sole.
- [ ] Se l'app è già su F-Droid, l'aggiornamento è automatico (`UpdateCheckMode: Tags`).
  Altrimenti aggiornare il file anche nel fork GitLab (`francesco.sorzini/fdroiddata`, ramo
  `app.semplicephone`).
- Stato: richiesta !55463 chiusa per la regola dei 3 mesi; si può riaprire dal 2027-02-01.

## 5. Google Play
- [ ] Caricare `SemplicePhone-play-X.Y.Z.aab` **una volta** (test interno) e promuoverlo alle tracce
  successive: un `versionCode` non si carica due volte. Con l'API: Actions › play › Run workflow,
  *version* X.Y.Z (e *listing* se sono cambiati testi o screenshot).
- [ ] Testo «Novità» da `changelogs/<versionCode>.txt`.
- [ ] Nuovi permessi: controllare `app/src/play/AndroidManifest.xml` e, se serve, le
  dichiarazioni nella Console (`tools/play/README*.md`).

## 6. Documentazione
Tutta la documentazione è in 5 lingue (it, en, de, fr, es): ogni modifica va riportata in tutte.
- [ ] Se è cambiato l'aspetto: rigenerare gli screenshot dell'app, edizione standard per
  `fastlane/` ed edizione play per `tools/play/listing/`
  ([tools/screenshots](tools/screenshots/README.md)) e, se cambia il portale, quelli in `docs/images/`.
- [ ] `README.md`, `README.en.md`, `README.de.md`, `README.fr.md`, `README.es.md` (funzioni,
  edizioni, stato degli store; milestone solo in `README.md`).
- [ ] `PRIVACY.md` e `PRIVACY.<lingua>.md` se cambiano i dati trattati o i permessi
  (`app/src/*/AndroidManifest.xml`). Aggiornare la data in cima.
- [ ] `tools/remote-server/README*.md` se cambia il portale; `tools/play/README*.md` (sicurezza dei
  dati, dichiarazioni) se cambiano permessi o dati inviati.
- [ ] Descrizioni degli store (`full_description.txt`, 5 lingue) se ci sono funzioni nuove: in
  `fastlane/metadata/android/` (F-Droid) e in `tools/play/listing/` (Play, senza le funzioni che
  l'edizione play non ha). Su Play i testi vanno poi incollati a mano nella Console.
- [ ] Link all'APK: `https://github.com/francescosorzini-dev/SemplicePhone/releases/latest/download/SemplicePhone.apk`.
