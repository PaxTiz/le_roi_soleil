package solitaire.app

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.unit.Density
import org.jetbrains.skia.EncodedImageFormat
import solitaire.app.art.CARD_W
import solitaire.app.board.ClassicTable
import solitaire.app.collection.slot
import solitaire.app.families.CARD_WIDTH
import solitaire.app.families.FamilyLayout
import solitaire.app.families.FamilyStore
import solitaire.app.families.MIN_HEIGHT
import solitaire.app.families.MIN_WIDTH
import solitaire.app.families.SavedTable
import solitaire.app.journey.Garden
import solitaire.app.journey.JourneyStore
import solitaire.app.journey.SavedJourney
import solitaire.app.journey.Spot3
import solitaire.app.journey.site
import solitaire.app.ui.App
import solitaire.engine.Move
import solitaire.engine.Pile
import solitaire.engine.families.Action
import solitaire.engine.families.Advisor
import solitaire.engine.families.FamilyGame
import solitaire.engine.families.FamilySession
import solitaire.engine.families.Journey
import solitaire.engine.families.Member
import solitaire.engine.families.Place
import solitaire.engine.families.Rival
import solitaire.engine.families.Spot
import solitaire.engine.families.TableRules
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.writeBytes
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

private val shots = System.getenv("SOLITAIRE_SHOTS")?.let(Path::of)?.resolve("doigt")

/** Joue au doigt, sans clavier ni survol : toucher agit, rester posé renseigne, glisser déplace. */
class TouchTest {
    private val folder = Files.createTempDirectory("doigt")
    private fun file(name: String) = PropertiesFile(folder.resolve(name))

    private inner class Finger(width: Int, height: Int, private val scale: Float) : AutoCloseable {
        val app = GameController(SaveStore(file("save.properties")), Sound(available = false))
        private val scene = ImageComposeScene(width, height, Density(1f)) { App(app) }
        private var time = 0L

        init {
            wait(1f)
        }

        fun wait(seconds: Float) = repeat((seconds * 60).toInt()) { scene.render(time); time += 16_666_667 }

        fun choose(label: String) {
            app.selectMenu(app.menu.indexOfFirst { it.label == label }.also { check(it >= 0) { "$label absent de ${app.menu.map { m -> m.label }}" } })
            app.activateMenu()
            wait(.05f)
        }

        private fun send(type: PointerEventType, at: Offset) {
            scene.sendPointerEvent(type, at * scale, timeMillis = time / 1_000_000, type = PointerType.Touch)
            wait(.04f)
        }

        fun tap(at: Offset) {
            send(PointerEventType.Press, at)
            send(PointerEventType.Release, at)
        }

        /** Garde le doigt posé en [at], regarde, puis le lève, ou le glisse d'abord jusqu'à [to]. */
        fun hold(at: Offset, name: String, to: Offset? = null, meanwhile: () -> Unit) {
            send(PointerEventType.Press, at)
            // Le délai de l'appui long suit l'horloge réelle, pas celle des images.
            Thread.sleep(700)
            wait(.3f); shot(name)
            meanwhile()
            if (to != null) for (i in 1..8) send(PointerEventType.Move, at + (to - at) * (i / 8f))
            send(PointerEventType.Release, to ?: at)
        }

        fun shot(name: String) {
            val folder = shots ?: return
            folder.createDirectories()
            folder.resolve("$name.png").writeBytes(scene.render(time).encodeToData(EncodedImageFormat.PNG)!!.bytes)
        }

        override fun close() = scene.close()
    }

    private val size = if (shots != null) 1.4f else .6f
    private fun finger() = Finger((MIN_WIDTH * size).toInt(), (MIN_HEIGHT * size).toInt(), size)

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

    private fun table(save: SavedTable): Finger {
        FamilyStore(file("valet.properties")).store(save)
        return finger().apply { choose("Une table"); choose("Le Valet"); choose("Reprendre la table"); wait(1.5f) }
    }

    @Test
    fun `in the menu, holding describes a card and tapping opens it`() = finger().use { on ->
        val classic = Offset(620f, 420f)
        on.hold(classic, "menu") { assertEquals("Le classique", on.app.menu[on.app.menuIndex].label) }
        assertEquals(Screen.Menu, on.app.screen, "lever le doigt n'ouvre rien")
        on.tap(classic)
        assertEquals(Screen.Classic, on.app.screen)
    }

    @Test
    fun `at the table, holding tells where a card goes, tapping plays it, dragging moves it`() {
        val save = played { s -> Advisor(s.game).suggest(s.state).let { it is Action.Move && it.to is Spot.Column && s.state.moves > 4 } }
        fun Finger.layout() = FamilyLayout(app.families.state, MIN_WIDTH, MIN_HEIGHT)
        table(save).use { on ->
            val table = on.app.families
            val before = table.state
            val move = Advisor(table.game).suggest(before) as Action.Move
            val card = on.layout().places.getValue(move.who).at + Offset(30f, 30f)
            val target = on.layout().outline(move.to, move.who) + Offset(CARD_WIDTH / 2, 60f)
            on.hold(card, "table") { assertEquals(move.who, table.pointed); assertEquals(move.who, table.hovered) }
            assertEquals(before, table.state, "lever le doigt ne joue rien")
            assertNull(table.pointed)
            on.hold(card, "table-glisser", to = target) { assertEquals(move.who, table.pointed) }
            assertEquals(before.moves + 1, table.state.moves, "après l'aide, on peut encore glisser")
            table.undo(); on.wait(.5f)
            on.tap(card)
            assertEquals(before.moves + 1, table.state.moves)
            // La pioche n'a rien à dire : un doigt qui s'y attarde pioche quand même.
            on.wait(.5f)
            val stock = table.state.stock.size
            on.hold(on.layout().stock + Offset(50f, 50f), "table-pioche") { assertEquals(stock, table.state.stock.size) }
            assertEquals(stock - 1, table.state.stock.size)
        }
    }

