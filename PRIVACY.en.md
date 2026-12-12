# Privacy policy – SemplicePhone

[Italiano](PRIVACY.md) · **English** · [Deutsch](PRIVACY.de.md) · [Français](PRIVACY.fr.md) · [Español](PRIVACY.es.md)

*Last updated: 12 December 2026 (0.27.0). The [Italian version](PRIVACY.md) is the reference text.*

SemplicePhone is a launcher (Home screen) for Android, free software distributed at no cost by
Francesco Sorzini. It has no ads, analytics or accounts and sends no data to the developer.

## Data used on the phone

| Data | What it is for | Does it leave the phone? |
|---|---|---|
| Contacts (name, number, photo) | call, SMS and video call tiles | no |
| Location | only when SOS is pressed, to give it to the emergency numbers | only to the SOS numbers (SMS or Messages app) and, if active, to the family member's portal |
| List of installed apps | choosing the app to put on a tile; recognising remote control apps (anti-scam alert) | only if remote management is on, to the family member's portal |
| Reminders and outcomes (taken, snoozed, not confirmed) | medicine alarms | only if remote management is on |
| Battery level, app version | low battery alert | only if remote management is on |
| Numbers of blocked calls | blocking unknown numbers (if turned on) | only if remote management is on, to the family member's portal |
| Photos chosen for tiles or reminders | family photos, photo of the medicine | no (photos uploaded from the portal are downloaded by the phone) |
| Calls received and made (number, type, time), noted by call screening; in the Advanced edition the system call log | "Missed calls" tile | no: they stay on the phone (last 3 days) |
| Unread messages (sender, app, text, from notifications) | "Unread messages" tile and badges (all editions) | no: they stay in the phone's memory, are not saved or sent to the portal |
| Backup copies of the configuration | going back to an earlier version, moving to a new phone | no; the exported file goes wherever the person exporting it saves it |
| Phone folders linked to the album | showing photos and videos on a tile | no: the phone only reads them locally, with permission given for each folder |
| Video messages from the family | showing them full screen | uploaded by the family member to their portal; the phone downloads them and deletes them once they have been watched and closed |
| Rescuers' card (medicines, allergies, notes) | showing it after SOS | yes, if filled in in the portal; it stays on the phone and in the portal |
| Voice replies to messages | letting the family hear them | yes, to the family's portal (last 30) |
| Sender of a suspicious message (not the text) | alerting the family | yes, if the alert is on |
| Location for the safe zone (Advanced edition) | leaving/returning alert | only when leaving and returning, to the portal |
| Errors that close the app (error type, place in the code, version) | telling the family the app closed by itself | only if remote management is on, to the family member's portal |
| Whether battery saving applies to the app | warning that reminders and alerts may be late | only if remote management is on |
| Movement (accelerometer) for falls | recognising a fall | no: it is analysed on the phone, only the alert goes to the portal |
| Camera image | "Magnifier" tile (enlarge and freeze the image) | no: it is not saved |
| Location for "Where am I?" | saying aloud where you are | to find the address the phone uses Android's service and, if it does not answer, OpenStreetMap (nominatim.openstreetmap.org); only the coordinates |
| Chosen news feed addresses | "News" tile | yes, the phone downloads the news from those addresses |
| Voice for app search | finding an app by saying its name | recognised by the phone's speech service (usually Google), outside SemplicePhone; the app only receives the text |
| Coordinates of the weather location | weather tile | yes, to the Open-Meteo service (open-meteo.com) to get the forecast; no personal data |
| Chosen radio stations | "Radio" tile | yes, the phone connects to the station's address to play it |

## Remote management (optional, off when installed)

If a family member turns it on, the phone connects to an address they choose: a portal that they
install and run on their own web space. The developer of SemplicePhone does not run it and receives
none of its data.

The phone sends to the portal:
- a random identifier of the phone;
- the data in the table marked "remote management";
- the phone's configuration (tiles, reminders, SOS) and the photos chosen on the phone, so the family
  member also sees changes made on the phone;
- which accesses are missing for active features (e.g. "Display over other apps"), to warn the family
  member;
- SOS alerts (with location), unconfirmed reminders and blocked calls;
- the location at the family member's request ("Where is it?"), only if allowed on the phone;
- the read receipt of family messages and the outcome of "Ring the phone".

From the portal the phone receives, signed, the messages written by the family member: they stay on
the phone until they are read.

If the family member enters the address of a calendar (iCal) in the portal, it is the portal that
reads it and turns the appointments of the next 14 days into reminders; the phone only receives the
reminders.

The phone can also connect to the portal by scanning a QR code: the page that opens only contains the
portal's address and its public key (non-secret data), and the phone still requires the PIN and a
confirmation. To block repeated attempts, the portal keeps for 15 minutes a fingerprint (hash) of the
IP address of anyone who gets the password or the sign-in code wrong.

The connection uses HTTPS. Received configurations must be signed with the portal's key. To stop
sending, just turn off "Remote management" or uninstall the app; data already sent is deleted from the
portal.

## Permissions

- Phone: to make calls.
- Send SMS (not in the Google Play edition, until Google approves the emergency exception): for the
  SOS text with the location, the low battery alert and "Call me?".
- Receive SMS (Advanced edition only): for the "#UPDATE" command from the SOS numbers.
- Contacts: for the tiles and to recognise contacts in call screening.
- Call screening (role chosen by the user): to block unknown numbers and for the list of missed calls.
- Call log (Advanced edition only): for the list of missed calls, including those from before installation.
- Display over other apps: for the "Home" button, if turned on.
- Foreground playback service: for the radio, which keeps playing with the screen off.
- Unencrypted connections (HTTP): only for radio stations that broadcast without HTTPS; remote
  management always uses HTTPS.
- Answer calls and phone state: for automatic answering of SOS numbers, if turned on (to answer
  and then show the call screen), and for the SOS cascade (to tell whether the call ended at once, so
  the next number is called).
- Location: for SOS, "Where am I?" and the safe zone.
- Camera: for the "Magnifier" tile.
- Microphone: for voice replies to family messages.
- High-rate motion sensors and "health" foreground service: for fall detection, if turned on.
- Modify system settings: for large text, screen timeout and brightness, if turned on.
- Background location (Advanced edition only): for the safe zone, if turned on.
- Install apps (Advanced edition only): to install SemplicePhone updates.
- Notifications and alarms: for reminders.
- "Do not disturb": to turn off silent mode.
- Device administrator: only if a family member turns it on, to block accidental changes.

All editions read notifications (badges and "Unread messages"), always and only on the phone.
Automatic sending of the SOS SMS is in the editions outside Google Play; on Google Play only if
Google approves the exception for emergencies.

## Children

The app is not intended for children.

## Contact

Questions: open an issue at
<https://github.com/francescosorzini-dev/SemplicePhone/issues>.
