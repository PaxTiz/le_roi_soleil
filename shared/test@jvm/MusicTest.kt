package solitaire.app

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import solitaire.app.music.Orchestra
import solitaire.app.music.Tape
import solitaire.app.music.Theme
import solitaire.app.music.Tune
import solitaire.engine.families.Action
import solitaire.engine.families.Advisor
import solitaire.engine.families.FamilyGame
import solitaire.engine.families.Rival
import solitaire.engine.families.TableRules

/** Les vraies musiques du jeu, jouées dans le vide : ce qui s'enchaîne, et quand. */
class MusicTest {
    private val tapes = HashMap<String, Tape>()
    private val orchestra = Orchestra { name -> tapes.getOrPut(name) { Tape(resource("/musiques/$name.qoa")) } }
    private val chunk = ShortArray(2 * 2048)

    /** Joue jusqu'à ce que [until] soit vrai, et renvoie le temps écoulé, en secondes. */
    private fun play(
        tune: Tune?,
        most: Float = 120f,
        until: () -> Boolean,
    ): Float {
        var chunks = 0
        while (!until()) {
            assertTrue(chunks * 2048 / RATE < most, "toujours ${orchestra.playing} après $most secondes")
            orchestra.fill(chunk, tune, 1f)
            chunks++
        }
        return chunks * 2048 / RATE
    }

    @Test
    fun `chaque theme a ses morceaux, audibles et sans saturation`() {
        for (theme in Theme.entries) {
            for (file in theme.files) {
                val tape = Tape(resource("/musiques/$file.qoa"))
                val frame = ShortArray(2 * Tape.FRAME)
                var power = 0.0
                var clipped = 0
                for (index in 0..(tape.length - 1) / Tape.FRAME) {
                    tape.read(index, frame)
                    val count = 2 * minOf(Tape.FRAME, tape.length - index * Tape.FRAME)
                    for (i in 0 until count) {
                        power += frame[i].toDouble() * frame[i]
                        if (abs(frame[i].toInt()) >= 32767) clipped++
                    }
                }
                val level = kotlin.math.sqrt(power / (2 * tape.length)) / 32768
                assertTrue(level in .03..0.4, "$file : niveau $level")
                assertTrue(clipped < 20, "$file sature $clipped fois")
                val bar = tape.length / RATE / theme.bars
                assertTrue(bar in .8f..4f, "$file : une mesure dure $bar s")
            }
        }
    }

    @Test
    fun `un combat presse la musique sans qu'elle quitte sa place`() {
        for (theme in listOf(Theme.Valet, Theme.Lady)) {
            val calm = Tune(theme)
            val fight = Tune(theme, fight = true)

            fun bar(pace: Int) = Tape(resource("/musiques/${theme.files[pace]}.qoa")).length / RATE / theme.bars
            assertEquals(1.06f, bar(0) / bar(2), .01f)
            play(calm) { orchestra.playing == theme && orchestra.bar in 2.3..2.4 }
            assertTrue(play(fight) { orchestra.pace == 2 } <= 2 * bar(0) / theme.cuts + .1f, "en deux temps forts")
            val reached = 2.35 + 2.0 / theme.cuts
            assertTrue(orchestra.bar in 2.9..reached + .1, "toujours au meme endroit, pas a ${orchestra.bar}")
            assertEquals(3 * bar(2), orchestra.bar.let { from -> play(fight) { orchestra.bar >= from + 3 } }, .1f, "plus vite")
            val from = orchestra.bar
            play(calm) { orchestra.pace == 0 }
            assertTrue(orchestra.bar in from..from + 2.1)
        }
    }

    /** Plus vite, mais pas plus dur : des cordes pincées plus fort claquaient, et le son saturait. */
    @Test
    fun `un combat garde le timbre de la musique`() {
        fun harshness(file: String): Double {
            val tape = Tape(resource("/musiques/$file.qoa"))
            val frame = ShortArray(2 * Tape.FRAME)
            var power = 0.0
            var edges = 0.0
            for (index in 0 until tape.length / Tape.FRAME) {
                tape.read(index, frame)
                for (i in 2 until frame.size) {
                    power += frame[i].toDouble() * frame[i]
                    edges += (frame[i] - frame[i - 2]).toDouble().let { it * it }
                }
            }
            return edges / power
        }
        for (theme in listOf(Theme.Valet, Theme.Lady)) {
            val calm = harshness(theme.files.first())
            for (file in theme.files) assertTrue(harshness(file) < calm * 1.2, "$file : ${harshness(file) / calm} fois plus dur")
        }
    }

