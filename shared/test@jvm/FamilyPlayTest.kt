package solitaire.app

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.unit.Density
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import solitaire.app.families.CARD_WIDTH
import solitaire.app.families.FamilyController
import solitaire.app.families.FamilyLayout
import solitaire.app.families.FamilyStore
import solitaire.app.families.LocalLively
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
import solitaire.engine.families.Rival
import solitaire.engine.families.Spot
import solitaire.engine.families.TableRules

private val shots = System.getenv("SOLITAIRE_SHOTS")?.let(Path::of)
private val SCALE = if (shots != null) 1.6f else 0.6f

/** Joue contre le Valet dans la vraie interface, rendue hors écran. */
class FamilyPlayTest {
    private val folder = Files.createTempDirectory("valet")
    private val store = FamilyStore(PropertiesFile(folder.resolve("valet.properties")))

    private inner class Screenplay(
        save: SavedTable,
    ) : AutoCloseable {
        val app =
            run {
                store.store(save)
                GameController(SaveStore(PropertiesFile(folder.resolve("save.properties"))), Sound(available = false))
            }
        val table: FamilyController get() = app.families
        private val scene =
            OffScreen((MIN_WIDTH * SCALE).toInt(), (MIN_HEIGHT * SCALE).toInt(), Density(1f)) {
                // Les mimiques au repos tombent au hasard : coupées ici, où l'on vérifie que rien ne bouge au repos.
                CompositionLocalProvider(LocalLively provides false) { App(app) }
            }

        init {
            wait(0.05f)
        }

        fun choose(label: String) {
            app.selectMenu(app.menu.indexOfFirst { it.label == label }.also { check(it >= 0) { "$label absent de ${app.menu.map { m -> m.label }}" } })
            app.activateMenu()
            wait(0.05f)
        }

        fun wait(seconds: Float) = scene.wait(seconds)

        fun until(
            what: String,
            condition: () -> Boolean,
        ) {
            val limit = scene.time + 15_000_000_000
            while (!condition()) {
                check(scene.time < limit) { "toujours pas : $what" }
                wait(0.02f)
            }
        }

        fun untilRevealed() = until("les manches dévoilées") { table.unveiled > 3 }

        fun shot(name: String) {
            val folder = shots ?: return
            scene.save(folder.resolve("$name.png"))
        }

        private fun send(
            type: PointerEventType,
            at: Offset,
        ) {
            scene.send(type, at * SCALE)
            wait(0.04f)
        }

        fun click(at: Offset) {
            send(PointerEventType.Move, at)
            send(PointerEventType.Press, at)
            send(PointerEventType.Release, at)
        }

        fun drag(
            from: Offset,
            to: Offset,
            beforeRelease: () -> Unit = {},
        ) {
            send(PointerEventType.Move, from)
            send(PointerEventType.Press, from)
            for (i in 1..8) send(PointerEventType.Move, from + (to - from) * (i / 8f))
            beforeRelease()
            send(PointerEventType.Release, to)
        }

        val idle get() = scene.idle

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
                if (stop(session)) return SavedTable(seed, actions = session.encode(), rulesSeen = Rival.entries.toSet())
                session.play(if (session.state.battle != null) advisor.fight(session.state) else advisor.suggest(session.state) ?: break)
            }
        }
        error("aucune partie trouvée")
    }

    @Test
    fun `a first table opens on the rules and is saved`() {
        Screenplay(SavedTable()).use { play ->
            play.choose("Une table")
            assertEquals(listOf("Le Valet", "La Dame"), play.app.menu.map { it.label })
            play.shot("v00-adversaires")
            play.choose("Le Valet")
            assertFalse(play.app.menu.any { it.label == "Reprendre la table" })
            play.shot("v00-tables")
            play.wait(0.5f)
            play.shot("v0-menu")
            play.choose("Table complète")
            assertTrue(play.table.rulesOpen)
            play.wait(1.5f)
            play.shot("v1-regles")
            play.table.confirm()
            play.wait(0.5f)
            play.shot("v2-donne")
            play.click(play.layout.stock + Offset(50f, 50f))
            assertEquals(1, play.table.state.waste.size)
            assertEquals(2, play.table.state.patience)
            assertEquals(setOf(Rival.Valet), store.load().rulesSeen)
            play.table.back()
            assertEquals(Screen.Menu, play.app.screen)
            assertEquals("Une table", play.app.menu[play.app.menuIndex].label)
            play.choose("Une table")
            play.choose("Le Valet")
            play.wait(1.5f)
            play.shot("v01-reprendre")
            play.choose("Reprendre la table")
            assertEquals(1, play.table.state.waste.size)
            // La distribution se termine d'abord, et le Valet finit d'écrire sa phrase.
            play.wait(5.4f)
            assertTrue(play.idle, "au repos, la table ne doit rien redessiner")
        }
    }

    @Test
    fun `cards can be dragged, undone, and use their skill from the badge`() {
        val save = played { s -> Advisor(s.game).suggest(s.state).let { it is Action.Move && it.to is Spot.Column && s.state.moves > 4 } }
        Screenplay(save).use { play ->
            play.choose("Une table")
            play.choose("Le Valet")
            play.choose("Reprendre la table")
            play.wait(1.5f)
            val before = play.table.state
            val move = Advisor(play.table.game).suggest(before) as Action.Move
            val target = play.layout.outline(move.to, move.who) + Offset(CARD_WIDTH / 2, 60f)
            play.drag(play.card(move.who), target) { play.shot("v3-glisser") }
            assertEquals(before.moves + 1, play.table.state.moves)
            play.wait(0.6f)
            play.shot("v4-pose")
        }
        val skilled = played { s -> s.state.battle == null && s.state.visible.any { it.age == 5 && s.game.skillReady(s.state, it) } }
        Screenplay(skilled).use { play ->
            play.choose("Une table")
            play.choose("Le Valet")
            play.choose("Reprendre la table")
            play.wait(1.5f)
            val wise =
                play.table.state.visible
                    .first { it.age == 5 && play.table.game.skillReady(play.table.state, it) }
            play.hover(play.badge(wise))
            play.wait(0.1f)
            play.shot("v5-competence")
            play.click(play.badge(wise))
            assertTrue(wise in play.table.state.asleep)
            assertFalse(play.table.canUndo, "on ne revient pas sur une carte devinée")
            play.wait(0.6f)
            play.shot("v6-devinee")
        }
    }

    @Test
    fun `a pass is only spent on purpose, and leaves a seal`() {
        val save = played { s -> s.state.passes == 1 && s.state.battle == null && s.state.columns.count { it.isNotEmpty() } == 5 }
        Screenplay(save).use { play ->
            play.choose("Une table")
            play.choose("Le Valet")
            play.choose("Reprendre la table")
            play.wait(1.5f)
            val table = play.table

            fun forbidden() =
                table.state.fighters.firstNotNullOf { who ->
                    table.state.columns.indices
                        .map { Action.Move(who, Spot.Column(it)) }
                        .firstOrNull {
                            table.game.needsPass(table.state, it) &&
                                table.state.columns[(it.to as Spot.Column).index]
                                    .last()
                                    .faceUp
                        }
                }
            val move = forbidden()
            val before = table.state
            val from = play.card(move.who)
            val to = play.layout.outline(move.to, move.who) + Offset(CARD_WIDTH / 2, 60f)
            play.drag(from, to)
            assertEquals(before, table.state, "sans l'activer, le passe-droit reste intact")
            assertTrue(table.notice!!.contains("se pose sur") || table.notice!!.contains("colonne vide"))
            play.wait(0.5f)
            play.shot("p1-refus")
            play.click(Offset(130f, 552f))
            assertTrue(table.passArmed)
            play.drag(from, to) { play.shot("p2-glisser") }
            assertEquals(0, table.state.passes)
            assertFalse(table.passArmed)
            assertTrue(move.who in play.layout.sealed)
            play.wait(0.6f)
            play.hover(play.card(move.who))
            play.wait(0.1f)
            play.shot("p3-cachet")
        }
    }

    /** La table de la capture qui a montré que la règle ne se lisait pas. */
    @Test
    fun `an older table still opens and shows its seals`() {
        val actions = "M6>C4 M6>H M9>C1 D D D F17,9,1\\:1\\: D M10>C2 M7>H M2>C0 D M12>H D F10,9,2\\:0\\: D D M8>H M9>H D F17,16,2\\:\\: M10>C2 M10>C1 M10>C2 D D D D F16,10,2\\:\\: D D D D F17,16,2\\:\\: M10>C2 D M23>C1"
        Screenplay(SavedTable(3240957398285115992, TableRules(FamilyGame.FIRST_SKILLS), actions = actions.replace("\\", ""), rulesSeen = Rival.entries.toSet())).use { play ->
            play.choose("Une table")
            play.choose("Le Valet")
            play.choose("Reprendre la table")
            play.wait(1.5f)
            play.shot("p4-capture")
            assertEquals(2, play.layout.sealed.size)
            play.hover(play.card(Member.of(13)!!))
            play.wait(0.1f)
            play.shot("p5-enfant")
            assertEquals(Member.of(13), play.table.pointed)
        }
    }

    @Test
    fun `a battle is fought and pays off`() {
        val save = played { s -> s.state.battle != null && s.state.fighters.size >= 4 && s.state.moves > 10 }
        Screenplay(save).use { play ->
            play.choose("Une table")
            play.choose("Le Valet")
            play.choose("Reprendre la table")
            play.wait(1.5f)
            play.shot("b1-defi")
            val table = play.table
            val battle = assertNotNull(table.state.battle)
            assertFalse(table.readyToFight)
            // Clic sur la main, en bas de l'écran.
            play.click(Offset(MIN_WIDTH / 2, MIN_HEIGHT - 30))
            assertEquals(1, table.lanes.count { it != null })
            for (who in table.state.fighters
                .filter { it !in table.lanes }
                .take(2)) {
                table.toggleFighter(who)
            }
            table.accuse(battle.lie)
            play.wait(0.3f)
            play.shot("b2-pret")
            val passes = table.state.passes
            table.confirm()
            play.until("la première manche") { table.unveiled >= 1 }
            play.wait(0.4f)
            play.shot("b3-manches")
            assertEquals(
                Outcome.Win,
                table.verdict!!
                    .ended.lanes[battle.lie]
                    .outcome,
            )
            play.untilRevealed()
            play.wait(0.4f)
            play.shot("b4-verdict")
            val outcome = table.verdict!!.ended.outcome
            table.confirm()
            assertNull(table.state.battle)
            assertEquals(if (outcome == Outcome.Win) passes + 1 else passes, table.state.passes)
            play.wait(0.8f)
            play.shot("b5-retour")
        }
    }

    /** Le nom le plus long débordait de son étiquette. */
    @Test
    fun `the longest claim fits on one line`() {
        val save =
            played { s ->
                s.state.battle
                    ?.claims
                    ?.any { it.age == 5 && it.family.name == "Knight" } == true
            }
        Screenplay(save).use { play ->
            play.choose("Une table")
            play.choose("Le Valet")
            play.choose("Reprendre la table")
            play.wait(1.5f)
            play.shot("b0-grand-parent")
            assertNotNull(play.table.state.battle)
        }
    }

    @Test
    fun `the valet is unmasked, or keeps two hostages`() {
        val almost =
            played { s ->
                val next = if (s.state.battle == null) Advisor(s.game).suggest(s.state) else null
                next != null &&
                    s.game
                        .play(s.state, next)
                        .state.won
            }
        Screenplay(almost).use { play ->
            play.choose("Une table")
            play.choose("Le Valet")
            play.choose("Reprendre la table")
            play.wait(1.5f)
            play.shot("f1-avant")
            play.table.hint()
            play.wait(0.1f)
            play.shot("f2-indice")
            when (val action = Advisor(play.table.game).suggest(play.table.state)!!) {
                Action.Draw -> {
                    play.click(play.layout.stock + Offset(50f, 50f))
                }

                is Action.Move -> {
                    play.drag(play.card(action.who), play.layout.outline(action.to, action.who) + Offset(CARD_WIDTH / 2, 60f))
                }

                is Action.Skill -> {
                    play.click(play.badge(action.who))
                    if (play.table.armed != null) play.click(play.layout.outline(action.to!!, action.who) + Offset(60f, 60f))
                }

                else -> {
                    error("inattendu")
                }
            }
            assertTrue(play.table.state.won)
            assertEquals(1, store.load().won)
            assertNull(store.load().seed, "une table finie ne se reprend pas")
            play.wait(3.4f)
            play.shot("f3-demasque")
        }
        // Défaite : on accuse à tort jusqu'à perdre.
        val captive = played { s -> s.state.battle != null && s.state.fighters.size >= 3 }
        Screenplay(captive).use { play ->
            play.choose("Une table")
            play.choose("Le Valet")
            play.choose("Reprendre la table")
            var guard = 0
            while (!play.table.state.over && guard++ < 200) {
                val table = play.table
                val battle = table.state.battle
                if (battle == null) {
                    table.draw()
                    if (table.state.battle == null) play.wait(0.05f)
                    continue
                }
                table.state.fighters
                    .sortedBy { it.age }
                    .take(3)
                    .forEach(table::toggleFighter)
                table.accuse((battle.lie + 1) % 3)
                table.confirm()
                play.untilRevealed()
                if (table.state.hostages.isEmpty() && table.verdict?.ended?.hostage != null) play.shot("f4-otage")
                table.confirm()
                play.wait(0.5f)
            }
            assertTrue(play.table.state.lost)
            assertEquals(1, store.load().lost)
            play.wait(1.2f)
            play.shot("f5-perdu")
        }
    }
}
