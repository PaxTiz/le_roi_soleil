package solitaire.app

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventType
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
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import solitaire.app.families.LocalLively
import solitaire.app.journey.JourneyStore
import solitaire.app.journey.SavedJourney
import solitaire.app.kit.Setting
import solitaire.app.settings.Command
import solitaire.app.settings.Keys
import solitaire.app.settings.SavedSettings
import solitaire.app.settings.Scale
import solitaire.app.settings.SettingsStore
import solitaire.app.settings.Speed
import solitaire.app.ui.App
import solitaire.engine.families.FamilyGame
import solitaire.engine.families.Journey
import solitaire.engine.families.Place
import solitaire.engine.families.Rival
import solitaire.engine.families.Stop
import solitaire.engine.families.TableRules

private val shots = System.getenv("SOLITAIRE_SHOTS")?.let(Path::of)?.resolve("reglages")

/** Les réglages : ce que chaque appareil en montre, ce qu'ils changent vraiment, et ce qui s'enregistre. */
class SettingsTest {
    private val folder = Files.createTempDirectory("reglages")

    private fun file(name: String) = PropertiesFile(folder.resolve(name))

    private val store = SettingsStore(file("reglages.properties"), file("save.properties"))

    private class FakeWindow : GameWindow {
        override var full = false
        override var width = 1240
        override var height = 780
        override val mostWidth = 1512
        override val mostHeight = 950

        override fun fill(on: Boolean) {
            full = on
        }

        override fun resize(
            width: Int,
            height: Int,
        ) {
            this.width = width
            this.height = height
        }
    }

    /** Un écran, en points. Sans [window], un téléphone ou une tablette : ni clavier, ni fenêtre. */
    private inner class Play(
        width: Float = 1240f,
        height: Float = 780f,
        val window: FakeWindow? = FakeWindow(),
        side: Float = 0f,
        floor: Float = 0f,
    ) : AutoCloseable {
        private val px = if (window == null) 2f else 1f
        val app = GameController(SaveStore(file("save.properties")), Sound(available = false), keyboard = window != null, window = window)
        val settings = app.settings
        private val scene =
            OffScreen((width * px).toInt(), (height * px).toInt(), Density(px)) {
                CompositionLocalProvider(LocalLively provides false) {
                    App(app, WindowInsets((side * px).toInt(), 0, (side * px).toInt(), (floor * px).toInt()), DisplayShape(emptyList(), 0f))
                }
            }

        init {
            wait(.5f)
        }

        fun wait(seconds: Float) = scene.wait(seconds)

        fun choose(label: String) {
            app.selectMenu(app.menu.indexOfFirst { it.label == label }.also { check(it >= 0) { label } })
            app.activateMenu()
            wait(.1f)
        }

        fun tab(label: String) {
            settings.select(settings.labels.indexOf(label).also { check(it >= 0) { "$label absent de ${settings.labels}" } })
            wait(.1f)
        }

        val labels get() = settings.rows.map { it.label }

        fun row(label: String) = settings.rows.first { it.label == label }

        fun pick(
            label: String,
            option: String,
        ) = (row(label) as Setting.Pick).let { it.choose(it.options.indexOf(option)) }

        private fun all(node: SemanticsNode): List<SemanticsNode> = listOf(node) + node.children.flatMap(::all)

        /** Le milieu du plus petit élément à toucher qui porte ce nom. */
        private fun find(label: String): Offset =
            scene.semanticsOwners
                .flatMap { all(it.rootSemanticsNode) }
                .filter { it.config.getOrNull(SemanticsActions.OnClick) != null }
                .filter { node -> all(node).any { n -> n.config.getOrNull(SemanticsProperties.Text)?.any { it.text == label } == true || n.config.getOrNull(SemanticsProperties.ContentDescription)?.contains(label) == true } }
                .map { it.boundsInRoot }
                .minBy { it.width * it.height }
                .center

        fun click(label: String) {
            val at = find(label)
            for (type in listOf(PointerEventType.Move, PointerEventType.Press, PointerEventType.Release)) {
                scene.send(type, at)
                wait(.05f)
            }
        }

        fun shot(name: String) {
            val folder = shots ?: return
            scene.save(folder.resolve("$name.png"))
        }

        override fun close() = scene.close()
    }

