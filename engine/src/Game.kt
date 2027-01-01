package solitaire.engine

/** Applique des [Rules] à des états immuables. Ne garde lui-même aucun état. */
class Game(
    val rules: Rules,
) {
    fun deal(seed: Long): GameState {
        val cards = rules.deck().shuffledWith(seed)
        val piles = linkedMapOf<Pile, List<Card>>()
        var next = 0
        val columns =
            List(rules.columns) { column ->
                List(column + 1) { row -> cards[next++].copy(faceUp = row == column) }
            }
        piles[Pile.Stock] = cards.drop(next).map { it.copy(faceUp = false) }
        piles[Pile.Waste] = emptyList()
        repeat(rules.foundations) { piles[Pile.Foundation(it)] = emptyList() }
        columns.forEachIndexed { i, column -> piles[Pile.Tableau(i)] = column }
        return GameState(piles)
    }

    fun isLegal(
        state: GameState,
        move: Move,
    ): Boolean =
        when (move) {
            Move.Draw -> {
                state[Pile.Stock].isNotEmpty() ||
                    (state[Pile.Waste].isNotEmpty() && rules.maxRedeals.let { it == null || state.redeals < it })
            }

            is Move.Transfer -> {
                val target = state[move.to]
                move.from != move.to && canPickUp(state, move.from, move.count) &&
                    when (move.to) {
                        is Pile.Tableau -> rules.canStackOnTableau(state[move.from].takeLast(move.count).first(), target.lastOrNull())
                        is Pile.Foundation -> move.count == 1 && rules.canStackOnFoundation(state[move.from].last(), target)
                        else -> false
                    }
            }
        }

    /** Peut-on saisir les [count] cartes du dessus de [pile] ? */
    fun canPickUp(
        state: GameState,
        pile: Pile,
        count: Int,
    ): Boolean {
        val cards = state[pile]
        if (count !in 1..cards.size) return false
        val run = cards.takeLast(count)
        return when (pile) {
            Pile.Stock -> {
                false
            }

            is Pile.Tableau -> {
                run.all { it.faceUp } &&
                    run.zipWithNext().all { (below, above) -> rules.canStackOnTableau(above, below) }
            }

            else -> {
                count == 1
            }
        }
    }

    fun play(
        state: GameState,
        move: Move,
    ): Step {
        require(isLegal(state, move)) { "Coup illégal : $move" }
        val piles = LinkedHashMap(state.piles)
        val events = mutableListOf<Event>()
        var redeals = state.redeals

        when (move) {
            Move.Draw -> {
                if (state[Pile.Stock].isNotEmpty()) {
                    val drawn = state[Pile.Stock].takeLast(rules.drawCount).reversed().map { it.copy(faceUp = true) }
                    piles[Pile.Stock] = state[Pile.Stock].dropLast(rules.drawCount)
                    piles[Pile.Waste] = state[Pile.Waste] + drawn
                    events += Event.Drawn(drawn)
                } else {
                    piles[Pile.Stock] = state[Pile.Waste].reversed().map { it.copy(faceUp = false) }
                    piles[Pile.Waste] = emptyList()
                    redeals++
                    events += Event.Recycled
                }
            }

            is Move.Transfer -> {
                val moved = state[move.from].takeLast(move.count)
                var left = state[move.from].dropLast(move.count)
                events += Event.Moved(moved, move.from, move.to)
                val exposed = left.lastOrNull()
                if (exposed != null && !exposed.faceUp) {
                    val revealed = exposed.copy(faceUp = true)
                    left = left.dropLast(1) + revealed
                    events += Event.Revealed(revealed, move.from)
                }
                piles[move.from] = left
                piles[move.to] = state[move.to] + moved
            }
        }

        val after = state.copy(piles = piles, moves = state.moves + 1, redeals = redeals)
        if (rules.isWon(after)) events += Event.Won

        // Le score ne descend jamais sous zéro ; les points annoncés sont ceux réellement comptés.
        var score = state.score
        val scored =
            events.map { event ->
                val previous = score
                score = (score + rules.points(event, state)).coerceAtLeast(0)
                ScoredEvent(event, score - previous)
            }
        return Step(after.copy(score = score), scored)
    }

    /** Meilleure destination quand le joueur clique une carte : fondation, puis colonne, puis colonne vide. */
    fun bestTransfer(
        state: GameState,
        from: Pile,
        count: Int,
    ): Move.Transfer? {
        val columns = state.tableau.sortedBy { state[it].isEmpty() }
        val targets = if (from is Pile.Foundation) columns else state.foundations + columns
        return targets.map { Move.Transfer(from, it, count) }.firstOrNull {
            isLegal(state, it) && !isPointless(state, it)
        }
    }

    /** Déplacer une colonne entière vers une colonne vide ne change rien. */
    private fun isPointless(
        state: GameState,
        move: Move.Transfer,
    ) = move.from is Pile.Tableau && move.to is Pile.Tableau &&
        state[move.to].isEmpty() && state[move.from].size == move.count

    /** Un coup qui fait avancer la partie, ou `null` si aucun n'est trouvé. */
    fun hint(state: GameState): Move? {
        toFoundation(state)?.let { return it }
        tableauProgress(state)?.let { return it }
        wasteToTableau(state)?.let { return it }

        // Une carte utile se trouve-t-elle plus loin dans la pioche ? On déroule un tour complet.
        var ahead = state
        repeat(2 * (state[Pile.Stock].size + state[Pile.Waste].size) + 2) {
            if (!isLegal(ahead, Move.Draw)) return null
            ahead = play(ahead, Move.Draw).state
            if (toFoundation(ahead, listOf(Pile.Waste)) != null || wasteToTableau(ahead) != null) return Move.Draw
        }
        return null
    }

    private fun toFoundation(
        state: GameState,
        sources: List<Pile> = state.tableau + Pile.Waste,
    ): Move.Transfer? =
        sources.firstNotNullOfOrNull { from ->
            state.foundations.map { Move.Transfer(from, it) }.firstOrNull { isLegal(state, it) }
        }

    private fun wasteToTableau(state: GameState): Move.Transfer? = state.tableau.map { Move.Transfer(Pile.Waste, it) }.firstOrNull { isLegal(state, it) }

    /** Déplacements entre colonnes qui révèlent une carte, libèrent une place utile ou une fondation. */
    private fun tableauProgress(state: GameState): Move.Transfer? {
        val kingWaiting =
            (
                state.tableau
                    .map { state[it] }
                    .filter { it.size > 1 }
                    .flatten() + state[Pile.Waste] + state[Pile.Stock]
            ).any { rules.canStackOnTableau(it.copy(faceUp = true), null) }
        for (from in state.tableau) {
            val cards = state[from]
            for (count in cards.size downTo 1) {
                if (!canPickUp(state, from, count)) continue
                val below = cards.getOrNull(cards.size - count - 1)
                val useful =
                    when {
                        below == null -> kingWaiting
                        !below.faceUp -> true
                        else -> state.foundations.any { rules.canStackOnFoundation(below, state[it]) }
                    }
                if (!useful) continue
                state.tableau
                    .map { Move.Transfer(from, it, count) }
                    .firstOrNull { isLegal(state, it) && !isPointless(state, it) }
                    ?.let { return it }
            }
        }
        return null
    }

    /** Les coups qui terminent la partie d'eux-mêmes, ou `null` s'il reste des décisions à prendre. */
    fun autoFinish(state: GameState): List<Move>? {
        if (rules.isWon(state) || state.tableau.any { pile -> state[pile].any { !it.faceUp } }) return null
        val moves = mutableListOf<Move>()
        var current = state
        var drawsInARow = 0
        while (!rules.isWon(current)) {
            val move = toFoundation(current) ?: Move.Draw
            if (move == Move.Draw) {
                val cycle = 2 * (current[Pile.Stock].size + current[Pile.Waste].size) + 2
                if (++drawsInARow > cycle || !isLegal(current, move)) return null
            } else {
                drawsInARow = 0
            }
            moves += move
            current = play(current, move).state
        }
        return moves
    }
}
