package solitaire.app.board

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import solitaire.app.GameController
import solitaire.app.Touch
import solitaire.app.art.CARD_H
import solitaire.app.art.CARD_W
import solitaire.app.art.Palette
import solitaire.app.art.Sprites
import solitaire.app.awaitTouch
import solitaire.app.isFinger
import solitaire.engine.Move
import solitaire.engine.Pile

private const val DRAG_THRESHOLD = 3f

/** [unit] : taille à l'écran d'un pixel d'art, en pixels physiques. */
@Composable
fun BoardView(
    controller: GameController,
    unit: Int,
    modifier: Modifier = Modifier,
) {
    val stage = controller.stage
    Canvas(
        modifier
            .pointerInput(controller, unit) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    val start = down.position / unit.toFloat()
                    // Un doigt qui reste posé se renseigne, et ne joue rien ; la souris, elle, a déjà survolé.
                    val touch =
                        if (!down.isFinger) {
                            null
                        } else {
                            try {
                                awaitTouch(down) { controller.consult(start) }
                            } finally {
                                stage.hover(emptyList())
                            }
                        }
                    if (touch == Touch.Held) return@awaitEachGesture
                    val grab = controller.press(start) ?: return@awaitEachGesture
                    if (touch == Touch.Tap) return@awaitEachGesture controller.tap(grab)
                    var last = start
                    var dragging = touch == Touch.Drag
                    try {
                        if (dragging) stage.startDrag(grab.cards, controller.dropTargets(grab))
                        while (true) {
                            val change = awaitPointerEvent().changes.first { it.id == down.id }
                            val point = change.position / unit.toFloat()
                            if (!dragging && (point - start).getDistance() > DRAG_THRESHOLD) {
                                dragging = true
                                stage.startDrag(grab.cards, controller.dropTargets(grab))
                            }
                            if (dragging) stage.dragBy(point - last)
                            last = point
                            change.consume()
                            if (!change.pressed) break
                        }
                        if (dragging) controller.drop(grab) else controller.tap(grab)
                    } finally {
                        stage.endDrag()
                    }
                }
            }.pointerInput(controller, unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        when (event.type) {
                            PointerEventType.Move -> {
                                if (event.changes.none { it.pressed }) {
                                    controller.hover(event.changes.first().position / unit.toFloat())
                                }
                            }

                            PointerEventType.Exit -> {
                                stage.hover(emptyList())
                            }
                        }
                    }
                }
            },
    ) {
        stage.frame // abonne ce dessin à l'animation
        val layout = controller.layout ?: return@Canvas
        drawSlots(layout, canRedeal = controller.canDraw, unit)
        for (pile in stage.dropTargets) drawHalo(layout.dropArea(pile).topLeft, Palette.Cyan, unit)
        stage.hint?.let { drawHintTarget(it, layout, unit) }

        val dragged = stage.dragged
        val resting =
            stage.sprites.values
                .filter { it !in dragged }
                .sortedBy { it.order }
        val hintCards = stage.hint?.let { hintSources(it.move, layout) }.orEmpty()
        for (sprite in resting) {
            if (!sprite.airborne && sprite.launched == null) {
                if (sprite.card.id in hintCards) drawHalo(sprite.position, blink(stage.hint!!.life), unit)
                // Dans la pioche et les fondations, seule la carte du dessus porte une ombre.
                val casts = sprite.pile is Pile.Tableau || layout.state[sprite.pile].lastOrNull()?.id == sprite.card.id
                drawCard(sprite, unit, elevation = if (casts) 1f else 0f)
            }
        }
        clipRect {
            for (sprite in resting) {
                if (sprite.launched != null) {
                    sprite.trail.forEachIndexed { i, ghost -> if (i % 3 == 0) sprite(Sprites.face(sprite.card), ghost, unit, alpha = 0.25f + i * 0.04f) }
                    drawCard(sprite, unit)
                }
            }
        }
        for (sprite in resting) if (sprite.airborne) drawCard(sprite, unit, elevation = 3f)
        for (sprite in dragged) drawCard(sprite, unit, elevation = 6f)

        for (particle in stage.particles) {
            val size = if (particle.life > 0.25f) 3f else 2f
            drawRect(particle.color, snap(particle.position, unit), Size(size * unit, size * unit))
        }
        for (popup in stage.popups) drawPopup(popup, unit)
    }
}

