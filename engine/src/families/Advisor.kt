package solitaire.engine.families

/** Joue correctement sans calculer loin : sert aux indices, et aux simulations qui règlent la difficulté. */
class Advisor(
    private val game: FamilyGame,
) {
    /** Un coup utile au solitaire, ou `null` s'il ne reste qu'à piocher sans espoir connu. */
    fun suggest(state: TableState): Action? {
        if (state.asking) return ask(state)
        val reachable = state.fighters + listOfNotNull(state.waste.lastOrNull())
        reachable.map { Action.Move(it, Spot.Home) }.firstOrNull { plain(state, it) }?.let { return it }
        uncover(state) { who, to -> Action.Move(who, to).takeIf { plain(state, it) } }?.let { return it }
        state.waste.lastOrNull()?.let { who -> spots(state).map { Action.Move(who, it) }.firstOrNull { plain(state, it) }?.let { return it } }
        state.visible
            .flatMap { who -> game.skillTargets(state, who).map { Action.Skill(who, it) } }
            .firstOrNull { helps(state, it) }
            ?.let { return it }
        if (state.passes > 0) spend(state)?.let { return it }
        state.visible
            .filter { it.age == BABY || it.age == GRANDPARENT }
            .map { Action.Skill(it) }
            .firstOrNull { game.isLegal(state, it) }
            ?.let { return it }
        return Action.Draw.takeIf { game.isLegal(state, it) }
    }

    private fun spots(state: TableState) = state.columns.indices.map { Spot.Column(it) }

    private fun plain(
        state: TableState,
        move: Action.Move,
    ) = game.isLegal(state, move) && !game.needsPass(state, move)

    /** Déplace la suite visible d'une colonne si cela découvre une carte, ou libère une place attendue. */
    private fun uncover(
        state: TableState,
        action: (Member, Spot) -> Action?,
    ): Action? {
        for (column in state.columns) {
            val index = column.indexOfFirst { it.faceUp }
            if (index < 0) continue
            val elderWaits = (state.visible + state.waste + state.stock).any { it.age == ELDER && state.columns.none { c -> c.firstOrNull()?.who == it } }
            if (index == 0 && !(elderWaits && column[0].who.age != ELDER)) continue
            spots(state).firstNotNullOfOrNull { action(column[index].who, it) }?.let { return it }
        }
        return null
    }

    private fun helps(
        state: TableState,
        action: Action.Skill,
    ) = action.to == Spot.Home || game.play(state, action).happenings.any { it is Happening.Revealed }

    /** Le meilleur usage d'un passe-droit : ranger la plus jeune carte qui en découvre une autre. */
    private fun spend(state: TableState): Action? {
        val uncovering = state.columns.filter { it.size >= 2 && it.last().faceUp && !it[it.size - 2].faceUp }.map { it.last().who }
        return uncovering.minByOrNull { it.age }?.let { Action.Move(it, Spot.Home) }?.takeIf { game.isLegal(state, it) }
    }

    /**
     * Aux 7 familles, raisonne avec ce que tout le monde a entendu : une carte que la Dame nous a prise est dans sa main ;
     * une carte qu'elle n'avait pas, ou qu'elle a demandée, n'y est pas, tant qu'elle n'a pas pioché depuis ; et ses
     * demandes trahissent les familles qu'elle tient.
     */
    fun ask(state: TableState): Action.Ask {
        val choices = game.questions(state)
        val notes = state.notebook
        // Les familles trahies le plus récemment comptent le plus.
        val families =
            state.questions
                .withIndex()
                .filter { it.value.byLady }
                .associate { it.value.card.family to it.index }
        val needed = state.free.flatMap { top -> Member.all.filter { it.follows(top) } } + Family.entries.mapNotNull { f -> state.expected(f)?.let { Member(f, it) } }
        val best =
            choices.maxBy { card ->
                when {
                    card in notes.held -> 1000
                    card in notes.lacking -> -1000
                    else -> 0
                } + (families[card.family]?.let { 10 + it } ?: 0) + if (card in needed) 1 else 0
            }
        return Action.Ask(best)
    }

    /**
     * Raisonne comme un joueur attentif : une annonce qui cite une carte visible est le mensonge ;
     * sinon les trois sont également suspectes.
     */
    fun fight(state: TableState): Action.Fight {
        val battle = state.battle!!
        val hidden = state.hidden
        val impossible = battle.claims.indices.filter { battle.claims[it] !in hidden || (it in battle.peeked && battle.cards[it] != battle.claims[it]) }
        val cleared = battle.peeked.filter { battle.cards[it] == battle.claims[it] }
        val suspects = impossible.ifEmpty { battle.claims.indices - cleared.toSet() }
        val unknown = hidden.filter { it !in battle.claims }.ifEmpty { hidden }
        var best: Pair<Double, Action.Fight>? = null
        for (a in state.fighters) {
            for (b in state.fighters) {
                for (c in state.fighters) {
                    if (a == b || b == c || a == c) continue
                    val mine = listOf(a, b, c)
                    val skills = listOf(null) + if (battle.skillSpent) emptyList() else mine.filter { it.age != GRANDPARENT && game.canFightWithSkill(state, it) }
                    for (accuse in listOf(null, 0, 1, 2)) {
                        for (skill in skills) {
                            val action = Action.Fight(mine, accuse, skill)
                            var value = 0.0
                            for (liar in suspects) {
                                for (real in unknown) {
                                    val guess = battle.copy(cards = battle.claims.mapIndexed { i, claim -> if (i == liar) real else claim })
                                    if (guess.cards == guess.claims) continue
                                    val ended =
                                        game
                                            .play(state.copy(battle = guess), action)
                                            .happenings
                                            .filterIsInstance<Happening.BattleEnded>()
                                            .single()
                                    value +=
                                        when (ended.outcome) {
                                            Outcome.Win -> 1.0
                                            Outcome.Tie -> 0.0
                                            Outcome.Loss -> -1.0
                                        }
                                }
                            }
                            if (skill?.age == ELDER) value -= 0.001
                            if (best == null || value > best.first) best = value to action
                        }
                    }
                }
            }
        }
        return best!!.second
    }
}
