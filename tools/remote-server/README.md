# Portale per la famiglia

**Italiano** · [English](README.en.md) · [Deutsch](README.de.md) · [Français](README.fr.md) · [Español](README.es.md)

Il portale è la pagina web da cui la famiglia sistema i telefoni con SemplicePhone: riquadri, SOS,
promemoria, messaggi, avvisi. Lo installi tu, sul tuo spazio web: lo sviluppatore non lo vede e non
ne riceve i dati.

<p align="center"><img src="../../docs/images/portal-it.png" width="720" alt="Editor del portale"></p>

## Installazione

`index.php` è un file unico (PHP 8.1+, estensione `sodium`). Scaricalo dall'ultima release
([index.php](https://github.com/francescosorzini-dev/SemplicePhone/releases/latest/download/index.php)),
che porta già il numero di versione giusto. Va copiato in una cartella del sito, per esempio
`https://example.com/semplicephone/`. Al primo accesso crea `data/`, protetta da `.htaccess`, e
dentro genera:
- la coppia di chiavi Ed25519 (`signing.key`, permessi 0600);
- la password del pannello, scelta da te.

Per aggiornare il portale basta sostituire `index.php` con quello della nuova release: la cartella
`data/` resta com'è.

## Lingue

Il pannello è in italiano, inglese, tedesco, francese e spagnolo. La lingua segue quella del
browser e si cambia dai link in fondo alla pagina. Gli avvisi Telegram/email arrivano nella lingua
del telefono, oppure in quella scelta per quel telefono (scheda **Impostazioni** › «Lingua degli
avvisi»).

L'`index.php` della release contiene già tutti i testi. Nel repository i testi stanno in
`lang/*.json`, che `embed-langs.php` incorpora in fase di release. Per provare il portale dal
sorgente copia anche la cartella `lang/` accanto a `index.php`. Per tradurre vedi
[TRANSLATING.md](../../TRANSLATING.md).

## Collegare un telefono

### Col QR (dalla 0.20)

Nella pagina **Telefoni** del pannello c'è un QR. Inquadralo con la fotocamera del telefono da
collegare (o con Google Lens), apri il link e premi **«Collega a SemplicePhone»**. L'app si apre con
indirizzo e chiave già pronti, chiede il PIN delle impostazioni e mostra il nome del sito: si collega
solo dopo **«Collega»**.

<p align="center">
  <img src="../../docs/images/portal-qr-it.png" width="430" alt="QR di collegamento">
  <img src="../../docs/images/portal-pair-it.png" width="180" alt="Pagina aperta dal QR">
  <img src="../../fastlane/metadata/android/it-IT/images/phoneScreenshots/8_pair.png" width="180" alt="Conferma sul telefono">
</p>

La pagina del link (`?pair`) è pubblica, ma contiene solo dati non segreti (indirizzo e chiave
pubblica): senza PIN il telefono non si collega. Serve un indirizzo `https://`: con `http://` il
portale mostra un avviso al posto del QR, perché il telefono si sincronizza solo in https. Se la fotocamera non legge i QR, si usa un'app
lettore di QR oppure il collegamento a mano.

### A mano

1. Sul telefono: impostazioni (5 tocchi rapidi sull'orologio o su uno spazio vuoto della Home, poi
   il PIN) › **Gestione da remoto**. Lì trovi l'**ID del telefono**.
2. Sempre sul telefono, inserisci l'indirizzo `https://…/semplicephone/?device={device}` e la
   **chiave pubblica** mostrati nel pannello. Poi attiva e premi **«Aggiorna ora»**.

### Dopo il collegamento

Il telefono compare nel pannello. Aprilo e configura tutto senza toccare codice:
- **Configura**:
  - **Schermata**: anteprima della griglia; tocca un riquadro per modificarlo o un «+» per
    aggiungerne uno.
  - **SOS**: numeri, secondi da tenere premuto, conto alla rovescia, testo dell'SMS, scheda per i soccorsi.
  - **Promemoria**: ora, giorni, titolo e dettaglio, ripetizioni, scorta delle pastiglie. Divisi in Tutti i giorni, Ricorrenti, Oggi, Domani,
    Dopodomani, Prossimamente e Passati; un tocco su una riga la apre. Formato di ora e data a scelta (24/12 ore).
  - **Telefono**: chiamate, aiuti per l'uso, sicurezza e truffe (anche quali app di controllo remoto
    consentire e quali altre sorvegliare per nome), comodità (buongiorno parlato con «Meteo da»: il riquadro
    Meteo da cui prendere il tempo).
  - **Avanzato**: la stessa configurazione in JSON, per chi preferisce scriverla a mano.
- **Comunica**: messaggi e videomessaggi, «Fai squillare», «Dov'è?», risposte vocali.
- **Cosa succede**: ultimi 7 giorni, avvisi arrivati dal telefono, esiti dei promemoria.
- **Impostazioni**: versioni precedenti, app installate, calendario di famiglia, lingua degli avvisi,
  telefono reinstallato, copia su un altro telefono o rimozione.

Finché il primo telefono non è pronto, in cima alla pagina c'è il percorso in 5 passi (collegato,
pubblicato, applicato, permessi, avvisi) con cosa fare per ciascuno. Il pannello segnala anche i
permessi che mancano sul telefono, compreso il risparmio batteria che può ritardare promemoria e
avvisi. **Foglio da stampare** prepara una pagina per chi aiuta la persona: come si usa, numeri da
chiamare, scheda per i soccorsi e uno spazio per scrivere a mano il PIN.

