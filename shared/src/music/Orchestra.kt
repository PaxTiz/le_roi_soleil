package solitaire.app.music

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tanh
import solitaire.app.RATE

/**
 * Les thèmes du jeu : une boucle chacun, et son nombre de mesures. Celle d'un adversaire est jouée à plusieurs allures, de la plus
 * calme à celle du combat : les mêmes notes, rejouées plus vite. [cuts] : combien de fois par mesure on peut passer
 * de l'une à l'autre.
 */
enum class Theme(
    internal val files: List<String>,
    internal val bars: Int,
    internal val cuts: Int = 1,
) {
    /** Le menu, la carte, et tout ce qui n'a pas d'adversaire. */
    Court(listOf("cour"), 32),
    Valet(paces("valet"), 8, cuts = 2),
    Lady(paces("dame"), 16),
}

private fun paces(name: String) = listOf("calme", "presse", "combat").map { "${name}_boucle_$it" }

/** Ce que le jeu demande à l'orchestre. */
data class Tune(
    val theme: Theme,
    val fight: Boolean = false,
)

/**
 * Joue les thèmes, chacun en boucle et sans fin : on ne sait pas combien de temps un joueur reste sur un écran.
 *
 * Un lieu n'a qu'une musique, qui ne change jamais de contenu : ni instrument de plus, ni autre morceau. Un combat la presse, c'est
 * tout. D'un temps fort au suivant, elle passe à l'allure voisine, sans quitter sa place dans la partition.
 */
internal class Orchestra(
    private val open: (file: String) -> Tape,
) {
    private var theme: Theme? = null
    private val tapes = HashMap<String, Tape>()
    private var volume = 0f

    /** Ce qui joue, et ce qui finit de s'éteindre. */
    private val players = ArrayList<Player>()
    private var lead: Player? = null
    private var mix = FloatArray(0)

    /** Entre deux thèmes, ce qu'il faut attendre avant que le nouveau se glisse sous l'ancien, en échantillons. */
    private var rest = 0

    /** Le volume, baissé le temps d'une voix ou d'une fanfare. */
    private var space = 1f

    internal val playing: Theme? get() = theme.takeIf { lead != null }
    internal val bar: Double get() = lead?.bar ?: 0.0
    internal val pace: Int get() = lead?.pace ?: 0

    /**
     * Remplit [out], gauche et droite alternées. Faux quand il n'y a plus rien à entendre : le volume est à zéro. [hush] : la
     * musique s'efface derrière ce qu'il faut entendre.
     */
    fun fill(
        out: ShortArray,
        tune: Tune?,
        loud: Float,
        hush: Boolean = false,
    ): Boolean {
        if (mix.size != out.size) mix = FloatArray(out.size)
        mix.fill(0f)
        var done = 0
        while (done < out.size / 2) {
            done += advance(tune, done, minOf(STEP, out.size / 2 - done))
        }
        for (i in out.indices) {
            // Pas de marche dans le volume : elle s'entendrait comme un claquement.
            if (i % 2 == 0) {
                volume += (loud - volume) * .001f
                space += if (hush) (HUSHED - space) * .0003f else (1 - space) * .00006f
            }
            out[i] = (rounded(mix[i] * volume * space / 32768) * 32767).roundToInt().toShort()
        }
        // Un fichier à la fois, et d'avance : les lire tous d'un coup pourrait couper le son.
        theme?.files?.firstOrNull { it !in tapes }?.let(::tape)
        return loud > 0f || volume > 1e-4f
    }

    /** Deux thèmes qui se croisent peuvent dépasser ce que la sortie sait rendre : on arrondit les crêtes. */
    private fun rounded(value: Float): Float {
        val size = abs(value)
        return if (size <= .7f) value else (if (value < 0) -1 else 1) * (.7f + .29f * tanh((size - .7f) / .29f))
    }

    /** Joue au plus [most] échantillons, en s'arrêtant là où la musique change. Renvoie combien. */
    private fun advance(
        tune: Tune?,
        from: Int,
        most: Int,
    ): Int {
        if (lead != null && tune?.theme != theme) {
            players.forEach { it.leave(LEAVE) }
            lead = null
            rest = (OVERLAP * RATE).toInt()
        }
        if (lead == null && tune != null && rest <= 0) begin(tune)
        val now = lead
        val left = if (now == null || tune == null || now.pace == tune.pace) most + 1 else now.untilCut(tune.theme.cuts)
        val count = minOf(left, most)
        if (count > 0) for (player in players) player.add(mix, from, count)
        players.removeAll { it.silent }
        rest -= count
        if (left <= most) turn(checkNotNull(now), checkNotNull(tune).pace)
        return count
    }

    /** L'allure que demande le jeu. */
    private val Tune.pace get() = if (fight) theme.files.lastIndex else 0

    /** Un pas vers l'allure [goal], au même endroit de la partition. */
    private fun turn(
        now: Player,
        goal: Int,
    ) {
        now.leave(TURN, thin = false)
        lead = enter(now.pace + if (goal > now.pace) 1 else -1, now.bar).also { it.rise(TURN, thin = false) }
    }

    private fun begin(tune: Tune) {
        if (theme != tune.theme) tapes.clear()
        theme = tune.theme
        val quiet = players.isEmpty()
        lead = enter(tune.pace, 0.0).also { if (!quiet) it.rise(RISE) }
    }

    private fun enter(
        pace: Int,
        bar: Double,
    ): Player {
        val theme = checkNotNull(theme)
        return Player(tape(theme.files[pace]), theme.bars, bar, pace).also { players += it }
    }

    private fun tape(file: String) = tapes.getOrPut(file) { open(file) }

    private companion object {
        /** D'un lieu à l'autre, en secondes : l'ancien thème s'éloigne, le nouveau se glisse dessous. */
        const val LEAVE = 3f
        const val OVERLAP = .6f
        const val RISE = 2.5f

        /** D'une allure à l'autre : les notes sont les mêmes, et s'entendraient deux fois si cela durait. */
        const val TURN = .05f

        /** Ce qui reste de la musique sous une voix. */
        const val HUSHED = .5f
        const val STEP = 512
    }
}

