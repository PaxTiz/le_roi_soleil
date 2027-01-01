package solitaire.engine.families

import solitaire.engine.families.TableState.Companion.LANES
import solitaire.engine.shuffledWith

/**
 * Le solitaire des familles, face au Valet ou à la Dame.
 *
 * Tout découle de [seed] et des actions jouées, y compris les choix de l'adversaire : une partie se rejoue à l'identique.
 */
class FamilyGame(
    val seed: Long,
    val skills: Set<Int> = ALL_SKILLS,
    val columns: Int = COLUMNS,
    /** Nombre de cartes piochées entre deux tours du Valet. */
    val patience: Int = PATIENCE,
    /** Passe-droits que le joueur a déjà en s'asseyant. */
    val passes: Int = 0,
    val rival: Rival = Rival.Valet,
    /** Cartes que la Dame prend en main à la donne. */
    val hand: Int = HAND,
    /** Le carnet : cartes cachées de nos colonnes que la Dame a lues avant la donne, et qu'elle peut prendre. */
    val spied: Int = 0,
    /** Otages que le Valet a pris avant la donne. */
    val captives: Int = 0,
    /** Le Valet choisit ses cartes parmi les plus âgées de celles qu'on ne voit pas. */
    val picky: Boolean = false,
) {
    fun deal(): TableState {
        val cards = Member.all.shuffledWith(seed)
        var next = 0
        val columns = List(columns) { column -> List(column + 1) { row -> Placed(cards[next++], faceUp = row == column) } }
        val rest = cards.drop(next)
        // Avec son carnet, elle s'assoit avec une carte de moins : elle compte sur celles qu'elle viendra chercher.
        val held = if (rival == Rival.Lady) rest.take(if (spied > 0) hand - 1 else hand) else emptyList()
        // Elle a lu de préférence les cartes des familles qu'elle tient : ce sont celles qu'elle viendra chercher.
        val families = held.map { it.family }.toSet()
        val read =
            if (rival == Rival.Lady) {
                columns
                    .flatten()
                    .filter { !it.faceUp }
                    .map { it.who }
                    .sortedBy { it.id }
                    .shuffledWith(seed + 7)
                    .sortedBy { it.family !in families }
                    .take(spied)
                    .toSet()
            } else {
                emptySet()
            }
        // Le Valet prend ses otages dans la pioche, les plus âgés d'abord.
        val taken = if (rival == Rival.Valet) rest.sortedByDescending { it.age }.take(captives) else emptyList()
        return TableState(columns, stock = rest.drop(held.size) - taken.toSet(), hostages = taken, patience = patience, passes = passes, hand = held, spied = read)
    }

    // --- Ce qui est permis ---

    fun isLegal(
        state: TableState,
        action: Action,
    ): Boolean =
        !state.over &&
            when (action) {
                Action.Draw -> {
                    state.battle == null && !state.asking &&
                        (state.stock.isNotEmpty() || state.waste.isNotEmpty() || valetCanFight(state) || (rival == Rival.Lady && state.hand.isNotEmpty()))
                }

                is Action.Move -> {
                    state.battle == null && !state.asking && (follows(state, action) || bypasses(state, action))
                }

                is Action.Skill -> {
                    state.battle == null && !state.asking && canUse(state, action)
                }

                is Action.Ask -> {
                    state.asking && canAsk(state, action.card)
                }

                is Action.Peek -> {
                    state.battle != null && !state.battle.skillSpent && action.who.age == GRANDPARENT &&
                        action.lane in 0 until LANES && canFightWithSkill(state, action.who)
                }

                is Action.Fight -> {
                    state.battle != null && action.mine.size == LANES && action.mine.toSet().size == LANES &&
                        state.fighters.containsAll(action.mine) && (action.accuse == null || action.accuse in 0 until LANES) &&
                        (action.skill == null || (action.skill in action.mine && !state.battle.skillSpent && canFightWithSkill(state, action.skill)))
                }
            }

    /** Coup permis par les règles ordinaires. */
    private fun follows(
        state: TableState,
        move: Action.Move,
    ): Boolean {
        val group = group(state, move.who) ?: return false
        return when (val to = move.to) {
            Spot.Home -> group.size == 1 && state.expected(move.who.family) == move.who.age
            is Spot.Column -> !isIn(state, move.who, to) && accepts(state, to, move.who)
        }
    }

    private fun accepts(
        state: TableState,
        to: Spot.Column,
        who: Member,
    ): Boolean {
        val top = (state.columns.getOrNull(to.index) ?: return false).lastOrNull() ?: return who.age == ELDER
        return top.faceUp && who.follows(top.who)
    }

    /** Coup interdit, mais couvert par un passe-droit : n'importe quelle carte visible, n'importe où. */
    private fun bypasses(
        state: TableState,
        move: Action.Move,
    ): Boolean =
        state.passes > 0 && isReachable(state, move.who) &&
            when (val to = move.to) {
                Spot.Home -> true
                is Spot.Column -> to.index in state.columns.indices && !isIn(state, move.who, to)
            }

    /** Ce coup coûterait-il un passe-droit ? */
    fun needsPass(
        state: TableState,
        move: Action.Move,
    ) = !follows(state, move) && bypasses(state, move)

    private fun columnOf(
        state: TableState,
        who: Member,
    ) = state.columns.indexOfFirst { column -> column.any { it.who == who } }

    private fun isIn(
        state: TableState,
        who: Member,
        column: Spot.Column,
    ) = columnOf(state, who) == column.index

    /** Visible, dans une colonne ou sur le dessus de la défausse. */
    private fun isReachable(
        state: TableState,
        who: Member,
    ) = who == state.waste.lastOrNull() || who in state.visible

    /** [who] et la suite posée dessus, ou `null` si on ne peut pas les saisir ensemble. */
    fun group(
        state: TableState,
        who: Member,
    ): List<Member>? {
        if (who == state.waste.lastOrNull()) return listOf(who)
        val column = state.columns.getOrNull(columnOf(state, who)) ?: return null
        val cards = column.dropWhile { it.who != who }
        val ordered = cards.all { it.faceUp } && cards.zipWithNext().all { (below, above) -> above.who.follows(below.who) }
        return if (ordered) cards.map { it.who } else null
    }

    fun skillReady(
        state: TableState,
        who: Member,
    ): Boolean = !state.over && state.battle == null && isReachable(state, who) && (canUse(state, Action.Skill(who)) || skillTargets(state, who).isNotEmpty())

    fun skillTargets(
        state: TableState,
        who: Member,
    ): List<Spot> = (listOf(Spot.Home) + state.columns.indices.map { Spot.Column(it) }).filter { isLegal(state, Action.Skill(who, it)) }

    private fun canUse(
        state: TableState,
        action: Action.Skill,
    ): Boolean {
        val (who, to) = action
        if (who.age !in skills || !state.awake(who) || !isReachable(state, who)) return false
        val column = state.columns.getOrNull(columnOf(state, who))
        return when (who.age) {
            BABY -> {
                to == null &&
                    Member(who.family, CHILD).let { child ->
                        val pile =
                            listOf(
                                state.stock,
                                state.waste,
                                state.columns
                                    .getOrNull(columnOf(state, child))
                                    .orEmpty()
                                    .map { it.who },
                            ).find { child in it }
                        pile != null && pile.last() != child
                    }
            }

            CHILD -> {
                to != null && column != null && column.size >= 2 && column[column.size - 2].who == who &&
                    when (to) {
                        Spot.Home -> state.expected(who.family) == who.age
                        is Spot.Column -> !isIn(state, who, to) && accepts(state, to, who)
                    }
            }

            TEEN -> {
                to is Spot.Column && !isIn(state, who, to) && group(state, who) != null &&
                    state.columns
                        .getOrNull(to.index)
                        ?.lastOrNull()
                        .let { it != null && it.faceUp && it.who.age == PARENT && !who.follows(it.who) }
            }

            PARENT -> {
                to is Spot.Column && state.columns.getOrNull(to.index)?.isEmpty() == true &&
                    group(state, who) != null && column?.first()?.who != who
            }

            GRANDPARENT -> {
                to == null && guessable(state).isNotEmpty()
            }

            ELDER -> {
                to == null && !state.imposed
            }

            else -> {
                false
            }
        }
    }

    /** Les deux cartes cachées les plus proches de la surface. */
    private fun guessable(state: TableState): List<Member> =
        state.columns
            .flatMap { column -> column.withIndex().filter { !it.value.faceUp && !it.value.known }.map { it.value.who to column.size - it.index } }
            .sortedBy { it.second }
            .take(2)
            .map { it.first }

    /** [who] pourrait-il se servir de sa compétence dans la bataille en cours ? */
    fun canFightWithSkill(
        state: TableState,
        who: Member,
    ) = who.age in skills && state.awake(who) && who in state.fighters &&
        (who.age != PARENT || littleOnes(state, who) != null)

    private fun littleOnes(
        state: TableState,
        parent: Member,
    ) = state.visible.filter { it.family == parent.family && it.age <= CHILD }.maxOfOrNull { it.age }

    private fun valetCanFight(state: TableState) = rival == Rival.Valet && state.hidden.size >= LANES && state.fighters.size >= LANES

    /**
     * Aux 7 familles, on ne demande que dans une famille dont on a déjà une carte, visible ou rangée, ou dans laquelle la
     * Dame a demandé : elle s'est trahie. Et seulement une carte dont on ne sait pas déjà où elle est.
     */
    fun canAsk(
        state: TableState,
        card: Member,
    ): Boolean {
        if (card in state.known) return false
        return (state.visible + state.homes.values.flatten()).any { it.family == card.family } ||
            state.questions.any { it.byLady && it.card.family == card.family }
    }

    /** Toutes les demandes permises. */
    fun questions(state: TableState): List<Member> = Member.all.filter { canAsk(state, it) }

    // --- Ce qui se passe ---

    fun play(
        state: TableState,
        action: Action,
    ): Result {
        require(isLegal(state, action)) { "Action illégale : $action" }
        val turn = Turn(state.copy(moves = state.moves + 1))
        when (action) {
            Action.Draw -> turn.draw()
            is Action.Move -> turn.move(action)
            is Action.Skill -> turn.skill(action)
            is Action.Peek -> turn.peek(action)
            is Action.Fight -> turn.fight(action)
            is Action.Ask -> turn.ask(action.card)
        }
        turn.settle()
        return Result(turn.state, turn.happenings)
    }

    private inner class Turn(
        var state: TableState,
    ) {
        val happenings = mutableListOf<Happening>()

        fun draw() {
            if (state.stock.isEmpty() && state.waste.isNotEmpty()) {
                state = state.copy(stock = state.waste.reversed(), waste = emptyList())
                happenings += Happening.Recycled
                return
            }
            state.stock.lastOrNull()?.let { top ->
                state = state.copy(stock = state.stock.dropLast(1), waste = state.waste + top, patience = state.patience - 1)
                happenings += Happening.Drawn(top)
            }
            // Sans rien à piocher, on provoque directement l'adversaire.
            if (state.patience <= 0 || happenings.isEmpty()) rivalTurn()
        }

        private fun rivalTurn() {
            state = state.copy(patience = patience, asleep = emptySet(), turns = state.turns + 1)
            if (rival == Rival.Lady) {
                if (questions(state).isEmpty()) return ladyTurn()
                state = state.copy(asking = true)
                happenings += Happening.RoundStarted
                return
            }
            when {
                state.imposed -> {
                    state = state.copy(imposed = false)
                    happenings += Happening.ValetSkipped
                }

                valetCanFight(state) -> {
                    val battle = challenge()
                    state = state.copy(battle = battle)
                    happenings += Happening.BattleStarted(battle)
                }

                else -> {
                    happenings += Happening.ValetIdle
                }
            }
        }

        /** Le Valet pioche trois cartes cachées et ment sur l'une d'elles, parfois en citant une carte bien visible. */
        private fun challenge(): Battle {
            val luck = seed * 1_000_003 + state.turns
            val hidden = state.hidden.sortedBy { it.id }.shuffledWith(luck)
            // Une de plus que nécessaire, pour qu'on ne devine pas ses trois cartes à coup sûr.
            val cards = (if (picky) hidden.sortedByDescending { it.age }.take(LANES + 1).shuffledWith(luck + 3) else hidden).take(LANES)
            val lane = (0 until LANES).toList().shuffledWith(luck + 1).first()
            val invented =
                Member.all
                    .filter { it !in cards && it.age != cards[lane].age }
                    .shuffledWith(luck + 2)
                    .first()
            return Battle(cards, cards.mapIndexed { i, card -> if (i == lane) invented else card })
        }

        fun move(action: Action.Move) {
            val pass = needsPass(state, action)
            val group = group(state, action.who)
            // Un passe-droit extrait une carte seule, sauf si la suite entière peut suivre vers une colonne.
            val cards = if (group == null || action.to == Spot.Home) listOf(action.who) else group
            if (pass) state = state.copy(passes = state.passes - 1)
            shift(cards, action.to, pass)
        }

        private fun shift(
            cards: List<Member>,
            to: Spot,
            pass: Boolean = false,
        ) {
            take(cards)
            state =
                when (to) {
                    Spot.Home -> {
                        val family = cards.single().family
                        state.copy(homes = state.homes + (family to (state.homes.getValue(family) + cards).sortedBy { it.age }))
                    }

                    is Spot.Column -> {
                        state.copy(
                            columns =
                                state.columns.mapIndexed { i, column ->
                                    if (i == to.index) column + cards.map { Placed(it, faceUp = true) } else column
                                },
                        )
                    }
                }
            // La carte découverte se voit après le déplacement, pas avant.
            happenings.add(happenings.indexOfLast { it is Happening.Revealed }.takeIf { it >= 0 } ?: happenings.size, Happening.Moved(cards, to))
        }

        private fun take(cards: List<Member>) {
            state =
                state.copy(
                    waste = state.waste.filter { it !in cards },
                    columns =
                        state.columns.map { column ->
                            val left = column.filter { it.who !in cards }
                            val top = left.lastOrNull()
                            if (left.size == column.size || top == null || top.faceUp) {
                                left
                            } else {
                                happenings += Happening.Revealed(top.who)
                                left.dropLast(1) + Placed(top.who, faceUp = true)
                            }
                        },
                )
        }

        fun skill(action: Action.Skill) {
            val who = action.who
            happenings += Happening.SkillUsed(who)
            tire(who)
            when (who.age) {
                BABY -> {
                    raise(Member(who.family, CHILD))
                }

                CHILD -> {
                    shift(listOf(who), action.to!!)
                }

                TEEN, PARENT -> {
                    shift(group(state, who)!!, action.to!!)
                }

                GRANDPARENT -> {
                    val cards = guessable(state)
                    state = state.copy(columns = state.columns.map { column -> column.map { if (it.who in cards) it.copy(known = true) else it } })
                    happenings += Happening.Guessed(cards)
                }

                ELDER -> {
                    state = state.copy(imposed = true)
                }
            }
        }

        private fun tire(who: Member) {
            state = if (who.age == ELDER) state.copy(exhausted = state.exhausted + who) else state.copy(asleep = state.asleep + who)
        }

        private fun raise(who: Member) {
            fun List<Member>.raised() = if (who in this) this - who + who else this
            state =
                state.copy(
                    stock = state.stock.raised(),
                    waste = state.waste.raised(),
                    columns =
                        state.columns.map { column ->
                            if (column.none { it.who == who }) column else column.filter { it.who != who } + Placed(who, faceUp = true)
                        },
                )
            happenings += Happening.Raised(who)
        }

        fun peek(action: Action.Peek) {
            val battle = state.battle!!
            happenings += Happening.SkillUsed(action.who)
            tire(action.who)
            state = state.copy(battle = battle.copy(peeked = battle.peeked + action.lane, skillSpent = true))
        }

        fun fight(action: Action.Fight) {
            val battle = state.battle!!
            val before = state
            action.skill?.let { tire(it) }
            val lanes =
                action.mine.mapIndexed { i, mine ->
                    val theirs = battle.cards[i]
                    val lane =
                        if (action.accuse == i) {
                            Lane(mine, theirs, battle.claims[i], if (battle.lie == i) Outcome.Win else Outcome.Loss)
                        } else {
                            duel(before, action, mine, theirs, battle.claims[i])
                        }
                    lane
                }
            val balance =
                lanes.sumOf {
                    if (it.outcome == Outcome.Win) {
                        1
                    } else if (it.outcome == Outcome.Loss) {
                        -1
                    } else {
                        0
                    }
                }
            val outcome =
                if (balance > 0) {
                    Outcome.Win
                } else if (balance < 0) {
                    Outcome.Loss
                } else {
                    Outcome.Tie
                }
            // Il garde la plus âgée des cartes battues.
            val hostage = if (outcome == Outcome.Loss) action.mine.filterIndexed { i, _ -> lanes[i].outcome == Outcome.Loss }.maxBy { it.age } else null
            state = state.copy(battle = null)
            happenings += Happening.BattleEnded(lanes, outcome, action.accuse?.let { it == battle.lie }, hostage)
            if (outcome == Outcome.Win) {
                state = state.copy(passes = state.passes + 1, victories = state.victories + 1)
                freeHostage()
            }
            if (hostage != null) {
                take(listOf(hostage))
                state = state.copy(hostages = state.hostages + hostage)
            }
        }

        private fun duel(
            before: TableState,
            action: Action.Fight,
            mine: Member,
            theirs: Member,
            claim: Member,
        ): Lane {
            fun compare(age: Int) =
                if (age > theirs.age) {
                    Outcome.Win
                } else if (age < theirs.age) {
                    Outcome.Loss
                } else {
                    Outcome.Tie
                }
            val plain = Lane(mine, theirs, claim, compare(mine.age))
            if (mine != action.skill) return plain
            return when (mine.age) {
                BABY -> {
                    if (plain.outcome != Outcome.Loss) {
                        plain
                    } else {
                        before.visible
                            .filter { it.family == mine.family && it !in action.mine }
                            .maxByOrNull { it.age }
                            ?.let { Lane(it, theirs, claim, compare(it.age)) } ?: plain
                    }
                }

                CHILD -> {
                    if (plain.outcome == Outcome.Loss) plain.copy(outcome = Outcome.Tie) else plain
                }

                TEEN -> {
                    plain.copy(outcome = compare(2 * theirs.age - mine.age))
                }

                PARENT -> {
                    plain.copy(outcome = compare(mine.age + (littleOnes(before, mine) ?: 0)))
                }

                ELDER -> {
                    plain.copy(outcome = Outcome.Win)
                }

                else -> {
                    plain
                }
            }
        }

        private fun freeHostage() {
            val freed = state.hostages.lastOrNull() ?: return
            happenings += Happening.HostageFreed(freed)
            state = state.copy(waste = state.waste + freed, hostages = state.hostages - freed)
        }

        /** Le joueur demande [card]. S'il tombe juste, il redemande ; sinon la Dame pioche, puis demande à son tour. */
        fun ask(card: Member) {
            if (card in state.hand) {
                state = state.copy(hand = state.hand - card, waste = state.waste + card, questions = state.questions + Question(card, byLady = false, granted = true))
                happenings += Happening.Answered(card, true, null)
                if (state.hand.isEmpty()) {
                    state = state.copy(asking = false)
                } else if (questions(state).isEmpty()) {
                    state = state.copy(asking = false)
                    ladyTurn()
                }
                return
            }
            val drawn = state.stock.lastOrNull()
            state =
                state.copy(
                    stock = state.stock.dropLast(if (drawn != null) 1 else 0),
                    hand = state.hand + listOfNotNull(drawn),
                    asking = false,
                    questions = state.questions + Question(card, byLady = false, granted = false, drew = drawn != null),
                )
            happenings += Happening.Answered(card, false, drawn)
            ladyTurn()
        }

        /**
         * La Dame voit la table comme nous : elle demande une carte libre d'une famille qu'elle tient. S'il n'y en a pas,
         * elle demande au hasard dans ses familles, et pioche. Elle ne demande qu'une fois par manche : si elle
         * redemandait comme nous, elle raflerait tout ce qui dépasse.
         */
        private fun ladyTurn() {
            if (state.lost || state.hand.isEmpty()) return
            if (state.imposed) {
                state = state.copy(imposed = false)
                happenings += Happening.LadySilenced
                return
            }
            // Ce que son carnet lui a appris, elle vient le chercher sous nos cartes, en plus de sa demande.
            state.spiedHidden.firstOrNull()?.let { card ->
                happenings += Happening.LadyReached(card)
                take(listOf(card))
                state = state.copy(hand = state.hand + card, questions = state.questions + Question(card, byLady = true, granted = true))
                if (state.lost) return
            }
            val families = state.hand.map { it.family }.toSet()
            val luck = seed * 1_000_003 + state.turns * 31L + state.questions.size
            val target =
                state.free
                    .filter { it.family in families }
                    .sortedBy { it.id }
                    .shuffledWith(luck)
                    .firstOrNull()
            if (target != null) {
                happenings += Happening.LadyAsked(target, true, null)
                take(listOf(target))
                state = state.copy(hand = state.hand + target, questions = state.questions + Question(target, byLady = true, granted = true))
                return
            }
            val stored = state.homes.values.flatten()
            val wish =
                Member.all
                    .filter { it.family in families && it !in state.hand && it !in stored }
                    .sortedBy { it.id }
                    .shuffledWith(luck)
                    .firstOrNull() ?: return
            val drawn = state.stock.lastOrNull()
            state =
                state.copy(
                    stock = state.stock.dropLast(if (drawn != null) 1 else 0),
                    hand = state.hand + listOfNotNull(drawn),
                    questions = state.questions + Question(wish, byLady = true, granted = false, drew = drawn != null),
                )
            happenings += Happening.LadyAsked(wish, false, drawn)
        }

        /** Après chaque action : l'adversaire a-t-il encore de quoi jouer, et la table est-elle finie ? */
        fun settle() {
            if (state.lost) {
                happenings += Happening.Lost
                return
            }
            if (rival == Rival.Lady) {
                if (state.hand.isEmpty() && !state.emptied) {
                    state = state.copy(emptied = true, asking = false)
                    happenings += Happening.Emptied
                }
                return
            }
            if (state.battle == null && state.hidden.size < LANES) {
                state = state.copy(unmasked = true)
                happenings += Happening.Unmasked
            }
        }
    }

    companion object {
        const val COLUMNS = 5
        const val PATIENCE = 3
        const val HAND = 5

        /** La Dame joue sur quatre colonnes : la pioche est plus grosse, et sa main pèse plus lourd. */
        const val LADY_COLUMNS = 4
        val ALL_SKILLS: Set<Int> = (BABY..ELDER).toSet()
        val FIRST_SKILLS: Set<Int> = setOf(CHILD, PARENT)
    }
}
