package solitaire.engine

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

private fun up(
    suit: Suit,
    rank: Int,
) = Card(suit.ordinal * 13 + rank - 1, suit, rank, faceUp = true)

private fun down(
    suit: Suit,
    rank: Int,
) = up(suit, rank).copy(faceUp = false)

private fun table(
    vararg piles: Pair<Pile, List<Card>>,
    score: Int = 0,
): GameState {
    val all = linkedMapOf<Pile, List<Card>>(Pile.Stock to emptyList(), Pile.Waste to emptyList())
    repeat(4) { all[Pile.Foundation(it)] = emptyList() }
    repeat(7) { all[Pile.Tableau(it)] = emptyList() }
    return GameState(all + piles, score = score)
}

private val T = List(7) { Pile.Tableau(it) }
private val F = List(4) { Pile.Foundation(it) }

class GameTest {
    private val game = Game(Klondike())

    @Test
    fun `the deal is a complete klondike layout`() {
        val state = game.deal(1)
        assertEquals(
            (0..51).toList(),
            state.piles.values
                .flatten()
                .map { it.id }
                .sorted(),
        )
        assertEquals((1..7).toList(), T.map { state[it].size })
        assertEquals(24, state[Pile.Stock].size)
        T.forEach { pile ->
            assertTrue(state[pile].last().faceUp)
            assertTrue(state[pile].dropLast(1).none { it.faceUp })
        }
    }

    @Test
    fun `a seed always gives the same deal`() {
        assertEquals(game.deal(42), game.deal(42))
        assertNotEquals(game.deal(42), game.deal(43))
    }

    @Test
    fun `tableau stacks descend and alternate colours`() {
        val state =
            table(
                T[0] to listOf(up(Suit.Spades, 8)),
                T[1] to listOf(up(Suit.Hearts, 7)),
                T[2] to listOf(up(Suit.Clubs, 7)),
                T[3] to listOf(up(Suit.Diamonds, 6)),
            )
        assertTrue(game.isLegal(state, Move.Transfer(T[1], T[0])))
        assertFalse(game.isLegal(state, Move.Transfer(T[2], T[0])))
        assertFalse(game.isLegal(state, Move.Transfer(T[3], T[0])))
        assertFalse(game.isLegal(state, Move.Transfer(T[1], T[4])), "seul un roi va sur une colonne vide")
    }

    @Test
    fun `foundations build up in suit from the ace`() {
        val state =
            table(
                F[0] to listOf(up(Suit.Hearts, ACE)),
                T[0] to listOf(up(Suit.Hearts, 2)),
                T[1] to listOf(up(Suit.Diamonds, 2)),
            )
        assertTrue(game.isLegal(state, Move.Transfer(T[0], F[0])))
        assertFalse(game.isLegal(state, Move.Transfer(T[1], F[0])))
        assertFalse(game.isLegal(state, Move.Transfer(T[1], F[1])))
    }

    @Test
    fun `moving a run reveals and scores the card below`() {
        val state =
            table(
                T[0] to listOf(down(Suit.Clubs, 2), up(Suit.Hearts, 7), up(Suit.Spades, 6)),
                T[1] to listOf(up(Suit.Spades, 8)),
            )
        val step = game.play(state, Move.Transfer(T[0], T[1], count = 2))
        assertEquals(listOf(8, 7, 6), step.state[T[1]].map { it.rank })
        assertTrue(step.state[T[0]].single().faceUp)
        assertEquals(5, step.state.score)
        assertEquals(listOf(0, 5), step.events.map { it.points })
    }

    @Test
    fun `score never goes below zero and events report what was really counted`() {
        val state =
            table(
                F[0] to listOf(up(Suit.Hearts, ACE)),
                T[0] to listOf(up(Suit.Spades, 2)),
                score = 4,
            )
        val step = game.play(state, Move.Transfer(F[0], T[0]))
        assertEquals(0, step.state.score)
        assertEquals(-4, step.events.single().points)
    }

