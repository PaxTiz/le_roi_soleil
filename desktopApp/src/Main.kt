package solitaire.app

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.decodeToImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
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
import solitaire.app.families.FamilyController
import solitaire.app.ui.App
import solitaire.app.ui.GAME_NAME
import java.awt.Dimension

fun main() {
    System.setProperty("apple.awt.application.name", GAME_NAME)
    application {
        val controller = remember { GameController(SaveStore(), Sound(), quit = ::exitApplication, keyboard = true, intro = true) }
        val scope = rememberCoroutineScope()
        val icon = remember { BitmapPainter(object {}.javaClass.getResourceAsStream("/icone.png")!!.use { it.readAllBytes().decodeToImageBitmap() }) }
        Window(
            onCloseRequest = ::exitApplication,
            title = GAME_NAME,
            // Pour Windows et Linux : sur Mac, l'icône est celle de l'application.
            icon = icon,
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
    // Le menu développeur, s'il existe, s'ouvre de partout et garde le clavier tant qu'il est ouvert.
    if (event.key == Key.F2 && controller.toggleDev()) return true
    if (controller.devOpen) {
        if (event.key == Key.Escape) controller.toggleDev()
        return true
    }
    val command = event.isMetaPressed || event.isCtrlPressed
    if (controller.screen == Screen.Intro) {
        // N'importe quelle touche passe l'écran de lancement, sauf les raccourcis du système.
        if (command) return false
        controller.endIntro()
        return true
    }
    if (controller.screen == Screen.Families) return handleTableKey(event, controller, controller.families, command)
    if (controller.screen == Screen.Journey) return handleJourneyKey(event, controller, command)
    if (controller.screen == Screen.Collection) return handleCollectionKey(event, controller, command)
    when {
        event.key == Key.Z -> controller.undo()
        command -> return false
        event.key == Key.Escape -> controller.back()
        event.key == Key.DirectionLeft && controller.nudge(-1) || event.key == Key.DirectionRight && controller.nudge(1) -> Unit
        event.key == Key.DirectionUp || event.key == Key.DirectionLeft -> controller.moveMenu(-1)
        event.key == Key.DirectionDown || event.key == Key.DirectionRight -> controller.moveMenu(1)
        event.key == Key.Enter || event.key == Key.NumPadEnter -> controller.activateMenu()
        event.key == Key.Spacebar -> if (controller.screen == Screen.Game) controller.draw() else controller.activateMenu()
        else -> when (event.utf16CodePoint.toChar().lowercaseChar()) {
            'h', 'i' -> controller.hint()
            'n' -> controller.openNewGame()
            'r' -> if (controller.dialog == Dialog.Settings) controller.closeDialog() else controller.openSettings()
            'f' -> finish()
            's' -> controller.toggleSound()
            else -> return false
        }
    }
    return true
}

private fun handleCollectionKey(event: KeyEvent, controller: GameController, command: Boolean): Boolean {
    val collection = controller.collection
    val opened = collection.opened != null
    when {
        command -> return false
        event.key == Key.Escape -> collection.back()
        event.key == Key.Tab -> collection.nextTab(if (event.isShiftPressed) -1 else 1)
        event.key == Key.DirectionLeft -> collection.move(-1, 0)
        event.key == Key.DirectionRight -> collection.move(1, 0)
        event.key == Key.DirectionUp -> if (opened) controller.panes.turn(-1) else collection.move(0, -1)
        event.key == Key.DirectionDown -> if (opened) controller.panes.turn(1) else collection.move(0, 1)
        event.key == Key.Enter || event.key == Key.NumPadEnter || event.key == Key.Spacebar -> if (opened) collection.straighten() else collection.open()
        else -> when (event.utf16CodePoint.toChar().lowercaseChar()) {
            'r' -> collection.straighten()
            '+', '=' -> collection.zoomBy(1.25f)
            '-' -> collection.zoomBy(0.8f)
            in '1'..'5' -> if (!opened) collection.selectTab(event.utf16CodePoint.toChar() - '1')
            's' -> controller.toggleSound()
            else -> return false
        }
    }
    return true
}

private fun handleJourneyKey(event: KeyEvent, controller: GameController, command: Boolean): Boolean {
    val journey = controller.journey
    if (journey.seated && journey.cue == null) return handleTableKey(event, controller, journey.table, command)
    when {
        command -> return false
        event.key == Key.Escape -> journey.back()
        event.key == Key.DirectionLeft || event.key == Key.DirectionUp -> journey.step(-1)
        event.key == Key.DirectionRight || event.key == Key.DirectionDown -> journey.step(1)
        event.key == Key.Enter || event.key == Key.NumPadEnter || event.key == Key.Spacebar -> journey.confirm()
        event.utf16CodePoint.toChar().lowercaseChar() == 's' -> controller.toggleSound()
        event.utf16CodePoint.toChar().lowercaseChar() == 'a' -> journey.giveUp()
        else -> return false
    }
    return true
}

private fun handleTableKey(event: KeyEvent, controller: GameController, table: FamilyController, command: Boolean): Boolean {
    when {
        event.key == Key.Z -> table.undo()
        command -> return false
        event.key == Key.Escape -> table.back()
        event.key == Key.DirectionUp -> return controller.panes.turn(-1)
        event.key == Key.DirectionDown -> return controller.panes.turn(1)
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