    @Test
    fun `each device only shows what it can do`() {
        Play().use { on ->
            on.choose("Réglages")
            on.wait(1f)
            assertEquals(listOf("Affichage", "Son", "Commandes", "Autre"), on.settings.labels)
            on.tab("Son")
            assertEquals(listOf("Volume général", "Musique", "Bruitages", "Voix", "Couper la musique en arrière-plan"), on.labels)
            for (tab in on.settings.labels) {
                on.tab(tab)
                on.shot("menu-$tab")
            }
            on.tab("Affichage")
            assertEquals(listOf("Mode fenêtré", "Taille de la fenêtre", "Échelle de l'interface", "Vitesse des animations", "Mouvements réduits", "Économie d'énergie"), on.labels)
            on.click("Mode fenêtré")
            assertTrue(on.window!!.full)
            assertFalse("Taille de la fenêtre" in on.labels, "en plein écran, elle n'a pas de taille")
            on.click("Mode fenêtré")
            on.click("Plus grande")
            assertEquals(1440, on.window.width)
            on.click("Plus grande")
            assertEquals(1440, on.window.width, "la suivante ne tient pas sur l'écran")
            on.window.width = 1436
            on.click("Plus petite")
            assertEquals(1240, on.window.width, "quelques pixels d'écart ne changent pas la suivante")
            on.tab("Autre")
            on.click("Licence de Lexend")
            on.wait(.1f)
            on.shot("menu-licence")
            on.app.back()
            assertNull(on.settings.page)
            assertEquals(Screen.Settings, on.app.screen, "revenir ferme les pages avant l'écran")
        }
        Play(874f, 402f, null, 62f, 21f).use { on ->
            on.choose("Réglages")
            on.wait(1f)
            assertEquals(listOf("Affichage", "Son", "Autre"), on.settings.labels)
            for (tab in on.settings.labels) {
                on.tab(tab)
                on.shot("tel-$tab")
            }
            on.tab("Affichage")
            assertEquals(listOf("Échelle de l'interface", "Côté des commandes", "Vitesse des animations", "Mouvements réduits", "Économie d'énergie"), on.labels)
            on.tab("Autre")
            assertEquals("Remettre à zéro", on.labels.first())
            on.tab("Son")
            assertFalse("Couper la musique en arrière-plan" in on.labels, "sur mobile, elle se tait toujours")
        }
    }

    @Test
    fun `everything is kept, and the old volumes are not lost`() {
        file("save.properties").write(mapOf("volume" to "35", "musicOn" to "false", "record" to "120"))
        Play().use { on ->
            assertEquals(35, on.settings.general.level)
            assertEquals(0, on.settings.music.level)
            on.app.startNewGame(1)
            assertEquals(35, store.load().volume, "le classique qui s'enregistre n'efface pas les volumes")
            on.app.openMenu()
            on.choose("Réglages")
            on.tab("Affichage")
            on.pick("Échelle de l'interface", "Grande")
            on.row("Mouvements réduits").press()
            on.row("Économie d'énergie").press()
            on.pick("Vitesse des animations", "Vive")
            val kept = store.load()
            assertEquals(listOf(Scale.Large, true, true, Speed.Fast), listOf(kept.scale, kept.calm, kept.thrifty, kept.speed))
        }
        Play().use { on ->
            assertTrue(on.settings.motion.calm && on.settings.thrifty)
            assertEquals(Speed.Fast.factor, on.settings.motion.speed)
            assertEquals(120, on.app.record)
        }
    }

