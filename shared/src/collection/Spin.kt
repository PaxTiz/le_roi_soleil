package solitaire.app.collection

import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Une orientation dans l'espace, en quaternion : les rotations s'enchaînent sans jamais se bloquer, dans tous les sens.
 * Le repère est celui de l'écran : x vers la droite, y vers le bas, z vers le joueur.
 */
data class Spin(
    val w: Float = 1f,
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 0f,
) {
    /** Tourne de [angle] radians autour de l'axe ([ax], [ay], [az]) de l'écran, après la rotation actuelle. */
    fun turned(
        ax: Float,
        ay: Float,
        az: Float,
        angle: Float,
    ): Spin {
        val length = sqrt(ax * ax + ay * ay + az * az)
        if (length < 1e-6f || abs(angle) < 1e-6f) return this
        val s = sin(angle / 2) / length
        return Spin(cos(angle / 2), ax * s, ay * s, az * s).times(this).normalized()
    }

    private fun times(o: Spin) =
        Spin(
            w * o.w - x * o.x - y * o.y - z * o.z,
            w * o.x + x * o.w + y * o.z - z * o.y,
            w * o.y - x * o.z + y * o.w + z * o.x,
            w * o.z + x * o.y - y * o.x + z * o.w,
        )

    private fun normalized(): Spin {
        val n = sqrt(w * w + x * x + y * y + z * z)
        return Spin(w / n, x / n, y / n, z / n)
    }

    /** Le chemin le plus court vers [to], à la fraction [t]. */
    fun toward(
        to: Spin,
        t: Float,
    ): Spin {
        var dot = w * to.w + x * to.x + y * to.y + z * to.z
        val target = if (dot < 0) Spin(-to.w, -to.x, -to.y, -to.z).also { dot = -dot } else to
        if (dot > 0.9995f) return Spin(w + (target.w - w) * t, x + (target.x - x) * t, y + (target.y - y) * t, z + (target.z - z) * t).normalized()
        val theta = acos(dot.coerceIn(-1f, 1f))
        val a = sin((1 - t) * theta) / sin(theta)
        val b = sin(t * theta) / sin(theta)
        return Spin(a * w + b * target.w, a * x + b * target.x, a * y + b * target.y, a * z + b * target.z)
    }

    /** La matrice de rotation, ligne par ligne. */
    fun matrix(): FloatArray =
        floatArrayOf(
            1 - 2 * (y * y + z * z),
            2 * (x * y - w * z),
            2 * (x * z + w * y),
            2 * (x * y + w * z),
            1 - 2 * (x * x + z * z),
            2 * (y * z - w * x),
            2 * (x * z - w * y),
            2 * (y * z + w * x),
            1 - 2 * (x * x + y * y),
        )

    companion object {
        val Straight = Spin()

        /** Retournée face cachée, autour de l'axe vertical. */
        val Flipped = Spin(0f, 0f, 1f, 0f)
    }
}
