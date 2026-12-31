# Les réglages

Tout ce que le joueur pourra régler, sur quels appareils, et avec quel contrôle. Seul le volume général existe
aujourd'hui. Sauf mention « décidé », la liste est une proposition.

Un réglage se déclare une seule fois, dans `GameController.settings` : il apparaît alors au menu et en pleine partie,
avec la même ligne. Le dessin des lignes est dans `shared/src/kit/Setting.kt`.

## La liste

« Ordinateur » : macOS, et tout appareil à clavier et souris. « Mobile » : téléphone et tablette, iOS et Android.

### Son

| Réglage | Contrôle | Ordinateur | Mobile | Au départ | Il faut d'abord |
|---|---|---|---|---|---|
| **Volume général** (décidé) | Curseur | **Fait**. La touche S coupe et remet | Affiché, mais `Speaker` y est encore muet : il ne règle rien | 80 % | Le son sur mobile |
| **Musique** (décidé : séparée des bruitages) | Curseur | Oui | Oui | 70 % | De la musique (chantier 5) |
| **Bruitages** (décidé : séparés de la musique) | Curseur | Oui | Oui | 100 % | Ranger chaque son dans une famille |
| **Voix** : le babil des personnages | Curseur | Oui | Oui | 100 % | Comme les bruitages |
| **Couper le son en arrière-plan** | Interrupteur | Oui | Non : toujours coupé | Allumé | Savoir quand la fenêtre n'est plus au premier plan |

Sur iPhone, le bouton silence coupe aussi le jeu : ce n'est pas un réglage, mais la ligne du volume devra le dire.

### Affichage

| Réglage | Contrôle | Ordinateur | Mobile | Au départ | Il faut d'abord |
|---|---|---|---|---|---|
| **Plein écran** | Interrupteur | Oui | Non : toujours en plein écran | Éteint | Changer l'état de la fenêtre depuis `desktopApp/` |
| **Taille des textes** | Choix court : Normale, Grande | Oui | Oui : s'ajoute à l'agrandissement du téléphone | Normale | Vérifier que chaque panneau défile en « Grande » |
| **Mouvements réduits** : ni secousses, ni plongées, ni rideau qui traverse l'écran | Interrupteur | Oui | Oui | Comme le système | Lire le réglage du système, et prévoir un fondu à la place |
| **Économie d'énergie** : 30 images par seconde quand rien ne bouge | Interrupteur | Non | Oui | Éteint | Mesurer la batterie sur un appareil : si le jeu peut ralentir seul, ce réglage est inutile |

### Jeu

| Réglage | Contrôle | Ordinateur | Mobile | Au départ | Il faut d'abord |
|---|---|---|---|---|---|
| **Vitesse** des cartes, des batailles et des dialogues | Choix court : Posée, Normale, Vive | Oui | Oui | Normale | Une seule horloge pour toutes les animations |
| **Vibrations** | Interrupteur | Non | Téléphone seulement | Allumé | Les vibrations elles-mêmes ([MOBILE.md](MOBILE.md#6-la-plateforme)) |
| **Commandes** : de quel côté se tiennent le personnage et les boutons | Choix court : À gauche, À droite | Non | Oui | À gauche | Retourner la marge de la table, îlot compris |
| **Langue** | Liste | Oui | Oui | Celle du système | Sortir les textes du code. À ne montrer qu'à partir de deux langues |

### Partie

| Réglage | Contrôle | Ordinateur | Mobile | Au départ | Il faut d'abord |
|---|---|---|---|---|---|
| **Raccourcis clavier** : la liste, à lire | Ligne qui ouvre une page | Oui | Non, sauf clavier branché | | |
| **Remettre à zéro** : aventure, compétences et records | Action à confirmer | Oui | Oui | | Dire exactement ce qui sera perdu. La partie en cours reste si le joueur annule |
| **À propos** : version, crédits, licences | Ligne qui ouvre une page | Oui | Oui | | Obligatoire avant de publier, pour les licences (police, bibliothèques) |

## Les contrôles

| Contrôle | Pour quoi | État |
|---|---|---|
| **Interrupteur** | Oui ou non | **Fait** : `Setting.Switch`. Aucun réglage ne s'en sert encore |
| **Curseur** | Une quantité, comme un volume | **Fait** : `Setting.Slider` |
| **Choix court** | Deux ou trois possibilités, toutes visibles | À faire |
| **Liste** | Plus de trois possibilités | À faire, avec la langue |
| **Ligne qui ouvre une page** | Quelque chose à lire | À faire. Le chevron de `Choice` à droite |
| **Action à confirmer** | Ce qui ne se rattrape pas | À faire. Un bouton, puis un panneau qui répète ce qui sera perdu ; jamais en jaune |

Tous gardent la même ligne : le nom et son explication à gauche, le contrôle à droite.

### Le curseur

- Un rail, rempli en jaune jusqu'à un bouton rond, et la valeur en pourcentage à droite.
- **Au doigt** : 44 points de haut pour l'attraper, et toucher le rail y amène le bouton. Un geste horizontal règle, un
  geste vertical fait défiler le panneau.
- **Au clavier**, au menu : gauche et droite, par pas de 5 %. Haut et bas changent de ligne, Entrée coupe et remet. En
  pleine partie, les flèches ne font que défiler : il faudra y désigner une ligne, comme au menu.
- **Le son s'entend en le réglant** : un court bruitage quand on lâche. Avec plusieurs volumes, ce sera un son de la
  famille qu'on règle.
- **À zéro, c'est coupé.** La touche S coupe sans oublier le volume, et le remet.
- Une sauvegarde d'avant le curseur, son coupé, le garde coupé : le remettre donne 80 %.

### Le choix court

Une réglette, comme les onglets, mais plus petite et à droite de la ligne. L'option choisie est en jaune, comme un
interrupteur allumé ; le sombre reste aux onglets.

## Quand la liste s'allonge

- **Des titres, pas des onglets** : Son, Affichage, Jeu, Partie, dans le même panneau qui défile. En pleine partie, les
  onglets servent déjà à séparer les règles des réglages.
- **Une ligne absente plutôt que grisée** quand l'appareil n'est pas concerné.
- **Tout s'applique et s'enregistre aussitôt** : pas de bouton « Valider ».
- **En pleine partie**, tous les réglages sont là, sauf « Remettre à zéro » et « Langue », réservés au menu.

## Dans quel ordre

1. **Fait : le curseur et le volume général**. Restent les bruitages et les voix, puis le son sur mobile, sans quoi le
   curseur n'y règle rien.
2. **Les réglages sans rien à construire avant** : plein écran, raccourcis clavier.
3. **Avec le mobile** : vibrations, taille des textes, commandes à droite.
4. **Avec la musique** (chantier 5) : son curseur.
5. **Avant de publier** (chantier 7) : à propos, remise à zéro, mouvements réduits, vitesse. L'économie d'énergie, si les
   mesures la demandent. La langue, si le jeu est traduit.
