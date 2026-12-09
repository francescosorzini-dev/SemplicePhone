# Publishing on Google Play

[Italiano](README.md) · **English** · [Deutsch](README.de.md) · [Français](README.fr.md) · [Español](README.es.md)

Play gets the **play edition** (flavor `play`). It is the same as the standard one except for three
points (from 0.21 the features are the same):
- **it does not send SMS by itself**: Play's policy reserves the permission for default SMS apps.
  During SOS the call starts, then the screen shows "Send location", which opens Messages already
  filled in;
- **reminders use `SCHEDULE_EXACT_ALARM`** instead of `USE_EXACT_ALARM`, which Play reserves for
  alarm clocks and calendars. From Android 14 "Alarms & reminders" must be allowed, and the
  reminder editor asks for it;
- **missed calls from "Call screening"**, as in the standard edition from 0.21: the system call
  log (`READ_CALL_LOG`) is only in the Advanced edition on GitHub. Notification access (unread dots,
  messages read aloud, suspicious links) is present as in the other editions;
- **no in-app update**: Play updates the app.

Same package name (`app.semplicephone`) and same key as the other editions: whoever has the APK
from the website can move to Play and back without losing the settings.

Every GitHub release contains `SemplicePhone-play-X.Y.Z.aab`, already signed with our key: that is
the file to upload (release page › *Assets*).

Everything can be done from a phone too: Play Console works in the browser and `pepk` runs in
[Termux](https://f-droid.org/packages/com.termux/) (`pkg install openjdk-21`,
`termux-setup-storage`).

## 1. Developer account

1. <https://play.google.com/console/signup>: **personal** account, 25 USD one-off, identity
   document and phone verification. The developer name and contact email are public.