    @Test
    fun `a key can be changed, and two commands never share one`() {
        val keys = Keys()
        keys.bind(Command.Hint, "Z")
        assertEquals(Command.Hint, keys.command("Z"))
        assertEquals(Command.Undo, keys.command("H"), "l'autre commande reçoit l'ancienne touche")
        assertTrue(Keys(mapOf(Command.Hint to "Z")).changed.isEmpty(), "une sauvegarde où deux commandes partagent une touche est ignorée")

        Play().use { on ->
            on.choose("Réglages")
            on.tab("Commandes")
            // Plus bas que le panneau : la ligne désignée vient d'elle-même à l'écran.
            while (on.settings.rows[on.settings.index].label != "Indice") on.app.press(Command.Down)
            on.wait(1f)
            on.click("H")
            on.shot("touche-attendue")
            assertEquals(Command.Hint, on.settings.listening)
            assertTrue(on.app.press("K"))
            on.wait(.1f)
            on.shot("touche-changee")
            assertEquals(mapOf(Command.Hint to "K"), store.load().keys)
            on.click("K")
            on.app.press("escape")
            assertNull(on.settings.listening)
            assertEquals("K", on.settings.keys.label(Command.Hint), "Échap renonce")
            assertEquals(Screen.Settings, on.app.screen)
            on.app.press("escape")
            on.app.startNewGame(1)
            on.wait(2f)
            on.app.press("H")
            assertNull(on.app.stage.hint)
            on.app.press("K")
            assertTrue(on.app.stage.hint != null || on.app.noHint, "la nouvelle touche demande un indice")
            on.shot("classique-touche")
            on.app.press("R")
            on.wait(.1f)
            on.shot("classique-reglages")
            assertEquals(Dialog.Settings, on.app.dialog)
            on.tab("Commandes")
            on.row("Touches d'origine").press()
            assertTrue(store.load().keys.isEmpty())
            on.app.press("R")
            assertNull(on.app.dialog)
        }
    }

    @Test
    fun `the keyboard reaches every row, in the menu as at a table`() {
        Play().use { on ->
            on.app.families.start(allSkills = true, rival = Rival.Valet)
            on.choose("Une table")
            on.choose("Le Valet")
            on.choose("Reprendre la table")
            on.app.families.closeRules()
            on.wait(1f)
            on.shot("table")
            on.app.press(Command.Infos)
            on.wait(.1f)
            on.shot("table-regles")
            assertTrue(on.settings.reading)
            on.app.press(Command.NextTab)
            on.wait(.1f)
            on.shot("table-affichage")
            repeat(4) { on.app.press(Command.Down) }
            assertEquals("Mouvements réduits", on.settings.rows[on.settings.index].label)
            on.app.press(Command.Confirm)
            assertTrue(on.settings.motion.calm)
            on.app.press(Command.Left)
            assertFalse(on.settings.motion.calm)
            on.app.press(Command.NextTab)
            on.app.press(Command.NextTab)
            on.wait(.1f)
            assertTrue(on.settings.rows.first() is Setting.Heading)
            on.app.press(Command.Down)
            assertEquals("Haut", on.settings.rows[on.settings.index].label, "un titre ne se désigne pas")
            on.app.press(Command.Right)
            assertEquals("Piocher", on.settings.rows[on.settings.index].label, "à la même hauteur, dans l'autre colonne")
            on.app.press(Command.Left)
            assertEquals("Haut", on.settings.rows[on.settings.index].label)
            on.shot("table-commandes")
            on.app.press(Command.NextTab)
            on.wait(.1f)
            on.shot("table-autre")
            assertFalse("Remettre à zéro" in on.labels)
            on.app.press(Command.Back)
            assertFalse(on.app.families.rulesOpen)
        }
    }

    @Test
    fun `starting over forgets the games, not the settings`() {
        JourneyStore(file("aventure.properties")).store(SavedJourney(Journey(7, path = listOf(Place.FrontLeft), sprung = true, drawn = false), skills = setOf(2, 4, 6)))
        SaveStore(file("save.properties")).store(SavedGame(3, record = 500))
        Play().use { on ->
            on.app.families.start(allSkills = true, rival = Rival.Lady)
            on.choose("Réglages")
            on.tab("Son")
            on.row("Volume général").nudge(-1)
            on.tab("Autre")
            on.click("Remettre à zéro")
            on.wait(.1f)
            on.shot("remise-a-zero")
            assertTrue(on.app.journey.canResume, "rien n'est effacé avant d'avoir confirmé")
            on.click("Tout effacer")
            assertNull(on.settings.page)
            assertFalse(on.app.journey.canResume || on.app.families.canResume || on.app.canResume)
            assertEquals(0, on.app.record)
        }
        Play().use { on ->
            assertFalse(on.app.journey.canResume || on.app.families.canResume || on.app.canResume)
            assertEquals(0, on.app.record)
            assertEquals(75, on.settings.general.level)
            assertEquals(FamilyGame.FIRST_SKILLS, JourneyStore(file("aventure.properties")).load().skills)
        }
    }

