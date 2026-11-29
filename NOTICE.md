# Licenze

SemplicePhone — Copyright (C) 2026 Francesco Sorzini

- **App Android** (`app/`, script e workflow): GNU General Public License v3.0 o successiva
  (`GPL-3.0-or-later`), testo in [`LICENSE`](LICENSE).
- **Portale di gestione** (`tools/remote-server/`): GNU Affero General Public License v3.0 o successiva
  (`AGPL-3.0-or-later`), testo in [`tools/remote-server/LICENSE`](tools/remote-server/LICENSE).
  Chi offre il portale ad altri via rete, anche modificato, deve rendere disponibile il codice
  sorgente: il pannello mostra in fondo il link ai sorgenti.

Il programma è distribuito gratuitamente e SENZA ALCUNA GARANZIA. SemplicePhone non sostituisce i servizi
di emergenza: il pulsante SOS contatta i numeri impostati, non il 112.

## Componenti di terze parti

| Componente | Licenza |
|---|---|
| Atkinson Hyperlegible (Braille Institute of America), nell'app e nel portale (file TTF originali, non modificati) | SIL Open Font License 1.1 — `app/src/main/assets/licenses/AtkinsonHyperlegible-OFL.txt` |
| AndroidX, Jetpack Compose, WorkManager | Apache License 2.0 |
| Kotlin, kotlinx.serialization, kotlinx.coroutines | Apache License 2.0 |
| Bouncy Castle (bcprov) | Bouncy Castle License (MIT) |
| qrcode-generator 1.4.4 (Kazuhiko Arase), nel portale per il QR della verifica in due passaggi | MIT — testo in `tools/remote-server/index.php`, funzione `qr_js()` |

Tutte compatibili con la GPL-3.0 e con l'AGPL-3.0.
