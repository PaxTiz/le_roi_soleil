package solitaire.app.journey

import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/*
 * Le deuxième acte : les salons de la Dame. Mêmes estrades que les jardins, autre toile, autre plancher.
 * La toile du fond peint une galerie des glaces ; au plafond, le soleil du Roi veille déjà.
 */

private const val WALL_TOP = 0xFFE3BD86.toInt()
private const val WALL_LOW = 0xFFF6E2B6.toInt()
private const val MIRROR = 0xFFC3D3E2.toInt()
private const val MIRROR_LINE = 0xFF92A9BF.toInt()
private const val PILASTER = 0xFFF3E3C0.toInt()
private const val CEILING = 0xFF8FB0D9.toInt()
private const val VAULT = 0xFFE6CB98.toInt()
private const val DRAPE = 0xFF9E2F3E.toInt()
private const val DRAPE_DARK = 0xFF74202D.toInt()
private const val HONEY = 0xFFC89257.toInt()
private const val HONEY_DARK = 0xFF9A6A3A.toInt()
private const val HONEY_LIGHT = 0xFFE2B47C.toInt()

/** Les glaces, de gauche à droite. */
private val MIRRORS = (-3..3).map { it * 1.8f }

/** La toile du fond des salons, dans le contour [sheet] de la toile. */
internal fun Pen.gallery(
    sheet: Path,
    sunX: Float,
) {
    val top = at(Spot3(0f, 9f, BACK)).y
    val bottom = at(Spot3(0f, 0f, BACK)).y
    canvas.drawPath(sheet, Paint().apply { shader = linear(0f, top, 0f, bottom, 0f to WALL_TOP, 1f to WALL_LOW) })
    line(sheet, 4f)
    clip(sheet) {
        // Le plafond à caissons, et ses médaillons de ciel peint : le soleil du Roi y veille déjà.
        wall(-6.6f, 6.6f, 3.85f, 9f, BACK, VAULT, 0f)
        for (x in MIRRORS.zipWithNext { a, b -> (a + b) / 2 }) rule(listOf(Spot3(x, 3.95f, BACK), Spot3(x, 9f, BACK)), 3f, Tint.GOLD_DARK)
        rule(listOf(Spot3(-6.6f, 5.9f, BACK), Spot3(6.6f, 5.9f, BACK)), 3f, Tint.GOLD_DARK)
        for ((x, sun) in listOf(-3.6f to false, 0f to false, sunX to true)) {
            fun oval(
                rx: Float,
                ry: Float,
            ) = List(40) {
                val a = 2 * PI.toFloat() * it / 40
                Spot3(x + rx * cos(a), 4.92f + ry * sin(a), BACK)
            }
            face(oval(.82f, .62f), Tint.GOLD, 2.4f)
            framed(oval(.7f, .5f), CEILING, 2.4f) {
                at(Spot3(x, 4.92f, BACK)).let { p ->
                    if (sun) {
                        at(p.x, p.y, .55f) {
                            for (a in 0 until 360 step 15) at(0f, 0f, turn = a.toFloat()) { shape(if (a % 30 == 0) LONG else SHORT, Tint.GOLD, 3f) }
                            coin(0f, 0f, 44f, 0xFFF2BD4A.toInt(), 5f)
                        }
                    } else {
                        at(p.x + 10, p.y + 10, .5f) { fill(PUFF, 0xFFF4F1EA.toInt(), .95f) }
                    }
                }
            }
        }
        wall(-6.6f, 6.6f, 3.55f, 3.85f, BACK, Tint.GOLD, 2.4f)
        wall(-6.6f, 6.6f, 3.85f, 3.95f, BACK, Tint.GOLD_DARK, 2f)
        // Le parquet peint de la galerie, sous les glaces.
        wall(-6.6f, 6.6f, 0f, .45f, BACK, 0xFFB5824E.toInt(), 2.4f)
        for (x in MIRRORS) mirror(x)
        for (x in MIRRORS.zipWithNext { a, b -> (a + b) / 2 } + listOf(MIRRORS.first() - .9f, MIRRORS.last() + .9f)) {
            wall(x - .15f, x + .15f, .45f, 3.55f, BACK, PILASTER, 2f)
            wall(x - .21f, x + .21f, 3.28f, 3.55f, BACK, Tint.GOLD, 2f)
            wall(x - .21f, x + .21f, .45f, .62f, BACK, Tint.GOLD, 2f)
        }
        for (x in listOf(-4.5f, -.9f, 2.7f)) chandelier(x)
        for (s in listOf(-1f, 1f)) drape(s)
    }
}

