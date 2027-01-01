package solitaire.app

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.unit.Density
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import solitaire.app.art.CARD_W
import solitaire.app.board.ClassicTable
import solitaire.app.collection.slot
import solitaire.app.families.CARD_WIDTH
import solitaire.app.families.FamilyController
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
import solitaire.engine.Session
import solitaire.engine.families.Act
import solitaire.engine.families.Action
import solitaire.engine.families.Advisor
import solitaire.engine.families.Family
import solitaire.engine.families.FamilyGame
import solitaire.engine.families.FamilySession
import solitaire.engine.families.Journey
import solitaire.engine.families.Member
import solitaire.engine.families.Place
import solitaire.engine.families.Rival
import solitaire.engine.families.Spot
import solitaire.engine.families.TableRules

private val shots = System.getenv("SOLITAIRE_SHOTS")?.let(Path::of)?.resolve("doigt")

/** Joue au doigt, sans clavier ni survol : toucher agit, rester posé renseigne ou ouvre la carte en grand, glisser déplace. */
class TouchTest {
    private val folder = Files.createTempDirectory("doigt")

    private fun file(name: String) = PropertiesFile(folder.resolve(name))

    private inner class Finger(
        width: Int,
        height: Int,
        private val scale: Float,
    ) : AutoCloseable {
        val app = GameController(SaveStore(file("save.properties")), Sound(available = false))
        private val scene = OffScreen(width, height, Density(1f)) { App(app) }

        init {
            wait(1f)
        }

        fun wait(seconds: Float) = scene.wait(seconds)

        fun choose(label: String) {
            app.selectMenu(app.menu.indexOfFirst { it.label == label }.also { check(it >= 0) { "$label absent de ${app.menu.map { m -> m.label }}" } })
            app.activateMenu()
            wait(.05f)
        }

        private fun send(
            type: PointerEventType,
            at: Offset,
        ) {
            scene.send(type, at * scale, PointerType.Touch)
            wait(.04f)
        }

        fun tap(at: Offset) {
            send(PointerEventType.Press, at)
            send(PointerEventType.Release, at)
        }

        fun drag(
            from: Offset,
            to: Offset,
        ) {
            send(PointerEventType.Press, from)
            for (i in 1..8) send(PointerEventType.Move, from + (to - from) * (i / 8f))
            send(PointerEventType.Release, to)
        }

        /** Garde le doigt posé en [at], regarde, puis le lève, ou le glisse d'abord jusqu'à [to]. */
        fun hold(
            at: Offset,
            name: String,
            to: Offset? = null,
            meanwhile: () -> Unit,
        ) {
            send(PointerEventType.Press, at)
            wait(1f)
            shot(name)
            meanwhile()
            if (to != null) for (i in 1..8) send(PointerEventType.Move, at + (to - at) * (i / 8f))
            send(PointerEventType.Release, to ?: at)
        }

        fun shot(name: String) {
            val folder = shots ?: return
            scene.save(folder.resolve("$name.png"))
        }

        override fun close() = scene.close()
    }

