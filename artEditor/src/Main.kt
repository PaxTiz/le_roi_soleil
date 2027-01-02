package solitaire.arteditor

import java.nio.file.Files
import java.nio.file.Path

// Le générateur de sprites, en ligne de commande, et l'éditeur graphique (Edit.kt).
//   ./kotlin run -m artEditor -- valet <dossier de sortie>
//   ./kotlin run -m artEditor -- dame <dossier de sortie>
//   ./kotlin run -m artEditor -- cartes <dossier families> <dossier collection>
//   ./kotlin run -m artEditor -- journey <dossier de sortie>
//   ./kotlin run -m artEditor -- menu <dossier de sortie> <face.webp du journey>
//   ./kotlin run -m artEditor -- editeur
// Les chemins sont relatifs au dossier de travail (la racine du projet, par défaut).

const val FONTE = "shared/composeResources/files/fonts/Lexend.ttf"

fun main(args: Array<String>) {
    when (args.getOrNull(0)) {
        "valet" -> {
            exportValet(Path.of(args.getOrNull(1) ?: "build/valet"))
        }

        "dame" -> {
            exportDame(Path.of(args.getOrNull(1) ?: "build/dame"))
        }

        "cartes" -> {
            exportCartes(
                Path.of(args.getOrNull(1) ?: "build/families"),
                Path.of(args.getOrNull(2) ?: "build/collection"),
            )
        }

        "journey" -> {
            exportJourney(Path.of(args.getOrNull(1) ?: "build/journey"))
        }

        "menu" -> {
            exportMenu(
                Path.of(args.getOrNull(1) ?: "build/menu"),
                Path.of(args.getOrNull(2) ?: "build/journey/face.webp"),
            )
        }

        "editeur" -> {
            lancerEditeur()
        }

        else -> {
            System.err.println("usage : valet|dame|cartes|journey|menu|editeur <dossier de sortie> ...")
            System.exit(2)
        }
    }
}

/**
 * Rend les calques du Valet comme art/images.py + art/exporter.sh : chaque calque dans sa case
 * de 460 x 560 (rendue à 2x, puis recadrée à 920 x 1120), recadré au plus juste, en WebP,
 * avec calques.txt qui donne la place de chaque calque dans le cadre de 920 x 1120.
 */
fun exportValet(out: Path) {
    val render = Render(FONTE)
    Files.createDirectories(out)
    val liste = listeCalques()
    val offsets = StringBuilder()
    for ((name, calque) in liste) {
        // Le <g transform="translate(234,217) scale(1.12)" filter="url(#calque)"> de images.py.
        val image =
            render.render(
                Group(calque, tx = 234f, ty = 217f, sx = 1.12f, sy = 1.12f, effect = Effect.WobbleCalque),
                920,
                1120,
                scale = 2f,
            )
        val t = trim(image)
        writeWebp(t.image, out.resolve("$name.webp"))
        offsets.append("$name ${"%+d %+d".format(t.x, t.y)}\n")
    }
    out.resolve("calques.txt").toFile().writeText(offsets.toString())
    println("${liste.size} calques écrits dans $out")
}

/** Pareil pour la Dame : sa Fontange monte plus haut, le cadre est translate(234,262) scale(1.06). */
fun exportDame(out: Path) {
    val render = Render(FONTE)
    Files.createDirectories(out)
    // La liste de images.py : les communs d'abord, puis pour chaque humeur ceux qui changent.
    val liste =
        buildList {
            for (n in Dame.COMMUNS) add(n to Dame.commun(n))
            for (h in listOf("malin", "furieux", "hilare")) {
                for ((n, calque) in Dame.calques(h)) {
                    if (n !in Dame.COMMUNS) add("$h-$n" to calque)
                }
            }
        }
    val offsets = StringBuilder()
    for ((name, calque) in liste) {
        val image =
            render.render(
                Group(calque, tx = 234f, ty = 262f, sx = 1.06f, sy = 1.06f, effect = Effect.WobbleDame),
                920,
                1120,
                scale = 2f,
            )
        val t = trim(image)
        writeWebp(t.image, out.resolve("$name.webp"))
        offsets.append("$name ${"%+d %+d".format(t.x, t.y)}\n")
    }
    out.resolve("calques.txt").toFile().writeText(offsets.toString())
    println("${liste.size} calques écrits dans $out")
}

/**
 * Les 25 cartes de la planche (24 cartes de familles + le dos), comme exporter.sh :
 * la page rendue à 2x (rendu.swift sans argument, sur écran Retina), chaque case de 332 x 452
 * recadrée à 664 x 904 puis réduite à 464 de large pour families/ ; la même page rendue à 3x,
 * cases de 996 x 1356 sans réduction, pour collection/.
 */
fun exportCartes(
    out: Path,
    collection: Path,
) {
    val render = Render(FONTE)
    Files.createDirectories(out)
    Files.createDirectories(collection)
    val page2x = render.render(pageCartes(FAMILLES), 6 * LW * 2, 5 * LH * 2, scale = 2f)
    val page3x = render.render(pageCartes(FAMILLES), 6 * LW * 3, 5 * LH * 3, scale = 3f)
    for (i in 0 until 25) {
        val nom = if (i < 24) "${i / 6}-${i % 6 + 1}" else "dos"
        val case2x = crop(page2x, i % 6 * 664, i / 6 * 904, 664, 904)
        writeWebp(scaleTo(case2x, 464, 632), out.resolve("$nom.webp"), 90)
        val case3x = crop(page3x, i % 6 * 996, i / 6 * 1356, 996, 1356)
        writeWebp(case3x, collection.resolve("$nom.webp"), 88)
    }
    println("25 cartes écrites dans $out et $collection")
}

/** Les six cases du voyage (le villageois de face, puis cinq pas de dos), rendues à 2x. */
fun exportJourney(out: Path) {
    val render = Render(FONTE)
    Files.createDirectories(out)
    val page = render.render(Journey.pagePersonnages(), 6 * Journey.LARG.toInt() * 2, Journey.HAUT.toInt() * 2, scale = 2f)
    val noms = listOf("face", "pas-0", "pas-1", "pas-2", "pas-3", "pas-4")
    for ((i, nom) in noms.withIndex()) {
        writeWebp(crop(page, i * 480, 0, 480, 540), out.resolve("$nom.webp"), 90)
    }
    println("6 cases écrites dans $out")
}

/** Les six cartes du menu, rendues à 2x ; le face.webp du journey y est réencodé comme en Python. */
fun exportMenu(
    out: Path,
    faceWebp: Path,
) {
    val render = Render(FONTE)
    Files.createDirectories(out)
    val face = decode(Files.readAllBytes(faceWebp))
    val page = render.render(Menu.pageMenu(face), 6 * LW * 2, LH * 2, scale = 2f)
    val noms = listOf("aventure", "table", "classique", "collection", "reglages", "quitter")
    for ((i, nom) in noms.withIndex()) {
        writeWebp(crop(page, i * 664, 0, 664, 904), out.resolve("$nom.webp"), 90)
    }
    println("6 cartes écrites dans $out")
}
