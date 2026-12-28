package solitaire.engine.families

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class JourneyTest {
    private val start = Journey(seed = 7, sprung = true)

    @Test
    fun `every road leads to the duel in four stops`() {
        fun roads(from: Journey): List<Journey> = if (from.choices.isEmpty()) listOf(from) else from.choices.flatMap { roads(from.go(it).settle()) }
        val roads = roads(start)
        assertTrue(roads.size >= 5)
        assertTrue(roads.all { it.won && it.path.size == 4 && it.path.map(Place::row) == listOf(1, 2, 3, 4) })
        assertTrue(roads.all { road -> road.path.any { it.stop == Stop.Table } || road.path.any { it.stop == Stop.Encounter } })
    }

    @Test
    fun `a lost table costs a candle and must be played again`() {
        val seated = start.copy(passes = 2).go(Place.FrontLeft)
        assertEquals(Stop.Table, seated.pending)
        assertEquals(2, seated.table.passes)
        assertTrue(seated.choices.isEmpty(), "on ne repart pas avant d'avoir joué")
        val beaten = seated.endTable(won = false)
        assertEquals(2, beaten.candles)
        assertEquals(0, beaten.passes)
        assertEquals(Stop.Table, beaten.pending)
        val dark = beaten.endTable(false).endTable(false)
        assertTrue(dark.lost && dark.over)
        assertNull(dark.pending)
        val won = beaten.endTable(won = true)
        assertEquals(Journey.REWARD, won.coins)
        assertEquals(listOf(Place.MiddleLeft, Place.Middle), won.choices)
        assertFailsWith<IllegalArgumentException> { won.go(Place.Throne) }
    }

    @Test
    fun `the painter wakes a new skill, then runs out of lessons`() {
        val sitting = start.go(Place.FrontLeft).settle().go(Place.MiddleLeft)
        assertEquals(2, sitting.lessons.size)
        assertTrue(sitting.lessons.none { it in start.skills })
        assertEquals(start.skills + sitting.lessons[0], sitting.learn(sitting.lessons[0]).table.skills)
        val master = sitting.copy(skills = FamilyGame.ALL_SKILLS)
        assertTrue(master.lessons.isEmpty())
        assertEquals(1, master.pose().passes)
    }

    @Test
    fun `supper, shopping and encounters change the purse`() {
        val hungry = start.copy(candles = 2, coins = 7).go(Place.FrontRight).settle().go(Place.MiddleRight)
        assertEquals(3, hungry.dine().candles)
        assertEquals(13, hungry.copy(candles = 3).dine().coins)

        val shop = start.copy(candles = 2, coins = 7).go(Place.FrontLeft).settle().go(Place.MiddleLeft).settle().go(Place.BackLeft)
        assertFalse(shop.canBuy(Ware.Candle), "trop cher")
        val served = shop.buy(Ware.Pass)
        assertEquals(1 to 1, served.coins to served.passes)
        assertEquals(Stop.Merchant, served.pending)

        for (seed in 1L..40L) {
            val met = Journey(seed, sprung = true).go(Place.FrontRight)
            for (answer in met.tale.answers.filter(met::canAnswer)) {
                val after = met.reply(answer)
                assertTrue(after.settled && !after.lost && after.coins >= 0)
                assertEquals(met.outcome(answer), met.copy().outcome(answer), "recharger ne change pas la chance")
            }
            val again = met.settle().go(Place.Middle).settle().go(Place.BackRight)
            assertTrue(met.tale != again.tale)
        }
    }

    @Test
    fun `the trapdoor opens once, and never replaces the stop`() {
        val late = Journey(seed = 7).go(Place.FrontRight)
        assertFalse(late.trapped, "jamais sur la première rangée")
        val before = late.settle().go(Place.MiddleRight).settle()
        assertTrue(before.settled)
        val fallen = before.go(Place.BackRight)
        assertTrue(fallen.trapped)
        assertEquals(Stop.Table, fallen.pending)
        for (won in listOf(true, false)) {
            val back = fallen.endTable(won)
            assertFalse(back.trapped)
            assertEquals(Stop.Encounter, back.pending)
            assertEquals(if (won) 3 else 2, back.candles)
        }
        assertFalse(Journey(seed = 8).go(Place.FrontLeft).settle().go(Place.Middle).trapped, "une table prévue suffit")
    }

    @Test
    fun `the last candle is never gambled away`() {
        for (seed in 1L..40L) {
            val met = Journey(seed, candles = 1, sprung = true).go(Place.FrontRight)
            assertTrue(met.tale.answers.count(met::canAnswer) >= 1)
            assertTrue(met.tale.answers.filter(met::canAnswer).all { !met.reply(it).lost })
        }
    }

    @Test
    fun `a replayed table is dealt again, a reloaded one is not`() {
        val seated = start.go(Place.FrontLeft)
        assertEquals(seated.tableSeed, seated.copy().tableSeed)
        assertTrue(seated.tableSeed != seated.endTable(won = false).tableSeed)
    }

    @Test
    fun `the valet is in a hurry during the duel`() {
        val duel = start.go(Place.FrontLeft).settle().go(Place.Middle).settle().go(Place.BackLeft).settle().go(Place.Throne)
        assertEquals(Journey.DUEL_PATIENCE, duel.table.game(1).deal().patience)
        assertTrue(duel.endTable(won = true).won)
    }
}