    /** Un téléphone, en points, et sa zone sûre : la marge de la table y est refaite. */
    private inner class PhoneScreen(
        width: Float,
        height: Float,
        private val side: Float,
        private val floor: Float,
    ) : AutoCloseable {
        private val px = 2f
        val app = GameController(SaveStore(file("save.properties")), Sound(available = false))
        private val scene =
            OffScreen((width * px).toInt(), (height * px).toInt(), Density(px)) {
                App(app, WindowInsets((side * px).toInt(), 0, (side * px).toInt(), (floor * px).toInt()), DisplayShape(emptyList(), 0f))
            }
        val name = if (side > 0) "ilot" else "se"

        init {
            wait(1f)
        }

        fun wait(seconds: Float) = scene.wait(seconds)

        fun choose(label: String) {
            app.selectMenu(app.menu.indexOfFirst { it.label == label }.also { check(it >= 0) { label } })
            app.activateMenu()
            wait(.05f)
        }

        /** Un point de la scène de l'aventure, centrée dans la zone sûre d'un écran de [size] points, en pixels. */
        fun stage(
            size: Offset,
            at: () -> Offset,
        ): Offset {
            val (wide, high) = size.x - 2 * side to size.y - floor
            val scale = minOf(wide / MIN_WIDTH, high / MIN_HEIGHT)
            return (Offset(side + (wide - MIN_WIDTH * scale) / 2, (high - MIN_HEIGHT * scale) / 2) + at() * scale) * px
        }

        private fun send(
            type: PointerEventType,
            at: Offset,
        ) {
            scene.send(type, at, PointerType.Touch)
            wait(.04f)
        }

        fun tap(at: Offset) {
            send(PointerEventType.Press, at)
            send(PointerEventType.Release, at)
        }

        fun hold(
            at: Offset,
            name: String,
            meanwhile: () -> Unit,
        ) {
            send(PointerEventType.Press, at)
            wait(1f)
            shot(name)
            meanwhile()
            send(PointerEventType.Release, at)
        }

        /** De combien le panneau ouvert a défilé, et de combien il peut le faire. */
        fun scroll() =
            scene.semanticsOwners
                .flatMap { all(it.rootSemanticsNode) }
                .firstNotNullOf { it.config.getOrNull(SemanticsProperties.VerticalScrollAxisRange) }
                .let { it.value() to it.maxValue() }

        /** Glisse le doigt vers le haut, au milieu de l'écran, de [points] points. */
        fun swipe(
            points: Float,
            width: Float,
            height: Float,
        ) {
            val from = Offset(width / 2, height * .7f) * px

            fun send(
                type: PointerEventType,
                at: Offset,
            ) {
                scene.send(type, at, PointerType.Touch)
                wait(.04f)
            }
            send(PointerEventType.Press, from)
            for (i in 1..10) send(PointerEventType.Move, from - Offset(0f, points * px * i / 10))
            send(PointerEventType.Release, from - Offset(0f, points * px))
        }

        /** Glisse le doigt sur le curseur [label], d'une part à l'autre de sa largeur, et de [down] points vers le bas. */
        fun slide(
            label: String,
            from: Float,
            to: Float,
            down: Float = 0f,
        ) {
            val rail =
                scene.semanticsOwners
                    .flatMap { all(it.rootSemanticsNode) }
                    .filter { it.config.getOrNull(SemanticsActions.SetProgress) != null && it.config.getOrNull(SemanticsProperties.ContentDescription)?.contains(label) == true }
                    // Le plus petit, comme dans [find] : le voile reprend ce que dit le curseur.
                    .map { it.boundsInRoot }
                    .minBy { it.width * it.height }
            assertTrue(rail.height / px >= 43.5f, "« $label » : ${rail.height / px} points de haut")

            fun at(step: Int) = Offset(rail.left + rail.width * (from + (to - from) * step / 10), rail.center.y + down * px * step / 10)

            fun send(
                type: PointerEventType,
                step: Int,
            ) {
                scene.send(type, at(step), PointerType.Touch)
                wait(.04f)
            }
            send(PointerEventType.Press, 0)
            // Un doigt se pose souvent un instant avant de glisser : plus longtemps ici qu'un appui long.
            wait(.8f)
            if (from != to || down != 0f) for (step in 1..10) send(PointerEventType.Move, step)
            send(PointerEventType.Release, 10)
        }

        /** Touche le bouton [label], là où il est vraiment. */
        fun press(label: String) {
            val at = find(label)
            assertTrue(at.height / px >= 43.5f, "« $label » : ${at.height / px} points de haut")
            for (type in listOf(PointerEventType.Press, PointerEventType.Release)) {
                scene.send(type, at.center, PointerType.Touch)
                wait(.04f)
            }
        }

        fun find(label: String): Rect {
            val nodes = scene.semanticsOwners.flatMap { all(it.rootSemanticsNode) }.filter { it.config.getOrNull(SemanticsActions.OnClick) != null }
            // Le plus petit : les voiles et les panneaux qui contiennent le bouton se touchent aussi.
            return nodes
                .filter { node -> all(node).any { n -> n.config.getOrNull(SemanticsProperties.Text)?.any { it.text.replace('\u00A0', ' ') == label } == true || n.config.getOrNull(SemanticsProperties.ContentDescription)?.contains(label) == true } }
                .map { it.boundsInRoot }
                .minBy { it.width * it.height }
        }

        private fun all(node: SemanticsNode): List<SemanticsNode> = listOf(node) + node.children.flatMap(::all)

        fun shot(step: String) {
            val folder = shots ?: return
            scene.save(folder.resolve("tel-$name-$step.png"))
        }

        override fun close() = scene.close()
    }

