# Portal für die Familie

[Italiano](README.md) · [English](README.en.md) · **Deutsch** · [Français](README.fr.md) · [Español](README.es.md)

Das Portal ist die Webseite, über die die Familie die Handys mit SemplicePhone einrichtet: Kacheln,
SOS, Erinnerungen, Nachrichten, Hinweise. Du installierst es selbst auf deinem Webspace: Der Entwickler
sieht es nicht und erhält keine Daten daraus.

<p align="center"><img src="../../docs/images/portal-de.png" width="720" alt="Editor im Portal"></p>

## Installation

`index.php` ist eine einzige Datei (PHP 8.1+, Erweiterung `sodium`). Lade sie aus der neuesten Version
herunter ([index.php](https://github.com/francescosorzini-dev/SemplicePhone/releases/latest/download/index.php)),
die bereits die richtige Versionsnummer trägt. Kopiere sie in einen Ordner deiner Website, zum Beispiel
`https://example.com/semplicephone/`. Beim ersten Aufruf legt sie `data/` an, geschützt durch
`.htaccess`, und erzeugt darin:
- das Ed25519-Schlüsselpaar (`signing.key`, Rechte 0600);
- das Passwort für das Portal, das du selbst wählst.

Zum Aktualisieren genügt es, `index.php` durch die Datei der neuen Version zu ersetzen: Der Ordner
`data/` bleibt, wie er ist.

## Sprachen

Das Portal gibt es auf Deutsch, Italienisch, Englisch, Französisch und Spanisch. Es folgt der Sprache
des Browsers und lässt sich über die Links unten auf der Seite umstellen. Hinweise über Telegram/E-Mail
kommen in der Sprache des Handys oder in der für dieses Handy gewählten (Reiter **Einstellungen** ›
„Sprache der Hinweise“).

Die `index.php` der Version enthält bereits alle Texte. Im Repository stehen die Texte in
`lang/*.json`, die `embed-langs.php` beim Veröffentlichen einbettet. Um das Portal aus dem Quellcode
auszuprobieren, kopiere auch den Ordner `lang/` neben `index.php`. Zum Übersetzen siehe
[TRANSLATING.md](../../TRANSLATING.md).

## Ein Handy verbinden

### Per QR-Code (ab 0.20)

Auf der Seite **Telefone** des Portals ist ein QR-Code. Scanne ihn mit der Kamera des zu verbindenden
Handys (oder mit Google Lens), öffne den Link und drücke **„Mit SemplicePhone verbinden“**. Die App
öffnet sich mit Adresse und Schlüssel bereits ausgefüllt, fragt nach der PIN der Einstellungen und
zeigt den Namen der Website: Sie verbindet sich erst nach **„Verbinden“**.

<p align="center">
  <img src="../../docs/images/portal-qr-de.png" width="430" alt="QR-Code zum Verbinden">
  <img src="../../docs/images/portal-pair-de.png" width="180" alt="Seite, die der QR-Code öffnet">
  <img src="../../fastlane/metadata/android/de-DE/images/phoneScreenshots/8_pair.png" width="180" alt="Bestätigung auf dem Handy">
</p>

Die Seite des Links (`?pair`) ist öffentlich, enthält aber nur nicht geheime Daten (Adresse und
öffentlicher Schlüssel): Ohne PIN verbindet sich das Handy nicht. Nötig ist eine `https://`-Adresse: Bei `http://` zeigt das
Portal statt des QR-Codes einen Hinweis, weil sich das Handy nur über https synchronisiert. Liest die Kamera keine QR-Codes, nimmt
man eine QR-Scanner-App oder verbindet von Hand.

### Von Hand

1. Auf dem Handy: Einstellungen (5 schnelle Tipper auf die Uhr oder eine freie Stelle des
   Startbildschirms, dann die PIN) › **Fernverwaltung**. Dort steht die **ID des Telefons**.
2. Ebenfalls auf dem Handy die Adresse `https://…/semplicephone/?device={device}` und den
   **öffentlichen Schlüssel** aus dem Portal eingeben. Dann einschalten und **„Jetzt aktualisieren“**
   drücken.

### Nach dem Verbinden

Das Handy erscheint im Portal. Öffne es und richte alles ein, ohne Code anzufassen:
- **Einrichten**:
  - **Bildschirm**: Vorschau des Rasters; auf eine Kachel tippen, um sie zu ändern, oder auf „+“, um
    eine hinzuzufügen.
  - **SOS**: Nummern, Sekunden zum Gedrückthalten, Countdown, SMS-Text, Notfallkarte.
  - **Erinnerungen**: Uhrzeit, Tage, Titel und Details, Wiederholungen, Tablettenvorrat. Geordnet nach Jeden Tag, Wiederkehrend, Heute, Morgen,
    Übermorgen, Demnächst und Vorbei; ein Tipp auf eine Zeile öffnet sie. Uhrzeit- und Datumsformat wählbar (24/12 Stunden).
  - **Telefon**: Anrufe, Hilfen bei der Bedienung, Sicherheit und Betrug (auch welche Fernsteuerungs-Apps
    erlaubt sind und welche weiteren per Name überwacht werden), Komfort (Guten-Morgen-Gruß mit „Wetter
    von“: die Wetter-Kachel, die das Wetter liefert).
  - **Erweitert**: dieselbe Konfiguration als JSON, für alle, die sie lieber von Hand schreiben.
- **Kontakt**: Nachrichten und Videonachrichten, „Telefon klingeln lassen“, „Wo ist es?“,
  Sprachantworten.
- **Was passiert**: letzte 7 Tage, Hinweise vom Handy, Ergebnisse der Erinnerungen.
- **Einstellungen**: frühere Versionen, installierte Apps, Familienkalender, Sprache der Hinweise, neu
  installiertes Handy, Kopie auf ein anderes Handy oder Entfernen.

Solange das erste Telefon nicht fertig ist, zeigt der Kopf der Seite einen Weg in 5 Schritten
(verbunden, veröffentlicht, übernommen, Berechtigungen, Hinweise) mit dem, was jeweils zu tun ist.
Das Portal meldet auch fehlende Berechtigungen auf dem Telefon, auch das Energiesparen, das
Erinnerungen und Hinweise verzögern kann. **Blatt zum Ausdrucken** erstellt eine Seite für Helfer:
Bedienung, Nummern zum Anrufen, Notfallkarte und Platz, um die PIN von Hand einzutragen.

Das Portal zeigt an, was fehlt, bevor man **„Auf das Telefon übertragen“** drücken kann. Freiwillig:
eine neue PIN festlegen.

Das Handy fragt alle 15 Minuten nach, wenn es Netz hat. Gibt es nichts Neues, antwortet der Server mit
`304` und die Anfrage wiegt nur wenige Bytes. Um sofort anzuwenden, gibt es „Jetzt aktualisieren“ auf
dem Handy und, falls im Reiter **Telefon** eingeschaltet (nur Ausgabe „Erweitert“ der App), die SMS
„#AKTUALISIEREN“ von einer der SOS-Nummern.

## Sofortige Hinweise

Auf der Seite **Hinweise** des Portals kannst du eine Nachricht über Telegram (empfohlen) oder E-Mail
bekommen, zum Beispiel wenn:
- SOS gedrückt wird (mit Standort) oder das Handy einen möglichen Sturz bemerkt;
- eine Erinnerung nicht bestätigt wird oder ein Medikament zur Neige geht;
- der Akku unter die Schwelle fällt;
- sich ein Handy seit N Stunden nicht meldet, und danach, wenn es wieder erreichbar ist;
- ein Anruf gesperrt wird, eine verdächtige Nachricht ankommt oder eine Fernsteuerungs-App installiert
  wird;
- die SIM-Karte entfernt oder gewechselt wird, das Handy seit Stunden nicht benutzt wurde, die sichere
  Zone verlassen wird;
- die Person um Rückruf bittet („Rufst du mich an?“) oder mit Sprache auf eine Nachricht antwortet;
- auf dem Handy eine nötige Berechtigung fehlt (z. B. würde SOS nur die Wähltastatur öffnen), und wenn sie wieder da ist;
- die App wegen eines Fehlers beendet wurde (ab 0.21: Sie startet von selbst neu, der Hinweis sagt, wo es passiert ist).

Es gibt die Taste „Testnachricht senden“. Die Prüfung stiller Handys startet bei jeder Anfrage von
selbst, höchstens alle 10 Minuten. Wenn das Hosting es erlaubt, lohnt sich ein Cronjob:

```
*/10 * * * * php /pfad/semplicephone/index.php cron
```

## Weiteres

- **Echte Apps**: Das Handy sendet die Liste der installierten Apps, daher zeigt das Menü „Welche App“
  genau diese.
- **Frühere Versionen**: Die letzten 30 Veröffentlichungen jedes Handys lassen sich in den Editor laden
  und erneut veröffentlichen.
- **Kopieren**: Die Konfiguration eines Handys lässt sich auf ein anderes kopieren.
- **Absichtlich ausgeschaltete Handys**: Für jedes lässt sich der Hinweis „nicht erreichbar“
  abschalten. Ein Handy lässt sich auch aus dem Portal entfernen.

## Sicherheit

- Das Handy übernimmt nur Umschläge, die mit dem Schlüssel des Servers signiert sind und eine höhere
  `seq` haben als der zuletzt übernommene. Ein alter, erneut gesendeter Umschlag (Replay) wird
  ignoriert. Wird das Handy mit einem anderen Portal verbunden, beginnt der Zähler wieder bei null.
- Jedes Handy meldet sich mit einem zufälligen Geheimnis, das beim ersten Kontakt registriert wird
  (TOFU). Ohne dieses Geheimnis lässt sich die Konfiguration, die Telefonnummern enthält, nicht
  herunterladen, und es lassen sich keine Berichte senden.
- Wird ein Handy neu installiert oder ersetzt, im Reiter **Einstellungen** „Wurde das Telefon neu
  installiert oder ersetzt?“ öffnen: Das nächste Handy, das sich mit diesem Code verbindet, wird
  angenommen.
- Neues oder zurückgesetztes Handy mit neuem Code: im Panel öffnen, unter „Neues oder zurückgesetztes
  Telefon?“ das ersetzte wählen und **Ersetzen** drücken. Konfiguration (mit PIN), Name, Einstellungen,
  Verlauf, Meldungen und Sprachantworten gehen auf das neue über; das alte verschwindet aus der Liste.
- Geht `data/signing.key` verloren, muss der neue öffentliche Schlüssel auf jedem Handy neu eingegeben
  werden. Bewahre eine sichere Kopie auf.
- Nach 5 falschen Anmeldeversuchen (Passwort oder Code) von derselben Adresse wartet das Portal 15
  Minuten, bevor es weitere annimmt. Gezählt wird nach der IP-Adresse, die PHP sieht: Steht das Portal
  hinter einem Proxy oder CDN (zum Beispiel Cloudflare), kommen alle mit derselben Adresse an, und
  jemand könnte allen für 15 Minuten den Zugang sperren. Dann ist direktes Hosting besser.

### Bestätigung in zwei Schritten (freiwillig)

<p align="center"><img src="../../docs/images/portal-access-de.png" width="520" alt="Bestätigung in zwei Schritten einschalten"></p>

Auf der Seite **Anmeldung**: Zusätzlich zum Passwort fragt das Portal nach einem 6-stelligen TOTP-Code
aus einer Authentifizierungs-App (Aegis, 2FAS, Google oder Microsoft Authenticator…).
1. „Bestätigung in zwei Schritten einschalten“ drücken (eine `https://`-Adresse ist nötig).
2. Den QR-Code mit der App scannen oder den Schlüssel eintippen.
3. Den Code aus der App eingeben und „Bestätigen und einschalten“ drücken.
4. Die **8 Wiederherstellungscodes** aufbewahren, die erscheinen: Jeder gilt einmal und ersetzt den
   Code der App. Sie werden nicht wieder angezeigt; auf derselben Seite lassen sich neue erzeugen.

Die Uhr des Servers muss stimmen (Toleranz: 30 Sekunden). Handy und Wiederherstellungscodes verloren?
`data/admin.json` auf dem Server öffnen und den Eintrag `"totp"` entfernen: Es bleibt nur das Passwort.

## Berichte

Bei jeder Abfrage sendet das Handy: Akkustand, übernommene Version, Ergebnis der letzten Aktualisierung
und Ergebnisse der Erinnerungen (genommen / verschoben / nicht bestätigt). Das Portal zeigt sie auf der
Seite des Handys.
