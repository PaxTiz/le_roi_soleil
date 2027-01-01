package solitaire.engine.families

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import solitaire.engine.families.Family.Actor
import solitaire.engine.families.Family.Knight
import solitaire.engine.families.Family.Puppet
import solitaire.engine.families.Family.Wig

private fun up(vararg cards: Member) = cards.map { Placed(it, faceUp = true) }

private fun down(vararg cards: Member) = cards.map { Placed(it, faceUp = false) }

/** Table dont on choisit les colonnes ; toutes les autres cartes vont dans la pioche. */
private fun table(
    vararg columns: List<Placed>,
    waste: List<Member> = emptyList(),
    stored: List<Member> = emptyList(),
): TableState {
    val used = columns.flatMap { column -> column.map { it.who } } + waste + stored
    return TableState(columns.toList(), Member.all - used.toSet(), waste, Family.entries.associateWith { f -> stored.filter { it.family == f } })
}

class FamilyGameTest {
    private val game = FamilyGame(1)
    private val home = Spot.Home

    private fun column(i: Int) = Spot.Column(i)

    private fun allCards(state: TableState) = state.columns.flatten().map { it.who } + state.stock + state.waste + state.hostages + state.homes.values.flatten() + state.hand

    @Test
    fun `cards stack by age and camp`() {
        val state = table(up(Member(Wig, 4)), up(Member(Actor, 3)), up(Member(Knight, 3)), emptyList(), up(Member(Puppet, 6)))
        assertTrue(game.isLegal(state, Action.Move(Member(Actor, 3), column(0))))
        assertFalse(game.isLegal(state, Action.Move(Member(Knight, 3), column(0))), "même camp")
        assertFalse(game.isLegal(state, Action.Move(Member(Wig, 4), column(3))), "seul un ancêtre ouvre une colonne")
        assertTrue(game.isLegal(state, Action.Move(Member(Puppet, 6), column(3))))
    }

    @Test
    fun `a teen disobeys, a parent carries, a child sneaks out`() {
        val teen = Member(Knight, 3)
        val state = table(up(Member(Wig, 4)), down(Member(Puppet, 1)) + up(teen, Member(Actor, 2)), emptyList())
        val after = game.play(state, Action.Skill(teen, column(0)))
        assertEquals(listOf(4, 3, 2), after.state.columns[0].map { it.who.age }, "la suite accompagne l'ado")
        assertTrue(
            after.state.columns[1]
                .single()
                .faceUp,
        )
        assertFalse(game.skillReady(after.state, teen), "l'ado dort")

        val parent = Member(Actor, 4)
        val carried = game.play(table(down(Member(Wig, 1)) + up(parent, Member(Knight, 3)), emptyList()), Action.Skill(parent, column(1))).state
        assertEquals(listOf(4, 3), carried.columns[1].map { it.who.age })

        val child = Member(Wig, 2)
        val sneaky = table(up(child, Member(Actor, 1)), up(Member(Knight, 5)), stored = listOf(Member(Wig, 1)))
        assertEquals(
            listOf(Member(Actor, 1)),
            game
                .play(sneaky, Action.Skill(child, home))
                .state.columns[0]
                .map { it.who },
        )
    }

    @Test
    fun `a baby calls, a grandparent guesses, an elder silences the valet`() {
        val baby = Member(Wig, 1)
        val called = game.play(table(up(baby), down(Member(Wig, 2)) + up(Member(Puppet, 5))), Action.Skill(baby)).state
        assertEquals(Placed(Member(Wig, 2), faceUp = true), called.columns[1].last())

        val wise = Member(Actor, 5)
        val guessed = game.play(table(up(wise), down(Member(Knight, 1), Member(Knight, 2), Member(Knight, 3)) + up(Member(Puppet, 4))), Action.Skill(wise)).state
        assertEquals(listOf(false, true, true), guessed.columns[1].take(3).map { it.known })
        assertFalse(Member(Knight, 3) in guessed.hidden)

        val elder = Member(Puppet, 6)
        var state = table(up(elder), up(Member(Knight, 4)), up(Member(Wig, 4)), waste = listOf(Member(Actor, 1))).copy(patience = 1)
        state = game.play(state, Action.Skill(elder)).state
        val turn = game.play(state, Action.Draw)
        assertTrue(Happening.ValetSkipped in turn.happenings)
        assertNull(turn.state.battle)
        assertFalse(turn.state.awake(elder), "l'ancêtre dort pour toute la table")
    }

