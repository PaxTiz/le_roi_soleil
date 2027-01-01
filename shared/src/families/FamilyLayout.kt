package solitaire.app.families

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import solitaire.engine.families.Family
import solitaire.engine.families.Member
import solitaire.engine.families.Spot
import solitaire.engine.families.TableState

const val RAIL = 250f
const val CARD_WIDTH = 138f
const val CARD_HEIGHT = 188f
const val HOSTAGE_SCALE = 0.55f
val CARD = Size(CARD_WIDTH, CARD_HEIGHT)

/** Dimensions minimales de la table, dans l'unité de toute l'interface. */
const val MIN_WIDTH = 1240f
const val MIN_HEIGHT = 780f

private const val TOP = 30f
private const val GAP = 18f

/** Au-delà, les colonnes se serrent au centre d'une fenêtre très large. */
private const val WIDEST_STEP = 235f

/** Sur téléphone, elles restent assez proches pour le pouce. */
private const val CLOSE_STEP = 200f
private const val UP_STEP = 47f
private const val DOWN_STEP = 14f

enum class Side { Face, Back, Guessed }

class CardPlace(
    val at: Offset,
    val order: Int,
    val side: Side,
    val scale: Float = 1f,
)

/** Où va chaque carte. Reconstruit à chaque changement d'état ou de taille. */
class FamilyLayout(
    val state: TableState,
    val width: Float,
    val height: Float,
    val margin: Margin = Margin.Wide,
) {
    val tableau = TOP + CARD_HEIGHT + 32

    /** Le bas du tapis. */
    val felt = height - 6 - 12 - TableTop.RIM

    /** Le bord gauche de la marge, et les deux bords du plateau. */
    val rail = if (margin.right) width - margin.width else 0f
    val left = if (margin.right) 8f else margin.width
    val right = if (margin.right) width - margin.width else width - 8

    /** À gauche, le plateau d'argent : la pioche et la défausse. */
    val stock = Offset(left + 46, TOP)
    val waste = Offset(stock.x + CARD_WIDTH + 8, TOP)

    /** À droite, les niches taillées dans le bois. */
    fun home(family: Family) = Offset(right - 16 - CARD_WIDTH - (Family.entries.size - 1 - family.ordinal) * (CARD_WIDTH + 14), TOP)

    private val step = ((width - margin.width - 112 - CARD_WIDTH) / (state.columns.size - 1)).coerceAtMost(if (margin.handheld == null) WIDEST_STEP else CLOSE_STEP)
    private val first = (left + right - CARD_WIDTH - step * (state.columns.size - 1)) / 2

    fun column(index: Int) = Offset(first + index * step, tableau)

    val lanes = state.columns.indices.map { column(it).x }

    fun hostage(index: Int) = Offset(rail + margin.middle - 84 + index * 92f, margin.cage)

    /** La main de la Dame, en éventail dans la marge : plus elle a de cartes, plus elles se serrent. */
    fun inHand(
        index: Int,
        count: Int,
    ): Offset {
        val step = if (count <= 1) 0f else ((margin.width - 34 - CARD_WIDTH * HOSTAGE_SCALE) / (count - 1)).coerceAtMost(44f)
        val width = step * (count - 1) + CARD_WIDTH * HOSTAGE_SCALE
        val middle = (count - 1) / 2f
        return Offset(rail + margin.middle - width / 2 + index * step, margin.hand + 2.2f * (index - middle) * (index - middle))
    }

    private val steps: List<Pair<Float, Float>> =
        state.columns.map { column ->
            val covered = column.dropLast(1)
            val down = covered.count { !it.faceUp && !it.known }
            val up = covered.size - down
            val room = felt - tableau - CARD_HEIGHT - 50
            if (down * DOWN_STEP + up * UP_STEP <= room) {
                DOWN_STEP to UP_STEP
            } else {
                9f to ((room - down * 9f) / up.coerceAtLeast(1)).coerceIn(30f, UP_STEP)
            }
        }

    val places: Map<Member, CardPlace> =
        buildMap {
            var order = 0
            state.stock.forEach { put(it, CardPlace(stock, order++, Side.Back)) }
            state.waste.forEach { put(it, CardPlace(waste, order++, Side.Face)) }
            state.homes.forEach { (family, cards) -> cards.forEach { put(it, CardPlace(home(family), order++, Side.Face)) } }
            state.columns.forEachIndexed { index, column ->
                var y = 0f
                for (card in column) {
                    val side =
                        if (card.faceUp) {
                            Side.Face
                        } else if (card.known) {
                            Side.Guessed
                        } else {
                            Side.Back
                        }
                    put(card.who, CardPlace(column(index) + Offset(0f, y), order++, side))
                    y += if (side == Side.Back) steps[index].first else steps[index].second
                }
            }
            state.hostages.forEachIndexed { index, who -> put(who, CardPlace(hostage(index), order++, Side.Face, HOSTAGE_SCALE)) }
            // Dans l'ordre où elle les a reçues : triées, leur place trahirait ce qu'elle tient.
            state.hand.forEachIndexed { index, who -> put(who, CardPlace(inHand(index, state.hand.size), order++, Side.Back, HOSTAGE_SCALE)) }
        }

    /** Les cartes cachées que la Dame a lues : elles portent son œil, et elle viendra les chercher. */
    val spied: Set<Member> = state.spiedHidden.toSet()

    /** Cartes posées sur une autre sans suivre la règle, par un passe-droit ou une compétence : elles portent un cachet. */
    val sealed: Set<Member> =
        state.columns
            .flatMap { column ->
                column.zipWithNext().filter { (below, above) -> below.faceUp && above.faceUp && !above.who.follows(below.who) }.map { it.second.who }
            }.toSet()

    /** Carte visible sous le pointeur, dans les colonnes ou la défausse. */
    fun cardAt(point: Offset): Member? {
        for (column in state.columns) {
            for (card in column.asReversed()) {
                if (Rect(places.getValue(card.who).at, CARD).contains(point)) return card.who.takeIf { card.faceUp }
            }
        }
        return state.waste.lastOrNull()?.takeIf { Rect(waste, CARD).contains(point) }
    }

    fun onStock(point: Offset) = Rect(stock, CARD).contains(point)

    /** Destination sous le pointeur. Une colonne s'étend jusqu'en bas de la table. */
    fun spotAt(point: Offset): Spot? {
        if (point.y < tableau - 10) return Spot.Home.takeIf { Family.entries.any { Rect(home(it), CARD).contains(point) } }
        return state.columns.indices
            .firstOrNull { point.x in column(it).x - GAP..column(it).x + CARD_WIDTH + GAP }
            ?.let { Spot.Column(it) }
    }

    /** Contour à éclairer pour montrer qu'une carte peut aller à [spot]. */
    fun outline(
        spot: Spot,
        who: Member,
    ): Offset =
        when (spot) {
            Spot.Home -> home(who.family)
            is Spot.Column -> state.columns[spot.index].lastOrNull()?.let { places.getValue(it.who).at } ?: column(spot.index)
        }

    companion object {
        /** Centre et rayon de l'éclair de compétence, depuis le coin de la carte. */
        val BADGE = Offset(CARD_WIDTH * 0.52f, 25f)
        const val BADGE_RADIUS = 15f
    }
}
