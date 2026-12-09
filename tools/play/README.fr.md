# Publier sur Google Play

[Italiano](README.md) · [English](README.en.md) · [Deutsch](README.de.md) · **Français** · [Español](README.es.md)

Sur Play, c'est l'**édition play** (flavor `play`). Elle est identique à l'édition standard sauf sur
trois points (depuis la 0.21, les fonctions sont les mêmes) :
- **elle n'envoie pas de SMS toute seule** : la règle de Play réserve l'autorisation aux applis
  SMS par défaut. Pendant le SOS, l'appel part, puis l'écran affiche « Envoyer la position », qui
  ouvre Messages déjà rempli ;
- **rappels avec `SCHEDULE_EXACT_ALARM`** au lieu de `USE_EXACT_ALARM`, que Play réserve aux
  réveils et aux agendas. À partir d'Android 14, il faut autoriser « Alarmes et rappels », et
  l'éditeur des rappels le demande ;
- **appels manqués via le « Filtrage des appels »**, comme dans l'édition standard depuis la 0.21 :
  le journal d'appels du système (`READ_CALL_LOG`) n'est que dans l'édition Avancée sur GitHub.
  L'accès aux notifications (pastilles, lecture à voix haute, liens suspects) est présent comme
  dans les autres éditions ;
- **pas de mise à jour dans l'appli** : Play s'en charge.

Même nom de paquet (`app.semplicephone`) et même clé que les autres éditions : qui a l'APK du site
peut passer à Play et inversement, sans perdre les réglages.

Chaque version GitHub contient `SemplicePhone-play-X.Y.Z.aab`, déjà signé avec notre clé : c'est le
fichier à envoyer (page de la version › *Assets*).

Tout peut aussi se faire depuis un téléphone : la Play Console fonctionne dans le navigateur et
`pepk` tourne dans [Termux](https://f-droid.org/packages/com.termux/) (`pkg install openjdk-21`,
`termux-setup-storage`).

## 1. Compte développeur

1. <https://play.google.com/console/signup> : compte **personnel**, 25 USD une seule fois, pièce
   d'identité et vérification du téléphone. Le nom du développeur et l'e-mail de contact sont
   publics.
