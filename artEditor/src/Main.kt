package solitaire.arteditor

import java.nio.file.Files
import java.nio.file.Path

// Le générateur de sprites, en ligne de commande. L'éditeur graphique viendra dans ce même module.
//   ./kotlin run -m artEditor -- valet <dossier de sortie>
// Les chemins sont relatifs au dossier de travail (la racine du projet, par défaut).

private const val FONTE = "shared/composeResources/files/fonts/Lexend.ttf"

fun main(args: Array<String>) {
    when (args.getOrNull(0)) {
        "valet" -> {
            exportValet(Path.of(args.getOrNull(1) ?: "build/valet"))
        }

        else -> {
            System.err.println("usage : valet <dossier de sortie>")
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