    /** Bataille truquée : ancêtre Marionnette, bébé Comédien, et un mensonge sur la troisième carte. */
    private fun battle(vararg fighters: Member): TableState {
        val cards = listOf(Member(Puppet, 6), Member(Actor, 1), Member(Knight, 5))
        val claims = listOf(cards[0], cards[1], Member(Wig, 1))
        return table(*fighters.map { up(it) }.toTypedArray()).copy(battle = Battle(cards, claims))
    }

    @Test
    fun `winning a battle grants a pass and frees the hostage`() {
        val mine = listOf(Member(Wig, 1), Member(Knight, 2), Member(Wig, 4))
        val captive = Member(Actor, 3)
        val start = battle(*mine.toTypedArray()).let { it.copy(hostages = listOf(captive), stock = it.stock - captive) }
        val result = game.play(start, Action.Fight(mine, accuse = 2))
        val ended = result.happenings.filterIsInstance<Happening.BattleEnded>().single()
        assertEquals(listOf(Outcome.Loss, Outcome.Win, Outcome.Win), ended.lanes.map { it.outcome })
        assertEquals(Outcome.Win, ended.outcome)
        assertEquals(1, result.state.passes)
        assertEquals(captive, result.state.waste.last())

        // Le passe-droit autorise un rangement normalement interdit, une seule fois.
        val stored = game.play(result.state, Action.Move(Member(Wig, 4), home)).state
        assertEquals(0, stored.passes)
        assertEquals(1, stored.expected(Wig))
        assertFalse(game.isLegal(stored, Action.Move(Member(Knight, 2), home)))
    }

    @Test
    fun `losing a battle costs the oldest beaten card, and a second hostage ends the table`() {
        val mine = listOf(Member(Wig, 5), Member(Knight, 1), Member(Wig, 2))
        val state = battle(*mine.toTypedArray())
        val lost = game.play(state, Action.Fight(mine, accuse = 1))
        assertEquals(listOf(Member(Wig, 5)), lost.state.hostages)
        assertEquals(24, allCards(lost.state).toSet().size)
        val held = listOf(Member(Actor, 3))
        val end = game.play(state.copy(hostages = held, stock = state.stock - held.toSet()), Action.Fight(mine, accuse = 1))
        assertTrue(end.state.lost)
        assertTrue(Happening.Lost in end.happenings)
    }

    @Test
    fun `each age fights with its own skill, once per battle`() {
        fun outcomes(
            mine: List<Member>,
            skill: Member,
            extra: List<Member> = emptyList(),
        ): List<Outcome> {
            val state = battle(*(mine + extra).toTypedArray())
            assertTrue(game.isLegal(state, Action.Fight(mine, skill = skill)))
            return game
                .play(state, Action.Fight(mine, skill = skill))
                .happenings
                .filterIsInstance<Happening.BattleEnded>()
                .single()
                .lanes
                .map { it.outcome }
        }
        val others = listOf(Member(Wig, 2), Member(Wig, 6))

        fun first(
            who: Member,
            vararg extra: Member,
        ) = outcomes(listOf(who) + others, who, extra.toList()).first()
        assertEquals(Outcome.Tie, first(Member(Knight, 2)), "l'enfant fuit l'ancêtre")
        assertEquals(Outcome.Win, first(Member(Knight, 3)), "l'ado inverse la règle")
        assertEquals(Outcome.Tie, first(Member(Knight, 4), Member(Knight, 2)), "le parent ajoute l'âge du petit")
        assertEquals(Outcome.Win, first(Member(Knight, 6)), "l'ancêtre gagne d'office")
        assertEquals(Outcome.Tie, first(Member(Knight, 1), Member(Knight, 6)), "un proche remplace le bébé")

        val wise = Member(Knight, 5 - 1 + 1)
        val state = battle(Member(Wig, 5), Member(Knight, 2), Member(Knight, 6))
        val peeked = game.play(state, Action.Peek(Member(Wig, 5), 2)).state
        assertEquals(setOf(2), peeked.battle!!.peeked)
        assertFalse(game.isLegal(peeked, Action.Fight(peeked.fighters, skill = Member(Knight, 6))), "une compétence par bataille")
        assertEquals(5, wise.age)
    }

