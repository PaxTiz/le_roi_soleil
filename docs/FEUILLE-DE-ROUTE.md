# Feuille de route

Ce qu'il reste à faire, dans quel ordre, et pourquoi. État au 29 décembre 2026.

Les règles et les décisions du jeu restent dans [CONCEPTION.md](CONCEPTION.md). Ici, **tout est proposé** tant que ce
n'est pas marqué « décidé ». Quand un chantier se termine, ses décisions passent dans la conception et il se réduit à
une ligne ici.

## Ce qui est décidé

- **La rejouabilité passe avant tout.** Deux aventures ne doivent plus se ressembler. Voir
  [ce qui doit changer à chaque partie](#ce-qui-doit-changer-à-chaque-partie).
- **Le mobile se prépare tôt.** Le jeu sera presque identique sur ordinateur et sur écran tactile.
- **Une aventure doit durer beaucoup plus que les dix minutes actuelles.** La durée exacte reste à trouver en jouant.
- **Les boss se jouent au solitaire, et ils sont difficiles.** Les mini-jeux à côté sont libres, tant qu'ils restent des
  **jeux de table**. Ils rapportent des pièces, qui achètent des améliorations chez le marchand, qui aident à battre les
  boss.
- **Il y aura beaucoup de mini-jeux**, en quatre catégories. Chacun est la variante simplifiée d'un vrai jeu. À une
  étape, on choisit un jeu tiré dans chaque catégorie, ou une pioche au hasard. Voir [le catalogue](MINI-JEUX.md).
- **Perdre contre un boss coûte une bougie. Le battre en rallume une**, s'il en manque.
- **L'ordre des chantiers 1 à 7** ci-dessous. Le chantier 0, ajouté ensuite, reste à confirmer.

## Ce qui doit changer à chaque partie

**Aujourd'hui**, d'une aventure à l'autre, changent la donne, l'ordre des rencontres, les leçons du peintre, l'endroit
de la trappe et la surprise de la Dame. La carte, le marchand et les règles des boss sont toujours les mêmes : on refait
donc les mêmes choix.

**Le principe proposé** : le hasard change la situation, et on la voit assez tôt pour s'y préparer. Un tirage qu'on
découvre trop tard n'est que de la malchance.

| Ce qui est tiré au hasard | Ce que ça change pour le joueur | Chantier |
|---|---|---|
| **La carte** : ce que porte chaque estrade | Le chemin à prendre | 0 |
| **Le caprice du boss** : une règle de plus, annoncée dès le début de l'acte | Ce qu'il faut acheter avant de l'affronter | 0, puis 2 |
| **Les mini-jeux** : quatre portes, une par catégorie, ou le chapeau | Ce qu'on joue, et combien on ose risquer | 2 |
| **L'étal du marchand** : trois objets parmi une vingtaine | La façon de jouer au solitaire | 2 |
| **Le départ** : un objet à choisir parmi deux | L'aventure entière | 4 |
| **Les événements** : mariage, fugue, éternuement | La table en cours | 4 |
| **Le Joker**, qui prend la place d'un adversaire | Le boss qu'on croyait affronter | 6 |

**Le caprice du boss** relie tout le reste. Si le Valet annonce en ouvrant l'acte qu'il mentira deux fois, on cherche
l'objet qui aide à le démasquer. Le carnet de la Dame en est déjà un. Quelques exemples :

- **Le Valet** : il ment sur deux annonces ; il ne dit pas l'âge d'une de ses cartes ; il joue sa bataille en cinq
  manches.
- **La Dame** : elle a lu deux de nos cartes ; elle demande deux fois par manche ; elle a une carte de plus en main.

**Des garanties**, pour que le hasard ne gâche rien : sur chaque chemin, un marchand avant le boss et une table
ordinaire ; jamais deux fois le même mini-jeu dans une aventure, et chaque embranchement propose deux étapes
différentes.

## L'ordre des chantiers

| | Chantier | Pourquoi à ce moment-là |
|---|---|---|
| 0 | [La carte tirée au hasard](#0-la-carte-tirée-au-hasard) | Petit, sans nouveau décor, et la rejouabilité se sent tout de suite |
| 1 | [Préparer le mobile](#1-préparer-le-mobile) | Chaque décor ajouté avant alourdit le portage |
| 2 | [La boucle du jeu](#2-la-boucle-du-jeu) : mini-jeux, marchand, boss | C'est le nouveau cœur de l'aventure. On l'essaie sur le Valet, qui existe déjà |
| 3 | [Le Roi](#3-le-roi) | Il est conçu directement comme un boss, dans une boucle éprouvée |
| 4 | [Une carte plus grande](#4-une-carte-plus-grande) | Il y a enfin de quoi la remplir |
| 5 | [Les sons et la musique](#5-les-sons-et-la-musique) | Les trois lieux existent, chacun peut avoir son thème |
| 6 | [Le Joker](#6-le-joker) | L'adversaire final se sert de tout le reste |
| 7 | [Publier sur Android et iOS](#7-publier-sur-android-et-ios) | Les réglages propres aux téléphones et les magasins |

La musique ne dépend de rien : elle peut passer plus tôt, comme pause entre deux gros morceaux.

## 0. La carte tirée au hasard

Avec ce qui existe déjà, sans nouveau dessin de décor :

- chaque estrade reçoit son étape au hasard, en respectant les garanties ci-dessus ;
- un premier caprice pour chaque boss : le carnet pour la Dame, qui est prêt, et un à choisir pour le Valet ;
- battre un boss rallume une bougie.

La simulation vérifie que chaque caprice reste gagnable. Limite connue : il n'y a encore que six sortes d'étapes, donc
l'effet sera réel mais modeste avant les mini-jeux.

## 1. Préparer le mobile

**Le but** : un seul code pour tous les écrans, vérifié tôt sur un vrai appareil. Pas encore un jeu publiable.

Les règles, les textes et les scènes peuvent être communs. Deux choses changent vraiment : le toucher et, surtout, **la
taille de l'écran**.

| Sujet | Ce qui coince |
|---|---|
| **Dessin** | 16 fichiers (4 200 lignes sur 9 800) appellent directement Skia, qui n'est [pas accessible sur Android](https://slack-chats.kotlinlang.org/t/519068/hello-does-anyone-know-why-i-get-this-error-when-i-try-build). Compose propose un équivalent commun pour presque tout : traits, dégradés, images, tracés. Deux exceptions repérées : les flous des décors, et le fond animé du solitaire classique |
| **Taille** | La table fait 1240 × 780 unités. Sur un téléphone couché, elle serait réduite d'environ moitié, donc illisible. Une tablette l'affiche presque en taille réelle |
| **Toucher** | Pas de survol, alors que l'aide de la table en dépend (où va cette carte, que fait son éclair). Piste : l'appui long |
| **Sons, sauvegardes** | Écrits pour le bureau, à refaire par plateforme. Quelques petits fichiers |

**Les étapes**

1. Remplacer Skia par le dessin commun de Compose, en commençant par `Pen`. Les captures des tests, avant et après,
   disent si l'image a bougé.
2. Séparer l'interface commune du lancement sur ordinateur.
3. Afficher les jardins et une table sur Android, puis sur iOS, et mesurer la fluidité.
4. Remplacer le survol par un geste qui marche partout.
5. Dessiner une maquette de la table sur téléphone, avant d'ajouter d'autres écrans.

**L'outil** : Kotlin Toolchain construit des applications
[Android](https://kotlin-toolchain.org/latest/user-guide/product-types/android-app/) et
[iOS](https://kotlin-toolchain.org/latest/user-guide/product-types/ios-app/), et une [interface commune aux
trois](https://kotlin-toolchain.org/latest/user-guide/builtin-tech/compose-multiplatform/). Il est encore en [version
alpha](https://kotlinlang.org/docs/multiplatform/kotlin-toolchain.html). Les pages lues décrivent la version 0.15, pas
encore sortie ; le projet utilise la 0.13, à vérifier. Android n'a besoin de rien d'autre. iOS demande Xcode, qui n'est
pas installé sur cette machine.

**À trancher** : le téléphone se joue-t-il couché, ou aussi debout ? Debout demande une table entièrement différente.

## 2. La boucle du jeu

**Décidé** : mini-jeux → pièces → marchand → améliorations → boss.

**Ce que ça change**

- **Deux sortes de parties.** Les combats se jouent au solitaire, contre le Valet, la Dame et le Roi (pour le Joker,
  voir [son chantier](#6-le-joker)). Les mini-jeux sont courts et variés.
- **Les pièces servent enfin.** Aujourd'hui, une table en rapporte 8, le marchand ne vend qu'un passe-droit (6) et une
  bougie (9), et trois chemins sur six ne passent pas chez lui. Il devient un passage obligé avant le boss.
- **Les boss doivent devenir durs.** Mesuré sur 300 tables, avec les deux compétences de départ :

| Victoires | En jouant bien | Au hasard |
|---|---|---|
| Une table ordinaire du Valet | 96 % | 87 % |
| Le duel du Valet | 97 % | 80 % |
| Le duel de la Dame | 60 % | 24 % |

Le duel du Valet n'est donc pas un boss. La Dame est plus proche du but.

**Cible proposée**, pour quelqu'un qui joue bien : environ 35 % de victoires sans amélioration, 70 % avec un bon
équipement. Le boss doit rester possible sans rien, et ne jamais être gagné d'avance.

### Deux risques à éviter

- **Le solitaire devient rare.** S'il n'apparaît qu'au boss, on ne l'apprend jamais et l'on se fait écraser. Proposition
  : garder dans chaque acte **une table ordinaire**, la répétition avant la représentation. On y apprend le jeu de
  l'adversaire et on y essaie ses améliorations.
- **Les mini-jeux deviennent une corvée**, qu'on répète pour les pièces. Proposition : chacun ne se joue qu'une fois
  par aventure, dure deux à quatre minutes, et perdre ne coûte jamais une bougie.

### Les mini-jeux

Seize jeux en quatre catégories sont décrits dans [le catalogue](MINI-JEUX.md) : déduire, prendre un risque, bien
placer, faire avec ce qu'on a. On choisit entre quatre portes, une par catégorie, ou l'on pioche au hasard (décidé). La
pioche paierait mieux (proposé).

### Le marchand

Il vend des **objets**, gardés jusqu'à la fin de l'aventure, trois au plus, et n'en présente que trois à chaque visite.
Chacun tord une règle du solitaire, et leur combinaison fait la partie, comme les jokers de Balatro.

| Objet | Effet |
|---|---|
| La longue-vue | On voit la prochaine carte de la pioche |
| Le hochet | Les bébés se rangent tout seuls |
| Le réveil | Une fois par table, une carte endormie se réveille |
| Le faux cachet | Chaque combat commence avec un passe-droit |
| Le mouchoir | La première erreur contre un adversaire est pardonnée |
| La tirelire | Une pièce de plus par tranche de cinq qu'on n'a pas dépensées |

Le marchand peut aussi accepter autre chose que des pièces : une bougie, ou une carte laissée en gage. Chaque objet
passera par la simulation.

### Le premier essai

Dans les jardins seulement : **huit mini-jeux (deux par catégorie), six objets, trois caprices et un Valet vraiment
dur**. Le test : jouer trois aventures de suite. Si la troisième surprend encore, on continue. Sinon, on corrige avant
de construire la suite.

**À trancher**

- Garde-t-on des améliorations d'une aventure à l'autre, ou seulement le droit de les croiser ?

## 3. Le Roi

Troisième acte : sa chambre, son portrait, sa marionnette, son jeu. Le Mikado est décrit dans
[la conception](CONCEPTION.md#le-roi--le-mikado).

- **Le risque** : c'est le seul jeu qui sort des colonnes. Le moteur ne connaît pas les cartes en vrac, ni « qui
  recouvre qui ».
- **Par où commencer** : les règles et une simulation, puis « Une table » contre lui sans décor. La chambre et la
  marionnette ne viennent que si le pari amuse.
- **L'entracte** : le changement de décor sert à nouveau. Il faut trouver comment la Dame quitte son fauteuil. Piste :
  elle part d'elle-même, en ayant tout noté.

**À trancher**

- D'où viennent les cartes de son tas : de la pioche, de nos colonnes, des deux ?
- Que lui prend-on pour gagner, et qu'est-ce qui fait perdre ? Le Valet a ses otages, la Dame sa main de huit cartes.
- Quelle est la surprise de son acte, après la trappe et le bal masqué ? Et quels sont ses caprices ?

## 4. Une carte plus grande

**Aujourd'hui** : quatre étapes par acte et six chemins possibles. Une aventure se gagne en
3 à 7 tables, trappe comprise.

**La durée** : viser **45 minutes à une heure** pour trois actes, soit 15 à 20 minutes par acte. Par exemple trois
mini-jeux, une table ordinaire, un marchand et le boss. L'aventure se sauvegarde déjà : on peut la jouer en
plusieurs fois. Le premier essai du chantier 2 dira si cette cible tient.

**Agrandir**, de la moins chère à la plus chère :

1. **Deux tableaux par acte**, avec un changement de décor entre les deux : les jardins puis l'orangerie, les salons
   puis la salle de bal. Les machines de l'entracte existent déjà. C'est la piste recommandée.
2. **Des passages cachés** : une trappe qui mène aux dessous du théâtre, un lieu qu'on ne voit pas à chaque fois.
3. **Une carte qui défile**, avec plus de rangs. À éviter : une carte trop vaste a déjà été écartée.

**Rejouer encore**

- **Des départs différents** : un objet ou deux compétences au choix.
- **Des difficultés à débloquer** après une victoire.
- **L'aventure du jour**, la même pour tout le monde : tout découle déjà d'une graine.
- **D'autres rencontres** (il n'y en a que cinq) et [des événements à table](CONCEPTION.md#les-événements).
- **La collection qui se débloque**, avec les objets rencontrés.

## 5. Les sons et la musique

**Aujourd'hui** : des bips d'arcade fabriqués par le code (`Sound.kt`), hérités du solitaire en pixel art. Ils ne
ressemblent plus au théâtre. Il n'y a aucune musique.

- **Une ambiance de théâtre** : le public qui s'installe, qui tousse, qui applaudit ; le bois, les cordes, le velours.
- **Un thème par lieu** : le Valet, la Dame, le Roi, et le menu. Le même motif, plus tendu pendant un duel.
- **Le répertoire** : Lully et Charpentier sont dans le domaine public, mais pas leurs enregistrements. Il faut donc
  jouer les partitions nous-mêmes, commander, ou trouver des enregistrements libres.
- **Une piste maison** : un clavecin synthétisé par le code, comme les sons actuels. Aucun fichier, aucun droit, et un
  thème qui réagit à la partie. À essayer sur une seule mélodie avant de s'engager.
- **Deux réglages séparés**, musique et bruitages. Aujourd'hui, le son est tout ou rien.

**À trancher** : clavecin de synthèse, enregistrements libres ou compositeur ? Le solitaire classique garde-t-il ses
bips ?

## 6. Le Joker

Son jeu est un plateau avec des pièces à déplacer (décidé, voir
[la conception](CONCEPTION.md#le-joker--le-maître-du-jeu-idée-à-développer-plus-tard)).

**La table devient le spectacle** (idée de départ) : face au Joker, l'espace de jeu se transforme. Un
**public** apparaît, comme si l'on était sur une scène, et la partie fait partie intégrante de la représentation.

Pour la développer :

- **La mise en scène** : au lieu de plonger vers la table, la caméra recule. On découvre la table posée sur les
  planches, la rampe, puis les têtes du public en ombres chinoises au premier plan.
- **Le retournement** : on regarde la scène depuis le balcon depuis le début du jeu. Le Joker nous désigne : le public,
  c'était nous. Maintenant, c'est nous qu'on regarde.
- **Qui est dans la salle** : ceux qu'on a croisés, le fantôme de la trappe, la tante taillée, le rôti, et les trois
  adversaires vaincus, au premier rang, qui commentent.
- **Le public comme règle** : il aime le panache. Un beau coup le fait applaudir, un coup prudent le fait bâiller, et le
  Joker se nourrit de ses rires. Ça tient en une phrase : « gagne la salle, pas seulement la partie ».

**À trancher**

- Les boss se jouent au solitaire, mais le Joker devait avoir son propre plateau. Est-il l'exception, ou son plateau
  agit-il sur un solitaire ?
- Le public n'est-il qu'un décor vivant, ou pèse-t-il sur la partie ?
- Le voit-on seulement au dernier combat, ou dès que le Joker remplace un adversaire ?

## 7. Publier sur Android et iOS

Une fois le jeu complet : la table du téléphone d'après la maquette du chantier 1, les réglages de fluidité, les icônes,
et la publication sur les magasins.

**À trancher** : gratuit ou payant ? L'App Store demande un compte développeur payant.

## Les règles pour tout nouvel écran

Dès maintenant, pour ne pas alourdir le portage :

1. Dessiner avec `Pen` ou le dessin commun de Compose, jamais en appelant Skia directement.
2. Ne rien rendre accessible uniquement au survol ou au clavier.
3. Rester lisible sur un petit écran.

## Ce qui dépend du joueur

Les [questions à trancher en jouant](CONCEPTION.md#questions-ouvertes) comptent autant que le code. Trois d'entre elles
changent la suite :

- Quelles compétences ne servent jamais ? (chantiers 2 et 3)
- À quel moment un combat difficile devient-il injuste ? (chantier 2)
- Au bout de combien de temps a-t-on envie de s'arrêter ? (chantier 4)
