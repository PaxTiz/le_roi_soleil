# Adapter le jeu au mobile

Ce qu'il faut changer pour qu'on joue au téléphone et à la tablette aussi bien qu'à l'ordinateur. État au 30 décembre
2026 : le jeu se joue sur un iPhone 15, fluide presque partout. L'appui long y remplace le survol ; rien n'est encore
adapté à la taille de l'écran.

Ce document détaille le chantier 1 de la [feuille de route](FEUILLE-DE-ROUTE.md#1-préparer-le-mobile). Comme elle, tout
y est proposé tant que ce n'est pas marqué « décidé ».

## Ce qui est décidé

- **Le jeu se joue couché**, sur téléphone comme sur tablette. C'est déjà le cas sur iOS (`iosApp/src/Info.plist` :
  paysage seulement, plein écran sur iPad, sans barre d'état), et sur Android (`sensorLandscape`, barres du système
  cachées).
- **Pas de carte « Quitter »** sur mobile : on quitte une application par le système. Apple refuse les applications
  qui se ferment d'elles-mêmes. Fait : le menu n'a cette carte que si `GameController` reçoit de quoi quitter, et seul
  l'ordinateur la lui donne.
- **Aucun raccourci clavier affiché** sur mobile : ni les touches dans les boutons (« Entrée », « Échap », « R »,
  « A »), ni les lignes d'aide qui les nomment. Fait : `GameController(keyboard = …)` répond à « l'appareil a-t-il un
  clavier ? », oui seulement sur l'ordinateur. `LocalKeyboard` le transmet : `InkButton` tait alors sa touche, les
  lignes d'aide du menu et de la collection disparaissent, et la carte du son ne parle plus de la touche S.
