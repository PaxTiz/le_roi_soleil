# Adapter le jeu au mobile

Ce qu'il faut changer pour qu'on joue au téléphone et à la tablette aussi bien qu'à l'ordinateur. État au 30 décembre
2026 : le jeu se lance dans le simulateur de l'iPhone 17 Pro, le menu s'affiche avec ses images, sa police et ses
dessins. Rien n'est encore adapté au toucher ni à la taille de l'écran.

Ce document détaille le chantier 1 de la [feuille de route](FEUILLE-DE-ROUTE.md#1-préparer-le-mobile). Comme elle, tout
y est proposé tant que ce n'est pas marqué « décidé ».

## Ce qui est décidé

- **Le jeu se joue couché**, sur téléphone comme sur tablette. C'est déjà le cas sur iOS (`iosApp/src/Info.plist` :
  paysage seulement, plein écran sur iPad, sans barre d'état). Android devra faire de même (`sensorLandscape`).
- **Pas de carte « Quitter »** sur mobile : on quitte une application par le système. Apple refuse les applications
  qui se ferment d'elles-mêmes.
- **Aucun raccourci clavier affiché** sur mobile : ni les touches dans les boutons (« Entrée », « Échap », « R »,
  « A »), ni les lignes d'aide qui les nomment.

## 1. La taille de l'écran

C'est le plus gros chantier. Tous les écrans dessinent sur une scène fixe de 1240 × 780 unités, réduite pour tenir dans
la fenêtre (`MIN_WIDTH`, `MIN_HEIGHT` de `FamilyLayout.kt`). Sur un téléphone couché, une fois la zone sûre retirée, la
scène est réduite de moitié :

| Appareil, couché | Points | Zone sûre, environ | Réduction | Texte de 17 unités | Bouton de 42 unités |
|---|---|---|---|---|---|
| iPhone 17 Pro | 874 × 402 | 750 × 381 | 0,49 | 8 points | 21 points |
| iPhone 16e | 844 × 390 | 730 × 369 | 0,47 | 8 points | 20 points |
| iPad mini | 1133 × 744 | 1133 × 724 | 0,91 | 15 points | 38 points |
| iPad Pro 13 pouces | 1376 × 1032 | 1376 × 1012 | 1,11 | 19 points | 47 points |

Apple conseille des textes d'au moins 11 points et des cibles d'au moins 44 points. La tablette passe presque telle
quelle ; le téléphone, non.

**Ce que ça demande sur téléphone** :

- Une scène plus petite, pour que tout grossisse. Pour que le texte de 17 unités fasse 11 points, la scène doit être
  réduite au plus à 0,65 : elle ne ferait plus qu'environ **1150 × 590 unités** dans la zone sûre d'un iPhone.
- Des boutons plus grands en unités : même à 0,65, un bouton doit faire 68 unités de haut pour atteindre 44 points.
- La place à revoir écran par écran : la table, la bataille, la carte de l'aventure, la collection. C'est l'étape « une
  maquette de la table sur téléphone » de la feuille de route, à faire avant d'ajouter d'autres écrans.
- Le format, aussi : un iPhone couché est bien plus allongé que la scène (2,2 contre 1,6). Les décors comblent déjà les
  côtés au menu ; ailleurs, cette largeur peut accueillir les boutons plutôt que les laisser sous la table.

## 2. La zone sûre

Un téléphone couché a des bords qu'on ne peut pas couvrir : l'îlot dynamique (ou l'encoche) sur un côté, la barre
d'accueil en bas, les coins arrondis. Selon le sens où l'on tient le téléphone, l'îlot passe à gauche ou à droite.

**La règle** : les décors vont jusqu'aux bords ; les boutons, les bulles, les panneaux et les cartes restent dans la zone
sûre (`WindowInsets.safeDrawing` de Compose). Exemple déjà repéré : le haut de l'écran de bataille passe sous l'îlot.

À prévoir aussi :

- Masquer la barre d'accueil quand on joue, et faire passer d'abord au jeu les gestes qui partent des bords : sinon,
  glisser une carte vers le bas peut renvoyer à l'accueil. iOS le permet par l'écran qui affiche le jeu
  (`prefersHomeIndicatorAutoHidden`, `preferredScreenEdgesDeferringSystemGestures`) ; à vérifier avec Compose.
- Ne mettre aucune cible tout contre un bord.

## 3. Le toucher

### Le survol n'existe pas

Le doigt ne survole pas, et le premier toucher arrive en même temps que l'appui. Voici où le jeu en dépend :

| Écran | Ce que montre le survol | Piste |
|---|---|---|
| Menu (`MenuScreen.kt`) | Le choix de la carte, et sa description en dessous | Toucher choisit et décrit, toucher de nouveau lance ; ou décrire chaque carte sur elle-même |
| Table des familles (`FamilyScreen.kt`) | Où va la carte pointée ; ce que fait l'éclair d'une compétence | Appui long, ou montrer l'aide de la carte touchée avant de la jouer |
| Bataille (`BattleScene.kt`) | La carte qu'on vise | La montrer pendant l'appui |
| Carte de l'aventure (`JourneyScreen.kt`) | L'estrade visée, une étape lointaine, le caprice du boss | Toucher une estrade la décrit, un bouton la confirme |
| Solitaire classique (`BoardView.kt`) | Les cartes jouables | Les montrer pendant qu'on glisse une carte |
| Boutons (`InkUi.kt`, `App.kt`) | Leur reflet | Rien : l'appui a déjà son effet |

C'est l'étape « remplacer le survol par un geste qui marche partout » de la feuille de route : un seul geste, le même
sur tous les écrans, qui marche aussi à la souris.

### Les gestes

- **Glisser une carte** : le doigt la cache. La carte prise doit se placer au-dessus du doigt.
- **La collection** se règle aujourd'hui à la souris et au clavier. Glisser fait tourner la carte, comme au doigt. Les
  autres gestes sont à remplacer :

  | Aujourd'hui | Sur mobile |
  |---|---|
  | Maj + glisser : pivoter | Tourner à deux doigts |
  | Molette, `+` et `−` : zoomer | Pincer |
  | Double-clic : remettre droite | Toucher deux fois (le code compte déjà les appuis, à vérifier au doigt) |
  | `Tab`, `1` à `5` : changer d'onglet | Toucher l'onglet |

- **Revenir en arrière** : Échap n'existe pas. Chaque écran doit avoir son bouton de retour visible, ce qui est déjà le
  cas presque partout (« Menu », « Retour »). Android a en plus son geste de retour, à brancher sur le même chemin.
- **Les commandes qu'on n'a qu'au clavier** : changer le son à tout moment (touche S, que les réglages annoncent),
  piocher au solitaire avec Espace. Le son a sa carte dans les réglages ; la pioche se touche déjà.

## 4. Les textes

Les textes qui nomment la souris ou le clavier, à réécrire ou à choisir selon l'appareil :

- **Lignes d'aide** :
  - « Flèches pour choisir, Entrée pour jouer » et « Flèches pour choisir, Entrée pour valider, Échap pour revenir »
    (`MenuScreen.kt`) ;
  - « Flèches pour choisir, Entrée pour ouvrir, Tab pour changer d'onglet, Échap pour revenir » et « Glisser : tourner.
    Maj + glisser : pivoter. Molette : zoomer. Double-clic : remettre droite. » (`CollectionWords.kt`) ;
  - « Touche S, à tout moment. » (`GameController.kt`).
- **« Clique… »**, sept fois, à remplacer par « Touche… » ou un mot qui vaut pour les deux : le passe-droit et la carte
  à demander (`Words.kt`, `LadyScene.kt`, `FamilyController.kt`), les cartes à placer (`BattleScene.kt`), les estrades
  (`JourneyWords.kt`).
- **Les touches dans les boutons** (le paramètre `shortcut` d'`InkButton`) : « Entrée », « Échap », « R », « A ».

Piste : une seule question, « l'appareil a-t-il un clavier ? », posée par la plateforme et lue partout. Un iPad avec son
clavier pourrait garder les raccourcis.

## 5. Ce qui doit défiler

À la taille du téléphone, certains écrans ne tiendront pas, même une fois la scène réduite :

- **La collection** : toutes les cartes d'un onglet sont posées sur la scène. Sur téléphone, il faudra les faire
  défiler, ou les répartir sur plusieurs pages.
- **Les règles** (« Règles » à table) : le texte, plus gros, débordera de son panneau.
- **La carte de l'aventure** : déjà prévu au chantier 4, « une carte qui défile ».

Un défilement doit se faire au doigt, à la molette et au clavier, et ne pas se confondre avec le glisser d'une carte.

## 6. La plateforme

- **Le son sur iOS** : `Speaker` est muet. Les sons sont calculés par le jeu, en échantillons : iOS peut les jouer par
  AVAudioEngine. La session audio doit respecter le bouton silence et laisser jouer la musique du joueur (catégorie
  « ambient »).
- **Mettre en pause** : quand l'application passe en arrière-plan, arrêter les animations et le son, puis reprendre au
  retour. Les sauvegardes, elles, sont déjà écrites après chaque coup : fermer l'application ne perd rien.
- **L'énergie** : le fond animé du solitaire, les bougies et les marionnettes redessinent sans cesse, jusqu'à 120 images
  par seconde sur les écrans ProMotion (`CADisableMinimumFrameDurationOnPhone`). À mesurer sur un appareil ; au besoin,
  limiter à 60, ou ralentir quand rien ne bouge.
- **La mémoire** : les images décodées restent en mémoire pour toute la partie, et celles de la collection sont trois
  fois plus fines que celles de la table. iOS ferme les applications trop gourmandes : à mesurer sur un appareil.
- **La fluidité** : à mesurer dans les jardins et à une table, d'abord dans le simulateur, puis sur un appareil. Le
  simulateur ne dit rien de la vitesse réelle.
- **Installer sur un vrai iPhone** : le projet Xcode a son équipe de signature. Avec un compte Apple gratuit,
  l'application installée expire au bout de sept jours.
- **L'icône et l'écran de lancement** : l'application n'a pas encore d'icône sur iOS ; `packaging/icon.icns` peut servir
  de base. L'écran de lancement devrait avoir la couleur du rideau, pour ne pas flasher en blanc.
- **Les sauvegardes sur iOS** vont dans les réglages de l'application (`NSUserDefaults`) : à vérifier sur un appareil
  qu'elles survivent à une mise à jour.
- **Les vibrations** : rien n'y oblige, mais une petite vibration à la pose d'une carte ou à une victoire se sent bien
  au téléphone.
- **Android** : son geste de retour, ses encoches, et le fond animé du solitaire, qui ne marche qu'à partir d'Android 13
  (voir la feuille de route).

## Dans quel ordre

1. **Les petites choses décidées** : retirer « Quitter », cacher les raccourcis, garder l'interface dans la zone sûre.
   Peu de code, et le jeu devient montrable sur un téléphone.
2. **Mesurer la fluidité** dans les jardins et à une table, dans le simulateur puis sur un iPhone.
3. **Le geste qui remplace le survol**, le même partout.
4. **La maquette du téléphone** : la taille de la scène, la table, la bataille, la carte, puis la collection et ce qui
   doit défiler.
5. **Le son sur iOS**, la pause en arrière-plan, l'icône.
6. **Android**, une fois tout cela réglé sur iOS.
