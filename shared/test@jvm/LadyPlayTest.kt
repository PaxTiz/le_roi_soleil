package solitaire.app

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.Density
import org.jetbrains.skia.EncodedImageFormat
import solitaire.app.families.FamilyController
import solitaire.app.families.FamilyStore
import solitaire.app.families.LocalLively
import solitaire.app.families.MIN_HEIGHT
import solitaire.app.families.MIN_WIDTH
import solitaire.app.ui.App
import solitaire.engine.families.Action
import solitaire.engine.families.Advisor
import solitaire.engine.families.Happening
import solitaire.engine.families.Rival
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.writeBytes
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private val shots = System.getenv("SOLITAIRE_SHOTS")?.let(Path::of)
private val SCALE = if (shots != null) 1.6f else 0.6f

/** Joue contre la Dame dans la vraie interface, rendue hors écran. */
class LadyPlayTest {
    private val folder = Files.createTempDirectory("dame")

    private inner class Screenplay : AutoCloseable {
        val app = GameController(SaveStore(PropertiesFile(folder.resolve("save.properties"))), Sound(available = false))
        val table: FamilyController get() = app.families
        private val scene = ImageComposeScene((MIN_WIDTH * SCALE).toInt(), (MIN_HEIGHT * SCALE).toInt(), Density(1f)) {
            CompositionLocalProvider(LocalLively provides false) { App(app) }
        }
        private var time = 0L

        init {
            wait(0.05f)
        }

        fun choose(label: String) {
            app.selectMenu(app.menu.indexOfFirst { it.label == label }.also { check(it >= 0) { "$label absent de ${app.menu.map { m -> m.label }}" } })
            app.activateMenu()
            wait(0.05f)
        }

        fun wait(seconds: Float) = repeat((seconds * 60).toInt()) { scene.render(time); time += 16_666_667 }

        fun shot(name: String) {
            val folder = shots ?: return
            folder.createDirectories()
            folder.resolve("$name.png").writeBytes(scene.render(time).encodeToData(EncodedImageFormat.PNG)!!.bytes)
        }

        override fun close() = scene.close()
    }

    @Test
    fun `a table against the Lady, where one asks, she answers, she asks back, and her hand empties`() {
        Screenplay().use { on ->
            on.choose("Une table")
            on.wait(1.5f); on.shot("d-menu-adversaires")
            on.app.moveMenu(1); on.wait(1f); on.shot("d-menu-dame")
            on.choose("La Dame")
            on.wait(1.5f); on.shot("d-menu-tables")
            on.choose("Table complète")
            assertEquals(Screen.Families, on.app.screen)
            val table = on.table
            assertEquals(Rival.Lady, table.rival)
            assertEquals(4, table.state.columns.size)
            if (table.rulesOpen) { on.wait(.5f); on.shot("d00-regles"); table.closeRules() }
            on.wait(3f); on.shot("d01-table")
            // On joue le solitaire jusqu'à la première manche des 7 familles.
            val advisor = Advisor(table.game)
            var guard = 0
            while (!table.state.asking && guard++ < 60) table.perform(advisor.suggest(table.state) ?: Action.Draw)
            assertTrue(table.state.asking)
            on.wait(1f); on.shot("d02-demande")
            table.hint(); on.wait(.3f); on.shot("d03-indice")
            // Une demande juste, si on en trouve une, puis une fausse : la Dame pioche et demande à son tour.
            val right = table.game.questions(table.state).firstOrNull { it in table.state.hand }
            if (right != null) {
                table.ask(right)
                on.wait(1.5f); on.shot("d04-donnee")
            }
            if (table.state.asking) {
                val wrong = table.game.questions(table.state).first { it !in table.state.hand }
                table.ask(wrong)
                on.wait(3.5f); on.shot("d05-pioche")
                assertFalse(table.state.asking)
            }
            // Le conseiller finit la table.
            guard = 0
            while (!table.state.over && guard++ < 400) {
                val action = advisor.suggest(table.state) ?: Action.Draw
                if (action is Action.Ask) table.ask(action.card) else table.perform(action)
            }
            assertTrue(table.state.over)
            on.wait(2.5f); on.shot(if (table.state.won) "d06-gagnee" else "d06-perdue")
            assertEquals(table.state.won, table.state.hand.isEmpty())
        }
    }
}
