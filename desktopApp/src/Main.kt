package solitaire.app

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.decodeToImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.application
import java.awt.Dimension
import java.awt.GraphicsEnvironment
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import solitaire.app.ui.App
import solitaire.app.ui.GAME_NAME

fun main() {
    System.setProperty("apple.awt.application.name", GAME_NAME)
    application {
        val window = remember { DesktopWindow() }
        val controller = remember {
            GameController(SaveStore(), Sound(), quit = ::exitApplication, keyboard = true, intro = true, window = window).also { window.restore(it.settings.size, it.settings.full) }
        }
        val scope = rememberCoroutineScope()
        val icon = remember { BitmapPainter(object {}.javaClass.getResourceAsStream("/icone.png")!!.use { it.readAllBytes().decodeToImageBitmap() }) }
        Window(
            onCloseRequest = ::exitApplication,
            title = GAME_NAME,
            // Pour Windows et Linux : sur Mac, l'icône est celle de l'application.
            icon = icon,
            state = window.state,
            onPreviewKeyEvent = { event -> controller.onKey(event) { scope.launch { controller.finish() } } },
        ) {
            LaunchedEffect(Unit) {
                this@Window.window.minimumSize = Dimension(DesktopWindow.LEAST_WIDTH, DesktopWindow.LEAST_HEIGHT)
                // Sur macOS, le jeu occupe toute la fenêtre, barre de titre comprise.
                this@Window.window.rootPane.putClientProperty("apple.awt.fullWindowContent", true)
                this@Window.window.rootPane.putClientProperty("apple.awt.transparentTitleBar", true)
                this@Window.window.rootPane.putClientProperty("apple.awt.windowTitleVisible", false)
            }
            LaunchedEffect(Unit) {
                // Une fois la souris lâchée, pas à chaque pixel.
                snapshotFlow { Triple(window.full, window.width, window.height) }.drop(1).collectLatest {
                    delay(400)
                    controller.settings.remember(window)
                }
            }
            App(controller)
        }
    }
}

/** La fenêtre du jeu, telle que les réglages la voient. */
private class DesktopWindow : GameWindow {
    val state = WindowState(position = WindowPosition(Alignment.Center), size = DpSize(1240.dp, 780.dp))
    private val screen = GraphicsEnvironment.getLocalGraphicsEnvironment().maximumWindowBounds

    override val full get() = state.placement == WindowPlacement.Fullscreen
    override val width get() = state.size.width.value.roundToInt()
    override val height get() = state.size.height.value.roundToInt()
    override val mostWidth get() = screen.width
    override val mostHeight get() = screen.height

    override fun fill(on: Boolean) {
        state.placement = if (on) WindowPlacement.Fullscreen else WindowPlacement.Floating
    }

    override fun resize(width: Int, height: Int) {
        // Une fenêtre agrandie par le système ne change pas de taille.
        state.placement = WindowPlacement.Floating
        state.size = DpSize(width.dp, height.dp)
        state.position = WindowPosition(Alignment.Center)
    }

    /** Comme le joueur l'avait laissée, si cet écran est assez grand. */
    fun restore(size: Pair<Int, Int>, full: Boolean) {
        state.size = DpSize(size.first.coerceIn(LEAST_WIDTH, maxOf(LEAST_WIDTH, mostWidth)).dp, size.second.coerceIn(LEAST_HEIGHT, maxOf(LEAST_HEIGHT, mostHeight)).dp)
        if (full) fill(true)
    }

    companion object {
        const val LEAST_WIDTH = 720
        const val LEAST_HEIGHT = 460
    }
}
