package solitaire.app

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.unit.Density
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.test.Test
import kotlin.test.assertEquals
import solitaire.app.ui.App
import solitaire.app.ui.INTRO_LENGTH

/** L'écran de lancement, rendu hors écran. SOLITAIRE_SHOTS=dossier enregistre des captures. */
class IntroTest {
    private val shots = System.getenv("SOLITAIRE_SHOTS")?.let(Path::of)

    private inner class Launch : AutoCloseable {
        val app = GameController(SaveStore(PropertiesFile(Files.createTempDirectory("solitaire").resolve("save.properties"))), Sound(available = false), intro = true)
        val scene = OffScreen(1240, 780, Density(1f)) { App(app) }
        val elapsed get() = scene.time / 1e9f

        fun wait(seconds: Float) = scene.wait(seconds)

        fun shot(name: String) {
            val folder = shots ?: return
            scene.save(folder.resolve("$name.png"))
        }

        fun click() {
            scene.send(PointerEventType.Press, Offset(620f, 400f))
            scene.send(PointerEventType.Release, Offset(620f, 400f))
            wait(.05f)
        }

        override fun close() = scene.close()
    }

    @Test
    fun `le château de cartes monte, s'écroule, puis laisse place au menu`() {
        Launch().use { on ->
            assertEquals(Screen.Intro, on.app.screen)
            for ((at, name) in listOf(1.3f to "i1-construction", 2.8f to "i2-chateau", 3.3f to "i3-main", 3.95f to "i4-ecroulement", 4.75f to "i5-titre")) {
                on.wait(at - on.elapsed)
                on.shot(name)
            }
            on.wait(INTRO_LENGTH - on.elapsed + .2f)
            assertEquals(Screen.Menu, on.app.screen)
            on.wait(1f)
            on.shot("i6-menu")
        }
    }

    /** SOLITAIRE_SHOTS=dossier : une image sur trois du lancement, pour en faire une animation. */
    @Test
    fun `le lancement se filme`() {
        val folder = shots?.resolve("lancement")?.also { it.createDirectories() } ?: return
        Launch().use { on ->
            var frame = 0
            while (on.app.screen == Screen.Intro || on.elapsed < INTRO_LENGTH + 1.2f) {
                on.scene.save(folder.resolve("%03d.png".format(frame++)))
                on.wait(.05f)
            }
        }
    }

    @Test
    fun `un clic passe le lancement`() {
        Launch().use { on ->
            on.wait(.5f)
            on.click()
            assertEquals(Screen.Menu, on.app.screen)
        }
    }
}
