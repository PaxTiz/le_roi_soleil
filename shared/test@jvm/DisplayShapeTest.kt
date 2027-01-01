package solitaire.app

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.unit.Density
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.writeBytes
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertTrue
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.Color
import org.jetbrains.skia.EncodedImageFormat
import solitaire.app.kit.Bleed
import solitaire.app.ui.App
import solitaire.engine.families.Journey
import solitaire.engine.families.Place
import solitaire.engine.families.Stop

private val shots = System.getenv("SOLITAIRE_SHOTS")?.let(Path::of)?.resolve("ecrans")

/**
 * Ce qui doit rester visible d'une carte qui dépasse du bas de l'écran, en points : la main de la bataille en montre
 * 35 sur un iPhone SE, qui n'a pas de barre d'accueil.
 */
private const val PEEK = 32f

/** Deux pixels par point : assez pour des captures lisibles, assez peu pour aller vite. */
private const val PIXELS = 2f

/**
 * Un écran couché, en points : sa taille, sa zone sûre telle que la plateforme la donne, ses encoches et le rayon de
 * ses coins. Les tailles sont celles des appareils.
 */
private class Device(
    val name: String,
    val width: Float,
    val height: Float,
    val safe: Rect = Rect.Zero,
    val cutouts: List<Rect> = emptyList(),
    val corner: Float = 0f,
) {
    val shape get() = DisplayShape(cutouts.map { Rect(it.left * PIXELS, it.top * PIXELS, it.right * PIXELS, it.bottom * PIXELS) }, corner * PIXELS)

    override fun toString() = name
}

/** L'îlot de l'iPhone 17 Pro, couché, de 37 × 126 points, à 11 points du bord. */
private fun island(left: Boolean) = Rect(if (left) 11f else 874f - 48f, 138f, if (left) 48f else 874f - 11f, 264f)

private val DEVICES =
    listOf(
        Device("iphone-ilot-gauche", 874f, 402f, Rect(62f, 0f, 62f, 21f), listOf(island(left = true)), 62f),
        Device("iphone-ilot-droite", 874f, 402f, Rect(62f, 0f, 62f, 21f), listOf(island(left = false)), 62f),
        Device("iphone-encoche", 844f, 390f, Rect(47f, 0f, 47f, 21f), listOf(Rect(0f, 90f, 32f, 300f)), 47f),
        Device("iphone-se", 667f, 375f),
        Device("ipad", 1376f, 1032f, Rect(0f, 0f, 0f, 20f), corner = 20f),
        // Un trou au milieu du bord, comme sur un Pixel ; un autre près d'un coin, comme sur bien des Samsung.
        Device("android-trou-central", 923f, 411f, Rect(54f, 0f, 0f, 0f), listOf(Rect(14f, 191f, 40f, 220f)), 44f),
        Device("android-trou-en-coin", 915f, 412f, Rect(48f, 0f, 0f, 0f), listOf(Rect(10f, 18f, 36f, 44f)), 30f),
        Device("android-tablette", 1280f, 800f),
    )

/**
 * Le jeu sur des écrans de toutes les formes, rendu hors écran : à chaque étape, aucun bord vide, et rien de ce qui se
 * touche sous une encoche, dans un coin arrondi ou sous la barre d'accueil.
 */
class DisplayShapeTest {
    @Test
    fun `every screen keeps its controls clear of notches, rounded corners and the home bar`() {
        val problems = DEVICES.flatMap { device -> Play(device).use { it.tour() } }
        assertTrue(problems.isEmpty(), problems.joinToString("\n"))
    }

