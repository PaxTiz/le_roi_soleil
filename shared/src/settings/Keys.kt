package solitaire.app.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.utf16CodePoint

/** Où une touche sert : le titre sous lequel elle se range dans les réglages. */
enum class Scope(
    val label: String,
) {
    Everywhere("Partout"),
    Table("À table"),
    Collection("La collection"),
}

/**
 * Tout ce qui se fait au clavier. [usual] : sa touche d'origine, telle que [token] l'écrit. Une touche ne sert qu'à une
 * commande, partout dans le jeu : en changer ne peut donc jamais en rendre une autre ambiguë.
 */
enum class Command(
    val scope: Scope,
    val label: String,
    val usual: String,
) {
    Up(Scope.Everywhere, "Haut", "up"),
    Down(Scope.Everywhere, "Bas", "down"),
    Left(Scope.Everywhere, "Gauche", "left"),
    Right(Scope.Everywhere, "Droite", "right"),
    Confirm(Scope.Everywhere, "Valider", "enter"),
    Back(Scope.Everywhere, "Revenir", "escape"),
    NextTab(Scope.Everywhere, "Onglet suivant", "tab"),
    Infos(Scope.Everywhere, "Infos et réglages", "R"),
    Mute(Scope.Everywhere, "Couper le son", "S"),
    Draw(Scope.Table, "Piocher", "space"),
    Hint(Scope.Table, "Indice", "H"),
    Undo(Scope.Table, "Annuler", "Z"),
    Pass(Scope.Table, "Passe-droit", "P"),
    GiveUp(Scope.Table, "Abandonner la table", "A"),
    NewGame(Scope.Table, "Nouvelle partie", "N"),
    Finish(Scope.Table, "Finir la partie", "F"),
    ZoomIn(Scope.Collection, "Agrandir la carte", "+"),
    ZoomOut(Scope.Collection, "Réduire la carte", "-"),
    Straighten(Scope.Collection, "Remettre la carte droite", "D"),
}

/** Les touches sans caractère : leur nom dans la sauvegarde, et celui qu'on lit. */
private enum class Named(
    val token: String,
    val label: String,
    val key: Key,
    val twin: Key? = null,
) {
    Up("up", "↑", Key.DirectionUp),
    Down("down", "↓", Key.DirectionDown),
    Left("left", "←", Key.DirectionLeft),
    Right("right", "→", Key.DirectionRight),
    Enter("enter", "Entrée", Key.Enter, Key.NumPadEnter),
    Escape("escape", "Échap", Key.Escape),
    Space("space", "Espace", Key.Spacebar),
    Tab("tab", "Tab", Key.Tab),
    Backspace("backspace", "Effacer", Key.Backspace),
    Delete("delete", "Suppr", Key.Delete),
}

private val BY_KEY = Named.entries.flatMap { named -> listOfNotNull(named.key, named.twin).map { it to named.token } }.toMap()
private val LABELS = Named.entries.associate { it.token to it.label }

/**
 * La touche de cet évènement, ou rien si elle ne peut pas servir (Maj seule, par exemple). Les lettres sont lues par
 * caractère et non par position, pour marcher en AZERTY comme en QWERTY.
 */
internal fun KeyEvent.token(): String? {
    BY_KEY[key]?.let { return it }
    val char = utf16CodePoint.takeIf { it in 33..126 || it in 161..591 }?.toChar() ?: return null
    // La même touche, avec ou sans Maj.
    return if (char == '=') "+" else char.uppercase()
}

/** Les touches du joueur. */
class Keys(
    saved: Map<Command, String> = emptyMap(),
) {
    private var bound by mutableStateOf(USUAL)

    init {
        val all = USUAL + saved
        // Une sauvegarde abîmée, avec deux fois la même touche, rend celles d'origine.
        if (all.values.toSet().size == all.size) bound = all
    }

    /** Ce qui diffère des touches d'origine. */
    val changed: Map<Command, String> get() = bound.filter { (command, key) -> key != command.usual }

    /** Le nom de la touche de [command], à lire sur un bouton. */
    fun label(command: Command): String = bound.getValue(command).let { LABELS[it] ?: it }

    /** Les quatre directions, telles que les lignes d'aide les nomment. */
    val arrows: String get() = ARROWS.let { all -> if (all.none { it in changed }) "Flèches" else all.joinToString(" ", transform = ::label) }

    fun command(key: String): Command? = bound.entries.firstOrNull { it.value == key }?.key

    /** Donne [key] à [command]. Si elle servait déjà, l'autre commande reçoit l'ancienne : aucune ne reste sans touche. */
    fun bind(
        command: Command,
        key: String,
    ) {
        val other = command(key)
        val old = bound.getValue(command)
        bound = bound + (command to key) + if (other != null && other != command) mapOf(other to old) else emptyMap()
    }

    fun reset() {
        bound = USUAL
    }

    private companion object {
        val USUAL = Command.entries.associateWith { it.usual }
        val ARROWS = listOf(Command.Left, Command.Up, Command.Down, Command.Right)
    }
}

/** Les touches à afficher, là où l'appareil a un clavier. */
val LocalKeys = staticCompositionLocalOf { Keys() }
