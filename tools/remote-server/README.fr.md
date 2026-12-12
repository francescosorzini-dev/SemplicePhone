# Portail pour la famille

[Italiano](README.md) · [English](README.en.md) · [Deutsch](README.de.md) · **Français** · [Español](README.es.md)

Le portail est la page web d'où la famille règle les téléphones équipés de SemplicePhone : tuiles, SOS,
rappels, messages, alertes. Vous l'installez vous-même, sur votre propre espace web : le développeur ne
le voit pas et n'en reçoit aucune donnée.

<p align="center"><img src="../../docs/images/portal-fr.png" width="720" alt="Éditeur du portail"></p>

## Installation

`index.php` est un fichier unique (PHP 8.1+, extension `sodium`). Téléchargez-le depuis la dernière
version ([index.php](https://github.com/francescosorzini-dev/SemplicePhone/releases/latest/download/index.php)),
qui porte déjà le bon numéro de version. Copiez-le dans un dossier de votre site, par exemple
`https://example.com/semplicephone/`. Au premier accès, il crée `data/`, protégé par `.htaccess`, et y
génère :
- la paire de clés Ed25519 (`signing.key`, droits 0600) ;
- le mot de passe du portail, choisi par vous.

Pour mettre le portail à jour, il suffit de remplacer `index.php` par celui de la nouvelle version : le
dossier `data/` reste tel quel.

## Langues

Le portail est en français, italien, anglais, allemand et espagnol. Il suit la langue du navigateur et
se change avec les liens en bas de page. Les alertes Telegram/e-mail arrivent dans la langue du
téléphone, ou dans celle choisie pour ce téléphone (onglet **Réglages** › « Langue des alertes »).

L'`index.php` de la version contient déjà tous les textes. Dans le dépôt, les textes sont dans
`lang/*.json`, que `embed-langs.php` intègre au moment de la publication. Pour essayer le portail depuis
le code source, copiez aussi le dossier `lang/` à côté d'`index.php`. Pour traduire, voir
[TRANSLATING.md](../../TRANSLATING.md).

## Connecter un téléphone

### Avec le code QR (à partir de 0.20)

Sur la page **Téléphones** du portail, il y a un code QR. Scannez-le avec l'appareil photo du téléphone
à connecter (ou avec Google Lens), ouvrez le lien et appuyez sur **« Connecter à SemplicePhone »**.
L'appli s'ouvre avec l'adresse et la clé déjà remplies, demande le code PIN des réglages et montre le nom
du site : elle ne se connecte qu'après **« Connecter »**.

<p align="center">
  <img src="../../docs/images/portal-qr-fr.png" width="430" alt="Code QR de connexion">
  <img src="../../docs/images/portal-pair-fr.png" width="180" alt="Page ouverte par le code QR">
  <img src="../../fastlane/metadata/android/fr-FR/images/phoneScreenshots/8_pair.png" width="180" alt="Confirmation sur le téléphone">
</p>

La page du lien (`?pair`) est publique, mais elle ne contient que des données non secrètes (adresse et
clé publique) : sans le code PIN, le téléphone ne se connecte pas. Il faut une adresse `https://` : avec `http://`, le
portail affiche un avertissement à la place du code QR, car le téléphone ne se synchronise qu'en https. Si l'appareil photo ne lit pas les
codes QR, on utilise une appli de lecture de QR ou la connexion à la main.

### À la main

1. Sur le téléphone : réglages (5 appuis rapides sur l'horloge ou sur un espace vide de l'accueil, puis
   le code PIN) › **Gestion à distance**. Vous y trouvez l'**identifiant du téléphone**.
2. Toujours sur le téléphone, saisissez l'adresse `https://…/semplicephone/?device={device}` et la
   **clé publique** affichées dans le portail. Puis activez et appuyez sur **« Mettre à jour »**.

### Après la connexion

Le téléphone apparaît dans le portail. Ouvrez-le et réglez tout sans toucher au code :
- **Configurer** :
  - **Écran** : aperçu de la grille ; touchez une tuile pour la modifier ou un « + » pour en ajouter une.
  - **SOS** : numéros, secondes d'appui, compte à rebours, texte du SMS, fiche pour les secours.
  - **Rappels** : heure, jours, titre et détail, répétitions, stock de comprimés. Par Tous les jours, Récurrents, Aujourd'hui, Demain,
    Après-demain, Prochainement et Passés ; un appui sur une ligne l'ouvre. Format de l'heure et de la date au choix (24/12 heures).
  - **Téléphone** : appels, aides à l'utilisation, sécurité et arnaques (aussi quelles applis de contrôle
    à distance autoriser et quelles autres surveiller par leur nom), confort (bonjour parlé avec « Météo
    de » : la tuile Météo qui donne le temps).
  - **Avancé** : la même configuration en JSON, pour qui préfère l'écrire à la main.
- **Communiquer** : messages et messages vidéo, « Faire sonner le téléphone », « Où est-il ? »,
  réponses vocales.
- **Ce qui se passe** : 7 derniers jours, alertes venues du téléphone, résultats des rappels.
- **Réglages** : versions précédentes, applis installées, calendrier familial, langue des alertes,
  téléphone réinstallé, copie sur un autre téléphone ou suppression.

Tant que le premier téléphone n'est pas prêt, le haut de la page montre un parcours en 5 étapes
(connecté, publié, appliqué, autorisations, alertes) avec ce qu'il faut faire pour chacune. Le
portail signale aussi les autorisations manquantes sur le téléphone, y compris l'économie de
batterie qui peut retarder rappels et alertes. **Feuille à imprimer** prépare une page pour qui aide
la personne : utilisation, numéros à appeler, fiche pour les secours et un espace pour écrire le
code PIN à la main.

Le portail signale ce qui manque avant de pouvoir appuyer sur **« Publier sur le téléphone »**.
Facultatif : définir un nouveau code PIN.

Le téléphone vérifie toutes les 15 minutes, s'il a du réseau. Quand il n'y a rien de nouveau, le serveur
répond `304` et la requête pèse quelques octets. Pour appliquer tout de suite, il y a « Mettre à jour »
sur le téléphone et, si c'est activé dans l'onglet **Téléphone** (édition Avancée de l'appli
seulement), le SMS « #ACTUALISER » envoyé depuis l'un des numéros SOS.

## Alertes immédiates

Depuis la page **Alertes** du portail, vous pouvez recevoir un message sur Telegram (conseillé) ou par
e-mail, par exemple quand :
- on appuie sur SOS (avec la position) ou le téléphone détecte une chute possible ;
- un rappel n'est pas confirmé ou un médicament va manquer ;
- la batterie passe sous le seuil ;
- un téléphone ne donne pas de nouvelles depuis N heures, puis quand il est de nouveau joignable ;
- un appel est bloqué, un message suspect arrive ou une appli de prise de contrôle à distance est
  installée ;
- la carte SIM est retirée ou changée, le téléphone n'est pas utilisé depuis des heures, on sort de la
  zone sûre ;
- la personne demande à être rappelée (« Tu m'appelles ? ») ou répond à voix haute à un message ;
- il manque au téléphone une autorisation nécessaire (par ex. le SOS n'ouvrirait que le clavier), et quand elle revient ;
- l'appli s'est fermée à cause d'une erreur (depuis la 0.21 : elle redémarre seule, l'alerte dit où c'est arrivé).

Il y a le bouton « Envoyer un message de test ». La vérification des téléphones silencieux démarre toute
seule à chaque requête, au plus toutes les 10 minutes. Si l'hébergement le permet, il vaut mieux
ajouter une tâche cron :

```
*/10 * * * * php /chemin/semplicephone/index.php cron
```

## Autres

- **Vraies applis** : le téléphone envoie la liste des applis installées, donc le menu « Quelle appli »
  montre celles-là.
- **Versions précédentes** : les 30 dernières publications de chaque téléphone peuvent être rechargées
  dans l'éditeur et republiées.
- **Copie** : la configuration d'un téléphone peut être copiée sur un autre.
- **Téléphones éteints exprès** : pour chacun, on peut désactiver l'alerte « injoignable ». Un téléphone
  peut aussi être retiré du portail.

## Sécurité

- Le téléphone n'applique que les enveloppes signées avec la clé du serveur et avec un `seq` plus élevé
  que la dernière appliquée. Une vieille enveloppe renvoyée (replay) est ignorée. Si le téléphone est
  connecté à un autre portail, le compteur repart de zéro.
- Chaque téléphone se présente avec un secret aléatoire, enregistré au premier contact (TOFU). Sans ce
  secret, on ne peut ni télécharger la configuration, qui contient des numéros de téléphone, ni envoyer
  de rapports.
- Si un téléphone est réinstallé ou remplacé, ouvrez « Le téléphone a été réinstallé ou remplacé ? »
  dans son onglet **Réglages** : le prochain téléphone qui se connecte avec ce code est accepté.
- Téléphone neuf ou réinitialisé avec un nouveau code : ouvrez-le dans le panneau, dans « Téléphone neuf
  ou réinitialisé ? » choisissez celui qu'il remplace et appuyez sur **Remplacer**. Configuration (avec le
  PIN), nom, réglages, historique, alertes et réponses vocales passent au nouveau ; l'ancien disparaît.
- Si vous perdez `data/signing.key`, il faut saisir à nouveau la nouvelle clé publique sur chaque
  téléphone. Gardez-en une copie sûre.
- Après 5 tentatives d'accès erronées (mot de passe ou code) depuis la même adresse, le portail attend
  15 minutes avant d'en accepter d'autres. Le comptage utilise l'adresse IP que voit PHP : si le portail
  est derrière un proxy ou un CDN (Cloudflare, par exemple), tout le monde arrive avec la même adresse,
  et quelqu'un pourrait bloquer l'accès à tous pendant 15 minutes. Dans ce cas, mieux vaut un hébergement
  direct.

### Validation en deux étapes (facultative)

<p align="center"><img src="../../docs/images/portal-access-fr.png" width="520" alt="Activation de la validation en deux étapes"></p>

Sur la page **Connexion** : en plus du mot de passe, le portail demande un code TOTP à 6 chiffres d'une
application d'authentification (Aegis, 2FAS, Google ou Microsoft Authenticator…).
1. Appuyez sur « Activer la validation en deux étapes » (une adresse `https://` est nécessaire).
2. Scannez le code QR avec l'application, ou saisissez la clé.
3. Saisissez le code affiché par l'application et appuyez sur « Confirmer et activer ».
4. Conservez les **8 codes de secours** qui apparaissent : chacun vaut une seule fois et remplace le
   code de l'application. Ils ne seront plus affichés ; on peut en créer de nouveaux depuis la même page.

L'horloge du serveur doit être juste (tolérance : 30 secondes). Téléphone et codes de secours perdus ?
Ouvrez `data/admin.json` sur le serveur et supprimez l'entrée `"totp"` : il ne reste que le mot de passe.

## Rapports

À chaque vérification, le téléphone envoie : niveau de batterie, version appliquée, résultat de la
dernière mise à jour et résultats des rappels (pris / reporté / non confirmé). Le portail les montre sur
la page du téléphone.
