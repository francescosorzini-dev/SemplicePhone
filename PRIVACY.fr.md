# Politique de confidentialité – SemplicePhone

[Italiano](PRIVACY.md) · [English](PRIVACY.en.md) · [Deutsch](PRIVACY.de.md) · **Français** · [Español](PRIVACY.es.md)

*Dernière mise à jour : 12 décembre 2026 (0.27.0). La [version italienne](PRIVACY.md) fait foi.*

SemplicePhone est un launcher (écran d'accueil) pour Android, logiciel libre distribué gratuitement par
Francesco Sorzini. Il n'a ni publicité, ni statistiques, ni compte, et n'envoie aucune donnée au
développeur.

## Données utilisées sur le téléphone

| Donnée | À quoi elle sert | Sort-elle du téléphone ? |
|---|---|---|
| Contacts (nom, numéro, photo) | tuiles d'appel, de SMS et d'appel vidéo | non |
| Position | seulement quand on appuie sur SOS, pour l'indiquer aux numéros d'urgence | seulement aux numéros SOS (SMS ou appli Messages) et, si activé, au portail du proche |
| Liste des applis installées | choisir l'appli à mettre dans une tuile ; reconnaître les applis de contrôle à distance (alerte anti-arnaque) | seulement si la gestion à distance est active, vers le portail du proche |
| Rappels et résultats (pris, reporté, non confirmé) | alarmes des médicaments | seulement si la gestion à distance est active |
| Niveau de batterie, version de l'appli | alerte de batterie faible | seulement si la gestion à distance est active |
| Numéros des appels bloqués | blocage des numéros inconnus (si activé) | seulement si la gestion à distance est active, vers le portail du proche |
| Photos choisies pour les tuiles ou les rappels | photos de famille, photo du médicament | non (les photos envoyées depuis le portail sont téléchargées par le téléphone) |
| Appels reçus et passés (numéro, type, heure), notés par le filtrage des appels ; dans l'édition Avancée le journal d'appels du système | tuile « Appels manqués » | non : ils restent sur le téléphone (3 derniers jours) |
| Messages non lus (expéditeur, appli, texte, depuis les notifications) | tuile « Messages non lus » et pastilles (toutes les éditions) | non : ils restent dans la mémoire du téléphone, ne sont ni enregistrés ni envoyés au portail |
| Copies de sauvegarde de la configuration | revenir à une version précédente, passer à un nouveau téléphone | non ; le fichier exporté va là où la personne qui l'exporte l'enregistre |
| Dossiers du téléphone liés à l'album | montrer photos et vidéos dans une tuile | non : le téléphone les lit seulement en local, avec une autorisation pour chaque dossier |
| Messages vidéo de la famille | les montrer en plein écran | envoyés par le proche sur son portail ; le téléphone les télécharge et les efface une fois regardés et fermés |
| Fiche pour les secours (médicaments, allergies, notes) | la montrer après le SOS | oui, si elle est remplie dans le portail ; elle reste sur le téléphone et dans le portail |
| Réponses vocales aux messages | les faire écouter à la famille | oui, au portail de la famille (les 30 dernières) |
| Expéditeur d'un message suspect (pas le texte) | prévenir la famille | oui, si l'alerte est active |
| Position pour la zone sûre (édition Avancée) | alerte de sortie/retour | seulement à la sortie et au retour, au portail |
| Erreurs qui ferment l'appli (type d'erreur, endroit dans le code, version) | prévenir la famille que l'appli s'est fermée toute seule | seulement si la gestion à distance est active, vers le portail du proche |
| Économie de batterie appliquée ou non à l'appli | prévenir que rappels et alertes peuvent arriver en retard | seulement si la gestion à distance est active |
| Mouvement (accéléromètre) pour les chutes | reconnaître une chute | non : il est analysé sur le téléphone, seule l'alerte va au portail |
| Image de l'appareil photo | tuile « Loupe » (agrandir et figer l'image) | non : elle n'est pas enregistrée |
| Position pour « Où suis-je ? » | dire à voix haute où l'on est | pour trouver l'adresse, le téléphone utilise le service d'Android et, s'il ne répond pas, OpenStreetMap (nominatim.openstreetmap.org) ; seulement les coordonnées |
| Adresses des fils d'actualité choisis | tuile « Actualités » | oui, le téléphone télécharge les actualités à ces adresses |
| Voix pour la recherche d'applis | trouver une appli en disant son nom | reconnue par le service vocal du téléphone (en général Google), en dehors de SemplicePhone ; l'appli ne reçoit que le texte |
| Coordonnées du lieu de la météo | tuile météo | oui, au service Open-Meteo (open-meteo.com) pour obtenir les prévisions ; aucune donnée personnelle |
| Stations de radio choisies | tuile « Radio » | oui, le téléphone se connecte à l'adresse de la station pour l'écouter |

