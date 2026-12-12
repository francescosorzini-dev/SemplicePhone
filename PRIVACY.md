# Informativa sulla privacy – SemplicePhone

**Italiano** · [English](PRIVACY.en.md) · [Deutsch](PRIVACY.de.md) · [Français](PRIVACY.fr.md) · [Español](PRIVACY.es.md)

*Ultimo aggiornamento: 12 dicembre 2026 (0.27.0)*

SemplicePhone è un launcher (schermata Home) per Android, software libero distribuito
gratuitamente da Francesco Sorzini. Non ha pubblicità, analisi statistiche o account e non
invia dati allo sviluppatore.

## Dati usati sul telefono

| Dato | A cosa serve | Esce dal telefono? |
|---|---|---|
| Contatti (nome, numero, foto) | riquadri di chiamata, SMS e videochiamata | no |
| Posizione | solo quando si preme SOS, per indicarla ai numeri di emergenza | solo ai numeri SOS (SMS o app Messaggi) e, se attiva, al portale del familiare |
| Elenco delle app installate | scegliere l'app da mettere in un riquadro; riconoscere le app di controllo remoto (avviso anti-truffa) | solo se è attiva la gestione da remoto, verso il portale del familiare |
| Promemoria ed esiti (preso, rinviato, non confermato) | allarmi dei farmaci | solo se è attiva la gestione da remoto |
| Livello della batteria, versione dell'app | avviso di batteria scarica | solo se è attiva la gestione da remoto |
| Numeri delle chiamate bloccate | blocco dei numeri sconosciuti (se attivato) | solo se è attiva la gestione da remoto, verso il portale del familiare |
| Foto scelte per i riquadri o i promemoria | foto di famiglia, foto del farmaco | no (le foto caricate dal portale vengono scaricate dal telefono) |
| Chiamate ricevute e fatte (numero, tipo, ora), annotate dal filtro chiamate; nell'edizione Avanzata il registro di sistema | riquadro «Chiamate perse» | no: restano sul telefono (ultimi 3 giorni) |
| Messaggi non letti (mittente, app, testo, dalle notifiche) | riquadro «Messaggi da leggere» e pallini (tutte le edizioni) | no: restano in memoria sul telefono, non vengono salvati né inviati al portale |
| Copie di sicurezza della configurazione | tornare a una versione precedente, passare a un telefono nuovo | no; il file esportato va dove lo salva chi lo esporta |
| Cartelle del telefono collegate all'album | mostrare foto e video in un riquadro | no: il telefono le legge solo localmente, con il permesso dato sulla singola cartella |
| Videomessaggi della famiglia | mostrarli a tutto schermo | caricati dal familiare sul suo portale; il telefono li scarica e li cancella dopo che sono stati guardati e chiusi |
| Scheda per i soccorsi (farmaci, allergie, note) | mostrarla dopo l'SOS | sì, se compilata nel portale; resta sul telefono e nel portale |
| Risposte vocali ai messaggi | farle ascoltare alla famiglia | sì, al portale della famiglia (ultime 30) |
| Mittente di un messaggio sospetto (non il testo) | avvisare la famiglia | sì, se l'avviso è attivo |
| Posizione per la zona sicura (edizione Avanzata) | avviso di uscita/rientro | solo all'uscita e al rientro, al portale |
| Errori che chiudono l'app (tipo di errore, punto del codice, versione) | avvisare la famiglia se l'app si è chiusa da sola | solo se è attiva la gestione da remoto, verso il portale del familiare |
| Risparmio batteria attivo o no per l'app | avvisare che promemoria e avvisi potrebbero ritardare | solo se è attiva la gestione da remoto |
| Movimento (accelerometro) per le cadute | riconoscere una caduta | no: si analizza sul telefono, solo l'avviso va al portale |
| Stazioni radio scelte | riquadro «Radio» | sì, il telefono si collega all'indirizzo della stazione per ascoltarla |
| Immagine della fotocamera | riquadro «Lente» (ingrandire e fermare l'immagine) | no: non viene salvata |
| Posizione per «Dove sono?» | dire a voce dove ci si trova | per trovare l'indirizzo il telefono usa il servizio di Android e, se non risponde, OpenStreetMap (nominatim.openstreetmap.org); solo le coordinate |
| Indirizzi dei notiziari scelti | riquadro «Notizie» | sì, il telefono scarica le notizie da quegli indirizzi |
| Voce per la ricerca delle app | cercare un'app dicendone il nome | la riconosce il servizio vocale del telefono (di solito Google), fuori da SemplicePhone; l'app riceve solo il testo |
| Coordinate della località del meteo | riquadro meteo | sì, al servizio Open-Meteo (open-meteo.com) per ottenere le previsioni; nessun dato personale |

## Gestione da remoto (facoltativa, disattivata all'installazione)

Se un familiare la attiva, il telefono si collega a un indirizzo scelto da lui: un portale che
installa e gestisce sul proprio spazio web. Lo sviluppatore di SemplicePhone non lo gestisce e
non ne riceve i dati.

Il telefono invia al portale:
- un identificativo casuale del telefono;
- i dati della tabella marcati «gestione da remoto»;
- la configurazione del telefono (riquadri, promemoria, SOS) e le foto scelte sul telefono, così il familiare vede anche le modifiche fatte sul telefono;
- quali accessi mancano alle funzioni attive (es. «Mostra sopra altre app»), per avvisare il familiare;
- gli avvisi di SOS (con la posizione), di promemoria non confermati e di chiamate bloccate;
- la posizione su richiesta del familiare («Dov'è?»), solo se sul telefono è stata consentita;
- la conferma di lettura dei messaggi della famiglia e l'esito di «Fai squillare».

Dal portale il telefono riceve, firmati, i messaggi scritti dal familiare: restano sul telefono
finché non vengono letti.

Se il familiare inserisce nel portale l'indirizzo di un calendario (iCal), è il portale a leggerlo
e a trasformare gli appuntamenti dei 14 giorni seguenti in promemoria; il telefono riceve solo i
promemoria.

Il telefono si può collegare al portale anche inquadrando un QR: la pagina che si apre contiene
solo l'indirizzo del portale e la sua chiave pubblica (dati non segreti), e sul telefono servono
comunque il PIN e una conferma. Per bloccare i tentativi ripetuti, il portale conserva per 15
minuti un'impronta (hash) dell'indirizzo IP di chi sbaglia la password o il codice di accesso.

Il collegamento usa HTTPS. Le configurazioni ricevute devono essere firmate con la chiave del
portale. Per interrompere l'invio basta spegnere «Gestione da remoto» o disinstallare l'app; i
dati già inviati si cancellano dal portale.

## Permessi

- Telefono: per chiamare.
- Invio di SMS (non nell'edizione di Google Play, finché Google non approva l'eccezione per le
  emergenze): per l'SMS dell'SOS con la posizione, l'avviso di batteria scarica e «Mi chiami?».
- Ricezione di SMS (solo edizione Avanzata): per il comando «#AGGIORNA» dai numeri SOS.
- Contatti: per i riquadri e per riconoscere i contatti nel filtro chiamate.
- Filtro chiamate (ruolo scelto dall'utente): per bloccare i numeri sconosciuti e per l'elenco delle chiamate perse.
- Registro chiamate (solo edizione Avanzata): per l'elenco delle chiamate perse anche di prima dell'installazione.
- Mostra sopra altre app: per il pulsante «Casa», se attivato.
- Servizio in primo piano per la riproduzione: per la radio, che continua a schermo spento.
- Connessioni non cifrate (HTTP): solo per le stazioni radio che trasmettono senza HTTPS; la
  gestione da remoto usa sempre HTTPS.
- Rispondere alle chiamate e stato del telefono: per la risposta automatica ai numeri SOS, se
  attivata (per rispondere e mostrare poi la schermata della chiamata), e per l'SOS a cascata (capire
  se la chiamata è finita subito, per chiamare il numero successivo).
- Posizione: per l'SOS, «Dove sono?» e la zona sicura.
- Fotocamera: per il riquadro «Lente».
- Microfono: per le risposte vocali ai messaggi della famiglia.
- Sensori di movimento ad alta frequenza e servizio «salute» in primo piano: per il rilevamento
  delle cadute, se attivato.
- Modifica delle impostazioni di sistema: per testo grande, durata dello schermo e luminosità, se
  attivati.
- Posizione in background (solo edizione Avanzata): per la zona sicura, se attivata.
- Installazione di app (solo edizione Avanzata): per installare gli aggiornamenti di SemplicePhone.
- Notifiche e sveglie: per i promemoria.
- «Non disturbare»: per togliere il silenzioso.
- Amministratore del dispositivo: solo se un familiare la attiva, per bloccare le modifiche
  accidentali.

Tutte le edizioni leggono le notifiche (pallini e «Messaggi da leggere»), sempre e solo sul telefono.
L'invio automatico dell'SMS dell'SOS c'è nelle edizioni fuori da Google Play; su Google Play solo se
Google approva l'eccezione per le emergenze.

## Minori

L'app non è rivolta ai minori.

## Contatti

Domande: apri una segnalazione su
<https://github.com/francescosorzini-dev/SemplicePhone/issues>.
