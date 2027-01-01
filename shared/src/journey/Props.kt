package solitaire.app.journey

import androidx.compose.ui.graphics.vector.PathBuilder
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import solitaire.app.journey.Pen.Companion.INK
import solitaire.app.journey.Pen.Companion.ring
import solitaire.engine.families.Stop

/** Les couleurs du décor. */
internal object Tint {
    const val RED = 0xFFC8402F.toInt()
    const val RED_DARK = 0xFF96291F.toInt()
    const val GREEN = 0xFF4C8A3F.toInt()
    const val BLUE = 0xFF34508F.toInt()
    const val VIOLET = 0xFF6A58B8.toInt()
    const val GOLD = 0xFFE6A92F.toInt()
    const val GOLD_DARK = 0xFFB97D1C.toInt()
    const val BRIGHT = 0xFFFFD13F.toInt()
    const val CREAM = 0xFFFFF6E0.toInt()
    const val STONE = 0xFFF3DFB4.toInt()
    const val WOOD = 0xFF8A5434.toInt()
    const val WOOD_DARK = 0xFF6B3D22.toInt()
    const val WOOD_LIGHT = 0xFFC99A5B.toInt()

    /** Le tapis de jeu : la même couleur que la table où l'on joue vraiment. */
    const val FELT = 0xFF2F6F6A.toInt()
    const val SKIN = 0xFFF2C6A2.toInt()

    fun of(stop: Stop) =
        when (stop) {
            Stop.Table, Stop.Duel -> RED
            Stop.Encounter -> VIOLET
            Stop.Supper -> GREEN
            Stop.Painter -> BLUE
            Stop.Merchant -> GOLD_DARK
        }
}

/** Hauteur et rayon du tapis de jeu au-dessus du socle : la caméra plonge dessus. */
internal const val FELT_HEIGHT = .58f
internal const val FELT_RADIUS = .48f

internal fun Pen.prop(
    stop: Stop,
    x: Float,
    y: Float,
    z: Float,
) = when (stop) {
    Stop.Table -> {
        table(x, y, z, Tint.FELT, Tint.WOOD_LIGHT)
        laidCard(x - .17f, y + .59f, z + .03f, .25f, 0xFF8F2F3C.toInt(), Tint.GOLD)
        laidCard(x + .17f, y + .59f, z - .04f, -.2f, Tint.CREAM, Tint.RED)
    }

    Stop.Supper -> {
        supper(x, y, z)
    }

    Stop.Painter -> {
        easel(x, y, z)
    }

    Stop.Merchant -> {
        stall(x, y, z)
    }

    Stop.Encounter -> {
        puppetStage(x, y, z)
    }

    Stop.Duel -> {
        Unit
    }
}

private fun Pen.table(
    x: Float,
    y: Float,
    z: Float,
    cloth: Int,
    rim: Int,
) {
    for ((a, b) in listOf(-.3f to .3f, .3f to .3f, -.34f to -.26f, .34f to -.26f)) rod(listOf(Spot3(x + a, y, z + b), Spot3(x + a * .8f, y + .5f, z + b * .8f)), .07f, Tint.WOOD)
    drum(x, y + .48f, z, .56f, .1f, rim, Tint.WOOD, Tint.WOOD_DARK)
    disc(x, y + FELT_HEIGHT, z, FELT_RADIUS, cloth, 1.8f)
}

private fun Pen.laidCard(
    x: Float,
    y: Float,
    z: Float,
    turn: Float,
    color: Int,
    mark: Int,
) {
    fun on(
        u: Float,
        v: Float,
    ) = Spot3(x + u * cos(turn) - v * sin(turn), y, z + u * sin(turn) + v * cos(turn))
    face(listOf(on(-.11f, -.16f), on(.11f, -.16f), on(.11f, .16f), on(-.11f, .16f)), color, 2f)
    face(List(28) { on(.05f * cos(it * PI.toFloat() / 14), .05f * sin(it * PI.toFloat() / 14)) }, mark, 0f)
}

private fun Pen.supper(
    x: Float,
    y: Float,
    z: Float,
) {
    table(x, y, z, Tint.CREAM, 0xFFE2C48D.toInt())
    disc(x, y + .59f, z, .42f, 0xFFCFD6DA.toInt(), 2f)
    val dome =
        (0..8).flatMap { p ->
            val a = p * PI.toFloat() / 16
            ring(x, y + .6f + .32f * sin(a), z, .32f * cos(a))
        }
    val p = at(Spot3(x + .08f, y + .6f, z))
    val shade =
        PathBuilder()
            .moveTo(p.x, p.y - 70)
            .quadTo(p.x + 14, p.y - 10, p.x - 6, p.y + 40)
            .lineTo(p.x + 80, p.y + 40)
            .lineTo(p.x + 80, p.y - 70)
            .close()
            .toPath()
    shaded(hull(dome), 0xFFEEF1F5.toInt(), 0xFFAEB6C4.toInt(), shade, 2.6f)
    ball(x, y + .96f, z, .06f, Tint.GOLD, Tint.GOLD_DARK, width = 2.2f)
}