    @Test
    fun `chaque theme tourne sans fin, sans silence ni couture`() {
        for (theme in Theme.entries) {
            for (fight in setOf(false, theme.files.size > 1)) {
                val tune = Tune(theme, fight)
                val orchestra = Orchestra { name -> tapes.getOrPut(name) { Tape(resource("/musiques/$name.qoa")) } }
                val tape = Tape(resource("/musiques/${if (fight) theme.files.last() else theme.files.first()}.qoa")).length
                val passes = Array(2) { ArrayList<Short>() }
                var last = 0
                var jump = 0
                repeat(3 * tape / 2048) { index ->
                    orchestra.fill(chunk, tune, .4f)
                    assertTrue(index < 20 || chunk.any { abs(it.toInt()) > 20 }, "$theme se tait apres ${index * 2048 / RATE} s")
                    // Le passage d'une boucle a l'autre, et le même nombre d'échantillons plus tôt.
                    for (i in 0 until 2048) {
                        val at = index * 2048 + i
                        val value = chunk[2 * i].toInt()
                        if (at in tape - 200..tape + 200) jump = maxOf(jump, abs(value - last))
                        if (at in tape + 44100 until tape + 88200) passes[0] += chunk[2 * i]
                        if (at in 2 * tape + 44100 until 2 * tape + 88200) passes[1] += chunk[2 * i]
                        last = value
                    }
                }
                assertTrue(jump < theme.files.sumOf { jumpOf(it) } * .4, "$theme : un saut de $jump a la couture")
                assertTrue(passes[0].size == 44100 && passes[0].indices.all { abs(passes[0][it] - passes[1][it]) <= 2 }, "$theme derive d'une boucle a l'autre")
            }
        }
    }

    @Test
    fun `la musique s'efface derriere une voix, puis revient`() {
        fun loudness(hush: Boolean) =
            (0 until 40).sumOf {
                orchestra.fill(chunk, Tune(Theme.Valet, fight = true), 1f, hush)
                chunk.sumOf { it.toDouble() * it }
            }
        play(Tune(Theme.Valet, fight = true)) { orchestra.bar >= 3 }
        val before = loudness(false)
        loudness(true)
        assertTrue(loudness(true) < before / 2)
        loudness(false)
        assertTrue(loudness(false) > before / 2)
    }

    private val jumps = HashMap<String, Int>()

    /** Le plus grand saut d'un échantillon au suivant dans ce morceau. */
    private fun jumpOf(file: String): Int =
        jumps.getOrPut(file) {
            val tape = Tape(resource("/musiques/$file.qoa"))
            val frame = ShortArray(2 * Tape.FRAME)
            (0 until tape.length / Tape.FRAME).maxOf { index ->
                tape.read(index, frame)
                (2 until frame.size step 2).maxOf { abs(frame[it] - frame[it - 2]) }
            }
        }

