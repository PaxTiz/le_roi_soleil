package solitaire.engine.families

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class JourneyTest {
    private val start = Journey(seed = 7, sprung = true, drawn = false)

    @Test
    fun `every road leads to the duel in four stops`() {
        fun roads(from: Journey): List<Journey> = if (from.choices.isEmpty()) listOf(from) else from.choices.flatMap { roads(from.go(it).settle()) }
        val roads = roads(start)
        assertTrue(roads.size >= 5)
        assertTrue(roads.all { it.intermission && it.path.size == 4 && it.path.map(Place::row) == listOf(1, 2, 3, 4) })
        assertTrue(roads.all { road -> road.path.any { road.stop(it) == Stop.Table } || road.path.any { road.stop(it) == Stop.Encounter } })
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
        val hungry =
            start
                .copy(candles = 2, coins = 7)
                .go(Place.FrontRight)
                .settle()
                .go(Place.MiddleRight)
        assertEquals(3, hungry.dine().candles)
        assertEquals(13, hungry.copy(candles = 3).dine().coins)

        val shop =
            start
                .copy(candles = 2, coins = 7)
                .go(Place.FrontLeft)
                .settle()
                .go(Place.MiddleLeft)
                .settle()
                .go(Place.BackLeft)
        assertFalse(shop.canBuy(Ware.Candle), "trop cher")
        val served = shop.buy(Ware.Pass)
        assertEquals(1 to 1, served.coins to served.passes)
        assertEquals(Stop.Merchant, served.pending)

        for (seed in 1L..40L) {
            val met = Journey(seed, sprung = true, drawn = false).go(Place.FrontRight)
            for (answer in met.tale.answers.filter(met::canAnswer)) {
                val after = met.reply(answer)
                assertTrue(after.settled && !after.lost && after.coins >= 0)
                assertEquals(met.outcome(answer), met.copy().outcome(answer), "recharger ne change pas la chance")
            }
            val again =
                met
                    .settle()
                    .go(Place.Middle)
                    .settle()
                    .go(Place.BackRight)
            assertTrue(met.tale != again.tale)
        }
    }

    @Test
    fun `the trapdoor opens once, and never replaces the stop`() {
        val late = Journey(seed = 7, drawn = false).go(Place.FrontRight)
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
        assertFalse(
            Journey(seed = 8, drawn = false)
                .go(Place.FrontLeft)
                .settle()
                .go(Place.Middle)
                .trapped,
            "une table prévue suffit",
        )
    }

    @Test
    fun `the last candle is never gambled away`() {
        for (seed in 1L..40L) {
            val met = Journey(seed, candles = 1, sprung = true, drawn = false).go(Place.FrontRight)
            assertTrue(met.tale.answers.count(met::canAnswer) >= 1)
            assertTrue(
                met.tale.answers
                    .filter(met::canAnswer)
                    .all { !met.reply(it).lost },
            )
        }
    }

    @Test
    fun `a replayed table is dealt again, a reloaded one is not`() {
        val seated = start.go(Place.FrontLeft)
        assertEquals(seated.tableSeed, seated.copy().tableSeed)
        assertTrue(seated.tableSeed != seated.endTable(won = false).tableSeed)
    }

    private fun Journey.toThrone() =
        go(Place.FrontLeft)
            .settle()
            .go(Place.Middle)
            .settle()
            .go(Place.BackLeft)
            .settle()
            .go(Place.Throne)

    @Test
    fun `the valet is in a hurry during the duel, then the curtain falls on the salons`() {
        val duel = start.toThrone()
        assertEquals(
            Journey.DUEL_PATIENCE,
            duel.table
                .game(1)
                .deal()
                .patience,
        )
        assertEquals(Rival.Valet, duel.table.rival)
        val beaten = duel.endTable(won = true)
        assertTrue(beaten.intermission && !beaten.won && !beaten.over)
        assertTrue(beaten.choices.isEmpty(), "on ne repart pas avant le changement de décor")
        val salons = beaten.nextAct()
        assertEquals(Act.Salons, salons.act)
        assertEquals(Place.first, salons.choices)
        assertEquals(beaten.candles to beaten.coins, salons.candles to salons.coins, "on garde ses bougies et ses pièces")
        val seated = salons.go(Place.FrontLeft)
        assertEquals(Rival.Lady, seated.table.rival)
        assertEquals(FamilyGame.LADY_COLUMNS, seated.table.game(1).columns)
        assertTrue(seated.tableSeed != duel.copy(path = seated.path).tableSeed, "une autre donne que dans les jardins")
        val herDuel =
            salons.copy(sprung = true).let {
                it
                    .go(Place.FrontRight)
                    .settle()
                    .go(Place.MiddleRight)
                    .settle()
                    .go(Place.BackRight)
                    .settle()
                    .go(Place.Throne)
            }
        assertEquals(Rival.Lady, herDuel.table.rival)
        assertEquals(Journey.DUEL_PATIENCE, herDuel.table.patience)
        val end = herDuel.endTable(won = true)
        assertTrue(end.won && end.over && !end.intermission)
    }

    @Test
    fun `no trapdoor in the salons, and each act tells its own stories`() {
        for (seed in 1L..40L) {
            val salons = Journey(seed, act = Act.Salons, drawn = false)
            for (road in listOf(listOf(Place.FrontRight, Place.MiddleRight, Place.BackRight), listOf(Place.FrontLeft, Place.MiddleLeft, Place.BackLeft))) {
                var at = salons
                for (place in road) {
                    at = at.go(place)
                    assertFalse(at.trapped, "la trappe est un tour du Valet")
                    if (at.pending == Stop.Encounter) assertEquals(Act.Salons, at.tale.act)
                    at = at.settle()
                }
            }
            val gardens = Journey(seed, sprung = true, drawn = false).go(Place.FrontRight)
            assertEquals(Act.Gardens, gardens.tale.act)
            val first = salons.go(Place.FrontRight)
            assertTrue(
                first.tale !=
                    first
                        .settle()
                        .go(Place.Middle)
                        .settle()
                        .go(Place.BackRight)
                        .tale,
            )
        }
    }

    @Test
    fun `every drawn map keeps its promises`() {
        assertEquals(172, Maps.all.size, "à reporter dans la conception")
        for (map in Maps.all) {
            assertEquals(Stop.Duel, map[Place.Throne])
            assertEquals(Stop.entries.toSet(), map.values.toSet(), "on trouve de tout sur chaque carte")
            for (ways in listOf(Place.first) + Place.entries.map { it.next }) assertEquals(ways.size, ways.map { map[it] }.toSet().size, "un vrai choix à chaque embranchement")
            for (first in Place.first) {
                assertTrue(map[first] != Stop.Merchant && map[first] != Stop.Supper, "rien à dépenser ni à rallumer en arrivant")
                assertTrue(Place.roads.any { it.first() == first && it.any { place -> map[place] == Stop.Merchant } }, "le marchand reste à portée")
            }
            assertTrue(Place.roads.count { road -> road.none { map[it] == Stop.Table } } <= 1)
        }
    }

    @Test
    fun `two adventures rarely share a map, and an act keeps its own`() {
        val maps = (1L..200L).map { Journey(it).map }
        assertTrue(maps.toSet().size > 100)
        for (seed in 1L..40L) {
            val start = Journey(seed, sprung = true)
            val road =
                start
                    .go(Place.FrontLeft)
                    .settle()
                    .go(Place.Middle)
                    .settle()
            assertEquals(start.map, road.map, "la carte ne change pas en route")
        }
        assertTrue((1L..40L).any { Journey(it).map != Journey(it, act = Act.Salons).map })
        val old = Journey(7, path = listOf(Place.FrontLeft), drawn = false)
        assertEquals(Maps.usual, old.map)
    }

    @Test
    fun `each boss has a whim, known from the start of the act and used in the duel`() {
        for (act in Act.entries) assertEquals(Caprice.entries.filter { it.rival == act.rival }.toSet(), (1L..40L).map { Journey(it, act = act).caprice }.toSet())
        for (seed in 1L..40L) {
            for (act in Act.entries) {
                val start = Journey(seed, act = act, sprung = true, drawn = false)
                val duel = start.toThrone()
                assertEquals(start.caprice, duel.caprice)
                val table = duel.table.game(seed).deal()
                assertEquals(24, table.columns.flatten().size + table.stock.size + table.hand.size + table.hostages.size)
                when (duel.caprice) {
                    Caprice.OldGuard -> assertTrue(duel.table.picky)
                    Caprice.Hostage -> assertEquals(1, table.hostages.size)
                    Caprice.FullHand -> assertEquals(6 to 0, table.hand.size to table.spied.size)
                    Caprice.Notebook -> assertEquals(5 to Journey.SPIED, table.hand.size to table.spied.size)
                }
                val ordinary = start.go(Place.FrontLeft).table
                assertEquals(Triple(0, false, FamilyGame.HAND), Triple(ordinary.captives, ordinary.picky, ordinary.hand), "seulement au duel")
            }
        }
    }

    @Test
    fun `her notebook is rehearsed at the first table of the salons`() {
        val salons = (1L..40L).map { Journey(it, act = Act.Salons, drawn = false) }.first { it.caprice == Caprice.Notebook }
        val first = salons.go(Place.FrontLeft)
        assertEquals(Journey.SPIED, first.table.spied)
        assertEquals(Journey.SPIED, first.endTable(won = false).table.spied, "la table rejouée garde le carnet")
        assertEquals(
            0,
            first
                .endTable(won = true)
                .go(Place.Middle)
                .table.spied,
            "pas à la deuxième",
        )
    }

    @Test
    fun `beating a boss lights a candle again, an ordinary table does not`() {
        val duel = start.copy(candles = 1).toThrone()
        assertEquals(2, duel.endTable(won = true).candles)
        assertEquals(Journey.CANDLES, start.toThrone().endTable(won = true).candles, "jamais plus de trois")
        assertEquals(0, duel.endTable(won = false).candles)
        assertEquals(
            1,
            start
                .copy(candles = 1)
                .go(Place.FrontLeft)
                .endTable(won = true)
                .candles,
        )
    }

    @Test
    fun `one evening in two, the Lady gives a masked ball`() {
        val rows = (0L..<256L).map { Journey(it, act = Act.Salons, drawn = false) }
        assertEquals(setOf(null, 2, 3), rows.map { it.maskedRow }.toSet())
        assertNull(Journey(7).maskedRow, "pas de bal dans les jardins")
        for (salons in rows) {
            val row = salons.maskedRow ?: continue
            val before = salons.go(Place.FrontLeft).settle().let { if (row == 3) it.go(Place.Middle).settle() else it }
            assertTrue(before.choices.all { before.masked(it) }, "les étapes du rang masqué portent un loup")
            val arrived = before.go(before.choices.first())
            assertFalse(arrived.masked(arrived.at!!), "on sait où l'on est une fois arrivé")
        }
    }
}
