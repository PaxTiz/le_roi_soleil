package solitaire.app

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.unit.Density
import org.jetbrains.skia.EncodedImageFormat
import solitaire.app.families.CARD_WIDTH
import solitaire.app.families.FamilyController
import solitaire.app.families.FamilyLayout
import solitaire.app.families.FamilyStore
import solitaire.app.families.MIN_HEIGHT
import solitaire.app.families.MIN_WIDTH
import solitaire.app.families.SavedTable
import solitaire.app.ui.App
import solitaire.engine.families.Action
import solitaire.engine.families.Advisor
import solitaire.engine.families.FamilyGame
import solitaire.engine.families.FamilySession
import solitaire.engine.families.Member
import solitaire.engine.families.Outcome
import solitaire.engine.families.Spot
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.writeBytes
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

private val shots = System.getenv("SOLITAIRE_SHOTS")?.let(Path::of)
private val SCALE = if (shots != null) 1.6f else 0.6f

/** Joue contre le Valet dans la vraie interface, rendue hors écran. */
class FamilyPlayTest {
    private val folder = Files.createTempDirectory("valet")
    private val store = FamilyStore(folder.resolve("valet.properties"))

    private inner class Screenplay(save: SavedTable) : AutoCloseable {
        val app = run {
            store.store(save)
            GameController(SaveStore(folder.resolve("save.properties")), Sound(available = false))
        }
        val table: FamilyController get() = app.families
        private val scene = ImageComposeScene((MIN_WIDTH * SCALE).toInt(), (MIN_HEIGHT * SCALE).toInt(), Density(1f)) { App(app) }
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

        /** Les pauses de la mise en scène suivent l'horloge réelle, pas celle des images. */
        fun until(what: String, condition: () -> Boolean) {
            val limit = System.nanoTime() + 15_000_000_000
            while (!condition()) {
                check(System.nanoTime() < limit) { "toujours pas : $what" }
                wait(0.02f)
                Thread.sleep(10)
            }
        }

        fun untilRevealed() = until("les manches dévoilées") { table.unveiled > 3 }

        fun shot(name: String) {
            val folder = shots ?: return
            folder.createDirectories()
            folder.resolve("$name.png").writeBytes(scene.render(time).encodeToData(EncodedImageFormat.PNG)!!.bytes)
        }

        private fun send(type: PointerEventType, at: Offset) {
            scene.sendPointerEvent(type, at * SCALE, timeMillis = time / 1_000_000)
            wait(0.04f)
        }

        fun click(at: Offset) {
            send(PointerEventType.Move, at)
            send(PointerEventType.Press, at)
            send(PointerEventType.Release, at)
        }

        fun drag(from: Offset, to: Offset, beforeRelease: () -> Unit = {}) {
            send(PointerEventType.Move, from)
            send(PointerEventType.Press, from)
            for (i in 1..8) send(PointerEventType.Move, from + (to - from) * (i / 8f))
            beforeRelease()
            send(PointerEventType.Release, to)
        }

        val idle get() = !scene.hasInvalidations()

        fun hover(at: Offset) = send(PointerEventType.Move, at)

        val layout get() = FamilyLayout(table.state, MIN_WIDTH, MIN_HEIGHT)
        fun card(who: Member) = layout.places.getValue(who).at + Offset(30f, 30f)
        fun badge(who: Member) = layout.places.getValue(who).at + FamilyLayout.BADGE

        override fun close() = scene.close()
    }

    /** Déroule une partie avec le conseiller jusqu'à [stop], et la renvoie sous forme de sauvegarde. */
    private fun played(stop: (FamilySession) -> Boolean): SavedTable {
        for (seed in 1L..400L) {
            val session = FamilySession(FamilyGame(seed))
            val advisor = Advisor(session.game)
            while (!session.state.over && session.actions.size < 200) {
                if (stop(session)) return SavedTable(seed, actions = session.encode(), rulesSeen = true)
                session.play(if (session.state.battle != null) advisor.fight(session.state) else advisor.suggest(session.state) ?: break)
            }
        }
        error("aucune partie trouvée")
    }

    @Test
    fun `a first table opens on the rules and is saved`() {
        Screenplay(SavedTable()).use { play ->
            play.choose("Contre le Valet")
            assertFalse(play.app.menu.any { it.label == "Reprendre la table" })
            play.wait(0.5f); play.shot("v0-menu")
            play.choose("Table complète")
            assertTrue(play.table.rulesOpen)
            play.wait(1.5f); play.shot("v1-regles")
            play.table.confirm()
            play.wait(0.5f); play.shot("v2-donne")
            play.click(play.layout.stock + Offset(50f, 50f))
            assertEquals(1, play.table.state.waste.size)
            assertEquals(2, play.table.state.patience)
            assertTrue(store.load().rulesSeen)
            play.table.back()
            assertEquals(Screen.Valet, play.app.screen)
            play.choose("Reprendre la table")
            assertEquals(1, play.table.state.waste.size)
            // La distribution se termine d'abord, en temps réel.
            repeat(8) { play.wait(0.3f); Thread.sleep(150) }
            assertTrue(play.idle, "au repos, la table ne doit rien redessiner")
        }
    }