    @Test
    fun `the valet lies exactly once and never uses a visible card`() {
        var battles = 0
        for (seed in 1L..300L) {
            val game = FamilyGame(seed)
            var state = game.deal()
            while (state.battle == null) state = game.play(state, Action.Draw).state
            val battle = state.battle
            assertEquals(1, battle.cards.indices.count { battle.cards[it] != battle.claims[it] })
            assertTrue(state.hidden.containsAll(battle.cards))
            assertEquals(3, battle.claims.toSet().size)
            battles++
        }
        assertEquals(300, battles)
    }

    @Test
    fun `undo stops at any information gained`() {
        val session = FamilySession(FamilyGame(3))
        val start = session.state
        session.play(Action.Draw)
        assertTrue(session.undo())
        assertEquals(start, session.state)
        while (session.state.battle == null) session.play(Action.Draw)
        assertFalse(session.canUndo, "le Valet a joué")
    }

    @Test
    fun `whole games keep every card, can be replayed, and usually end`() {
        for (seed in 1L..60L) {
            val game = FamilyGame(seed)
            val session = playOut(game)
            assertTrue(session.state.over, "la table $seed doit se terminer")
            assertEquals(24, allCards(session.state).size)
            assertEquals(24, allCards(session.state).toSet().size)
            assertEquals(session.state, assertNotNull(FamilySession.restore(FamilyGame(seed), session.encode())).state)
        }
        assertNull(FamilySession.restore(game, "D M99>H"))
        assertNull(FamilySession.restore(game, "n'importe quoi"))
    }
}

/** La table de la Dame : les 7 familles remplacent la bataille. */
class LadyTest {
    private val lady = FamilyGame(5, columns = FamilyGame.LADY_COLUMNS, rival = Rival.Lady)

    private fun allCards(state: TableState) = state.columns.flatten().map { it.who } + state.stock + state.waste + state.homes.values.flatten() + state.hand

    private fun untilRound(session: FamilySession) {
        while (!session.state.asking && !session.state.over) assertNotNull(session.play(Action.Draw))
    }

    @Test
    fun `the Lady holds five cards from the deal, and asks after three draws`() {
        val session = FamilySession(lady)
        val start = session.state
        assertEquals(FamilyGame.HAND, start.hand.size)
        assertEquals(24, allCards(start).toSet().size)
        assertTrue(start.hand.none { it in start.visible })
        repeat(2) { session.play(Action.Draw) }
        assertFalse(session.state.asking)
        val happenings = session.play(Action.Draw)!!
        assertTrue(Happening.RoundStarted in happenings)
        assertTrue(session.state.asking)
        assertFalse(lady.isLegal(session.state, Action.Draw), "pendant les 7 familles, on ne pioche pas")
    }

    @Test
    fun `one asks only in a family one already shows, and only for a card one cannot locate`() {
        val session = FamilySession(lady)
        untilRound(session)
        val state = session.state
        val shown = (state.visible + state.homes.values.flatten()).map { it.family }.toSet() + state.questions.filter { it.byLady }.map { it.card.family }
        for (card in Member.all) {
            val legal = lady.isLegal(state, Action.Ask(card))
            assertEquals(card.family in shown && card !in state.known, legal, "$card")
        }
    }

    @Test
    fun `a right guess lands on the waste and one asks again, a wrong one lets the Lady draw and ask`() {
        val session = FamilySession(lady)
        untilRound(session)
        val state = session.state
        val right = lady.questions(state).firstOrNull { it in state.hand }
        if (right != null) {
            val happenings = session.play(Action.Ask(right))!!
            assertEquals(Happening.Answered(right, true, null), happenings.first())
            assertEquals(right, session.state.waste.last())
            assertEquals(state.hand - right, session.state.hand)
            assertTrue(session.state.asking || session.state.over || happenings.any { it is Happening.LadyAsked })
        }
        untilRound(session)
        val before = session.state
        val wrong = lady.questions(before).first { it !in before.hand }
        val happenings = session.play(Action.Ask(wrong))!!
        val answered = happenings.filterIsInstance<Happening.Answered>().single()
        assertFalse(answered.granted)
        assertEquals(before.stock.last(), answered.drawn)
        assertFalse(session.state.asking)
        val asked = happenings.filterIsInstance<Happening.LadyAsked>().single()
        if (asked.granted) assertTrue(asked.card in before.free && asked.card in session.state.hand)
        assertTrue(before.hand.plus(answered.drawn!!).any { it.family == asked.card.family }, "elle ne demande que dans ses familles")
        assertEquals(24, allCards(session.state).toSet().size)
    }

