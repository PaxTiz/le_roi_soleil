package solitaire.app

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.utf16CodePoint
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import kotlinx.coroutines.launch
import solitaire.app.ui.App
import java.awt.Dimension

fun main() {
    System.setProperty("apple.awt.application.name", "Solitaire")
    application {
        val controller = remember { GameController(SaveStore(), Sound(), quit = ::exitApplication) }
        val scope = rememberCoroutineScope()
        Window(
            onCloseRequest = ::exitApplication,
            title = "Solitaire",
            state = rememberWindowState(size = DpSize(1240.dp, 780.dp), position = WindowPosition(Alignment.Center)),
            onPreviewKeyEvent = { event -> handleKey(event, controller) { scope.launch { controller.finish() } } },
        ) {
            LaunchedEffect(Unit) {
                window.minimumSize = Dimension(720, 460)
                // Sur macOS, le jeu occupe toute la fenêtre, barre de titre comprise.
                window.rootPane.putClientProperty("apple.awt.fullWindowContent", true)
                window.rootPane.putClientProperty("apple.awt.transparentTitleBar", true)
                window.rootPane.putClientProperty("apple.awt.windowTitleVisible", false)
            }
            App(controller)
        }
    }
}

/** Les lettres sont lues par caractère et non par position, pour marcher en AZERTY comme en QWERTY. */
private fun handleKey(event: KeyEvent, controller: GameController, finish: () -> Unit): Boolean {
    if (event.type != KeyEventType.KeyDown) return false
    val command = event.isMetaPressed || event.isCtrlPressed
    if (controller.screen == Screen.Families) return handleTableKey(event, controller, command)
    when {
        event.key == Key.Z -> controller.undo()
        command -> return false
        event.key == Key.Escape -> controller.back()
        event.key == Key.DirectionUp -> controller.moveMenu(-1)
        event.key == Key.DirectionDown -> controller.moveMenu(1)
        event.key == Key.Enter || event.key == Key.NumPadEnter -> controller.activateMenu()
        event.key == Key.Spacebar -> if (controller.screen == Screen.Game) controller.draw() else controller.activateMenu()
        else -> when (event.utf16CodePoint.toChar().lowercaseChar()) {
            'h', 'i' -> controller.hint()
            'n' -> controller.openNewGame()
            'f' -> finish()
            's' -> controller.toggleSound()
            else -> return false
        }
    }
    return true
}

private fun handleTableKey(event: KeyEvent, controller: GameController, command: Boolean): Boolean {
    val table = controller.families
    when {
        event.key == Key.Z -> table.undo()
        command -> return false
        event.key == Key.Escape -> table.back()
        event.key == Key.Enter || event.key == Key.NumPadEnter || event.key == Key.Spacebar -> table.confirm()
        else -> when (event.utf16CodePoint.toChar().lowercaseChar()) {
            'h', 'i' -> table.hint()
            'p' -> table.togglePass()
            'r' -> table.openRules()
            's' -> controller.toggleSound()
            else -> return false
        }
    }
    return true
}
