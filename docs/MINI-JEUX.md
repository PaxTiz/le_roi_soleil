# Les mini-jeux

Le catalogue des jeux de plateau qu'on croise entre deux combats. Rien n'est encore développé.
Leur rôle dans l'aventure est décrit dans la [feuille de route](FEUILLE-DE-ROUTE.md#2-la-boucle-du-jeu).

## Décidé

- **Les mini-jeux sont rangés en trois familles**, selon ce qu'on y fait : **Deviner** (information cachée, on
  déduit), **Tenter** (hasard maîtrisé, on mise), **Poser** (information parfaite, on place pions, tuiles ou
  murs). *(Remplace les quatre catégories précédentes.)*
- **Objectif : dix-huit mini-jeux, six par famille**, pour que les tirages restent équilibrés.
- **Ce sont des jeux de plateau** : pas de jeux de cartes, pas de jeux de dés seuls.
- **On part d'un vrai jeu existant.** Il n'a pas besoin d'être connu de tous : les règles sont expliquées au
  joueur avant sa première partie, comme pour tout nouvel écran. La vraie exigence reste : **ça s'explique en une
  phrase**, et n'importe qui peut y jouer.
- **Changer l'échelle est accepté** tant que le jeu garde son intérêt (plateau plus petit, moins de pions, moins
  de tours, une seule manche). **Changer la mécanique se juge au cas par cas** : c'est là qu'on réinvente, et
  c'est à éviter. *(Assouplit la variante simplifiée systématique.)*
- **Un mini-jeu dure deux à cinq minutes**, ne demande ni réflexes ni adresse, et laisse toujours un vrai choix.
  Il change à chaque fois : une autre mise en place, et parfois une manie de l'hôte. **Perdre ne coûte jamais une
  bougie.**
- À une étape, on choisit entre **un jeu tiré au hasard dans chaque famille**, ou **une pioche au hasard parmi
  tous les jeux**. Avec six jeux par famille, la pioche uniforme est équilibrée ; si les effectifs divergent un
  jour, il faudra tirer d'abord une famille — à trancher à ce moment-là.
- **Les noms sont provisoires** : ce sont des places à remplir, pas des titres définitifs. Dans les listes
  ci-dessous, « accepté » parle du jeu lui-même : la direction artistique et l'intégration dans l'aventure seront
  refaites dans tous les cas.

## L'étape de mini-jeu (proposé)

On s'arrête au puits, le socle turquoise de la carte, et l'on trouve **trois portes**, une par famille. Chacune
montre le jeu qui a été tiré et ce qu'il rapporte. À côté, **le chapeau** : on y pioche un jeu parmi tous ceux qui
restent, sans savoir lequel. C'est la pioche au hasard.

- **Le chapeau paie mieux.** On choisit entre un jeu qu'on aime et un gain plus gros, à l'aveugle.
- **La famille qu'on vient de jouer est fermée à l'étape suivante.**
- **Un jeu déjà joué ne revient pas** dans la même aventure.
- Le tirage dépend de la graine de l'aventure : recharger la partie ne change pas les portes.
- **À retoucher** : la maquette du puits (`art/carte/carte.py`) dessine quatre portes ; il en faut trois.

## Liste 1 — Acceptés, tels quels

Règles et échelle intactes ; seule la peau change (nos familles, nos âges comme pions).

| Famille | Jeu | Le vrai jeu | Pourquoi ça tient |
|---|---|---|---|
| Deviner | **Le bal des suspects** | Qui est-ce ? | Le vrai jeu a 24 suspects : nos 24 cartes. Deux à cinq minutes. |
| Deviner | **Le secret du cabinet** | Mastermind | Trois à cinq minutes ; nos six âges comme couleurs, c'est le jeu exact. |
| Poser | **Les espaliers** | Puissance 4 | Deux à cinq minutes ; on varie par la mise en place, pas par les règles. |
| Poser | **Le petit moulin** | Three men's morris | Un vrai jeu traditionnel à part entière, pas une réduction. |

## Liste 2 — À adapter (l'échelle seulement, mécanique intacte)

| Famille | Jeu | Le vrai jeu | L'adaptation |
|---|---|---|---|
| Deviner | **Le crime du château** | Cluedo | Trois suspects, trois pièces, trois lieux. |
| Deviner | **La boîte noire** | Black Box | Plateau réduit. |
| Deviner | **Le fugitif dans les loges** | Scotland Yard | Carte réduite, peu de tours. Marque à vérifier. |
| Deviner | **Mr. Jack réduit** | Mr. Jack | À valider en jouant. Marque récente. |
| Tenter | **Le biribi** | Le biribi | Tableau de nos 24 cartes au lieu des 70 numéros. |
| Tenter | **Le trictrac court** | Le trictrac | L'hyper-backgammon (trois pions chacun) est une variante réelle et publiée. |
| Tenter | **Les petits chevaux** | Les petits chevaux | Piste courte, deux coureurs. *Maillon faible : le vrai choix est à vérifier.* |
| Tenter | **Le jeu royal d'Ur** | Le jeu royal d'Ur | Plateau réduit ; règles reconstruites. |
| Tenter | **Can't Stop** | Can't Stop | *Doublon « s'arrêter à temps » avec le Roi — à trancher.* |
| Tenter | **Camel Up réduit** | Camel Up | Course raccourcie. Marque récente. |
| Poser | **Le go sur petit goban** | Le go | 5×5 (le 7×7 dépasse cinq minutes). |
| Poser | **Hex** | Hex | 5×5 ou 7×7. |
| Poser | **Quoridor réduit** | Quoridor | Petit plateau. Marque à vérifier. |
| Poser | **La tour de Hanoï** | La tour de Hanoï | 4 ou 5 disques ; solo, on joue contre le coup optimal. |

