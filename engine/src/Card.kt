package solitaire.engine

enum class Suit(
    val isRed: Boolean,
) {
    Spades(false),
    Hearts(true),
    Clubs(false),
    Diamonds(true),
}

const val ACE = 1
const val JACK = 11
const val QUEEN = 12
const val KING = 13

/**
 * [id] identifie la carte physique pendant toute la partie. Il est indépendant de la couleur et
 * du rang : une mécanique peut transformer une carte, ou en ajouter, sans perturber l'affichage.
 */
data class Card(
    val id: Int,
    val suit: Suit,
    val rank: Int,
    val faceUp: Boolean = false,
)

fun standardDeck(): List<Card> =
    Suit.entries
        .flatMap { suit -> (ACE..KING).map { rank -> suit to rank } }
        .mapIndexed { id, (suit, rank) -> Card(id, suit, rank) }

/** Mélange écrit ici (et non `kotlin.random`) pour qu'une graine donne toujours la même donne. */
fun <T> List<T>.shuffledWith(seed: Long): List<T> {
    var state = seed

    fun next(): Long { // SplitMix64
        state += -0x61c8864680b583ebL
        var z = state
        z = (z xor (z ushr 30)) * -0x40a7b892e31b1a47L
        z = (z xor (z ushr 27)) * -0x6b2fb644ecceee15L
        return z xor (z ushr 31)
    }
    val result = toMutableList()
    for (i in result.lastIndex downTo 1) {
        val j = ((next() ushr 1) % (i + 1)).toInt()
        result[i] = result[j].also { result[j] = result[i] }
    }
    return result
}