    private class Play(
        val device: Device,
    ) : AutoCloseable {
        private val folder = Files.createTempDirectory("ecran")
        val app = GameController(SaveStore(PropertiesFile(folder.resolve("save.properties"))), Sound(available = false))
        private val width = (device.width * PIXELS).roundToInt()
        private val height = (device.height * PIXELS).roundToInt()
        private val insets = device.safe.let { WindowInsets((it.left * PIXELS).roundToInt(), (it.top * PIXELS).roundToInt(), (it.right * PIXELS).roundToInt(), (it.bottom * PIXELS).roundToInt()) }
        private val scene = OffScreen(width, height, Density(PIXELS)) { App(app, insets, device.shape) }
        private val bleed =
            device.safe.let {
                Bleed.of(width.toFloat(), height.toFloat(), device.shape, PIXELS, it.left * PIXELS, it.top * PIXELS, it.right * PIXELS, it.bottom * PIXELS)
            }
        private val problems = mutableListOf<String>()

        fun wait(seconds: Float) = scene.wait(seconds)

        fun choose(label: String) {
            app.selectMenu(app.menu.indexOfFirst { it.label.startsWith(label) }.also { check(it >= 0) { "$label absent de ${app.menu.map { m -> m.label }}" } })
            app.activateMenu()
            wait(.05f)
        }

        fun tour(): List<String> {
            wait(1.5f)
            check("menu")
            choose("Le classique")
            check("menu ouvert")
            choose("Pioche 1")
            wait(1f)
            check("classique")
            app.openMenu()
            wait(1f)
            choose("L'aventure")
            app.journey.start((1L..99L).first { Journey(it).stop(Place.FrontLeft) == Stop.Table })
            var guard = 0
            while (app.journey.cue != null || app.journey.show.curtain > 0f) {
                check(guard++ < 400)
                wait(.1f)
            }
            wait(2.5f)
            check("jardins")
            app.journey.choose(Place.FrontLeft)
            while (app.journey.cue != null) {
                check(guard++ < 900)
                wait(.1f)
            }
            wait(1f)
            check("table et règles")
            val table = app.journey.table
            if (table.rulesOpen) table.closeRules()
            wait(.5f)
            check("table")
            while (table.state.battle == null && !table.state.over && guard++ < 1200) table.draw()
            if (table.state.battle != null) {
                wait(1f)
                check("bataille")
            }
            return problems
        }

        private fun check(step: String) {
            val image = scene.picture()
            shots?.let { folder ->
                folder.createDirectories()
                folder.resolve("${device.name}-${step.replace(' ', '-')}.png").writeBytes(image.encodeToData(EncodedImageFormat.PNG)!!.bytes)
            }
            val bitmap = Bitmap.makeFromImage(image)
            val edges = (0 until height step 9).flatMap { listOf(0 to it, width - 1 to it) } + (0 until width step 9).flatMap { listOf(it to 0, it to height - 1) }
            edges.firstOrNull { (x, y) -> Color.getA(bitmap.getColor(x, y)) < 255 }?.let { problems += "$device, $step : bord vide en $it" }
            val play = Rect(bleed.left, bleed.top, width - bleed.right, height - bleed.floor)
            for ((label, whole) in controls()) {
                val bounds = whole.intersect(Rect(0f, 0f, width.toFloat(), height.toFloat()))
                val where =
                    when {
                        bounds.left < play.left - 1 || bounds.right > play.right + 1 || bounds.top < play.top - 1 -> "hors du jeu"

                        // Une carte peut dépasser du bas de l'écran, comme la main de la bataille, si on peut encore la toucher.
                        bounds.bottom > play.bottom + 1 && (whole.bottom < height || play.bottom - bounds.top < PEEK * PIXELS) -> "sous la barre d'accueil"

                        device.shape.cutouts.any { it.overlaps(bounds) } -> "sous une encoche"

                        !insideCorners(bounds) -> "dans un coin arrondi"

                        else -> null
                    }
                if (where != null) problems += "$device, $step : « $label » $where ($bounds)"
            }
        }

        /** Ce qui se clique, hors des voiles qui couvrent tout l'écran pour fermer un panneau. */
        private fun controls(): List<Pair<String, Rect>> {
            val nodes = scene.semanticsOwners.flatMap { owner -> owner.rootSemanticsNode.let { listOf(it) + it.descendants() } }
            return nodes
                .filter { it.config.getOrNull(SemanticsActions.OnClick) != null }
                .map { it.label() to it.boundsInRoot }
                .filter { (_, it) -> it.width < width * .9f || it.height < height * .9f }
        }

        private fun SemanticsNode.descendants(): List<SemanticsNode> = children.flatMap { listOf(it) + it.descendants() }

        private fun SemanticsNode.label(): String =
            (listOf(this) + descendants()).firstNotNullOfOrNull { node -> node.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.Text)?.joinToString() }
                ?: "sans nom"

        /** Les quatre coins du rectangle sont dans l'écran, coins arrondis compris. */
        private fun insideCorners(bounds: Rect): Boolean {
            val radius = device.corner * PIXELS
            if (radius == 0f) return true
            return listOf(bounds.topLeft, bounds.topRight, bounds.bottomLeft, bounds.bottomRight).all { point ->
                val cx = point.x.coerceIn(radius, width - radius)
                val cy = point.y.coerceIn(radius, height - radius)
                hypot(point.x - cx, point.y - cy) <= radius
            }
        }

        override fun close() = scene.close()
    }
}
