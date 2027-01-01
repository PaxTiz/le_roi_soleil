package solitaire.app.music

/**
 * Un morceau au format QOA (https://qoaformat.org), en stéréo : cinq fois plus léger qu'un WAV, et lu par le même code sur
 * toutes les plateformes, à l'échantillon près. Les fichiers sont fabriqués par `art/son/paquet.py`.
 */
internal class Tape(
    private val bytes: ByteArray,
) {
    /** La durée du morceau, en échantillons par voie. */
    val length = number(4, 4)

    init {
        require(bytes.decodeToString(0, 4) == "qoaf" && bytes[8].toInt() == VOICES) { "Ce n'est pas un morceau en stéréo" }
    }

    /** Déplie la trame [index] dans [out], qui tient [FRAME] échantillons par voie, gauche et droite alternées. */
    fun read(
        index: Int,
        out: ShortArray,
    ) {
        var at = 8 + index * FRAME_BYTES
        val samples = number(at + 4, 2)
        at += 8
        val history = Array(VOICES) { IntArray(4) }
        val weights = Array(VOICES) { IntArray(4) }
        for (voice in 0 until VOICES) {
            for (i in 0 until 4) history[voice][i] = number(at + 2 * i, 2).toShort().toInt()
            for (i in 0 until 4) weights[voice][i] = number(at + 8 + 2 * i, 2).toShort().toInt()
            at += 16
        }
        for (start in 0 until samples step SLICE) {
            for (voice in 0 until VOICES) {
                var slice = 0L
                for (i in 0 until 8) slice = (slice shl 8) or (bytes[at + i].toLong() and 0xFF)
                at += 8
                val steps = STEPS[(slice ushr 60).toInt()]
                val past = history[voice]
                val weight = weights[voice]
                for (i in start until minOf(start + SLICE, samples)) {
                    val guess = (past[0] * weight[0] + past[1] * weight[1] + past[2] * weight[2] + past[3] * weight[3]) shr 13
                    val step = steps[((slice ushr 57) and 7).toInt()]
                    slice = slice shl 3
                    val sample = (guess + step).coerceIn(-32768, 32767)
                    out[VOICES * i + voice] = sample.toShort()
                    val nudge = step shr 4
                    for (k in 0 until 4) weight[k] += if (past[k] < 0) -nudge else nudge
                    past[0] = past[1]
                    past[1] = past[2]
                    past[2] = past[3]
                    past[3] = sample
                }
            }
        }
    }

    private fun number(
        at: Int,
        size: Int,
    ): Int = (0 until size).fold(0) { value, i -> (value shl 8) or (bytes[at + i].toInt() and 0xFF) }

    companion object {
        const val VOICES = 2
        const val FRAME = 5120
        private const val SLICE = 20
        private const val FRAME_BYTES = 8 + VOICES * (16 + 8 * FRAME / SLICE)

        /** Les écarts que peut coder une tranche, pour chacune des seize échelles du format. */
        private val STEPS =
            intArrayOf(1, 7, 21, 45, 84, 138, 211, 304, 421, 562, 731, 928, 1157, 1419, 1715, 2048).map { scale ->
                IntArray(8) { ((scale * floatArrayOf(.75f, 2.5f, 4.5f, 7f)[it / 2] + .5f).toInt()) * if (it % 2 == 0) 1 else -1 }
            }
    }
}