/** Lit un morceau trame par trame, et garde la dernière. */
private class Reader(
    private val tape: Tape,
) {
    private val frame = ShortArray(Tape.FRAME * Tape.VOICES)
    private var loaded = -1

    fun sample(
        at: Int,
        voice: Int,
    ): Int {
        val index = at / Tape.FRAME
        if (loaded != index) {
            tape.read(index, frame)
            loaded = index
        }
        return frame[(at - index * Tape.FRAME) * Tape.VOICES + voice].toInt()
    }
}

/** Un morceau qui joue en boucle, à partir de la mesure [start]. [pace] : son allure. */
private class Player(
    tape: Tape,
    private val bars: Int,
    start: Double,
    val pace: Int,
) {
    private val reader = Reader(tape)
    private val length = tape.length
    private var at = (start * length / bars).roundToInt() % length

    /** La place dans la partition, en mesures. */
    val bar get() = at.toDouble() * bars / length

    /**
     * Jusqu'au prochain endroit où la mesure, divisée en [cuts], peut se couper : juste avant le temps, pour que la note qui y tombe
     * soit déjà jouée par le suivant.
     */
    fun untilCut(cuts: Int): Int {
        fun cut(index: Int) = (index.toDouble() * length / (bars * cuts) - AHEAD * RATE).roundToInt()
        val index = (at.toLong() * bars * cuts / length).toInt()
        return (index..index + 2).first { cut(it) >= at }.let(::cut) - at
    }

    // --- Le volume : il suit un quart de sinus, pour que deux morceaux qui se croisent gardent la même force à eux deux ---

    private var level = 1f
    private var slope = 0f
    val silent get() = slope < 0f && level <= 0f

    /** Un nouveau thème n'amène ses basses qu'après coup, si [thin]. */
    fun rise(
        seconds: Float,
        thin: Boolean = true,
    ) {
        this.thin = thin
        level = 0f
        slope = 1 / (seconds * RATE)
    }

    /** S'éteint en [seconds], et perd d'abord ses basses, si [thin]. */
    fun leave(
        seconds: Float,
        thin: Boolean = true,
    ) {
        this.thin = thin
        slope = -1 / (seconds * RATE)
    }

    /**
     * Deux basses à la fois font de la bouillie. Celui qui part perd les siennes dans la première moitié, celui qui arrive
     * n'amène les siennes qu'ensuite. Deux filtres à la suite, pour la gauche et la droite, suivent les graves à retirer.
     */
    private val lows = FloatArray(4)
    private var thin = true
    private val thinness get() =
        when {
            !thin -> 0f
            slope < 0f -> ((1 - level) / .4f).coerceAtMost(1f)
            slope > 0f -> ((.75f - level) / .35f).coerceIn(0f, 1f)
            else -> 0f
        }

    fun add(
        mix: FloatArray,
        from: Int,
        count: Int,
    ) {
        val before = loudness()
        level = (level + slope * count).coerceIn(0f, 1f)
        val change = (loudness() - before) / count
        val cut = 1 - exp(-2 * PI.toFloat() * LOWS * thinness / RATE)
        for (i in 0 until count) {
            val gain = before + change * i
            for (voice in 0 until Tape.VOICES) {
                var value = reader.sample(at, voice).toFloat()
                for (k in voice..voice + 2 step 2) {
                    // Les filtres au repos se vident doucement, au lieu de garder un reste.
                    lows[k] += if (cut > 0f) (value - lows[k]) * cut else -lows[k] * .001f
                    value -= lows[k]
                }
                mix[2 * (from + i) + voice] += value * gain
            }
            if (++at == length) at = 0
        }
    }

    private fun loudness() = sin(level * PI.toFloat() / 2)

    private companion object {
        /** De combien on change d'allure avant le temps, en secondes. */
        const val AHEAD = .09f

        /** Sous cette fréquence, en hertz, ce sont les basses. */
        const val LOWS = 350
    }
}