    @Test
    fun `holding a bolt explains the skill, tapping it uses it`() {
        val save = played { s -> s.state.battle == null && s.state.visible.any { it.age == 5 && s.game.skillReady(s.state, it) } }
        table(save).use { on ->
            val table = on.app.families
            val wise = table.state.visible.first { it.age == 5 && table.game.skillReady(table.state, it) }
            val bolt = FamilyLayout(table.state, MIN_WIDTH, MIN_HEIGHT).places.getValue(wise).at + FamilyLayout.BADGE
            on.hold(bolt, "eclair") { assertEquals(wise, table.hoveredSkill) }
            assertFalse(wise in table.state.asleep)
            on.tap(bolt)
            assertTrue(wise in table.state.asleep)
        }
    }

    @Test
    fun `in a battle, holding explains a skill without placing the card`() {
        val save = played { s -> s.state.battle != null && s.state.fighters.size == 5 && s.state.fighters.let { s.game.canFightWithSkill(s.state, it[2]) } }
        table(save).use { on ->
            val table = on.app.families
            val middle = Offset(MIN_WIDTH / 2, MIN_HEIGHT - 30)
            on.hold(middle, "bataille") {}
            assertTrue(table.lanes.all { it == null })
            on.tap(middle)
            assertEquals(table.state.fighters[2], table.lanes[0])
        }
    }

    @Test
    fun `on the map, holding tells what awaits, near or far, and tapping goes there`() {
        JourneyStore(file("aventure.properties")).store(SavedJourney(Journey(1, sprung = true)))
        finger().use { on ->
            on.choose("L'aventure"); on.choose("Reprendre l'aventure"); on.wait(.5f)
            on.shot("carte-depart")
            val play = on.app.journey
            fun spot(place: Place) = Garden.camera(play.show).project(Spot3(place.site.x, place.site.height, place.site.z)).let { Offset(it.x, it.y) }
            on.hold(spot(Place.Throne), "carte-trone") { assertEquals(null to Place.Throne, play.show.focus to play.show.glimpse) }
            on.hold(spot(Place.FrontLeft), "carte-estrade") { assertEquals(Place.FrontLeft, play.show.focus) }
            assertEquals(null to null, play.show.focus to play.show.glimpse)
            assertTrue(play.journey.path.isEmpty(), "lever le doigt n'y va pas")
            on.tap(spot(Place.FrontLeft))
            assertEquals(Place.FrontLeft, play.journey.at)
        }
    }

    @Test
    fun `in the classic, holding shows where cards go and tapping plays them`() {
        val game = gameFor(1)
        val (seed, move) = (1L..500L).firstNotNullOf { seed -> (game.hint(game.deal(seed)) as? Move.Transfer)?.takeIf { it.to is Pile.Tableau }?.let { seed to it } }
        SaveStore(file("save.properties")).store(SavedGame(seed = seed, drawCount = 1))
        val unit = 2
        Finger(496 * unit, 312 * unit, unit.toFloat()).use { on ->
            on.app.resume(); on.wait(2.5f)
            val layout = on.app.layout!!
            val index = on.app.state[move.from].size - move.count
            val card = layout.card(move.from, index) + Offset(CARD_W / 2f, 4f) + Offset(ClassicTable.FELT_LEFT.toFloat(), ClassicTable.FELT_TOP.toFloat())
            val before = on.app.state
            on.hold(card, "classique") { assertTrue(move.to in on.app.stage.dropTargets) }
            assertEquals(before, on.app.state)
            assertTrue(on.app.stage.dropTargets.isEmpty())
            on.tap(card)
            assertEquals(before.moves + 1, on.app.state.moves)
        }
    }

    @Test
    fun `in the collection, holding names a card and tapping opens it`() = finger().use { on ->
        on.choose("La collection"); on.wait(1f)
        val collection = on.app.collection
        val who = Member.of(13)!!
        val card = slot(who, 0).let { Offset(it.x + it.width / 2, it.y + it.height / 2) }
        on.hold(card, "collection") { assertEquals(who, collection.focused) }
        assertNull(collection.opened)
        on.tap(card)
        assertEquals(who, collection.opened)
    }

    /** Les règles les plus longues, avec la ligne sur l'appui long. */
    @Test
    fun `the rules announce the gesture`() = finger().use { on ->
        on.choose("Une table"); on.choose("Le Valet"); on.choose("Table complète")
        on.wait(1f); on.shot("regles")
        assertTrue(on.app.families.rulesOpen)
        on.app.families.closeRules(); on.wait(.1f)
        on.app.families.sit(8, TableRules(rival = Rival.Lady, spied = 2)); on.app.families.openRules()
        on.wait(1f); on.shot("regles-dame")
    }
}