    @Test
    fun `the table is won when her hand is empty, and lost when it reaches eight`() {
        val start = lady.deal()
        val last = start.hand.first()
        val one = start.copy(hand = listOf(last), asking = true, columns = start.columns.map { c -> c.map { it.copy(faceUp = true) } })
        val won = lady.play(one, Action.Ask(last))
        assertTrue(won.state.won)
        assertTrue(Happening.Emptied in won.happenings)
        val pool = start.stock + start.hand
        val seven = start.copy(hand = pool.take(7), stock = pool.drop(7))
        assertFalse(seven.lost)
        assertTrue(seven.copy(hand = seven.hand + seven.stock.first()).lost)
    }

    @Test
    fun `her notebook tells her where two hidden cards are, and she reaches under ours to take them`() {
        var reached = 0
        for (seed in 1L..40L) {
            val game = FamilyGame(seed, columns = FamilyGame.LADY_COLUMNS, rival = Rival.Lady, spied = 2)
            val start = game.deal()
            assertEquals(2, start.spied.size)
            assertTrue(start.spied.all { it in start.spiedHidden }, "elle n'a lu que des cartes cachées")
            assertTrue(start.spied.none { it in start.known }, "nous, on ne sait toujours pas ce que c'est")
            val session = playOut(game)
            val first = FamilySession(game)
            while (first.state.turns == 0) first.play(Action.Draw)
            while (first.state.asking) first.play(Action.Ask(game.questions(first.state).first()))
            assertTrue(first.state.over || start.spied.any { it in first.state.hand } || first.state.spiedHidden.size < 2, "elle se sert dès son premier tour")
            reached += session.state.questions.count { it.byLady && it.granted && it.card in start.spied }
            assertEquals(24, allCards(session.state).toSet().size)
            assertEquals(session.state, assertNotNull(FamilySession.restore(game, session.encode())).state)
        }
        assertTrue(reached > 0, "le carnet doit servir")
        assertTrue(FamilyGame(1, columns = FamilyGame.LADY_COLUMNS, rival = Rival.Lady).deal().spied.isEmpty())
    }

    @Test
    fun `whole tables against the Lady keep every card, replay, and end`() {
        for (seed in 1L..60L) {
            val game = FamilyGame(seed, columns = FamilyGame.LADY_COLUMNS, rival = Rival.Lady)
            val session = playOut(game)
            assertTrue(session.state.over, "la table $seed doit se terminer")
            assertEquals(24, allCards(session.state).size)
            assertEquals(24, allCards(session.state).toSet().size)
            assertEquals(session.state, assertNotNull(FamilySession.restore(FamilyGame(seed, columns = FamilyGame.LADY_COLUMNS, rival = Rival.Lady), session.encode())).state)
        }
    }
}

/** Laisse le conseiller jouer une table entière. [careful] : cherche le mensonge du Valet au lieu de se battre au hasard. */
fun playOut(
    game: FamilyGame,
    careful: Boolean = true,
    limit: Int = 400,
): FamilySession {
    val session = FamilySession(game)
    val advisor = Advisor(game)
    val dice = kotlin.random.Random(game.seed)
    while (!session.state.over && session.actions.size < limit) {
        val state = session.state
        val action =
            when {
                state.asking && !careful -> Action.Ask(game.questions(state).random(dice))
                state.battle == null -> advisor.suggest(state) ?: break
                careful -> advisor.fight(state)
                else -> Action.Fight(state.fighters.shuffled(dice).take(3))
            }
        session.play(action)
    }
    return session
}

