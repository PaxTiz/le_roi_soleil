package solitaire.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.Density
import org.jetbrains.skia.Bitmap
import solitaire.app.families.MIN_HEIGHT
import solitaire.app.families.MIN_WIDTH
import solitaire.app.journey.FrontStage
import solitaire.app.journey.Garden
import solitaire.app.journey.Show
import solitaire.app.journey.stage
import solitaire.engine.families.Act
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Derrière le rideau fermé, la scène n'est pas dessinée : il faut qu'il la cache vraiment, au pixel près. */
class CurtainTest {
    init {
        // Compose ne prépare de quoi dessiner qu'à sa première fenêtre, et les décors en ont besoin dès leur création.
        ImageComposeScene(1, 1).close()
    }

    private fun pixels(show: Show, margin: Offset, scene: Boolean): ByteArray {
        val width = ((MIN_WIDTH + 2 * margin.x) * 1.5f).toInt()
        val height = ((MIN_HEIGHT + 2 * margin.y) * 1.5f).toInt()
        val window = ImageComposeScene(width, height, Density(1.5f)) {
            Canvas(Modifier.fillMaxSize()) {
                if (scene) stage(margin) { Garden.draw(it, show) }
                stage(margin) { FrontStage.draw(it, show, FrontStage.frame(show), margin.x, margin.y) }
            }
        }
        return Bitmap.makeFromImage(window.render(0)).readPixels()!!.also { window.close() }
    }

    @Test
    fun `le rideau fermé cache toute la scène`() {
        // L'écran de l'ordinateur, un téléphone couché, une tablette.
        for (margin in listOf(Offset.Zero, Offset(230f, 0f), Offset(0f, 75f))) for (act in Act.entries) {
            val show = Show().apply { this.act = act; curtain = 1f }
            assertTrue(FrontStage.hides(show))
            // Pas assertContentEquals : son message contiendrait des millions de pixels.
            assertTrue(pixels(show, margin, scene = true).contentEquals(pixels(show, margin, scene = false)), "$act, marges $margin")
        }
    }

    @Test
    fun `on dessine la scène dès qu'elle peut se voir`() {
        fun hides(change: Show.() -> Unit) = FrontStage.hides(Show().apply { curtain = 1f; change() })
        assertFalse(hides { curtain = .999f })
        assertFalse(hides { dive = .1f })
        assertFalse(hides { close = .1f })
        assertFalse(hides { blackout = 1f })
    }
}