Il pannello segnala cosa manca prima di poter premere **Pubblica sul telefono**. Facoltativo:
imposta un nuovo PIN.

Il telefono controlla ogni 15 minuti, con rete. Quando non ci sono novità il server risponde `304`
e la richiesta pesa pochi byte. Per applicare subito ci sono «Aggiorna ora» sul telefono e, se
attivato nella scheda **Telefono** (solo edizione Avanzata dell'app), l'SMS «#AGGIORNA» inviato da
uno dei numeri SOS.

## Avvisi immediati

Dalla pagina **Avvisi** del pannello puoi ricevere un messaggio su Telegram (consigliato) o via
email, per esempio quando:
- viene premuto SOS (con la posizione) o il telefono sente una possibile caduta;
- un promemoria non viene confermato o una medicina sta finendo;
- la batteria scende sotto la soglia;
- un telefono non si fa sentire da N ore, e poi quando torna raggiungibile;
- viene bloccata una chiamata, arriva un messaggio sospetto o viene installata un'app di controllo
  remoto;
- la SIM viene tolta o cambiata, il telefono non viene usato da ore, si esce dalla zona sicura;
- la persona chiede di essere richiamata («Mi chiami?») o risponde a voce a un messaggio;
- sul telefono manca un permesso che serve (es. l'SOS aprirebbe solo il tastierino), e quando torna a posto;
- l'app si è chiusa per un errore (dalla 0.21: si riavvia da sola, l'avviso dice dove è successo).

C'è il pulsante «Invia un messaggio di prova». Il controllo dei telefoni silenziosi parte da solo a
ogni richiesta, al massimo ogni 10 minuti. Se l'hosting lo permette conviene aggiungere un cron:

```
*/10 * * * * php /percorso/semplicephone/index.php cron
```

## Altro

- **App reali**: il telefono invia l'elenco delle app installate, quindi il menu «Quale app» mostra
  quelle.
- **Versioni precedenti**: le ultime 30 pubblicazioni di ogni telefono si possono ricaricare
  nell'editor e ripubblicare.
- **Copia**: la configurazione di un telefono si può copiare su un altro.
- **Telefoni spenti apposta**: per ciascuno si può disattivare l'avviso «non raggiungibile». Un
  telefono si può anche rimuovere dal pannello.

## Sicurezza

- Il telefono applica solo buste firmate con la chiave del server e con `seq` più alto dell'ultima
  applicata. Una busta vecchia rimandata indietro (replay) viene ignorata. Collegando il telefono a
  un portale diverso, il contatore riparte da zero.
- Ogni telefono si presenta con un segreto casuale, registrato al primo contatto (TOFU). Senza quel
  segreto non si scarica la configurazione, che contiene numeri di telefono, e non si inviano report.
- Se un telefono viene reinstallato o sostituito, nella sua scheda **Impostazioni** apri «Il telefono è
  stato reinstallato o sostituito?»: il prossimo telefono che si collega con quel codice viene accettato.
- Telefono nuovo o resettato con un codice nuovo: aprilo nel pannello, nel riquadro «Telefono nuovo o
  resettato?» scegli quello che sostituisce e premi **Sostituisci**. Configurazione (col PIN), nome,
  impostazioni, storico, avvisi e risposte vocali passano al nuovo; il vecchio sparisce dall'elenco.
- Se perdi `data/signing.key` devi reinserire la nuova chiave pubblica su ogni telefono. Fanne una
  copia sicura.
- Dopo 5 tentativi di accesso sbagliati (password o codice) dallo stesso indirizzo il pannello
  attende 15 minuti prima di accettarne altri. Il conteggio usa l'indirizzo IP che arriva a PHP: se il
  portale sta dietro un proxy o una CDN (per esempio Cloudflare) tutti arrivano con lo stesso indirizzo,
  e qualcuno potrebbe bloccare l'accesso a tutti per 15 minuti. In quel caso conviene un hosting diretto.

### Verifica in due passaggi (facoltativa)

<p align="center"><img src="../../docs/images/portal-access-it.png" width="520" alt="Attivazione della verifica in due passaggi"></p>

Nella pagina **Accesso**: oltre alla password, il pannello chiede un codice TOTP di 6 cifre da
un'app di autenticazione (Aegis, 2FAS, Google o Microsoft Authenticator…).
1. Premi «Attiva la verifica in due passaggi» (serve un indirizzo `https://`).
2. Inquadra il QR con l'app, oppure scrivi a mano la chiave.
3. Scrivi il codice che mostra l'app e premi «Conferma e attiva».
4. Conserva gli **8 codici di recupero** che compaiono: ognuno vale una volta e sostituisce il
   codice dell'app. Non verranno più mostrati; se ne possono creare di nuovi dalla stessa pagina.

L'ora del server deve essere giusta (scarto tollerato: 30 secondi). Persi telefono e codici di
recupero? Apri `data/admin.json` sul server e togli la voce `"totp"`: resta la sola password.

## Report

A ogni controllo il telefono invia: livello della batteria, versione applicata, esito dell'ultimo
aggiornamento ed esiti dei promemoria (preso / rinviato / non confermato). Il pannello li mostra
nella pagina del telefono.
