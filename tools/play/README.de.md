# Veröffentlichen bei Google Play

[Italiano](README.md) · [English](README.en.md) · **Deutsch** · [Français](README.fr.md) · [Español](README.es.md)

Bei Play erscheint die **Play-Ausgabe** (Flavor `play`). Sie gleicht der Standardausgabe bis auf
drei Punkte (ab 0.21 sind die Funktionen gleich):
- **sie sendet keine SMS von selbst**: Die Richtlinie von Play behält die Berechtigung den
  Standard-SMS-Apps vor. Beim SOS startet der Anruf, danach zeigt der Bildschirm „STANDORT
  SENDEN“, das „Nachrichten“ bereits ausgefüllt öffnet;
- **Erinnerungen mit `SCHEDULE_EXACT_ALARM`** statt `USE_EXACT_ALARM`, das Play Weckern und
  Kalendern vorbehält. Ab Android 14 muss „Wecker und Erinnerungen“ erlaubt werden; der Editor
  der Erinnerungen fragt danach;
- **verpasste Anrufe über die „Anrufprüfung“**, wie in der Standardausgabe ab 0.21: Die
  Anrufliste des Systems (`READ_CALL_LOG`) gibt es nur in der Ausgabe „Erweitert“ auf GitHub. Der
  Zugriff auf Benachrichtigungen (Punkte, Vorlesen, verdächtige Links) ist wie in den anderen
  Ausgaben vorhanden;
- **keine Aktualisierung in der App**: Play aktualisiert.

Gleicher Paketname (`app.semplicephone`) und gleicher Schlüssel wie die anderen Ausgaben: Wer das
APK von der Website hat, kann zu Play wechseln und zurück, ohne die Einstellungen zu verlieren.

Jede GitHub-Version enthält `SemplicePhone-play-X.Y.Z.aab`, bereits mit unserem Schlüssel
signiert: Diese Datei wird hochgeladen (Seite der Version › *Assets*).

Alles geht auch vom Handy aus: Die Play Console läuft im Browser und `pepk` läuft in
[Termux](https://f-droid.org/packages/com.termux/) (`pkg install openjdk-21`,
`termux-setup-storage`).

## 1. Entwicklerkonto

1. <https://play.google.com/console/signup>: **privates** Konto, einmalig 25 USD,
   Ausweisdokument und Bestätigung der Telefonnummer. Entwicklername und Kontakt-E-Mail sind
   öffentlich.
