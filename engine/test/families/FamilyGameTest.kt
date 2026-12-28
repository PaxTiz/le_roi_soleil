package solitaire.engine.families

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import solitaire.engine.families.Family.Dino
import solitaire.engine.families.Family.Ghost
import solitaire.engine.families.Family.Pirate
import solitaire.engine.families.Family.Robot

private fun up(vararg cards: Member) = cards.map { Placed(it, faceUp = true) }
private fun down(vararg cards: Member) = cards.map { Placed(it, faceUp = false) }

/** Table dont on choisit les colonnes ; toutes les autres cartes vont dans la pioche. */
private fun table(vararg columns: List<Placed>, waste: List<Member> = emptyList(), stored: List<Member> = emptyList()): TableState {
    val used = columns.flatMap { column -> column.map { it.who } } + waste + stored
    return TableState(columns.toList(), Member.all - used.toSet(), waste, Family.entries.associateWith { f -> stored.filter { it.family == f } })
}

class FamilyGameTest {
    private val game = FamilyGame(1)
    private val home = Spot.Home
    private fun column(i: Int) = Spot.Column(i)
    private fun allCards(state: TableState) = state.columns.flatten().map { it.who } + state.stock + state.waste + state.hostages + state.homes.values.flatten()

    @Test
    fun `cards stack by age and camp`() {
        val state = table(up(Member(Pirate, 4)), up(Member(Ghost, 3)), up(Member(Dino, 3)), emptyList(), up(Member(Robot, 6)))
        assertTrue(game.isLegal(state, Action.Move(Member(Ghost, 3), column(0))))
        assertFalse(game.isLegal(state, Action.Move(Member(Dino, 3), column(0))), "même camp")
        assertFalse(game.isLegal(state, Action.Move(Member(Pirate, 4), column(3))), "seul un ancêtre ouvre une colonne")
        assertTrue(game.isLegal(state, Action.Move(Member(Robot, 6), column(3))))
    }

    @Test
    fun `a teen disobeys, a parent carries, a child sneaks out`() {
        val teen = Member(Dino, 3)
        val state = table(up(Member(Pirate, 4)), down(Member(Robot, 1)) + up(teen, Member(Ghost, 2)), emptyList())
        val after = game.play(state, Action.Skill(teen, column(0)))
        assertEquals(listOf(4, 3, 2), after.state.columns[0].map { it.who.age }, "la suite accompagne l'ado")
        assertTrue(after.state.columns[1].single().faceUp)
        assertFalse(game.skillReady(after.state, teen), "l'ado dort")

        val parent = Member(Ghost, 4)
        val carried = game.play(table(down(Member(Pirate, 1)) + up(parent, Member(Dino, 3)), emptyList()), Action.Skill(parent, column(1))).state
        assertEquals(listOf(4, 3), carried.columns[1].map { it.who.age })

        val child = Member(Pirate, 2)
        val sneaky = table(up(child, Member(Ghost, 1)), up(Member(Dino, 5)), stored = listOf(Member(Pirate, 1)))
        assertEquals(listOf(Member(Ghost, 1)), game.play(sneaky, Action.Skill(child, home)).state.columns[0].map { it.who })
    }

    @Test
    fun `a baby calls, a grandparent guesses, an elder silences the valet`() {
        val baby = Member(Pirate, 1)
        val called = game.play(table(up(baby), down(Member(Pirate, 2)) + up(Member(Robot, 5))), Action.Skill(baby)).state
        assertEquals(Placed(Member(Pirate, 2), faceUp = true), called.columns[1].last())

        val wise = Member(Ghost, 5)
        val guessed = game.play(table(up(wise), down(Member(Dino, 1), Member(Dino, 2), Member(Dino, 3)) + up(Member(Robot, 4))), Action.Skill(wise)).state
        assertEquals(listOf(false, true, true), guessed.columns[1].take(3).map { it.known })
        assertFalse(Member(Dino, 3) in guessed.hidden)

        val elder = Member(Robot, 6)
        var state = table(up(elder), up(Member(Dino, 4)), up(Member(Pirate, 4)), waste = listOf(Member(Ghost, 1))).copy(patience = 1)
        state = game.play(state, Action.Skill(elder)).state
        val turn = game.play(state, Action.Draw)
        assertTrue(Happening.ValetSkipped in turn.happenings)
        assertNull(turn.state.battle)
        assertFalse(turn.state.awake(elder), "l'ancêtre dort pour toute la table")
    }

    /** Bataille truquée : ancêtre robot, bébé fantôme, et un mensonge sur la troisième carte. */
    private fun battle(vararg fighters: Member): TableState {
        val cards = listOf(Member(Robot, 6), Member(Ghost, 1), Member(Dino, 5))
        val claims = listOf(cards[0], cards[1], Member(Pirate, 1))
        return table(*fighters.map { up(it) }.toTypedArray()).copy(battle = Battle(cards, claims))
    }

