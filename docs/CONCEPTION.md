# Conception du jeu

État des décisions au 2 janvier 2027. Deux actes sont jouables, les jardins du Valet puis les salons de la Dame :
carte « L'aventure » du menu. Chaque adversaire se joue aussi seul, depuis « Une table ».
Le style est choisi ; les règles se précisent en jouant.

Chaque partie sépare ce qui est **décidé**, ce qui est **dans le prototype** (jouable, à confirmer en jouant) et ce
qui est seulement **proposé** (évoqué, mais ni validé ni développé).
Les trous connus sont listés dans [Questions ouvertes](#questions-ouvertes), et la suite des travaux dans la
[feuille de route](FEUILLE-DE-ROUTE.md).

## L'idée en une phrase

Un solitaire où les cartes sont les membres de quatre familles, du bébé à l'ancêtre, et où l'on n'est pas
seul à la table : des adversaires tricheurs et drôles y imposent leurs propres jeux.

## Intentions

**Décidé**

- Ni une copie de [solitaire(ish)](https://apps.apple.com/fr/app/solitaire-ish/id6746262752), le point de
  départ, ni un solitaire de plus sans âme.
- Un jeu **incrémental** : ce qu'on débloque reste acquis.
- **La rejouabilité avant tout** : deux aventures ne doivent pas se ressembler (pas encore atteint).
- Un **mélange** du solitaire avec d'autres jeux de société.
- Un rythme en partie donné par des **événements aléatoires**.
- Une structure inspirée d'[Inscryption](https://fr.wikipedia.org/wiki/Inscryption) : on avance sur une
  carte du monde, de rencontre en rencontre, avec des bonus et des malus.
- Un ton de **dessin animé pour adultes** : énergique et drôle, avec de l'humour noir.

**Le filtre pour tout nouveau jeu ou toute nouvelle règle**

1. Ça s'explique en une phrase, et n'importe qui peut y jouer.
2. Ça reste dans l'esprit jeu de plateau ou jeu de cartes : ni réflexes, ni adresse à la souris.
3. Ça laisse un vrai choix au joueur. Le hasard propose, il ne punit pas sans recours.
4. Un **combat** contre un adversaire agit sur le solitaire en cours. Les **mini-jeux** de l'aventure, eux, sont libres,
   tant qu'ils restent des jeux de plateau.

**La boucle de l'aventure** (décidée, pas encore dans le jeu) : les mini-jeux rapportent des pièces, le marchand les
échange contre des améliorations, et elles aident à battre des boss difficiles, au solitaire. Une aventure doit durer
beaucoup plus que les dix minutes actuelles. Perdre contre un boss coûte une bougie ; le battre en rallume une, s'il en
manque. Détail dans la [feuille de route](FEUILLE-DE-ROUTE.md#2-la-boucle-du-jeu) et le
[catalogue des mini-jeux](MINI-JEUX.md).

## Les cartes

### Quatre familles (décidé)

Elles remplacent cœur, pique, trèfle et carreau. L'alternance rouge/noir devient l'alternance entre le
**côté cour**, ceux qui entourent le Roi, et le **côté scène**, ceux qui s'en moquent : moitié royauté, moitié théâtre.

| Famille | Camp | Le bébé | L'ancêtre |
|---|---|---|---|
| Perruques, des nobles | Cour | Cachée sous une perruque plus lourde qu'elle | Sa perruque a pris feu |
| Chevaliers | Cour | Dans le casque de son père | Il tire sur son épée depuis soixante ans |
| Comédiens, un théâtre ambulant | Scène | Née dans la malle aux costumes | Elle joue Juliette depuis soixante-dix ans |
| Marionnettes, la famille royale en caricature | Scène | La couronne pour chaise haute | En bonnet de nuit |

Chaque famille est une **vraie pyramide d'âge**, du bébé à l'ancêtre, et compte trois personnages féminins et trois
masculins ; chaque âge, deux et deux. Les pirates, les dinosaures, les fantômes et les robots du début sont sortis : ils
n'avaient rien à faire dans un théâtre de la cour.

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
| **1. Bébé : appelle** | Le 2 de sa famille remonte sur sa pile | S'il perd, son proche visible le plus âgé prend sa place | Premier faux pas pardonné |
| **2. Enfant : se faufile** | Sort même avec une carte sur lui | S'il devait perdre, il s'enfuit : manche nulle | Risque divisé par deux |
| **3. Ado : désobéit** | Se pose sur un parent du même camp | La plus petite carte gagne | Prend deux cartes, risque doublé |
| **4. Parent : porte** | S'installe dans une colonne vide avec sa pile | Ajoute l'âge d'un petit visible de sa famille (1 ou 2) | Tient le tas : prochaine prise sans risque |
| **5. Grand-parent : devine** | Révèle deux cartes cachées | Regarde une carte du Valet avant de choisir | Voit ce qui va bouger |
| **6. Ancêtre : impose** | L'adversaire passe son tour | Gagne d'office | Le Roi passe son tour |

Les colonnes Solitaire et Bataille sont dans le prototype. Celle des 7 familles reste à écrire, sur le même principe.
Pour l'instant, à la table de la Dame, deux compétences seulement agissent sur son jeu : l'ancêtre la fait taire une
manche, et le grand-parent réduit ses cachettes en devinant des cartes.

L'ado et l'ancêtre paraissent les plus difficiles à équilibrer : le poids de chaque compétence n'est pas encore mesuré.

### Ce qui en fait une mécanique (décidé)

- **La fatigue.** Une carte qui utilise sa compétence s'endort jusqu'au prochain tour de l'adversaire.
  L'ancêtre, lui, dort pour toute la table.
- **Le dilemme.** Une carte rangée est rentrée chez elle et n'aide plus. Ranger vite ou garder ses atouts :
  c'est le cœur du jeu.
- **Le déblocage.** On commence avec deux verbes, l'enfant et le parent. Les autres se débloquent pour
  toujours, puis s'améliorent. Dans le prototype, le peintre de l'aventure les réveille un par un ; elles ne
  s'améliorent pas encore. Hors de l'aventure, on choisit entre deux tables.

## Les adversaires

**Décidé** : trois adversaires, chacun avec son jeu, tous mauvais joueurs, bavards et attachants. Ils jouent
avec les mêmes cartes que nous.

**Dans le prototype** : l'adversaire joue **toutes les trois cartes piochées**. L'idée de départ, le faire jouer à
chaque retournement de la pioche, ne marchait pas : la simulation montrait qu'on gagnait avant son premier tour.

**Proposé** : chaque adversaire repose sur un plaisir différent, pour que les rencontres ne se ressemblent pas.

| Adversaire | Jeu | Ce qu'on y fait |
|---|---|---|
| Le Valet | Bataille | Démasquer un bluff |
| La Dame | 7 familles | Déduire |
| Le Roi | Mikado | Savoir s'arrêter |

### Le Valet : la bataille

**Décidé**

- La plus forte carte l'emporte, et le Valet triche.
- On se bat avec les cartes du **dessus des colonnes** : bien jouer au solitaire prépare les combats.
- Si on gagne, on range ou on déplace la carte de son choix, même si c'est normalement interdit : c'est le
  **passe-droit**.
- Si on perd, le Valet garde une carte en otage. On la récupère en gagnant une bataille suivante.
- Il faut un vrai gameplay : choisir une carte avec une chance sur deux de gagner n'a pas d'intérêt.

**Dans le prototype** : une bataille en trois manches, il faut en gagner plus que lui.

1. Le Valet prend trois cartes parmi celles qu'on ne voit pas, les pose face cachée et les annonce. **Il ment
   sur une seule.**
2. On place trois de ses cartes en face. On peut sacrifier un bébé contre son ancêtre pour gagner ailleurs.
3. On peut crier « Menteur ! » sur une annonce. Si c'est juste, la manche est gagnée ; sinon, elle est perdue.
4. On peut utiliser une seule compétence par bataille.
5. On retourne tout. À âge égal, la manche ne compte pour personne.

**À ne pas oublier** : il ne faut pas donner trop d'indices, sinon le jeu devient beaucoup trop facile. Les mimiques
des personnages, par exemple, ne trahissent jamais un bluff.

Chaque carte est unique : s'il annonce une carte visible sur la table, il ment forcément. Observer son solitaire
sert donc à gagner, et un aide-mémoire rappelle les cartes visibles pendant la bataille.
Pour rendre le Valet plus fort, il suffit qu'il évite ce genre d'erreur.

Simulé sans les compétences, avec trois cartes disponibles : 42 % de victoires au hasard, 56 % en croyant le Valet,
77 % en cherchant le mensonge.

### La Dame : les 7 familles

Au solitaire, il manque toujours une carte : ici, c'est elle qui l'a en main.

- « Dans la famille Perruque, je voudrais l'enfant. » Si elle l'a, elle la donne.
- Sinon, « Pioche ! », et elle prend une carte de notre pioche.
- Puis c'est à elle de demander. Il faut déjà posséder une carte d'une famille pour en demander une autre :
  ses questions trahissent donc ce qu'elle cache.

**Proposé** : une bonne réponse donne le droit de rejouer, et la Dame retient tout. Demander une carte lui apprend
qu'on en a besoin. On choisit donc entre la carte utile et une question plus discrète.

**Décidé** : on gagne en **vidant sa main**, comme on démasque le Valet ; elle ne prend que les **cartes libres**.

**Dans le prototype** (menu « Une table », puis la carte de la Dame, ou les salons de l'aventure) :

1. La table n'a que **quatre colonnes**. À la donne, la Dame prend **cinq cartes** en main : ce sont elles qui
   manquent au solitaire.
2. Toutes les trois cartes piochées, une manche de 7 familles. **On demande d'abord** : seulement dans une famille
   dont on a une carte visible ou rangée, ou dans laquelle la Dame a déjà demandé, puisqu'elle s'est trahie. On ne
   demande pas une carte dont on sait déjà où elle est.
3. Si elle a la carte, elle la donne : la carte arrive sur la défausse et on redemande. Sinon, « Pioche ! » : elle
   prend la carte du dessus de notre pioche.
4. **Puis elle demande, une seule fois** : une carte libre (sur le dessus d'une colonne ou de la défausse) d'une
   famille qu'elle tient. On peut donc protéger une carte en la recouvrant. S'il n'y en a pas, elle demande au hasard
   dans ses familles, et pioche.
5. On gagne quand **sa main est vide**, on perd quand elle tient **huit cartes**. L'ancêtre la fait taire une manche ;
   le grand-parent, en devinant des cartes cachées, réduit les endroits où elle peut cacher les siennes.

À l'écran, sa main est un éventail de dos de cartes dans la marge, et une grille des 24 cartes sert à la fois à
demander et de **carnet** : un cachet sur les cartes qu'elle nous a prises, du gris sur celles qu'elle n'avait pas
depuis sa dernière pioche, « elle en a » sur les familles où elle a demandé.

Ses répliques résument chaque manche en une phrase : la réponse, puis sa propre demande. Elle vouvoie.

La Dame est une marionnette, comme le Valet (`art/dame.py`). Elle a une coiffure à la Fontange, des boucles rousses,
une robe violette et une mouche, ses cinq cartes serrées dans une main et son éventail fermé dans l'autre.

- **Elle reste séduisante**, féminine dans ses trois humeurs, même en colère : outrée, elle écarquille les yeux, serre
  les dents entre ses lèvres rouges, une veine bat sur sa tempe et elle fume. Mais jamais un air masculin.
- **Ses mains sont dessinées, pas réalistes** : une forme à festons et trois traits, dans le même style que le reste.
- Au repos, elle regarde de côté, resserre son jeu, tapote son éventail et hausse un sourcil. Sa voix est plus aiguë et
  plus douce que celle du Valet.

Simulé sur 300 tables : 87 % de victoires en déduisant de ses demandes, 56 % en demandant au hasard (79 % et 36 %
avec deux compétences). Si elle redemandait comme nous, elle raflerait tout ce qui dépasse : moins de 10 % de
victoires. Son duel (elle joue toutes les deux cartes), avant les [caprices](#les-caprices-des-boss) : 60 à 73 % en
déduisant, 24 à 36 % au hasard.

**Le carnet** (un de ses [caprices](#les-caprices-des-boss), qui sert aussi à la première table de ses salons) :
elle a lu deux de nos cartes cachées, qui portent son œil violet. Elle garde une carte de moins en main, mais à chacun de ses tours, elle en prend une sous nos
colonnes en plus de sa demande. Avec deux compétences : 89 % en déduisant, 33 % au hasard.

Réglages essayés pour le carnet, puis écartés :

- **elle ne fait que les connaître** et peut les choisir dans ses demandes : aucun effet mesurable ;
- **une main pleine et une prise de plus par manche** : bien trop fort pour une table ordinaire (49 à 59 % en
  déduisant). C'est devenu la règle de son duel ;
- **une carte de moins en main par carte lue** : bien trop facile (91 à 99 %).

### Le Roi : le Mikado

Il jette des cartes en vrac, les unes sur les autres. Celles que rien ne recouvre se prennent sans danger. On
peut tirer une carte coincée, avec un **risque affiché d'avance** ; si le tas bouge, c'est à lui de jouer. C'est
un pari, pas un test de précision.

**Décidé** (à confirmer en jouant) : le duel se joue au **Mikado pur**, sans colonnes.

- **Le tas** : les 24 cartes, mélangées, jetées en vrac au centre de la table. Une carte est **libre** si rien ne
  la recouvre, **coincée** sinon, avec un risque affiché (1 carte au-dessus : 25 % ; 2 : 40 % ; 3 ou plus : 60 %).
- **Gagner** : reprendre les **six cartes de la couronne**, marquées d'or, posées sur le tas. Battre le Roi, c'est
  lui reprendre la couronne que le Joker lui a volée — celle de l'icône du jeu.
- **Le tour** : carte libre = gratuite ; carte coincée = pari au risque affiché ; après chaque prise réussie, on
  choisit entre **encaisser** (les cartes du tour sont acquises) et **continuer** (on retente, en risquant tout le
  tour). Si le tas bouge, on perd les cartes du tour en cours, et c'est à lui de jouer.
- **Son tour** : il rajoute une carte en vrac sur le tas — chaque échec rend la suite plus difficile.
- **Perdre** : au **troisième tas qui bouge** (le bébé pardonne le premier faux pas). Une bougie s'éteint, comme à
  toutes les tables.
- **Les verbes** : ceux du tableau des compétences, avec la fatigue habituelle.

**À mesurer en simulation** : l'équilibre du duel (cible : ~35 % de victoires bien jouées sans objet, ~70 % avec),
les risques affichés, et ses deux caprices (pistes : la couronne fait huit cartes ; il rajoute deux cartes au lieu
d'une).

### Le Joker : le maître du jeu (idée, à développer plus tard)

Un bouffon au-dessus de tout le monde, et l'adversaire final. Au tarot, c'est l'Excuse : la carte qui ne suit aucune
règle.

- Il peut **prendre la place** du Valet, de la Dame ou du Roi à une table, et nous affronter à un autre jeu. Au plus
  une fois par personnage, peut-être jamais : c'est le hasard.
- **Décidé, son allure** : un marionnettiste, qui tient notre villageois au bout de ses ficelles. Visage poudré, losange
  rouge sous l'œil, sourire calme : le Valet montre ses dents, lui n'en a pas besoin. Malin, il laisse pendre le
  villageois ; furieux, il boude, sa poudre s'envole et le villageois se retrouve la tête en bas ; hilare, il rit aux
  larmes. Il ne doit jamais faire peur. Dessiné dans `art/joker.py`, en calques, mais pas encore dans le jeu.

  ![Le Joker, ses trois humeurs, puis entre le Valet et la Dame](joker.webp)

- Les dames et les échecs avaient été écartés pour leurs règles : il n'en garde que l'idée d'un plateau.
- **Décidé** : son jeu est un **plateau avec des pièces à déplacer**, comme les dames ou les échecs, mais avec une
  mécanique entièrement inventée et bien plus simple. Il se complique à mesure qu'on avance : le Joker du Valet se bat
  facilement, celui du Roi demande du savoir-faire, et le dernier Joker a tout.
- **La table devient le spectacle** : face à lui, l'espace de jeu se transforme. Un public apparaît, comme sur une scène
  de théâtre, et la partie fait partie intégrante de la représentation. Voir les pistes dans la
  [feuille de route](FEUILLE-DE-ROUTE.md#6-le-joker).
- À trancher : les boss se jouent désormais au solitaire. Le Joker est-il l'exception ?
- À creuser : nos propres cartes comme pièces, chacune bougeant selon le verbe de son âge, pour que les règles
  s'apprennent déjà au solitaire ; un signe qui le trahit dans les jardins (un grelot), pour qu'il ne tombe pas sans
  prévenir ; une rencontre garantie avant la fin ; et ce que la fin dit de lui.

## L'aventure

**Décidé**

- On avance sur une carte du monde à chaque table gagnée. Les rencontres apportent bonus, malus et surprises.
- Quand toutes les bougies sont éteintes, on **recommence depuis le début**, en conservant **tout ce qui a été débloqué**.

**Proposé**

| Perdu avec l'aventure | Gardé pour toujours |
|---|---|
| Position sur la carte, pièces, bonus temporaires | Cartes, familles, compétences, colonnes, automatismes |

- Séparer la **collection**, qui grandit toujours, du **petit paquet** qu'on compose avant de partir. Sans cela,
  chaque déblocage rallongerait les parties.
- Des automatismes à débloquer, par exemple les bébés qui se rangent seuls.

### La carte

![Les jardins](carte/jardins.webp)

**Décidé** ([voir l'animation](carte/deplacement.webp))

- Un décor en 2,5D, en **vue très plongeante**, où le joueur avance en profondeur.
- Un lieu **resserré : une scène de théâtre** d'époque, avec des décors en volume.
  Tout partage la même perspective. Seuls les personnages restent des dessins à plat.
- **La carte se lit comme une carte** : des étapes séparées, reliées par des passerelles.
- **Tout a une raison d'être sur cette scène.** On joue une pièce : chaque élément est un décor,
  construit ou peint par les gens du théâtre, et il représente le lieu de l'acte.
- Le joueur est un **villageois**. Il parcourt **quatre étapes par lieu**, adversaire compris : huit pour l'instant, douze
  quand le Roi aura son acte.
- **Premier acte, les jardins du château au coucher du soleil.** Des estrades de gazon à la charpente apparente,
  un jardin peint sur une toile clouée au sol, le château peint au fond, le Valet décalé à droite.
- **Le passé reste visible** : le tapis rouge se déroule derrière le joueur, un drapeau marque les étapes gagnées.
- **Le lointain est caché** sous un drap, qui s'envole quand on s'en approche. On voit deux rangs devant soi, pour
  choisir son chemin (dans le prototype).
- **La lumière dit où l'on en est.** Une ambiance bleutée, et des sources chaudes qui ont chacune un sens :
  - un projecteur suit le joueur ;
  - les lanternes éclairent le chemin parcouru et les passerelles ouvertes ;
  - un faisceau plus doux montre les étapes que l'on peut choisir ;
  - les trois chandelles de la rampe sont les vies : une défaite en éteint une ;
  - la toile du fond garde sa propre lumière, derrière l'adversaire.

**Transitions décidées**

- **Choisir une table : la caméra plonge** jusqu'au tapis. Environ une seconde, qu'un clic accélère.
  Au retour, elle remonte : un drapeau se plante, ou une bougie s'éteint.
- **Le rideau est réservé aux grands moments** : lever du premier acte, duel, fin d'aventure. Il tombe lourdement et
  rebondit. Si l'aventure est perdue, il tombe *sur* le villageois.
- **Une cinématique ne se passe qu'avec son bouton « Passer »** (le lever de rideau, l'entracte) : un clic ou une touche
  de trop la gâchait. Le bouton saute à la fin, sur un fondu. Les petites animations, elles, s'accélèrent d'un clic.
- **La trappe** est la première surprise : le villageois a le temps de regarder le joueur avant de tomber. Plus large que
  le trou, il s'étire pour y passer.
- Plus tard : la canne qui tire le villageois hors de scène, et le noir complet.

### Un acte par adversaire

![Les salons, au bal masqué](carte/salons.webp)

**Décidé**

- **Deuxième acte, les salons de la Dame**, sur le même plan à quatre rangs. Une galerie des glaces au plafond à
  caissons, des lustres, un parquet de Versailles, des boiseries, des velours roses et des candélabres. La Dame trône
  dans l'arche du fond.
- **L'entracte est un changement à vue**, comme au temps de Louis XIV : pas de rideau, un seul plan, une trentaine de
  secondes.
  - Le Valet refuse de quitter son fauteuil, et tombe dans la trappe qu'il a fait installer. Les cartes de ses manches
    remontent sans lui.
  - Au coup de sifflet, un nuage de machinerie emporte le villageois par-dessus la scène pendant que les jardins se
    démontent : tapis rembobiné, passerelles défaites planche à planche, estrades avalées par leurs trappes, parterre
    enroulé, toile remontée aux cintres. Derrière, deux machinistes courent dans les roues des treuils.
  - Les salons se montent dans l'autre sens, et l'enseigne « Acte II » descend des cintres sur les trois coups.
  - La Dame passe la tête par le petit rideau de sa loge, puis l'ouvre en grand.
- Bougies, pièces, compétences et passe-droits passent d'un acte à l'autre. Le duel de la Dame ouvre l'entracte
  vers la chambre du Roi ; le duel du Roi termine l'aventure.

![La chambre du Soleil, à l'entrée de l'acte](carte/chambre.webp)

![La pénombre devant le trône](carte/chambre-nuit.webp)

- **Troisième acte, la chambre du Roi** (décidé : version A « la chambre du Soleil », retenue parmi trois
  propositions dans `art/propositions/chambre.py`) :
  le lit à baldaquin au fond, un ciel peint au couchant, et une **toile clouée au plancher au motif du dos des
  cartes** (cramoisi, parquet de Versailles en filigrane doré, coins rentrants de boiserie, un grand soleil de
  marqueterie) — le même principe que le parterre des jardins et le parquet des salons. **Sa surprise** : la
  pénombre gagne à chaque étape franchie ; devant le trône, ne restent que les lanternes du chemin et la lumière
  du lit. **Son duel** se joue au Mikado pur (voir [Le Roi : le Mikado](#le-roi--le-mikado)).
  Les deux autres propositions écartées : **B**, le cabinet du Mikado (grande table, lampe à huile), et **C**,
  l'antichambre aux sentinelles (24 cartes debout, cheminée).
- **Des surprises tirées au hasard**, à la place de la trappe. La Dame les annonce à demi-mot en nous recevant :
  - **le bal masqué**, un soir sur deux : les étapes d'un rang (le deuxième ou le troisième) portent un domino noir et
    un loup doré. On ne sait pas ce qu'elles cachent avant d'y arriver ;
  - **le carnet**, un de ses deux [caprices](#les-caprices-des-boss) : à la première table des salons et au duel, elle a
    lu deux de nos cartes cachées, marquées de son œil. Elle garde une carte de moins en main, mais à chacun de ses tours, elle vient en prendre une sous nos
    colonnes, en plus de sa demande. Il faut les découvrir avant elle. La règle s'ajoute à celles de la table.
- Les autres manières de l'y faire entrer ont été écartées : mêler ses tables à celles des jardins, ou choisir en partant
  l'acte qu'on joue.

### Les étapes

| Socle | Étape |
|---|---|
| Table de jeu, rouge | Une table à gagner |
| Castelet, violet | Une rencontre, avec un choix |
| Cloche, vert | Un souper : on rallume une bougie |
| Chevalet, bleu | Le peintre : il réveille une compétence |
| Étal, jaune | Le marchand : on dépense ses pièces |
| Puits, turquoise | Un mini-jeu, à choisir ou à piocher (pas encore dans le jeu, voir [le catalogue](MINI-JEUX.md)) |

Maquette dessinée par `art/carte/carte.py`.

**Dans le prototype** (à confirmer en jouant)

- **Trois bougies.** Une table perdue en éteint une, et il faut la rejouer avec une autre donne. Sans bougie, l'aventure
  est finie.
- **Abandonner une table** commencée coûte aussi une bougie, après confirmation : certaines donnes tournent en rond.
- Une table gagnée rapporte **8 pièces**. Le marchand vend un passe-droit (6) ou une bougie (9).
- Un passe-droit acheté ou reçu sert à la table suivante ; il est perdu ensuite, utilisé ou non.
- On commence avec deux compétences, enfant et parent. **Celles que le peintre réveille sont acquises pour toujours**,
  même si l'aventure est perdue. C'est le seul déblocage permanent pour l'instant.
- Le souper donne 6 pièces si les trois bougies brûlent déjà.
- Trois rencontres dans les jardins : le souffleur coincé, le heaume à vendre, la tante taillée. Deux dans les salons :
  le thé renversé et le menuet.
- **La trappe s'ouvre une fois par aventure**, dans les jardins seulement, à la deuxième ou à la troisième étape, sauf
  sur une table. On tombe à une table contre le Valet, puis on remonte et on retrouve l'étape prévue.
- **Le duel** : l'adversaire joue toutes les deux cartes au lieu de trois, et il a un
  [caprice](#les-caprices-des-boss). Battre le Valet ouvre l'entracte, battre la Dame gagne l'aventure. Dans les deux cas,
  une bougie se rallume.
- Quitter le jeu pendant l'entracte le reprend directement dans les salons.

### La carte tirée au hasard

**Dans le prototype** : les estrades ne bougent pas, mais ce qu'elles portent est tiré au hasard à chaque acte, parmi
172 cartes possibles. Toutes tiennent les mêmes promesses :

- un embranchement propose toujours deux étapes différentes ;
- chaque sorte d'étape est présente au moins une fois, et le marchand est à portée des deux premières passerelles ;
- pas de marchand ni de souper au premier rang : on n'a encore rien à dépenser, ni bougie à rallumer ;
- un chemin au plus évite toute table avant le duel.

Une étape lointaine se désigne à la souris pour savoir ce qu'elle est, y compris le trône et son caprice.

**Appris en le faisant** : on ne peut pas garantir à la fois un marchand et une table sur *chaque* chemin et un vrai choix à
chaque embranchement. Il n'y a pas assez d'estrades. Le marchand est donc toujours accessible, jamais imposé.

### Les caprices des boss

**Dans le prototype** : une règle de plus au duel, tirée au hasard, annoncée au début de l'acte.

| Boss | Caprice | En jouant bien | Au hasard |
|---|---|---|---|
| Le Valet | Il se bat avec les plus âgées des cartes cachées | 90 % | 42 % |
| Le Valet | Il a déjà un otage : une seule bataille perdue suffit | 94 % | 66 % |
| La Dame | Six cartes en main au lieu de cinq | 30 % | 14 % |
| La Dame | Le carnet : cinq cartes, et deux des nôtres qu'elle a lues | 37 % | 13 % |

Victoires sur 300 duels, avec les deux compétences de départ. Avec les six, bien jouer donne 99 à 100 % contre le Valet, et
38 à 43 % contre la Dame. **La Dame est devenue un vrai boss, le Valet pas encore.**

Caprices essayés, puis écartés : **deux mensonges**, ou un mensonge incertain. Aucun effet mesurable (96 à 98 %) : ce qui
rend le Valet fort, ce sont ses cartes, pas ses mensonges. Et le carnet avec une carte de moins en main rendait le duel de
la Dame plus facile (73 % contre 60 % sans caprice).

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

- Un **dessin animé en 2D pour adultes**. Rick et Morty sert de repère pour le ton, pas de modèle à copier.
- Ni pixel art, ni réalisme (même peint), ni 3D. Une profondeur en 2,5D est possible pour le Valet, la Dame et le Roi.
- **La situation est dramatique, le personnage est ravi.** La perruque de l'ancêtre a pris feu, elle
  fait comme si de rien n'était. Les personnages sont vivants et sûrs d'eux, jamais déprimés.
- **Le solitaire classique reste dans le jeu, en pixel art** : c'est de là que tout est parti. Il n'est ni à redessiner, ni à retirer.
- Application de bureau en Kotlin, interface entièrement sur mesure, aucune trace de Material Design. Police Lexend.
- Le jeu doit rester lisible avec une **vue floue en fin de soirée**. Une information importante passe par la
  couleur et la silhouette, jamais par la seule forme d'une lettre.

![Quelques cartes et le Valet](style.webp)

- Dessin simple et expressif, trait d'encre irrégulier, couleurs vives, une seule ombre franche.
- **Un seul personnage important par carte** : les objets et les animaux ne lui volent pas la vedette.
- Du tarot, seulement le cadre, un titre solennel, une auréole et des rayons en retrait.
- Un léger effet de carte ancienne : hachures dans les ombres, grain du papier, bords patinés.
- Cadre clair côté cour, cadre sombre côté scène.
- **Une touche Louis XIV, discrète** : coins rentrants des boiseries, parquet de Versailles et soleil au dos des cartes,
  salon lambrissé pour la bataille, quelques répliques. Pas de fleurs de lys, pas de dorures partout. Le décor est
  d'époque, les gags peuvent être anachroniques.
- **Le Valet est un domestique de grande maison**, soigné et sobre : livrée, cravate de dentelle, gants, plateau.
  Le comique vient de son sourire et de la carte dans sa manche, pas du costume.
- **Les personnages sont des marionnettes** (dans le prototype) : leur portrait est découpé en calques, que le jeu
  anime. Au repos, le Valet cligne des yeux, regarde en coin, bat les cartes de son plateau, salue de la tête et, quand
  il est malin, hausse les sourcils en faisant briller sa dent en or. Il sursaute quand son humeur change, tremble de
  colère ou se tord de rire. Son regard en coin ne trahit pas ses bluffs : il en fait autant quand il dit vrai. Dans
  les jardins, le villageois trépigne en attendant qu'on choisisse.
- **Chaque personnage fait son entrée** (dans le prototype) : au début de son acte, il passe la tête par une fente du
  rideau (le grand pour le Valet, celui de sa loge pour la Dame) en le tenant fermé sous son menton, regarde à gauche
  et à droite, lâche une réplique et disparaît. Le Valet ouvre les jardins, la Dame les salons. Les mimiques se
  commandent depuis la mise en scène, et chaque marionnette les traduit à sa manière.
- **Personne ne surgit quand on s'assoit à une table** : un personnage qui jaillissait pendant la plongée de la caméra
  faisait l'effet d'un *screamer*.
- **Les répliques s'écrivent à la machine** (dans le prototype), avec un babil à la voix de chacun ; un clic
  termine la phrase.

`art/exporter.sh` redessine toutes les images du jeu.

**Le nom et l'icône** (décidé) : le jeu s'appelle « The Shady Court », « Shady Court » sous l'icône d'un téléphone. Le titre est
une bannière à grelots, sans rien autour : le rideau du menu suffit. L'icône montre le Joker par la fente du rideau, coiffé
de la couronne volée au Roi ; aucun or sur son bonnet, pour ne pas brouiller la couronne. Les deux sont dessinés par
`art/identite.py`, et `art/identite.sh` les exporte pour Mac, Windows, Linux, iOS, Android et les magasins. Jusqu'à
48 pixels, l'icône prend un dessin simplifié : le visage et la couronne, à gros traits.

**Le plateau et les menus** (dans le prototype)

- **La table est un vrai plateau** vu du dessus : cadre de noyer marqueté, tapis incrusté et brodé.
- **La pioche et les familles rangées ne se ressemblent plus** : le Valet sert les cartes sur son plateau d'argent, à
  gauche ; les familles se rangent dans quatre niches de velours creusées dans le bois, à droite.
- Le Valet est dans sa loge, la même que son trône des jardins. Les otages sont derrière des barreaux.
- La Dame a la même loge. En dessous, sa main en éventail de dos de cartes, et « Sa main : N sur 8 », en rouge quand
  elle approche de la fin.
- **Le lancement est un château de cartes** : dans un rond de lumière, devant le rideau, les 24 cartes des familles
  montent en trois étages. La main gantée du Valet en tire une, celle du bas, tout s'écroule, et le titre tombe sur
  les ruines. Cinq secondes et demie, qu'un clic ou une touche passe, et sa dernière image est le menu.
- **Le menu est le théâtre avant le lever du rideau** : six grandes cartes de tarot à choisir. La carte choisie grandit et
  montre ce qu'elle propose. Lancer l'aventure lève ce même rideau.
- **« Une table » commence par choisir son adversaire** : un éventail de cartes, une par adversaire avec son portrait
  (le Valet et la Dame, puis le Roi et le Joker). Le panneau ne propose ensuite que ses tables : reprendre, découverte,
  complète. Les sous-menus sont compacts, avec une seule légende en bas pour la ligne choisie : la liste de toutes les
  tables dans un seul panneau débordait de la fenêtre.
- **Chaque écran a un bouton pour revenir**, en plus de la touche Échap : « Retour », « Menu », ou le nom du lieu de
  l'aventure (« Les jardins », « Les salons »).
- **Le solitaire classique** garde son pixel art, mais se joue sur le même plateau de noyer que les familles, avec une
  marge à gauche pour le score et les commandes.
- **La collection** montre les 24 cartes sur le rideau : un onglet pour toutes, puis un par famille, du bébé à
  l'ancêtre. Une carte ouverte arrive face cachée et se retourne ; on la tourne dans tous les sens, on voit son dos, on
  zoome. Pour l'instant, toutes les cartes y sont : rien ne s'y débloque encore (voir la collection proposée dans
  [L'aventure](#laventure)).

**Les portraits** (décidé)

Chaque gag fait un clin d'œil au verbe de l'âge, pour aider à retenir les compétences. Dans la collection, chaque carte
a aussi une courte histoire qui raconte son gag et glisse ce verbe (`CollectionWords.kt`). Les 24 portraits sont
dessinés dans un fichier par famille (`art/perruques.py`, `chevaliers.py`, `comediens.py`, `marionnettes.py`), avec ce
qu'ils partagent dans `art/visages.py`.

| Âge | Perruques | Chevaliers | Comédiens | Marionnettes |
|---|---|---|---|---|
| 1. Bébé | L'héritière : une énorme perruque, et elle dessous | Le heaume : dans le casque de son père | La malle : née dans les costumes | La couronne : elle lui sert de chaise haute |
| 2. Enfant | Le buffet : sous la nappe, la pièce montée avance | La trappe : dans l'armure de son père, avec une porte | Le dragon : il réclame un goûter | La boîte : à surprise, et la surprise sursaute |
| 3. Ado | La teinture : verte | La mèche : elle dépasse du casque | La tomate : elle la renvoie au public | Les ciseaux : il a raccourci le rideau |
| 4. Parent | La frégate : un navire de guerre dans les cheveux | La monture : il porte son cheval | Les rôles : tous les chapeaux, une moitié de moustache | Les marmots : un enfant au bout de chaque bras |
| 5. Grand-parent | Le face-à-main : il devine tout, sauf le chat dans sa coiffure | Les mailles : elle tricote une cotte | Le souffleur : il souffle aussi la fin | Les cartes : elle devine la tienne, quatre dans la manche |
| 6. Ancêtre | Le lustre : sa perruque brûle | Le rocher : l'épée ne vient toujours pas | L'ingénue : des tresses blondes sur des cheveux blancs | Le bonnet : il dort, on joue tout bas |

Pour rester lisible en petit, un portrait est un **plan serré** : la tête occupe la moitié de la largeur de la carte, et
l'âge se reconnaît à la silhouette (casque trop grand, tresses, moustache, barbe blanche…).

**À faire**

- Le portrait du Roi.
- Les chiffres des cartes assombries (endormies ou devinées) se lisent mal quand la vue est floue.

## Premier prototype

**But** : savoir si « l'âge change ma façon de jouer » est amusant, avant de construire quoi que ce soit autour. Si
cinq minutes ne donnent pas envie de relancer, une carte du monde n'y changera rien.

**Ce qu'il contient** : la table à 24 cartes, les six compétences, le Valet et sa bataille. Les 24 portraits sont
dessinés. Le solitaire classique est intact.

**Ajouté ensuite** :

- [les jardins](#la-carte), avec leurs étapes et les compétences à débloquer ;
- les 24 portraits, la collection, l'écran de lancement, les marionnettes et les répliques à la machine ;
- [la Dame et ses 7 familles](#la-dame--les-7-familles), à une table seule puis dans
  [ses salons](#un-acte-par-adversaire), deuxième acte de l'aventure ;
- [la carte tirée au hasard](#la-carte-tirée-au-hasard) et [les caprices des boss](#les-caprices-des-boss).

**Hors du prototype** : le Roi, le Joker, les mini-jeux, les objets du marchand et les événements à table.

### Règles ajoutées en le construisant (à confirmer en jouant)

- **On gagne en démasquant le Valet** : quand il reste moins de trois cartes cachées, il n'a plus de quoi mentir et
  tout se range seul. Sans cette règle, une partie des tables simulées restaient bloquées, sur une fin déjà jouée.
- **On perd au deuxième otage.** Il prend la plus âgée des cartes battues. Une bataille gagnée en libère un.
- Le **passe-droit** gagné en bataille se garde. Il permet un coup interdit, avec n'importe quelle carte visible. Il ne
  part jamais tout seul : on clique dessus d'abord.
- Seul un ancêtre, ou un parent grâce à sa compétence, occupe une colonne vide.
- Le Valet n'utilise pas les compétences de ses cartes.
- L'annulation s'arrête à la dernière information obtenue : carte révélée, bataille, compétence du grand-parent.
- Deux tables au choix : *découverte* (enfant et parent) et *complète* (les six).

### Lire la règle sur la table

Premier retour de jeu : trois colonnes semblaient suivre trois règles différentes, car les passe-droits se dépensaient
sans prévenir ni laisser de trace. Depuis :

- une étiquette sous chaque colonne montre la carte attendue (âge, cadre et familles) ;
- toute carte posée hors règle porte un **cachet de cire rouge**, le même que sur le bouton du passe-droit ;
- au survol, une phrase dit où va la carte et ce que fait son éclair ; un coup refusé explique pourquoi.

**À retenir pour la suite** : toute exception à une règle doit être voulue par le joueur et rester visible.

### Réglage

Cinq colonnes, le Valet joue toutes les trois cartes, 300 tables simulées
(`SOLITAIRE_SIMULATION=300 ./kotlin test -m engine`) :

| | Six compétences | Deux compétences |
|---|---|---|
| Joueur qui cherche le mensonge | 100 % gagnées | 96 % gagnées |
| Joueur qui se bat au hasard | 87 % gagnées | 87 % gagnées |

Une table dure un peu moins de 35 coups, avec environ deux tours du Valet. Avec deux compétences, le robot n'a pas
terminé 3 % des tables. C'est un premier adversaire, volontairement facile.

**La suite** : voir la [feuille de route](FEUILLE-DE-ROUTE.md).

### Dans le code

- `engine/src/families/` : les règles, indépendantes du Klondike. `Advisor` donne les indices et joue les simulations.
- `shared/src/families/` : la table, la bataille, les 7 familles (`LadyScene.kt`) et les marionnettes (`Puppet.kt`,
  `Lady.kt`). Tous les textes sont dans `Words.kt`.
- La sauvegarde (`valet.properties` pour « Une table », quel que soit l'adversaire) rejoue les actions depuis la graine,
  choix de l'adversaire compris.
- `engine/src/families/Journey.kt` : les règles de l'aventure, ses deux actes, les cartes tirées au
  hasard (`Maps`) et les caprices. `shared/src/journey/` :
  la scène (`Garden.kt` pour les jardins, `Salons.kt` pour les salons, `SceneChange.kt` pour l'entracte), les transitions
  et les panneaux. Tous les textes sont dans `JourneyWords.kt`. L'aventure se sauvegarde dans `aventure.properties`, sa table en cours dans
  `aventure-table.properties`.

## Questions ouvertes

**Réponses déjà obtenues en jouant**

- La règle ne se lisait pas sur la table : corrigé, voir [Lire la règle sur la table](#lire-la-règle-sur-la-table).

**À trancher en jouant**

1. La table est-elle trop facile ? Trop longue ?
2. Range-t-on assez, ou garde-t-on toutes ses cartes dehors maintenant qu'on gagne en démasquant le Valet ?
3. L'aide-mémoire des cartes visibles rend-il le mensonge trop facile à trouver ?
4. Quelles compétences ne servent jamais ?
5. L'aventure est-elle trop facile avec trois bougies, maintenant qu'un boss battu en rallume une ? Le duel du Valet se
   sent-il différent d'une table ordinaire ?
6. La plongée et la trappe amusent-elles encore à la dixième fois ?
7. Les étiquettes sous les colonnes restent-elles utiles une fois la règle acquise, ou faut-il pouvoir les couper ?
8. Le duel de la Dame est-il difficile, ou injuste ? Son carnet se lit-il ? Sait-on qu'il faut découvrir les cartes à l'œil avant elle ?
9. Le bal masqué donne-t-il envie de deviner, ou seulement l'impression de choisir au hasard ?
10. Les salons sont-ils assez différents des jardins, maintenant qu'il n'y a plus de trappe ?
11. Deux aventures de suite se ressemblent-elles encore ? Voir deux rangs devant soi change-t-il le chemin qu'on prend ?
12. Retient-on le caprice annoncé au début de l'acte, et change-t-il la façon de jouer ?

**Pour plus tard**

- La colonne des 7 familles dans le tableau des compétences.
- Comment les compétences s'améliorent.
- D'autres rencontres, d'autres choses à acheter, et la lumière qui change au fil de l'acte.
- Ce que chaque lieu change aux règles de la table.

## Idées écartées

| Idée | Raison |
|---|---|
| Dames et échecs | Règles trop compliquées à apprendre et à programmer |
| 1, 2, 3, soleil | Pas un jeu de plateau |
| Pouilleux, Memory, comme jeux d'un adversaire | Remplacés par la bataille et les 7 familles |
| Familles Boulanger et Jardinier | Des métiers, pas des univers |
| Trois tempéraments par tranche d'âge | Trop peu : chaque âge a maintenant sa compétence |
| Un pouvoir par famille dès le départ | Trop à retenir en plus des âges |
| Ambiance inquiétante à la Inscryption | On préfère faire rire |
| Style réaliste | Essayé sur deux cartes : terrifiant |
| Pixel art | Style du premier solitaire, abandonné pour la suite |
| Dessin tout en rondeurs, joues roses | Trop enfantin |
| Personnages usés et blasés | Trop déprimant |
| Carte en jeu de l'oie | Trop restreint pour les décors et les animations |
| Carte en grand paysage | Trop vaste et trop plat |
| Carte en grand escalier symétrique | Un beau décor, mais pas une carte |
| Carte en îles sur l'eau | Rien ne justifie un bassin de pirates sur une scène |
| Valet façon Robin des bois, ou bouffon à perruque géante | Il doit rester un vrai valet, entre les deux |
| Bataille à une seule carte | Une chance sur deux, aucun choix |
| Lancement sur les trois coups du brigadier | N'évoquait pas grand-chose : remplacé par le château de cartes |
| Le Valet qui surgit quand on choisit une table | Un effet de *screamer* |
| Les tables de la Dame mêlées aux jardins, ou une aventure par adversaire | Un acte par adversaire raconte mieux la pièce |
| 7 familles gagnées en rangeant les familles, ou en les comptant | Des tables trop longues, une fin moins claire |
| La Dame qui prend toute carte visible, ou aussi les familles rangées | Trop punitif et trop dur à lire |
| Une Dame aux mains réalistes, ou à la colère masculine | Elle reste dessinée, féminine et séduisante |