2. For personal accounts created after 13 November 2023, production requires a **closed test
   with at least 12 testers opted in for 14 consecutive days**
   ([requirements](https://support.google.com/googleplay/android-developer/answer/14151465)).
   Whoever leaves early resets their own day count. Family and friends with a Google account are
   perfect: they accept the invitation, install the app from Play and keep it.

Registering the app on Play also counts for the **Android developer verification** that Google
extends to all countries from January 2027: with the same signing key it also covers the GitHub
APKs. Check in the Console that the package shows as registered.

## 2. Creating the app and the signing key (once)

1. Console › **Create app**: name "SemplicePhone", default language **Italian**, type "App",
   "Free", accept the declarations. If you are asked for the **package name**, type exactly
   `app.semplicephone`.

   > An app's package name on Play can never be changed: if it is wrong (for example a test
   > `com.something.myapp`), Play rejects the AAB with "The package … must have the name …".
   > Delete the never-published app (Settings › Advanced settings › Delete app) and create a new
   > one.

2. **Play App Signing**
   ([guide](https://support.google.com/googleplay/android-developer/answer/9842756)), **before
   uploading the first AAB**: Test › Internal testing › Create release › app signing › *Use a
   different key* › **Export and upload a key from Java keystore**.
   - Download `pepk.jar` and the encryption key (`encryption_public_key.pem`) from the Console.
   - In the same folder as the SemplicePhone keystore run:

     ```
     java -jar pepk.jar --keystore=SemplicePhone-release.jks --alias=semplicephone \
       --output=semplicephone-key.zip --include-cert --rsa-aes-encryption \
       --encryption-key-path=encryption_public_key.pem
     ```

     `pepk` asks for the two passwords (store and key) **from the terminal**: run it by hand, not
     from a script that feeds them in.
   - Upload `semplicephone-key.zip`.

   This way Play signs with the same key as the website APKs. Beforehand, to be safe, check that
   the keystore is the right one:
   `keytool -list -v -keystore SemplicePhone-release.jks -alias semplicephone`.

> If this step is skipped, Play generates its own key. Users would have to uninstall the website
> APK to move to Play, and vice versa, and the developer verification registration would not
> cover the GitHub APKs.

## 3. Store listing (Grow › Store presence › Store listings › Main store listing)

The Play texts are in [`listing/<language>/`](listing): they are the F-Droid ones adapted to the
play edition (SOS with "Send location", "Missed calls" and "Messages" opening the phone's apps, no
flagging of suspicious links). Default language `it-IT`; then `en-US`, `de-DE`, `fr-FR`, `es-ES`
with "Manage translations".

| Field | File |
|---|---|
| App name (max 30) | `listing/<language>/title.txt` |
| Short description (max 80) | `listing/<language>/short_description.txt` |
| Full description (max 4000) | `listing/<language>/full_description.txt` |
| Icon 512×512 | `fastlane/metadata/android/<language>/images/icon.png` |
| Feature graphic 1024×500 | `fastlane/metadata/android/<language>/images/featureGraphic.png` |
| Phone screenshots (8) | `listing/<language>/images/phoneScreenshots/1_home.png` … `8_pair.png` |

From a phone, download them from the `raw.githubusercontent.com` addresses, for example
<https://raw.githubusercontent.com/francescosorzini-dev/SemplicePhone/main/tools/play/listing/en-US/full_description.txt>.
The descriptions use `<b>`, `<ul>`, `<li>`, which Play accepts.

The Play screenshots are taken with the play edition (**screenshots** workflow with edition
"play", see [tools/screenshots](../screenshots/README.md)). The ones in `fastlane/` are from the
standard edition: they show the missed-calls list and the SOS automatic SMS, which Play does not
have.

- **Store settings**: category **Personalization**, tags launcher and accessibility, contact
  email (required and public).
- **Privacy policy** (a single address; the English one links to the other languages):
  <https://github.com/francescosorzini-dev/SemplicePhone/blob/main/PRIVACY.en.md>

## 4. App content (Policy › App content)

- **Content rating**: IARC questionnaire, category "Utility"; no sensitive content.
- **Target audience**: 18+. Not aimed at children.
- **Ads**: no.
- **App access**: everything is reachable without sign-in. Explain that the settings open with 5
  quick taps on the clock (or on an empty spot of the Home screen) and that the PIN is chosen on
  first access.
- **Health apps**
  ([declaration](https://support.google.com/googleplay/android-developer/answer/14738291),
  [policy](https://support.google.com/googleplay/android-developer/answer/13996823)): declare the
  features without presenting them as a medical device: medicine reminders written by the
  family, fall detection with a call to the family, rescuers' card. No Health Connect access.
- **Government / financial / news apps**: no (the "News" tile reads sources chosen by the family;
  it is not a news app).

### Data safety ([guide](https://support.google.com/googleplay/android-developer/answer/10787469))

Data leaves the phone **only if** a family member turns on remote management, towards their own
server (not the developer's). To be safe, declare it as collected, optional:

| Type | Collected | Shared | Purpose | Optional |
|---|---|---|---|---|
| Location › Precise location (SOS and "Where is it?" at the family's request, never in the background in the Play edition) | yes | no | App functionality | yes |
| Health and fitness › Health info (medicine reminder outcomes, possible fall) | yes | no | App functionality | yes |
| Audio › Voice recordings (voice replies to the family's messages) | yes | no | App functionality | yes |
| Photos and videos › Photos (photos chosen on the phone for tiles and reminders, sent to the portal) | yes | no | App functionality | yes |
| App info and performance › Other (battery, version, missing permissions, battery saving) | yes | no | App functionality | yes |
| App info and performance › Crash logs (error that closed the app, from 0.21) | yes | no | App functionality | yes |
| App activity › Installed apps | yes | no | App functionality | yes |
| App activity › Other actions (reminder outcomes, possible fall, SIM changed, phone not used, read receipt) | yes | no | App functionality | yes |
| Device or other IDs (random ID) | yes | no | App functionality | yes |
| Phone › Call log (unknown numbers blocked, only if blocking is on) | yes | no | App functionality | yes |

- Data encrypted in transit: **yes** (HTTPS only).
- Deletion request: **yes**; turn off remote management or uninstall the app; the data is
  deleted from the portal.
- Contacts: used only on the phone, **not** collected.
- Motion (accelerometer): analysed only on the phone; only the fall alert leaves it, already
  included in "Other actions".
- Voice search: recognised by the phone's speech service, not by SemplicePhone.
- Weather: the weather tile asks Open-Meteo only for the coordinates of the place chosen by the
  family member, without IDs; no declaration needed (no user data).
- Family/pill photos uploaded from the portal, rescuers' card, calendar: they travel from the
  family member's portal to the phone, not from the phone.
- Backups: they stay on the phone; the user starts the export (system file picker).

### Permission declarations

The foreground service videos are in [`videos/`](videos) (`fgs-radio.mp4`, `fgs-fall.mp4`, play
edition in English): upload them to YouTube as "Unlisted" and paste the link. They are recreated
with the **fgs-videos** workflow (`tools/screenshots/fgs-videos.sh`).

Official guide for foreground services and full-screen notifications:
<https://support.google.com/googleplay/android-developer/answer/13392821>

| Permission | What to write |
|---|---|
| Full-screen notifications (`USE_FULL_SCREEN_INTENT`) | "Alarm functionality: reminders (medicines and activities) ring full screen even with the phone locked, like an alarm clock, and stay until the person confirms. The fall detection "Are you OK?" also appears full screen, so the person can answer before the SOS starts." |
| Exact alarms (`SCHEDULE_EXACT_ALARM`) | Usually no declaration. If asked: "Reminders set by the user at a precise time". |
| Device admin / Device Owner | "Optional, enabled via ADB by a family member to prevent accidental uninstalls and changes on a phone used by a senior. Never enabled automatically." |
| "Call screening" role (`CallScreeningService`) | No sensitive permission: the role is granted from the system dialog. In the listing: "blocks calls from numbers not in the contacts, to protect seniors from phone scams". |
| Display over other apps (`SYSTEM_ALERT_WINDOW`) | No declaration: it is special access the user grants in Settings. In the listing: "Home button over other apps, so a senior can always go back to the simple screen; optional, enabled by the family member". |
| Answer phone calls (`ANSWER_PHONE_CALLS`) and phone state (`READ_PHONE_STATE`) | "Optional: answers by itself, on speakerphone, calls from the emergency numbers set by the family, for a senior who has fallen or cannot find the phone. During an SOS the phone state tells whether the call ended at once, so the next family member is called." |
| Call log (`READ_CALL_LOG`) | **Not present** (reserved for default phone apps; only in the Advanced edition on GitHub): SemplicePhone builds the missed-calls list from the "Call screening" role and it stays on the phone. The release check blocks the AAB if the permission appears. |
| "Media playback" foreground service (`FOREGROUND_SERVICE_MEDIA_PLAYBACK`) | Foreground service declaration: type "Media playback". "Radio tile: the senior listens to a streaming radio station, which keeps playing with the screen off; it stops with the stop button, from the notification or when a call comes in." A short video of the radio playing with its notification is needed. |
| "Health" foreground service (`FOREGROUND_SERVICE_HEALTH`, `HIGH_SAMPLING_RATE_SENSORS`) | Foreground service declaration: "Fall detection: the accelerometer recognises a fall and asks the person if they are OK; with no answer it starts SOS. Active only if chosen by the family." Video of the "Are you OK?". |
| Camera, microphone (`CAMERA`, `RECORD_AUDIO`) | No special declaration: magnifier and voice replies, asked on first use. |
| Call redirection role (`CallRedirectionService`) | No permission: blocking of premium/foreign calls chosen by the family. |
| `WRITE_SETTINGS` | Special access granted by the user: large text, screen timeout and brightness. |
| Cleartext traffic (`usesCleartextTraffic` via `network_security_config`) | No declaration. Only needed for radio stations that stream over HTTP; configuration and portal stay HTTPS only. |
| "Do Not Disturb" access | "Turns the ringer back on if the senior silences the phone by mistake; can only be enabled from the PIN-protected settings." |

## 5. Publishing

1. **Test › Internal testing** (up to 100 testers, no long review): create the release, upload
   the AAB, release name = version (e.g. `0.20.1`), release notes, **Save and publish**. In the
   **Testers** tab add an email list and copy the **join link**: whoever opens it accepts and
   installs from Play. If the phone already has the GitHub APK, Play updates it without
   uninstalling (same key).
2. **Test › Closed testing**: create the track, add the testers (email list or a Google Group)
   and send it for review. Do not upload the AAB again: in the release tap **Add from library**
   and pick the one already uploaded, or **promote** the internal testing release.
3. Once the review has passed, send the testers the track's **opt-in link**: each one accepts and
   installs the app from Play. The 14 days start from the day at least 12 are opted in.
4. After 14 consecutive days, **Dashboard › Apply for production access**: questions about the
   test (how you found the testers, what they reported), about the app and what you changed.
   Review usually within 7 days.
5. **Production**: promote the test release, choose the countries and submit. First review: from
   a few days to a couple of weeks.

Messages you may run into:
- **"Version code N has already been used"**: each `versionCode` can be uploaded only once per
  app, in any track. To use it in another track: *Add from library* or promotion.
- **"This App Bundle contains native code, and you've not uploaded debug symbols"**: just a
  warning (the native code belongs to libraries). You can publish anyway; crash reports inside
  the libraries are less readable.

Updates: at every release upload the new `.aab` once (the `versionCode` is already +10) and
promote it from one track to the next. "What's new" text: `changelogs/<versionCode>.txt`, in every
language.

## 6. Publishing through the API (listing and AAB automatically)

The **play** workflow (Actions › play › Run workflow) updates the listing in the 5 languages by
itself (texts and screenshots from `listing/`, icon and feature graphic from `fastlane/`) and, when
a version is given, uploads that release's AAB to the chosen track with the "What's new" notes. It
uses the official Google Play API through *fastlane supply*.

Setup, once (better from a computer):
1. [Google Cloud Console](https://console.cloud.google.com/projectcreate): create a project (e.g.
   "semplicephone-play") with the same Google account as Play Console.
2. Enable the [Google Play Android Developer API](https://console.cloud.google.com/apis/library/androidpublisher.googleapis.com)
   in the project.
3. [Service accounts](https://console.cloud.google.com/iam-admin/serviceaccounts) › **Create
   service account**: name "github-play", no role. Note its address
   (`github-play@….iam.gserviceaccount.com`).
4. Open the service account › **Keys** › **Add key** › **Create new key** › JSON: a `.json` file
   is downloaded. It is a credential: do not send it by email or chat.
5. Play Console › **Users and permissions** › **Invite new users**: the address from step 3; under
   **App permissions** add SemplicePhone with "Release apps to testing tracks", "Manage store presence",
   "Edit and delete draft apps" and "Release to production…". **Invite user**. Without the draft
   apps permission, until the app is in production, saving the listing fails with "The caller does
   not have permission".
6. GitHub › repository › **Settings** › **Secrets and variables** › **Actions** › **New repository
   secret**: name `PLAY_SERVICE_ACCOUNT_JSON`, value = the whole content of the `.json` file. Then
   delete the file from the computer (or keep it somewhere protected).

Use: **Actions › play › Run workflow**:
- *listing* on → updates the listing;
- *version* (e.g. `0.20.1`) → uploads the AAB; *track* `internal` (internal testing), `alpha`
  (closed testing) or `production`; *status* `draft` to leave it as a draft.

The service account's permissions can take up to a day to become active: if the first run answers
"The caller does not have permission", try again later.

Not done through the API: app content (data safety, declarations, videos) and the production
access request stay in the Console.

## Changing requirements

- **Target API**: from August 2026 new apps and updates must have `targetSdk` 36 (set).
- **Permission policy**: if a review rejects a permission, the Console says which. Remove it in
  `app/src/play/AndroidManifest.xml`; the release workflow checks that it does not come back.
