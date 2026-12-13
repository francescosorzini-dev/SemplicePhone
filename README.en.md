# SemplicePhone

**The simple phone for grandparents.** An Android launcher with a few big tiles, SOS, reminders
and a web page where the family sets everything up from afar. Free, no ads, free software.

[![Latest release](https://img.shields.io/github/v/release/francescosorzini-dev/SemplicePhone?label=release)](../../releases/latest)
[![Build](https://github.com/francescosorzini-dev/SemplicePhone/actions/workflows/build.yml/badge.svg)](../../actions/workflows/build.yml)
[![License GPL-3.0](https://img.shields.io/badge/license-GPL--3.0-blue)](LICENSE)
![Android 10+](https://img.shields.io/badge/Android-10%2B-3DDC84?logo=android&logoColor=white)
![Languages](https://img.shields.io/badge/languages-en%20%C2%B7%20it%20%C2%B7%20de%20%C2%B7%20fr%20%C2%B7%20es-orange)

[Italiano](README.md) · **English** · [Deutsch](README.de.md) · [Français](README.fr.md) · [Español](README.es.md)

<p align="center">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1_home.png" width="260" alt="Home with big tiles, weather and missed calls">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3_reminder.png" width="260" alt="Full-screen reminder">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/6_home_button.png" width="260" alt="Home button over other apps">
</p>

**[⬇ Download the APK](../../releases/latest/download/SemplicePhone.apk)** · [How to install](#download-and-install) · [Family portal](#for-the-family-the-portal) · [Privacy](PRIVACY.en.md)

## For the person using it

- **A few big, clear tiles.** Each tile does one thing: call Maria, open WhatsApp, send an SMS,
  open a website. Large text, strong colours and a highly legible font.
- **SOS.** Just hold it: a cancellable countdown starts, then a call to the first family member
  (if there is no answer, the next one) and an SMS with the location to everyone.
- **Reminders for medicines and activities** (medicine, shower, shopping, appointments, card
  games…): full-screen alarm even on the lock screen, with a photo of the pill. It rings until
  someone presses "Taken" or "Done".
- **Appointments.** A tile shows the reminders read only, divided into Every day, Recurring, Today,
  Tomorrow, Day after tomorrow and Coming up (the family chooses the sections); a long press reads a
  line aloud. The spoken good morning says the day's appointments with the times in words
  and the weather from the chosen Weather tile ("Weather from").
- **Missed calls.** The tile shows who called and was not called back: tap the name to call back.
- **No getting lost.** A "Home" button stays visible inside other apps: one tap and you are back.
  Apps open on their first screen, not on the last page left half-way.
- **Search apps.** A tile opens search inside the launcher: type or say part of the name (even
  the initials, "gm" for Google Maps) and one tap opens the app.
- **Voice.** A long press reads a tile aloud, or the time on the clock. Before calling, the phone
  says "Calling Maria". Works with TalkBack too: every tile has a name to read, even those without text.
- **Weather, family photos and a bedside clock** while charging.
- **Safer, easier calls.** Unknown numbers can be blocked: only contacts and family get through.
  Automatic speakerphone, the phone says who is calling and, if a family member calls and nobody
  answers, it answers by itself on speakerphone (for someone who has fallen or cannot find the phone).
- **Messages from the family** full screen and read aloud, until someone taps "Got it".
- **Unread messages.** A tile lists unread SMS and WhatsApp messages: a tap opens the
  conversation, a long press reads it aloud.
- **WhatsApp and Telegram video calls** with one tap on the family member's photo.
- **Tools**: torch, magnifier (camera with zoom and freeze), "Where am I?" read aloud, "Call me?" to a
  family member, music from the phone's folders, news read aloud.
- **Against scams**: alert when a remote-control app is installed (AnyDesk, TeamViewer…; the family
  can allow the ones it uses and add others by name), links from
  strangers flagged and not openable, premium and foreign calls blocked, alert to the family on long
  calls with strangers.
- **Safety**: fall detection with "Are you OK?" and adjustable sensitivity, alerts for SIM removed and
  phone unused, extreme heat, safe zone (Advanced edition), rescuers' card on the SOS screen.
- **Comfort**: voice replies to family messages, pill stock, spoken good morning, loud calls, large text
  in all apps, a Home banner when internet is off or airplane mode is on (can be turned off); a box when a permission is missing (e.g. SOS would only open the dialer), with an alert to the family.
- **Home alerts that never move the tiles**: the lasting alerts (message, permission, battery, internet, Home)
  share one row at the top with the most important one and "+N", which opens the list when tapped; short
  alerts appear over the grid; with "hold to open" the tile itself shows a ring that fills up and, after a
  tap that was too short, a yellow border with "Hold it".
- **Album.** Uploaded photos plus the phone's folders (Camera, WhatsApp) change by themselves; a tap on a
  tap opens the photo full screen with big symbols only (‹ ›, slideshow, rotate, X at the top); it
  also turns with the phone; slideshow without buttons until touched; videos with ▶/❚❚ in the middle,
  ⏮, progress bar and volume; two-finger zoom if enabled on the tile.
- **Radio.** A tile with favourite stations: huge ▶/■, previous and next station, volume (symbols only).
- **Quiet night.** At night the phone does not ring, except for SOS numbers. In the evening, if the
  battery is low, it reminds aloud to put it on charge.
- **Against accidental touches**: tiles can be set to open only when held. High-contrast theme, or
  dark in the evening.
- **One way to use everything.** Every large screen has its title with symbol at the top and the X to
  close at the top right; colours have a meaning (red only for SOS, green for "yes", orange for "careful");
  purpose-drawn symbols instead of emoji, the same on the phone and in the portal. Optionally,
  single-colour app icons in the tile colour and all capital letters.
- **Backup** of the settings on the phone, exportable to a file and importable on a new phone, even
  without the portal.
- **Android's own SOS**: on many phones pressing the power button 5 times calls emergency services
  (Settings › Safety & emergency › Emergency SOS). Worth turning on.

<p align="center">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2_sos.png" width="200" alt="SOS countdown">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/4_editor.png" width="200" alt="Screen editor">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/5_tile.png" width="200" alt="Editing a tile">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/7_tools.png" width="200" alt="Tools page: torch, magnifier, Where am I?, Call me?, music, news">
</p>

## For the family: the portal

A single PHP file for your own web space ([`tools/remote-server`](tools/remote-server/README.en.md)).
From there you set up tiles, SOS and reminders with a visual editor and publish them to the phone.
Changes are signed: the phone only accepts those from its own portal.

<p align="center"><img src="docs/images/portal-en.png" width="720" alt="Portal editor"></p>

- **Alerts** on Telegram or email: SOS with location, unconfirmed reminder, low battery, phone
  out of contact, blocked calls.
- **Family photos** on call tiles, uploaded from the portal.
- **Video messages**: a short video from the portal appears full screen and starts by itself; it closes with
  the X at the top. If the file is too big for the hosting, the browser shrinks it before sending.
- **Guided setup at first start** (on the phone): simple questions (in the language of whoever sets it up) for a family
  member, the person themselves (with reading, touch and hearing tests, questions read aloud), a carer, or
  restore from portal, backup or template. Answers combine (poor eyesight + fragile memory…), the summary
  states conflicts with the advice, then permissions one at a time, PIN and a test SOS. It can be run
  again from the settings, also for one part only.
- **Ready-made layouts by situation** (independent, calls only, memory difficulties, poor eyesight, hard of
  hearing, shaky hands), from the settings and in the portal's guided setup.
- **Family calendar**: appointments from a Google, Outlook or iCloud calendar (iCal address) become
  reminders on the phone, also the evening before.
- **Guided setup in the portal**: a few questions (who they call, what they need, which medicines) and the screen is ready.
- **Message to the phone** (full screen, read aloud, with read receipt) and **"Ring the phone"** at full
  volume even on silent, to find it at home.
- **"Where is it?"**: phone location on request, only if allowed on the phone.
- **Weekly summary** every Monday and a "Last 7 days" card for each phone.
- **Changes made on the phone** (photos included) become the current version in the portal too,
  with a list of what changed; it flags missing permissions.
- **Version history**, copy a configuration from one phone to another.
- **QR pairing**: scan the portal's code with the phone camera, then PIN and confirmation.
- **Protected sign-in**: optional two-step verification (code from an authenticator app,
  recovery codes) and lockout after 5 wrong attempts.

Settings can also be changed on the phone: 5 quick taps (within 3 seconds) on the clock or on an empty
spot of the Home screen, then the PIN.

### Connecting the phone with a QR code

The portal's "Phones" page shows a QR code. Scan it with the camera of the phone to connect (or with
Google Lens), open the link and press "Connect to SemplicePhone". The phone asks for the settings PIN
and shows the site's name: it only connects after "Connect".

<p align="center">
  <img src="docs/images/portal-qr-en.png" width="430" alt="Pairing QR code in the portal">
  <img src="docs/images/portal-pair-en.png" width="180" alt="Page opened from the QR code on the phone">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/8_pair.png" width="180" alt="Confirming the connection on the phone">
</p>

### Protected sign-in to the portal

On the "Sign-in" page you can turn on two-step verification: after the password the portal asks for a
6-digit code from an authenticator app (Aegis, 2FAS, Google or Microsoft Authenticator…). When you turn
it on, it shows 8 recovery codes to keep. After 5 wrong attempts the portal waits 15 minutes. Details in
the [portal guide](tools/remote-server/README.en.md).

<p align="center"><img src="docs/images/portal-access-en.png" width="520" alt="Turning on two-step verification"></p>

## Download and install

### Which edition

| | **SemplicePhone** | **SemplicePhone Advanced** |
|---|---|---|
| Where | here (GitHub), F-Droid ³, Google Play ⁴ | only here (GitHub) |
| Download | [SemplicePhone.apk](../../releases/latest/download/SemplicePhone.apk) | [SemplicePhone-completo.apk](../../releases/latest/download/SemplicePhone-completo.apk) |
| Installed | from the phone's browser ² or from a store | with ADB from a computer |
| Home, SOS, reminders, ringer, battery, remote | ✅ | ✅ |
| Missed calls, unread badges, "Unread messages" tile | ✅ ¹ | ✅ |
| Missed calls also from before installation (system call log) | — ⁵ | ✅ |
| "#UPDATE" SMS command, safe zone (background location) | — | ✅ |
| Automatic update (silent with Device Owner) | from the browser or the store | ✅ |

¹ On Android 13 and later, notification access for an app downloaded from the browser has to be
unlocked once: Settings › Apps › SemplicePhone › ⋮ menu › "Allow restricted settings". Not needed
when installed from a store.

² Where Google has turned on enhanced fraud protection, Play Protect may block the installation: see
["App blocked to protect your device"](#app-blocked-to-protect-your-device).

³ Coming: see [Stores](#stores).

⁴ On Google Play, until Google approves the exception for emergency SMS, SOS calls and then opens
Messages already filled in (just press Send); reminder alarms have to be allowed once.

⁵ The list is built with "Call screening" (SemplicePhone chosen as the call screening app): it
holds the calls received from then on.

From 0.21 the editions share almost all features (the differences are in the table). Advanced also uses SMS reception, APK
installation, background location and the call log, which Google Play Protect blocks on apps
downloaded from the internet: that is why it is installed with ADB. All editions are signed with
the same key: you can switch from one to another by installing over it, without losing settings.

### Standard edition, step by step

1. On the phone, open the **SemplicePhone.apk** link and confirm the download.
2. **"Install unknown apps?"**: allow the browser to install apps. You only do this once.
3. **"App scan recommended"** (Play Protect): press **Scan app**. It appears for every new version,
   until Google knows that file.
4. If **"Harmful app blocked"** appears, it is a false positive caused by the SOS permissions (SMS,
   location, calls). Press **Install anyway**. The source code is right here, open to inspection.
   If instead **"App blocked to protect your device"** appears with only an "OK" button, read
   [the section below](#app-blocked-to-protect-your-device).
5. Open SemplicePhone: the **guided setup** starts (it can be skipped). It asks a few questions,
   requests the permissions one at a time and the PIN, and offers a test SOS.
6. Tap the banner "use SemplicePhone as Home screen".
7. To change something later: tap the clock or an empty spot of the Home screen (also between tiles)
   **5 times in a row, quickly**, enter the PIN, make the changes and press **Save**.

### "App blocked to protect your device"

This is Google Play Protect's *enhanced fraud protection*, active in a growing number of countries.
It blocks, **with no "Install anyway" option**, apps downloaded from a browser, messaging app or file
manager that declare certain sensitive permissions: receiving or reading SMS, **notification access**,
accessibility. These are the permissions used by banking trojans.

SemplicePhone declares notification access in the standard edition too (unread badges and the
"Unread messages" tile), and the Advanced edition also receives SMS: that is why the block can appear.
It does not mean anything harmful was found: the check looks at the permissions and where the file
came from, not at what the app does.

How to install:
1. **Turn off scanning just for the installation**: Play Store › profile icon › **Play Protect** ›
   gear at the top › turn off **"Scan apps with Play Protect"**.
2. Install the APK.
3. **Turn scanning back on straight away**, from the same menu.

Alternatively, from a computer with USB debugging: `adb install -r SemplicePhone.apk` (see
[Advanced edition](#advanced-edition-adb)). Later updates signed with the same key are generally not blocked.

Once the app is on F-Droid and Google Play, installing it from there avoids the block.

### "For your security, this setting is currently unavailable"

These are Android's *restricted settings*. They apply to apps installed from a downloaded file:
- from Android 13 they block notification access;
- from Android 15 also the **SMS** permissions, i.e. the SOS SMS and the battery alert.

How to unlock them:
1. try once to grant the permission, so the option appears;
2. go to SemplicePhone's **App info** (the editor has an "Open App info" button), tap **⋮** at the
   top right and choose **Allow restricted settings**;
3. go back to the editor and press "Grant permissions".

On some phones (OnePlus, Oppo, Realme with recent OxygenOS/ColorOS) the ⋮ menu is missing. Then, from
a computer:

```
adb shell appops set app.semplicephone ACCESS_RESTRICTED_SETTINGS allow
```

While the SMS permission stays blocked, SOS still works: the call starts and the screen shows
**"Send location"**, which opens Messages with recipients, text and location ready. The alert to
the portal (Telegram/email) goes out anyway over the internet.

### Advanced edition (ADB)

1. On the phone, turn on **Developer options → USB debugging**.
2. Connect the phone to the computer and accept the fingerprint. Then:

```
adb install -r SemplicePhone-completo.apk
adb shell appops set app.semplicephone ACCESS_RESTRICTED_SETTINGS allow
```

Later updates are installed by the app itself (Remote management → Check for updates), silently if it
is Device Owner.

### Stores

| | Edition | Status | Guide |
|---|---|---|---|
| **F-Droid** | SemplicePhone, the same APK signed by us (verified reproducible build) | waiting: F-Droid accepts apps at least 3 months old, to be submitted again from February 2027 | [`tools/fdroid`](tools/fdroid) |
| **Google Play** | SemplicePhone (play edition): same features; until Google approves the exception for emergency SMS, SOS opens Messages ready to send | in internal testing; then mandatory 14-day closed test | [`tools/play`](tools/play) |

All editions share the package name and the signing key: you can switch from one to another by
installing over it. If the app comes from a store, the in-app update turns off and the store updates it.

### From 2027

From January 2027 Google extends to all countries, gradually over several months, the requirement
that certified phones only install apps from verified developers, whatever the source (GitHub and
F-Droid too). SemplicePhone will be registered through the Play Console: the registration covers the
package name and signing key, so it also covers the APKs on this page. Without it, only Android's
advanced procedure or ADB would remain.

### Advanced protection (optional, Device Owner)

On a freshly reset phone with no accounts added:

```
adb shell dpm set-device-owner app.semplicephone/.admin.AdminReceiver
```

This unlocks:
- **Locks**: fixed Home, notification shade locked, no installs or uninstalls, no factory reset.
- **Permissions** granted automatically (not notification access).
- **Silent app updates**, Advanced edition only.
- **No screen lock**: it turns on and you are already on the Home screen.

Each option can be removed from Settings › Protection, including the Device Owner role.

## Languages and privacy

- App and portal in English, Italian, German, French and Spanish. The app follows the phone's
  language; Android 13+ can set one just for SemplicePhone. Family alerts come in the phone's
  language, or in the one chosen in the portal for that phone. To translate: [TRANSLATING.md](TRANSLATING.md).
- No account, no analytics, no data to the developer. With remote management, data only goes to
  the family's own portal: [PRIVACY.en.md](PRIVACY.en.md).

## For developers

Kotlin + Jetpack Compose, minSdk 29 / targetSdk 36, Atkinson Hyperlegible font (OFL). JSON config:
`assets/default_config.json` (default) → `filesDir/config.json` (local) → remote config signed with
Ed25519 (replaces the local one when a newer version arrives).

| | |
|---|---|
| **Home** | grid by pages (1–4 columns × 1–8 rows), w×h tiles, swipe between pages, Home key → page 1 |
| **Tiles** | `app` (package or roles `@dialer @sms @camera @gallery @browser`), `call`, `wa_video`, `tg_video`, `sms`, `url`, `shortcut`, `clock`, `sos`, `weather`, `photos`, `missed_calls`, `search`, `messages`, `radio`, `torch`, `magnifier`, `where`, `call_me`, `music`, `news`, `agenda` |
| **Contacts** | picked from the address book, round photo (or initials) or full-tile photo, direct call with `CALL_PHONE` |
| **Apps from the start** | tapping a tile restarts the app from its first screen (chat list, messages…), not the last page seen; set for the whole phone and per tile |
| **SOS** | long press → cancellable countdown → SMS with location to all numbers → call to the first; if the call ends within 60 seconds, the next number once |
| **Badges** | missed calls and unread messages on app tiles (notification access) |
| **Protected ringer** | silent mode and low volume go back to the chosen level, alarms too |
| **Battery** | Home alert and SMS to SOS numbers below the threshold, once per discharge |
| **Reminders** | medicines and activities (shower, shopping, appointment, cards…), recurring or on one date, with symbol and photo; full-screen alarm even on the lock screen, "Taken"/"Done" / snooze, repeats until confirmed, outcome log |
| **Calls** | blocking of unknown numbers (system call screening: address book, SOS and tiles get through), automatic speakerphone and maximum volume |
| **Voice** | long press: the tile is read aloud; spoken confirmation before calling or opening ("Calling Maria") |
| **Weather and photos** | weather tile (Open-Meteo, no account) and a tile with family photos that change, chosen on the phone or uploaded from the portal |
| **Bedside** | while charging: big clock at low brightness after one minute without touches |
| **Missed calls** | tile with who called and was not called back (last 3 days), call back in one tap; from "Call screening" (in Advanced from the system log), without it opens the call log |
| **"Home" button** | over other apps ("Display over other apps" permission): one tap goes back Home; drag to move it, hidden during calls; can be excluded for single tiles (games, full-screen apps) |
| **Editor** | protected by PIN (PBKDF2, lock after 5 errors); draft applied only after validation; draggable tiles; guided shortcuts; export/import to file |
| **Remote** | Ed25519-signed envelope, anti-replay, settable PIN, check every 15 min (ETag), "#UPDATE" SMS, urgent events, "Where is it?" (location on request, with consent on the phone); portal with visual editor (also sees changes made on the phone, photos included), Telegram/email alerts, weekly summary, missing-permission warnings, version history, QR pairing (`semplicephone://pair` link, always with PIN and confirmation), optional TOTP two-step verification and attempt lockout: [`tools/remote-server`](tools/remote-server/README.en.md) |
| **Updates** | `update.json` + SHA-256 check + PackageInstaller |

### Build

- Every push to `main` runs CI: debug APK as artifact, unit tests and an R8 release build as a check.
- Full checklist for every release (GitHub, portal, F-Droid, Play, documentation): [RELEASING.md](RELEASING.md) (in Italian).
- Signed release: the key and GitHub secrets are created once with
  [`tools/release/new-keystore.ps1`](tools/release/new-keystore.ps1). Then, for each version:
  1. in `app/build.gradle.kts` update `versionName` and raise `versionCode` by 10;
  2. add `fastlane/metadata/android/*/changelogs/<versionCode>.txt`;
  3. run the **release** workflow with the same version.

  The GitHub Release will contain the signed APKs, the Play AAB, the `update.json` files and `index.php`.
  The workflow also checks that the build is reproducible.
- Locally: `./gradlew assembleStandardDebug testStandardDebugUnitTest` (JDK 21, Android SDK 37; target 36).
- Automated tests: **checks** (emulator Android 10, 14 and 16, standard and play editions, plus the portal and the text test in 5 languages with large font), **tablet** (Home and SOS in landscape and portrait, Android 16 and 17), **preflight** (every edition in release, permissions per edition, reproducible build) and **upgrade** (update from an old version, R8-shrunk release build); they start by themselves on `vX.Y` branches. **smoke** (full run of the Advanced edition) starts with a push to the `smoke-run` branch.

Defaults can be overridden with `-P` or in `gradle.properties`: `semplice.remoteUrl`,
`semplice.remotePubkey`, `semplice.updateUrl`.

### Tile model

```json
{ "id": "t1", "col": 0, "row": 1, "w": 2, "h": 1,
  "type": "app | call | wa_video | tg_video | sms | url | shortcut | clock | sos | weather | photos | missed_calls | search | messages | radio | torch | magnifier | where | call_me | music | news | agenda",
  "target": "package | @role | number | https://… | package/shortcutId",
  "label": "Phone",
  "icon": { "kind": "auto | app | symbol | photo | none", "ref": "phone | contact:<lookupKey>" },
  "color": "#1F4FA8", "body": "SMS text",
  "stations": [{ "name": "Radio", "url": "https://…/stream.mp3" }] }
```

A config with tiles outside the grid, overlapping, duplicate ids or invalid times is rejected and the
last valid one stays in use. The app, the PHP server and the unit tests apply the same validation.

### Known limits

- **Play Protect**: where enhanced fraud protection is active, the APK downloaded from the browser can
  be blocked because of notification access (see above). F-Droid and Google Play solve this.
- **WhatsApp video call**: uses the contact's data row, which WhatsApp does not document. If it is
  missing, the chat opens.
- **Notification shade and system settings**: can only be locked with Device Owner.
- **Badges**: need "Notification access", granted by hand (not even the Device Owner can grant it).
- **SOS cascade**: if voicemail answers, the call does not end quickly, so the next number is not called.
- **Check every 15 minutes**: the minimum Android allows; in deep battery saving (Doze) it can slip.
  To apply at once: "Update now" or the "#UPDATE" SMS.

Milestones are in the [Italian README](README.md#milestone).

## License

Free software, Copyright (C) 2026 Francesco Sorzini:
- **Android app**: [GPL-3.0-or-later](LICENSE).
- **Portal** (`tools/remote-server`): [AGPL-3.0-or-later](tools/remote-server/LICENSE).

Anyone who modifies and redistributes it, or offers the portal to others over a network, must publish
the source code under the same license. Third-party components and notices in [`NOTICE.md`](NOTICE.md).
The SOS button contacts the numbers you set and does not replace emergency services (112 in Europe).