## Gestion à distance (facultative, désactivée à l'installation)

Si un proche l'active, le téléphone se connecte à une adresse qu'il choisit : un portail qu'il installe
et gère sur son propre espace web. Le développeur de SemplicePhone ne le gère pas et n'en reçoit aucune
donnée.

Le téléphone envoie au portail :
- un identifiant aléatoire du téléphone ;
- les données du tableau marquées « gestion à distance » ;
- la configuration du téléphone (tuiles, rappels, SOS) et les photos choisies sur le téléphone, pour que
  le proche voie aussi les modifications faites sur le téléphone ;
- les accès qui manquent aux fonctions actives (par ex. « Afficher par-dessus les autres applis »), pour
  prévenir le proche ;
- les alertes de SOS (avec la position), de rappels non confirmés et d'appels bloqués ;
- la position à la demande du proche (« Où est-il ? »), seulement si c'est autorisé sur le téléphone ;
- l'accusé de lecture des messages de la famille et le résultat de « Faire sonner ».

Depuis le portail, le téléphone reçoit, signés, les messages écrits par le proche : ils restent sur le
téléphone jusqu'à ce qu'ils soient lus.

Si le proche saisit dans le portail l'adresse d'un calendrier (iCal), c'est le portail qui le lit et
transforme les rendez-vous des 14 jours suivants en rappels ; le téléphone reçoit seulement les rappels.

Le téléphone peut aussi se connecter au portail en scannant un code QR : la page qui s'ouvre contient
seulement l'adresse du portail et sa clé publique (des données non secrètes), et le téléphone demande
de toute façon le code PIN et une confirmation. Pour bloquer les tentatives répétées, le portail garde
pendant 15 minutes une empreinte (hash) de l'adresse IP de quiconque se trompe de mot de passe ou de code
d'accès.

La connexion utilise HTTPS. Les configurations reçues doivent être signées avec la clé du portail. Pour
arrêter l'envoi, il suffit de désactiver « Gestion à distance » ou de désinstaller l'appli ; les données
déjà envoyées sont effacées du portail.

## Autorisations

- Téléphone : pour appeler.
- Envoi de SMS (pas dans l'édition Google Play, tant que Google n'approuve pas l'exception pour les
  urgences) : pour le SMS du SOS avec la position, l'alerte de batterie faible et « Tu m'appelles ? ».
- Réception de SMS (édition Avancée seulement) : pour la commande « #ACTUALISER » envoyée par les
  numéros SOS.
- Contacts : pour les tuiles et pour reconnaître les contacts dans le filtrage des appels.
- Filtrage des appels (rôle choisi par l'utilisateur) : pour bloquer les numéros inconnus et pour la liste des appels manqués.
- Journal d'appels (édition Avancée seulement) : pour la liste des appels manqués, y compris ceux d'avant l'installation.
- Afficher par-dessus les autres applis : pour le bouton « Accueil », s'il est activé.
- Service de lecture au premier plan : pour la radio, qui continue écran éteint.
- Connexions non chiffrées (HTTP) : seulement pour les stations de radio qui diffusent sans HTTPS ; la
  gestion à distance utilise toujours HTTPS.
- Répondre aux appels et état du téléphone : pour la réponse automatique aux numéros SOS, si
  elle est activée (pour décrocher puis montrer l'écran d'appel), et pour le SOS en cascade (savoir si
  l'appel s'est terminé tout de suite, pour appeler le numéro suivant).
- Position : pour le SOS, « Où suis-je ? » et la zone sûre.
- Appareil photo : pour la tuile « Loupe ».
- Micro : pour les réponses vocales aux messages de la famille.
- Capteurs de mouvement à fréquence élevée et service « santé » au premier plan : pour la détection
  des chutes, si elle est activée.
- Modification des paramètres système : pour le grand texte, la mise en veille de l'écran et la
  luminosité, si activés.
- Position en arrière-plan (édition Avancée seulement) : pour la zone sûre, si elle est activée.
- Installation d'applis (édition Avancée seulement) : pour installer les mises à jour de
  SemplicePhone.
- Notifications et alarmes : pour les rappels.
- « Ne pas déranger » : pour enlever le mode silencieux.
- Administrateur de l'appareil : seulement si un proche l'active, pour bloquer les modifications
  accidentelles.

Toutes les éditions lisent les notifications (pastilles et « Messages non lus »), toujours et uniquement
sur le téléphone. L'envoi automatique du SMS du SOS existe dans les éditions hors Google Play ; sur Google
Play seulement si Google approuve l'exception pour les urgences.

## Mineurs

L'appli ne s'adresse pas aux mineurs.

## Contact

Questions : ouvrez un signalement sur
<https://github.com/francescosorzini-dev/SemplicePhone/issues>.
