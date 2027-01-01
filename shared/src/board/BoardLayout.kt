package solitaire.app.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import kotlin.math.roundToInt
import solitaire.app.art.CARD_H
import solitaire.app.art.CARD_W
import solitaire.engine.GameState
import solitaire.engine.Pile

private const val TOP = 6
private const val WASTE_FAN = 20
private const val DOWN_STEP = 6
private const val UP_STEP = 16
private const val MIN_UP_STEP = 11

/** Où va chaque carte, en pixels d'art (et non en pixels d'écran). */
class BoardLayout(
    val state: GameState,
    val width: Int,
    val height: Int,
    private val fanWaste: Boolean,
) {
    private val columns = state.tableau.size
    private val gap = ((width - columns * CARD_W) / (columns + 1)).coerceIn(4, 16)
    private val left = (width - columns * CARD_W - (columns - 1) * gap) / 2
    private val tableauTop = TOP + CARD_H + 12

    val piles: List<Pile> = state.piles.keys.toList()

    fun slot(pile: Pile): Offset =
        when (pile) {
            Pile.Stock -> at(0, TOP)
            Pile.Waste -> at(1, TOP)
            is Pile.Foundation -> at(columns - state.foundations.size + pile.index, TOP)
            is Pile.Tableau -> at(pile.index, tableauTop)
        }

    private fun at(
        column: Int,
        y: Int,
    ) = Offset((left + column * (CARD_W + gap)).toFloat(), y.toFloat())

    fun card(
        pile: Pile,
        index: Int,
    ): Offset {
        val slot = slot(pile)
        val cards = state[pile]
        return when (pile) {
            Pile.Waste -> {
                val fanned = if (fanWaste) (index - (cards.size - 3).coerceAtLeast(0)).coerceAtLeast(0) else 0
                slot + Offset(fanned * WASTE_FAN.toFloat(), 0f)
            }

            is Pile.Tableau -> {
                val down = cards.take(index).count { !it.faceUp }
                val (downStep, upStep) = steps(pile)
                slot + Offset(0f, (down * downStep + (index - down) * upStep).roundToInt().toFloat())
            }

            else -> {
                slot
            }
        }
    }

    /** Les colonnes trop longues pour la fenêtre se resserrent, d'abord les cartes cachées. */
    private fun steps(pile: Pile.Tableau): Pair<Float, Float> {
        val covered = state[pile].dropLast(1)
        val down = covered.count { !it.faceUp }
        val up = covered.size - down
        val available = (height - 4 - tableauTop - CARD_H).toFloat()
        if (down * DOWN_STEP + up * UP_STEP <= available) return DOWN_STEP.toFloat() to UP_STEP.toFloat()
        val downStep = if (down == 0) 0f else ((available - up * UP_STEP) / down).coerceIn(3f, DOWN_STEP.toFloat())
        val upStep = if (up == 0) 0f else ((available - down * downStep) / up).coerceIn(MIN_UP_STEP.toFloat(), UP_STEP.toFloat())
        return downStep to upStep
    }

    /** Pile sous le pointeur, et indice de la carte touchée (`null` si la pile est vide). */
    fun hit(point: Offset): Pair<Pile, Int?>? {
        for (pile in piles) {
            for (index in state[pile].indices.reversed()) {
                if (Rect(card(pile, index), CARD_SIZE).contains(point)) return pile to index
            }
            if (state[pile].isEmpty() && Rect(slot(pile), CARD_SIZE).contains(point)) return pile to null
        }
        return null
    }

    fun dropArea(pile: Pile): Rect = Rect(if (state[pile].isEmpty()) slot(pile) else card(pile, state[pile].lastIndex), CARD_SIZE)

    companion object {
        const val MIN_WIDTH = 7 * CARD_W + 8 * 4
        const val MIN_HEIGHT = 284
        val CARD_SIZE = Size(CARD_W.toFloat(), CARD_H.toFloat())
    }
}