/** Une glace en arcade, faite de petits carreaux, avec ses reflets. */
private fun Pen.mirror(x: Float) {
    val frame = arch(x, .5f, .7f, 2.95f).map { (a, b) -> Spot3(a, b, BACK) }
    val glass = arch(x, .58f, .6f, 2.8f).map { (a, b) -> Spot3(a, b, BACK) }
    face(frame, Tint.GOLD, 2.4f)
    framed(glass, MIRROR, 2.4f) {
        for (u in listOf(-.2f, .2f)) rule(listOf(Spot3(x + u, .58f, BACK), Spot3(x + u, 3.4f, BACK)), 1.4f, MIRROR_LINE)
        for (k in 1..5) rule(listOf(Spot3(x - .6f, .58f + k * .48f, BACK), Spot3(x + .6f, .58f + k * .48f, BACK)), 1.4f, MIRROR_LINE)
        for ((u, w) in listOf(-.3f to .16f, .05f to .07f)) {
            face(
                listOf(Spot3(x + u, .58f, BACK), Spot3(x + u + w, .58f, BACK), Spot3(x + u + w + .5f, 3.4f, BACK), Spot3(x + u + .5f, 3.4f, BACK)),
                -1,
                0f,
                .35f,
            )
        }
    }
}

/** Un lustre peint, pendu à la corniche. */
private fun Pen.chandelier(x: Float) {
    rule(listOf(Spot3(x, 3.55f, BACK), Spot3(x, 3.0f, BACK)), 2.2f, Pen.INK)
    val p = at(Spot3(x, 2.85f, BACK))
    at(p.x, p.y) {
        glow(0f, -6f, 70f, 54f, Garden.EMBER, .55f)
        shape(svg("M-34,0 Q-30,16 0,18 Q30,16 34,0 Q0,8 -34,0Z"), Tint.GOLD, 2.6f)
        shape(svg("M-6,18 Q0,30 6,18Z"), Tint.GOLD_DARK, 2f)
        for (u in listOf(-28f, -14f, 0f, 14f, 28f)) {
            shape(svg("M${u - 2.5f},2 V-9 H${u + 2.5f} V2Z"), Tint.CREAM, 1.6f)
            fill(svg("M$u,-17 Q${u + 4},-12 $u,-9 Q${u - 4},-12 $u,-17Z"), Tint.BRIGHT)
        }
    }
}

/** Une draperie rouge, retenue par un gland doré, de chaque côté de la toile. */
private fun Pen.drape(side: Float) {
    val edge =
        List(13) {
            val t = it / 12f
            Spot3(side * (5.25f + .75f * t * t), 3.9f - 3.7f * t, BACK)
        }
    val cloth = listOf(Spot3(side * 6.6f, 3.9f, BACK)) + edge + listOf(Spot3(side * 6.6f, .2f, BACK))
    face(cloth, DRAPE, 2.4f)
    for (k in listOf(.35f, .65f)) {
        rule(
            List(9) {
                val t = it / 8f
                Spot3(side * (5.25f + .75f * t * t + (6.6f - 5.25f) * k * (1 - t * .6f)), 3.9f - 3.7f * t, BACK)
            },
            1.6f,
            DRAPE_DARK,
        )
    }
    at(Spot3(side * 5.9f, 1.7f, BACK)).let { at(it.x, it.y) { shape(svg("M-5,-8 H5 L7,10 H-7Z"), Tint.GOLD, 2f) } }
}

/**
 * Le plancher des salons : un parquet de Versailles, peint sur une toile clouée. Ses 12 × 9 carreaux ont chacun leurs deux
 * diagonales, un losange et deux joints ; ces traits se prolongent d'un carreau à l'autre, et chacun se trace d'un coup.
 */
