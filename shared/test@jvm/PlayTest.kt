package solitaire.app

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.unit.Density
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.writeBytes
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking
import org.jetbrains.skia.EncodedImageFormat
import solitaire.app.art.CARD_W
import solitaire.app.board.ClassicTable
import solitaire.app.settings.Command
import solitaire.app.settings.SettingsStore
import solitaire.app.ui.App
import solitaire.engine.Move
import solitaire.engine.Pile
import solitaire.engine.Session

private val shots = System.getenv("SOLITAIRE_SHOTS")?.let(Path::of)

/** Petite fenêtre pour des tests rapides, taille Retina pour les captures. */
private val UNIT = if (shots != null) 5 else 2
private val WIDTH = 496 * UNIT
private val HEIGHT = 312 * UNIT

/** Joue dans la vraie interface, rendue hors écran. SOLITAIRE_SHOTS=dossier enregistre des captures. */
class PlayTest {
    private val folder = Files.createTempDirectory("solitaire")
    private val store = SaveStore(PropertiesFile(folder.resolve("save.properties")))

    private inner class Table(save: SavedGame, resume: Boolean = true) : AutoCloseable {
        var hasQuit = false
        val controller = run {
            store.store(save)
            GameController(store, Sound(available = false), quit = { hasQuit = true }, keyboard = true)
        }
        private val scene = ImageComposeScene(WIDTH, HEIGHT, Density(UNIT / 2.5f)) { App(controller) }
        private var time = 0L

        init {
            run(0.02f)
            if (resume) controller.resume()
        }

        fun run(seconds: Float) = repeat((seconds * 60).toInt()) { scene.render(time); time += 16_666_667 }

        fun shot(name: String) {
            val folder = shots ?: return
            folder.createDirectories()
            folder.resolve("$name.png").writeBytes(scene.render(time).encodeToData(EncodedImageFormat.PNG)!!.bytes)
        }

        private fun send(type: PointerEventType, board: Offset) {
            scene.sendPointerEvent(type, (board + Offset(ClassicTable.FELT_LEFT.toFloat(), ClassicTable.FELT_TOP.toFloat())) * UNIT.toFloat(), timeMillis = time / 1_000_000)
            run(0.02f)
        }

        fun spot(pile: Pile): Offset = controller.layout!!.dropArea(pile).topLeft + Offset(CARD_W / 2f, 6f)

        fun click(at: Offset) {
            send(PointerEventType.Move, at)
            send(PointerEventType.Press, at)
            send(PointerEventType.Release, at)
        }

        fun drag(from: Offset, to: Offset, beforeRelease: () -> Unit = {}) {
            send(PointerEventType.Move, from)
            send(PointerEventType.Press, from)
            for (i in 1..12) send(PointerEventType.Move, from + (to - from) * (i / 12f))
            beforeRelease()
            send(PointerEventType.Release, to)
        }

        override fun close() = scene.close()
    }

    /** Première donne où un déplacement d'une seule carte entre colonnes est possible d'emblée. */
    private fun dealWithTableauMove(): Pair<Long, Move.Transfer> {
        val game = gameFor(1)
        for (seed in 1L..500L) {
            val move = game.hint(game.deal(seed)) as? Move.Transfer ?: continue
            if (move.to is Pile.Tableau) return seed to move
        }
        error("aucune donne trouvée")
    }

    private fun GameController.choose(label: String) {
        selectMenu(menu.indexOfFirst { it.label == label }.also { check(it >= 0) { "$label absent du menu" } })
        activateMenu()
    }

    @Test
    fun `the menu only offers to resume a real game`() {
        Table(SavedGame(), resume = false).use { table ->
            val game = table.controller
            table.run(1f); table.shot("0-menu-premier")
            assertEquals(listOf("L'aventure", "Une table", "Le classique", "La collection", "Réglages", "Quitter"), game.menu.map { it.label })
            game.choose("Le classique")
            assertFalse(game.menu.any { it.label == "Reprendre" })
            game.back()
            game.choose("Réglages")
            table.run(1.5f); table.shot("0-parametres")
            fun saved() = SettingsStore(PropertiesFile(folder.resolve("reglages.properties")), PropertiesFile(folder.resolve("save.properties"))).load()
            val general = game.settings.general
            game.press(Command.NextTab)
            game.press(Command.Left)
            assertEquals(75, saved().volume)
            game.press(Command.Confirm)
            assertFalse(saved().sound)
            assertEquals(0, general.level)
            assertEquals(75, saved().volume, "couper le son n'oublie pas le volume")
            game.press(Command.Mute)
            assertEquals(75, general.level)
            repeat(20) { game.press(Command.Left) }
            assertFalse(general.on, "à zéro, le son est coupé")
            game.press(Command.Down)
            game.press(Command.Confirm)
            assertFalse(saved().musicOn)
            assertEquals(70, saved().music, "couper la musique n'oublie pas son volume")
            assertTrue(saved().effectsOn, "les bruitages restent")
            assertEquals(null, store.load().seed, "changer le son ne crée pas de partie à reprendre")
            game.back()
            assertEquals(Screen.Menu, game.screen)
            game.choose("Quitter")
            assertTrue(table.hasQuit)
        }
    }

