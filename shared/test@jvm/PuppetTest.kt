package solitaire.app

import androidx.compose.ui.unit.Density
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.test.Test
import kotlin.test.assertTrue
import solitaire.app.families.LadyDemo
import solitaire.app.families.LadyLayers
import solitaire.app.families.PuppetLayers
import solitaire.app.families.ValetDemo
import solitaire.app.families.ValetLayers

class PuppetTest {
    @Test
    fun `chaque calque du Valet est livré et trouve sa place dans le cadre`() {
        for (mood in listOf("malin", "furieux", "hilare")) {
            for (part in listOf("visage", "yeux", "paupieres", "nez", "bouche", "parle")) {
                val name = "$mood-$part"
                assertTrue(ValetLayers.has(name), name)
                val at = ValetLayers.at(name)
                val image = ValetLayers.image(name)
                assertTrue(at.x >= 0 && at.y >= 0 && at.x + image.width <= PuppetLayers.WIDTH && at.y + image.height <= PuppetLayers.HEIGHT, name)
            }
        }
    }

    @Test
    fun `chaque calque de la Dame est livré et trouve sa place dans le cadre`() {
        val parts =
            listOf("corps", "cheveux", "coiffe", "main", "eventail") + (0..4).map { "carte-$it" } +
                listOf("malin", "furieux", "hilare").flatMap { mood -> listOf("visage", "yeux", "paupieres", "cils", "nez", "bouche", "parle").map { "$mood-$it" } }
        for (name in parts) {
            assertTrue(LadyLayers.has(name), name)
            val at = LadyLayers.at(name)
            val image = LadyLayers.image(name)
            assertTrue(at.x >= 0 && at.y >= 0 && at.x + image.width <= PuppetLayers.WIDTH && at.y + image.height <= PuppetLayers.HEIGHT, name)
        }
    }

    /** SOLITAIRE_SHOTS=dossier : une image toutes les 40 ms de la démo des mimiques de la Dame. */
    @Test
    fun `les mimiques de la Dame se jouent jusqu'au bout`() {
        val folder = System.getenv("SOLITAIRE_SHOTS")?.let { Path.of(it).resolve("dame-film") }?.also { it.createDirectories() }
        val scene = OffScreen(460, 560, Density(2f)) { LadyDemo(230f, 280f) }
        for (frame in 0 until 400) {
            folder?.let { scene.save(it.resolve("%03d.png".format(frame))) }
            scene.pass(40_000_000)
        }
        scene.close()
    }

    /** SOLITAIRE_SHOTS=dossier : une image toutes les 40 ms de la démo des mimiques. */
    @Test
    fun `les mimiques se jouent jusqu'au bout`() {
        val folder = System.getenv("SOLITAIRE_SHOTS")?.let { Path.of(it).resolve("valet") }?.also { it.createDirectories() }
        val scene = OffScreen(460, 560, Density(2f)) { ValetDemo(230f, 280f) }
        for (frame in 0 until 400) {
            folder?.let { scene.save(it.resolve("%03d.png".format(frame))) }
            scene.pass(40_000_000)
        }
        scene.close()
    }
}
