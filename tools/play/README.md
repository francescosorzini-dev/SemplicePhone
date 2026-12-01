# Pubblicare su Google Play

Su Play va l'**edizione play** (flavor `play`). È uguale alla standard tranne che per quattro punti:
- **non invia SMS da sola**: la policy di Play riserva il permesso agli SMS predefiniti. Durante
  l'SOS parte la chiamata, poi lo schermo mostra «MANDA LA POSIZIONE», che apre Messaggi già
  compilato;
- **promemoria con `SCHEDULE_EXACT_ALARM`** invece di `USE_EXACT_ALARM`, che Play riserva a
  sveglie e calendari. Da Android 14 va concesso «Sveglie e promemoria», e l'editor dei
  promemoria lo chiede;
- **niente accesso alle notifiche e niente registro chiamate**: niente pallini dei non letti né
  riquadro «Messaggi da leggere»; «Chiamate perse» apre il registro del telefono;
- **niente aggiornamento in-app**: aggiorna Play.

Stesso nome pacchetto (`app.semplicephone`) e stessa chiave delle altre edizioni: chi ha l'APK
del sito può passare a Play e viceversa, senza perdere le impostazioni.

Ogni release GitHub contiene `SemplicePhone-play-X.Y.Z.aab`, già firmato con la nostra chiave:
è il file da caricare.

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
   «Senza costi», accetta le dichiarazioni.
