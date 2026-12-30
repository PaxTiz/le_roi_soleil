package solitaire.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import org.jetbrains.skia.Bitmap
import solitaire.app.families.MIN_HEIGHT
import solitaire.app.families.MIN_WIDTH
import solitaire.app.journey.Garden
import solitaire.app.journey.Show
import solitaire.app.journey.stage
import solitaire.engine.families.Place
import kotlin.test.Test
import kotlin.test.assertTrue

/** La trappe du Valet : le villageois reste entier tant qu'il ne tombe pas. */
class TrapTest {
    init {
        // Compose ne prépare de quoi dessiner qu'à sa première fenêtre, et les décors en ont besoin dès leur création.
        ImageComposeScene(1, 1).close()
    }

    private val show = Show().apply { path = listOf(Place.FrontRight, Place.MiddleRight) }

    private fun picture(fall: Float): Bitmap {
        show.fall = fall
        val window = ImageComposeScene(MIN_WIDTH.toInt(), MIN_HEIGHT.toInt()) { Canvas(Modifier.fillMaxSize()) { stage(Offset.Zero) { Garden.draw(it, show) } } }
        return Bitmap.makeFromImage(window.render(0)).also { window.close() }
    }

    @Test
    fun `le trou ne lui coupe ni le chapeau ni les bras`() {
        val gone = picture(.99f)
        val foot = Garden.onScreen(show, Garden.standAt(Place.MiddleRight))
        for (fall in listOf(.02f, .3f, .6f)) {
            val there = picture(fall)
            // Sa largeur : les colonnes qui changent quand il n'est plus là, au-dessus du trou.
            val columns = (0 until there.width).filter { x -> (0 until foot.y.toInt() - 25).any { y -> there.getColor(x, y) != gone.getColor(x, y) } }
            assertTrue(columns.size > 65, "à $fall, il ne fait que ${columns.size} pixels de large")
        }
    }
}
