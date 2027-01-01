package solitaire.app

import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerKeyboardModifiers
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.scene.ComposeScenePointer
import androidx.compose.ui.unit.Density
import java.nio.file.Path
import kotlin.io.path.createParentDirectories
import kotlin.io.path.writeBytes
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import org.jetbrains.skia.Rect
import org.jetbrains.skia.Surface

/** Une image dure un soixantième de seconde. */
private const val FRAME = 16_666_667L

/**
 * La vraie interface, rendue hors écran, à une heure qui n'avance que quand le test le demande.
 *
 * - [wait] déroule les images sans les peindre. Tout le reste a lieu : l'interface se recompose, se place, et son code de
 *   dessin s'exécute. Mais colorier les pixels, sur le processeur, prenait 94 % de la durée des tests, et presque
 *   personne ne regardait ces images.
 * - [picture] et [save] peignent vraiment, pour ce qu'on veut regarder.
 * - Les `delay` du jeu et l'appui long suivent la même heure que les images : attendre se fait avec [wait], jamais avec
 *   `Thread.sleep`.
 */
@OptIn(ExperimentalCoroutinesApi::class, ExperimentalComposeUiApi::class, InternalComposeUiApi::class)
internal class OffScreen(
    width: Int,
    height: Int,
    density: Density = Density(1f),
    content: @Composable () -> Unit,
) : AutoCloseable {
    private val clock = TestCoroutineScheduler()
    private val scene = ImageComposeScene(width, height, density, UnconfinedTestDispatcher(clock), content)
    private val canvas = (SURFACE.get(scene) as Surface).canvas

    /** L'heure de la prochaine image, en nanosecondes. */
    var time = 0L
        private set

    val semanticsOwners get() = scene.semanticsOwners

    /** Plus rien ne bouge : la prochaine image serait la même. */
    val idle get() = !scene.hasInvalidations()

    fun wait(seconds: Float) = repeat((seconds * 60).toInt()) { pass() }

    /** Une image, sans la peindre, puis l'heure avance de [nanos]. */
    fun pass(nanos: Long = FRAME) {
        // Rien ne se peint hors de la zone de découpe : elle est vide.
        canvas.save()
        canvas.clipRect(Rect.makeWH(0f, 0f))
        scene.render(time).close()
        canvas.restore()
        time += nanos
        clock.advanceTimeBy(time / 1_000_000 - clock.currentTime)
        clock.runCurrent()
    }

    fun picture(): Image = scene.render(time)

    fun save(file: Path) {
        file.createParentDirectories()
        file.writeBytes(picture().encodeToData(EncodedImageFormat.PNG)!!.bytes)
    }

    fun send(
        type: PointerEventType,
        at: Offset,
        pointer: PointerType = PointerType.Mouse,
        scroll: Offset = Offset.Zero,
        shift: Boolean = false,
    ) = scene.sendPointerEvent(type, at, scrollDelta = scroll, timeMillis = time / 1_000_000, type = pointer, keyboardModifiers = PointerKeyboardModifiers(isShiftPressed = shift))

    fun send(
        type: PointerEventType,
        pointers: List<ComposeScenePointer>,
    ) = scene.sendPointerEvent(type, pointers, timeMillis = time / 1_000_000)

    override fun close() = scene.close()

    private companion object {
        /** Compose ne donne pas accès à la toile : sans elle, pas moyen de sauter la peinture. À vérifier quand on le met à jour. */
        val SURFACE = ImageComposeScene::class.java.getDeclaredField("surface").apply { isAccessible = true }
    }
}
