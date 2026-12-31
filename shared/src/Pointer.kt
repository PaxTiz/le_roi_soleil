package solitaire.app

import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.PointerInputModifierNode
import androidx.compose.ui.unit.IntSize

/**
 * Appelle [onEvent] à chaque évènement du pointeur de ce [type], sans le consommer. Le `onPointerEvent` de Compose fait de
 * même, mais seulement là où il dessine avec Skia : pas sur Android.
 */
internal fun Modifier.onPointer(type: PointerEventType, onEvent: (PointerEvent) -> Unit): Modifier = this then OnPointer(type, onEvent)

private data class OnPointer(val type: PointerEventType, val onEvent: (PointerEvent) -> Unit) : ModifierNodeElement<OnPointerNode>() {
    override fun create() = OnPointerNode(type, onEvent)

    override fun update(node: OnPointerNode) {
        node.type = type
        node.onEvent = onEvent
    }
}

private class OnPointerNode(var type: PointerEventType, var onEvent: (PointerEvent) -> Unit) : Modifier.Node(), PointerInputModifierNode {
    override fun onPointerEvent(pointerEvent: PointerEvent, pass: PointerEventPass, bounds: IntSize) {
        if (pass == PointerEventPass.Main && pointerEvent.type == type) onEvent(pointerEvent)
    }

    override fun onCancelPointerInput() = Unit
}