- **L'appui long remplace le survol**, le même sur tous les écrans. Fait : voir
  [le toucher](#le-survol-nexiste-pas).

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

**La table du téléphone** (`Handheld.kt`) garde la scène, l'habillage et les cartes : seule la marge de gauche change, et
la tablette comme l'ordinateur ne voient aucune différence.

- La marge passe de 250 à 380 unités, un peu moins sur un petit téléphone, et les colonnes de cartes se rapprochent.
- Les textes de l'interface grossissent jusqu'à 11 points et demi (`Legible`).
- Un bouton réagit sur 44 points de haut, mais n'en montre que 28 : plus grand, il écraserait son texte
  (`Handheld.button` et `Handheld.slack`).
- Le personnage rétrécit un peu. Sa réplique se pose par-dessus la marge le temps qu'il parle ; quand la Dame demande
  une carte, elle reste jusqu'au prochain geste.
- La bataille garde sa mise en scène et ses cartes. Les annonces et l'aide-mémoire s'élargissent avec leurs textes, et
  l'éclair d'une carte réagit bien au-delà de son dessin.
- Le passe-droit, toujours à sa place, puis les boutons deux par deux : « Indice » et « Annuler », « Infos » et « Menu ».
  « Infos » réunit les règles et les réglages. La sortie n'y est pas : on ne quitte pas une partie depuis ses réglages.

## 2. La zone sûre

Un téléphone couché a des bords qu'on ne peut pas couvrir : l'îlot dynamique (ou l'encoche) sur un côté, la barre
d'accueil en bas, les coins arrondis. Selon le sens où l'on tient le téléphone, l'îlot passe à gauche ou à droite.

**La règle** : les décors vont jusqu'aux bords ; les boutons, les bulles, les panneaux et les cartes restent dans la zone
sûre (`WindowInsets.safeDrawing` de Compose). Exemple déjà repéré : le haut de l'écran de bataille passe sous l'îlot.

**Fait** : `App` pose chaque écran dans la zone sûre, qui se réduit pour y tenir, et lui dit avec `LocalBleed`
(`Bleed.kt`) ce que l'écran cache autour. Les décors débordent d'autant jusqu'aux bords : les rideaux et la rampe, les
jardins, le noir des fondus, le mur derrière les tables, le salon de la bataille, les voiles derrière les panneaux. Un
décor dessiné en miroir, comme le théâtre, déborde du plus grand des deux côtés. Les bandes de couleur unie tout autour
du jeu ont été essayées puis écartées : trop laides.

**Fait aussi : le plateau épouse l'îlot.** La zone sûre d'iOS est la même des deux côtés : 62 points de chaque côté d'un
iPhone couché, quand l'îlot n'en prend que 48. `Bleed.of` part donc de la forme de l'écran (`DisplayShape`) :

- **Du côté de l'encoche**, une bande de toute la hauteur, large de l'encoche et 14 points. Le jeu n'y entre jamais. Au
  mur des tables, elle porte un pilastre de lambris, et un médaillon doré au cœur noir entoure l'encoche
  (`Paneling.kt`). Pas dans la bataille : rien ne s'y joue près des bords, donc son salon et son tapis vont jusqu'au bout,
  l'encoche posée dessus. Seuls ses textes restent hors de la bande.
- **En face**, seulement de quoi éviter le coin arrondi : un tiers de son rayon, une vingtaine de points.
- **En bas**, rien : la scène prend toute la hauteur (5 % plus grande sur un iPhone) et seul le décor passe sous la barre
  d'accueil. Ce qui se touche remonte au-dessus (`Bleed.floor`, `Bleed.lift`) ; la main de la bataille, qui dépasse du
  bas de l'écran par dessein, en garde autant de visible que sur un iPhone SE.

Android donne la place exacte des encoches et le rayon des coins (`displayCutout`, `getRoundedCorner`). iOS ne donne
rien de cela : la largeur de la zone sûre dit la famille (îlot ou encoche), le sens de l'écran dit le côté, les tailles
sont celles d'Apple. Faute de savoir, on retombe sur la zone sûre, jamais pire, et sans médaillon. `DisplayShapeTest`
joue huit écrans (iPhone à îlot des deux côtés, à encoche, SE, iPad, Android à trou central ou près d'un coin,
tablette), du menu jusqu'à la bataille : aucun bord vide, et rien de ce qui se touche sous une encoche, dans un coin
arrondi ou sous la barre d'accueil. Vérifié aussi dans l'émulateur du Pixel 9, sur son vrai trou de caméra.

À prévoir aussi :

- Masquer la barre d'accueil quand on joue, et faire passer d'abord au jeu les gestes qui partent des bords : sinon,
  glisser une carte vers le bas peut renvoyer à l'accueil. iOS le permet par l'écran qui affiche le jeu
  (`prefersHomeIndicatorAutoHidden`, `preferredScreenEdgesDeferringSystemGestures`) ; à vérifier avec Compose.
- Ne mettre aucune cible tout contre un bord.

## 3. Le toucher

### Le survol n'existe pas

Le doigt ne survole pas, et le premier toucher arrive en même temps que l'appui. **Décidé, et fait : l'appui long.**
Toucher joue, glisser déplace, garder le doigt posé renseigne, et le lever ne joue alors rien. Sur une carte des
familles, l'appui long l'ouvre en grand, comme dans la collection (`StudyScene.kt`) : où elle va, ce qu'elle sait faire,
et si elle le peut maintenant. Elle reste ouverte jusqu'à ce qu'on touche à côté. La souris garde son survol.

| Écran | Ce que montre le survol, ou l'appui long |
|---|---|
| Menu (`MenuScreen.kt`) | Le choix de la carte, et sa description en dessous |
| Table des familles (`FamilyScreen.kt`) | Où va la carte et ce que fait son éclair ; au doigt, la carte en grand |
| Bataille (`BattleScene.kt`) | Ce que fait la compétence de la carte ; au doigt, la carte en grand |
| Carte de l'aventure (`JourneyScreen.kt`) | L'estrade visée, une étape lointaine, le caprice du boss |
| Collection (`CollectionScreen.kt`) | Le nom de la carte, sans l'ouvrir |
| Solitaire classique (`BoardView.kt`) | Les cartes qu'on prendrait, et au doigt les piles où elles vont |
| Boutons (`InkUi.kt`, `App.kt`) | Leur reflet, à la souris seulement : l'appui a déjà son effet |

- **Le code** est dans `Pointer.kt` : `onPoint` pour un élément qui se clique, `awaitTouch` pour une table où l'on glisse.
  La durée de l'appui et la distance d'un glisser sont celles du système.
- **S'il n'y a rien à dire** (la pioche, une carte cachée), un doigt qui s'attarde joue comme les autres.
- **Au doigt, la pioche et les éclairs n'agissent qu'en levant le doigt** : avant, on ne sait pas s'il veut se renseigner.
- **Le geste s'annonce**, sans clavier, dans les règles de la table, ouvertes à la première partie, et au départ de chaque acte.
- **`TouchTest`** le joue au doigt sur chaque écran. Pas encore essayé sur un vrai téléphone.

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

- **Lignes d'aide**, cachées sans clavier (fait) :
  - « Flèches pour choisir, Entrée pour jouer » et « Flèches pour choisir, Entrée pour valider, Échap pour revenir »
    (`MenuScreen.kt`) ;
  - « Flèches pour choisir, Entrée pour ouvrir, Tab pour changer d'onglet, Échap pour revenir » et « Glisser : tourner.
    Maj + glisser : pivoter. Molette : zoomer. Double-clic : remettre droite. » (`CollectionWords.kt`). La seconde
    reviendra au doigt, avec les gestes de la collection ;
  - « Touche S, à tout moment. » (`GameController.kt`), remplacée par ce que le son coupe.
- **« Clique… »**, sept fois, à remplacer par « Touche… » ou un mot qui vaut pour les deux : le passe-droit et la carte
  à demander (`Words.kt`, `LadyScene.kt`, `FamilyController.kt`), les cartes à placer (`BattleScene.kt`), les estrades
  (`JourneyWords.kt`, fait).
- **Les touches dans les boutons** (le paramètre `shortcut` d'`InkButton`) : « Entrée », « Échap », « R », « A ».
  Cachées sans clavier (fait).

Une seule question, « l'appareil a-t-il un clavier ? », posée à la création de `GameController` et lue partout. Un iPad
avec son clavier pourrait garder les raccourcis : il faudrait alors y répondre en cours de partie.

## 5. Ce qui doit défiler

À la taille du téléphone, certains écrans ne tiendront pas, même une fois la scène réduite :

- **La collection** : fait. Sur téléphone, « Toutes » défile derrière les onglets, avec des cartes deux fois plus hautes ;
  une famille seule tient encore sans défiler. Le titre laisse sa place aux cartes, et l'aide ne s'affiche dans « Toutes »
  que le temps d'un doigt posé.
- **Les panneaux** : fait. Tout ce qui vient par-dessus le jeu passe par `Pane` (`Pane.kt`) : une hauteur maximale, le
  titre ou les onglets fixes en haut, les boutons fixes en bas, et le milieu qui défile s'il ne tient pas, au doigt, à la
  molette ou avec les flèches. Un fondu et un curseur doré disent qu'il reste à lire. La demande à la Dame garde presque
  toute la hauteur : ses 24 cartes se comparent d'un coup d'œil.
- **La carte de l'aventure** : fait, sans défilement. La scène tient entière ; ce sont ses textes, ses étiquettes et ses
  panneaux qui grossissent. L'aide quitte le bord de la scène, où elle passait sur les bougies, pour le rideau, en face
  des pièces. L'étiquette d'une étape se touche comme l'étape.

Un défilement doit se faire au doigt, à la molette et au clavier, et ne pas se confondre avec le glisser d'une carte.

## 6. La plateforme

- **Le son** : fait. Les sons sont calculés par le jeu, en échantillons ; `Speaker` les donne au système. Sur iOS, un
  `AVAudioPlayer` par son, en catégorie « ambient » : le bouton silence coupe le jeu, et la musique du joueur continue.
  Écouté sur un iPhone : tout va bien. Plus simple qu'AVAudioEngine, qui fait planter
  l'application si on joue pendant qu'un appel l'a arrêté. Sur Android, un `AudioTrack` par son, seize au plus. Pas encore
  essayé.
- **Mettre en pause** : quand l'application passe en arrière-plan, arrêter les animations et le son, puis reprendre au
  retour. Les sauvegardes, elles, sont déjà écrites après chaque coup : fermer l'application ne perd rien.
- **L'énergie** : le fond animé du solitaire, les bougies et les marionnettes redessinent sans cesse, jusqu'à 120 images
  par seconde sur les écrans ProMotion (`CADisableMinimumFrameDurationOnPhone`). À mesurer sur un appareil ; au besoin,
  limiter à 60, ou ralentir quand rien ne bouge.
- **La mémoire** : les images décodées restent en mémoire pour toute la partie, et celles de la collection sont trois
  fois plus fines que celles de la table. iOS ferme les applications trop gourmandes : à mesurer sur un appareil.
- **La fluidité** : mesurée sur un iPhone 15 en Release, pendant une aventure entière, le 31 décembre. Moins d'une image
  sur cent dépasse 20 ms. Le parquet des salons traçait près de 400 contours à bouts ronds par image, que Skia dessine
  lentement sur iOS : il est maintenant fait d'une centaine de longues lignes pleines, et les salons sont aussi fluides
  que les jardins. En part d'images lentes :

  | Scène | Jardins | Salons, le 30 | Salons, le 31 |
  |---|---|---|---|
  | Marche d'une estrade à l'autre | 1,7 % | 6,6 % | 1,1 % |
  | Plongée vers une table, et retour | 2,9 % | 19,2 % | 0,9 % |
  | Au repos, à une table | moins de 1 % | moins de 1 % | moins de 1 % |

  L'entracte passe sous 1 %. En s'asseyant à une table, la table retraçait tout son plateau, veines du bois et ombres
  comprises : une image de 80 à 170 ms. Elle pose maintenant l'image du plateau que la plongée peint déjà, et ses
  images restent à 16,6 ms ; en se levant, la pire est de 47 ms. Ce qui accroche encore, mesuré avec la tournée : une
  image de 40 à 45 ms au début de chaque plongée, une de 75 à 92 ms à la première plongée de chaque acte (l'image du
  plateau part vers la puce graphique), et 100 ms au premier lever du rideau. La première image dessinée après un repos
  est lente en entier, puis se réchauffe en deux ou trois images : sans doute l'appareil qui ralentit au repos, sur
  lequel le code n'a pas prise. Juste après une installation, iOS recompile ses programmes graphiques : l'acte I y est
  bien plus lent (921 ms au rideau). Mesurer donc au deuxième lancement. Pour mesurer, voir le
  [README](../README.md#mesurer-la-fluidité). Le simulateur sert à comparer deux versions, pas à juger la vitesse réelle.
- **Le mode jeu** : fait (`LSSupportsGameMode` dans `Info.plist`, à partir d'iOS 18.6). iOS réduit alors ce qui tourne en
  arrière-plan.
- **Installer sur un vrai iPhone** : le projet Xcode a son équipe de signature. Avec un compte Apple gratuit,
  l'application installée expire au bout de sept jours.
- **L'icône et l'écran de lancement** : l'application n'a pas encore d'icône sur iOS ; `packaging/icon.icns` peut servir
  de base. L'écran de lancement devrait avoir la couleur du rideau, pour ne pas flasher en blanc.
- **Les sauvegardes sur iOS** vont dans les réglages de l'application (`NSUserDefaults`) : à vérifier sur un appareil
  qu'elles survivent à une mise à jour.
- **Les vibrations** : rien n'y oblige, mais une petite vibration à la pose d'une carte ou à une victoire se sent bien
  au téléphone.
- **Android** : le jeu s'y lance et s'y joue, vu dans l'émulateur d'un Pixel 9 (Android 16) : le menu, le classique,
  l'aventure et une table. Il demande Android 10, pour le calque qui garde les décors peints. Restent son geste de
  retour, qui quitte le jeu, ses encoches, le son, à écouter, et le fond animé du solitaire, uni avant Android 13. Pas encore
  essayé sur un vrai téléphone, ni mesuré.

## Dans quel ordre

**Décidé** : préparer Android avant les corrections mobiles (la zone sûre, le toucher, la taille de l'écran…), pour les
faire proprement, une seule fois, sur les deux systèmes.

1. **La fluidité** sur iOS : assez bonne pour passer à la suite. Restent l'image longue au début de chaque plongée, la
   première plongée de chaque acte et le premier lever du rideau.
2. **Fait : préparer Android**. Le jeu s'y lance et s'y joue, sans rien adapter encore (voir la
   [feuille de route](FEUILLE-DE-ROUTE.md#1-préparer-le-mobile)).
3. **Fait : les petites choses décidées** : « Quitter » retiré, raccourcis cachés, interface dans la zone sûre et
   décors jusqu'aux bords. Puis le plateau qui épouse l'îlot, et la scène sur toute la hauteur.
4. **Fait : le geste qui remplace le survol**, l'appui long, le même partout.
5. **Fait : la taille sur téléphone**, sur tous les écrans : la table, la bataille, la carte de l'aventure, le menu, la
   collection avec le détail d'une carte, et le solitaire classique. Ce dernier grandit par pixels entiers : sa scène est
   parfois plus petite qu'ailleurs, et ses textes grossissent donc davantage.
6. **Le son sur téléphone**, la pause en arrière-plan, l'icône, et le geste de retour d'Android.
