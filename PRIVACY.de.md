# Datenschutzerklärung – SemplicePhone

[Italiano](PRIVACY.md) · [English](PRIVACY.en.md) · **Deutsch** · [Français](PRIVACY.fr.md) · [Español](PRIVACY.es.md)

*Letzte Aktualisierung: 12. Dezember 2026 (0.27.0). Maßgeblich ist die [italienische Fassung](PRIVACY.md).*

SemplicePhone ist ein Launcher (Startbildschirm) für Android, freie Software, die Francesco Sorzini
kostenlos verbreitet. Es gibt keine Werbung, keine Statistiken und kein Konto, und es werden keine
Daten an den Entwickler gesendet.

## Auf dem Handy verwendete Daten

| Daten | Wozu | Verlassen sie das Handy? |
|---|---|---|
| Kontakte (Name, Nummer, Foto) | Kacheln für Anruf, SMS und Videoanruf | nein |
| Standort | nur beim Drücken von SOS, um ihn den Notfallnummern mitzuteilen | nur an die SOS-Nummern (SMS oder Nachrichten-App) und, falls aktiv, an das Portal des Angehörigen |
| Liste der installierten Apps | die App für eine Kachel auswählen; Fernsteuerungs-Apps erkennen (Warnung vor Betrug) | nur bei aktiver Fernverwaltung, an das Portal des Angehörigen |
| Erinnerungen und Ergebnisse (genommen, verschoben, nicht bestätigt) | Medikamentenalarme | nur bei aktiver Fernverwaltung |
| Akkustand, App-Version | Hinweis bei schwachem Akku | nur bei aktiver Fernverwaltung |
| Nummern gesperrter Anrufe | Sperre unbekannter Nummern (falls eingeschaltet) | nur bei aktiver Fernverwaltung, an das Portal des Angehörigen |
| Für Kacheln oder Erinnerungen gewählte Fotos | Familienfotos, Foto des Medikaments | nein (im Portal hochgeladene Fotos lädt das Handy herunter) |
| Empfangene und getätigte Anrufe (Nummer, Art, Uhrzeit), notiert von der Anrufprüfung; in der Ausgabe „Erweitert“ die Anrufliste des Systems | Kachel „Verpasste Anrufe“ | nein: sie bleiben auf dem Handy (letzte 3 Tage) |
| Ungelesene Nachrichten (Absender, App, Text, aus den Benachrichtigungen) | Kachel „Ungelesene Nachrichten“ und Punkte (alle Ausgaben) | nein: sie bleiben im Speicher des Handys, werden weder gespeichert noch an das Portal gesendet |
| Sicherungskopien der Konfiguration | zu einer früheren Version zurückkehren, auf ein neues Handy wechseln | nein; die exportierte Datei landet dort, wo sie gespeichert wird |
| Mit dem Album verbundene Ordner des Handys | Fotos und Videos in einer Kachel zeigen | nein: das Handy liest sie nur lokal, mit Erlaubnis für jeden einzelnen Ordner |
| Videonachrichten der Familie | im Vollbild zeigen | vom Angehörigen in sein Portal hochgeladen; das Handy lädt sie herunter und löscht sie, sobald sie angesehen und geschlossen wurden |
| Notfallkarte (Medikamente, Allergien, Hinweise) | nach dem SOS zeigen | ja, wenn im Portal ausgefüllt; sie bleibt auf dem Handy und im Portal |
| Sprachantworten auf Nachrichten | der Familie zum Anhören | ja, an das Portal der Familie (die letzten 30) |
| Absender einer verdächtigen Nachricht (nicht der Text) | die Familie warnen | ja, wenn der Hinweis aktiv ist |
| Standort für die sichere Zone (Ausgabe „Erweitert“) | Hinweis beim Verlassen/Zurückkehren | nur beim Verlassen und Zurückkehren, an das Portal |
| Fehler, die die App beenden (Fehlerart, Stelle im Code, Version) | der Familie melden, dass sich die App von selbst geschlossen hat | nur bei aktiver Fernverwaltung, an das Portal des Angehörigen |
| Ob das Energiesparen für die App gilt | warnen, dass Erinnerungen und Hinweise verspätet sein können | nur bei aktiver Fernverwaltung |
| Bewegung (Beschleunigungssensor) für Stürze | einen Sturz erkennen | nein: Auswertung auf dem Handy, nur der Hinweis geht an das Portal |
| Kamerabild | Kachel „Lupe“ (vergrößern und Bild anhalten) | nein: es wird nicht gespeichert |
| Standort für „Wo bin ich?“ | vorlesen, wo man ist | für die Adresse nutzt das Handy den Dienst von Android und, wenn er nicht antwortet, OpenStreetMap (nominatim.openstreetmap.org); nur die Koordinaten |
| Adressen der gewählten Nachrichtenquellen | Kachel „Nachrichten“ | ja, das Handy lädt die Nachrichten von diesen Adressen |
| Stimme für die App-Suche | eine App durch Sagen des Namens finden | die Erkennung übernimmt der Sprachdienst des Handys (meist Google), außerhalb von SemplicePhone; die App erhält nur den Text |
| Koordinaten des Wetterorts | Wetterkachel | ja, an den Dienst Open-Meteo (open-meteo.com) für die Vorhersage; keine persönlichen Daten |
| Gewählte Radiosender | Kachel „Radio“ | ja, das Handy verbindet sich mit der Adresse des Senders, um ihn abzuspielen |

