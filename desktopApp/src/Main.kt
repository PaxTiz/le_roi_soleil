package solitaire.app

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.awt.ComposeWindow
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import solitaire.app.ui.App
import solitaire.app.ui.GAME_NAME

fun main(args: Array<String>) {
    DesktopApp.start(args)
    System.setProperty("apple.awt.application.name", GAME_NAME)
    application {
        val window = remember { DesktopWindow() }
        val controller =
            remember {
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
            // Sa taille se choisit dans les réglages : le jeu garde ses proportions.
            resizable = window.loose,
            onPreviewKeyEvent = { event -> controller.onKey(event) { scope.launch { controller.finish() } } },
        ) {
            LaunchedEffect(Unit) {
                // Sur macOS, le jeu occupe toute la fenêtre, barre de titre comprise.
                this@Window.window.rootPane.putClientProperty("apple.awt.fullWindowContent", true)
                this@Window.window.rootPane.putClientProperty("apple.awt.transparentTitleBar", true)
                this@Window.window.rootPane.putClientProperty("apple.awt.windowTitleVisible", false)
            }
            LaunchedEffect(Unit) { window.follow(this@Window.window) }
            LaunchedEffect(Unit) { snapshotFlow { Triple(window.full, window.width, window.height) }.drop(1).collect { controller.settings.remember(window) } }
            App(controller)
        }
    }
}

/** La fenêtre du jeu, telle que les réglages la voient : [full], [width] et [height] sont ce que le joueur a choisi. */
private class DesktopWindow : GameWindow {
    val state = WindowState(position = WindowPosition(Alignment.Center), size = DpSize(1240.dp, 780.dp))
    private val screen = GraphicsEnvironment.getLocalGraphicsEnvironment().maximumWindowBounds

    override var full by mutableStateOf(false)
        private set
    override var width by mutableIntStateOf(1240)
        private set
    override var height by mutableIntStateOf(780)
        private set
    override val mostWidth get() = screen.width
    override val mostHeight get() = screen.height

    /**
     * Le système peut changer la taille de la fenêtre. Jamais en mode fenêtré, où le jeu garde ses proportions, mais le plein
     * écran le demande. macOS, lui, plante si cela change autour d'un plein écran : il y a droit toujours, et c'est [pin] qui
     * retient la fenêtre.
     */
    var loose by mutableStateOf(MAC)
        private set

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

    /** Comme le joueur l'avait laissée. */
    fun restore(
        size: Pair<Int, Int>,
        full: Boolean,
    ) {
        resize(size.first, size.second)
        state.size = DpSize(width.dp, height.dp)
        fill(full)
    }

    /** Donne à la vraie fenêtre ce que le joueur a choisi. Le plein écran de macOS, à l'aller comme au retour, prend du temps. */
    suspend fun follow(window: ComposeWindow) =
        snapshotFlow { Triple(full, width, height) }.collectLatest { (on) ->
            if (on) {
                pin(window, null)
                loose = true
                delay(150)
                window.placement = WindowPlacement.Fullscreen
                delay(2000)
                // Le système aussi peut en sortir, ou l'avoir refusé : les réglages le disent alors.
                while (window.placement == WindowPlacement.Fullscreen) delay(300)
                full = false
            } else {
                // Au sortir du plein écran, elle garde un moment toute la place.
                while (window.placement != WindowPlacement.Floating) {
                    window.placement = WindowPlacement.Floating
                    delay(1000)
                }
                // Autour de son milieu : elle reste sur le même écran.
                val (x, y) = window.x + (window.width - width) / 2 to window.y + (window.height - height) / 2
                pin(window, Dimension(width, height))
                window.setBounds(x, y, width, height)
                loose = MAC
                // Mise en plein écran par le système : c'est un choix du joueur aussi.
                while (window.placement != WindowPlacement.Fullscreen) delay(300)
                full = true
            }
        }

    /** Retient la fenêtre à cette taille, ou la libère. */
    private fun pin(
        window: ComposeWindow,
        size: Dimension?,
    ) {
        if (!MAC) return
        window.minimumSize = null
        window.maximumSize = size
        window.minimumSize = size
    }

    private companion object {
        val MAC = "mac" in System.getProperty("os.name").lowercase()
    }
}
