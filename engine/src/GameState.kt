package solitaire.engine

sealed interface Pile {
    data object Stock : Pile

    data object Waste : Pile

    data class Foundation(
        val index: Int,
    ) : Pile

    data class Tableau(
        val index: Int,
    ) : Pile
}

/** État immuable. Dans chaque pile, la dernière carte de la liste est celle du dessus. */
data class GameState(
    val piles: Map<Pile, List<Card>>,
    val score: Int = 0,
    val moves: Int = 0,
    val redeals: Int = 0,
) {
    operator fun get(pile: Pile): List<Card> = piles[pile].orEmpty()

    val foundations: List<Pile.Foundation> get() = piles.keys.filterIsInstance<Pile.Foundation>()
    val tableau: List<Pile.Tableau> get() = piles.keys.filterIsInstance<Pile.Tableau>()
}

sealed interface Move {
    /** Clic sur la pioche : tire des cartes, ou retourne la défausse si la pioche est vide. */
    data object Draw : Move

    data class Transfer(
        val from: Pile,
        val to: Pile,
        val count: Int = 1,
    ) : Move
}

/** Ce qui vient de se passer : sert au score, aux animations et aux sons. */
sealed interface Event {
    data class Drawn(
        val cards: List<Card>,
    ) : Event

    data object Recycled : Event

    data class Moved(
        val cards: List<Card>,
        val from: Pile,
        val to: Pile,
    ) : Event

    data class Revealed(
        val card: Card,
        val pile: Pile,
    ) : Event

    data object Won : Event
}

data class ScoredEvent(
    val event: Event,
    val points: Int,
)

data class Step(
    val state: GameState,
    val events: List<ScoredEvent>,
)
