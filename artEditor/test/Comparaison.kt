package solitaire.arteditor

import java.nio.file.Files
import java.nio.file.Path
import kotlin.math.abs
import kotlin.math.max
import org.jetbrains.skia.Image

/** Les écarts pixel à pixel de deux images, en cherchant le meilleur alignement à ±1 pixel près. */
internal object Écarts {
    /** Rend (pixels à plus de 32/255, pixels à plus de 128/255, pixels comparés) au meilleur alignement. */
    fun comparaison(
        a: Image,
        b: Image,
    ): Triple<Int, Int, Int> {
        val ba = octets(a)
        val bb = octets(b)
        var meilleur: Triple<Int, Int, Int>? = null
        for (dy in -1..1) {
            for (dx in -1..1) {
                val r = comparerDecale(ba, a.width, a.height, bb, b.width, b.height, dx, dy)
                if (meilleur == null || r.first < meilleur.first) meilleur = r
            }
        }
        return meilleur!!
    }

    /** Compare [a] et [b] décalé de ([dx], [dy]), sur leur région commune, en prémultiplié. */
    private fun comparerDecale(
        ba: ByteArray,
        wa: Int,
        ha: Int,
        bb: ByteArray,
        wb: Int,
        hb: Int,
        dx: Int,
        dy: Int,
    ): Triple<Int, Int, Int> {
        val x0 = maxOf(0, dx)
        val y0 = maxOf(0, dy)
        val x1 = minOf(wa, wb + dx)
        val y1 = minOf(ha, hb + dy)
        var sur32 = 0
        var sur128 = 0
        var total = 0
        for (y in y0 until y1) {
            for (x in x0 until x1) {
                val ka = (y * wa + x) * 4
                val kb = ((y - dy) * wb + (x - dx)) * 4
                val aa = ba[ka + 3].toInt() and 0xff
                val ab = bb[kb + 3].toInt() and 0xff
                total++
                if (aa == 0 && ab == 0) continue // invisible des deux côtés
                // Comparaison prémultipliée : ce que l'œil voit une fois composté, pas le RGB
                // que le WebP lossy laisse dans les pixels transparents.
                var écart = abs(aa - ab)
                for (c in 0 until 3) {
                    val pa = (ba[ka + c].toInt() and 0xff) * aa / 255
                    val pb = (bb[kb + c].toInt() and 0xff) * ab / 255
                    val d = abs(pa - pb)
                    if (d > écart) écart = d
                }
                if (écart > 32) sur32++
                if (écart > 128) sur128++
            }
        }
        return Triple(sur32, sur128, total)
    }

    /** Tous les pixels RGBA de l'image. */
    fun octets(image: Image): ByteArray {
        val bmp = pixels(image)
        return checkNotNull(
            bmp.readPixels(
                org.jetbrains.skia.ImageInfo(image.width, image.height, org.jetbrains.skia.ColorType.RGBA_8888, org.jetbrains.skia.ColorAlphaType.UNPREMUL),
            ),
        )
    }
}

/** La racine du projet, trouvée en remontant depuis le dossier de travail. */
internal fun racineProjet(): Path {
    var dir = Path.of("").toAbsolutePath()
    while (dir != null && !Files.exists(dir.resolve("artEditor/references"))) {
        dir = dir.parent
    }
    check(dir != null) { "racine du projet introuvable depuis ${Path.of("").toAbsolutePath()}" }
    return dir
}
