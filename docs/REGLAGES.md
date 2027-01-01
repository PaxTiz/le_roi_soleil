# Les réglages

Ce que le joueur peut régler, sur quels appareils, et comment c'est fait. Tout est **fait**, sauf la langue.

Un réglage se déclare une seule fois, dans `Settings.rows` (`shared/src/settings/Settings.kt`) : il apparaît alors au menu,
à une table, au classique et sur la carte de l'aventure, avec la même ligne. Le dessin des lignes et du panneau est dans
`shared/src/kit/Setting.kt`.

## Les principes

- **Décidé : un onglet par catégorie.** À une table, les règles prennent le premier, et les réglages suivent.
- **Décidé : un écran à eux.** Au menu, ni bannière ni carte : le panneau est seul, au milieu, sur tous les appareils. Il garde la
  même taille d'un onglet à l'autre, et ses textes ne sont pas plus gros que ceux du jeu.
- **Décidé : pas de description inutile.** Une ligne n'a une explication que si elle apprend quelque chose que son nom ne dit
  pas. Personne n'a besoin qu'on lui explique un curseur de volume.
- **Décidé : une ligne absente plutôt que grisée** quand l'appareil n'est pas concerné.
- **Tout s'applique et s'enregistre aussitôt** : pas de bouton « Valider ».
- **Les réglages ont leur propre sauvegarde**, `reglages.properties` : remettre le jeu à zéro ne les touche pas. Les volumes,
  rangés autrefois avec le classique, y sont recopiés au premier lancement.

## La liste

« Ordinateur » : macOS, et tout appareil à clavier et souris. « Mobile » : téléphone et tablette, iOS et Android.

### Affichage

| Réglage | Contrôle | Où | Au départ |
|---|---|---|---|
| **Mode fenêtré** | Interrupteur | Ordinateur. Éteint, le jeu est en plein écran | Allumé |
| **Taille de la fenêtre** | Pas à pas, parmi les tailles qui tiennent sur l'écran | Ordinateur, en mode fenêtré. C'est le seul moyen de la changer : la fenêtre ne s'étire pas à la souris | 1240 × 780 |
| **Échelle de l'interface** | Choix court : Petite, Normale, Grande | Partout. « Grande » grossit les textes, et ce qui les porte, de 20 %, ou de 12 % au téléphone, où ils sont déjà agrandis. « Petite » les réduit de 12 % : au téléphone, ils passent sous les 11 points conseillés, mais c'est le joueur qui choisit | Normale |
| **Côté des commandes** : le personnage et les boutons | Choix court : À gauche, À droite | Mobile | À gauche |
| **Vitesse des animations** : les cartes, les batailles, les dialogues et la scène | Choix court : Posée, Normale, Vive | Partout | Normale |
| **Mouvements réduits** | Interrupteur | Partout | Comme le système |
| **Économie d'énergie** | Interrupteur | Partout | Éteint |

- **Mouvements réduits** remplace par un fondu au noir la plongée vers une table, le rideau et le changement de décor ;
  retire les gros plans, les secousses et les cartes qui rebondissent à la victoire ; pose les cartes du menu sans ressort ;
  et passe l'écran de lancement. Les cartes, elles, glissent toujours : c'est le jeu. Tant que le joueur n'y touche pas, le
  jeu suit le système (`Hardware.calm`).
- **Économie d'énergie** coupe les mimiques au repos (`LocalLively`) : rien ne se redessine tant que rien ne se passe. Ce
  qu'on y gagne en batterie reste à mesurer sur un appareil.

### Son

| Réglage | Contrôle | Où | Au départ |
|---|---|---|---|
| **Volume général** | Curseur | Partout. Sur iPhone, la ligne rappelle que le bouton silence coupe aussi le jeu | 80 % |
| **Musique** | Curseur | Partout | 70 % |
| **Bruitages** | Curseur | Partout | 100 % |
| **Voix** : le babil des personnages | Curseur | Partout | 100 % |
| **Couper la musique en arrière-plan** | Interrupteur | Ordinateur. Sur mobile, elle se tait toujours | Allumé |
| **Vibrations** | Interrupteur | Téléphone qui sait vibrer | Allumé |

