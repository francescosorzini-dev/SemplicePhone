# Pubblicare su Google Play

**Italiano** · [English](README.en.md) · [Deutsch](README.de.md) · [Français](README.fr.md) · [Español](README.es.md)

Su Play va l'**edizione play** (flavor `play`). È uguale alla standard tranne che per tre punti (dalla 0.21 le funzioni sono le stesse):
- **non invia SMS da sola**: la policy di Play riserva il permesso agli SMS predefiniti. Durante
  l'SOS parte la chiamata, poi lo schermo mostra «Manda la posizione», che apre Messaggi già
  compilato;
- **promemoria con `SCHEDULE_EXACT_ALARM`** invece di `USE_EXACT_ALARM`, che Play riserva a
  sveglie e calendari. Da Android 14 va concesso «Sveglie e promemoria», e l'editor dei
  promemoria lo chiede;
- **chiamate perse dal «Filtro chiamate»**, come nell'edizione standard dalla 0.21: il registro
  chiamate di sistema (`READ_CALL_LOG`) c'è solo nell'edizione Avanzata di GitHub. Accesso alle
  notifiche (pallini, messaggi letti ad alta voce, link sospetti) presente come nelle altre edizioni;
- **niente aggiornamento in-app**: aggiorna Play.

Stesso nome pacchetto (`app.semplicephone`) e stessa chiave delle altre edizioni: chi ha l'APK
del sito può passare a Play e viceversa, senza perdere le impostazioni.

Ogni release GitHub contiene `SemplicePhone-play-X.Y.Z.aab`, già firmato con la nostra chiave:
è il file da caricare (pagina della release › *Assets*).

Tutto si può fare anche dal telefono: Play Console funziona nel browser e `pepk` gira in
[Termux](https://f-droid.org/packages/com.termux/) (`pkg install openjdk-21`,
`termux-setup-storage`).

## 1. Account sviluppatore

1. <https://play.google.com/console/signup>: account **personale**, 25 USD una tantum, documento
   d'identità e verifica del telefono. Il nome sviluppatore e l'email di contatto sono pubblici.
