package solitaire.app

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.PointerInputModifierNode
import androidx.compose.ui.unit.IntSize

/**
 * Appelle [onEvent] à chaque évènement du pointeur de ce [type], sans le consommer. Le `onPointerEvent` de Compose fait de
 * même, mais seulement là où il dessine avec Skia : pas sur Android.
 */
internal fun Modifier.onPointer(
    type: PointerEventType,
    onEvent: (PointerEvent) -> Unit,
): Modifier = this then OnPointer(type, onEvent)

private data class OnPointer(
    val type: PointerEventType,
    val onEvent: (PointerEvent) -> Unit,
) : ModifierNodeElement<OnPointerNode>() {
    override fun create() = OnPointerNode(type, onEvent)

    override fun update(node: OnPointerNode) {
        node.type = type
        node.onEvent = onEvent
    }
}

private class OnPointerNode(
    var type: PointerEventType,
    var onEvent: (PointerEvent) -> Unit,
) : Modifier.Node(),
    PointerInputModifierNode {
    override fun onPointerEvent(
        pointerEvent: PointerEvent,
        pass: PointerEventPass,
        bounds: IntSize,
    ) {
        if (pass == PointerEventPass.Main && pointerEvent.type == type) onEvent(pointerEvent)
    }

    override fun onCancelPointerInput() = Unit
}

// --- Se renseigner : la souris survole, le doigt reste posé ---

/** Ce qu'a fait un doigt : toucher, glisser, ou rester posé pour se renseigner, puis se lever. */
internal enum class Touch { Tap, Drag, Held }

/** Un doigt ou un stylet, qui ne survole pas. */
internal val PointerInputChange.isFinger: Boolean get() = type != PointerType.Mouse

internal val PointerEvent.byFinger: Boolean get() = changes.first().isFinger

/**
 * Attend de savoir ce que fait le doigt posé en [down]. S'il reste sur place, [onHold] montre ce qu'il y a dessous, et
 * renvoie faux s'il n'y a rien à en dire : le doigt n'a alors fait que toucher, sans se presser. Ce qui est montré le
 * reste jusqu'au retour : à l'appelant de l'effacer.
 */
internal suspend fun AwaitPointerEventScope.awaitTouch(
    down: PointerInputChange,
    pass: PointerEventPass = PointerEventPass.Main,
    onHold: () -> Boolean,
): Touch {
    withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) { tapOrDrag(down, pass) }?.let { return it }
    val shown = onHold()
    val touch = tapOrDrag(down, pass)
    return if (shown && touch == Touch.Tap) Touch.Held else touch
}

private suspend fun AwaitPointerEventScope.tapOrDrag(
    down: PointerInputChange,
    pass: PointerEventPass,
): Touch {
    while (true) {
        val change = awaitPointerEvent(pass).changes.firstOrNull { it.id == down.id } ?: return Touch.Held
        if (!change.pressed) return Touch.Tap
        if ((change.position - down.position).getDistance() > viewConfiguration.touchSlop) return Touch.Drag
    }
}

/**
 * [show] dit ce qu'est cet élément : quand la souris passe dessus, ou quand un doigt y reste posé. [leave] l'efface, quand
 * la souris s'en va ou que le doigt se lève. Après avoir montré, le doigt ne clique plus : à placer avant `clickable`.
 * Sans [enabled], il n'y a rien à dire, et un doigt qui s'attarde clique comme les autres. [hold] : ce que fait le doigt
 * qui reste posé, s'il fait autre chose que la souris ; il ne dépend pas d'[enabled], et rien ne l'efface.
 */
@Composable
internal fun Modifier.onPoint(
    enabled: Boolean = true,
    leave: () -> Unit = {},
    hold: (() -> Unit)? = null,
    show: () -> Unit,
): Modifier {
    val active by rememberUpdatedState(enabled)
    val showing by rememberUpdatedState(show)
    val leaving by rememberUpdatedState(leave)
    val holding by rememberUpdatedState(hold)
    return this
        .onPointer(PointerEventType.Enter) { if (!it.byFinger && active) showing() }
        .onPointer(PointerEventType.Exit) { if (!it.byFinger) leaving() }
        .pointerInput(Unit) {
            awaitEachGesture {
                // Avant l'élément lui-même : une fois l'aide montrée, il ne doit pas voir le doigt se lever.
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                if (!down.isFinger) return@awaitEachGesture
                var shown = false
                try {
                    awaitTouch(down, PointerEventPass.Initial) {
                        shown = active || holding != null
                        if (shown) (holding ?: showing)()
                        shown
                    }
                    if (shown) {
                        currentEvent.changes.forEach { it.consume() }
                        while (currentEvent.changes.any { it.pressed }) awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
                    }
                } finally {
                    if (shown && holding == null) leaving()
                }
            }
        }
}
