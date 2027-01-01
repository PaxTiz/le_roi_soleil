package solitaire.app.journey

import androidx.compose.ui.graphics.ImageBitmap
import solitaire.app.Memo
import solitaire.app.artwork

/** Les personnages de la carte, dessinés par art/exporter.sh. Une image fait 240 × 270 unités, les pieds à 250. */
internal object Cast {
    private val cache = Memo<String, ImageBitmap>()

    fun warmUp() {
        front
        back
    }

    val front get() = image("face")

    /** De dos, du pied gauche levé au pied droit levé. */
    val back get() = List(5) { image("pas-$it") }

    private fun image(name: String) =
        cache.get(name) {
            // Décodée tout de suite, et non au premier affichage.
            artwork("/journey/$name.webp")
        }
}