    @Test
    fun `on a phone, the margin keeps its buttons, and rules and settings share one panel`() {
        for (on in listOf(PhoneScreen(874f, 402f, 62f, 21f), PhoneScreen(667f, 375f, 0f, 0f))) {
            on.use {
                val table = on.app.families
                on.choose("Une table")
                on.choose("Le Valet")
                on.choose("Table complète")
                on.wait(1f)
                on.shot("regles")
                assertTrue(table.rulesOpen)
                // La première fois, les règles seules : rien n'y propose de repartir.
                on.press("J'ai compris")
                assertFalse(table.rulesOpen)
                on.press("Infos")
                on.wait(.2f)
                on.shot("infos")
                on.press("Son")
                on.wait(.2f)
                on.shot("reglages")
                on.slide("Volume général", .5f, .3f)
                on.shot("volume")
                assertEquals(
                    30f,
                    on.app.settings.general.level
                        .toFloat(),
                    2f,
                    "le curseur suit le doigt",
                )
                on.slide("Volume général", .7f, .7f)
                assertEquals(
                    70f,
                    on.app.settings.general.level
                        .toFloat(),
                    2f,
                    "toucher le rail y amène le curseur",
                )
                val chosen = on.app.settings.general.level
                on.slide("Volume général", .3f, .3f, down = 60f)
                assertEquals(chosen, on.app.settings.general.level, "un doigt qui descend fait défiler, il ne règle rien")
                on.press("Fermer")
                assertFalse(table.rulesOpen)
                on.wait(2.5f)
                on.shot("valet")
                on.wait(10f)
                on.shot("valet-muet")
                table.study(table.state.visible.maxBy { it.age })
                on.wait(1f)
                on.shot("carte")
                table.back()
                on.wait(.3f)
                on.press("Menu")
                on.wait(.5f)
                assertEquals(Screen.Menu, on.app.screen)
                on.choose("Une table")
                on.choose("Le Valet")
                on.choose("Table complète")
                on.wait(.2f)
                assertFalse(table.rulesOpen, "les règles du Valet sont connues")
                table.sit(8, TableRules(rival = Rival.Lady, spied = 2))
                assertTrue(table.rulesOpen, "celles de la Dame, pas encore")
                on.wait(.5f)
                on.shot("regles-dame-decouverte")
                on.press("J'ai compris")
                assertFalse(table.rulesOpen)
                on.press("Infos")
                on.wait(.5f)
                on.shot("regles-dame")
                // Sur le plus petit écran, ces règles ne tiennent pas : elles défilent sous les onglets, qui restent là.
                if (on.name == "se") {
                    val tab = on.find("Règles")
                    assertTrue(on.scroll().second > 0f)
                    on.swipe(150f, 667f, 375f)
                    on.wait(1f)
                    on.shot("regles-dame-bas")
                    assertEquals(on.scroll().second, on.scroll().first, "la fin des règles se lit")
                    assertEquals(tab, on.find("Règles"))
                    assertTrue(table.rulesOpen, "faire défiler ne ferme pas le panneau")
                }
                table.closeRules()
                on.wait(12f)
                on.shot("dame")
                val advisor = Advisor(table.game)
                var guard = 0
                while (!table.state.asking && guard++ < 60) table.perform(advisor.suggest(table.state) ?: Action.Draw)
                on.wait(2f)
                on.shot("dame-demande")
                guard = 0
                while (!table.state.over && guard++ < 400) advisor.suggest(table.state).let { if (it is Action.Ask) table.ask(it.card) else table.perform(it ?: Action.Draw) }
                on.wait(2.7f)
                on.shot("fin")
                on.app.openMenu()
                on.wait(.5f)
                on.choose("La collection")
                on.wait(.5f)
                on.app.collection.open(Member.of(13)!!)
                on.wait(1f)
                on.shot("collection")
                on.app.collection.open(Member.of(1)!!)
                on.wait(1f)
                on.shot("collection-longue")
            }
        }
    }

