# La Roi Soleil

Klondike pour ordinateur, en pixel art façon borne d'arcade. Kotlin, Compose (sans Material) et
[Kotlin Toolchain](https://kotlin-toolchain.org/).

```sh
./kotlin run -m desktopApp   # jouer
./kotlin test                # tests du moteur et de l'interface
./packaging/macos.sh         # fabrique release/Solitaire.app
```

Ne pas utiliser `kotlin package -f executable-jar` ni `kotlin run -v release` : avec le Toolchain 0.13,
le jar produit perd une bibliothèque de Compose et plante (détails dans `packaging/macos.sh`).

Le solitaire actuel est la base d'un jeu plus original, décrit dans
[docs/CONCEPTION.md](docs/CONCEPTION.md).

Le menu **Contre le Valet** ouvre le premier prototype : un solitaire de 24 cartes où quatre familles remplacent les
couleurs, interrompu par les batailles d'un Valet tricheur. Les règles s'affichent à la première table (touche `R`).

## Commandes

| Geste | Effet |
|---|---|
| Glisser | Déplacer une carte ou une suite |
| Clic sur une carte | Jouer le meilleur coup pour cette carte |
| Clic sur la pioche, `Espace` | Piocher |
| `Z` ou `Cmd+Z` | Annuler |
| `H` ou `I` | Indice |
| `F` | Finir, quand le bouton apparaît |
| `N` | Nouvelle partie |
| `Échap` | Menu principal (la partie se reprend ensuite) |
| `S` | Couper ou remettre le son |
| `Haut`, `Bas`, `Entrée` | Naviguer dans les menus |

## Organisation

- `engine/` : les règles, en Kotlin pur, sans affichage. États immuables ; chaque coup renvoie le nouvel
  état et la liste de ce qui s'est passé, avec les points de chaque événement.
- `desktopApp/src/art/` : palette et sprites, dessinés en texte dans le code.
- `desktopApp/src/board/` : placement et animation des cartes, souris, lumière de la table (`Backdrop.kt`).
- `desktopApp/src/ui/` : boutons, panneau, fenêtres.
- `desktopApp/src/GameController.kt` : relie le tout.
- `engine/src/families/`, `desktopApp/src/families/` : la table contre le Valet, indépendante du solitaire classique.
- `art/exporter.sh` : redessine les images de cette table (macOS, ImageMagick).

## Ajouter une mécanique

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

La sauvegarde rejoue les coups depuis la donne : si les règles changent au point de rendre un ancien coup
illégal, la partie en cours est remplacée par une nouvelle.

## Lisibilité

Le jeu doit rester jouable avec une vue floue ou fatiguée : textes en Lexend (jamais en pixels), index de
cartes épais, et une couleur par figure (roi doré, dame violette, valet vert). Pour vérifier un changement,
flouter une capture : `SOLITAIRE_SHOTS=/chemin/captures ./kotlin test -m desktopApp` les enregistre.

Police : Lexend, licence OFL (`desktopApp/resources/fonts/OFL.txt`).
