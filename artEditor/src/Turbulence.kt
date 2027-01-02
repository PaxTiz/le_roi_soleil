package solitaire.arteditor

import kotlin.math.hypot

/**
 * Le bruit de feTurbulence, répliqué de l'implémentation logicielle de WebKit
 * (FETurbulenceSoftwareApplier.cpp, elle-même adapté du code de référence de la spec SVG 1.1).
 * Tout en Float 32 bits, dans le même ordre d'opérations, pour retrouver le même bruit au pixel près.
 *
 * WebKit évalue le bruit par pixel d'écran : au pixel device (px, py), il lit le bruit au point
 * ((px + 1) / échelleX, (py + 1) / échelleY) — ancré à l'origine de la page, pas à celle de l'élément
 * (vérifié expérimentalement : déplacer un rectangle déplace son bruit).
 */
class Turbulence(
    private val type: Type,
    private val baseFrequencyX: Float,
    private val baseFrequencyY: Float,
    private val numOctaves: Int,
    seed: Long,
) {
    enum class Type { FractalNoise, Turbulence }

    companion object {
        private const val BLOCK = 256
        private const val MASK = BLOCK - 1
        private const val PERLIN = 4096
        private const val RAND_MAX = 2147483647L // 2**31 - 1

        /** Le générateur de Park & Miller, tel quel : r = (16807 * r) mod (2**31 - 1). */
        private class Seed(
            var value: Long,
        ) {
            fun random(): Long {
                var result = 16807L * (value % 127773L) - 2836L * (value / 127773L)
                if (result <= 0) result += RAND_MAX
                value = result
                return result
            }
        }

        private fun smoothCurve(t: Float): Float = t * t * (3f - 2f * t)

        /** std::lerp de libc++ : exact aux extrémités, monotone, et stable près de zéro. */
        private fun lerp(
            a: Float,
            b: Float,
            t: Float,
        ): Float {
            if ((a <= 0f && b >= 0f) || (a >= 0f && b <= 0f)) return t * b + (1f - t) * a
            if (t == 1f) return b
            if (t == 0f) return a
            return a + t * (b - a)
        }
    }

    private val latticeSelector = IntArray(2 * BLOCK + 2)
    private val gradient = Array(4) { Array(2 * BLOCK + 2) { FloatArray(2) } }

    init {
        var s = seed
        // La graine est bornée à [1, 2**31 - 2].
        if (s <= 0) s = -(s % (RAND_MAX - 1)) + 1
        if (s > RAND_MAX - 1) s = RAND_MAX - 1
        val random = Seed(s)
        // Les dégradés des 4 canaux d'abord, puis le sélecteur de réseau : l'ordre consomme les aléas.
        for (channel in 0 until 4) {
            for (i in 0 until BLOCK) {
                var g0: Float
                var g1: Float
                do {
                    g0 = ((random.random() % (2 * BLOCK)) - BLOCK).toFloat() / BLOCK
                    g1 = ((random.random() % (2 * BLOCK)) - BLOCK).toFloat() / BLOCK
                } while (g0 == 0f && g1 == 0f)
                val norm = hypot(g0, g1)
                gradient[channel][i][0] = g0 / norm
                gradient[channel][i][1] = g1 / norm
            }
            for (i in 0 until BLOCK) gradient[channel][BLOCK + i] = gradient[channel][i]
        }
        for (i in 0 until BLOCK) latticeSelector[i] = i
        for (i in BLOCK - 1 downTo 1) {
            val k = latticeSelector[i]
            val j = (random.random() % BLOCK).toInt()
            latticeSelector[i] = latticeSelector[j]
            latticeSelector[j] = k
        }
        for (i in 0 until BLOCK + 2) latticeSelector[BLOCK + i] = latticeSelector[i]
    }

    /** Les 4 canaux (R, G, B, A) du bruit au point [x], [y], en octets comme le fait WebKit. */
    fun valueAt(
        x: Float,
        y: Float,
    ): IntArray = IntArray(4) { valueAt(x, y, it) }

    /** Un seul canal du bruit au point [x], [y], en octet comme le fait WebKit. */
    fun valueAt(
        x: Float,
        y: Float,
        channel: Int,
    ): Int {
        var result = 0f
        var nx = x * baseFrequencyX
        var ny = y * baseFrequencyY
        var ratio = 1f
        repeat(numOctaves) {
            val n = noise2D(nx, ny, channel)
            result += if (type == Type.FractalNoise) n / ratio else kotlin.math.abs(n) / ratio
            nx *= 2f
            ny *= 2f
            ratio *= 2f
        }
        if (type == Type.FractalNoise) result = result * 0.5f + 0.5f
        return (result * 255f).toInt().coerceIn(0, 255)
    }

    /** noise2D de la spec SVG, pour un canal. */
    private fun noise2D(
        x: Float,
        y: Float,
        channel: Int,
    ): Float {
        // t = component + PerlinN ; bx0 = (int)t ; bx1 = bx0 + 1 ; rx0 = t - (int)t
        val px = x + PERLIN
        val py = y + PERLIN
        val ix = px.toInt()
        val iy = py.toInt()
        val fx = px - ix
        val fy = py - iy
        val bx0 = ix and MASK
        val bx1 = (ix + 1) and MASK
        val by0 = iy and MASK
        val by1 = (iy + 1) and MASK
        val i = latticeSelector[bx0]
        val j = latticeSelector[bx1]
        val sx = smoothCurve(fx)
        val sy = smoothCurve(fy)
        val g = gradient[channel]
        var q = g[latticeSelector[i + by0]]
        var u = fx * q[0] + fy * q[1]
        q = g[latticeSelector[j + by0]]
        var v = (fx - 1f) * q[0] + fy * q[1]
        val a = lerp(u, v, sx)
        q = g[latticeSelector[i + by1]]
        u = fx * q[0] + (fy - 1f) * q[1]
        q = g[latticeSelector[j + by1]]
        v = (fx - 1f) * q[0] + (fy - 1f) * q[1]
        val b = lerp(u, v, sx)
        return lerp(a, b, sy)
    }
}