internal fun Pen.parquet() {
    floor(-6.9f, 6.9f, 1.75f, 12.1f, .01f, HONEY, 3f)
    val columns = 12
    val rows = 9
    val size = 13.8f / columns

    // Un point du parquet, compté en carreaux depuis le coin avant gauche.
    fun p(
        u: Float,
        v: Float,
    ) = at(Spot3(-6.9f + u * size, .015f, 1.75f + v * size))

    // La ligne u - v = c qui descend vers la droite, ou u + v = c qui monte, d'un bord du parquet à l'autre.
    fun slant(
        c: Float,
        down: Boolean,
        width: Float,
        color: Int,
    ) {
        val from = if (down) maxOf(0f, -c) else maxOf(0f, c - columns)
        val to = if (down) minOf(rows.toFloat(), columns - c) else minOf(rows.toFloat(), c)

        fun on(v: Float) = p(if (down) c + v else c - v, v)
        stroke(listOf(on(from), on(to)), width, color)
    }
    for (c in -(rows - 1) until columns) slant(c.toFloat(), down = true, 1.6f, HONEY_LIGHT)
    for (c in 1 until columns + rows) slant(c.toFloat(), down = false, 1.6f, HONEY_LIGHT)
    // Les côtés des losanges passent par le milieu des joints.
    for (c in -rows until columns) slant(c + .5f, down = true, 1.4f, HONEY_DARK)
    for (c in 0 until columns + rows) slant(c + .5f, down = false, 1.4f, HONEY_DARK)
    for (j in 0 until rows) stroke(listOf(p(0f, j.toFloat()), p(columns.toFloat(), j.toFloat())), 2f, HONEY_DARK)
    for (i in 1..columns) stroke(listOf(p(i.toFloat(), 0f), p(i.toFloat(), rows.toFloat())), 2f, HONEY_DARK)
    for ((d, w) in listOf(.16f to 5f, .34f to 2f)) {
        trace(
            listOf(-6.9f + d to 1.75f + d, 6.9f - d to 1.75f + d, 6.9f - d to 12.1f - d, -6.9f + d to 12.1f - d, -6.9f + d to 1.75f + d).map { Spot3(it.first, .02f, it.second) },
        ).let { line(it, w, 0xFFE2CF9A.toInt(), .85f) }
    }
}

/** Un candélabre à trois bougies, là où les jardins ont leurs buis. */
internal fun Pen.candelabra(
    x: Float,
    y: Float,
    z: Float,
) {
    shadow(x, y, z, .2f)
    disc(x, y + .02f, z, .14f, Tint.GOLD_DARK, 2.2f)
    rod(listOf(Spot3(x, y, z), Spot3(x, y + .5f, z)), .05f, Tint.GOLD)
    rod(listOf(Spot3(x - .2f, y + .42f, z), Spot3(x + .2f, y + .42f, z)), .04f, Tint.GOLD)
    for ((u, high) in listOf(-.2f to .58f, 0f to .66f, .2f to .58f)) {
        val base = if (u == 0f) .5f else .42f
        rod(listOf(Spot3(x + u, y + base, z), Spot3(x + u, y + high, z)), .045f, Tint.CREAM)
        at(Spot3(x + u, y + high + .05f, z)).let { flame ->
            glow(flame.x, flame.y, 16f, 16f, Garden.EMBER, .8f)
            at(flame.x, flame.y) { fill(svg("M0,-9 Q5,-2 0,4 Q-5,-2 0,-9Z"), Tint.BRIGHT) }
        }
    }
}

/** Un trait opaque du décor, fait de formes pleines : voir [Pen.stroke]. */
private fun Pen.rule(
    points: List<Spot3>,
    width: Float,
    color: Int,
) = stroke(points.map { at(it) }, width, color)

private val PUFF = svg("M-80,0 Q-78,-22 -48,-20 Q-36,-44 -4,-36 Q26,-52 44,-24 Q80,-24 80,0Z")
private val LONG = svg("M-9,-40 L0,-74 L9,-40Z")
private val SHORT = svg("M-9,-40 L0,-60 L9,-40Z")