    /** Les textes grossis puis réduits, et la marge à droite, sur les écrans où l'on joue. */
    @Test
    fun `large and small text, and buttons on the right, still fit`() {
        store.store(SavedSettings(scale = Scale.Large, rightSide = true))

        fun visit(
            name: String,
            play: Play,
        ) = play.use { on ->
            on.shot("$name-menu")
            on.choose("Réglages")
            on.wait(1f)
            on.shot("$name-affichage")
            on.tab("Son")
            on.shot("$name-son")
            on.app.back()
            for (rival in Rival.entries) {
                on.app.openMenu()
                on.choose("Une table")
                on.choose(if (rival == Rival.Lady) "La Dame" else "Le Valet")
                on.choose("Table complète")
                on.app.families.closeRules()
                on.wait(3f)
                on.shot("$name-$rival")
            }
            val table = on.app.families
            table.sit(4, TableRules())
            var guard = 0
            while (table.state.battle == null && guard++ < 400) table.draw()
            if (table.state.battle != null) {
                on.wait(3f)
                on.shot("$name-bataille")
            }
            table.openRules()
            on.wait(.2f)
            on.shot("$name-infos")
            table.closeRules()
            on.app.openMenu()
            on.choose("Le classique")
            on.choose("Pioche 3")
            on.wait(2f)
            on.shot("$name-classique")
            on.app.openMenu()
            on.choose("La collection")
            on.wait(1f)
            on.shot("$name-collection")
            on.app.collection.open()
            on.wait(1f)
            on.shot("$name-carte")
            on.app.collection.close()
        }
        visit("grand", Play())
        visit("ilot", Play(874f, 402f, null, 62f, 21f))
        visit("se", Play(667f, 375f, null))
        visit("ipad", Play(1376f, 1032f, null, floor = 20f))
        store.store(SavedSettings(scale = Scale.Small))
        visit("petit", Play())
        visit("petit-se", Play(667f, 375f, null))
    }

    /** L'aventure, calme : on s'assoit et on se lève en fondu. Et ses réglages s'ouvrent sur la carte. */
    @Test
    fun `reduced motion replaces the dives with fades`() {
        store.store(SavedSettings(calm = true))
        Play().use { on ->
            val journey = on.app.journey
            on.choose("L'aventure")
            journey.start((1L..99L).first { Journey(it).stop(Place.FrontLeft) == Stop.Table })

            fun perform() {
                var guard = 0
                while (journey.cue != null) {
                    check(guard++ < 4000) { "${journey.cue} ne finit pas" }
                    on.wait(.017f)
                    assertTrue(journey.show.dive == 0f || journey.show.dive == 1f, "la caméra ne plonge pas")
                    assertEquals(0f, journey.show.close)
                }
            }
            perform()
            on.wait(.2f)
            on.shot("calme-jardins")
            on.click("Réglages")
            on.wait(.1f)
            on.shot("calme-reglages")
            assertTrue(journey.settingsOpen)
            assertFalse(journey.waiting && !journey.settingsOpen)
            on.app.press(Command.Back)
            assertFalse(journey.settingsOpen)
            assertEquals(Screen.Journey, on.app.screen)
            journey.choose(Place.FrontLeft)
            perform()
            assertTrue(journey.seated)
            assertEquals(0f, journey.show.fade)
            on.wait(.2f)
            on.shot("calme-table")
            journey.leaveTable(true)
            perform()
            assertFalse(journey.seated)
            assertNotNull(journey.journey)
            on.shot("calme-debout")
        }
    }
}