2. Da account personale creato dopo il 13 novembre 2023, prima della produzione serve un **test
   chiuso con almeno 12 tester iscritti per 14 giorni consecutivi**
   ([requisiti](https://support.google.com/googleplay/android-developer/answer/14151465)). Chi si
   disiscrive prima azzera il conteggio dei suoi giorni. Familiari e amici con un account Google
   vanno benissimo: accettano l'invito, installano l'app da Play e la tengono.

La registrazione dell'app su Play vale anche per la **verifica degli sviluppatori Android** che
Google estende a tutti i Paesi da gennaio 2027: con la stessa chiave di firma copre anche gli APK
di GitHub. Controlla nella Console che il pacchetto risulti registrato.

## 2. Creare l'app e la chiave di firma (una volta)

1. Console › **Crea app**: nome «SemplicePhone», lingua predefinita **Italiano**, tipo «App»,
   «Senza costi», accetta le dichiarazioni. Se viene chiesto il **nome del pacchetto**, scrivi
   esattamente `app.semplicephone`.

   > Il nome del pacchetto di un'app su Play non si cambia più: se è sbagliato (per esempio un
   > `com.qualcosa.myapp` di prova), Play rifiuta l'AAB con «Il pacchetto … deve avere il nome …».
   > Si elimina l'app mai pubblicata (Impostazioni › Impostazioni avanzate › Elimina app) e se ne
   > crea una nuova.

2. **Firma dell'app di Play**
   ([guida](https://support.google.com/googleplay/android-developer/answer/9842756)), **prima di
   caricare il primo AAB**: Test › Test interno › Crea release › firma dell'app › *Usa una chiave
   diversa* › **Esporta e carica una chiave da un archivio chiavi Java**.
   - Scarica `pepk.jar` e la chiave di crittografia (`encryption_public_key.pem`) dalla Console.
   - Nella stessa cartella del keystore di SemplicePhone esegui:

     ```
     java -jar pepk.jar --keystore=SemplicePhone-release.jks --alias=semplicephone \
       --output=semplicephone-key.zip --include-cert --rsa-aes-encryption \
       --encryption-key-path=encryption_public_key.pem
     ```

     `pepk` chiede le due password (archivio e chiave) **dal terminale**: va lanciato a mano, non
     da uno script che gliele passa.
   - Carica `semplicephone-key.zip`.

   Così Play firma con la stessa chiave degli APK del sito. Prima, per sicurezza, controlla che il
   keystore sia quello giusto:
   `keytool -list -v -keystore SemplicePhone-release.jks -alias semplicephone`.

> Se si salta questo passo, Play genera una chiave sua. Gli utenti dovranno disinstallare
> l'APK del sito per passare a Play, e viceversa, e la registrazione per la verifica sviluppatori
> non coprirebbe gli APK di GitHub.

## 3. Scheda dello Store (Crescita › Presenza nello Store › Schede dello Store › Scheda principale)

I testi per Play sono in [`listing/<lingua>/`](listing): sono quelli di F-Droid adattati
all'edizione play (SOS con «Manda la posizione», «Chiamate perse» e «Messaggi» che aprono le app
del telefono, niente link sospetti segnalati). Lingua predefinita `it-IT`; poi `en-US`, `de-DE`,
`fr-FR`, `es-ES` con «Gestisci traduzioni».

| Campo | File |
|---|---|
| Nome (max 30) | `listing/<lingua>/title.txt` |
| Breve descrizione (max 80) | `listing/<lingua>/short_description.txt` |
| Descrizione completa (max 4000) | `listing/<lingua>/full_description.txt` |
| Icona 512×512 | `fastlane/metadata/android/<lingua>/images/icon.png` |
| Grafica in evidenza 1024×500 | `fastlane/metadata/android/<lingua>/images/featureGraphic.png` |
| Screenshot telefono (8) | `listing/<lingua>/images/phoneScreenshots/1_home.png` … `8_pair.png` |

Dal telefono si scaricano dagli indirizzi `raw.githubusercontent.com`, per esempio
<https://raw.githubusercontent.com/francescosorzini-dev/SemplicePhone/main/tools/play/listing/it-IT/full_description.txt>.
Le descrizioni usano `<b>`, `<ul>`, `<li>`, che Play accetta.

Gli screenshot di Play sono fatti con l'edizione play (workflow **screenshots** con edizione
«play», vedi [tools/screenshots](../screenshots/README.md)). Quelli in `fastlane/` sono
dell'edizione standard: mostrano l'elenco delle chiamate perse e l'SMS automatico dell'SOS, che
su Play non ci sono.

- **Impostazioni dello Store**: categoria **Personalizzazione**, tag launcher e accessibilità,
  email di contatto (obbligatoria e visibile).
- **Norme sulla privacy** (un solo indirizzo, quello inglese rimanda alle altre lingue):
  <https://github.com/francescosorzini-dev/SemplicePhone/blob/main/PRIVACY.en.md>

## 4. Contenuti dell'app (Policy › Contenuti dell'app)

- **Classificazione dei contenuti**: questionario IARC, categoria «Utilità»; nessun contenuto
  sensibile.
- **Target**: 18+. Non rivolta ai bambini.
- **Annunci**: no.
- **Accesso all'app**: tutto è accessibile senza login. Indica che le impostazioni si aprono
  con 5 tocchi rapidi sull'orologio (o su uno spazio vuoto della Home) e che il PIN si sceglie al
  primo accesso.
- **App per la salute**
  ([dichiarazione](https://support.google.com/googleplay/android-developer/answer/14738291),
  [policy](https://support.google.com/googleplay/android-developer/answer/13996823)): dichiarare
  le funzioni, senza presentarle come dispositivo medico: promemoria dei farmaci scritti dalla
  famiglia, rilevamento delle cadute con chiamata ai familiari, scheda per i soccorsi. Nessun
  accesso a Health Connect.
- **App governative / finanziarie / di notizie**: no (il riquadro «Notizie» legge fonti scelte
  dalla famiglia, non è un'app di notizie).

### Sicurezza dei dati ([guida](https://support.google.com/googleplay/android-developer/answer/10787469))

Dati inviati fuori dal telefono **solo se** un familiare attiva la gestione da remoto, verso un
server suo (non dello sviluppatore). Per prudenza dichiararli come raccolti, facoltativi:

| Tipo | Raccolto | Condiviso | Scopo | Facoltativo |
|---|---|---|---|---|
| Posizione › Posizione precisa (SOS e «Dov'è?» su richiesta del familiare, mai in background nell'edizione Play) | sì | no | Funzionalità dell'app | sì |
| Salute e attività fisica › Informazioni sanitarie (esiti dei promemoria dei farmaci, possibile caduta) | sì | no | Funzionalità dell'app | sì |
| Audio › Registrazioni vocali (risposte vocali ai messaggi della famiglia) | sì | no | Funzionalità dell'app | sì |
| Foto e video › Foto (foto scelte sul telefono per riquadri e promemoria, inviate al portale) | sì | no | Funzionalità dell'app | sì |
| Info app e prestazioni › Altro (batteria, versione, permessi mancanti, risparmio batteria) | sì | no | Funzionalità dell'app | sì |
| Info app e prestazioni › Log relativi agli arresti anomali (errore che ha chiuso l'app, dalla 0.21) | sì | no | Funzionalità dell'app | sì |
| Attività nelle app › App installate | sì | no | Funzionalità dell'app | sì |
| Attività nelle app › Altre azioni (esiti promemoria, possibile caduta, SIM cambiata, telefono non usato, conferma di lettura) | sì | no | Funzionalità dell'app | sì |
| ID dispositivo o altri ID (ID casuale) | sì | no | Funzionalità dell'app | sì |
| Telefono › Registro chiamate (numeri sconosciuti bloccati, solo se il blocco è attivo) | sì | no | Funzionalità dell'app | sì |

- Dati crittografati in transito: **sì** (solo HTTPS).
- Richiesta di eliminazione: **sì**, si spegne la gestione da remoto o si disinstalla l'app; i
  dati si cancellano dal portale.
- Contatti: usati solo sul telefono, **non** raccolti.
- Movimento (accelerometro): analizzato solo sul telefono; esce solo l'avviso di caduta, già
  incluso in «Altre azioni».
- Ricerca a voce: la riconosce il servizio vocale del telefono, non SemplicePhone.
- Meteo: il riquadro meteo chiede a Open-Meteo solo le coordinate del luogo scelto dal familiare,
  senza ID; dichiararlo non è necessario (nessun dato utente).
- Foto di famiglia/pastiglie caricate dal portale, scheda per i soccorsi, calendario: arrivano
  dal portale del familiare al telefono, non dal telefono.
- Copie di sicurezza: restano sul telefono; l'esportazione la avvia l'utente (selettore file di
  sistema).

### Dichiarazioni dei permessi

I video per i servizi in primo piano sono in [`videos/`](videos) (`fgs-radio.mp4`, `fgs-fall.mp4`,
edizione play in inglese): si caricano su YouTube come «Non in elenco» e si incolla il link. Si
rifanno con il workflow **fgs-videos** (`tools/screenshots/fgs-videos.sh`).

Guida ufficiale per servizi in primo piano e notifiche a schermo intero:
<https://support.google.com/googleplay/android-developer/answer/13392821>

| Permesso | Cosa scrivere |
|---|---|
| Notifiche a schermo intero (`USE_FULL_SCREEN_INTENT`) | «Funzionalità sveglia: i promemoria (farmaci e attività) suonano a schermo intero anche a telefono bloccato, come una sveglia, e restano finché la persona conferma. Anche il «Stai bene?» del rilevamento cadute compare a schermo intero, perché la persona possa rispondere prima che parta l'SOS.» |
| Sveglie esatte (`SCHEDULE_EXACT_ALARM`) | Di solito non serve dichiarazione. Se richiesta: «Promemoria impostati dall'utente a un orario preciso». |
| Amministratore del dispositivo / Device Owner | «Facoltativo, attivato via ADB da un familiare per impedire disinstallazioni e modifiche accidentali su un telefono usato da un anziano. Nessuna attivazione automatica.» |
| Ruolo «Filtro chiamate» (`CallScreeningService`) | Nessun permesso sensibile: il ruolo si concede dal dialogo di sistema. Nella scheda: «blocca le chiamate da numeri non in rubrica, per proteggere gli anziani dalle truffe telefoniche». |
| Mostra sopra altre app (`SYSTEM_ALERT_WINDOW`) | Nessuna dichiarazione: è un accesso speciale che l'utente concede da Impostazioni. Nella scheda: «pulsante Casa sopra le altre app, perché una persona anziana possa sempre tornare alla schermata semplice; facoltativo, attivato dal familiare». |
| Rispondere alle chiamate (`ANSWER_PHONE_CALLS`) e stato del telefono (`READ_PHONE_STATE`) | «Facoltativo: risponde da solo, in vivavoce, alle chiamate dei numeri di emergenza impostati dalla famiglia, per una persona anziana caduta o che non trova il telefono. Durante l'SOS lo stato del telefono dice se la chiamata è finita subito, per chiamare il familiare successivo.» |
| Registro chiamate (`READ_CALL_LOG`) | **Non presente** (riservato alle app telefono predefinite; c'è solo nell'Avanzata di GitHub): l'elenco delle chiamate perse lo costruisce SemplicePhone dal ruolo «Filtro chiamate» e resta sul telefono. Il controllo nella release blocca l'AAB se il permesso compare. |
| Servizio in primo piano «riproduzione multimediale» (`FOREGROUND_SERVICE_MEDIA_PLAYBACK`) | Dichiarazione dei servizi in primo piano: tipo «Riproduzione di contenuti multimediali». «Riquadro Radio: la persona anziana ascolta una stazione radio in streaming, che continua a schermo spento; si ferma con il pulsante di arresto, dalla notifica o quando arriva una chiamata.» Serve un breve video della radio in riproduzione con la notifica. |
| Servizio in primo piano «salute» (`FOREGROUND_SERVICE_HEALTH`, `HIGH_SAMPLING_RATE_SENSORS`) | Dichiarazione dei servizi in primo piano: «Rilevamento cadute: l'accelerometro riconosce una caduta e chiede alla persona se sta bene; senza risposta avvia l'SOS. Attivo solo se scelto dalla famiglia.» Video del «Stai bene?». |
| Fotocamera, microfono (`CAMERA`, `RECORD_AUDIO`) | Nessuna dichiarazione speciale: lente d'ingrandimento e risposte vocali, chiesti al primo uso. |
| Ruolo reindirizzamento chiamate (`CallRedirectionService`) | Nessun permesso: blocco delle chiamate a pagamento/estere scelto dalla famiglia. |
| `WRITE_SETTINGS` | Accesso speciale concesso dall'utente: testo grande, durata schermo e luminosità. |
| Traffico in chiaro (`usesCleartextTraffic` tramite `network_security_config`) | Nessuna dichiarazione. Serve solo per le stazioni radio che trasmettono in HTTP; configurazione e portale restano solo HTTPS. |
| Accesso a «Non disturbare» | «Riattiva la suoneria se la persona anziana mette il telefono in silenzioso per errore; attivabile solo dalle impostazioni protette da PIN.» |

## 5. Pubblicazione

1. **Test › Test interno** (fino a 100 tester, nessuna revisione lunga): crea la release,
   carica l'AAB, nome release = versione (es. `0.20.1`), note di rilascio, **Salva e pubblica**.
   Nella scheda **Tester** aggiungi un elenco di email e copia il **link per partecipare**: chi
   lo apre accetta e installa da Play. Se il telefono ha già l'APK di GitHub, Play lo aggiorna
   senza disinstallare (stessa chiave).
2. **Test › Test chiuso**: crea la traccia, aggiungi i tester (elenco di email o un Gruppo
   Google) e invia per la revisione. L'AAB non va ricaricato: nella release premi **Aggiungi
   dalla raccolta** e scegli quello già caricato, oppure **promuovi** la release del test interno.
3. Quando la revisione è passata, manda ai tester il **link di iscrizione** della traccia: ognuno
   accetta e installa l'app da Play. Dal giorno in cui sono almeno 12 iscritti partono i 14 giorni.
4. Dopo 14 giorni consecutivi, **Dashboard › Richiedi accesso alla produzione**: domande sul test
   (come hai trovato i tester, cosa hanno segnalato), sull'app e su cosa hai cambiato. Revisione di
   solito entro 7 giorni.
5. **Produzione**: promuovi la release del test, scegli i Paesi e invia. Prima revisione: da
   qualche giorno a un paio di settimane.

Messaggi che si possono incontrare:
- **«Il codice di versione N è già stato utilizzato»**: ogni `versionCode` si carica una sola
  volta per app, in qualunque traccia. Per usarlo in un'altra traccia: *Aggiungi dalla raccolta*
  o promozione.
- **«Questo App Bundle contiene codice nativo e non hai caricato simboli di debug»**: solo un
  avviso (il codice nativo è delle librerie). Si pubblica lo stesso; i report degli arresti
  anomali nelle librerie sono meno leggibili.

Aggiornamenti: a ogni release carica il nuovo `.aab` una volta (il `versionCode` è già +10) e
promuovilo da una traccia all'altra. Testo «Novità»: `changelogs/<versionCode>.txt`, in tutte le
lingue.

## 6. Pubblicare dall'API (scheda e AAB in automatico)

Il workflow **play** (Actions › play › Run workflow) aggiorna da solo la scheda nelle 5 lingue
(testi e screenshot di `listing/`, icona e grafica in evidenza di `fastlane/`) e, se si indica una
versione, carica l'AAB di quella release nella traccia scelta con le note «Novità». Usa l'API
ufficiale di Google Play tramite *fastlane supply*.

Configurazione, una volta (meglio da PC):
1. [Google Cloud Console](https://console.cloud.google.com/projectcreate): crea un progetto (es.
   «semplicephone-play») con lo stesso account Google di Play Console.
2. Abilita la [Google Play Android Developer API](https://console.cloud.google.com/apis/library/androidpublisher.googleapis.com)
   nel progetto.
3. [Account di servizio](https://console.cloud.google.com/iam-admin/serviceaccounts) › **Crea
   account di servizio**: nome «github-play», nessun ruolo. Annota l'indirizzo
   (`github-play@….iam.gserviceaccount.com`).
4. Apri l'account di servizio › **Chiavi** › **Aggiungi chiave** › **Crea nuova chiave** › JSON:
   si scarica un file `.json`. È una credenziale: non inviarla per email o in chat.
5. Play Console › **Utenti e autorizzazioni** › **Invita nuovi utenti**: l'indirizzo del punto 3;
   in **Autorizzazioni app** aggiungi SemplicePhone con «Rilascio di app per i canali di test»,
   «Gestione della presenza nello Store», «Modifica ed eliminazione di app bozza» e «Rilascio per
   il canale di produzione…». **Invita utente**. Senza il permesso sulle app bozza, finché l'app non
   è in produzione, il salvataggio della scheda fallisce con «The caller does not have permission».
6. GitHub › repository › **Settings** › **Secrets and variables** › **Actions** › **New repository
   secret**: nome `PLAY_SERVICE_ACCOUNT_JSON`, valore = tutto il contenuto del file `.json`. Poi
   cancella il file dal computer (o conservalo in un posto protetto).

Uso: **Actions › play › Run workflow**:
- *listing* acceso → aggiorna la scheda;
- *version* (es. `0.20.1`) → carica l'AAB; *track* `internal` (test interno), `alpha` (test
  chiuso) o `production`; *status* `draft` per lasciarla in bozza.

I permessi dell'account di servizio possono metterci fino a un giorno ad attivarsi: se il primo
avvio risponde «The caller does not have permission», riprovare più tardi.

Fuori dall'API: i contenuti dell'app (sicurezza dei dati, dichiarazioni, video) e la richiesta di
accesso alla produzione restano nella Console.

## Requisiti che cambiano

- **Target API**: da agosto 2026 nuove app e aggiornamenti devono avere `targetSdk` 36
  (impostato).
- **Policy permessi**: se una revisione rifiuta un permesso, la Console indica quale. Va tolto
  in `app/src/play/AndroidManifest.xml` e il workflow di release controlla che non ritorni.
