# Feuille de route

Ce qu'il reste à faire, dans quel ordre, et pourquoi. État au 2 janvier 2027.

Les règles et les décisions du jeu restent dans [CONCEPTION.md](CONCEPTION.md). Ici, **tout est proposé** tant que ce
n'est pas marqué « décidé ». Quand un chantier se termine, ses décisions passent dans la conception et il se réduit à
une ligne ici.

## Où on en est

**Jouable** : l'aventure en deux actes, avec une carte tirée au hasard et un caprice par boss ; les deux adversaires à une
table seule ; la collection ; le solitaire classique. Les tests passent.

**Prochaine étape** : [la boucle du jeu](#2-la-boucle-du-jeu). Le mobile est préparé, et les [réglages](REGLAGES.md) sont
faits : ce qu'il reste à essayer sur de vrais appareils est dans [MOBILE.md](MOBILE.md#ce-quil-reste).

**À juger en jouant** :

- Le duel de la Dame est-il difficile, ou injuste ? En simulation, il est passé de 60 % à 30 ou 37 % de victoires, et le
  marchand ne vend encore rien pour s'y préparer.
- Les aventures se ressemblent-elles encore ?

## Ce qui est décidé

- **La rejouabilité passe avant tout.** Deux aventures ne doivent plus se ressembler. Voir
  [ce qui doit changer à chaque partie](#ce-qui-doit-changer-à-chaque-partie).
- **Le mobile se prépare tôt.** Le jeu sera presque identique sur ordinateur et sur écran tactile.
- **Une aventure doit durer beaucoup plus que les dix minutes actuelles.** La durée exacte reste à trouver en jouant.
- **Les boss se jouent au solitaire, et ils sont difficiles.** Les mini-jeux à côté sont libres, tant qu'ils restent des
  **jeux de plateau**. Ils rapportent des pièces, qui achètent des améliorations chez le marchand, qui aident à battre les
  boss.
- **Il y aura beaucoup de mini-jeux**, en trois familles (Deviner, Tenter, Poser), six par famille pour viser
dix-huit jeux. Chacun part d'un vrai jeu de plateau, à l'échelle qu'il faut pour tenir cinq minutes. À une étape,
on choisit un jeu tiré dans chaque famille, ou une pioche au hasard. Voir [le catalogue](MINI-JEUX.md).
- **Perdre contre un boss coûte une bougie. Le battre en rallume une**, s'il en manque.
- **L'ordre des chantiers** ci-dessous.

## Ce qui doit changer à chaque partie

**Aujourd'hui**, d'une aventure à l'autre, changent la carte, le caprice des boss, la donne, l'ordre des rencontres, les
leçons du peintre, l'endroit de la trappe et le bal masqué. Le marchand, lui, vend toujours la même chose, et il n'y a que
cinq sortes d'étapes avant le duel.

**Le principe proposé** : le hasard change la situation, et on la voit assez tôt pour s'y préparer. Un tirage qu'on
découvre trop tard n'est que de la malchance.

| Ce qui est tiré au hasard | Ce que ça change pour le joueur | Chantier |
|---|---|---|
| **La carte** : ce que porte chaque estrade | Le chemin à prendre | Fait |
| **Le caprice du boss** : une règle de plus, annoncée dès le début de l'acte | Ce qu'il faut acheter avant de l'affronter | Deux par boss, d'autres au 2 |
| **Les mini-jeux** : trois portes, une par famille, ou le chapeau | Ce qu'on joue, et combien on ose risquer | 2 |
| **L'étal du marchand** : trois objets parmi une vingtaine | La façon de jouer au solitaire | 2 |
| **Le départ** : un objet à choisir parmi deux | L'aventure entière | 4 |
| **Les événements** : mariage, fugue, éternuement | La table en cours | 4 |
| **Le Joker**, qui prend la place d'un adversaire | Le boss qu'on croyait affronter | 6 |

**Le caprice du boss** relie tout le reste : on l'apprend au début de l'acte, et on cherche l'objet qui y répond. Les quatre
premiers sont dans [la conception](CONCEPTION.md#les-caprices-des-boss).

**Des garanties**, pour que le hasard ne gâche rien : elles sont dans
[la conception](CONCEPTION.md#la-carte-tirée-au-hasard). S'y ajoutera : jamais deux fois le même mini-jeu dans une aventure.

## L'ordre des chantiers

| | Chantier | Pourquoi à ce moment-là |
|---|---|---|
| 0 | La carte tirée au hasard | **Fait** : [la carte](CONCEPTION.md#la-carte-tirée-au-hasard), [les caprices](CONCEPTION.md#les-caprices-des-boss), la bougie rallumée |
| 1 | [Préparer le mobile](#1-préparer-le-mobile) | Chaque décor ajouté avant alourdit le portage |
| 2 | [La boucle du jeu](#2-la-boucle-du-jeu) : mini-jeux, marchand, boss | C'est le nouveau cœur de l'aventure. On l'essaie sur le Valet, qui existe déjà |
| 3 | [Le Roi](#3-le-roi) | Il est conçu directement comme un boss, dans une boucle éprouvée |
| 4 | [Une carte plus grande](#4-une-carte-plus-grande) | Il y a enfin de quoi la remplir |
| 5 | [Les sons et la musique](#5-les-sons-et-la-musique) | Les trois lieux existent, chacun peut avoir son thème |
| 6 | [Le Joker](#6-le-joker) | L'adversaire final se sert de tout le reste |
| 7 | [Publier sur Android et iOS](#7-publier-sur-android-et-ios) | Les réglages propres aux téléphones et les magasins |

La musique ne dépend de rien : elle peut passer plus tôt, comme pause entre deux gros morceaux.

## 1. Préparer le mobile

**Le but** : un seul code pour tous les écrans, vérifié tôt sur un vrai appareil. Pas encore un jeu publiable.

Les règles, les textes et les scènes peuvent être communs. Deux choses changent vraiment : le toucher et, surtout, **la
taille de l'écran**.

| Sujet | Ce qui coince |
|---|---|
| **Dessin** | Au départ, 16 fichiers (4 200 lignes sur 9 800) appelaient directement Skia, qui n'est [pas accessible sur Android](https://slack-chats.kotlinlang.org/t/519068/hello-does-anyone-know-why-i-get-this-error-when-i-try-build). Compose propose un équivalent commun pour presque tout : traits, dégradés, images, tracés. Deux exceptions repérées : les flous des décors, et le fond animé du solitaire classique. **Fait** : seul `src@skia/Skia.kt` appelle encore Skia, et Android a son équivalent |
| **Taille** | La table fait 1240 × 780 unités. Sur un téléphone couché, elle est réduite de moitié, donc illisible : texte de 8 points, boutons de 21. Une tablette l'affiche presque en taille réelle. Chiffres et pistes dans [MOBILE.md](MOBILE.md#1-la-taille-de-lécran) |
| **Toucher** | Pas de survol, alors que l'aide en dépend : à table (où va cette carte, que fait son éclair) et sur la carte (ce qu'est une étape lointaine, le caprice du boss). **Fait** : l'appui long (décidé) |
| **Sons, sauvegardes** | Séparés du reste : `Speaker` et `SaveFile`. **Fait** pour le son, sur iOS et sur Android, où il reste à l'écouter. Sur iOS, les sauvegardes vont dans les réglages de l'application, à vérifier sur un appareil |

**Les étapes**

1. **Fait** : remplacer Skia par le dessin commun de Compose. Les captures avant et après ne diffèrent que par le hasard des
   parties, et par les bords des images tournées, désormais lissés. Ce que Compose ne fait pas seul est rangé dans
   `Platform.kt`, le seul fichier à écrire pour chaque plateforme : le flou, le décodage des images, et leur dessin.
   Compose refait l'image native à chaque dessin et ne mêle pas deux tailles réduites : le personnage changeait de
   netteté en marchant, et le rendu de l'aventure prenait 40 % de plus. Les formes les plus fréquentes de `Pen` réutilisent
   leur tracé : un tracé neuf attend le ramasse-miettes pour libérer sa mémoire, d'où de petits à-coups. Le fond animé
   du solitaire classique est un shader écrit en SkSL : `Effect` le charge. Sur iOS, Compose dessine aussi avec Skia ;
   sur Android, AGSL en dérive et le lit presque tel quel, à partir d'Android 13 ; en deçà, il faudra un fond fixe.
2. **Fait** : séparer l'interface commune du lancement sur ordinateur. `shared/` contient l'interface, ses ressources
   et ses tests, et compile pour l'ordinateur et pour iOS ; `desktopApp/` ne garde que la fenêtre et le clavier. Ce qui
   dépend d'une plateforme est déclaré `expect` et écrit dans `src@jvm/` et `src@ios/` : les ressources, un cache à
   accès concurrents, les sauvegardes et la sortie audio. Les sauvegardes de l'ordinateur gardent leur format et leur
   dossier. Le dessin qui demande Skia reste dans `shared/src/Skia.kt` : toutes les plateformes construites dessinent
   avec Skia, et le Toolchain 0.13 ne relie pas au code commun un groupe de sources qui les couvre toutes. Avec Android,
   ce fichier est passé dans `src@skia/`, qui ne couvre plus toutes les plateformes.
3. **Fait pour iOS** : lancer le jeu sur un téléphone. Le module `iosApp/` l'affiche dans un écran Compose ; le menu
   s'affiche dans le simulateur de l'iPhone 17 Pro. Les images et la police sont passées dans
   `shared/composeResources/files/` : sur iOS, le Toolchain ne copie que les ressources rangées à la façon de Compose.
   Le projet Xcode demande iOS 17, pour tourner sur les simulateurs installés. Le jeu tourne aussi sur un iPhone 15, à 60
   images par seconde presque partout ; ce qui accroche encore est dans [MOBILE.md](MOBILE.md#6-la-plateforme).
4. **Fait pour Android** : le module `androidApp/` affiche le jeu dans une activité Compose, couchée et sans barres du
   système. `shared/src/Drawing.kt` déclare le dessin que Compose ne fait pas seul ; Android l'écrit avec son propre
   dessin (`src@android/Drawing.kt`) : un calque `RenderNode` garde les décors peints, d'où Android 10 au minimum. Le
   `onPointerEvent` de Compose n'existe pas sur Android : `onPointer` le remplace partout. Sauvegardes dans les
   préférences de l'application, comme sur iOS. Le menu, le classique, l'aventure et une table s'affichent
   dans l'émulateur d'un Pixel 9. Les étapes suivantes se feront une seule fois, pour les deux systèmes.
5. **Fait** : les petites choses décidées. Sur mobile, le menu n'a plus de carte « Quitter » et aucun raccourci clavier
   n'est affiché ; chaque écran se tient dans la zone sûre, et ses décors débordent jusqu'aux bords (`Bleed.kt`). La
   zone sûre suit la forme de l'écran : une bande ornée du côté de l'encoche, rien d'autre que le coin en face, et la
   scène sur toute la hauteur, ce qui se touche au-dessus de la barre d'accueil (`DisplayShape.kt`).
6. **Fait** : remplacer le survol. Garder le doigt posé montre l'aide, et le lever ne joue alors rien ; toucher joue,
   glisser déplace. Le même geste sur tous les écrans (`Pointer.kt`) ; la souris garde son survol.
7. **Fait** : l'interface à la taille du téléphone, sur tous les écrans. Les contrôles sont les mêmes partout et vivent
   dans `shared/src/kit/`. Les réglages s'ouvrent de partout,
   carte de l'aventure comprise : [REGLAGES.md](REGLAGES.md).

Le détail de ce qu'il faut adapter, écran par écran, est dans [MOBILE.md](MOBILE.md).

**L'outil** : Kotlin Toolchain construit des applications
[Android](https://kotlin-toolchain.org/latest/user-guide/product-types/android-app/) et
[iOS](https://kotlin-toolchain.org/latest/user-guide/product-types/ios-app/), et une [interface commune aux
trois](https://kotlin-toolchain.org/latest/user-guide/builtin-tech/compose-multiplatform/). Il est encore en [version
alpha](https://kotlinlang.org/docs/multiplatform/kotlin-toolchain.html). Les pages lues décrivent la version 0.15, pas
encore sortie ; le projet utilise la 0.13, à vérifier. Android n'a besoin de rien d'autre. iOS demande Xcode, installé
sur cette machine (version 27.3).

**Décidé** : le jeu se joue couché, sur téléphone comme sur tablette.

## 2. La boucle du jeu

**Décidé** : mini-jeux → pièces → marchand → améliorations → boss.

**Pour commencer, ranger** (décidé) : les outils communs à tous les écrans sont mêlés au jeu. `Pen` et la caméra sont dans
`journey/`, `InkButton`, `Say` et `Bleed` dans `families/`, et les deux dossiers dépendent l'un de l'autre. Les sortir dans
leur propre dossier de `shared/`, qui ne connaît ni les familles ni l'aventure, avant que les mini-jeux s'en servent. Des
déplacements seulement, dans un commit à part. Pas de nouveau module : un seul jeu s'en sert, et les règles ont déjà le
leur, `engine/`.

**Ce que ça change**

- **Deux sortes de parties.** Les combats se jouent au solitaire, contre le Valet, la Dame et le Roi (pour le Joker,
  voir [son chantier](#6-le-joker)). Les mini-jeux sont courts et variés.
- **Les pièces servent enfin.** Aujourd'hui, une table en rapporte 8, le marchand ne vend qu'un passe-droit (6) et une
  bougie (9), et une partie des chemins ne passent pas chez lui. Il est maintenant toujours accessible. Pour le rendre
  obligatoire, il faudra une étape de plus, ou l'installer au pied du trône.
- **Les boss doivent devenir durs.** Le duel de la Dame l'est déjà : 30 à 37 % de victoires en jouant bien. Celui du Valet
  est à revoir : 90 à 94 % ([mesures](CONCEPTION.md#les-caprices-des-boss)). Le bon levier est la force de ses cartes, pas
  le nombre de ses mensonges.

**Cible proposée**, pour quelqu'un qui joue bien : environ 35 % de victoires sans amélioration, 70 % avec un bon
équipement. Le boss doit rester possible sans rien, et ne jamais être gagné d'avance.

### Deux risques à éviter

- **Le solitaire devient rare.** S'il n'apparaît qu'au boss, on ne l'apprend jamais et l'on se fait écraser. Proposition :
  garder dans chaque acte **une table ordinaire**, la répétition avant la représentation. On y apprend le jeu de
  l'adversaire et on y essaie ses améliorations.
- **Les mini-jeux deviennent une corvée**, qu'on répète pour les pièces. Proposition : chacun ne se joue qu'une fois
  par aventure, dure deux à quatre minutes, et perdre ne coûte jamais une bougie.

### Les mini-jeux

Dix-huit jeux en trois familles sont visés dans [le catalogue](MINI-JEUX.md) : Deviner, Tenter, Poser. On choisit
entre trois portes, une par famille, ou l'on pioche au hasard (décidé). La pioche paierait mieux (proposé).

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

Dans les jardins seulement : **six mini-jeux (deux par famille)**, six objets, trois caprices (il y en a déjà deux) et un
Valet vraiment dur**. Le test : jouer trois aventures de suite. Si la troisième surprend encore, on continue. Sinon, on corrige avant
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

**Tranché** : le tas vient des 24 cartes mélangées ; on gagne en reprenant les six cartes de la couronne, on perd
au troisième tas qui bouge ; le Roi rajoute une carte à chaque tas qui bouge ; sa surprise est la pénombre qui
gagne. **Sa carte est la chambre du Soleil** (version A, retenue parmi trois propositions dans
`art/propositions/chambre.py`, illustrée dans [la conception](CONCEPTION.md#un-acte-par-adversaire)) : lit à baldaquin, ciel
peint au couchant, toile clouée au motif du dos des cartes. Les versions B (cabinet du Mikado) et C (antichambre
aux sentinelles) sont écartées.

**À trancher**

- Ses deux caprices (pistes : la couronne fait huit cartes ; il rajoute deux cartes au lieu d'une), à calibrer en
  simulation comme ceux du Valet et de la Dame.
- L'équilibre du duel : les risques affichés (25/40/60 %) et la cible (~35 % sans objet, ~70 % avec).
- Comment la Dame quitte son fauteuil, pour l'entracte.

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

**Les bruitages** (faits) : de vraies cartes, du bois, un basson qui se moque, une corde
pincée qui monte avec la fondation, et des voix qui marmonnent. Le solitaire classique les a aussi : il n'y a plus de bips.

**La musique** (la cour, le Valet et la Dame sont dans le jeu ; le Roi et le Joker attendent leurs personnages) :

- **Une seule musique par adversaire, qui ne change jamais de contenu** (décidé, après avoir essayé plusieurs morceaux, puis des
  renforts) : ni instrument de plus, ni autre section. Le Valet a le luth et le basson ; la Dame, le hautbois.
- **Un combat la presse** : les mêmes notes, 6 % plus vite (14 % était trop) et à peine plus fort, du début à la fin de la
  scène de bataille ou des 7 familles. La partition est rejouée à trois allures (`allures` dans `musiques.py`) : accélérer un
  enregistrement le rendrait plus aigu. Jamais d'attaques plus fermes : le luth claque et le son sature.
- **Le tempo glisse** : d'un temps fort au suivant, la musique passe à l'allure voisine sans quitter sa place.
- **En boucle, sans fin** : on ne sait pas combien de temps un joueur reste sur un écran. Chaque boucle revient à son début
  sans couture ni silence.
- **Où** : le thème de la cour au menu, sur la carte, au classique et dans la collection ; celui de l'adversaire dès qu'on
  marche vers sa table.
- **Un geste, un son** : quand un coup en demande plusieurs, on n'entend que le plus parlant. Les voix marmonnent le début des
  répliques seulement, et la musique baisse derrière elles.
- **Pour le Roi et le Joker** : choisir une boucle dans leur thème calme, et la jouer aux trois allures.
- **Les essais abandonnés** (un morceau de combat et un morceau énervé par adversaire) sont dans l'historique de Git, au
  commit `f649c69`.
- **Comment** : `shared/src/music/Orchestra.kt` passe d'une allure à l'autre, `Tape.kt` lit les fichiers QOA. Le même
  code sert partout ; seule la sortie (`Stream.kt`) change d'une plateforme à l'autre.
- **Sur mobile**, elle se tait quand le jeu quitte l'écran, et laisse la place à la musique que le joueur écoute déjà. À
  essayer sur un vrai appareil : un appel, un casque qu'on débranche, et Android, qui n'a pas encore été écouté.
- **De vrais instruments** (décidé) : la première maquette, calculée par le code, « faisait ordinateur ». Les partitions
  sont écrites pour le jeu et jouées avec des enregistrements libres, note par note.
- **Un thème général** pour le menu et la carte, **et un par adversaire** : Valet, Dame, Roi, Joker (décidé).
- **Validés** : le thème général, le Valet et la Dame, et la façon dont un combat les presse. Ne plus y toucher.
- **À écouter** : le Roi et le Joker, quand ils auront leurs personnages.
- **Des volumes séparés** (fait) : général, musique et bruitages. Le détail est dans [REGLAGES.md](REGLAGES.md).
- **Une idée de plus** : le public qui s'installe, qui tousse, qui applaudit.

**D'où viennent les sons** : tout est dans le domaine public (CC0). Les instruments : VCSL et VSCO 2 Community Edition, de Versilian
Studios. Les cartes, le bois et les voix : Kenney (voix de Jeffrey M. Smith et de Giselle). Les citer n'est pas
obligatoire, mais ils ont leur place dans la page « À propos ». Pour tout refaire, voir `art/son/` : `banque.py` télécharge
les enregistrements, `bruitages.py` fabrique les bruitages du jeu, `musiques.py` et
`adversaires.py` contiennent les partitions, et `paquet.py` range les musiques dans le jeu (8 Mo).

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
- **Qui est dans la salle** : ceux qu'on a croisés, le souffleur de la trappe, la tante taillée, le rôti, et les trois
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

1. Dessiner avec `Pen` ou le dessin commun de Compose, jamais en appelant Skia directement. Les images passent par
   `Pen.picture` ou `drawArtwork`, pas par `drawImage` de Compose.
2. Ne rien rendre accessible uniquement au survol ou au clavier, et n'afficher de touche que si l'appareil a un clavier.
   Ce qui s'explique au survol passe par `onPoint`, qui vaut pour la souris et pour l'appui long.
3. Rester lisible sur un petit écran : 11 points pour le texte, 44 pour une cible, une fois la scène réduite.
4. Garder boutons, bulles et panneaux dans la zone sûre, au-dessus de `Bleed.floor` ; seuls les décors vont jusqu'aux
   bords.
5. Tout ce qui vient par-dessus le jeu est un `Pane` : hauteur bornée, titre ou onglets et boutons fixes, le reste défile.
6. Ne se servir que des contrôles de `shared/src/kit/` : trois tailles de bouton, `Tabs`, `Choice`, `Setting`, `Cross`,
   `BackButton`. S'il en manque un, l'ajouter là, pas dans l'écran.
7. Le jaune dit « vas-y » : l'action principale (une seule par écran), le choix désigné, un réglage allumé. Un onglet
   ouvert est en sombre.
8. Un panneau se referme par sa croix, en haut à droite ; un écran entier se quitte par « Retour », en bas à gauche. On dit
   « Réglages » partout.
9. Une explication du jeu n'est pas un panneau technique. Quand elle s'ouvre seule, la première fois (une fois par
   adversaire) : un titre, le texte, et un seul bouton jaune, « J'ai compris ». Ni onglets, ni croix, ni sortie.
10. Un panneau ne contient que ce qu'il annonce. Quitter la partie est un bouton de la marge, jamais une ligne des réglages.

## Ce qui dépend du joueur

Les [questions à trancher en jouant](CONCEPTION.md#questions-ouvertes) comptent autant que le code. Trois d'entre elles
changent la suite :

- Quelles compétences ne servent jamais ? (chantiers 2 et 3)
- À quel moment un combat difficile devient-il injuste ? (chantier 2)
- Au bout de combien de temps a-t-on envie de s'arrêter ? (chantier 4)