## Fernverwaltung (freiwillig, bei der Installation ausgeschaltet)

Schaltet ein Angehöriger sie ein, verbindet sich das Handy mit einer von ihm gewählten Adresse: einem
Portal, das er auf seinem eigenen Webspace installiert und betreibt. Der Entwickler von SemplicePhone
betreibt es nicht und erhält keine Daten daraus.

Das Handy sendet an das Portal:
- eine zufällige Kennung des Handys;
- die in der Tabelle mit „Fernverwaltung“ gekennzeichneten Daten;
- die Konfiguration des Handys (Kacheln, Erinnerungen, SOS) und die auf dem Handy gewählten Fotos,
  damit der Angehörige auch Änderungen auf dem Handy sieht;
- welche Zugriffe für aktive Funktionen fehlen (z. B. „Über anderen Apps einblenden“), um den
  Angehörigen zu informieren;
- Hinweise zu SOS (mit Standort), nicht bestätigten Erinnerungen und gesperrten Anrufen;
- den Standort auf Anfrage des Angehörigen („Wo ist es?“), nur wenn auf dem Handy erlaubt;
- die Lesebestätigung der Nachrichten der Familie und das Ergebnis von „Klingeln lassen“.

Vom Portal erhält das Handy signiert die vom Angehörigen geschriebenen Nachrichten: Sie bleiben auf dem
Handy, bis sie gelesen werden.

Trägt der Angehörige im Portal die Adresse eines Kalenders (iCal) ein, liest das Portal ihn und macht
aus den Terminen der nächsten 14 Tage Erinnerungen; das Handy erhält nur die Erinnerungen.

Das Handy kann sich auch per QR-Code mit dem Portal verbinden: Die Seite, die sich öffnet, enthält nur
die Adresse des Portals und seinen öffentlichen Schlüssel (keine geheimen Daten), und auf dem Handy sind
trotzdem die PIN und eine Bestätigung nötig. Um wiederholte Versuche zu stoppen, speichert das Portal
15 Minuten lang einen Fingerabdruck (Hash) der IP-Adresse von jemandem, der Passwort oder Anmeldecode
falsch eingibt.

Die Verbindung nutzt HTTPS. Empfangene Konfigurationen müssen mit dem Schlüssel des Portals signiert
sein. Um das Senden zu beenden, genügt es, „Fernverwaltung“ auszuschalten oder die App zu
deinstallieren; bereits gesendete Daten werden im Portal gelöscht.

## Berechtigungen

- Telefon: zum Anrufen.
- SMS senden (nicht in der Google-Play-Ausgabe, solange Google die Ausnahme für Notfälle nicht
  genehmigt): für die SOS-SMS mit Standort, die Warnung bei schwachem Akku und „Rufst du an?“.
- SMS empfangen (nur Ausgabe „Erweitert“): für den Befehl „#AKTUALISIEREN“ von den SOS-Nummern.
- Kontakte: für die Kacheln und um Kontakte bei der Anruffilterung zu erkennen.
- Anrufprüfung (vom Nutzer gewählte Rolle): um unbekannte Nummern zu sperren und für die Liste der verpassten Anrufe.
- Anrufliste (nur Ausgabe „Erweitert“): für die Liste der verpassten Anrufe, auch von vor der Installation.
- Über anderen Apps einblenden: für die Taste „Start“, falls eingeschaltet.
- Vordergrunddienst für die Wiedergabe: für das Radio, das bei ausgeschaltetem Bildschirm weiterläuft.
- Unverschlüsselte Verbindungen (HTTP): nur für Radiosender ohne HTTPS; die Fernverwaltung nutzt immer
  HTTPS.
- Anrufe annehmen und Telefonstatus: für die automatische Annahme bei SOS-Nummern, falls
  eingeschaltet (um abzunehmen und dann den Anrufbildschirm zu zeigen), und für die SOS-Kette (um zu
  erkennen, ob der Anruf sofort endete, und dann die nächste Nummer anzurufen).
- Standort: für SOS, „Wo bin ich?“ und die sichere Zone.
- Kamera: für die Kachel „Lupe“.
- Mikrofon: für Sprachantworten auf Nachrichten der Familie.
- Bewegungssensoren mit hoher Abtastrate und Vordergrunddienst „Gesundheit“: für die Sturzerkennung,
  falls eingeschaltet.
- Systemeinstellungen ändern: für große Schrift, Bildschirm-Timeout und Helligkeit, falls
  eingeschaltet.
- Standort im Hintergrund (nur Ausgabe „Erweitert“): für die sichere Zone, falls eingeschaltet.
- Apps installieren (nur Ausgabe „Erweitert“): um Updates von SemplicePhone zu installieren.
- Benachrichtigungen und Wecker: für die Erinnerungen.
- „Bitte nicht stören“: um den Lautlos-Modus aufzuheben.
- Geräteadministrator: nur wenn ein Angehöriger es einschaltet, um versehentliche Änderungen zu
  verhindern.

Alle Ausgaben lesen Benachrichtigungen (Punkte und „Ungelesene Nachrichten“), immer und nur auf dem Handy.
Das automatische Senden der SOS-SMS gibt es in den Ausgaben außerhalb von Google Play; bei Google Play
nur, wenn Google die Ausnahme für Notfälle genehmigt.

## Kinder

Die App richtet sich nicht an Kinder.

## Kontakt

Fragen: eine Meldung eröffnen auf
<https://github.com/francescosorzini-dev/SemplicePhone/issues>.
