# SemplicePhone

**Le téléphone simple pour les grands-parents.** Un launcher Android avec quelques grandes tuiles, un
SOS, des rappels et une page web d'où la famille règle tout à distance. Gratuit, sans publicité,
logiciel libre.

[![Dernière version](https://img.shields.io/github/v/release/francescosorzini-dev/SemplicePhone?label=version)](../../releases/latest)
[![Build](https://github.com/francescosorzini-dev/SemplicePhone/actions/workflows/build.yml/badge.svg)](../../actions/workflows/build.yml)
[![Licence GPL-3.0](https://img.shields.io/badge/licence-GPL--3.0-blue)](LICENSE)
![Android 10+](https://img.shields.io/badge/Android-10%2B-3DDC84?logo=android&logoColor=white)
![Langues](https://img.shields.io/badge/langues-fr%20%C2%B7%20en%20%C2%B7%20it%20%C2%B7%20de%20%C2%B7%20es-orange)

[Italiano](README.md) · [English](README.en.md) · [Deutsch](README.de.md) · **Français** · [Español](README.es.md)

<p align="center">
  <img src="fastlane/metadata/android/fr-FR/images/phoneScreenshots/1_home.png" width="260" alt="Accueil avec grandes tuiles, météo et appels manqués">
  <img src="fastlane/metadata/android/fr-FR/images/phoneScreenshots/3_reminder.png" width="260" alt="Rappel en plein écran">
  <img src="fastlane/metadata/android/fr-FR/images/phoneScreenshots/6_home_button.png" width="260" alt="Bouton ACCUEIL au-dessus des autres applis">
</p>

**[⬇ Télécharger l'APK](../../releases/latest/download/SemplicePhone.apk)** · [Installation](#télécharger-et-installer) · [Portail pour la famille](#pour-la-famille--le-portail) · [Confidentialité](PRIVACY.fr.md)

## Pour la personne qui l'utilise

- **Quelques grandes tuiles, claires.** Chaque tuile fait une seule chose : appeler Maria, ouvrir
  WhatsApp, envoyer un SMS, ouvrir un site. Gros caractères, couleurs franches et une police très
  lisible.
- **SOS.** Il suffit de le maintenir appuyé : un compte à rebours annulable démarre, puis un appel au
  premier proche (s'il ne répond pas, au suivant) et un SMS avec la position à tous.
- **Rappels pour les médicaments et les activités** (médicament, douche, courses, rendez-vous, partie de
  cartes…) : alarme en plein écran même téléphone verrouillé, avec la photo du comprimé. Elle sonne
  jusqu'à ce que quelqu'un appuie sur « Pris » ou « Fait ».
- **Rendez-vous.** Une tuile montre les rappels en lecture seule, par Tous les jours, Récurrents,
  Aujourd'hui, Demain, Après-demain et Prochainement (la famille choisit les sections) ; un appui long
  lit une ligne à voix haute. Le bonjour parlé dit les rendez-vous du jour avec les heures en toutes lettres et
  la météo de la tuile Météo choisie (« Météo de »).
- **Appels manqués.** La tuile montre qui a appelé sans être rappelé : un appui sur le nom et on
  rappelle.
- **On ne se perd pas.** Un bouton « Accueil » reste visible dans les autres applis : un appui et on
  revient ici. Chaque appli s'ouvre sur son premier écran, pas sur la dernière page laissée à moitié.
- **Rechercher une appli.** Une tuile ouvre la recherche dans le launcher : on écrit ou on dit une
  partie du nom (même les initiales, « gm » pour Google Maps) et un appui ouvre l'appli.
- **Voix.** Un appui long lit la tuile à voix haute, ou l'heure sur l'horloge. Avant d'appeler, le
  téléphone dit « J'appelle Maria ». Fonctionne aussi avec TalkBack : chaque tuile a un nom à lire,
  même celles sans texte.
- **Météo, photos de famille et horloge de chevet** pendant la charge.
- **Des appels plus sûrs et plus simples.** Les numéros inconnus peuvent être bloqués : seuls les
  contacts et la famille passent. Haut-parleur automatique, le téléphone dit qui appelle et, si un
  proche appelle et que personne ne répond, il décroche tout seul en haut-parleur (pour quelqu'un qui
  est tombé ou ne trouve pas le téléphone).
- **Messages de la famille** en plein écran et lus à voix haute, jusqu'à ce qu'on touche « J'ai lu ».
- **Messages non lus.** Une tuile liste les SMS et messages WhatsApp non lus : un appui ouvre la
  conversation, un appui long la lit à voix haute.
- **Appels vidéo WhatsApp et Telegram** d'un appui sur la photo du proche.
- **Outils** : lampe torche, loupe (appareil photo avec zoom et image figée), « Où suis-je ? » dit à
  voix haute, « Tu m'appelles ? » à un proche, musique des dossiers du téléphone, actualités lues à
  voix haute.
- **Contre les arnaques** : alerte si une appli de prise de contrôle à distance est installée (AnyDesk,
  TeamViewer… ; la famille peut autoriser celles qu'elle utilise et en ajouter d'autres par leur nom), liens d'inconnus signalés et impossibles à ouvrir, blocage des numéros surtaxés et
  étrangers, alerte à la famille en cas d'appels longs avec des inconnus.
- **Sécurité** : détection des chutes avec « Ça va ? » et sensibilité réglable, alertes pour carte SIM
  retirée et téléphone inutilisé, forte chaleur, zone sûre (édition Avancée), fiche pour les secours
  sur l'écran SOS.
- **Confort** : réponses vocales aux messages de la famille, stock de comprimés, bonjour parlé, volume
  d'appel élevé, grand texte dans toutes les applis, avis sur l'accueil si internet est coupé ou si le
  mode avion est activé (désactivable) ; un cadre quand une autorisation manque (ex. le SOS ouvrirait seulement le clavier), avec alerte à la famille.
- **Alertes de l'accueil sans déplacer les tuiles** : les alertes durables (message, autorisation, batterie,
  internet, accueil) partagent une ligne en haut avec la plus importante et « +N », qui ouvre la liste ; les
  alertes brèves apparaissent par-dessus la grille ; avec « maintenir pour ouvrir », la tuile elle-même montre
  un anneau qui se remplit et, après un appui trop court, un bord jaune avec « Maintenez ».
- **Album.** Les photos envoyées et celles des dossiers du téléphone (Appareil photo, WhatsApp)
  défilent toutes seules ; un appui ouvre la photo en plein écran avec seulement de grands symboles
  (‹ ›, diaporama, tourner, X en haut) ; elle tourne aussi avec le téléphone ; diaporama sans boutons
  tant qu'on ne touche pas ; vidéos avec ▶/❚❚ au centre, ⏮, barre de progression et volume ; zoom à
  deux doigts si activé dans la tuile.
- **Radio.** Une tuile avec les stations préférées : énorme ▶/■, station précédente et
  suivante, volume (symboles seulement).
- **Nuit tranquille.** La nuit le téléphone ne sonne pas, sauf pour les numéros SOS. Le soir, si la
  batterie est faible, il rappelle à voix haute de le mettre en charge.
- **Contre les appuis involontaires** : les tuiles peuvent ne s'ouvrir qu'en restant appuyé. Thème à
  contraste élevé ou sombre le soir.
- **Une seule façon de tout utiliser.** Chaque grand écran a son titre avec son symbole en haut et
  le X pour fermer en haut à droite ; les couleurs ont un sens (rouge seulement pour le SOS, vert pour « oui », orange pour
  « attention ») ; des symboles dessinés exprès à la place des emoji, identiques sur le téléphone et
  dans le portail. Au choix, icônes d'applis unies de la couleur de la tuile et texte tout en
  majuscules.
- **Copie de sauvegarde** des réglages sur le téléphone, à exporter dans un fichier et à réimporter
  sur un nouveau téléphone, même sans portail.
- **SOS d'Android** : sur beaucoup de téléphones, appuyer 5 fois sur le bouton marche/arrêt appelle les
  secours (Paramètres › Sécurité et urgences › SOS d'urgence). Ça vaut la peine de l'activer.

<p align="center">
  <img src="fastlane/metadata/android/fr-FR/images/phoneScreenshots/2_sos.png" width="200" alt="SOS avec compte à rebours">
  <img src="fastlane/metadata/android/fr-FR/images/phoneScreenshots/4_editor.png" width="200" alt="Éditeur de l'écran">
  <img src="fastlane/metadata/android/fr-FR/images/phoneScreenshots/5_tile.png" width="200" alt="Modification d'une tuile">
  <img src="fastlane/metadata/android/fr-FR/images/phoneScreenshots/7_tools.png" width="200" alt="Page des outils : lampe, loupe, Où suis-je ?, Tu m'appelles ?, musique, actualités">
</p>

## Pour la famille : le portail

Un seul fichier PHP à mettre sur son propre espace web ([`tools/remote-server`](tools/remote-server/README.fr.md)).
De là, on règle les tuiles, le SOS et les rappels avec un éditeur visuel, et on publie sur le
téléphone. Les modifications sont signées : le téléphone n'accepte que celles de son propre portail.

<p align="center"><img src="docs/images/portal-fr.png" width="720" alt="Éditeur du portail"></p>

- **Alertes** sur Telegram ou par e-mail : SOS avec position, rappel non confirmé, batterie faible,
  téléphone qui ne donne plus de nouvelles, appels bloqués.
- **Photos des proches** sur les tuiles d'appel, envoyées depuis le portail.
- **Messages vidéo** : une courte vidéo du portail apparaît en plein écran et démarre toute seule ;
  elle se ferme avec le X en haut. Si le fichier est trop lourd pour l'hébergement, le navigateur le
  réduit avant l'envoi.
- **Configuration guidée au premier démarrage** (sur le téléphone) : questions simples (dans la langue de qui configure)
  pour un proche, la personne elle-même (tests de lecture, de toucher et d'écoute, questions lues à voix
  haute), une aide à domicile, ou reprise depuis portail, copie ou modèle. Les réponses se combinent, le
  récapitulatif signale les écarts avec les conseils, puis autorisations une à une, code et SOS d'essai.
  Elle se refait depuis les réglages, même en partie.
- **Modèles prêts selon la situation** (autonome, appels seulement, mémoire fragile, vue basse, audition
  réduite, mains qui tremblent), depuis les réglages et dans la configuration guidée du portail.
- **Calendrier familial** : les rendez-vous d'un calendrier Google, Outlook ou iCloud (adresse iCal)
  deviennent des rappels sur le téléphone, y compris la veille au soir.
- **Configuration guidée dans le portail** : quelques questions (qui appeler, de quoi on a besoin, quels médicaments)
  et l'écran est prêt.
- **Message au téléphone** (en plein écran et lu à voix haute, avec accusé de lecture) et **« Faire
  sonner »** à plein volume même en silencieux, pour le retrouver dans la maison.
- **« Où est-il ? »** : position du téléphone sur demande, seulement si c'est autorisé sur le
  téléphone.
- **Résumé hebdomadaire** chaque lundi et une fiche « 7 derniers jours » pour chaque téléphone.
- **Les modifications faites sur le téléphone** (photos comprises) deviennent aussi la version actuelle
  dans le portail, avec la liste de ce qui a changé ; il signale les autorisations manquantes.
- **Historique des versions**, copie de la configuration d'un téléphone à l'autre.
- **Connexion par code QR** : on scanne le code du portail avec l'appareil photo du téléphone, puis PIN
  et confirmation.
- **Accès protégé** : validation en deux étapes facultative (code d'une application d'authentification,
  codes de secours) et blocage après 5 tentatives erronées.

Les réglages peuvent aussi se modifier sur le téléphone : 5 appuis rapides (en 3 secondes) sur
l'horloge ou sur un espace vide de l'accueil, puis le code PIN.

### Connecter le téléphone avec le code QR

Sur la page « Téléphones » du portail, il y a un code QR. On le scanne avec l'appareil photo du
téléphone à connecter (ou avec Google Lens), on ouvre le lien et on appuie sur « Connecter à
SemplicePhone ». Le téléphone demande le code PIN des réglages et montre le nom du site : il ne se
connecte qu'après « Connecter ».

<p align="center">
  <img src="docs/images/portal-qr-fr.png" width="430" alt="Code QR de connexion dans le portail">
  <img src="docs/images/portal-pair-fr.png" width="180" alt="Page ouverte par le code QR sur le téléphone">
  <img src="fastlane/metadata/android/fr-FR/images/phoneScreenshots/8_pair.png" width="180" alt="Confirmation de la connexion sur le téléphone">
</p>

### Accès protégé au portail

Sur la page « Connexion », on peut activer la validation en deux étapes : après le mot de passe, le
portail demande un code à 6 chiffres d'une application d'authentification (Aegis, 2FAS, Google ou
Microsoft Authenticator…). À l'activation, il montre 8 codes de secours à conserver. Après 5
tentatives erronées, le portail attend 15 minutes. Détails dans le
[guide du portail](tools/remote-server/README.fr.md).

<p align="center"><img src="docs/images/portal-access-fr.png" width="520" alt="Activation de la validation en deux étapes"></p>

## Télécharger et installer

### Quelle édition

| | **SemplicePhone** | **SemplicePhone Avancée** |
|---|---|---|
| Où | ici (GitHub), F-Droid ³, Google Play ⁴ | seulement ici (GitHub) |
| Téléchargement | [SemplicePhone.apk](../../releases/latest/download/SemplicePhone.apk) | [SemplicePhone-completo.apk](../../releases/latest/download/SemplicePhone-completo.apk) |
| Installation | depuis le navigateur du téléphone ² ou depuis un store | avec ADB depuis un ordinateur |
| Accueil, SOS, rappels, sonnerie, batterie, gestion à distance | ✅ | ✅ |
| Appels manqués, pastilles des non-lus, tuile « Messages non lus » | ✅ ¹ | ✅ |
| Appels manqués aussi d'avant l'installation (journal d'appels du système) | — ⁵ | ✅ |
| Commande SMS « #ACTUALISER », zone sûre (position en arrière-plan) | — | ✅ |
| Mise à jour automatique (silencieuse avec Device Owner) | depuis le navigateur ou le store | ✅ |

¹ À partir d'Android 13, l'accès aux notifications d'une appli téléchargée depuis le navigateur doit
être débloqué une fois : Paramètres › Applis › SemplicePhone › menu ⋮ › « Autoriser les paramètres
restreints ». Inutile si elle vient d'un store.

² Là où Google a activé la protection renforcée contre la fraude, Play Protect peut bloquer
l'installation : voir [« Application bloquée pour protéger votre appareil »](#-application-bloquée-pour-protéger-votre-appareil-).

³ Bientôt : voir [Stores](#stores).

⁴ Sur Google Play, tant que Google n'a pas approuvé l'exception pour les SMS d'urgence, le SOS appelle
puis ouvre Messages déjà rempli (il suffit d'appuyer sur Envoyer) ; les alarmes des rappels doivent
être autorisées une fois.

⁵ La liste se construit avec le « Filtrage des appels » (SemplicePhone choisie comme appli de
filtrage des appels) : elle contient les appels reçus à partir de ce moment.

Depuis la 0.21, les éditions ont presque toutes les fonctions en commun (les différences sont dans le tableau). L'Avancée utilise en plus la
réception des SMS, l'installation d'APK, la position en arrière-plan et le journal d'appels, que
Google Play Protect bloque sur les applis téléchargées depuis Internet : c'est pourquoi elle
s'installe avec ADB. Toutes les éditions sont signées avec la même clé : on passe de l'une à l'autre
en installant par-dessus, sans perdre les réglages.

### Édition standard, pas à pas

1. Sur le téléphone, ouvrez le lien **SemplicePhone.apk** et confirmez le téléchargement.
2. **« Installer des applis inconnues ? »** : autorisez le navigateur à installer des applis. On le fait
   une seule fois.
3. **« Analyse de l'application recommandée »** (Play Protect) : appuyez sur **Analyser l'application**.
   Cela apparaît à chaque nouvelle version, jusqu'à ce que Google connaisse le fichier.
4. Si **« Application malveillante bloquée »** apparaît, c'est un faux positif dû aux autorisations du
   SOS (SMS, position, appels). Appuyez sur **Installer quand même**. Le code source est ici,
   vérifiable. Si c'est plutôt **« Application bloquée pour protéger votre appareil »** qui apparaît,
   avec seulement le bouton « OK », lisez [la section ci-dessous](#-application-bloquée-pour-protéger-votre-appareil-).
5. Ouvrez SemplicePhone : la **configuration guidée** démarre (on peut la passer). Elle pose
   quelques questions, demande les autorisations une à une et le code PIN, et propose un SOS d'essai.
6. Touchez la bannière « Touchez ici pour utiliser SemplicePhone comme écran d'accueil ».
7. Pour changer quelque chose plus tard : touchez **5 fois de suite, rapidement,** l'horloge ou un
   espace vide de l'accueil (même entre les tuiles), saisissez le code PIN, modifiez et appuyez sur
   **Enregistrer**.

### « Application bloquée pour protéger votre appareil »

C'est la *protection renforcée contre la fraude* de Google Play Protect, active dans un nombre croissant
de pays. Elle bloque, **sans possibilité d'« Installer quand même »**, les applis téléchargées depuis un
navigateur, une messagerie ou un gestionnaire de fichiers qui déclarent certaines autorisations
sensibles : réception ou lecture des SMS, **accès aux notifications**, accessibilité. Ce sont les
autorisations utilisées par les chevaux de Troie bancaires.

SemplicePhone déclare l'accès aux notifications aussi dans l'édition standard (pastilles des non-lus et
tuile « Messages non lus »), et l'édition Avancée reçoit aussi les SMS : c'est pourquoi le blocage peut
apparaître. Cela ne veut pas dire que quelque chose de dangereux a été trouvé : le contrôle regarde les
autorisations et la provenance du fichier, pas ce que fait l'appli.

Comment installer :
1. **Désactivez l'analyse le temps de l'installation** : Play Store › icône du profil › **Play
   Protect** › roue dentée en haut › désactivez **« Analyser les applications avec Play Protect »**.
2. Installez l'APK.
3. **Réactivez tout de suite l'analyse**, dans le même menu.

Sinon, depuis un ordinateur avec le débogage USB : `adb install -r SemplicePhone.apk` (voir
[Édition Avancée](#édition-avancée-adb)). Les mises à jour suivantes signées avec la même clé ne sont
en général pas bloquées.

Quand l'appli sera sur F-Droid et Google Play, en l'installant de là le blocage n'apparaîtra plus.

### « Pour votre sécurité, ce paramètre n'est pas disponible actuellement »

Ce sont les *paramètres restreints* d'Android. Ils s'appliquent aux applis installées à partir d'un
fichier téléchargé :
- depuis Android 13, ils bloquent l'accès aux notifications ;
- depuis Android 15, aussi les autorisations **SMS**, c'est-à-dire le SMS du SOS et l'alerte batterie.

Comment les débloquer :
1. essayez une fois d'accorder l'autorisation, pour que l'option apparaisse ;
2. allez dans les **Infos sur l'appli** de SemplicePhone (dans l'éditeur il y a le bouton « Ouvrir les
   infos sur l'appli »), touchez **⋮** en haut à droite et choisissez **Autoriser les paramètres
   restreints** ;
3. revenez dans l'éditeur et appuyez sur « Accorder les autorisations ».

Sur certains téléphones (OnePlus, Oppo, Realme avec OxygenOS/ColorOS récents), le menu ⋮ n'existe pas.
Alors, depuis un ordinateur :

```
adb shell appops set app.semplicephone ACCESS_RESTRICTED_SETTINGS allow
```

Tant que l'autorisation SMS reste bloquée, le SOS fonctionne quand même : l'appel démarre et l'écran
affiche **« Envoyer la position »**, qui ouvre Messages avec destinataires, texte et position déjà
prêts. L'alerte au portail (Telegram/e-mail) part de toute façon par internet.

### Édition Avancée (ADB)

1. Sur le téléphone, activez **Options pour les développeurs → Débogage USB**.
2. Branchez le téléphone à l'ordinateur et acceptez l'empreinte. Puis :

```
adb install -r SemplicePhone-completo.apk
adb shell appops set app.semplicephone ACCESS_RESTRICTED_SETTINGS allow
```

Les mises à jour suivantes, c'est l'appli elle-même qui les installe (Gestion à distance → Rechercher des
mises à jour), en silence si elle est Device Owner.

### Stores

| | Édition | État | Guide |
|---|---|---|---|
| **F-Droid** | SemplicePhone, le même APK signé par nous (build reproductible vérifié) | en attente : F-Droid accepte les applis d'au moins 3 mois, nouvelle demande à partir de février 2027 | [`tools/fdroid`](tools/fdroid) |
| **Google Play** | SemplicePhone (édition play) : mêmes fonctions ; tant que Google n'a pas approuvé l'exception pour les SMS d'urgence, le SOS ouvre Messages déjà prêt | en test interne ; puis test fermé obligatoire de 14 jours | [`tools/play`](tools/play) |

Toutes les éditions ont le même paquet et la même clé : on passe de l'une à l'autre en installant
par-dessus. Si l'appli vient d'un store, la mise à jour dans l'appli se désactive et c'est le store qui
met à jour.

### À partir de 2027

À partir de janvier 2027, Google étend à tous les pays, progressivement sur plusieurs mois,
l'obligation de n'installer sur les téléphones certifiés que des applis de développeurs vérifiés,
quelle qu'en soit la source (GitHub et F-Droid aussi). SemplicePhone sera inscrit via la Play Console :
l'inscription vaut pour le nom de paquet et la clé de signature, donc aussi pour les APK de cette page.
Sans inscription, il ne resterait que la procédure avancée d'Android ou ADB.

### Protection avancée (facultative, Device Owner)

Sur un téléphone tout juste réinitialisé et sans comptes ajoutés :

```
adb shell dpm set-device-owner app.semplicephone/.admin.AdminReceiver
```

Cela débloque :
- **Verrous** : accueil fixe, volet des notifications bloqué, ni installations ni désinstallations, pas
  de réinitialisation d'usine.
- **Autorisations** accordées automatiquement (pas l'accès aux notifications).
- **Mises à jour** silencieuses de l'appli, seulement dans l'édition Avancée.
- **Pas de verrouillage de l'écran** : il s'allume et on est déjà sur l'accueil.

Chaque option se retire dans Paramètres › Protection, y compris le rôle de Device Owner.

## Langues et confidentialité

- Appli et portail en français, italien, anglais, allemand et espagnol. L'appli suit la langue du
  téléphone ; à partir d'Android 13, on peut en choisir une seulement pour SemplicePhone. Les alertes à
  la famille arrivent dans la langue du téléphone, ou dans celle choisie dans le portail pour ce
  téléphone. Pour traduire : [TRANSLATING.md](TRANSLATING.md).
- Pas de compte, pas de statistiques, aucune donnée envoyée au développeur. Avec la gestion à distance,
  les données vont seulement au portail de la famille : [PRIVACY.fr.md](PRIVACY.fr.md).

## Pour les développeurs

Technique, build, modèle des tuiles et limites connues sont dans le
[README anglais](README.en.md#for-developers) et le [README italien](README.md#per-sviluppatori).

```
./gradlew assembleStandardDebug testStandardDebugUnitTest
```

## Licence

Logiciel libre et gratuit, Copyright (C) 2026 Francesco Sorzini :
- **Appli Android** : [GPL-3.0-or-later](LICENSE).
- **Portail** (`tools/remote-server`) : [AGPL-3.0-or-later](tools/remote-server/LICENSE).

Quiconque le modifie et le redistribue, ou propose le portail à d'autres via un réseau, doit publier le
code source sous la même licence. Composants tiers et avertissements dans [`NOTICE.md`](NOTICE.md). Le
bouton SOS contacte les numéros choisis et ne remplace pas le 112.
