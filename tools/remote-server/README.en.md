# Family portal

[Italiano](README.md) · **English** · [Deutsch](README.de.md) · [Français](README.fr.md) · [Español](README.es.md)

The portal is the web page where the family sets up the phones running SemplicePhone: tiles, SOS,
reminders, messages, alerts. You install it yourself, on your own web space: the developer cannot see
it and receives none of its data.

<p align="center"><img src="../../docs/images/portal-en.png" width="720" alt="Portal editor"></p>

## Installation

`index.php` is a single file (PHP 8.1+, `sodium` extension). Download it from the latest release
([index.php](https://github.com/francescosorzini-dev/SemplicePhone/releases/latest/download/index.php)),
which already carries the right version number. Copy it into a folder of your site, for example
`https://example.com/semplicephone/`. On first access it creates `data/`, protected by `.htaccess`,
and generates inside it:
- the Ed25519 key pair (`signing.key`, permissions 0600);
- the panel password, chosen by you.

To update the portal, just replace `index.php` with the one from the new release: the `data/` folder
stays as it is.

## Languages

The panel is in English, Italian, German, French and Spanish. It follows the browser's language and can
be changed from the links at the bottom of the page. Telegram/email alerts arrive in the phone's
language, or in the one chosen for that phone (**Settings** tab › "Alert language").

The release `index.php` already contains all the texts. In the repository the texts are in
`lang/*.json`, which `embed-langs.php` embeds at release time. To try the portal from source, also copy
the `lang/` folder next to `index.php`. To translate see [TRANSLATING.md](../../TRANSLATING.md).

## Connecting a phone

### With the QR code (from 0.20)

The panel's **Phones** page shows a QR code. Scan it with the camera of the phone to connect (or with
Google Lens), open the link and press **"Connect to SemplicePhone"**. The app opens with address and
key already filled in, asks for the settings PIN and shows the site's name: it only connects after
**"Connect"**.

<p align="center">
  <img src="../../docs/images/portal-qr-en.png" width="430" alt="Pairing QR code">
  <img src="../../docs/images/portal-pair-en.png" width="180" alt="Page opened from the QR code">
  <img src="../../fastlane/metadata/android/en-US/images/phoneScreenshots/8_pair.png" width="180" alt="Confirmation on the phone">
</p>

The link's page (`?pair`) is public, but it only contains non-secret data (address and public key):
without the PIN the phone does not connect. An `https://` address is needed: with `http://` the portal
shows a warning instead of the QR code, because the phone only syncs over https. If the camera does not read QR codes, use a QR reader app
or connect by hand.

### By hand

1. On the phone: settings (5 quick taps on the clock or on an empty spot of the Home screen, then the
   PIN) › **Remote management**. There you find the **phone ID**.
2. Still on the phone, enter the address `https://…/semplicephone/?device={device}` and the **public
   key** shown in the panel. Then turn it on and press **"Update now"**.

### After connecting

The phone appears in the panel. Open it and set everything up without touching code:
- **Set up**:
  - **Screen**: preview of the grid; tap a tile to edit it or a "+" to add one.
  - **SOS**: numbers, seconds to hold, countdown, SMS text, rescuers' card.
  - **Reminders**: time, days, title and detail, repeats, pill stock. Divided into Every day, Recurring, Today, Tomorrow, Day after
    tomorrow, Coming up and Past; tap a line to open it. Time and date format of your choice (24/12 hours).
  - **Phone**: calls, help with use, safety and scams (also which remote control apps to allow and
    which others to watch by name), comfort (spoken good morning with "Weather from": the Weather tile
    that gives the weather).
  - **Advanced**: the same configuration in JSON, for those who prefer to write it by hand.
- **Contact**: messages and video messages, "Ring the phone", "Where is it?", voice replies.
- **What happens**: last 7 days, alerts from the phone, reminder outcomes.
- **Settings**: earlier versions, installed apps, family calendar, alert language, reinstalled phone,
  copy to another phone or removal.

Until the first phone is ready, the top of the page shows a 5-step path (connected, published,
applied, permissions, alerts) with what to do for each. The panel also reports permissions missing
on the phone, including battery saving that can delay reminders and alerts. **Printable sheet**
prepares a page for whoever helps the person: how to use it, numbers to call, rescuers' card and a
space to write the PIN by hand.

The panel shows what is missing before you can press **Publish to phone**. Optional: set a new PIN.

The phone checks every 15 minutes, when online. When there is nothing new the server answers `304` and
the request weighs a few bytes. To apply at once there is "Update now" on the phone and, if turned on in
the **Phone** tab (Advanced edition of the app only), the "#UPDATE" SMS sent from one of the SOS numbers.

## Immediate alerts

From the panel's **Alerts** page you can get a message on Telegram (recommended) or by email, for
example when:
- SOS is pressed (with location) or the phone senses a possible fall;
- a reminder is not confirmed or a medicine is running out;
- the battery drops below the threshold;
- a phone has not been heard from for N hours, and then when it is reachable again;
- a call is blocked, a suspicious message arrives or a remote-control app is installed;
- the SIM is removed or changed, the phone has not been used for hours, the safe zone is left;
- the person asks to be called back ("Call me?") or replies by voice to a message;
- a permission the phone needs is missing (e.g. SOS would only open the dialler), and when it is back;
- the app closed because of an error (from 0.21: it restarts by itself, the alert says where it happened).

There is a "Send a test message" button. The check for silent phones starts by itself on every request,
at most every 10 minutes. If the hosting allows it, it is worth adding a cron job:

```
*/10 * * * * php /path/semplicephone/index.php cron
```

## Other

- **Real apps**: the phone sends the list of installed apps, so the "Which app" menu shows those.
- **Earlier versions**: the last 30 publications of each phone can be loaded back into the editor and
  published again.
- **Copy**: one phone's configuration can be copied to another.
- **Phones switched off on purpose**: for each one the "not reachable" alert can be turned off. A phone
  can also be removed from the panel.

## Security

- The phone only applies envelopes signed with the server's key and with a `seq` higher than the last
  one applied. An old envelope sent again (replay) is ignored. When the phone is connected to a
  different portal, the counter starts again from zero.
- Each phone introduces itself with a random secret, registered at first contact (TOFU). Without that
  secret the configuration, which contains phone numbers, cannot be downloaded and no reports can be
  sent.
- If a phone is reinstalled or replaced, open "Was the phone reinstalled or replaced?" in its
  **Settings** tab: the next phone that connects with that code is accepted.
- New or reset phone with a new code: open it in the panel, in "New or reset phone?" choose the one it
  replaces and press **Replace**. Configuration (with the PIN), name, settings, history, alerts and voice
  replies move to the new phone; the old one disappears from the list.
- If you lose `data/signing.key` you have to enter the new public key on every phone again. Keep a safe
  copy.
- After 5 wrong sign-in attempts (password or code) from the same address, the panel waits 15 minutes
  before accepting more. The count uses the IP address PHP sees: if the portal sits behind a proxy or
  CDN (Cloudflare, for example) everyone arrives with the same address, and someone could lock everyone
  out for 15 minutes. In that case direct hosting is better.

### Two-step verification (optional)

<p align="center"><img src="../../docs/images/portal-access-en.png" width="520" alt="Turning on two-step verification"></p>

On the **Sign-in** page: besides the password, the panel asks for a 6-digit TOTP code from an
authenticator app (Aegis, 2FAS, Google or Microsoft Authenticator…).
1. Press "Turn on two-step verification" (an `https://` address is needed).
2. Scan the QR code with the app, or type in the key.
3. Type the code shown by the app and press "Confirm and turn on".
4. Keep the **8 recovery codes** that appear: each one works once and replaces the app's code. They
   will not be shown again; new ones can be created from the same page.

The server's clock must be right (tolerance: 30 seconds). Lost both phone and recovery codes? Open
`data/admin.json` on the server and remove the `"totp"` entry: only the password remains.

## Reports

At every check the phone sends: battery level, applied version, outcome of the last update and
reminder outcomes (taken / snoozed / not confirmed). The panel shows them on the phone's page.