    @Test
    fun `leaving to the menu keeps the game`() {
        Table(SavedGame(), resume = false).use { table ->
            val game = table.controller
            game.choose("Le classique")
            game.choose("Pioche 3")
            assertEquals(Screen.Game, game.screen)
            table.run(2.5f)
            game.draw()
            val before = game.state
            game.back()
            assertEquals(Screen.Menu, game.screen)
            game.draw()
            assertEquals(before, game.state, "la table est inerte derrière le menu")
            table.run(1.5f); table.shot("0-menu")
            game.choose("Le classique"); table.run(1.5f); table.shot("0-classique")
            game.choose("Reprendre")
            assertEquals(Screen.Game, game.screen)
            assertEquals(before, game.state)
        }
    }

    @Test
    fun `cards can be dragged and undone`() {
        val (seed, move) = dealWithTableauMove()
        Table(SavedGame(seed)).use { table ->
            table.run(0.35f); table.shot("1-donne")
            table.run(2f); table.shot("2-table")
            val before = table.controller.state
            table.drag(table.spot(move.from), table.spot(move.to)) { table.shot("3-glisser") }
            assertEquals(1, table.controller.state.moves)
            assertEquals(before[move.to].size + 1, table.controller.state[move.to].size)
            table.run(0.15f); table.shot("4-pose")
            table.run(5f)
            assertFalse(table.controller.stage.awake, "l'animation doit s'arrêter au repos")
            table.controller.undo()
            assertEquals(before, table.controller.state)
        }
    }

    @Test
    fun `an illegal drop returns the card and a click plays the best move`() {
        val (seed, move) = dealWithTableauMove()
        Table(SavedGame(seed)).use { table ->
            table.run(2.5f)
            table.drag(table.spot(move.from), Offset(200f, 290f))
            assertEquals(0, table.controller.state.moves)
            table.run(1f)
            table.click(table.spot(move.from))
            assertEquals(1, table.controller.state.moves)
            table.click(table.spot(Pile.Stock))
            assertEquals(1, table.controller.state[Pile.Waste].size)
            table.controller.hint(); table.run(0.2f); table.shot("5-indice")
        }
    }

    @Test
    fun `draw three fans the waste and dialogs open`() {
        Table(SavedGame(seed = 11, drawCount = 3)).use { table ->
            table.run(2.5f)
            repeat(2) { table.click(table.spot(Pile.Stock)) }
            table.run(1f); table.shot("6-pioche3")
            assertEquals(6, table.controller.state[Pile.Waste].size)
            table.controller.openNewGame(); table.run(0.2f); table.shot("7-nouvelle")
        }
    }

    @Test
    fun `a winnable game finishes itself and is remembered`() {
        val game = gameFor(1)
        val session = (1L..500L).firstNotNullOf { seed ->
            Session(game, seed).takeIf { session ->
                while (game.autoFinish(session.state) == null) session.play(game.hint(session.state) ?: break)
                game.autoFinish(session.state) != null
            }
        }
        Table(SavedGame(session.seed, moves = session.encodeMoves())).use { table ->
            table.run(2f); table.shot("8-finir")
            assertEquals(session.state, table.controller.state, "la partie reprend où elle en était")
            assertNotNull(table.controller.finishPlan)
            runBlocking { table.controller.finish() }
            table.run(1.8f); table.shot("9-victoire")
            table.run(1.5f); table.shot("10-victoire")
            assertTrue(table.controller.newRecord)
            assertEquals(Dialog.Victory, table.controller.dialog)
            assertEquals(table.controller.state.score, store.load().record)
        }
    }
}
