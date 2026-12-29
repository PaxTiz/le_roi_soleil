package solitaire.app.journey

import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.Image
import solitaire.app.families.Mood
import java.util.concurrent.ConcurrentHashMap

/** Les personnages de la carte, dessinés par art/exporter.sh. Une image fait 240 × 270 unités, les pieds à 250. */
internal object Cast {
    private val cache = ConcurrentHashMap<String, Image>()

    fun warmUp() {
        front
        back
        Mood.entries.forEach(::valet)
    }
    val front get() = image("face")

    /** De dos, du pied gauche levé au pied droit levé. */
    val back get() = List(5) { image("pas-$it") }
    fun valet(mood: Mood) = image("valet-${mood.file}")

    private fun image(name: String) = cache.computeIfAbsent(name) {
        // Décodée tout de suite, et non au premier affichage.
        Image.makeFromBitmap(Bitmap.makeFromImage(Image.makeFromEncoded(Cast::class.java.getResourceAsStream("/journey/$name.webp")!!.readBytes())).apply { setImmutable() })
    }
}