    @Test
    fun `on a phone, a battle is fought with the finger`() {
        val ready = { s: FamilySession -> s.state.battle != null && s.state.fighters.size == 5 }
        val skilled = played { s -> ready(s) && s.state.fighters.any { s.game.canFightWithSkill(s.state, it) } }
        // Les annonces les plus longues, sur le plus petit écran.
        val wordy =
            played { s ->
                ready(s) && s.state.battle!!
                    .claims
                    .count { it.age == 5 } >= 2
            }
        val notched = { PhoneScreen(874f, 402f, 62f, 21f) }
        val small = { PhoneScreen(667f, 375f, 0f, 0f) }
        for ((step, save, screen) in listOf(Triple("bataille", skilled, notched), Triple("bataille", skilled, small), Triple("annonces", wordy, small))) {
            FamilyStore(file("valet.properties")).store(save)
            screen().use { on ->
                val table = on.app.families
                on.choose("Une table")
                on.choose("Le Valet")
                on.choose("Reprendre la table")
                on.wait(12f)
                on.shot(step)
                for (who in table.state.fighters
                    .sortedBy { it.age }
                    .take(3)) {
                    table.toggleFighter(who)
                }
                on.wait(.3f)
                on.shot("$step-prete")
                on.press("Menteur !")
                assertTrue(table.accused != null, "« Menteur ! » se touche au doigt")
                on.wait(.3f)
                on.shot("$step-menteur")
                on.press("Se battre")
                on.wait(6f)
                on.wait(.5f)
                on.shot("$step-verdict")
                on.press("Continuer")
                on.wait(.5f)
                assertFalse(table.inBattle)
            }
        }
    }

    private val size = if (shots != null) 1.4f else .6f

    private fun finger() = Finger((MIN_WIDTH * size).toInt(), (MIN_HEIGHT * size).toInt(), size)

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

    private fun table(save: SavedTable): Finger {
        FamilyStore(file("valet.properties")).store(save)
        return finger().apply {
            choose("Une table")
            choose("Le Valet")
            choose("Reprendre la table")
            wait(1.5f)
        }
    }

    @Test
    fun `in the menu, holding describes a card and tapping opens it`() =
        finger().use { on ->
            val classic = Offset(620f, 420f)
            on.hold(classic, "menu") { assertEquals("Le classique", on.app.menu[on.app.menuIndex].label) }
            assertEquals(Screen.Menu, on.app.screen, "lever le doigt n'ouvre rien")
            on.tap(classic)
            assertEquals(Screen.Classic, on.app.screen)
        }