private fun Pen.easel(
    x: Float,
    y: Float,
    z: Float,
) {
    rod(listOf(Spot3(x, y, z + .5f), Spot3(x, y + 1.35f, z + .12f)), .06f, Tint.WOOD)
    slab(listOf(-.42f to .42f, .42f to .42f, .42f to 1.42f, -.42f to 1.42f).map { x + it.first to y + it.second }, z, .09f, Tint.GOLD, Tint.GOLD_DARK, 2.8f)
    wall(x - .32f, x + .32f, y + .52f, y + 1.32f, z, 0xFF8FBCD0.toInt(), 2f)
    face(
        List(13) {
            val t = it * PI.toFloat() / 12
            Spot3(x + .25f * cos(t), y + .52f + .3f * sin(t), z)
        },
        Tint.RED,
        1.8f,
    )
    face(
        List(20) {
            val t = it * PI.toFloat() / 10
            Spot3(x + .14f * cos(t), y + 1f + .17f * sin(t), z)
        },
        Tint.SKIN,
        1.8f,
    )
    for (s in listOf(-1, 1)) rod(listOf(Spot3(x + s * .36f, y, z - .22f), Spot3(x + s * .2f, y + .42f, z - .03f)), .06f, Tint.WOOD)
    box(x - .44f, x + .44f, y + .36f, .07f, z - .09f, z + .03f, Tint.WOOD_LIGHT, Tint.WOOD, Tint.WOOD_DARK, 2f)
}

/** Un auvent rayé à festons. */
private fun Pen.awning(
    x0: Float,
    x1: Float,
    low: Float,
    high: Float,
    front: Float,
    back: Float,
    drop: Float,
    colors: Pair<Int, Int>,
) = repeat(6) { i ->
    val a = x0 + (x1 - x0) * i / 6
    val b = x0 + (x1 - x0) * (i + 1) / 6
    val color = if (i % 2 == 1) colors.first else colors.second
    face(listOf(Spot3(a, low, front), Spot3(b, low, front), Spot3(b, high, back), Spot3(a, high, back)), color, 2f)
    face(listOf(Spot3(a, low, front), Spot3(b, low, front), Spot3(b, low - drop, front), Spot3((a + b) / 2, low - drop * 1.6f, front), Spot3(a, low - drop, front)), color, 2f)
}

private fun Pen.stall(
    x: Float,
    y: Float,
    z: Float,
) {
    for (s in listOf(-1, 1)) rod(listOf(Spot3(x + s * .54f, y, z + .42f), Spot3(x + s * .54f, y + 1.42f, z + .42f)), .06f, Tint.WOOD)
    box(x - .58f, x + .58f, y, .5f, z - .3f, z + .3f, Tint.WOOD_LIGHT, Tint.WOOD, Tint.WOOD_DARK)
    val fruits = listOf(Tint.RED to Tint.RED_DARK, Tint.GOLD to Tint.GOLD_DARK, 0xFF6FA04B.toInt() to 0xFF4C7A37.toInt())
    listOf(-.36f to .1f, -.12f to .12f, .12f to .1f, .36f to .12f, -.24f to -.12f, 0f to -.12f, .24f to -.12f).forEachIndexed { i, (a, b) ->
        val (color, dark) = fruits[(i * 2) % 3]
        ball(x + a, y + .58f, z + b, .1f, color, dark, width = 2f)
    }
    awning(x - .66f, x + .66f, y + 1.28f, y + 1.5f, z + .1f, z + .62f, .14f, Tint.GOLD to Tint.CREAM)
    for (s in listOf(-1, 1)) rod(listOf(Spot3(x + s * .6f, y, z + .08f), Spot3(x + s * .6f, y + 1.2f, z + .08f)), .05f, Tint.WOOD)
}

private fun Pen.puppetStage(
    x: Float,
    y: Float,
    z: Float,
) {
    box(x - .52f, x + .52f, y, 1.5f, z - .22f, z + .3f, Tint.VIOLET, Tint.VIOLET, 0xFF4B3D8C.toInt())
    wall(x - .4f, x + .4f, y + .68f, y + 1.3f, z - .22f, INK)
    wall(x - .46f, x + .46f, y + .12f, y + .5f, z - .22f, 0xFF5A4AA0.toInt(), 1.8f)
    standing(Spot3(x, y + .97f, z - .22f), 1.15f) {
        fill(svg("M-20,-8 Q-10,-14 0,-7 Q10,-14 20,-8 Q20,10 9,10 Q3,10 0,3 Q-3,10 -9,10 Q-20,10 -20,-8Z"), Tint.CREAM)
        for (s in listOf(-1, 1)) oval(s * 10f, -1f, 4.5f, 3f, Tint.VIOLET)
    }
    awning(x - .58f, x + .58f, y + 1.5f, y + 1.5f, z - .3f, z + .34f, .12f, Tint.RED to Tint.GOLD)
}

/** Une planche découpée et épaisse, de contour (x, y). */
internal fun Pen.slab(
    edge: List<Pair<Float, Float>>,
    z: Float,
    thickness: Float,
    color: Int,
    side: Int,
    width: Float,
) {
    val front = edge.map { (x, y) -> Spot3(x, y, z) }
    shape(hull(front + front.map { it.copy(z = z + thickness) }), side, width)
    face(front, color, width)
}

internal fun arch(
    x: Float,
    y: Float,
    half: Float,
    height: Float,
    n: Int = 12,
) = listOf(x - half to y, x + half to y) +
    List(n + 1) { x + half * cos(PI.toFloat() * it / n) to y + height - half + half * sin(PI.toFloat() * it / n) }

internal fun Pen.bush(
    x: Float,
    y: Float,
    z: Float,
) {
    shadow(x, y, z, .2f)
    drum(x, y, z, .13f, .2f, Tint.WOOD_DARK, 0xFFC98A5A.toInt(), 0xFFA06A3E.toInt(), .17f, 2.2f)
    ball(x, y + .42f, z, .25f, 0xFF5F9142.toInt(), 0xFF3A632C.toInt(), 0xFF79AD55.toInt(), 2.4f)
}
