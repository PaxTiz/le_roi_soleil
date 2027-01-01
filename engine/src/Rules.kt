package solitaire.engine

/**
 * Tout ce qu'une mécanique peut vouloir changer.
 *
 * Une mécanique est un décorateur : elle délègue à des règles existantes et ne redéfinit que
 * ce qui change. Elles s'empilent donc librement :
 *
 * ```
 * class RoyalBonus(private val base: Rules) : Rules by base {
 *     override fun points(event: Event, before: GameState) =
 *         base.points(event, before) + if (event is Event.Moved && event.cards.any { it.rank == KING }) 50 else 0
 * }
 * val rules = Klondike().with(::RoyalBonus)
 * ```
 */
interface Rules {
    val columns: Int
    val foundations: Int
    val drawCount: Int

    /** Nombre de retournements de la défausse autorisés, ou `null` si illimité. */
    val maxRedeals: Int?

    fun deck(): List<Card>

    /** [onto] est `null` quand la colonne est vide. */
    fun canStackOnTableau(
        card: Card,
        onto: Card?,
    ): Boolean

    fun canStackOnFoundation(
        card: Card,
        pile: List<Card>,
    ): Boolean

    /** Points marqués par [event] ; [before] est l'état avant le coup. */
    fun points(
        event: Event,
        before: GameState,
    ): Int

    fun isWon(state: GameState): Boolean
}

fun Rules.with(vararg mechanics: (Rules) -> Rules): Rules = mechanics.fold(this) { rules, mechanic -> mechanic(rules) }

class Klondike(
    override val drawCount: Int = 1,
) : Rules {
    override val columns = 7
    override val foundations = 4
    override val maxRedeals: Int? = null

    override fun deck() = standardDeck()

    override fun canStackOnTableau(
        card: Card,
        onto: Card?,
    ) = if (onto == null) {
        card.rank == KING
    } else {
        onto.faceUp && onto.suit.isRed != card.suit.isRed && card.rank == onto.rank - 1
    }

    override fun canStackOnFoundation(
        card: Card,
        pile: List<Card>,
    ): Boolean {
        val top = pile.lastOrNull() ?: return card.rank == ACE
        return top.suit == card.suit && card.rank == top.rank + 1
    }

    override fun points(
        event: Event,
        before: GameState,
    ) = when (event) {
        is Event.Moved -> {
            when {
                event.to is Pile.Foundation && event.from !is Pile.Foundation -> 10
                event.from is Pile.Foundation && event.to is Pile.Tableau -> -15
                event.from == Pile.Waste -> 5
                else -> 0
            }
        }

        is Event.Revealed -> {
            5
        }

        else -> {
            0
        }
    }

    override fun isWon(state: GameState) = state.piles.all { (pile, cards) -> pile is Pile.Foundation || cards.isEmpty() }
}