    @Test
    fun `at the table, holding opens a card, tapping plays it, dragging moves it`() {
        val save = played { s -> Advisor(s.game).suggest(s.state).let { it is Action.Move && it.to is Spot.Column && s.state.moves > 4 } }

        fun Finger.layout() = FamilyLayout(app.families.state, MIN_WIDTH, MIN_HEIGHT)
        table(save).use { on ->
            val table = on.app.families
            val before = table.state
            val move = Advisor(table.game).suggest(before) as Action.Move
            val card =
                on
                    .layout()
                    .places
                    .getValue(move.who)
                    .at + Offset(30f, 30f)
            val target = on.layout().outline(move.to, move.who) + Offset(CARD_WIDTH / 2, 60f)
            on.hold(card, "table", to = target) { assertEquals(move.who, table.album.opened) }
            assertEquals(before, table.state, "une fois la carte ouverte, le doigt ne joue rien")
            assertEquals(move.who, table.album.opened, "elle reste ouverte quand le doigt se lève")
            on.wait(.6f)
            on.shot("table-carte")
            on.tap(Offset(12f, 12f))
            assertNull(table.album.opened, "toucher à côté la referme")
            assertEquals(before, table.state)
            on.wait(.3f)
            on.drag(card, target)
            assertEquals(before.moves + 1, table.state.moves)
            table.undo()
            on.wait(.5f)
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
    fun `holding a bolt opens its card, tapping it uses the skill`() {
        val save = played { s -> s.state.battle == null && s.state.visible.any { it.age == 5 && s.game.skillReady(s.state, it) } }
        table(save).use { on ->
            val table = on.app.families
            val wise = table.state.visible.first { it.age == 5 && table.game.skillReady(table.state, it) }
            val bolt = FamilyLayout(table.state, MIN_WIDTH, MIN_HEIGHT).places.getValue(wise).at + FamilyLayout.BADGE
            on.hold(bolt, "eclair") { assertEquals(wise, table.album.opened) }
            assertFalse(wise in table.state.asleep)
            table.back()
            on.wait(.3f)
            assertNull(table.album.opened)
            on.tap(bolt)
            assertTrue(wise in table.state.asleep)
        }
    }

    @Test
    fun `in a battle, holding opens a card without placing it`() {
        val save = played { s -> s.state.battle != null && s.state.fighters.size == 5 && s.state.fighters.let { s.game.canFightWithSkill(s.state, it[2]) } }
        table(save).use { on ->
            val table = on.app.families
            val middle = Offset(MIN_WIDTH / 2, MIN_HEIGHT - 30)
            on.hold(middle, "bataille") { assertEquals(table.state.fighters[2], table.album.opened) }
            assertTrue(table.lanes.all { it == null })
            table.back()
            on.wait(.3f)
            on.tap(middle)
            assertEquals(table.state.fighters[2], table.lanes[0])
        }
    }

    @Test
    fun `on the map, holding tells what awaits, near or far, and tapping goes there`() {
        JourneyStore(file("aventure.properties")).store(SavedJourney(Journey(1, sprung = true)))
        finger().use { on ->
            on.choose("L'aventure")
            on.choose("Reprendre l'aventure")
            on.wait(.5f)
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

    /** La carte de l'aventure et ses panneaux, à la taille du téléphone. */
    @Test
    fun `on a phone, the adventure is read and walked with the finger`() {
        fun journey(
            vararg path: Place,
            change: Journey.() -> Journey = { this },
        ) = Journey(7, path = path.toList(), sprung = true, drawn = false).change()
        val scenes =
            listOf(
                "depart" to journey(),
                "bal" to journey(Place.FrontLeft) { copy(act = Act.Salons) },
                "table" to journey(Place.FrontLeft) { copy(settled = false, coins = 13, passes = 2) },
                "trone" to journey(Place.FrontLeft, Place.Middle, Place.BackLeft) { copy(coins = 13, passes = 2) },
                "peintre" to journey(Place.FrontLeft, Place.MiddleLeft) { copy(settled = false) },
                "marchand" to journey(Place.FrontLeft, Place.MiddleLeft, Place.BackLeft) { copy(settled = false, coins = 16, candles = 2, passes = 1) },
                "rencontre" to journey(Place.FrontRight) { copy(settled = false, coins = 5) },
                "abandon" to journey(Place.FrontLeft) { copy(settled = false) },
                "fin" to journey(Place.FrontLeft) { copy(settled = false, candles = 1) },
                "salons" to journey(Place.FrontRight) { copy(settled = false, coins = 5, act = Act.Salons) },
            )
        for (phone in listOf({ PhoneScreen(874f, 402f, 62f, 21f) }, { PhoneScreen(667f, 375f, 0f, 0f) })) {
            for ((name, journey) in scenes) {
                JourneyStore(file("aventure.properties")).store(SavedJourney(journey))
                phone().use { on ->
                    val play = on.app.journey
                    on.choose("L'aventure")
                    on.choose("Reprendre l'aventure")

                    fun settle() {
                        var guard = 0
                        while (play.cue != null) {
                            check(guard++ < 600)
                            on.wait(.1f)
                        }
                        on.wait(.6f)
                    }
                    settle()
                    val size = if (on.name == "ilot") Offset(874f, 402f) else Offset(667f, 375f)

                    fun spot(place: Place) = on.stage(size) { Garden.camera(play.show).project(Spot3(place.site.x, place.site.height, place.site.z)) }
                    when (name) {
                        // Rester posé renseigne ; toucher y va.
                        "depart" -> {
                            on.shot("aventure-depart")
                            on.hold(spot(Place.FrontLeft), "aventure-estrade") { assertEquals(Place.FrontLeft, play.show.focus) }
                            on.hold(spot(Place.Throne), "aventure-duel") { assertEquals(Place.Throne, play.show.glimpse) }
                            assertTrue(play.journey.path.isEmpty())
                            on.press("Retour")
                            on.wait(.5f)
                            assertEquals(Screen.Menu, on.app.screen)
                            return@use
                        }

                        // « Jouer » se presse comme un bouton ; une table commencée s'abandonne, en deux fois.
                        "abandon" -> {
                            on.tap(on.stage(size) { Garden.camera(play.show).project(Spot3(Place.FrontLeft.site.x, Place.FrontLeft.site.height + 1.95f, Place.FrontLeft.site.z)) - Offset(0f, 18f) })
                            settle()
                            assertTrue(play.seated, "l'étiquette mène à la table")
                            play.table.closeRules()
                            play.table.draw()
                            play.table.back()
                            settle()
                            on.press("Abandonner")
                            on.wait(.1f)
                            on.shot("aventure-abandon")
                            on.press("Sûr ? −1 bougie")
                            settle()
                            assertEquals(2, play.journey.candles)
                            return@use
                        }

                        "fin" -> {
                            play.confirm()
                            settle()
                            play.table.closeRules()
                            play.table.draw()
                            play.table.back()
                            settle()
                            play.giveUp()
                            play.giveUp()
                            settle()
                        }

                        "marchand" -> {
                            on.press("Un passe-droit")
                            assertEquals(2, play.journey.passes)
                        }
                    }
                    on.shot("aventure-$name")
                    when (name) {
                        "rencontre" -> {
                            on.press("Admirer la tante")
                            on.wait(.1f)
                            on.shot("aventure-reponse")
                            on.press("Continuer")
                        }

                        "marchand" -> {
                            on.press("Repartir")
                        }

                        "peintre" -> {
                            on.press("Réveiller le grand-parent")
                        }
                    }
                }
            }
        }
    }

    /** Le menu : une carte se touche, son panneau se lit, et « Retour » ramène aux cartes. */
    @Test
    fun `on a phone, every card of the menu opens and comes back`() {
        for (phone in listOf({ PhoneScreen(874f, 402f, 62f, 21f) }, { PhoneScreen(667f, 375f, 0f, 0f) })) {
            JourneyStore(file("aventure.properties")).store(SavedJourney(Journey(7, path = listOf(Place.FrontLeft), sprung = true, drawn = false)))
            phone().use { on ->
                on.shot("menu")
                for ((card, screen, option) in listOf(
                    Triple("L'aventure", Screen.Adventure, "Reprendre l'aventure"),
                    Triple("Le classique", Screen.Classic, "Pioche 3"),
                    Triple("Réglages", Screen.Settings, null),
                )) {
                    on.press(card)
                    on.wait(1f)
                    assertEquals(screen, on.app.screen)
                    if (option != null) assertTrue(on.app.menu.any { it.label == option })
                    on.shot("menu-${screen.name}")
                    on.press("Retour")
                    on.wait(1f)
                    assertEquals(Screen.Menu, on.app.screen)
                }
                on.press("Une table")
                on.wait(1f)
                on.shot("menu-adversaires")
                on.press("La Dame")
                on.wait(1f)
                assertEquals(Screen.Rival, on.app.screen)
                on.shot("menu-dame")
                on.press("Retour")
                on.press("Retour")
                assertEquals(Screen.Menu, on.app.screen)
            }
        }
    }

    /** La collection : ses cartes défilent au doigt, se touchent, et leurs onglets restent là. */
    @Test
    fun `on a phone, the collection scrolls under its tabs`() {
        for (phone in listOf({ PhoneScreen(874f, 402f, 62f, 21f) }, { PhoneScreen(667f, 375f, 0f, 0f) })) {
            phone().use { on ->
                val collection = on.app.collection
                val size = if (on.name == "ilot") Offset(874f, 402f) else Offset(667f, 375f)

                fun card(
                    family: Family,
                    age: Int,
                ) = on.stage(size) { slot(Member(family, age), collection.tab, phone = true).let { Offset(it.x + it.width / 2, it.y + it.height / 2) } } - Offset(0f, on.scroll().first)
                on.choose("La collection")
                on.wait(1f)
                on.shot("collection")
                on.hold(card(Family.Knight, 3), "collection-doigt") {
                    assertTrue(collection.pointing)
                    assertEquals(Member(Family.Knight, 3), collection.focused)
                }
                assertFalse(collection.pointing)
                assertNull(collection.opened, "lever le doigt n'ouvre rien")
                repeat(3) { on.swipe(160f, size.x, size.y) }
                on.wait(1f)
                on.shot("collection-bas")
                assertNull(collection.opened, "glisser n'ouvre rien")
                assertEquals(on.scroll().second, on.scroll().first, "on arrive en bas")
                on.tap(card(Family.Puppet, 6))
                on.wait(1f)
                assertEquals(Member(Family.Puppet, 6), collection.opened)
                on.shot("collection-ouverte")
                // La carte refermée est encore à l'écran, même si l'on en a feuilleté d'autres.
                on.press("Suivante")
                on.press("Fermer")
                on.wait(1.5f)
                assertEquals(0f, on.scroll().first)
                on.press("Chevaliers")
                on.wait(1.5f)
                on.shot("collection-famille")
                on.press("Toutes")
                on.wait(1f)
                on.press("Retour")
                assertEquals(Screen.Menu, on.app.screen)
            }
        }
    }

    /** Le classique : la marge s'élargit avec ses textes, et le son se règle sans quitter la partie. */
    @Test
    fun `on a phone, the classic is played with the finger and its sound settled`() {
        val game = gameFor(1)
        val session =
            (1L..500L).firstNotNullOf { seed ->
                Session(game, seed).takeIf { session ->
                    while (game.autoFinish(session.state) == null) session.play(game.hint(session.state) ?: break)
                    game.autoFinish(session.state) != null
                }
            }
        for (phone in listOf({ PhoneScreen(874f, 402f, 62f, 21f) }, { PhoneScreen(667f, 375f, 0f, 0f) })) {
            SaveStore(file("save.properties")).store(SavedGame(session.seed, moves = session.encodeMoves()))
            phone().use { on ->
                on.app.resume()
                on.wait(2.5f)
                on.shot("classique-finir")
                on.press("Annuler")
                on.wait(.5f)
                on.press("Nouvelle partie")
                on.wait(.3f)
                on.shot("classique-nouvelle")
                on.press("Pioche 3")
                on.wait(2.5f)
                on.shot("classique")
                on.press("Indice")
                on.wait(.2f)
                on.press("Réglages")
                on.wait(.3f)
                on.press("Son")
                on.wait(.2f)
                on.shot("classique-reglages")
                on.slide("Volume général", .8f, .3f)
                assertTrue(on.app.settings.general.level in 25..35, "le son est à ${on.app.settings.general.level}")
                on.press("Fermer")
                assertNull(on.app.dialog)
                on.press("Menu")
                assertEquals(Screen.Menu, on.app.screen)
                assertTrue(on.app.canResume, "la partie attend")
            }
        }
    }

    /** Gagne la table contre le Valet, en dénonçant toujours le bon mensonge. */
    private fun win(table: FamilyController) {
        table.closeRules()
        val advisor = Advisor(table.game)
        var guard = 0
        while (!table.state.over && guard++ < 400) {
            val battle = table.state.battle
            if (battle == null) {
                table.perform(advisor.suggest(table.state) ?: Action.Draw)
            } else {
                table.state.fighters
                    .sortedByDescending { it.age }
                    .take(3)
                    .forEach(table::toggleFighter)
                table.accuse(battle.lie)
                table.fight()
                repeat(4) { table.unveilNext() }
                table.closeVerdict()
            }
        }
        assertTrue(table.state.won)
    }

    /** Les répliques, du lever de rideau au changement de décor : chaque bulle se photographie pendant qu'elle s'écrit. */
    @Test
    fun `on a phone, what the hosts say fits the screen`() {
        for (phone in listOf({ PhoneScreen(874f, 402f, 62f, 21f) }, { PhoneScreen(667f, 375f, 0f, 0f) })) {
            for ((name, journey) in listOf("lever" to null, "decor" to Journey(7, path = listOf(Place.FrontLeft, Place.Middle, Place.BackLeft, Place.Throne), settled = false, sprung = true, drawn = false))) {
                Files.deleteIfExists(folder.resolve("aventure.properties"))
                journey?.let { JourneyStore(file("aventure.properties")).store(SavedJourney(it)) }
                phone().use { on ->
                    val play = on.app.journey
                    on.choose("L'aventure")
                    if (journey != null) {
                        on.choose("Reprendre l'aventure")
                    } else if (play.cue == null) {
                        play.start(7)
                    }
                    // Le décor ne change qu'une fois le duel gagné.
                    if (journey != null) {
                        play.confirm()
                        while (play.cue != null) on.wait(.1f)
                        win(play.table)
                        play.table.confirm()
                    }
                    val said = mutableListOf<String>()
                    var guard = 0
                    while (play.cue != null) {
                        check(guard++ < 1200)
                        on.wait(.1f)
                        val says = play.says ?: continue
                        if (said.lastOrNull() == says) continue
                        on.wait(1.2f)
                        on.shot("dit-$name-${said.size}")
                        said += says
                    }
                    assertTrue(said.isNotEmpty(), "$name : personne ne parle")
                }
            }
        }
    }

    @Test
    fun `in the classic, holding shows where cards go and tapping plays them`() {
        val game = gameFor(1)
        val (seed, move) = (1L..500L).firstNotNullOf { seed -> (game.hint(game.deal(seed)) as? Move.Transfer)?.takeIf { it.to is Pile.Tableau }?.let { seed to it } }
        SaveStore(file("save.properties")).store(SavedGame(seed = seed, drawCount = 1))
        val unit = 2
        Finger(496 * unit, 312 * unit, unit.toFloat()).use { on ->
            on.app.resume()
            on.wait(2.5f)
            val layout = on.app.layout!!
            val index = on.app.state[move.from].size - move.count
            val card = layout.card(move.from, index) + Offset(CARD_W / 2f, 4f) + Offset(ClassicTable.FELT_LEFT.toFloat(), ClassicTable.FELT_TOP.toFloat())
            val before = on.app.state
            on.hold(card, "classique") { assertTrue(move.to in on.app.stage.dropTargets) }
            assertEquals(before, on.app.state)
            assertTrue(
                on.app.stage.dropTargets
                    .isEmpty(),
            )
            on.tap(card)
            assertEquals(before.moves + 1, on.app.state.moves)
        }
    }

    @Test
    fun `in the collection, holding names a card and tapping opens it`() =
        finger().use { on ->
            on.choose("La collection")
            on.wait(1f)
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
    fun `the rules announce the gesture`() =
        finger().use { on ->
            on.choose("Une table")
            on.choose("Le Valet")
            on.choose("Table complète")
            on.wait(1f)
            on.shot("regles")
            assertTrue(on.app.families.rulesOpen)
            on.app.families.closeRules()
            on.wait(.1f)
            on.app.families.sit(8, TableRules(rival = Rival.Lady, spied = 2))
            on.app.families.openRules()
            on.wait(1f)
            on.shot("regles-dame")
        }
}