    /** Aucun trou, aucun claquement : ni d'une version à l'autre, ni d'un lieu à l'autre. */
    @Test
    fun `les fondus n'ont ni trou ni claquement`() {
        fun loudness() = kotlin.math.sqrt(chunk.sumOf { it.toDouble() * it } / chunk.size)
        for ((from, to) in listOf(
            Tune(Theme.Valet) to Tune(Theme.Valet, fight = true),
            Tune(Theme.Lady) to Tune(Theme.Lady, fight = true),
            Tune(Theme.Valet, fight = true) to Tune(Theme.Valet),
            Tune(Theme.Lady, fight = true) to Tune(Theme.Lady),
            Tune(Theme.Court) to Tune(Theme.Valet),
            Tune(Theme.Lady) to Tune(Theme.Court),
        )) {
            val orchestra = Orchestra { name -> tapes.getOrPut(name) { Tape(resource("/musiques/$name.qoa")) } }
            repeat(150) { orchestra.fill(chunk, from, 1f) }
            var last = chunk[chunk.size - 2].toInt()
            val levels = ArrayList<Double>()
            var jump = 0
            repeat(170) {
                orchestra.fill(chunk, to, 1f)
                levels += loudness()
                for (i in chunk.indices step 2) {
                    jump = maxOf(jump, abs(chunk[i] - last))
                    last = chunk[i].toInt()
                }
            }
            // Par demi-seconde : une musique respire, mais ne s'arrête pas.
            val quietest = levels.chunked(11).minOf { it.average() }
            assertTrue(quietest > 250, "$from, $to : un trou, $quietest")
            // Un coup de bois ou de caisse claire saute aussi : on compare aux morceaux d'origine.
            val natural = listOf(from, to).flatMap { it.theme.files }.maxOf { jumpOf(it) }
            assertTrue(jump < natural * 1.15, "$from, $to : un saut de $jump, pour $natural dans les morceaux")
        }
    }

    @Test
    fun `a volume nul, l'orchestre se tait puis s'endort`() {
        play(Tune(Theme.Court)) { orchestra.bar >= 1 }
        var awake = true
        repeat(12) { awake = orchestra.fill(chunk, Tune(Theme.Court), 0f) }
        assertFalse(awake)
        assertTrue(chunk.all { abs(it.toInt()) <= 1 })
    }
}

/** Ce que le jeu demande à l'orchestre, selon l'écran et l'adversaire. */
class TuneTest {
    private val folder =
        java.nio.file.Files
            .createTempDirectory("musique")
    private val game = GameController(SaveStore(PropertiesFile(folder.resolve("save.properties"))), Sound(available = false), intro = true)

    @Test
    fun `chaque lieu a son theme`() {
        assertEquals(null, game.tune, "le lancement a ses propres bruits")
        game.endIntro()
        assertEquals(Tune(Theme.Court), game.tune)
        game.startNewGame(1)
        assertEquals(Tune(Theme.Court), game.tune)
        game.openMenu()
        for ((rival, theme) in listOf("Le Valet" to Theme.Valet, "La Dame" to Theme.Lady)) {
            for (label in listOf("Une table", rival, "Table complète")) {
                game.selectMenu(game.menu.indexOfFirst { it.label == label })
                game.activateMenu()
            }
            assertEquals(theme, game.tune?.theme)
            assertEquals(false, game.tune?.fight, "calme a la donne")
            game.openMenu()
            assertEquals(Tune(Theme.Court), game.tune)
        }
    }

    @Test
    fun `la musique se presse pendant les combats, et seulement la`() {
        for (rival in Rival.entries) {
            val table = game.families
            val seen = HashSet<Boolean>()
            for (seed in 1L..4L) {
                table.sit(seed, TableRules(FamilyGame.ALL_SKILLS, rival = rival))
                table.closeRules()
                val advisor = Advisor(table.game)
                assertFalse(table.tune.fight)
                var guard = 0
                while (!table.state.over && guard++ < 250) {
                    val fighting = table.state.battle != null || table.state.asking
                    assertEquals(fighting, table.tune.fight, "$rival : en combat, et seulement la")
                    seen += table.tune.fight
                    if (table.state.battle != null) {
                        (advisor.fight(table.state) as Action.Fight).mine.forEach(table::toggleFighter)
                        table.fight()
                        repeat(4) { table.unveilNext() }
                        assertTrue(table.tune.fight, "jusqu'a la fin de la scene")
                        table.closeVerdict()
                        assertFalse(table.tune.fight)
                    } else if (table.state.asking) {
                        table.ask(advisor.ask(table.state).card)
                    } else if (!table.perform(advisor.suggest(table.state) ?: break)) {
                        break
                    }
                }
                if (table.state.over) assertFalse(table.tune.fight)
            }
            assertEquals(setOf(false, true), seen as Set<Boolean>)
        }
    }
}
