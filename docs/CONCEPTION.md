# Conception du jeu

État des décisions au 28 décembre 2026, avant le développement du premier prototype.

Chaque partie sépare ce qui est **décidé** de ce qui est seulement **proposé** (évoqué, mais pas encore
validé). Les trous connus sont listés dans [Questions ouvertes](#questions-ouvertes).

## L'idée en une phrase

Un solitaire où les cartes sont les membres de quatre familles, du bébé à l'ancêtre, et où l'on n'est pas
seul à la table : des adversaires tricheurs et drôles y imposent leurs propres jeux.

## Intentions

**Décidé**

- Ni une copie de [solitaire(ish)](https://apps.apple.com/fr/app/solitaire-ish/id6746262752), le point de
  départ, ni un solitaire de plus sans âme.
- Un jeu **incrémental** : ce qu'on débloque reste acquis.
- Un **mélange** du solitaire avec d'autres jeux de société.
- Un rythme en partie donné par des **événements aléatoires**.
- Une structure inspirée d'[Inscryption](https://fr.wikipedia.org/wiki/Inscryption) : on avance sur une
  carte du monde, de rencontre en rencontre, avec des bonus et des malus.
- Un ton **joyeux, presque enfantin**.

**Le filtre pour tout nouveau jeu ou toute nouvelle règle**

1. Ça s'explique en une phrase, et n'importe qui peut y jouer.
2. Ça reste dans l'esprit jeu de plateau ou jeu de cartes : ni réflexes, ni adresse à la souris.
3. Ça laisse un vrai choix au joueur. Le hasard propose, il ne punit pas sans recours.
4. Ça agit sur le solitaire en cours. Ce n'est pas un mini-jeu à côté.

## Les cartes

### Quatre familles (décidé)

Elles remplacent cœur, pique, trèfle et carreau. L'alternance rouge/noir devient l'alternance entre les
**vivants** et les **pas très vivants**.

| Famille | Camp | Le bébé | L'ancêtre |
|---|---|---|---|
| Pirates | Vivants | Tétine et cache-œil | Plus de bois que de jambes |
| Dinosaures | Vivants | Encore dans l'œuf | Un fossile |
| Fantômes | Pas très vivants | Sous un mouchoir | Un drap rapiécé, avec boulet |
| Robots | Pas très vivants | Un grille-pain | Une machine à vapeur |

Une famille ne porte qu'une couleur, un symbole et son camp. Les compétences viennent de l'âge, pour ne pas
avoir deux systèmes à retenir. Des pouvoirs propres aux familles pourront arriver plus tard, comme
récompenses à débloquer (proposé).

### Six âges (décidé)

Le solitaire se joue selon l'âge des personnages, qui remplace la valeur des cartes :

1. Bébé
2. Enfant
3. Ado
4. Parent
5. Grand-parent
6. Ancêtre

Quatre familles de six âges font un jeu de **24 cartes**. Dans une colonne, on descend du plus vieux au plus
jeune en alternant les camps. On range chaque famille du plus jeune au plus vieux.

## Les compétences

### Un âge, un verbe (décidé)

Chaque âge a un seul verbe, décliné dans chaque jeu : le joueur retient six verbes, pas vingt-quatre règles.
C'est aussi ce qui donne de la valeur aux petites cartes, inutiles dans un solitaire ordinaire.

| Âge | Solitaire | Bataille | Mikado |
|---|---|---|---|
| **1. Bébé : appelle** | Le 2 de sa famille remonte sur sa pile | S'il perd, un proche prend sa place | Premier faux pas pardonné |
| **2. Enfant : se faufile** | Sort même avec une carte sur lui | Peut fuir après avoir vu l'adversaire | Risque divisé par deux |
| **3. Ado : désobéit** | Ignore l'alternance | La plus petite carte gagne | Prend deux cartes, risque doublé |
| **4. Parent : porte** | S'installe dans une colonne vide avec sa pile | Ajoute l'âge d'un petit de sa famille | Tient le tas : prochaine prise sans risque |
| **5. Grand-parent : devine** | Révèle deux cartes cachées | Voit la carte adverse avant de choisir | Voit ce qui va bouger |
| **6. Ancêtre : impose** | L'adversaire passe son tour | Gagne d'office | Le Roi passe son tour |

La colonne des 7 familles reste à écrire, sur le même principe.

L'ado et l'ancêtre paraissent les plus difficiles à équilibrer : à vérifier en simulation.

### Ce qui en fait une mécanique (décidé)

- **La fatigue.** Une carte qui utilise sa compétence s'endort jusqu'au prochain retournement de la pioche.
  L'ancêtre, lui, dort pour toute la table.
- **Le dilemme.** Une carte rangée est rentrée chez elle et n'aide plus. Ranger vite ou garder ses atouts :
  c'est le cœur du jeu.
- **Le déblocage.** On commence avec deux verbes, l'enfant et le parent. Les autres se débloquent pour
  toujours, puis s'améliorent.

## Les adversaires

**Décidé** : trois adversaires, chacun avec son jeu, tous mauvais joueurs, bavards et attachants. Ils jouent
avec les mêmes cartes que nous.

**Proposé** : l'adversaire joue chaque fois qu'on retourne la pioche. Cela crée de la tension sans
chronomètre.

### Le Valet : la bataille

Il pose une carte, on choisit laquelle lui opposer, la plus forte l'emporte. Il triche, avec parfois une carte
dans la manche, et on peut le prendre sur le fait.

### La Dame : les 7 familles

Au solitaire, il manque toujours une carte : ici, c'est elle qui l'a en main.

- « Dans la famille Pirate, je voudrais la grand-mère. » Si elle l'a, elle la donne.
- Sinon, « Pioche ! », et elle prend une carte de notre pioche.
- Puis c'est à elle de demander. Il faut déjà posséder une carte d'une famille pour en demander une autre :
  ses questions trahissent donc ce qu'elle cache.

### Le Roi : le Mikado

Il jette des cartes en vrac, les unes sur les autres. Celles que rien ne recouvre se prennent sans danger. On
peut tirer une carte coincée, avec un **risque affiché d'avance** ; si le tas bouge, c'est à lui de jouer. C'est
un pari, pas un test de précision.

## L'aventure

**Décidé**

- On avance sur une carte du monde à chaque table gagnée. Les rencontres apportent bonus, malus et surprises.
- Après une défaite, on **recommence depuis le début**, en conservant **tout ce qui a été débloqué**.

**Proposé**

| Perdu avec l'aventure | Gardé pour toujours |
|---|---|
| Position sur la carte, pièces, bonus temporaires | Cartes, familles, compétences, colonnes, automatismes |

- Trois vies par aventure ; abandonner une table en coûte une.
- Séparer la **collection**, qui grandit toujours, du **petit paquet** qu'on compose avant de partir. Sans cela,
  chaque déblocage rallongerait les parties.
- Des automatismes à débloquer, par exemple les bébés qui se rangent seuls.

### Pourquoi des tables courtes

On ne peut pas exiger de gagner un Klondike complet pour avancer. Un robot qui suit simplement les indices du
jeu n'en gagne que 27 % en pioche 1 et 6 % en pioche 3 : trop d'aventures s'arrêteraient sur une mauvaise donne.
D'où un petit paquet, moins de colonnes, et des tables qui doivent presque toujours pouvoir être gagnées, ce
qui se vérifie en simulation.

## Les événements

**Décidé** : des événements aléatoires rythment le jeu.

**Proposé** : ils existent sur la carte du monde (rencontres, marchés, pactes) et à table, et racontent des
histoires de famille. Quelques pistes :

- un mariage permet à deux familles de s'empiler ensemble ;
- un enfant fugue ;
- deux grands-pères se fâchent ;
- le Valet éternue et mélange une colonne, mais nous laisse choisir laquelle.

## Direction artistique

**Décidé**

- Illustrations en pixel art, textes jamais en pixels (police Lexend).
- Application de bureau en Kotlin, interface entièrement sur mesure, aucune trace de Material Design.
- Le jeu doit rester lisible avec une **vue floue en fin de soirée**. Une information importante passe par la
  couleur et la silhouette, jamais par la seule forme d'une lettre.

**À faire**

- 24 portraits. Les quatre familles ont des silhouettes trop différentes (chapeau, museau, drap, tête carrée)
  pour partager un même dessin.
- Un gros chiffre d'âge sur chaque carte, et un fond qui distingue nettement les deux camps.
- Refaire l'épreuve du flou avec les nouvelles cartes : les couleurs actuelles distinguent roi, dame et valet,
  pas des familles.

## Premier prototype

**But** : savoir si « l'âge change ma façon de jouer » est amusant, avant de construire quoi que ce soit autour.

**Contenu**

- Un solitaire à 24 cartes, avec les quatre familles et les six âges.
- La bataille contre le Valet et ses répliques.
- Les compétences, la fatigue et le dilemme du rangement.
- Une entrée à part dans le menu. Le solitaire classique reste intact.

**Hors du prototype** : la carte du monde, la Dame, le Roi, la collection, les événements hors de la table.

**Vérification** : simuler un grand nombre de parties pour régler le nombre de colonnes, la durée et le taux de
victoire, puis y jouer. Si cinq minutes ne donnent pas envie de relancer, une carte du monde n'y changera rien.

**Ordre ensuite** : la Dame, puis le Roi. Le Mikado est le plus gros morceau, car le jeu ne connaît que des
colonnes, pas des tas en vrac.

### Ce que cela change dans le code

- `Card` porte une des quatre couleurs classiques (`Suit`) et un rang de 1 à 13 : à généraliser en famille et
  âge, sans casser le Klondike.
- Les compétences sont de nouveaux coups, que `Rules` ne prévoit pas encore : ses règles disent où une carte peut
  se poser et ce qu'elle rapporte.
- La sauvegarde rejoue les coups depuis la graine. Les compétences et les choix de l'adversaire doivent donc être
  rejouables à l'identique : même graine, mêmes coups, même partie.

## Questions ouvertes

**À trancher pour le prototype**

1. Que gagne-t-on et que perd-on à la bataille ? L'enjeu n'est pas fixé.
2. Quelles cartes peut-on opposer au Valet : toutes les cartes visibles, ou seulement celles du dessus des
   colonnes ?
3. Qui l'emporte quand deux règles se contredisent, par exemple un ado (« la plus petite gagne ») face à un
   ancêtre (« gagne d'office ») ? Et que se passe-t-il en cas d'égalité ?
4. Le Valet utilise-t-il aussi les compétences de ses cartes ?
5. Qui peut occuper une colonne vide, en dehors du parent ? Dans un Klondike, seule la plus haute carte y a droit.
6. Que devient « Annuler » après une bataille ou une carte révélée ? Revenir en arrière en ayant vu la suite
   permettrait de tricher.
7. Quand perd-on une table ?
8. Avec seulement deux verbes au départ, faut-il un moyen de tous les essayer dans le prototype ?

**Pour plus tard**

- La colonne des 7 familles dans le tableau des compétences.
- Comment les compétences s'améliorent.
- À quoi servent les pièces.
- Le contenu de la carte du monde et la façon dont on y choisit son chemin.
- Le nom du jeu.

## Idées écartées

| Idée | Raison |
|---|---|
| Dames et échecs | Règles trop compliquées à apprendre et à programmer |
| 1, 2, 3, soleil | Pas un jeu de plateau |
| Pouilleux, Memory | Remplacés par la bataille et les 7 familles |
| Familles Boulanger et Jardinier | Des métiers, pas des univers |
| Trois tempéraments par tranche d'âge | Trop peu : chaque âge a maintenant sa compétence |
| Un pouvoir par famille dès le départ | Trop à retenir en plus des âges |
| Ambiance inquiétante à la Inscryption | On préfère un ton joyeux |