    @Test
    fun `cards can be dragged, undone, and use their skill from the badge`() {
        val save = played { s -> Advisor(s.game).suggest(s.state).let { it is Action.Move && it.to is Spot.Column && s.state.moves > 4 } }
        Screenplay(save).use { play ->
            play.choose("Contre le Valet"); play.choose("Reprendre la table")
            play.wait(1.5f)
            val before = play.table.state
            val move = Advisor(play.table.game).suggest(before) as Action.Move
            val target = play.layout.outline(move.to, move.who) + Offset(CARD_WIDTH / 2, 60f)
            play.drag(play.card(move.who), target) { play.shot("v3-glisser") }
            assertEquals(before.moves + 1, play.table.state.moves)
            play.wait(0.6f); play.shot("v4-pose")
        }
        val skilled = played { s -> s.state.battle == null && s.state.visible.any { it.age == 5 && s.game.skillReady(s.state, it) } }
        Screenplay(skilled).use { play ->
            play.choose("Contre le Valet"); play.choose("Reprendre la table")
            play.wait(1.5f)
            val wise = play.table.state.visible.first { it.age == 5 && play.table.game.skillReady(play.table.state, it) }
            play.hover(play.badge(wise)); play.wait(0.1f); play.shot("v5-competence")
            play.click(play.badge(wise))
            assertTrue(wise in play.table.state.asleep)
            assertFalse(play.table.canUndo, "on ne revient pas sur une carte devinée")
            play.wait(0.6f); play.shot("v6-devinee")
        }
    }

    @Test
    fun `a battle is fought and pays off`() {
        val save = played { s -> s.state.battle != null && s.state.fighters.size >= 4 && s.state.moves > 10 }
        Screenplay(save).use { play ->
            play.choose("Contre le Valet"); play.choose("Reprendre la table")
            play.wait(1.5f); play.shot("b1-defi")
            val table = play.table
            val battle = assertNotNull(table.state.battle)
            assertFalse(table.readyToFight)
            // Clic sur la main, en bas de l'écran.
            play.click(Offset(MIN_WIDTH / 2, MIN_HEIGHT - 30))
            assertEquals(1, table.lanes.count { it != null })
            for (who in table.state.fighters.filter { it !in table.lanes }.take(2)) table.toggleFighter(who)
            table.accuse(battle.lie)
            play.wait(0.3f); play.shot("b2-pret")
            val passes = table.state.passes
            table.confirm()
            play.until("la première manche") { table.unveiled >= 1 }
            play.wait(0.4f); play.shot("b3-manches")
            assertEquals(Outcome.Win, table.verdict!!.ended.lanes[battle.lie].outcome)
            play.untilRevealed()
            play.wait(0.4f); play.shot("b4-verdict")
            val outcome = table.verdict!!.ended.outcome
            table.confirm()
            assertNull(table.state.battle)
            assertEquals(if (outcome == Outcome.Win) passes + 1 else passes, table.state.passes)
            play.wait(0.8f); play.shot("b5-retour")
        }
    }

    @Test
    fun `the valet is unmasked, or keeps two hostages`() {
        val almost = played { s ->
            val next = if (s.state.battle == null) Advisor(s.game).suggest(s.state) else null
            next != null && s.game.play(s.state, next).state.won
        }
        Screenplay(almost).use { play ->
            play.choose("Contre le Valet"); play.choose("Reprendre la table")
            play.wait(1.5f); play.shot("f1-avant")
            play.table.hint(); play.wait(0.1f); play.shot("f2-indice")
            when (val action = Advisor(play.table.game).suggest(play.table.state)!!) {
                Action.Draw -> play.click(play.layout.stock + Offset(50f, 50f))
                is Action.Move -> play.drag(play.card(action.who), play.layout.outline(action.to, action.who) + Offset(CARD_WIDTH / 2, 60f))
                is Action.Skill -> { play.click(play.badge(action.who)); if (play.table.armed != null) play.click(play.layout.outline(action.to!!, action.who) + Offset(60f, 60f)) }
                else -> error("inattendu")
            }
            assertTrue(play.table.state.won)
            assertEquals(1, store.load().won)
            assertNull(store.load().seed, "une table finie ne se reprend pas")
            Thread.sleep(1900)
            play.wait(1.5f); play.shot("f3-demasque")
        }
        // Défaite : on accuse à tort jusqu'à perdre.
        val captive = played { s -> s.state.battle != null && s.state.fighters.size >= 3 }
        Screenplay(captive).use { play ->
            play.choose("Contre le Valet"); play.choose("Reprendre la table")
            var guard = 0
            while (!play.table.state.over && guard++ < 200) {
                val table = play.table
                val battle = table.state.battle
                if (battle == null) { table.draw(); if (table.state.battle == null) play.wait(0.05f); continue }
                table.state.fighters.sortedBy { it.age }.take(3).forEach(table::toggleFighter)
                table.accuse((battle.lie + 1) % 3)
                table.confirm()
                play.untilRevealed()
                if (table.state.hostages.isEmpty() && table.verdict?.ended?.hostage != null) play.shot("f4-otage")
                table.confirm()
                play.wait(0.5f)
            }
            assertTrue(play.table.state.lost)
            assertEquals(1, store.load().lost)
            Thread.sleep(900)
            play.wait(0.3f); play.shot("f5-perdu")
        }
    }
}
