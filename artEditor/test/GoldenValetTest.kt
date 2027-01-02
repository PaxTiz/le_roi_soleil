package solitaire.arteditor

import java.nio.file.Files
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertTrue
import org.jetbrains.skia.Image

/**
 * Les calques du Valet rendus par Kotlin, comparés aux références de artEditor/references/valet/,
 * régénérées par artEditor/references/regenerer.sh avec la chaîne Python actuelle
 * (art/images.py + art/rendu.swift + ImageMagick). Les assets commités du jeu
 * (shared/composeResources/files/valet/) peuvent différer un peu : ils ont été rendus par un
 * WebKit plus ancien, et le rendu des filtres de WebKit change avec macOS — la chaîne Kotlin,
 * elle, est déterministe.
 *
 * La compatibilité visée n'est pas le pixel exact : les rastériseurs diffèrent (Skia contre
 * CoreGraphics) et la chaîne de filtres de WebKit travaille en linearRGB, donc les contours
 * diffèrent d'un cheveu. On vérifie :
 * - les offsets de calques.txt à [TOLÉRANCE_OFFSET] pixels près — le jeu compose les calques avec eux ;
 * - les tailles à [TOLÉRANCE_TAILLE] pixels près ;
 * - dans la région commune, au plus [TOLÉRANCE_PIXELS_32] % de pixels à plus de 32/255 d'écart,
 *   et au plus [TOLÉRANCE_PIXELS_128] % à plus de 128/255 (les contours durent d'un pixel).
 */
class GoldenValetTest {
    companion object {
        private const val TOLÉRANCE_OFFSET = 2
        private const val TOLÉRANCE_TAILLE = 2
        private const val TOLÉRANCE_PIXELS_32 = 10.0
        private const val TOLÉRANCE_PIXELS_128 = 4.0
    }

    @Test
    fun calquesProchesDesReferences() {
        val racine = racineProjet()
        val refs = racine.resolve("artEditor/references/valet")
        val render = Render(racine.resolve("shared/composeResources/files/fonts/Lexend.ttf").toString())
        val offsetsRef =
            Files.readAllLines(refs.resolve("calques.txt")).associate {
                val parts = it.split(" ")
                parts[0] to (parts[1].toInt() to parts[2].toInt())
            }
        val rapport = StringBuilder()
        for ((nom, calque) in listeCalques()) {
            // Le <g transform="translate(234,217) scale(1.12)" filter="url(#calque)"> de images.py.
            val image =
                render.render(
                    Group(calque, tx = 234f, ty = 217f, sx = 1.12f, sy = 1.12f, effect = Effect.WobbleCalque),
                    920,
                    1120,
                    scale = 2f,
                )
            val t = trim(image)
            val (ox, oy) = offsetsRef.getValue(nom)
            assertTrue(
                abs(t.x - ox) <= TOLÉRANCE_OFFSET && abs(t.y - oy) <= TOLÉRANCE_OFFSET,
                "$nom : offset ${t.x},${t.y} contre $ox,$oy dans les références",
            )
            val ref = decode(Files.readAllBytes(refs.resolve("$nom.webp")))
            assertTrue(
                abs(t.image.width - ref.width) <= TOLÉRANCE_TAILLE && abs(t.image.height - ref.height) <= TOLÉRANCE_TAILLE,
                "$nom : taille ${t.image.width}x${t.image.height} contre ${ref.width}x${ref.height} commise",
            )
            val (sur32, sur128, total) = Écarts.comparaison(t.image, ref)
            val ratio32 = 100.0 * sur32 / total
            val ratio128 = 100.0 * sur128 / total
            rapport.append("$nom : ${"%.2f".format(ratio32)} % > 32, ${"%.3f".format(ratio128)} % > 128\n")
            assertTrue(ratio32 <= TOLÉRANCE_PIXELS_32, "$nom : $ratio32 % de pixels à plus de 32/255 d'écart")
            assertTrue(ratio128 <= TOLÉRANCE_PIXELS_128, "$nom : $ratio128 % de pixels à plus de 128/255 d'écart")
        }
        println("Écarts contre les références :\n$rapport")
    }
}
