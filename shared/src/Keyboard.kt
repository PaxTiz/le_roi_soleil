package solitaire.app

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import solitaire.app.families.FamilyController
import solitaire.app.settings.Command
import solitaire.app.settings.token

/** Une touche du clavier, où qu'on soit. Faux si le jeu n'en fait rien. [finish] : range la fin de partie du classique. */
fun GameController.onKey(
    event: KeyEvent,
    finish: () -> Unit,
): Boolean {
    if (event.type != KeyEventType.KeyDown) return false
    // Le menu développeur, s'il existe, s'ouvre de partout et garde le clavier tant qu'il est ouvert.
    if (event.key == Key.F2 && toggleDev()) return true
    if (devOpen) {
        if (event.key == Key.Escape) toggleDev()
        return true
    }
    if (event.isMetaPressed || event.isCtrlPressed) {
        // Cmd+Z annule partout, quelle que soit la touche choisie. Le reste appartient au système.
        if (event.key != Key.Z || screen == Screen.Intro || settings.listening != null) return false
        return press(Command.Undo, finish = finish)
    }
    return press(event.token() ?: return screen == Screen.Intro && press(Command.Confirm), event.isShiftPressed, finish)
}

/** La touche [key], telle que `Keys` les nomme. */
internal fun GameController.press(
    key: String,
    shift: Boolean = false,
    finish: () -> Unit = {},
): Boolean {
    if (settings.listening != null) {
        settings.hear(key)
        return true
    }
    // N'importe quelle touche passe l'écran de lancement.
    if (screen == Screen.Intro) return press(Command.Confirm)
    settings.keys.command(key)?.let { return press(it, shift, finish) }
    // Les chiffres ouvrent un onglet de la collection, s'ils ne servent pas à autre chose.
    val tab = key.singleOrNull()?.minus('1') ?: return false
    if (screen != Screen.Collection || collection.opened != null || tab !in 0..4) return false
    collection.selectTab(tab)
    return true
}

internal fun GameController.press(
    command: Command,
    shift: Boolean = false,
    finish: () -> Unit = {},
): Boolean {
    if (screen == Screen.Intro) {
        endIntro()
        return true
    }
    if (command == Command.Mute) {
        settings.toggleSound()
        return true
    }
    if (settings.shown) {
        if (settings.press(command, shift)) return true
        // Un texte se fait défiler, et une page ouverte garde le clavier.
        if (command == Command.Up || command == Command.Down) return panes.turn(if (command == Command.Up) -1 else 1)
        if (settings.page != null && command != Command.Infos) return true
    }
    return when (screen) {
        Screen.Families -> pressTable(families, command)
        Screen.Journey -> pressJourney(command)
        Screen.Collection -> pressCollection(command, shift)
        else -> pressMenu(command, finish)
    }
}

/** Le menu et le classique. */
private fun GameController.pressMenu(
    command: Command,
    finish: () -> Unit,
): Boolean {
    when (command) {
        Command.Back -> back()
        Command.Up, Command.Left -> moveMenu(-1)
        Command.Down, Command.Right -> moveMenu(1)
        Command.Confirm -> activateMenu()
        Command.Draw -> if (screen == Screen.Game) draw() else activateMenu()
        Command.Undo -> undo()
        Command.Hint -> hint()
        Command.NewGame -> openNewGame()
        Command.Infos -> if (dialog == Dialog.Settings) closeDialog() else openSettings()
        Command.Finish -> finish()
        else -> return false
    }
    return true
}

private fun GameController.pressTable(
    table: FamilyController,
    command: Command,
): Boolean {
    when (command) {
        Command.Back -> table.back()
        Command.Up -> return panes.turn(-1)
        Command.Down -> return panes.turn(1)
        Command.Confirm, Command.Draw -> table.confirm()
        Command.Undo -> table.undo()
        Command.Hint -> table.hint()
        Command.Pass -> table.togglePass()
        Command.Infos -> if (table.rulesOpen && !table.discovering) table.closeRules() else table.openRules()
        else -> return false
    }
    return true
}

private fun GameController.pressJourney(command: Command): Boolean {
    if (journey.seated && journey.cue == null) return pressTable(journey.table, command)
    when (command) {
        Command.Back -> journey.back()
        Command.Left, Command.Up -> journey.step(-1)
        Command.Right, Command.Down -> journey.step(1)
        Command.Confirm, Command.Draw -> journey.confirm()
        Command.GiveUp -> journey.giveUp()
        Command.Infos -> journey.toggleSettings()
        else -> return false
    }
    return true
}

private fun GameController.pressCollection(
    command: Command,
    shift: Boolean,
): Boolean {
    val opened = collection.opened != null
    when (command) {
        Command.Back -> collection.back()
        Command.NextTab -> collection.nextTab(if (shift) -1 else 1)
        Command.Left -> collection.move(-1, 0)
        Command.Right -> collection.move(1, 0)
        Command.Up -> if (opened) panes.turn(-1) else collection.move(0, -1)
        Command.Down -> if (opened) panes.turn(1) else collection.move(0, 1)
        Command.Confirm, Command.Draw -> if (opened) collection.straighten() else collection.open()
        Command.Straighten -> collection.straighten()
        Command.ZoomIn -> collection.zoomBy(1.25f)
        Command.ZoomOut -> collection.zoomBy(.8f)
        else -> return false
    }
    return true
}