2. Pour un compte personnel créé après le 13 novembre 2023, la production exige un **test fermé
   avec au moins 12 testeurs inscrits pendant 14 jours consécutifs**
   ([conditions](https://support.google.com/googleplay/android-developer/answer/14151465)). Qui
   se désinscrit avant remet à zéro son propre décompte de jours. La famille et les amis avec un
   compte Google conviennent très bien : ils acceptent l'invitation, installent l'appli depuis Play
   et la gardent.

L'enregistrement de l'appli sur Play vaut aussi pour la **validation des développeurs Android** que
Google étend à tous les pays à partir de janvier 2027 : avec la même clé de signature, elle couvre
aussi les APK de GitHub. Vérifiez dans la Console que le paquet apparaît comme enregistré.

## 2. Créer l'appli et la clé de signature (une fois)

1. Console › **Créer une application** : nom « SemplicePhone », langue par défaut **italien**,
   type « Application », « Gratuite », acceptez les déclarations. Si le **nom du paquet** est
   demandé, saisissez exactement `app.semplicephone`.

   > Le nom du paquet d'une appli sur Play ne peut plus jamais changer : s'il est faux (par
   > exemple un `com.quelquechose.myapp` d'essai), Play refuse l'AAB avec « Le paquet … doit
   > porter le nom … ». Supprimez l'appli jamais publiée (Paramètres › Paramètres avancés ›
   > Supprimer l'application) et créez-en une nouvelle.

2. **Signature d'application Play**
   ([guide](https://support.google.com/googleplay/android-developer/answer/9842756)), **avant
   d'envoyer le premier AAB** : Tests › Tests internes › Créer une version › signature de
   l'application › *Utiliser une autre clé* › **Exporter et importer une clé depuis un keystore
   Java**.
   - Téléchargez `pepk.jar` et la clé de chiffrement (`encryption_public_key.pem`) depuis la
     Console.
   - Dans le dossier du keystore de SemplicePhone, lancez :

     ```
     java -jar pepk.jar --keystore=SemplicePhone-release.jks --alias=semplicephone \
       --output=semplicephone-key.zip --include-cert --rsa-aes-encryption \
       --encryption-key-path=encryption_public_key.pem
     ```

     `pepk` demande les deux mots de passe (keystore et clé) **dans le terminal** : lancez-le à la
     main, pas depuis un script qui les lui passe.
   - Envoyez `semplicephone-key.zip`.

   Ainsi Play signe avec la même clé que les APK du site. Avant, par prudence, vérifiez que c'est le
   bon keystore :
   `keytool -list -v -keystore SemplicePhone-release.jks -alias semplicephone`.

> Sans cette étape, Play génère sa propre clé. Les utilisateurs devraient désinstaller l'APK du
> site pour passer à Play, et inversement, et l'enregistrement pour la validation des développeurs
> ne couvrirait pas les APK de GitHub.

## 3. Fiche du Store (Développer votre audience › Présence sur le Store › Fiches Play Store › Fiche principale)

Les textes pour Play sont dans [`listing/<langue>/`](listing) : ce sont ceux de F-Droid adaptés à
l'édition play (SOS avec « Envoyer la position », « Appels manqués » et « Messages » qui ouvrent les
applis du téléphone, pas de signalement des liens suspects). Langue par défaut `it-IT` ; puis
`en-US`, `de-DE`, `fr-FR`, `es-ES` avec « Gérer les traductions ».

| Champ | Fichier |
|---|---|
| Nom de l'appli (30 max.) | `listing/<langue>/title.txt` |
| Description courte (80 max.) | `listing/<langue>/short_description.txt` |
| Description complète (4000 max.) | `listing/<langue>/full_description.txt` |
| Icône 512×512 | `fastlane/metadata/android/<langue>/images/icon.png` |
| Image de présentation 1024×500 | `fastlane/metadata/android/<langue>/images/featureGraphic.png` |
| Captures d'écran téléphone (8) | `listing/<langue>/images/phoneScreenshots/1_home.png` … `8_pair.png` |

Depuis un téléphone, téléchargez-les depuis les adresses `raw.githubusercontent.com`, par exemple
<https://raw.githubusercontent.com/francescosorzini-dev/SemplicePhone/main/tools/play/listing/fr-FR/full_description.txt>.
Les descriptions utilisent `<b>`, `<ul>`, `<li>`, que Play accepte.

Les captures pour Play sont faites avec l'édition play (workflow **screenshots** avec l'édition
« play », voir [tools/screenshots](../screenshots/README.md)). Celles de `fastlane/` viennent de
l'édition standard : elles montrent la liste des appels manqués et le SMS automatique du SOS, qui
n'existent pas sur Play.

- **Paramètres de la fiche** : catégorie **Personnalisation**, tags lanceur et accessibilité,
  e-mail de contact (obligatoire et public).
- **Règles de confidentialité** (une seule adresse ; l'anglaise renvoie aux autres langues) :
  <https://github.com/francescosorzini-dev/SemplicePhone/blob/main/PRIVACY.en.md>

## 4. Contenu de l'appli (Règles › Contenu de l'application)

- **Classification du contenu** : questionnaire IARC, catégorie « Utilitaire » ; aucun contenu
  sensible.
- **Public cible** : 18+. Pas destinée aux enfants.
- **Annonces** : non.
- **Accès à l'appli** : tout est accessible sans connexion. Indiquez que les réglages s'ouvrent
  avec 5 appuis rapides sur l'horloge (ou sur un espace vide de l'accueil) et que le code PIN se
  choisit au premier accès.
- **Applis de santé**
  ([déclaration](https://support.google.com/googleplay/android-developer/answer/14738291),
  [règles](https://support.google.com/googleplay/android-developer/answer/13996823)) : déclarez
  les fonctions sans les présenter comme un dispositif médical : rappels de médicaments écrits par
  la famille, détection de chute avec appel à la famille, fiche de secours. Pas d'accès à Health
  Connect.
- **Applis gouvernementales / financières / d'actualités** : non (la tuile « Actualités » lit des
  sources choisies par la famille, ce n'est pas une appli d'actualités).

### Sécurité des données ([guide](https://support.google.com/googleplay/android-developer/answer/10787469))

Des données sortent du téléphone **seulement si** un proche active la gestion à distance, vers son
propre serveur (pas celui du développeur). Par prudence, déclarez-les comme collectées,
facultatives :

| Type | Collecté | Partagé | Finalité | Facultatif |
|---|---|---|---|---|
| Position › Position exacte (SOS et « Où est-il ? » à la demande du proche, jamais en arrière-plan dans l'édition Play) | oui | non | Fonctionnalités de l'application | oui |
| Santé et remise en forme › Informations de santé (résultats des rappels de médicaments, chute possible) | oui | non | Fonctionnalités de l'application | oui |
| Audio › Enregistrements vocaux (réponses vocales aux messages de la famille) | oui | non | Fonctionnalités de l'application | oui |
| Photos et vidéos › Photos (photos choisies sur le téléphone pour les tuiles et les rappels, envoyées au portail) | oui | non | Fonctionnalités de l'application | oui |
| Infos et performances de l'appli › Autre (batterie, version, autorisations manquantes, économie de batterie) | oui | non | Fonctionnalités de l'application | oui |
| Infos et performances de l'appli › Journaux de plantage (erreur qui a fermé l'appli, depuis la 0.21) | oui | non | Fonctionnalités de l'application | oui |
| Activité dans l'appli › Applis installées | oui | non | Fonctionnalités de l'application | oui |
| Activité dans l'appli › Autres actions (résultats des rappels, chute possible, SIM changée, téléphone non utilisé, accusé de lecture) | oui | non | Fonctionnalités de l'application | oui |
| ID d'appareil ou autres ID (ID aléatoire) | oui | non | Fonctionnalités de l'application | oui |
| Téléphone › Journal d'appels (numéros inconnus bloqués, seulement si le blocage est actif) | oui | non | Fonctionnalités de l'application | oui |

- Données chiffrées en transit : **oui** (HTTPS uniquement).
- Demande de suppression : **oui** ; on désactive la gestion à distance ou on désinstalle
  l'appli ; les données sont effacées du portail.
- Contacts : utilisés seulement sur le téléphone, **non** collectés.
- Mouvement (accéléromètre) : analysé seulement sur le téléphone ; seule l'alerte de chute sort,
  déjà comprise dans « Autres actions ».
- Recherche vocale : reconnue par le service vocal du téléphone, pas par SemplicePhone.
- Météo : la tuile météo demande à Open-Meteo seulement les coordonnées du lieu choisi par le
  proche, sans ID ; pas besoin de la déclarer (aucune donnée utilisateur).
- Photos de famille/de comprimés envoyées depuis le portail, fiche de secours, calendrier : elles
  vont du portail du proche vers le téléphone, pas du téléphone.
- Sauvegardes : elles restent sur le téléphone ; l'utilisateur lance l'export (sélecteur de
  fichiers du système).

### Déclarations des autorisations

Les vidéos des services de premier plan sont dans [`videos/`](videos) (`fgs-radio.mp4`,
`fgs-fall.mp4`, édition play en anglais) : envoyez-les sur YouTube en « Non répertoriée » et collez
le lien. On les refait avec le workflow **fgs-videos** (`tools/screenshots/fgs-videos.sh`).

Guide officiel pour les services de premier plan et les notifications plein écran :
<https://support.google.com/googleplay/android-developer/answer/13392821>

| Autorisation | Quoi écrire |
|---|---|
| Notifications plein écran (`USE_FULL_SCREEN_INTENT`) | « Fonction réveil : les rappels (médicaments et activités) sonnent en plein écran même téléphone verrouillé, comme un réveil, et restent jusqu'à ce que la personne confirme. Le « Ça va ? » de la détection de chute s'affiche aussi en plein écran, pour que la personne puisse répondre avant que le SOS parte. » |
| Alarmes exactes (`SCHEDULE_EXACT_ALARM`) | En général, pas de déclaration. Si elle est demandée : « Rappels réglés par l'utilisateur à une heure précise ». |
| Administrateur de l'appareil / Device Owner | « Facultatif, activé via ADB par un proche pour empêcher les désinstallations et modifications accidentelles sur le téléphone d'une personne âgée. Jamais activé automatiquement. » |
| Rôle « Filtrage d'appels » (`CallScreeningService`) | Aucune autorisation sensible : le rôle s'accorde depuis la boîte de dialogue du système. Dans la fiche : « bloque les appels des numéros absents du répertoire, pour protéger les personnes âgées des arnaques téléphoniques ». |
| Afficher par-dessus d'autres applis (`SYSTEM_ALERT_WINDOW`) | Aucune déclaration : accès spécial que l'utilisateur accorde dans les Paramètres. Dans la fiche : « bouton Accueil par-dessus les autres applis, pour qu'une personne âgée puisse toujours revenir à l'écran simple ; facultatif, activé par le proche ». |
| Répondre aux appels (`ANSWER_PHONE_CALLS`) et état du téléphone (`READ_PHONE_STATE`) | « Facultatif : répond seul, en haut-parleur, aux appels des numéros d'urgence définis par la famille, pour une personne âgée tombée ou qui ne trouve pas son téléphone. Pendant le SOS, l'état du téléphone indique si l'appel s'est terminé tout de suite, pour appeler le proche suivant. » |
| Journal d'appels (`READ_CALL_LOG`) | **Absent** (réservé aux applis téléphone par défaut ; seulement dans l'édition Avancée sur GitHub) : SemplicePhone construit la liste des appels manqués avec le rôle « Filtrage des appels », et elle reste sur le téléphone. Le contrôle à la publication bloque l'AAB si l'autorisation apparaît. |
| Service de premier plan « lecture multimédia » (`FOREGROUND_SERVICE_MEDIA_PLAYBACK`) | Déclaration des services de premier plan : type « Lecture multimédia ». « Tuile Radio : la personne âgée écoute une station de radio en streaming, qui continue écran éteint ; elle s'arrête avec le bouton d'arrêt, depuis la notification ou à l'arrivée d'un appel. » Il faut une courte vidéo de la radio en lecture avec sa notification. |
| Service de premier plan « santé » (`FOREGROUND_SERVICE_HEALTH`, `HIGH_SAMPLING_RATE_SENSORS`) | Déclaration des services de premier plan : « Détection de chute : l'accéléromètre reconnaît une chute et demande à la personne si elle va bien ; sans réponse, il lance le SOS. Actif seulement si la famille l'a choisi. » Vidéo du « Ça va ? ». |
| Appareil photo, micro (`CAMERA`, `RECORD_AUDIO`) | Pas de déclaration spéciale : loupe et réponses vocales, demandés à la première utilisation. |
| Rôle de redirection d'appels (`CallRedirectionService`) | Aucune autorisation : blocage des appels surtaxés/étrangers choisi par la famille. |
| `WRITE_SETTINGS` | Accès spécial accordé par l'utilisateur : grand texte, mise en veille de l'écran et luminosité. |
| Trafic en clair (`usesCleartextTraffic` via `network_security_config`) | Aucune déclaration. Sert seulement aux stations de radio qui diffusent en HTTP ; configuration et portail restent uniquement en HTTPS. |
| Accès à « Ne pas déranger » | « Rallume la sonnerie si la personne âgée met le téléphone en silencieux par erreur ; activable seulement depuis les réglages protégés par code PIN. » |

## 5. Publication

1. **Tests › Tests internes** (jusqu'à 100 testeurs, pas de longue vérification) : créez la
   version, envoyez l'AAB, nom de version = numéro (par ex. `0.20.1`), notes de version,
   **Enregistrer et publier**. Dans l'onglet **Testeurs**, ajoutez une liste d'e-mails et copiez
   le **lien pour participer** : qui l'ouvre accepte et installe depuis Play. Si le téléphone a
   déjà l'APK de GitHub, Play le met à jour sans désinstaller (même clé).
2. **Tests › Tests fermés** : créez le canal, ajoutez les testeurs (liste d'e-mails ou Groupe
   Google) et envoyez en vérification. Ne renvoyez pas l'AAB : dans la version, appuyez sur
   **Ajouter depuis la bibliothèque** et choisissez celui déjà envoyé, ou **promouvez** la version
   des tests internes.
3. Une fois la vérification passée, envoyez aux testeurs le **lien d'inscription** du canal :
   chacun accepte et installe l'appli depuis Play. Les 14 jours commencent le jour où au moins 12
   sont inscrits.
4. Après 14 jours consécutifs, **Tableau de bord › Demander l'accès à la production** : questions
   sur le test (comment vous avez trouvé les testeurs, ce qu'ils ont signalé), sur l'appli et sur
   ce que vous avez changé. Vérification en général sous 7 jours.
5. **Production** : promouvez la version du test, choisissez les pays et envoyez. Première
   vérification : de quelques jours à deux semaines.

Messages que l'on peut rencontrer :
- **« Le code de version N a déjà été utilisé »** : chaque `versionCode` ne s'envoie qu'une fois
  par appli, quel que soit le canal. Pour l'utiliser dans un autre canal : *Ajouter depuis la
  bibliothèque* ou promotion.
- **« Cet app bundle contient du code natif et vous n'avez pas importé de symboles de
  débogage »** : simple avertissement (le code natif vient des bibliothèques). On peut publier
  quand même ; les rapports de plantage dans les bibliothèques sont moins lisibles.

Mises à jour : à chaque version, envoyez le nouveau `.aab` une seule fois (le `versionCode` est
déjà +10) et promouvez-le d'un canal à l'autre. Texte « Nouveautés » :
`changelogs/<versionCode>.txt`, dans toutes les langues.

## 6. Publier par l'API (fiche et AAB automatiquement)

Le workflow **play** (Actions › play › Run workflow) met à jour tout seul la fiche dans les 5
langues (textes et captures de `listing/`, icône et image de présentation de `fastlane/`) et, si
une version est indiquée, envoie l'AAB de cette version dans le canal choisi avec les notes
« Nouveautés ». Il utilise l'API officielle de Google Play via *fastlane supply*.

Configuration, une fois (de préférence depuis un ordinateur) :
1. [Google Cloud Console](https://console.cloud.google.com/projectcreate) : créez un projet (par
   ex. « semplicephone-play ») avec le même compte Google que la Play Console.
2. Activez la [Google Play Android Developer API](https://console.cloud.google.com/apis/library/androidpublisher.googleapis.com)
   dans le projet.
3. [Comptes de service](https://console.cloud.google.com/iam-admin/serviceaccounts) › **Créer un
   compte de service** : nom « github-play », aucun rôle. Notez son adresse
   (`github-play@….iam.gserviceaccount.com`).
4. Ouvrez le compte de service › **Clés** › **Ajouter une clé** › **Créer une clé** › JSON : un
   fichier `.json` est téléchargé. C'est un identifiant : ne l'envoyez ni par e-mail ni en chat.
5. Play Console › **Utilisateurs et autorisations** › **Inviter de nouveaux utilisateurs** :
   l'adresse de l'étape 3 ; dans **Autorisations des applications**, ajoutez SemplicePhone avec
   « Publier dans les canaux de test », « Gérer la présence sur le Store », « Modifier et supprimer
   les applications en brouillon » et « Publier en production… ». **Inviter l'utilisateur**. Sans
   l'autorisation sur les brouillons, tant que l'appli n'est pas en production, l'enregistrement de
   la fiche échoue avec « The caller does not have permission ».
6. GitHub › dépôt › **Settings** › **Secrets and variables** › **Actions** › **New repository
   secret** : nom `PLAY_SERVICE_ACCOUNT_JSON`, valeur = tout le contenu du fichier `.json`. Puis
   supprimez le fichier de l'ordinateur (ou gardez-le dans un endroit protégé).

Utilisation : **Actions › play › Run workflow** :
- *listing* activé → met à jour la fiche ;
- *version* (par ex. `0.20.1`) → envoie l'AAB ; *track* `internal` (tests internes), `alpha`
  (tests fermés) ou `production` ; *status* `draft` pour la laisser en brouillon.

Les autorisations du compte de service peuvent mettre jusqu'à un jour à s'activer : si le premier
lancement répond « The caller does not have permission », réessayez plus tard.

Hors API : le contenu de l'appli (sécurité des données, déclarations, vidéos) et la demande d'accès
à la production restent dans la Console.

## Exigences qui changent

- **API cible** : depuis août 2026, les nouvelles applis et mises à jour doivent avoir
  `targetSdk` 36 (réglé).
- **Règles sur les autorisations** : si une vérification refuse une autorisation, la Console
  indique laquelle. Retirez-la dans `app/src/play/AndroidManifest.xml` ; le workflow de
  publication vérifie qu'elle ne revient pas.
