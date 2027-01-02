# Plan de migration des scripts d'art Python vers Kotlin

État au 2 janvier 2027 (branche `art-kotlin`, worktree `.vibe/worktrees/art-kotlin`).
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
  `~/.vibe/worktrees`).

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
la visionneuse de l'éditeur).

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
- `Scenes.kt` — **phase 3** : le catalogue des 43 scènes de l'éditeur (`scenes()`),
  chacune avec la géométrie de son export (cadre, échelle, recadrage, qualité WebP).
  Valet/Dame : image jointe par humeur dans le cadre des calques (l'ondulation y est
  appliquée au groupe entier, calque par calque à l'export — même champ de déplacement).
  Cartes, journey, menu : cellule isolée, identique à la cellule de la planche.
- `Edit.kt` — **phase 3** : la visionneuse Compose Desktop (`lancerEditeur()`). Liste des
  scènes par section à gauche, aperçu sur damier au centre, barre d'export en bas
  (dialogue d'enregistrement AWT, WebP à la qualité de la scène). Flèches haut/bas pour
  parcourir les scènes. Pas de Material, comme le jeu. Rendu hors du fil de l'interface.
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
- Résidus = antialiasing Skia vs CoreGraphics sur traits denses : irréductible.

## 3. Commandes utiles (depuis la racine du worktree)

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

1. **Phase 3 — éditeur** : **faite** (visionneuse, périmètre « aperçu + export » décidé avec
   l'utilisateur). `./kotlin run -m artEditor -- editeur` depuis la racine du worktree.
   Vérifiée par un test de fumée temporaire (supprimé après usage) : les 43 scènes rendent,
   et familles/journey/menu comparés aux références Python (`build/compare.py`) donnent un
   décalage (0, 0) et des ratios très en dessous des tolérances golden. Raffinements
   possibles, à demander à l'utilisateur : navigation parmi les calques (afficher/masquer
   chaque calque, comme calques.txt), édition des paramètres (couleurs, positions) avec
   ré-export, vignettes « collection » 3× (996 x 1356 q88), export de toutes les scènes
   en une commande.
2. **Phase 4 — suppression Python** : uniquement après confirmation explicite de
   l'utilisateur que la compatibilité mesurée lui convient. Avant suppression :
   vérifier que `regenerer.sh` n'est plus nécessaire (les références Kotlin
   deviendraient alors la référence), et décider du sort de `art/rendu.swift`.
3. **Bascule du jeu** (hors scope actuel, à planifier avec l'utilisateur) :
   remplacer les assets commités par la sortie Kotlin, en prévenant du décalage
   d'un cheveu vs les assets actuels (voir §4).
