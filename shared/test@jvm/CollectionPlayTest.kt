package solitaire.app

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.PointerKeyboardModifiers
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.scene.ComposeScenePointer
import androidx.compose.ui.unit.Density
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.writeBytes
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.jetbrains.skia.EncodedImageFormat
import solitaire.app.collection.CollectionWords
import solitaire.app.collection.Spin
import solitaire.app.collection.TAB_WIDTH
import solitaire.app.collection.VIEW_CENTER
import solitaire.app.collection.slot
import solitaire.app.families.MIN_HEIGHT
import solitaire.app.families.MIN_WIDTH
import solitaire.app.ui.App
import solitaire.engine.families.Family
import solitaire.engine.families.Member

private val shots = System.getenv("SOLITAIRE_SHOTS")?.let(Path::of)
private val SCALE = if (shots != null) 1.6f else 0.6f

/** Feuillette la collection dans la vraie interface, rendue hors écran. */
class CollectionPlayTest {
    private val folder = Files.createTempDirectory("collection")
    private val app = GameController(SaveStore(PropertiesFile(folder.resolve("save.properties"))), Sound(available = false))
    private val collection get() = app.collection
    private val scene = ImageComposeScene((MIN_WIDTH * SCALE).toInt(), (MIN_HEIGHT * SCALE).toInt(), Density(1f)) { App(app) }
    private var time = 0L

    private fun wait(seconds: Float) = repeat((seconds * 60).toInt()) { scene.render(time); time += 16_666_667 }

    private fun shot(name: String) {
        val folder = shots ?: return
        folder.createDirectories()
        folder.resolve("$name.png").writeBytes(scene.render(time).encodeToData(EncodedImageFormat.PNG)!!.bytes)
    }

    private fun send(type: PointerEventType, at: Offset, scroll: Offset = Offset.Zero, shift: Boolean = false) {
        scene.sendPointerEvent(type, at * SCALE, scrollDelta = scroll, timeMillis = time / 1_000_000, keyboardModifiers = PointerKeyboardModifiers(isShiftPressed = shift))
        wait(0.03f)
    }

    private fun click(at: Offset) {
        send(PointerEventType.Move, at)
        send(PointerEventType.Press, at)
        send(PointerEventType.Release, at)
    }

    private fun drag(from: Offset, to: Offset, shift: Boolean = false) {
        send(PointerEventType.Move, from)
        send(PointerEventType.Press, from, shift = shift)
        for (i in 1..10) send(PointerEventType.Move, from + (to - from) * (i / 10f), shift = shift)
        send(PointerEventType.Release, to, shift = shift)
    }

    private fun center(who: Member, tab: Int) = slot(who, tab).let { Offset(it.x + it.width / 2, it.y + it.height / 2) }

    private fun tab(index: Int) = Offset(MIN_WIDTH / 2 + (index - 2) * TAB_WIDTH, 122f)

    @Test
    fun `the collection shows every card, and a card can be turned in every direction`() {
        wait(0.1f)
        // Comme sur téléphone : sans moyen de quitter, pas de carte « Quitter ».
        assertEquals(listOf("L'aventure", "Une table", "Le classique", "La collection", "Réglages"), app.menu.map { it.label })
        wait(1f); shot("c0-menu")
        app.selectMenu(3)
        app.activateMenu()
        wait(0.6f)
        assertEquals(Screen.Collection, app.screen)
        assertEquals(24, collection.shown.size)
        assertEquals(24, Member.all.map(CollectionWords::title).distinct().size, "un titre par carte")
        assertTrue(Member.all.all { CollectionWords.story(it).length in 40..160 }, "une histoire courte par carte")
        shot("c1-toutes")

        click(tab(4))
        assertEquals(Family.Robot, collection.family)
        click(tab(1))
        wait(1f); shot("c2-pirates")
        assertEquals(Family.Pirate, collection.family)
        assertTrue(collection.shown.all { it.family == Family.Pirate })

        val teen = Member(Family.Pirate, 3)
        send(PointerEventType.Move, center(teen, 1))
        assertEquals(teen, collection.focused, "le survol désigne la carte")
        click(center(teen, 1))
        assertEquals(teen, collection.opened)
        wait(0.2f); shot("c3-retournement")
        wait(0.8f); shot("c4-ouverte")
        assertTrue(abs(collection.spin.w) > 0.999f, "la carte s'est retournée face visible")

        drag(VIEW_CENTER, VIEW_CENTER + Offset(170f, 60f))
        wait(0.1f); shot("c5-tournee")
        assertNotEquals(Spin.Straight, collection.spin)
        drag(VIEW_CENTER + Offset(0f, -200f), VIEW_CENTER + Offset(200f, 0f), shift = true)
        send(PointerEventType.Scroll, VIEW_CENTER + Offset(0f, -150f), scroll = Offset(0f, -6f))
        assertTrue(collection.zoom > 1.5f, "la molette grossit")
        wait(0.3f); shot("c6-zoom")

        collection.straighten()
        wait(1f)
        assertTrue(abs(collection.spin.w) > 0.999f)
        assertEquals(1f, collection.zoom, 1e-3f)

        collection.move(1, 0)
        assertEquals(Member(Family.Pirate, 4), collection.opened)
        click(Offset(60f, 60f))
        assertNull(collection.opened, "un clic à côté de la carte la referme")
        collection.back()
        assertEquals(Screen.Menu, app.screen)
        assertEquals(3, app.menuIndex, "la carte de la collection reste choisie")
    }

    /** Deux doigts s'écartent et tournent : la carte grossit et pivote à plat, sans se retourner ni se refermer. */
    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    @Test
    fun `two fingers zoom and turn the open card`() {
        val collection = app.collection
        app.selectMenu(3); app.activateMenu()
        collection.open(Member(Family.Pirate, 1))
        wait(1.5f)
        val center = Offset(VIEW_CENTER.x, VIEW_CENTER.y) * SCALE
        fun fingers(type: PointerEventType, reach: Float, angle: Float, pressed: Boolean = true) {
            val arm = Offset(cos(angle), sin(angle)) * reach * SCALE
            scene.sendPointerEvent(type, listOf(center + arm, center - arm).mapIndexed { i, at -> ComposeScenePointer(PointerId(i.toLong()), at, pressed, PointerType.Touch) }, timeMillis = time / 1_000_000)
            wait(.02f)
        }
        fingers(PointerEventType.Press, 80f, 0f)
        for (i in 1..20) fingers(PointerEventType.Move, 80f + 4 * i, i * .03f)
        fingers(PointerEventType.Release, 160f, .6f, pressed = false)
        assertEquals(2f, collection.zoom, .15f, "la carte suit l'écart des doigts")
        val turned = collection.spin.matrix()
        assertEquals(.6f, atan2(turned[3], turned[0]), .1f, "et leur rotation")
        assertTrue(turned[8] > .99f, "elle reste à plat")
        assertNotNull(collection.opened)
    }
}
