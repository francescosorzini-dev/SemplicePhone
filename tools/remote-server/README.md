# Server config remota

`index.php` è un file unico (PHP 8.1+, estensione `sodium`). Scaricalo dall'ultima release
([index.php](https://github.com/francescosorzini-dev/SemplicePhone/releases/latest/download/index.php)),
che porta già il numero di versione giusto. Va copiato in una cartella del sito,
per esempio `https://example.com/semplicephone/`. Al primo accesso crea `data/`, protetta da
`.htaccess`, e dentro genera:
- la coppia di chiavi Ed25519 (`signing.key`, permessi 0600);
- la password del pannello, scelta da te.

## Lingue

Il pannello è in italiano, inglese, tedesco, francese e spagnolo. La lingua segue quella del
browser e si cambia dai link in fondo alla pagina. Gli avvisi Telegram/email usano l'ultima lingua
scelta nel pannello.

L'`index.php` della release contiene già tutti i testi. Nel repository i testi stanno in
`lang/*.json`, che `embed-langs.php` incorpora in fase di release. Per provare il portale dal
sorgente copia anche la cartella `lang/` accanto a `index.php`. Per tradurre vedi
[TRANSLATING.md](../../TRANSLATING.md).

## Collegare un telefono

**Col QR (dalla 0.20)**: nella pagina «Telefoni» del pannello c'è un QR. Inquadralo con la
fotocamera del telefono da collegare (o con Google Lens), apri il link e premi «Collega a
SemplicePhone»: l'app si apre con indirizzo e chiave già pronti, chiede il PIN delle impostazioni e
una conferma con il nome del sito. La pagina del link (`?pair`) è pubblica ma contiene solo dati non
segreti (indirizzo e chiave pubblica); senza PIN il telefono non si collega.

**A mano**:

1. Sul telefono: impostazioni (5 tocchi rapidi sull'orologio o su uno spazio vuoto della Home, poi il PIN) › Gestione da remoto. Lì trovi l'**ID del telefono**.
2. Sempre sul telefono, inserisci l'indirizzo `https://…/semplicephone/?device={device}` e la
   **chiave pubblica** mostrata in cima al pannello. Poi attiva e premi «Aggiorna ora».
3. Il telefono compare nel pannello. Aprilo e configura tutto senza toccare codice:
   - **Schermata**: anteprima della griglia; tocca un riquadro per modificarlo o un «+» per aggiungerne uno.
   - **SOS**: numeri, secondi da tenere premuto, testo dell'SMS.
   - **Promemoria**: ora, giorni, titolo e dettaglio, ripetizioni.
   - **Avanzato**: la stessa configurazione in JSON, per chi preferisce scriverla a mano.

   Il pannello segnala cosa manca prima di poter premere **Pubblica sul telefono**. Facoltativo:
   imposta un nuovo PIN.

Il telefono controlla ogni 15 minuti, con rete. Quando non ci sono novità il server risponde
`304` e la richiesta pesa pochi byte. Per applicare subito ci sono «Aggiorna ora» sul telefono e,
se attivato nella scheda **Telefono** (solo edizione completa dell'app), l'SMS «#AGGIORNA» inviato da uno dei numeri SOS.

## Avvisi immediati

Dalla pagina **Avvisi** del pannello puoi ricevere un messaggio su Telegram (consigliato) o via
email in questi casi:
- viene premuto SOS (il messaggio include la posizione);
- un promemoria non viene confermato;
- la batteria scende sotto la soglia;
- un telefono non si fa sentire da N ore, e poi quando torna raggiungibile.

C'è il pulsante «Invia un messaggio di prova». Il controllo dei telefoni silenziosi parte da solo
a ogni richiesta, al massimo ogni 10 minuti. Se l'hosting lo permette conviene aggiungere un cron:

```
*/10 * * * * php /percorso/semplicephone/index.php cron
```

## Altro

- **App reali**: il telefono invia l'elenco delle app installate, quindi il menu «Quale app»
  mostra quelle.
- **Versioni precedenti**: le ultime 30 pubblicazioni di ogni telefono si possono ricaricare
  nell'editor e ripubblicare.
- **Copia**: la configurazione di un telefono si può copiare su un altro.
- **Telefoni spenti apposta**: per ciascuno si può disattivare l'avviso «non raggiungibile».
  Un telefono si può anche rimuovere dal pannello.

## Sicurezza

- Il telefono applica solo buste firmate con la chiave del server e con `seq` più alto
  dell'ultima applicata. Una busta vecchia rimandata indietro (replay) viene ignorata.
- Ogni telefono si presenta con un segreto casuale, registrato al primo contatto (TOFU). Senza
  quel segreto non si scarica la config, che contiene numeri di telefono, e non si inviano report.
- Se un telefono viene reinstallato, nel pannello usa «Dimentica il segreto registrato».
- Se perdi `data/signing.key` devi reinserire la nuova chiave pubblica su ogni telefono.
  Fanne una copia sicura.
- Dopo 5 tentativi di accesso sbagliati (password o codice) dallo stesso indirizzo il pannello
  attende 15 minuti prima di accettarne altri.
- **Verifica in due passaggi** (facoltativa, pagina «Accesso»): oltre alla password chiede un
  codice TOTP di 6 cifre da un'app di autenticazione (Aegis, 2FAS, Google o Microsoft
  Authenticator…). Si attiva solo da un indirizzo `https://`. All'attivazione il pannello mostra
  8 codici di recupero da conservare: ognuno vale una volta e sostituisce il codice dell'app.
  L'ora del server deve essere giusta (scarto tollerato: 30 secondi).
- Persi telefono e codici di recupero? Apri `data/admin.json` sul server e togli la voce
  `"totp"`: resta la sola password.

## Report

A ogni controllo il telefono invia: livello della batteria, versione applicata, esito
dell'ultimo aggiornamento ed esiti dei promemoria (preso / rinviato / non confermato). Il
pannello li mostra nella pagina del telefono.