2. Bei privaten Konten, die nach dem 13. November 2023 erstellt wurden, braucht es vor der
   Produktion einen **geschlossenen Test mit mindestens 12 angemeldeten Testern an 14 Tagen am
   Stück** ([Anforderungen](https://support.google.com/googleplay/android-developer/answer/14151465)).
   Wer sich vorher abmeldet, setzt seine eigene Tageszählung zurück. Familie und Freunde mit
   Google-Konto sind ideal: Sie nehmen die Einladung an, installieren die App aus Play und
   behalten sie.

Die Registrierung der App bei Play gilt auch für die **Entwicklerverifizierung für Android**, die
Google ab Januar 2027 auf alle Länder ausweitet: Mit demselben Signaturschlüssel deckt sie auch
die APKs von GitHub ab. Prüfe in der Console, dass das Paket als registriert angezeigt wird.

## 2. App und Signaturschlüssel anlegen (einmalig)

1. Console › **App erstellen**: Name „SemplicePhone“, Standardsprache **Italienisch**, Typ
   „App“, „Kostenlos“, Erklärungen bestätigen. Wird der **Paketname** abgefragt, genau
   `app.semplicephone` eingeben.

   > Der Paketname einer App bei Play lässt sich nie mehr ändern: Ist er falsch (zum Beispiel ein
   > `com.irgendwas.myapp` zum Ausprobieren), lehnt Play das AAB mit „Das Paket … muss den Namen
   > … haben“ ab. Die nie veröffentlichte App löschen (Einstellungen › Erweiterte Einstellungen ›
   > App löschen) und eine neue anlegen.

2. **Play App-Signatur**
   ([Anleitung](https://support.google.com/googleplay/android-developer/answer/9842756)), **vor
   dem ersten AAB**: Testen › Interner Test › Release erstellen › App-Signatur › *Anderen
   Schlüssel verwenden* › **Schlüssel aus Java-Keystore exportieren und hochladen**.
   - `pepk.jar` und den Verschlüsselungsschlüssel (`encryption_public_key.pem`) aus der Console
     herunterladen.
   - Im Ordner mit dem Keystore von SemplicePhone ausführen:

     ```
     java -jar pepk.jar --keystore=SemplicePhone-release.jks --alias=semplicephone \
       --output=semplicephone-key.zip --include-cert --rsa-aes-encryption \
       --encryption-key-path=encryption_public_key.pem
     ```

     `pepk` fragt die beiden Passwörter (Keystore und Schlüssel) **im Terminal** ab: von Hand
     starten, nicht aus einem Skript, das sie übergibt.
   - `semplicephone-key.zip` hochladen.

   So signiert Play mit demselben Schlüssel wie die APKs der Website. Vorher sicherheitshalber
   prüfen, dass es der richtige Keystore ist:
   `keytool -list -v -keystore SemplicePhone-release.jks -alias semplicephone`.

> Ohne diesen Schritt erzeugt Play einen eigenen Schlüssel. Nutzer müssten dann das APK der
> Website deinstallieren, um zu Play zu wechseln, und umgekehrt, und die Registrierung für die
> Entwicklerverifizierung würde die APKs von GitHub nicht abdecken.

## 3. Store-Eintrag (Nutzerzahl erhöhen › Präsenz im Store › Store-Einträge › Haupteintrag)

Die Texte für Play stehen in [`listing/<Sprache>/`](listing): Es sind die von F-Droid, angepasst
an die Play-Ausgabe (SOS mit „Standort senden“, „Verpasste Anrufe“ und „Nachrichten“ öffnen die
Apps des Handys, keine Markierung verdächtiger Links). Standardsprache `it-IT`; danach `en-US`,
`de-DE`, `fr-FR`, `es-ES` über „Übersetzungen verwalten“.

| Feld | Datei |
|---|---|
| App-Name (max. 30) | `listing/<Sprache>/title.txt` |
| Kurzbeschreibung (max. 80) | `listing/<Sprache>/short_description.txt` |
| Vollständige Beschreibung (max. 4000) | `listing/<Sprache>/full_description.txt` |
| Symbol 512×512 | `fastlane/metadata/android/<Sprache>/images/icon.png` |
| Vorstellungsgrafik 1024×500 | `fastlane/metadata/android/<Sprache>/images/featureGraphic.png` |
| Screenshots Smartphone (8) | `listing/<Sprache>/images/phoneScreenshots/1_home.png` … `8_pair.png` |

Vom Handy aus über die Adressen von `raw.githubusercontent.com` herunterladen, zum Beispiel
<https://raw.githubusercontent.com/francescosorzini-dev/SemplicePhone/main/tools/play/listing/de-DE/full_description.txt>.
Die Beschreibungen verwenden `<b>`, `<ul>`, `<li>`, was Play akzeptiert.

Die Screenshots für Play entstehen mit der Play-Ausgabe (Workflow **screenshots** mit Ausgabe
„play“, siehe [tools/screenshots](../screenshots/README.md)). Die in `fastlane/` stammen aus der
Standardausgabe: Sie zeigen die Liste der verpassten Anrufe und die automatische SMS beim SOS,
die es bei Play nicht gibt.

- **Store-Einstellungen**: Kategorie **Personalisierung**, Tags Launcher und Bedienungshilfen,
  Kontakt-E-Mail (Pflicht und öffentlich).
- **Datenschutzerklärung** (eine einzige Adresse; die englische verweist auf die anderen
  Sprachen): <https://github.com/francescosorzini-dev/SemplicePhone/blob/main/PRIVACY.en.md>

## 4. App-Inhalte (Richtlinien › App-Inhalte)

- **Einstufung des Inhalts**: IARC-Fragebogen, Kategorie „Dienstprogramm“; keine sensiblen
  Inhalte.
- **Zielgruppe**: 18+. Nicht für Kinder gedacht.
- **Werbung**: nein.
- **App-Zugriff**: Alles ist ohne Anmeldung erreichbar. Angeben, dass sich die Einstellungen mit
  5 schnellen Tippern auf die Uhr (oder eine freie Stelle des Startbildschirms) öffnen und die PIN
  beim ersten Aufruf gewählt wird.
- **Gesundheits-Apps**
  ([Erklärung](https://support.google.com/googleplay/android-developer/answer/14738291),
  [Richtlinie](https://support.google.com/googleplay/android-developer/answer/13996823)): die
  Funktionen angeben, ohne sie als Medizinprodukt darzustellen: von der Familie eingetragene
  Medikamentenerinnerungen, Sturzerkennung mit Anruf bei der Familie, Notfallkarte. Kein Zugriff
  auf Health Connect.
- **Behörden- / Finanz- / Nachrichten-Apps**: nein (die Kachel mit den Schlagzeilen liest von der
  Familie gewählte Quellen, es ist keine Nachrichten-App).

### Datensicherheit ([Anleitung](https://support.google.com/googleplay/android-developer/answer/10787469))

Daten verlassen das Handy **nur, wenn** ein Angehöriger die Fernverwaltung einschaltet, und zwar
zu dessen eigenem Server (nicht zum Entwickler). Sicherheitshalber als erhoben und freiwillig
angeben:

| Typ | Erhoben | Geteilt | Zweck | Freiwillig |
|---|---|---|---|---|
| Standort › Genauer Standort (SOS und „Wo ist es?“ auf Wunsch des Angehörigen, in der Play-Ausgabe nie im Hintergrund) | ja | nein | App-Funktionen | ja |
| Gesundheit und Fitness › Gesundheitsinformationen (Ergebnisse der Medikamentenerinnerungen, möglicher Sturz) | ja | nein | App-Funktionen | ja |
| Audio › Sprachaufnahmen (Sprachantworten auf Nachrichten der Familie) | ja | nein | App-Funktionen | ja |
| Fotos und Videos › Fotos (auf dem Handy gewählte Fotos für Kacheln und Erinnerungen, an das Portal gesendet) | ja | nein | App-Funktionen | ja |
| App-Informationen und -Leistung › Sonstiges (Akku, Version, fehlende Berechtigungen, Energiesparen) | ja | nein | App-Funktionen | ja |
| App-Informationen und -Leistung › Absturzprotokolle (Fehler, der die App beendet hat, ab 0.21) | ja | nein | App-Funktionen | ja |
| App-Aktivitäten › Installierte Apps | ja | nein | App-Funktionen | ja |
| App-Aktivitäten › Sonstige Aktionen (Ergebnisse der Erinnerungen, möglicher Sturz, SIM gewechselt, Handy nicht benutzt, Lesebestätigung) | ja | nein | App-Funktionen | ja |
| Geräte- oder andere IDs (zufällige ID) | ja | nein | App-Funktionen | ja |
| Telefon › Anrufliste (gesperrte unbekannte Nummern, nur wenn die Sperre aktiv ist) | ja | nein | App-Funktionen | ja |

- Daten bei der Übertragung verschlüsselt: **ja** (nur HTTPS).
- Löschanfrage: **ja**; Fernverwaltung ausschalten oder App deinstallieren; die Daten werden aus
  dem Portal gelöscht.
- Kontakte: nur auf dem Handy verwendet, **nicht** erhoben.
- Bewegung (Beschleunigungssensor): nur auf dem Handy ausgewertet; hinaus geht nur der
  Sturzhinweis, bereits in „Sonstige Aktionen“ enthalten.
- Sprachsuche: erkennt der Sprachdienst des Handys, nicht SemplicePhone.
- Wetter: Die Wetterkachel fragt Open-Meteo nur nach den Koordinaten des vom Angehörigen
  gewählten Orts, ohne ID; keine Angabe nötig (keine Nutzerdaten).
- Familien-/Tablettenfotos aus dem Portal, Notfallkarte, Kalender: Sie kommen vom Portal des
  Angehörigen auf das Handy, nicht vom Handy.
- Sicherungskopien: bleiben auf dem Handy; den Export startet der Nutzer (Dateiauswahl des
  Systems).

### Erklärungen zu Berechtigungen

Die Videos für die Dienste im Vordergrund liegen in [`videos/`](videos) (`fgs-radio.mp4`,
`fgs-fall.mp4`, Play-Ausgabe auf Englisch): als „Nicht gelistet“ auf YouTube hochladen und den Link
einfügen. Neu erstellt werden sie mit dem Workflow **fgs-videos** (`tools/screenshots/fgs-videos.sh`).

Offizielle Anleitung für Dienste im Vordergrund und Vollbildbenachrichtigungen:
<https://support.google.com/googleplay/android-developer/answer/13392821>

| Berechtigung | Was schreiben |
|---|---|
| Vollbildbenachrichtigungen (`USE_FULL_SCREEN_INTENT`) | „Weckerfunktion: Erinnerungen (Medikamente und Aktivitäten) klingeln im Vollbild auch bei gesperrtem Handy, wie ein Wecker, und bleiben, bis die Person bestätigt. Auch das „Geht es dir gut?“ der Sturzerkennung erscheint im Vollbild, damit die Person antworten kann, bevor das SOS startet.“ |
| Exakte Wecker (`SCHEDULE_EXACT_ALARM`) | Meist keine Erklärung nötig. Falls verlangt: „Vom Nutzer zu einer genauen Uhrzeit eingestellte Erinnerungen“. |
| Geräteadministrator / Device Owner | „Freiwillig, von einem Angehörigen per ADB eingeschaltet, um versehentliches Deinstallieren und Ändern auf dem Handy eines älteren Menschen zu verhindern. Nie automatisch.“ |
| Rolle „Anrufprüfung“ (`CallScreeningService`) | Keine sensible Berechtigung: Die Rolle wird im Systemdialog erteilt. Im Eintrag: „sperrt Anrufe von Nummern, die nicht im Adressbuch stehen, um ältere Menschen vor Telefonbetrug zu schützen“. |
| Über anderen Apps einblenden (`SYSTEM_ALERT_WINDOW`) | Keine Erklärung: besonderer Zugriff, den der Nutzer in den Einstellungen erteilt. Im Eintrag: „Start-Taste über anderen Apps, damit ein älterer Mensch immer zum einfachen Bildschirm zurückfindet; freiwillig, vom Angehörigen eingeschaltet“. |
| Anrufe annehmen (`ANSWER_PHONE_CALLS`) und Telefonstatus (`READ_PHONE_STATE`) | „Freiwillig: nimmt Anrufe der von der Familie festgelegten Notfallnummern selbst mit Freisprechen an, für einen älteren Menschen, der gestürzt ist oder das Handy nicht findet. Beim SOS zeigt der Telefonstatus, ob der Anruf sofort endete, damit der nächste Angehörige angerufen wird.“ |
| Anrufliste (`READ_CALL_LOG`) | **Nicht vorhanden** (Standard-Telefon-Apps vorbehalten; nur in der Ausgabe „Erweitert“ auf GitHub): Die Liste der verpassten Anrufe erstellt SemplicePhone über die Rolle „Anrufprüfung“, sie bleibt auf dem Handy. Die Prüfung beim Veröffentlichen stoppt das AAB, falls die Berechtigung auftaucht. |
| Dienst im Vordergrund „Medienwiedergabe“ (`FOREGROUND_SERVICE_MEDIA_PLAYBACK`) | Erklärung der Dienste im Vordergrund: Typ „Medienwiedergabe“. „Kachel Radio: Der ältere Mensch hört einen Radiosender als Stream, der bei ausgeschaltetem Bildschirm weiterläuft; er stoppt mit der Stopp-Taste, über die Benachrichtigung oder bei einem eingehenden Anruf.“ Nötig ist ein kurzes Video des laufenden Radios mit Benachrichtigung. |
| Dienst im Vordergrund „Gesundheit“ (`FOREGROUND_SERVICE_HEALTH`, `HIGH_SAMPLING_RATE_SENSORS`) | Erklärung der Dienste im Vordergrund: „Sturzerkennung: Der Beschleunigungssensor erkennt einen Sturz und fragt die Person, ob alles in Ordnung ist; ohne Antwort startet das SOS. Nur aktiv, wenn von der Familie gewählt.“ Video von „Alles in Ordnung?“. |
| Kamera, Mikrofon (`CAMERA`, `RECORD_AUDIO`) | Keine besondere Erklärung: Lupe und Sprachantworten, beim ersten Gebrauch abgefragt. |
| Rolle Anrufweiterleitung (`CallRedirectionService`) | Keine Berechtigung: von der Familie gewählte Sperre teurer und ausländischer Anrufe. |
| `WRITE_SETTINGS` | Besonderer Zugriff, vom Nutzer erteilt: große Schrift, Bildschirmzeit und Helligkeit. |
| Klartext-Datenverkehr (`usesCleartextTraffic` über `network_security_config`) | Keine Erklärung. Nur für Radiosender nötig, die über HTTP senden; Konfiguration und Portal bleiben nur HTTPS. |
| Zugriff auf „Bitte nicht stören“ | „Schaltet den Klingelton wieder ein, wenn der ältere Mensch das Handy versehentlich stumm stellt; nur in den PIN-geschützten Einstellungen einschaltbar.“ |

## 5. Veröffentlichen

1. **Testen › Interner Test** (bis zu 100 Tester, keine lange Prüfung): Release erstellen, AAB
   hochladen, Release-Name = Version (z. B. `0.20.1`), Versionshinweise, **Speichern und
   veröffentlichen**. Im Reiter **Tester** eine E-Mail-Liste hinzufügen und den **Link zur
   Teilnahme** kopieren: Wer ihn öffnet, nimmt an und installiert aus Play. Hat das Handy schon
   das APK von GitHub, aktualisiert Play es ohne Deinstallation (gleicher Schlüssel).
2. **Testen › Geschlossener Test**: Track anlegen, Tester hinzufügen (E-Mail-Liste oder eine
   Google Gruppe) und zur Prüfung einreichen. Das AAB nicht erneut hochladen: im Release **Aus
   Bibliothek hinzufügen** wählen und das bereits hochgeladene nehmen, oder das Release des
   internen Tests **übernehmen**.
3. Nach bestandener Prüfung den Testern den **Teilnahmelink** des Tracks schicken: Jeder nimmt an
   und installiert die App aus Play. Ab dem Tag mit mindestens 12 Teilnehmern laufen die 14 Tage.
4. Nach 14 Tagen am Stück **Dashboard › Zugriff auf Produktion beantragen**: Fragen zum Test (wie
   du die Tester gefunden hast, was sie gemeldet haben), zur App und zu Änderungen. Prüfung
   meist innerhalb von 7 Tagen.
5. **Produktion**: das Release des Tests übernehmen, Länder wählen und einreichen. Erste Prüfung:
   von einigen Tagen bis zu zwei Wochen.

Meldungen, die auftauchen können:
- **„Der Versionscode N wurde bereits verwendet“**: Jeder `versionCode` lässt sich pro App nur
  einmal hochladen, in jedem Track. Für einen anderen Track: *Aus Bibliothek hinzufügen* oder
  übernehmen.
- **„Dieses App Bundle enthält nativen Code und du hast keine Debug-Symbole hochgeladen“**: nur
  ein Hinweis (der native Code stammt aus Bibliotheken). Man kann trotzdem veröffentlichen;
  Absturzberichte innerhalb der Bibliotheken sind schlechter lesbar.

Aktualisierungen: Bei jeder Version das neue `.aab` einmal hochladen (der `versionCode` ist schon
+10) und von Track zu Track übernehmen. Text „Neuerungen“: `changelogs/<versionCode>.txt`, in
allen Sprachen.

## 6. Über die API veröffentlichen (Eintrag und AAB automatisch)

Der Workflow **play** (Actions › play › Run workflow) aktualisiert den Eintrag in den 5 Sprachen
von selbst (Texte und Screenshots aus `listing/`, Symbol und Vorstellungsgrafik aus `fastlane/`)
und lädt, wenn eine Version angegeben ist, das AAB dieser Version mit den Hinweisen „Neuerungen“
in den gewählten Track. Er nutzt die offizielle Google-Play-API über *fastlane supply*.

Einrichtung, einmalig (besser am Computer):
1. [Google Cloud Console](https://console.cloud.google.com/projectcreate): ein Projekt anlegen (z. B.
   „semplicephone-play“), mit demselben Google-Konto wie die Play Console.
2. Im Projekt die [Google Play Android Developer API](https://console.cloud.google.com/apis/library/androidpublisher.googleapis.com)
   aktivieren.
3. [Dienstkonten](https://console.cloud.google.com/iam-admin/serviceaccounts) › **Dienstkonto
   erstellen**: Name „github-play“, keine Rolle. Die Adresse notieren
   (`github-play@….iam.gserviceaccount.com`).
4. Das Dienstkonto öffnen › **Schlüssel** › **Schlüssel hinzufügen** › **Neuen Schlüssel
   erstellen** › JSON: Eine `.json`-Datei wird heruntergeladen. Sie ist ein Zugangsschlüssel: nicht
   per E-Mail oder Chat verschicken.
5. Play Console › **Nutzer und Berechtigungen** › **Neue Nutzer einladen**: die Adresse aus Schritt
   3; unter **App-Berechtigungen** SemplicePhone mit „In Test-Tracks veröffentlichen“, „Präsenz im
   Store verwalten“, „App-Entwürfe bearbeiten und löschen“ und „In Produktion veröffentlichen…“
   hinzufügen. **Nutzer einladen**. Ohne die Berechtigung für App-Entwürfe scheitert das Speichern
   des Eintrags, solange die App nicht in Produktion ist, mit „The caller does not have
   permission“.
6. GitHub › Repository › **Settings** › **Secrets and variables** › **Actions** › **New repository
   secret**: Name `PLAY_SERVICE_ACCOUNT_JSON`, Wert = der gesamte Inhalt der `.json`-Datei. Danach
   die Datei vom Computer löschen (oder geschützt aufbewahren).

Benutzung: **Actions › play › Run workflow**:
- *listing* an → aktualisiert den Eintrag;
- *version* (z. B. `0.20.1`) → lädt das AAB hoch; *track* `internal` (interner Test), `alpha`
  (geschlossener Test) oder `production`; *status* `draft`, um es als Entwurf zu lassen.

Die Berechtigungen des Dienstkontos können bis zu einem Tag brauchen: Antwortet der erste Lauf mit
„The caller does not have permission“, später erneut versuchen.

Nicht über die API: App-Inhalte (Datensicherheit, Erklärungen, Videos) und der Antrag auf Zugriff
auf die Produktion bleiben in der Console.

## Anforderungen, die sich ändern

- **Ziel-API**: Ab August 2026 müssen neue Apps und Updates `targetSdk` 36 haben (eingestellt).
- **Berechtigungsrichtlinie**: Lehnt eine Prüfung eine Berechtigung ab, nennt die Console sie.
  In `app/src/play/AndroidManifest.xml` entfernen; der Release-Workflow prüft, dass sie nicht
  zurückkommt.