    @Test
    fun `winning a battle grants a pass and frees the hostage`() {
        val mine = listOf(Member(Pirate, 1), Member(Dino, 2), Member(Pirate, 4))
        val captive = Member(Ghost, 3)
        val start = battle(*mine.toTypedArray()).let { it.copy(hostages = listOf(captive), stock = it.stock - captive) }
        val result = game.play(start, Action.Fight(mine, accuse = 2))
        val ended = result.happenings.filterIsInstance<Happening.BattleEnded>().single()
        assertEquals(listOf(Outcome.Loss, Outcome.Win, Outcome.Win), ended.lanes.map { it.outcome })
        assertEquals(Outcome.Win, ended.outcome)
        assertEquals(1, result.state.passes)
        assertEquals(captive, result.state.waste.last())

        // Le passe-droit autorise un rangement normalement interdit, une seule fois.
        val stored = game.play(result.state, Action.Move(Member(Pirate, 4), home)).state
        assertEquals(0, stored.passes)
        assertEquals(1, stored.expected(Pirate))
        assertFalse(game.isLegal(stored, Action.Move(Member(Dino, 2), home)))
    }

    @Test
    fun `losing a battle costs the oldest beaten card, and a second hostage ends the table`() {
        val mine = listOf(Member(Pirate, 5), Member(Dino, 1), Member(Pirate, 2))
        val state = battle(*mine.toTypedArray())
        val lost = game.play(state, Action.Fight(mine, accuse = 1))
        assertEquals(listOf(Member(Pirate, 5)), lost.state.hostages)
        assertEquals(24, allCards(lost.state).toSet().size)
        val held = listOf(Member(Ghost, 3))
        val end = game.play(state.copy(hostages = held, stock = state.stock - held.toSet()), Action.Fight(mine, accuse = 1))
        assertTrue(end.state.lost)
        assertTrue(Happening.Lost in end.happenings)
    }

    @Test
    fun `each age fights with its own skill, once per battle`() {
        fun outcomes(mine: List<Member>, skill: Member, extra: List<Member> = emptyList()): List<Outcome> {
            val state = battle(*(mine + extra).toTypedArray())
            assertTrue(game.isLegal(state, Action.Fight(mine, skill = skill)))
            return game.play(state, Action.Fight(mine, skill = skill)).happenings.filterIsInstance<Happening.BattleEnded>().single().lanes.map { it.outcome }
        }
        val others = listOf(Member(Pirate, 2), Member(Pirate, 6))
        fun first(who: Member, vararg extra: Member) = outcomes(listOf(who) + others, who, extra.toList()).first()
        assertEquals(Outcome.Tie, first(Member(Dino, 2)), "l'enfant fuit l'ancêtre")
        assertEquals(Outcome.Win, first(Member(Dino, 3)), "l'ado inverse la règle")
        assertEquals(Outcome.Tie, first(Member(Dino, 4), Member(Dino, 2)), "le parent ajoute l'âge du petit")
        assertEquals(Outcome.Win, first(Member(Dino, 6)), "l'ancêtre gagne d'office")
        assertEquals(Outcome.Tie, first(Member(Dino, 1), Member(Dino, 6)), "un proche remplace le bébé")

        val wise = Member(Dino, 5 - 1 + 1)
        val state = battle(Member(Pirate, 5), Member(Dino, 2), Member(Dino, 6))
        val peeked = game.play(state, Action.Peek(Member(Pirate, 5), 2)).state
        assertEquals(setOf(2), peeked.battle!!.peeked)
        assertFalse(game.isLegal(peeked, Action.Fight(peeked.fighters, skill = Member(Dino, 6))), "une compétence par bataille")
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

/** Laisse le conseiller jouer une table entière. [careful] : cherche le mensonge du Valet au lieu de se battre au hasard. */
fun playOut(game: FamilyGame, careful: Boolean = true, limit: Int = 400): FamilySession {
    val session = FamilySession(game)
    val advisor = Advisor(game)
    val dice = kotlin.random.Random(game.seed)
    while (!session.state.over && session.actions.size < limit) {
        val state = session.state
        val action = when {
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
    fun simulate() {
        val games = System.getenv("SOLITAIRE_SIMULATION")?.toIntOrNull() ?: return
        fun List<Int>.median() = if (isEmpty()) 0 else sorted()[size / 2]
        for (columns in listOf(4, 5)) for (patience in listOf(2, 3, 4)) for (skills in listOf(FamilyGame.ALL_SKILLS, FamilyGame.FIRST_SKILLS)) for (careful in listOf(true, false)) {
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
