# The Shady Court

Un solitaire pour ordinateur où quatre familles, du bébé à l'ancêtre, affrontent des adversaires tricheurs dans un
décor Louis XIV. Kotlin, Compose (sans Material) et [Kotlin Toolchain](https://kotlin-toolchain.org/).

![Quelques cartes et le Valet](docs/style.webp)

L'application contient deux jeux :

- **Le jeu des familles**, encore un prototype : 24 cartes, le Valet et ses batailles, la Dame et ses 7 familles. Il se
  joue en aventure (carte « L'aventure ») ou à une table seule, contre l'un ou l'autre (« Une table »). L'aventure a deux
  actes, les jardins du Valet puis les salons de la Dame. À chaque partie, la carte et le caprice des boss sont tirés au
  hasard.
- **Le classique**, un Klondike en pixel art : le point de départ du projet, gardé en souvenir.

Les idées, les règles et les décisions sont dans [docs/CONCEPTION.md](docs/CONCEPTION.md), ce qu'il reste à faire dans
[docs/FEUILLE-DE-ROUTE.md](docs/FEUILLE-DE-ROUTE.md), le catalogue des mini-jeux dans
[docs/MINI-JEUX.md](docs/MINI-JEUX.md), ce qu'il faut adapter au téléphone et à la tablette dans
[docs/MOBILE.md](docs/MOBILE.md), et les réglages dans [docs/REGLAGES.md](docs/REGLAGES.md).

```sh
./kotlin run -m desktopApp   # jouer
./kotlin test                # tests du moteur et de l'interface
./lint.sh                   # style Kotlin (ktlint) des fichiers modifiés ; --all pour tout le dépôt
./packaging/macos.sh         # fabrique "release/The Shady Court.app"
./kotlin build -m iosApp -p iosSimulatorArm64   # construit l'app pour le simulateur iOS
./kotlin build -m androidApp # construit l'app Android, dans build/tasks/_androidApp_buildAndroidDebug/
```

Pour jouer sur iPhone ou iPad : ouvrir `iosApp/module.xcodeproj` dans Xcode et lancer (⌘R) sur un simulateur ou un
appareil. L'app demande iOS 17 ou plus récent. Les schémas d'Xcode ne sont pas
dans git : Xcode et IntelliJ les recréent à leur façon.

Pour jouer sur Android : l'app demande Android 10 ou plus récent, et se joue couchée. Le Toolchain télécharge lui-même
ce qui manque au SDK, dans `~/Library/Android/sdk` ; la licence du SDK s'accepte à la main, une fois. Dans un émulateur
démarré ou sur un appareil branché :

```sh
adb install -r build/tasks/_androidApp_buildAndroidDebug/gradle-project-debug.apk
adb shell am start -n local.solitaire/solitaire.android.MainActivity
```

Le geste de retour remonte d'un cran ; au menu, il quitte le jeu.

Ne pas utiliser `kotlin package -f executable-jar` ni `kotlin run -v release` : avec le Toolchain 0.13,
le jar produit perd une bibliothèque de Compose et plante (détails dans `packaging/macos.sh`).

## Commandes

Les touches sont celles d'origine : chacune se change dans les réglages, onglet « Commandes ».

| Geste | Effet |
|---|---|
| Glisser | Déplacer une carte ou une suite |
| Clic sur une carte | Jouer le meilleur coup pour cette carte |
| Clic sur la pioche, `Espace` | Piocher |
| `Z` ou `Cmd+Z` | Annuler |
| `H` | Indice |
| `Échap` | Menu (la partie se reprend ensuite) |
| `S` | Couper ou remettre le son |
| `Flèches`, `Entrée` | Naviguer dans les menus et les réglages |
| `Tab` | Passer à l'onglet suivant |
| `R` | Réglages, pendant une partie |

L'aventure :

| Geste | Effet |
|---|---|
| Clic sur une estrade éclairée | Y aller |
| Survoler une étape lointaine, ou le trône | Savoir ce qui t'y attend |
| `Flèches`, puis `Entrée` ou `Espace` | Choisir une estrade ou une réponse, puis valider |
| Clic pendant une animation | L'accélérer |
| Bouton « Passer » | Sauter une cinématique : le lever de rideau, l'entracte |
| `A`, deux fois | Abandonner la table commencée, contre une bougie |
| `R` | Réglages |

À table, contre le Valet ou la Dame :

| Geste | Effet |
|---|---|
| Survoler une carte | Voir où elle peut aller, et ce que fait sa compétence |
| Clic sur l'éclair d'une carte | Utiliser sa compétence |
| `P` ou clic sur le passe-droit | L'activer, puis glisser une carte où l'on veut |
| `Entrée` ou `Espace` | Piocher, se battre ou continuer |
| Clic sur une carte de la grille | Contre la Dame : lui demander cette carte |
| `R` | Règles et réglages |

Au doigt, garder le doigt posé remplace le survol, sur tous les écrans : l'aide s'affiche, et lever le doigt ne joue rien.

Solitaire classique : `F` pour finir quand le bouton apparaît, `N` pour une nouvelle partie.

La collection (carte « La collection » du menu) :

| Geste | Effet |
|---|---|
| Clic sur un onglet, `Tab`, `1` à `5` | Toutes les cartes, ou une seule famille |
| `Flèches`, puis `Entrée` | Choisir une carte, puis l'ouvrir en grand |
| Glisser la carte ouverte | La tourner dans tous les sens (le dos est derrière) |
| `Maj` + glisser | La faire pivoter à plat |
| Molette, `+` et `-` | Zoomer |
| Au téléphone, deux doigts | Zoomer et faire pivoter |
| Double-clic, `D` | La remettre droite |
| `←` `→` | Carte précédente ou suivante |

## Organisation

`engine/` contient les règles, en Kotlin pur, sans affichage : états immuables, et chaque coup renvoie le nouvel état
avec la liste de ce qui s'est passé. `shared/` contient l'interface, commune à l'ordinateur, à iOS et à Android :
les deux jeux y sont indépendants. Ce qui dépend d'une plateforme y est déclaré `expect` dans `src/` (`Platform.kt`,
`SaveFile.kt`, le son dans `Sound.kt`, le dessin dans `Drawing.kt`) et écrit dans `src@jvm/`, `src@ios/` et
`src@android/`. Le dessin est commun à l'ordinateur et à iOS, où Compose dessine avec Skia : `src@skia/Skia.kt`.
`desktopApp/`, `iosApp/` et `androidApp/` ne font que lancer le jeu, chacun sur sa plateforme.
Les tests, qui jouent dans l'interface rendue hors écran, sont dans `shared/test@jvm/`, ceux des règles dans
`engine/test@jvm/`. `OffScreen.kt` y déroule les images sans les peindre, à une heure que le test avance lui-même : pas de
`Thread.sleep`, et `picture()` ou `save()` pour regarder une image. La suite complète prend une à deux minutes.

Le jeu des familles :

- `engine/src/families/` : règles, bataille, 7 familles, indices et sauvegarde rejouable.
- `shared/src/kit/` : les contrôles communs à tous les écrans : boutons, onglets, choix, réglages, panneaux.
- `shared/src/settings/` : les réglages, les touches du clavier et la page « À propos ».
- `shared/src/families/` : la table, la bataille (`BattleScene.kt`) et les 7 familles (`LadyScene.kt`). Le plateau est dessiné par `TableTop.kt`. Tous les textes sont dans `Words.kt`.
- `engine/src/families/Journey.kt` : les règles de l'aventure, les cartes tirées au hasard et les caprices des boss.
- `shared/src/music/` : la musique. `Orchestra.kt` joue les thèmes en boucle, et les presse pendant les combats, `Tape.kt` lit les fichiers.
- `shared/src/journey/` : la scène en 2,5D, dessinée par le code (`Garden.kt`, `Salons.kt`, `SceneChange.kt`, `FrontStage.kt`), et l'enchaînement des
  transitions (`JourneyController.kt`). Tous les textes sont dans `JourneyWords.kt`.
- `art/` : scripts qui dessinent les cartes, le Valet et la Dame. `./art/exporter.sh` refait toutes les images (macOS, ImageMagick).
  `./art/identite.sh` refait la bannière du titre et l'icône, dans les tailles de chaque plateforme.

Solitaire classique :

- `engine/src/` : règles du Klondike et mécaniques.
- `shared/src/art/` : palette et sprites, dessinés en texte dans le code.
- `shared/src/board/` : placement et animation des cartes, souris, lumière de la table (`Backdrop.kt`).

La collection : `shared/src/collection/`. Ses cartes sont rendues trois fois plus fines que celles de la table
(`shared/composeResources/files/collection/`), pour rester nettes quand on zoome.

En commun : `shared/src/ui/` (le menu en cartes, `MenuScreen.kt`, et l'interface du classique) et `shared/src/GameController.kt`, qui relie le tout.

`SOLITAIRE_SIMULATION=300 ./kotlin test -m engine` simule 300 tables par réglage, contre le Valet et la Dame,
duels et caprices compris, pour juger la difficulté.

## Ajouter une mécanique au solitaire classique

Une mécanique enveloppe des règles existantes et ne redéfinit que ce qu'elle change (voir `Rules.kt`) :

```kotlin
class RedCardsPayDouble(private val base: Rules) : Rules by base {
    override fun points(event: Event, before: GameState): Int {
        val red = event is Event.Moved && event.cards.first().suit.isRed
        return base.points(event, before) * if (red) 2 else 1
    }
}
```

Elle s'active dans `gameFor` (`GameController.kt`) : `Game(Klondike(drawCount).with(::RedCardsPayDouble))`.
Elles s'empilent, et l'interface, les indices et le score suivent. `MechanicsTest` en montre deux.

## Mesurer la fluidité

Un chronomètre d'images (`shared/src/ui/Chrono.kt`) affiche la cadence et écrit dans la console chaque image de plus de
20 ms, avec la scène où elle est tombée. Il s'allume par un argument de lancement, sans rien changer au code :

- Sur ordinateur : `./kotlin run -m desktopApp -- --chrono`.
- Sur iPhone, régler le schéma dans Xcode (Product > Scheme > Edit Scheme > Run) : « Build Configuration » sur Release,
  l'argument `-chrono-direct`, et la variable `MTL_HUD_ENABLED` à `1` pour le cadre d'Apple. `-chrono` mesure le rendu
  habituel, mais ne voit pas les images sautées par le fil de rendu.
- Sur Android : `adb shell am start -n local.solitaire/solitaire.android.MainActivity --ez chrono true`.

Pour comparer deux versions sans rejouer à la main, l'argument `-chrono-tour` (`--tour` sur ordinateur, `--ez tour true`
sur Android), qui allume aussi le chronomètre, joue une tournée toute seule (`shared/src/ui/Tour.kt`). Elle passe par le lever du
rideau de chaque acte, trois tables où l'on s'assoit puis se lève, la marche vers le trône, les deux duels et l'entracte.
Chaque étape s'annonce dans la console par `chrono : tournée`, avant les images lentes qu'elle provoque, et la tournée
dure un peu plus de deux minutes.
Dans Xcode, ajouter `-chrono-tour` aux arguments du schéma. Dans le simulateur, elle se lance aussi sans Xcode :
`xcrun simctl launch --console-pty <simulateur> local.solitaire -chrono-direct -chrono-tour`.

Mesurer en Release : en Debug, tout est bien plus lent.

## Le menu développeur

Pour aller droit à l'endroit à essayer sans refaire une aventure, lancer le jeu avec l'argument du menu développeur :

- Sur ordinateur : `./kotlin run -m desktopApp -- --dev`.
- Sur iPhone : l'argument `-dev` dans le schéma d'Xcode (Product > Scheme > Edit Scheme > Run > Arguments).
- Sur Android : `adb shell am start -n local.solitaire/solitaire.android.MainActivity --ez dev true`.

Un bouton « DEV », en haut de l'écran, ouvre alors un panneau par-dessus le jeu, de n'importe où ; sur ordinateur, F2
fait de même, et Échap le referme.

Il mène au lever du rideau de chaque acte, à une table, à chaque étape, devant le trône et à l'entracte, ou bien au menu,
à une table seule, au classique, à la collection et à l'écran de lancement. Il coupe ce qui se joue, et remplace
l'aventure sauvegardée. Il se combine avec le chronomètre (`--dev --chrono`). Sans l'argument, il ne s'affiche pas,
mais son code est dans l'application.

## Sauvegardes

Le solitaire classique (`save.properties`), la table seule (`valet.properties`) et la table de l'aventure
(`aventure-table.properties`) rejouent les coups depuis la donne. `aventure.properties` garde le chemin parcouru et les
compétences acquises ; la carte et les caprices se retrouvent depuis la graine. Si les règles changent au point de rendre un ancien coup illégal, la partie en cours est abandonnée.

## Lisibilité

Le jeu doit rester jouable avec une vue floue ou fatiguée : textes en Lexend (jamais en pixels), chiffres épais, une
couleur et un symbole par famille (ou par figure au solitaire classique). Pour vérifier un changement, flouter une
capture : `SOLITAIRE_SHOTS=/chemin/captures ./kotlin test -m shared` les enregistre.

Police : Lexend, licence OFL (`shared/composeResources/files/fonts/OFL.txt`).