/** Réglage de la difficulté : `SOLITAIRE_SIMULATION=1000 ./kotlin test -m engine`. */
class SimulationTest {
    @Test
    fun lady() {
        val games = System.getenv("SOLITAIRE_SIMULATION")?.toIntOrNull() ?: return

        fun List<Int>.median() = if (isEmpty()) 0 else sorted()[size / 2]
        for (columns in listOf(4, 5)) {
            for (hand in listOf(4, 5, 6)) {
                for (skills in listOf(FamilyGame.ALL_SKILLS, FamilyGame.FIRST_SKILLS)) {
                    for (careful in listOf(true, false)) {
                        val ends = (1L..games).map { playOut(FamilyGame(it, skills, columns, rival = Rival.Lady, hand = hand), careful) }
                        val done = ends.filter { it.state.over }
                        println(
                            "DAME $columns colonnes, main $hand, ${"${skills.size} compétences"}, ${if (careful) "attentif" else "au hasard"} : " +
                                "gagnées ${ends.count { it.state.won } * 100 / games} %, perdues ${ends.count { it.state.lost } * 100 / games} %, " +
                                "sans fin ${(games - done.size) * 100 / games} % | coups ${done.map { it.state.moves }.median()}, " +
                                "manches ${done.map { it.state.turns }.median()}, demandes réussies ${done.map { s -> s.state.questions.count { !it.byLady && it.granted } }.median()}, " +
                                "prises par elle ${done.map { s -> s.state.questions.count { it.byLady && it.granted } }.median()}",
                        )
                    }
                }
            }
        }
    }

    /** Les duels, avec chacun des caprices. */
    @Test
    fun duels() {
        val games = System.getenv("SOLITAIRE_SIMULATION")?.toIntOrNull() ?: return
        for (act in Act.entries) {
            for (caprice in Caprice.entries.filter { it.rival == act.rival }) {
                for (skills in listOf(FamilyGame.FIRST_SKILLS, FamilyGame.ALL_SKILLS)) {
                    val rules = generateSequence(0L) { it + 1 }.map { Journey(it, skills, listOf(Place.Throne), settled = false, sprung = true, act = act) }.first { it.caprice == caprice }.table
                    val rates = listOf(true, false).map { careful -> (1L..games).count { playOut(rules.game(it), careful).state.won } * 100 / games }
                    println("DUEL $caprice, ${skills.size} compétences : ${rates[0]} % en jouant bien, ${rates[1]} % au hasard")
                }
            }
        }
    }

    /** Les tables des salons : ordinaires, le duel (elle joue toutes les deux cartes), et le carnet. */
    @Test
    fun salons() {
        val games = System.getenv("SOLITAIRE_SIMULATION")?.toIntOrNull() ?: return
        for (patience in listOf(3, 2)) {
            for (spied in listOf(0, 2)) {
                for (skills in listOf(FamilyGame.FIRST_SKILLS, FamilyGame.ALL_SKILLS)) {
                    for (careful in listOf(true, false)) {
                        val ends = (1L..games).map { playOut(FamilyGame(it, skills, FamilyGame.LADY_COLUMNS, patience, rival = Rival.Lady, spied = spied), careful) }
                        println(
                            "SALON patience $patience, carnet $spied, ${skills.size} compétences, ${if (careful) "attentif" else "au hasard"} : " +
                                "gagnées ${ends.count { it.state.won } * 100 / games} %, perdues ${ends.count { it.state.lost } * 100 / games} %",
                        )
                    }
                }
            }
        }
    }

    @Test
    fun simulate() {
        val games = System.getenv("SOLITAIRE_SIMULATION")?.toIntOrNull() ?: return

        fun List<Int>.median() = if (isEmpty()) 0 else sorted()[size / 2]
        for (columns in listOf(4, 5)) {
            for (patience in listOf(2, 3, 4)) {
                for (skills in listOf(FamilyGame.ALL_SKILLS, FamilyGame.FIRST_SKILLS)) {
                    for (careful in listOf(true, false)) {
                        val ends = (1L..games).map { playOut(FamilyGame(it, skills, columns, patience), careful) }
                        val done = ends.filter { it.state.over }
                        println(
                            "SIM $columns colonnes, patience $patience, ${skills.size} compétences, ${if (careful) "attentif" else "au hasard"} : " +
                                "gagnées ${ends.count { it.state.won } * 100 / games} %, perdues ${ends.count { it.state.lost } * 100 / games} %, " +
                                "sans fin ${(games - done.size) * 100 / games} % | coups ${done.map { it.state.moves }.median()}, " +
                                "tours du Valet ${done.map { it.state.turns }.median()}, batailles gagnées ${done.map { it.state.victories }.median()}",
                        )
                    }
                }
            }
        }
    }
}