2. **Firma dell'app di Play**
   ([guida](https://support.google.com/googleplay/android-developer/answer/9842756)): scegli di
   usare la chiave esistente (*Use existing app signing key → Export and upload a key from Java
   keystore*):
   - scarica `pepk.jar` dalla Console;
   - esegui il comando mostrato sul keystore di SemplicePhone (quello dei secrets
     `SIGNING_KEYSTORE_B64`) e carica il file cifrato che produce.

   Così Play firma con la stessa chiave degli APK del sito. La chiave di caricamento resta la
   stessa.

> Se si salta questo passo, Play genera una chiave sua. Gli utenti dovranno disinstallare
> l'APK del sito per passare a Play, e viceversa, e la registrazione per la verifica sviluppatori
> non coprirebbe gli APK di GitHub.

## 3. Scheda dello Store (Crescita › Presenza nello Store › Scheda principale)

Testi e immagini sono pronti in 5 lingue in `fastlane/metadata/android/<lingua>/` (`it-IT`
predefinita, poi `en-US`, `de-DE`, `fr-FR`, `es-ES`, da aggiungere con «Gestisci traduzioni»):

| Campo | File |
|---|---|
| Nome (max 30) | `title.txt` |
| Breve descrizione (max 80) | `short_description.txt` |
| Descrizione completa (max 4000) | `full_description.txt` |
| Icona 512×512 | `images/icon.png` |
| Grafica in evidenza 1024×500 | `images/featureGraphic.png` |
| Screenshot telefono (8) | `images/phoneScreenshots/1_home.png` … `8_pair.png` |

- Categoria: **Personalizzazione**. Tag: launcher, accessibilità.
- Email di contatto: obbligatoria e visibile.
- Norme sulla privacy (un solo indirizzo, quello inglese rimanda alle altre lingue):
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
| Audio › Registrazioni vocali (risposte vocali ai messaggi della famiglia) | sì | no | Funzionalità dell'app | sì |
| Foto e video › Foto (foto scelte sul telefono per riquadri e promemoria, inviate al portale) | sì | no | Funzionalità dell'app | sì |
| Info app e prestazioni › Altro (batteria, versione, permessi mancanti) | sì | no | Funzionalità dell'app | sì |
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
- Meteo: il riquadro meteo chiede a Open-Meteo solo le coordinate del luogo scelto dal familiare, senza ID; dichiararlo non è necessario (nessun dato utente).
- Foto di famiglia/pastiglie caricate dal portale, scheda per i soccorsi, calendario: arrivano
  dal portale del familiare al telefono, non dal telefono.
- Copie di sicurezza: restano sul telefono; l'esportazione la avvia l'utente (selettore file di sistema).

### Dichiarazioni dei permessi

Guida ufficiale per servizi in primo piano e notifiche a schermo intero:
<https://support.google.com/googleplay/android-developer/answer/13392821>

| Permesso | Cosa scrivere |
|---|---|
| Notifiche a schermo intero (`USE_FULL_SCREEN_INTENT`) | «Funzionalità sveglia: i promemoria (farmaci e attività) suonano a schermo intero anche a telefono bloccato, come una sveglia, e restano finché la persona conferma.» |
| Sveglie esatte (`SCHEDULE_EXACT_ALARM`) | Di solito non serve dichiarazione. Se richiesta: «Promemoria impostati dall'utente a un orario preciso». |
| Amministratore del dispositivo / Device Owner | «Facoltativo, attivato via ADB da un familiare per impedire disinstallazioni e modifiche accidentali su un telefono usato da un anziano. Nessuna attivazione automatica.» |
| Ruolo «Filtro chiamate» (`CallScreeningService`) | Nessun permesso sensibile: il ruolo si concede dal dialogo di sistema. Nella scheda: «blocca le chiamate da numeri non in rubrica, per proteggere gli anziani dalle truffe telefoniche». |
| Mostra sopra altre app (`SYSTEM_ALERT_WINDOW`) | Nessuna dichiarazione: è un accesso speciale che l'utente concede da Impostazioni. Nella scheda: «pulsante Casa sopra le altre app, perché una persona anziana possa sempre tornare alla schermata semplice; facoltativo, attivato dal familiare». |
| Rispondere alle chiamate (`ANSWER_PHONE_CALLS`) e stato del telefono (`READ_PHONE_STATE`) | «Facoltativo: risponde da solo, in vivavoce, alle chiamate dei numeri di emergenza impostati dalla famiglia, per una persona anziana caduta o che non trova il telefono.» |
| Registro chiamate (`READ_CALL_LOG`) | **Non presente** nell'edizione Play (riservato alle app telefono predefinite): il riquadro «Chiamate perse» apre il registro chiamate del telefono. Il controllo nella release blocca l'AAB se compare. |
| Servizio in primo piano «riproduzione multimediale» (`FOREGROUND_SERVICE_MEDIA_PLAYBACK`) | Dichiarazione dei servizi in primo piano: tipo «Riproduzione di contenuti multimediali». «Riquadro Radio: la persona anziana ascolta una stazione radio in streaming, che continua a schermo spento; si ferma con il pulsante FERMA, dalla notifica o quando arriva una chiamata.» Serve un breve video della radio in riproduzione con la notifica. |
| Servizio in primo piano «salute» (`FOREGROUND_SERVICE_HEALTH`, `HIGH_SAMPLING_RATE_SENSORS`) | Dichiarazione dei servizi in primo piano: «Rilevamento cadute: l'accelerometro riconosce una caduta e chiede alla persona se sta bene; senza risposta avvia l'SOS. Attivo solo se scelto dalla famiglia.» Video del «Stai bene?». |
| Fotocamera, microfono (`CAMERA`, `RECORD_AUDIO`) | Nessuna dichiarazione speciale: lente d'ingrandimento e risposte vocali, chiesti al primo uso. |
| Ruolo reindirizzamento chiamate (`CallRedirectionService`) | Nessun permesso: blocco delle chiamate a pagamento/estere scelto dalla famiglia. |
| `WRITE_SETTINGS` | Accesso speciale concesso dall'utente: testo grande, durata schermo e luminosità. |
| Traffico in chiaro (`usesCleartextTraffic` tramite `network_security_config`) | Nessuna dichiarazione. Serve solo per le stazioni radio che trasmettono in HTTP; configurazione e portale restano solo HTTPS. |
| Accesso a «Non disturbare» | «Riattiva la suoneria se la persona anziana mette il telefono in silenzioso per errore; attivabile solo dalle impostazioni protette da PIN.» |

## 5. Pubblicazione

1. **Test › Test chiuso**: crea la traccia, carica l'AAB dell'ultima release, aggiungi i tester
   (elenco di email o un Gruppo Google) e invia per la revisione.
2. Quando la revisione è passata, manda ai tester il **link di iscrizione** della traccia: ognuno
   accetta e installa l'app da Play. Dal giorno in cui sono almeno 12 iscritti partono i 14 giorni.
3. Dopo 14 giorni consecutivi, **Dashboard › Richiedi accesso alla produzione**: domande sul test
   (come hai trovato i tester, cosa hanno segnalato), sull'app e su cosa hai cambiato. Revisione di
   solito entro 7 giorni.
4. **Produzione**: promuovi la release del test, scegli i Paesi e invia. Prima revisione: da
   qualche giorno a un paio di settimane.

Aggiornamenti: a ogni release carica il nuovo `.aab` (il `versionCode` è già +10). Testo
«Novità»: `changelogs/<versionCode>.txt`, in tutte le lingue.

## Requisiti che cambiano

- **Target API**: da agosto 2026 nuove app e aggiornamenti devono avere `targetSdk` 36
  (impostato).
- **Policy permessi**: se una revisione rifiuta un permesso, la Console indica quale. Va tolto
  in `app/src/play/AndroidManifest.xml` e il workflow di release controlla che non ritorni.