    @Test
    fun `drawing three then recycling restores the stock order`() {
        val three = Game(Klondike(drawCount = 3))
        val start = three.deal(7)
        var state = three.play(start, Move.Draw).state
        assertEquals(3, state[Pile.Waste].size)
        assertEquals(start[Pile.Stock].takeLast(3).reversed().map { it.id }, state[Pile.Waste].map { it.id })
        repeat(7) { state = three.play(state, Move.Draw).state }
        assertTrue(state[Pile.Stock].isEmpty())
        state = three.play(state, Move.Draw).state
        assertEquals(start[Pile.Stock], state[Pile.Stock])
        assertEquals(1, state.redeals)
    }

    @Test
    fun `illegal moves are refused`() {
        assertFailsWith<IllegalArgumentException> { game.play(game.deal(1), Move.Transfer(Pile.Stock, T[0])) }
        assertNull(Session(game, 1).play(Move.Transfer(F[0], T[0])))
    }

    @Test
    fun `following hints always ends and never corrupts the deck`() {
        for (drawCount in listOf(1, 3)) {
            val bot = Game(Klondike(drawCount))
            var wins = 0
            for (seed in 1L..200L) {
                var state = bot.deal(seed)
                var steps = 0
                while (!bot.rules.isWon(state)) {
                    val move = bot.hint(state) ?: break
                    state = bot.play(state, move).state
                    assertEquals(
                        52,
                        state.piles.values
                            .flatten()
                            .distinctBy { it.id }
                            .size,
                    )
                    assertTrue(++steps < 2000, "les indices tournent en rond (graine $seed)")
                }
                if (bot.rules.isWon(state)) wins++
            }
            println("pioche $drawCount : $wins/200 parties gagnées en suivant les indices")
            assertTrue(wins > 0)
        }
    }

    @Test
    fun `auto finish really wins the game`() {
        var checked = 0
        for (seed in 1L..100L) {
            var state = game.deal(seed)
            while (true) {
                val plan = game.autoFinish(state)
                if (plan != null) {
                    assertTrue(game.rules.isWon(plan.fold(state) { s, move -> game.play(s, move).state }))
                    checked++
                    break
                }
                state = game.play(state, game.hint(state) ?: break).state
            }
        }
        assertTrue(checked > 0)
    }

    @Test
    fun `undo and restore give back the exact state`() {
        val session = Session(game, 5)
        repeat(30) { session.play(game.hint(session.state) ?: Move.Draw) }
        val restored = assertNotNull(Session.restore(game, 5, session.encodeMoves()))
        assertEquals(session.state, restored.state)
        while (restored.canUndo) restored.undo()
        assertEquals(game.deal(5), restored.state)
        assertNull(Session.restore(game, 5, "n'importe quoi"))
        assertNull(Session.restore(game, 5, "F0>T0:1"))
    }
}

/** Montre que des mécaniques s'ajoutent sans toucher au moteur. */
class MechanicsTest {
    private class SameColourStacks(
        private val base: Rules,
    ) : Rules by base {
        override fun canStackOnTableau(
            card: Card,
            onto: Card?,
        ) = base.canStackOnTableau(card, onto) || (onto != null && onto.faceUp && card.rank == onto.rank - 1)
    }

    private class RedCardsPayDouble(
        private val base: Rules,
    ) : Rules by base {
        override fun points(
            event: Event,
            before: GameState,
        ): Int {
            val red =
                event is Event.Moved &&
                    event.cards
                        .first()
                        .suit.isRed
            return base.points(event, before) * if (red) 2 else 1
        }
    }

    @Test
    fun `mechanics stack on top of the base rules`() {
        val game = Game(Klondike().with(::SameColourStacks, ::RedCardsPayDouble))
        val state =
            table(
                T[0] to listOf(up(Suit.Hearts, 8)),
                T[1] to listOf(up(Suit.Diamonds, 7)),
                T[2] to listOf(up(Suit.Hearts, ACE)),
            )
        assertTrue(game.isLegal(state, Move.Transfer(T[1], T[0])))
        assertEquals(20, game.play(state, Move.Transfer(T[2], F[0])).state.score)
    }
}