Les vibrations suivent les bruitages (`Sfx.pulse`) : légère à la pose d'une carte, plus ferme pour un refus, forte pour un
choc ou une victoire. Elles restent quand le son est coupé.

### Commandes

Sur ordinateur seulement : toutes les touches, sur deux colonnes pour les voir ensemble, et de quoi les changer. C'est aussi la
liste des raccourcis clavier.

- **Une touche ne sert qu'à une commande**, partout dans le jeu. Donner une touche déjà prise **échange** les deux : aucune
  commande ne se retrouve sans touche, et il n'y a jamais d'ambiguïté.
- Échap renonce à changer une touche, sauf pour la commande « Revenir ».
- Les lettres sont lues par caractère, et non par position : elles marchent en AZERTY comme en QWERTY.
- Les boutons et les lignes d'aide montrent la touche choisie.
- « Touches d'origine » n'apparaît que si l'une d'elles a changé.
- Trois choses ne se changent pas : Cmd+Z, qui annule toujours, `1` à `5` pour les onglets de la collection, et Maj.

Le clavier est lu dans `shared/src/Keyboard.kt`, et les commandes sont dans `shared/src/settings/Keys.kt`.

### Autre

| Réglage | Contrôle | Où |
|---|---|---|
| **Remettre à zéro** | Ouvre une page qui dit ce qui sera perdu, puis un bouton rouge | Au menu seulement |
| **À propos** : version, crédits, et les licences en entier | À lire sur place ; chaque licence ouvre une page | Partout |

La version est écrite dans `About.kt` : la changer en même temps que dans `packaging/macos.sh`.

### À venir

**La langue**, en tête d'« Autre », quand il y en aura une deuxième. Il faut d'abord sortir les textes du code.

## La fenêtre

Elle se choisit dans les réglages et ne s'étire pas : le jeu garde ses proportions. Tout est dans `DesktopWindow`
(`desktopApp/src/Main.kt`). Sur Windows et Linux, elle n'est pas redimensionnable, sauf le temps du plein écran. Sur macOS,
changer cela autour d'un plein écran fait planter AppKit : elle le reste donc toujours, mais sa taille la plus petite est aussi
la plus grande. Entrer ou sortir du plein écran par le système change le réglage. Essayé sur macOS ; **à essayer sur Windows et
sur Linux**.

## Les contrôles

| Contrôle | Pour quoi | Dans `Setting` |
|---|---|---|
| **Interrupteur** | Oui ou non | `Switch` |
| **Curseur** | Une quantité, comme un volume | `Slider` |
| **Choix court** | Deux ou trois possibilités, toutes visibles, celle qui est choisie en jaune | `Pick` |
| **Pas à pas** | Une valeur parmi beaucoup | `Step` |
| **Ligne qui ouvre une page** | Quelque chose à lire, ou à confirmer | `Link`, et `Page` |
| **Touche** | Une commande et sa touche | `KeyCap` |

Tous gardent la même ligne : le nom à gauche, le contrôle à droite. Ce qui ne se rattrape pas n'est jamais en jaune.

**Au clavier**, au menu comme en pleine partie : haut et bas changent de ligne, gauche et droite règlent, Entrée bascule ou
ouvre, Tab change d'onglet, Échap referme la page, puis le panneau. Seul « Tout effacer » demande la souris : une touche
pressée deux fois ne doit pas effacer une aventure.

### Le curseur

- **Au doigt** : 44 points de haut pour l'attraper, et toucher le rail y amène le bouton. Un geste horizontal règle, un
  geste vertical fait défiler le panneau.
- **Au clavier** : par pas de 5 %.
- **Le son s'entend en le réglant** : la musique suit le curseur pendant qu'il glisse, et un court bruitage sonne quand
  on le lâche.
- **À zéro, c'est coupé**, sans oublier le volume. La touche S coupe et remet.
