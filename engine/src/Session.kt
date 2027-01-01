package solitaire.engine

/** Une partie en cours : l'état courant et de quoi revenir en arrière. */
class Session(
    val game: Game,
    val seed: Long,
) {
    private val history = ArrayDeque(listOf(game.deal(seed)))
    private val played = mutableListOf<Move>()

    val state: GameState get() = history.last()
    val moves: List<Move> get() = played
    val canUndo: Boolean get() = played.isNotEmpty()
    val isWon: Boolean get() = game.rules.isWon(state)

    /** Joue [move] et renvoie ce qui s'est passé, ou `null` si le coup est illégal. */
    fun play(move: Move): List<ScoredEvent>? {
        if (!game.isLegal(state, move)) return null
        val step = game.play(state, move)
        history += step.state
        played += move
        return step.events
    }

    fun undo(): Boolean {
        if (!canUndo) return false
        history.removeLast()
        played.removeLast()
        return true
    }

    /** Le moteur étant déterministe, la graine et les coups suffisent à tout reconstruire. */
    fun encodeMoves(): String = played.joinToString(" ") { it.encode() }

    companion object {
        /** `null` si la sauvegarde est illisible ou ne correspond plus aux règles. */
        fun restore(
            game: Game,
            seed: Long,
            encodedMoves: String,
        ): Session? {
            val session = Session(game, seed)
            for (token in encodedMoves.split(' ').filter { it.isNotEmpty() }) {
                val move = decodeMove(token) ?: return null
                session.play(move) ?: return null
            }
            return session
        }
    }
}

private fun Move.encode() =
    when (this) {
        Move.Draw -> "D"
        is Move.Transfer -> "${from.encode()}>${to.encode()}:$count"
    }

private fun Pile.encode() =
    when (this) {
        Pile.Stock -> "S"
        Pile.Waste -> "W"
        is Pile.Foundation -> "F$index"
        is Pile.Tableau -> "T$index"
    }

private val transferPattern = Regex("""([SWFT]\d*)>([SWFT]\d*):(\d+)""")

private fun decodeMove(text: String): Move? {
    if (text == "D") return Move.Draw
    val (from, to, count) = transferPattern.matchEntire(text)?.destructured ?: return null
    return Move.Transfer(decodePile(from) ?: return null, decodePile(to) ?: return null, count.toIntOrNull() ?: return null)
}

private fun decodePile(text: String): Pile? =
    when (text[0]) {
        'S' -> Pile.Stock
        'W' -> Pile.Waste
        'F' -> text.drop(1).toIntOrNull()?.let { Pile.Foundation(it) }
        else -> text.drop(1).toIntOrNull()?.let { Pile.Tableau(it) }
    }
