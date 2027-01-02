package solitaire.arteditor

import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image

// Le catalogue des scènes que l'éditeur montre (Edit.kt). Chaque scène est rendue avec la
// géométrie de son export (même cadre, même échelle, même recadrage, même qualité WebP) :
// l'aperçu est l'image que le bouton « Exporter » écrira, et les cellules isolées sont
// identiques aux cellules des planches (translations entières en pixels device, PLAN.md §4).

/** Les humeurs du Valet et de la Dame, dans l'ordre de images.py / dame.py. */
private val HUMEURS = listOf("malin", "furieux", "hilare")

/** Le face.webp du journey, réencodé q90 puis relu, comme le fait exportMenu avant de le poser. */
private fun faceJourney(render: Render): Image {
    val image =
        render.render(
            Group(Journey.cases[0], tx = Journey.LARG / 2, ty = Journey.PIED),
            480,
            540,
            scale = 2f,
        )
    return decode(checkNotNull(image.encodeToData(EncodedImageFormat.WEBP, 90)).bytes)
}

/** Les scènes de l'éditeur, dans l'ordre de la liste : Valet, Dame, familles, journey, menu. */
fun scenes(): List<Scene> =
    buildList {
        // Le Valet et la Dame : l'image jointe de chaque humeur, dans le cadre des calques
        // (460 x 560 unités, rendues 920 x 1120). L'ondulation est appliquée au groupe entier
        // ici, calque par calque à l'export : le champ de déplacement est le même, seul le
        // compositing des bords semi-transparents diffère d'un cheveu.
        for (humeur in HUMEURS) {
            add(
                Scene(
                    "Valet",
                    humeur,
                    "valet-$humeur",
                    { Group(valet(humeur), tx = 234f, ty = 217f, sx = 1.12f, sy = 1.12f, effect = Effect.WobbleCalque) },
                    460,
                    560,
                    recadrage = { trim(it).image },
                    marionnette = MARIONNETTE_VALET,
                    humeur = humeur,
                ),
            )
        }
        for (humeur in HUMEURS) {
            add(
                Scene(
                    "Dame",
                    humeur,
                    "dame-$humeur",
                    { Group(Dame.dame(humeur), tx = 234f, ty = 262f, sx = 1.06f, sy = 1.06f, effect = Effect.WobbleDame) },
                    460,
                    560,
                    recadrage = { trim(it).image },
                    marionnette = MARIONNETTE_DAME,
                    humeur = humeur,
                ),
            )
        }
        // Les 25 cartes de la planche, comme exportCartes : la tuile posée à (16, 16) dans sa
        // case de 332 x 452, rendue à 2x (664 x 904), réduite à 464 x 632 pour families/.
        val tuiles = tuilesCartes(FAMILLES)
        val sections = listOf("Perruques", "Chevaliers", "Comédiens", "Marionnettes", "Dos")
        for (i in 0 until 25) {
            val age = i % 6 + 1
            add(
                Scene(
                    sections[i / 6],
                    if (i < 24) FAMILLES[i / 6].cartes[i % 6].titre else "dos",
                    if (i < 24) "${i / 6}-$age" else "dos",
                    { Group(listOf(tuiles[i]), tx = 16f, ty = 16f) },
                    LW,
                    LH,
                    recadrage = { scaleTo(it, 464, 632) },
                ),
            )
        }
        // Les 25 vignettes de la collection, comme exportCartes : la même tuile rendue à 3x
        // (996 x 1356), sans réduction, en WebP q88. La cellule isolée est identique à la
        // cellule de la page 3x (translations entières en pixels device, PLAN.md §4).
        for (i in 0 until 25) {
            val age = i % 6 + 1
            add(
                Scene(
                    "Collection",
                    if (i < 24) FAMILLES[i / 6].cartes[i % 6].titre else "dos",
                    if (i < 24) "${i / 6}-$age" else "dos",
                    { Group(listOf(tuiles[i]), tx = 16f, ty = 16f) },
                    LW,
                    LH,
                    echelle = 3f,
                    qualite = 88,
                ),
            )
        }
        // Les six cases du voyage, comme exportJourney : la case posée à (120, 250) dans son
        // cadre de 240 x 270, rendue à 2x (480 x 540).
        val cases = listOf("face", "pas-0", "pas-1", "pas-2", "pas-3", "pas-4")
        for ((i, nom) in cases.withIndex()) {
            add(
                Scene(
                    "Journey",
                    nom,
                    "journey-$nom",
                    { Group(Journey.cases[i], tx = Journey.LARG / 2, ty = Journey.PIED) },
                    Journey.LARG.toInt(),
                    Journey.HAUT.toInt(),
                ),
            )
        }
        // Les six cartes du menu, comme exportMenu : l'arcane posé à (16, 16) dans sa case de
        // 332 x 452, rendue à 2x (664 x 904). Les entrées sont celles de Menu.pageMenu.
        add(
            Scene(
                "Menu",
                "aventure",
                "menu-aventure",
                { render -> Group(listOf(Menu.arcane("I", Menu.aventure(faceJourney(render)), color("#c8402f"))), tx = 16f, ty = 16f) },
                LW,
                LH,
            ),
        )
        add(
            Scene(
                "Menu",
                "table",
                "menu-table",
                { Group(listOf(Menu.arcane("II", Menu.table(), color("#34508f"))), tx = 16f, ty = 16f) },
                LW,
                LH,
            ),
        )
        add(
            Scene(
                "Menu",
                "classique",
                "menu-classique",
                { Group(listOf(Menu.arcane("III", Menu.classique(), color("#2a5b57"))), tx = 16f, ty = 16f) },
                LW,
                LH,
            ),
        )
        add(
            Scene(
                "Menu",
                "collection",
                "menu-collection",
                { Group(listOf(Menu.arcane("IIII", Menu.collection(), color("#a8743f"))), tx = 16f, ty = 16f) },
                LW,
                LH,
            ),
        )
        add(
            Scene(
                "Menu",
                "reglages",
                "menu-reglages",
                { Group(listOf(Menu.arcane("V", Menu.reglages(), color("#6a58b8"))), tx = 16f, ty = 16f) },
                LW,
                LH,
            ),
        )
        add(
            Scene(
                "Menu",
                "quitter",
                "menu-quitter",
                { Group(listOf(Menu.arcane("VI", Menu.quitter(), color("#4a2c3a"))), tx = 16f, ty = 16f) },
                LW,
                LH,
            ),
        )
    }
