package solitaire.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.Density
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertTrue
import org.jetbrains.skia.Bitmap
import solitaire.app.families.MIN_HEIGHT
import solitaire.app.families.MIN_WIDTH
import solitaire.app.families.rememberLadyMotion
import solitaire.app.families.rememberValetMotion
import solitaire.app.journey.Garden
import solitaire.app.journey.Pen
import solitaire.app.journey.Show
import solitaire.app.journey.stage
import solitaire.engine.families.Act
import solitaire.engine.families.Place

/** Derrière le rideau et au repos, la scène vient d'images gardées d'une fois sur l'autre : elle doit rester celle qu'on dessinerait. */
class CurtainTest {
    init {
        // Compose ne prépare de quoi dessiner qu'à sa première fenêtre, et les décors en ont besoin dès leur création.
        ImageComposeScene(1, 1).close()
    }

    private fun pixels(
        margin: Offset,
        density: Float,
        draw: (Pen) -> Unit,
    ): ByteArray {
        val width = ((MIN_WIDTH + 2 * margin.x) * density).toInt()
        val height = ((MIN_HEIGHT + 2 * margin.y) * density).toInt()
        val window = ImageComposeScene(width, height, Density(density)) { Canvas(Modifier.fillMaxSize()) { stage(margin, draw) } }
        return Bitmap.makeFromImage(window.render(0)).readPixels()!!.also { window.close() }
    }

    /** Les écarts de couleur entre la scène gardée et la scène dessinée. */
    private fun gaps(
        show: Show,
        margin: Offset,
        density: Float,
    ): List<Int> {
        show.curtain = .5f
        val still = pixels(margin, density) { Garden.draw(it, show, window = Rect(-margin.x, -margin.y, MIN_WIDTH + margin.x, MIN_HEIGHT + margin.y)) }
        val live = pixels(margin, density) { Garden.draw(it, show) }
        return still.indices.map { abs((still[it].toInt() and 255) - (live[it].toInt() and 255)) }
    }

    private fun gap(
        show: Show,
        margin: Offset,
        density: Float = 1.5f,
    ): Int = gaps(show, margin, density).max()

    @Test
    fun `la scène gardée est celle qu'on dessinerait`() {
        // L'écran de l'ordinateur, un téléphone couché, une tablette.
        for (margin in listOf(Offset.Zero, Offset(230f, 0f), Offset(0f, 75f))) {
            for (act in Act.entries) {
                val gap = gap(Show().apply { this.act = act }, margin)
                assertTrue(gap <= 2, "$act, marges $margin : écart de $gap")
            }
        }
    }

    @Test
    fun `au repos, le décor et la lumière gardés donnent la même image`() {
        val margin = Offset(230f, 0f)
        val scenes =
            listOf<Show.() -> Unit>(
                {
                    path = listOf(Place.FrontLeft)
                    open = 1f
                },
                {
                    path = listOf(Place.FrontLeft, Place.Middle, Place.BackRight)
                    open = 1f
                    focus = Place.Throne
                },
                {
                    act = Act.Salons
                    veil = .5f
                },
            )
        for ((i, scene) in scenes.withIndex()) {
            fun image(window: Rect?): ByteArray {
                val show = Show().apply(scene)
                var frame by mutableIntStateOf(0)
                val scene =
                    ImageComposeScene(((MIN_WIDTH + 2 * margin.x) * 1.5f).toInt(), (MIN_HEIGHT * 1.5f).toInt(), Density(1.5f)) {
                        val valet = rememberValetMotion(show.mood, talking = false)
                        val lady = rememberLadyMotion(show.mood, talking = false)
                        Canvas(Modifier.fillMaxSize()) {
                            frame
                            stage(margin) { Garden.draw(it, show, valet, lady = lady, window = window) }
                        }
                    }
                // La première image se dessine en direct ; la suivante, au repos, avec ce qui est gardé.
                scene.render(0)
                frame++
                return Bitmap.makeFromImage(scene.render(0)).readPixels()!!.also { scene.close() }
            }
            val live = image(null)
            val kept = image(Rect(-margin.x, 0f, MIN_WIDTH + margin.x, MIN_HEIGHT))
            val gap = live.indices.maxOf { abs((live[it].toInt() and 255) - (kept[it].toInt() and 255)) }
            assertTrue(gap <= 3, "scène $i : écart de $gap")
        }
    }

    @Test
    fun `une tablette la reçoit aussi nette, en deux bandes`() {
        // Couper en bandes change à peine quelques bords.
        val gaps = gaps(Show(), Offset(0f, 75f), density = 2.2f)
        val share = gaps.count { it > 2 } / gaps.size.toFloat()
        assertTrue(share < .001f, "${share * 100} % d'écarts")
    }

    @Test
    fun `elle reste nette à l'échelle d'un iPhone`() {
        val scale = 1206 / MIN_HEIGHT
        val gap = gap(Show(), Offset((2622 / scale - MIN_WIDTH) / 2, 0f), scale)
        assertTrue(gap <= 2, "écart de $gap")
    }

    @Test
    fun `elle suit ce qui change`() {
        val show = Show()
        val changes = listOf<Show.() -> Unit>({ path = listOf(Place.FrontLeft) }, { open = 1f }, { candles = 1 }, { dive = .3f }, { veil = 1f }, { blackout = .5f }, { act = Act.Salons })
        for ((i, change) in changes.withIndex()) {
            show.change()
            val gap = gap(show, Offset.Zero)
            assertTrue(gap <= 2, "changement $i : écart de $gap")
        }
    }
}
