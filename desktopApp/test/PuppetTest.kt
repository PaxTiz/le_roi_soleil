package solitaire.app

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.Density
import org.jetbrains.skia.EncodedImageFormat
import solitaire.app.families.LadyDemo
import solitaire.app.families.LadyLayers
import solitaire.app.families.ValetDemo
import solitaire.app.families.ValetLayers
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.writeBytes
import kotlin.test.Test
import kotlin.test.assertTrue

class PuppetTest {
    @Test
    fun `chaque calque du Valet est livré et trouve sa place dans le cadre`() {
        for (mood in listOf("malin", "furieux", "hilare")) for (part in listOf("visage", "yeux", "paupieres", "nez", "bouche", "parle")) {
            val name = "$mood-$part"
            assertTrue(ValetLayers.has(name), name)
            val at = ValetLayers.at(name)
            val image = ValetLayers.image(name)
            assertTrue(at.x >= 0 && at.y >= 0 && at.x + image.width <= ValetLayers.WIDTH && at.y + image.height <= ValetLayers.HEIGHT, name)
        }
    }

    @Test
    fun `chaque calque de la Dame est livré et trouve sa place dans le cadre`() {
        val parts = listOf("corps", "cheveux", "coiffe", "main", "eventail") + (0..4).map { "carte-$it" } +
            listOf("malin", "furieux", "hilare").flatMap { mood -> listOf("visage", "yeux", "paupieres", "cils", "nez", "bouche", "parle").map { "$mood-$it" } }
        for (name in parts) {
            assertTrue(LadyLayers.has(name), name)
            val at = LadyLayers.at(name)
            val image = LadyLayers.image(name)
            assertTrue(at.x >= 0 && at.y >= 0 && at.x + image.width <= LadyLayers.WIDTH && at.y + image.height <= LadyLayers.HEIGHT, name)
        }
    }

    /** SOLITAIRE_SHOTS=dossier : une image toutes les 40 ms de la démo des mimiques de la Dame. */
    @Test
    fun `les mimiques de la Dame se jouent jusqu'au bout`() {
        val folder = System.getenv("SOLITAIRE_SHOTS")?.let { Path.of(it).resolve("dame-film") }?.also { it.createDirectories() }
        val scene = ImageComposeScene(460, 560, Density(2f)) { LadyDemo(230f, 280f) }
        var time = 0L
        for (frame in 0 until 400) {
            val image = scene.render(time)
            folder?.resolve("%03d.png".format(frame))?.writeBytes(image.encodeToData(EncodedImageFormat.PNG)!!.bytes)
            time += 40_000_000
        }
        scene.close()
    }

    /** SOLITAIRE_SHOTS=dossier : une image toutes les 40 ms de la démo des mimiques. */
    @Test
    fun `les mimiques se jouent jusqu'au bout`() {
        val folder = System.getenv("SOLITAIRE_SHOTS")?.let { Path.of(it).resolve("valet") }?.also { it.createDirectories() }
        val scene = ImageComposeScene(460, 560, Density(2f)) { ValetDemo(230f, 280f) }
        var time = 0L
        for (frame in 0 until 400) {
            val image = scene.render(time)
            folder?.resolve("%03d.png".format(frame))?.writeBytes(image.encodeToData(EncodedImageFormat.PNG)!!.bytes)
            time += 40_000_000
        }
        scene.close()
    }
}