**Réserve de Poser** (pour remplacer un jeu qui échoue en validation) : les dominos des familles (*limite
« plateau » : des pièces sur une table*), Blokus réduit, Kingdomino réduit, Qwirkle, Tsuro, le fanorona,
Score Four.

## Liste 3 — Mécanique à revoir

| Jeu | Le problème est dans la mécanique |
|---|---|
| **Le bonneteau** | Démasquer un mensonge annoncé, c'est le cœur du Valet. À réserver à l'acte du Joker, ou écarter. |
| **Les dés menteurs** | « Crier au mensonge » est encore le Valet ; et ce n'est pas un plateau. |
| **Le puits aux vœux** | « S'arrêter à temps » est le plaisir du Roi. |
| **La bataille du Grand Canal** | Balayage, peu de choix ; l'eau ne rentre de toute façon pas dans un théâtre. |

## Mis de côté en attendant mieux

| Jeu | Raison |
|---|---|
| **Les convertis** (Othello) | Aucune échelle ne tient les cinq minutes *avec* l'intérêt : le 6×6 dépasse, le 4×4 est pauvre. |
| **Le jardin à la française** (Carcassonne) | Trente à quarante-cinq minutes ; le solo supprime le partage du paysage, qui est le cœur du jeu. Piste : un duel de 12 à 16 tuiles, à valider. |

## Écartés

| Jeu | Raison |
|---|---|
| Le quinze, le huit de la cour, les cinq plis | Jeux de cartes, hors de la règle « plateau ». Le huit de la cour était le meilleur candidat à une dérogation. |
| Les dés des ancêtres | Jeux de dés seuls. |
| Memory, le jeu de l'oie, la loterie | Pas de vrai choix. |
| Dames, échecs, alquerque | Trop de règles, et le Joker aura son propre plateau. |
| Le plan de table, le portrait de famille | Des casse-têtes inventés, pas de vrais jeux. Le plan de table peut devenir une rencontre. |
| La vente aux enchères | Pas de vrai jeu derrière. Une idée à garder pour le marchand. |
| Le mistigri | Plutôt une rencontre qu'un mini-jeu : une belle première apparition du Joker. |
| 1, 2, 3, soleil ; mikado ; jenga | Adresse ou réflexes. |

## Où en est le compte

Objectif : **dix-huit jeux, six par famille**. Avec trois mini-jeux par acte et trois actes, une aventure en
montre neuf : chaque partie en laisse donc neuf de côté.

| Famille | Acceptés | À adapter | Total nommé | Réserve |
|---|---|---|---|---|
| Deviner | 2 | 4 | 6 | — |
| Tenter | 0 | 6 | 6 | vide — **famille fragile** |
| Poser | 2 | 4 | 6 | sept jeux |

**Tenter est la famille fragile** : les petits chevaux et Can't Stop sont des maillons faibles, et la réserve y
est vide. Pistes : le jacquet (cousin du trictrac), ou trancher le doublon du Roi pour Can't Stop ou le puits.

**Pour l'essai dans les jardins** : six jeux (deux par famille), comme l'annonce la feuille de route ; ils font
varier les trois portes.

## Par lesquels commencer

Les plus simples à développer, en privilégiant les jeux **sans adversaire automatique** :

1. **Deviner** : le bal des suspects, le secret du cabinet, la boîte noire (l'hôte répond vrai, tient un code,
   ou ne joue pas).
2. **Tenter** : le biribi (c'est la maison qui paie, pas d'IA).
3. **Poser** : la tour de Hanoï (solo), puis les espaliers et le petit moulin (IA simple sur petit plateau).

## À surveiller

- **Pas de doublon avec les boss.** Le bonneteau et les dés menteurs ressemblent au Valet ; le puits, le quinze
  et Can't Stop demandent de s'arrêter à temps, comme le Mikado du Roi. À tirer de préférence dans un autre acte
  que celui du boss — ou à trancher.
- **Les marques.** Mastermind, Puissance 4, Qui est-ce ?, Cluedo, Scotland Yard, Mr. Jack, Quoridor, Blokus,
  Kingdomino, Camel Up sont des marques ou des œuvres récentes. On garde nos noms, nos dessins et nos règles, et
  on vérifie ce point avant toute publication. Plus la marque est récente, plus la vérification compte.
- **L'hôte doit savoir jouer** aux jeux de duel (go, Hex, espaliers, moulin, Quoridor, dominos, trictrac) : il
  faut un adversaire automatique, ni idiot, ni imbattable. D'où l'ordre de commencement ci-dessus.
- **Le plafond de cinq minutes se mesure en coups**, pas en minutes : une quinzaine à vingt décisions par
  mini-jeu, comme les simulations des boss.