private fun DrawScope.drawSlots(
    layout: BoardLayout,
    canRedeal: Boolean,
    unit: Int,
) {
    for (pile in layout.piles) {
        val image =
            when (pile) {
                Pile.Stock -> if (canRedeal) Sprites.redealSlot else Sprites.exhaustedSlot
                Pile.Waste -> continue
                is Pile.Foundation -> Sprites.foundationSlot
                is Pile.Tableau -> Sprites.slot
            }
        sprite(image, layout.slot(pile), unit)
    }
}

private fun DrawScope.drawCard(
    sprite: CardSprite,
    unit: Int,
    elevation: Float = 0f,
) {
    val shake = if (sprite.shake > 0f) sin(sprite.shake * 60f) * sprite.shake * 9f else 0f
    val position = sprite.position + Offset(shake, 0f)
    val turn = abs(cos(sprite.flip * PI.toFloat())).coerceAtLeast(0.04f)
    val image = if (sprite.flip > 0.5f) Sprites.face(sprite.card) else Sprites.back
    val pivot = (position + Offset(CARD_W / 2f, CARD_H / 2f)) * unit.toFloat()
    withTransform({
        rotate(sprite.tilt, pivot)
        scale(turn, 1f, pivot)
    }) {
        if (elevation > 0f) {
            sprite(Sprites.silhouette, position + Offset(elevation / 2, elevation * 1.5f), unit, alpha = 0.35f, tint = Palette.Shadow)
        }
        sprite(image, position, unit)
    }
}

private fun hintSources(
    move: Move,
    layout: BoardLayout,
): Set<Int> =
    when (move) {
        Move.Draw -> layout.state[Pile.Stock].takeLast(1)
        is Move.Transfer -> layout.state[move.from].takeLast(move.count)
    }.mapTo(HashSet()) { it.id }

private fun DrawScope.drawHintTarget(
    hint: HintMark,
    layout: BoardLayout,
    unit: Int,
) {
    val target =
        when (val move = hint.move) {
            Move.Draw -> layout.slot(Pile.Stock)
            is Move.Transfer -> layout.dropArea(move.to).topLeft
        }
    drawHalo(target, blink(hint.life), unit)
}

private fun blink(life: Float) = if ((life * 6).toInt() % 2 == 0) Palette.Yellow else Palette.Orange

/** Contour de deux pixels autour d'une carte. */
private fun DrawScope.drawHalo(
    position: Offset,
    color: Color,
    unit: Int,
) {
    val topLeft = snap(position - Offset(2f, 2f), unit)
    drawImage(
        Sprites.silhouette,
        dstOffset = IntOffset(topLeft.x.toInt(), topLeft.y.toInt()),
        dstSize = IntSize((CARD_W + 4) * unit, (CARD_H + 4) * unit),
        colorFilter = ColorFilter.tint(color),
        filterQuality = FilterQuality.None,
    )
}

private fun DrawScope.drawPopup(
    popup: Popup,
    unit: Int,
) {
    val glyphs = popup.text.mapNotNull { Sprites.characters[it] }
    val start = popup.position - Offset(glyphs.sumOf { it.width + 1 } / 2f, 0f)

    fun text(
        offset: Offset,
        color: Color,
    ) {
        var x = 0f
        for (glyph in glyphs) {
            sprite(glyph, start + offset + Offset(x, 0f), unit, tint = color)
            x += glyph.width + 1
        }
    }
    // Tout le contour d'abord, pour qu'il ne morde pas sur le chiffre voisin.
    for (dx in -1..1) for (dy in -1..2) text(Offset(dx.toFloat(), dy.toFloat()), Palette.Outline)
    text(Offset.Zero, popup.color)
}

private fun snap(
    position: Offset,
    unit: Int,
) = Offset((position.x * unit).roundToInt().toFloat(), (position.y * unit).roundToInt().toFloat())

private fun DrawScope.sprite(
    image: ImageBitmap,
    position: Offset,
    unit: Int,
    alpha: Float = 1f,
    tint: Color? = null,
) {
    drawImage(
        image,
        dstOffset = IntOffset((position.x * unit).roundToInt(), (position.y * unit).roundToInt()),
        dstSize = IntSize(image.width * unit, image.height * unit),
        alpha = alpha,
        colorFilter = tint?.let { ColorFilter.tint(it) },
        filterQuality = FilterQuality.None,
    )
}
