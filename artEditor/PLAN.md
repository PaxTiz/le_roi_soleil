# Plan de migration des scripts d'art Python vers Kotlin

État au 2 janvier 2027 (branche `art-kotlin` fusionnée dans `main` le 2 janvier 2027
— le travail continue sur `main`, à la racine du projet ; le 2 janvier au soir,
l'éditeur a gagné l'aperçu « jeu » des marionnettes et ses mimiques, le zoom,
l'export par lot et les vignettes collection, §8.1.2 à §8.1.6).
Ce document est la mémoire du projet : ce qui est fait, les décisions, les pièges
rencontrés, et ce qui reste à faire. À mettre à jour à chaque phase.

## 1. Objectif et décisions

Réécrire les scripts Python de `art/` (génération des sprites du jeu « Le Roi
Soleil ») en Kotlin propre, dans un module séparé `artEditor`, avec à terme un
éditeur graphique Compose Desktop.

Décisions prises avec l'utilisateur :

- **Pixel-perfect au plus près** : les différences practically invisibles à
  l'œil sont acceptées, pas besoin du 100 % partout.
- **Module séparé** : `artEditor` n'a rien à faire dans le jeu compilé ; aucune
  trace de l'éditeur dans le jeu.
- **On garde les scripts Python** : ils ne seront supprimés (phase 4) qu'après
  confirmation de l'utilisateur que la compatibilité est atteinte.
- **Worktrees dans le projet** : `.vibe/worktrees/` (le sandbox refuse
  `~/.vibe/worktrees`). Le worktree `art-kotlin` a été fusionné puis supprimé
  le 2 janvier 2027 ; pour un prochain chantier, recréer un worktree au même endroit.

Phasage validé :

| Phase | Contenu | État |
|-------|---------|------|
| 1 | DSL + renderer Skia + port du Valet + tests golden | Faite |
| 2 | Port des familles, dos, menu, journey, collection HD, Dame | Faite |
| 3 | Éditeur Compose Desktop dans `artEditor` | Faite (visionneuse : aperçu + export) |
| 4 | Suppression des scripts Python | À faire (après confirmation utilisateur) |

## 2. Ce qui est fait

Commits (branche `art-kotlin`) : `52a171e` (base) → `b7d5065` (squelette) →
`d76fe25` (phase 1) → `ca51a4d` (fondations phase 2) → `0e72efe` (contrat
`Famille`) → `e449601` (ports phase 2) → `d160f70` (filtre Paper calibré +
tests golden phase 2) → `a5b99e0` (fix `regenerer.sh`) → `6a10365` (phase 3 :
la visionneuse de l'éditeur). Puis sur `main` : `40431bf` (aperçu « jeu »,
§8.1.2) → `3854a0a` (mimiques, §8.1.3).

### Module `artEditor/src/`

- `Scene.kt` — DSL de scène : `Node`, `Group`, `Path`, `Fill` (dont `Radial`),
  `ImageNode`, `Effect` (Wobble…), `color4f(hex, alpha)`, `color(hex, alpha)`.
- `Dessin.kt` — helpers de dessin ; `f0(v)`/`f1(v)` formatent les nombres de
  façon **indépendante de la locale** via `BigDecimal.setScale(n, HALF_EVEN)`
  (Python arrondit au pair ; `String.format` arrondit au supérieur — bug réel
  trouvé sur des valeurs exactes en `.5` comme `-26.5`).
- `Render.kt` — renderer Skia : remplissages, dégradés radiaux (objectBoundingBox
  via `Shader.makeRadialGradient` + matrice locale), `ImageNode` (échantillonnage
  LINEAR, vérifié meilleur que mitchell/catmull/trilinear), traits de largeur 0
  ignorés (Skia tracerait un hairline là où SVG ne trace rien), Cochin gras via
  `FontMgr.default.matchFamilyStyle`, Lexend variable via `FontVariation("wght", …)`,
  et **`eclairagePapier()`** : réplique manuelle exacte de l'algorithme de
  lighting diffus de WebKit (voir §4).
- `Turbulence.kt` — réplique exacte du `feTurbulence` de WebKit.
- `Export.kt` — export WebP, `crop`, `scaleTo` (MITCHELL par défaut).
- `Main.kt` — CLI : `valet <out>`, `dame <out>`, `cartes <famOut> <collOut>`,
  `journey <out>`, `menu <out> <faceWebp>`.
- `Valet.kt` — port du Valet + `ORDRE` + `valet(humeur)` (image complète pour le menu).
- `Famille.kt` — `interface Famille` (orthographe double-l partout) :
  `CarteFamille(titre, dessin, taille, y)`, `sombre` (défaut false), `couleur`,
  `symbole(c)`, `fond()`, `devant()` (défaut vide), `cartes`.
- `Perruques.kt`, `Chevaliers.kt`, `Comediens.kt`, `Marionnettes.kt` — les 4
  familles (`object X : Famille`).
- `Dame.kt` — `object Dame` (pas d'interface ; calque par calque comme Valet) :
  `calques(humeur)`, `COMMUNS`, `commun(nom)`, `ORDRE`, `dame(humeur)`.
- `Cartes.kt` — `LW=332`, `LH=452`, cadre/bordure, `rrect`, `boiserie`,
  `parquet`, `support`, `carte(f, age)`, `soleil`, `dos`, `tuilesCartes`,
  `pageCartes`, `FAMILLES`.
- `Journey.kt` — `object Journey` : `LARG=240`, `HAUT=270`, `PIED=250`,
  `villageois(dos, pas)`, `cases`, `pagePersonnages()`.
- `Menu.kt` — `object Menu` : `lampion`, `aventure(face)`, `table`, `classique`,
  `collection`, `reglages`, `quitter`, `arcane(n, dessin, c)`, `pageMenu(face)`.
- `Scenes.kt` — **phase 3** : le catalogue des scènes de l'éditeur (`scenes()`), chacune avec la
  géométrie de son export (cadre, échelle, recadrage, qualité WebP) — 43 scènes à l'origine,
  68 depuis le 2 janvier (soir) avec les 25 vignettes « Collection » 3x (996 x 1356 q88,
  commit `b5e4ddb`).
  Valet/Dame : image jointe par humeur dans le cadre des calques (l'ondulation y est
  appliquée au groupe entier, calque par calque à l'export — même champ de déplacement).
  Cartes, journey, menu : cellule isolée, identique à la cellule de la planche.
- `Edit.kt` — **phase 3** : la visionneuse Compose Desktop (`lancerEditeur()`). Liste des
  scènes par section à gauche, aperçu sur damier au centre, barre d'export en bas
  (dialogue d'enregistrement AWT, WebP à la qualité de la scène). Flèches haut/bas pour
  parcourir les scènes. Pas de Material, comme le jeu. Rendu hors du fil de l'interface.
  **2 janvier (soir)** : + la bascule « Vue jeu » sur les scènes du Valet et de la Dame,
  qui montre le compositing des calques comme le jeu l'affiche, et le panneau des calques
  (à droite) : chaque calque dessiné est listé, affichable ou masquable ; les bascules
  « Yeux fermés » et « Parle » et les boutons d'humeur rejouent les mimiques du jeu.
  L'export en vue « jeu » écrit le compositing (`<fichier>-jeu.webp`).
  **2 janvier (soir, suite)** : + zoom à la molette autour du curseur, déplacement au
  glisser, double-clic pour réajuster (une seule boucle `pointerInput`, sans API
  expérimentale ; changer de scène ou de vue réajuste, masquer un calque non), et +
  le bouton « Tout exporter… » qui reproduit les exports du CLI dans un dossier choisi
  (même arborescence que les assets du jeu ; avertissement si on vise
  `composeResources`), hors du fil de l'interface avec progression dans le statut.
- `Marionnette.kt` — **2 janvier (soir)** : le compositing des marionnettes, partagé entre
  le CLI et l'éditeur. `Marionnette` (dossier, cadre translate/scale, ondulation, liste
  des calques à l'export, communaux, `ordreRepos`) : `rendreCalques()` rend chaque calque
  comme à l'export (cadre 920 x 1120 à 2x, trim, offsets) ; `nomsDessines()` donne les
  calques que le jeu dessine pour une humeur, avec les échanges de mimiques (yeux fermés :
  `fermes` à la place de `yeux`, pupilles et cils effacés — seulement si le calque
  `fermes` existe, comme le `has()` de `PuppetLayers` ; bouche qui parle : `parle` à la
  place de `bouche`) ; `composer()` pose les calques dans le cadre. `MARIONNETTE_VALET`
  et `MARIONNETTE_DAME` ; `CalqueRendu.aTraversWebp()` fait l'aller-retour WebP q90 de
  l'export pour que l'aperçu soit ce que le jeu décodera. L'ordre de dessin au repos
  réplique `shared/src/families/Puppet.kt` (Valet) et `Lady.kt` (Dame) — à synchroniser
  à la main si le jeu change.
- `Valet.kt` / `Dame.kt` — **2 janvier (soir)** : + `ordreRepos(humeur)` (les calques
  dessinés au repos, dans l'ordre du jeu — `valet()`/`dame()` s'y réfèrent désormais,
  comportement inchangé) ; + `Dame.listeCalques()` (extraite de `exportDame`).
- `Main.kt` — **2 janvier (soir)** : `exportValet`/`exportDame` passent par
  `Marionnette.rendreCalques()` ; exports vérifiés **identiques à l'octet** avant/après.
- `Scene.kt` — **2 janvier (soir)** : + `marionnette`/`humeur` (optionnels) sur `Scene`,
  renseignés par `Scenes.kt` pour les six scènes du Valet et de la Dame.
- `Scene.kt` — **phase 3** : + `data class Scene` (le descripteur d'une scène du
  catalogue : section, nom, fichier, racine DSL, cadre, échelle, recadrage, qualité ;
  `rendre(render)` donne l'image exacte que l'export écrirait).

### Tests (`artEditor/test/`)

- `Comparaison.kt` — `Écarts` (comparaison premultipliée max-canal, recherche du
  meilleur alignement ±1 px, retourne Triple(sur32, sur128, total)) +
  `racineProjet()`.
- `GoldenValetTest.kt` — phase 1 (seuils 2 px / 10,0 % / 4,0 %).
- `GoldenPhase2Test.kt` — 5 tests (familles, collection, journey, menu, dame),
  seuils `TOLÉRANCE_TAILLE=2`, `TOLÉRANCE_PIXELS_32=12.0`, `TOLÉRANCE_PIXELS_128=3.0`.
- **Les tests encodent leur rendu en WebP à la qualité de référence (90 ; 88 pour
  la collection) avant de comparer** : comparer un rendu brut à une référence
  WebP gonfle les ratios ~10× (artefacts de compression).
- État : **6 tests, ~6 s, tous verts**.

### Références (`artEditor/references/`)

133 fichiers WebP régénérés par la chaîne Python actuelle (5,9 Mo) :
`valet/` (33), `dame/` (37), `families/` (25), `collection/` (25), `journey/` (6),
`menu/` (6), chacun avec son `calques.txt` le cas échéant.
`regenerer.sh` les régénère tous dans une copie sandbox de `art/` (menu.py lit un
`face.webp` frais, comme `exporter.sh`). **Ne supprimer que les sous-dossiers,
jamais le script lui-même** (bug corrigé en `a5b99e0`).

### Mesures de compatibilité (ratios >32 / >128, seuils 12,0 / 3,0)

- Filtre Paper : RMSE 0,04 % vs WebKit, aucun pixel ne diffère de plus de 1 %.
- Menu : aventure 1,90/0,32 ; classique 8,87/0,23.
- Familles : 1,9–3,8 / ≤0,18 ; dos 1,94/0,02.
- Journey : 0,23/0,00.
- Dame : corps 1,85/0,47 ; coiffe 4,31/1,42 ; malin-yeux 3,56/1,13 ;
  **furieux-bouche 10,46/2,42 (le plus serré)** ; main 3,98/1,25 ; carte-0 2,84/0,51.
- Collection : 3,21/0,54.
- Compositing « jeu » (les calques recomposés comme le jeu, au repos et mimiques
  actives, mesuré le 2 janvier soir avec un test jetable non commité) : valet
  2,0–2,1/0,34–0,37 ; dame 2,4–2,5/0,55–0,58.
- Résidus = antialiasing Skia vs CoreGraphics sur traits denses : irréductible.

## 3. Commandes utiles (depuis la racine du projet)

```sh
./kotlin build -m artEditor                 # compiler
./kotlin run -m artEditor -- <cmd> <args>   # exporter (valet, dame, cartes, journey, menu)
./kotlin run -m artEditor -- editeur        # la visionneuse (fenêtre Compose Desktop)
./kotlin test -m artEditor                  # tests golden (~6 s ; pas de filtre --tests supporté)
java -jar build/tools/ktlint-1.8.0.jar "artEditor/src/*.kt" "artEditor/test/*.kt"   # lint
sh artEditor/references/regenerer.sh        # régénérer les références Python (~2-3 min)
python3 artEditor/outils/verifier_port.py <abs .py> <.kt>   # vérifie un port fichier à fichier
python3 build/compare.py <dirA> <dirB> [search] [names...]  # diagnostic RMSE (magick)
```

Notes :
- `lint.sh` échoue dans cet environnement (bug bash 3.2 avec l'UTF-8 `…` dans
  echo) : appeler le jar ktlint directement (1.8.0 épinglé, sha256
  `369ad2b7…eab`).
- Les exports `cartes` prennent des minutes : les lancer en processus
  d'arrière-plan.
- Style : indentation 4 espaces, imports lexicographiques, `max_line_length=off`,
  nommage de fonctions ktlint désactivé. Commentaires de doc en français,
  identifiants en anglais. Pas d'emoji.
- Commits : heredoc avec `Generated by Mistral Vibe.` +
  `Co-Authored-By: Mistral Vibe <vibe@mistral.ai>`.

## 4. Connaissances techniques critiques (ne pas re-découvrir)

- **Les chaînes de filtres WebKit travaillent en linearRGB** (défaut SVG
  `color-interpolation-filters`) : les primitifs générateurs (feTurbulence)
  émettent des valeurs brutes ; la sortie de chaîne est encodée linear→sRGB sur
  RGB tandis que **l'alpha reste brut**. Vérifié empiriquement (alpha exact à
  5e-06 près, RGB décalé).
- **Le filtre Paper** : `eclairagePapier()` dans `Render.kt` réplique à la main
  `FELightingSoftwareApplier` de WebKit (normales de Sobel, facteurs négatifs,
  vecteur de lumière az=225°/el=56°, troncature `uint8_t`, cas de bord à 6
  voisins, couleur `#fffaf0` résolue en flottants linearRGB). Ne **pas** revenir
  aux filtres d'éclairage Skia (`makeDistantLitDiffuse` donnait 12,8 % de RMSE).
- **Géométrie d'export** (vérifiée contre `regenerer.sh`) : families page
  1992×2260 CSS → rendu 2× → crop 664×904 → downscale 464×632 q90 ; collection
  3× → crop 996×1356 q88 sans downscale ; menu page 1992×452 → 2× → crop 664×904
  q90 ; journey page 1440×270 → 2× → crop 480×540 q90 ; calques Dame : groupe
  translaté (234, 262) scale 1,06, WobbleDame, rendu 920×1120 à 2×, trim, q90.
  Ordre des tuiles : `i=0..23 → "${i/6}-${i%6+1}"`, `i=24 → dos`.
- **Rendus cellule isolée == cellule de page** (translations entières en px
  device) : on peut tester des cartes isolées.
- **Les assets commités du jeu sont PÉRIMÉS** : rendus par un `rendu.swift`/WebKit
  plus ancien (commit `1fb56d3` a changé 4× → 2×). La chaîne Python fraîche est
  déterministe et fait foi. Prévenir l'utilisateur : basculer le jeu sur la
  sortie Kotlin décalera le rendu d'un cheveu vs les assets actuels.
- **Contrat de compositing du jeu** (`shared/src/families/Puppet.kt`) : cadre
  920×1120, `ValetLayers = PuppetLayers("valet", Offset(468f, 434f), 2.24f)`,
  calques dessinés 1:1 aux offsets de `calques.txt`.
- skiko 0.156.1 : `SamplingMode` est une interface (companion `LINEAR`,
  `MITCHELL`, `CATMULL_ROM`) ; `ColorFilter.sRGBToLinearGamma` (minuscule) ;
  `Image.encodeToData(WEBP, quality)` ; `Path.makeFromSVGString` gère les arcs.

## 5. Pièges et approches rejetées (ne pas réessayer)

- `import solitaire.arteditor.Visages.*` est **illégal** en Kotlin (on ne peut
  pas star-importer depuis un `object`) : imports explicites + préfixe `Visages.`.
- Filtres d'éclairage Skia pour Paper : conventions de normales différentes de
  WebKit (12,8 % RMSE). Réplique manuelle uniquement.
- Wrappers linearRGB aller-retour sur les chaînes Wobble : aucun gain mesuré
  (Skia fusionne les filtres en programmes float ; la quantification byte de
  WebKit n'est pas répliquée ainsi). Reverté.
- Échantillonnage ImageNode : mitchell/catmull/trilinear tous ≥ LINEAR. Garder LINEAR.
- Comparer rendu brut vs référence WebP dans les tests : gonfle les ratios ~10×.
  Toujours faire l'aller-retour WebP à la qualité de référence.
- `magick -fuzz -metric AE` et la métrique `Écarts` divergent ~10× (fuzz ≈ RMS,
  Écarts = max-canal premultiplié). Écarts est la métrique autoritaire des tests.
- `test@jvm/` comme dossier de sources : silencieusement ignoré — utiliser `test/`.
- Le « mystérieux fichier Familie.kt qui clignote » : c'était des fautes de
  frappe dans mes propres commandes bash (`Familie.kt` simple-l). Vérifier les
  orthographes au niveau octet (`od -c`) avant de théoriser.
- Smart approve bloque par intermittence les commandes composées, scripts
  nouveaux et seds multi-fichiers : répéter la même commande une fois escalade
  vers une confirmation utilisateur et passe.

## 6. Points ouverts et raffinements optionnels

- `dame.py` `commun(nom)` code en dur `calques("malin")[nom]` et `"corps"` est
  dans COMMUNS tout en dépendant de `peau(humeur)` : possible bug Python amont,
  **porté fidèlement, non corrigé** (signalé dans Dame.kt). À trancher avec
  l'utilisateur.
- Letter-spacing du texte : WebKit ajoute l'espacement après le dernier
  caractère (décale le texte centré de spacing/2) — pas encore calibré.
- Frange alpha ~1 px sur les trims de calques (classe phase 1, tolérée).
- Collection 3× : jusqu'à 0,077 % de pixels >128 (dans la tolérance).
- `build/compare.py`, `build/papier.html`, `build/bruit.html` : harnais de
  diagnostic utiles, à garder dans `build/` (gitignoré).

## 7. Suite prévue

**Priorité décidée le 2 janvier 2027 : finir l'éditeur** — les fonctionnalités de
§8.1 passent avant tout autre chantier. Avancement au 2 janvier (soir) :

- **§8.1.2 (calques et compositing du jeu), §8.1.3 (aperçu animé), §8.1.4 (zoom et
  déplacement), §8.1.5 (export par lot) et §8.1.6 (vignettes collection 3x) : faites**,
  commits `40431bf`, `3854a0a`, `54ce274`, `4ad5ff2` et `b5e4ddb` — l'aperçu « jeu »
  compose les calques comme le jeu (vérifié à 2,0-2,5 % >32 / 0,4-0,6 % >128 des
  références, mimiques comprises).
- **§8.1.1 (comparaison aux références) : écartée par l'utilisateur** le 2 janvier
  (soir) — les scripts Python seront supprimés à la fin (phase 4), inutile de
  construire un outil de comparaison entre les deux versions. Les tests golden
  existants restent, eux, tant que les références Python font foi.
- **§8.1.7 (édition de paramètres) : reportée** par l'utilisateur le 2 janvier (soir) —
  la direction n'est pas choisie ; les trois options du §8.2 (paramètres dans le
  génératif actuel, génératif allégé sans fidélité WebKit, document à calques en
  raster direct) restent ouvertes.

1. **Finir l'éditeur** (§8.1) — priorité.
2. **Revoir le workflow image** (§8.2) : sortir de SVG/WebP/WebKit pour travailler
   en PNG, et faire évoluer le DSL vers un vrai éditeur d'images. À planifier après
   l'éditeur, avec les arbitrages listés en §8.2 (abandon de la fidélité WebKit et
   des tests golden, génératif ou raster direct).
3. **Phase 4 — suppression Python** : uniquement après confirmation explicite de
   l'utilisateur que la compatibilité mesurée lui convient. Avant suppression :
   vérifier que `regenerer.sh` n'est plus nécessaire (les références Kotlin
   deviendraient alors la référence), et décider du sort de `art/rendu.swift`.
4. **Bascule du jeu** (hors scope actuel, à planifier avec l'utilisateur) :
   remplacer les assets commités par la sortie Kotlin, en prévenant du décalage
   d'un cheveu vs les assets actuels (voir §4).

## 8. Propositions pour la suite (notées le 2 janvier 2027, à trancher avec l'utilisateur)

### 8.1 Étoffer l'éditeur pour lui trouver une utilité

**Chantier prioritaire** (décidé le 2 janvier 2027, voir §7).

La visionneuse de la phase 3 montre et exporte. Pour en faire un outil de travail
quotidien, par ordre d'utilité proposée :

1. **Comparaison aux références** : côte à côte ou en surimpression du rendu Kotlin et de
   la référence Python, avec la carte des écarts (la métrique `Écarts` des tests golden).
   Cœur de la mission de compatibilité : voir *où* ça diffère, pas seulement *que* ça diffère.
   **Écartée le 2 janvier (soir) par l'utilisateur** : Python sera supprimé (phase 4).
2. **Calques et compositing du jeu** : afficher/masquer chaque calque du Valet et de la
   Dame, et prévisualiser le compositing exact du jeu (offsets de calques.txt, contrat de
   `shared/src/families/Puppet.kt`) — voir ce que le joueur verra.
   **Faite le 2 janvier (soir)**, commit `40431bf` (voir `Marionnette.kt`, §2).
3. **Aperçu animé** : yeux qui clignent (`fermes`), bouche qui parle (`parle`), passage
   d'une humeur à l'autre — les animations que le jeu joue réellement.
   **Faite le 2 janvier (soir)** (bascules et boutons d'humeur, pas d'animation
   temporelle), commit `3854a0a`.
4. **Zoom et déplacement** dans l'aperçu, pour inspecter les contours au pixel près.
   **Fait le 2 janvier (soir)**, commit `54ce274` (molette, glisser, double-clic).
5. **Export par lot** : toutes les scènes en une passe, ou directement vers les assets du
   jeu (`shared/composeResources/files/`) avec avertissement.
   **Fait le 2 janvier (soir)**, commit `4ad5ff2` (reproduit les exports du CLI, avec
   confirmation si la cible est `composeResources`).
6. **Vignettes « collection » 3×** (996 x 1356 q88), absentes du catalogue aujourd'hui.
   **Faites le 2 janvier (soir)**, commit `b5e4ddb` (section Collection, 25 scènes).
7. **Édition de paramètres** : couleurs, positions, échelles modifiables avec rendu live
   et ré-export. Dépend du schéma de paramètres décrit en 8.2 — c'est le chantier qui
   transforme la visionneuse en éditeur. **Reportée le 2 janvier (soir)** par
   l'utilisateur, direction non choisie (voir §8.2).

### 8.2 Sortir du workflow SVG/WebP/WebKit : travailler en PNG

Proposition de rompre avec la chaîne actuelle (Python → SVG → WebKit → WebP) pour
travailler comme avec un éditeur d'images classique. Points à trancher, avec leurs
conséquences :

- **Format de travail PNG** (sans perte, relisible par tout outil, diffable) ; l'export
  final pour le jeu peut rester en WebP, que le jeu sait lire. Le JPEG n'a pas de place
  évidente ici : l'art du jeu est en aplats et traits nets, où le JPEG laisse des
  artefacts — le PNG (ou le WebP sans perte) est le bon format de travail.
- **La fidélité à WebKit n'aurait plus de raison d'être.** Tout le travail de calibration
  des phases 1-2 — `Turbulence.kt`, `eclairagePapier()`, les tests golden contre les
  références Python et leurs seuils — deviendrait sans objet. C'est un vrai changement
  de référence : les assets du jeu seraient régénérés et différeraient des actuels bien
  au-delà du « cheveu » actuel. À assumer explicitement ; cela anticipe la phase 4
  (suppression des scripts Python).
- **Le DSL vers un vrai éditeur d'images**, deux directions possibles :
  - *Vectoriel génératif, sémantique allégée* : garder le graphe `Node`/`Group`/`Shape`,
    mais remplacer les répliques WebKit par les filtres Skia natifs (`makeDistantLitDiffuse`
    et autres, rejetés jusqu'ici uniquement pour la fidélité), dégradés en espace
    utilisateur, texte posé par Skia. Simplification majeure de `Render.kt`.
  - *Document à calques* : un modèle de document (calques nommés, chacun arbre de nœuds
    + cache raster, modes de fusion, filtres en chaîne) avec un **schéma de paramètres**
    éditables — ce qui permettrait à l'éditeur de générer ses contrôles tout seul (8.1.7)
    et de sauvegarder/rouvrir un document (PNG + description).
- **Question ouverte** : rester dans le génératif (le code dessine, l'éditeur règle des
  paramètres), ou aller vers l'édition raster directe (peindre dans les calques, comme
  Aseprite ou Photoshop) ? Deux métiers, deux DSL ; le premier prolonge l'existant,
  le second repart presque de zéro.
