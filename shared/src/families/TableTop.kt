package solitaire.app.families

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.PathBuilder
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import solitaire.app.journey.Camera
import solitaire.app.journey.Glow
import solitaire.app.journey.Pen
import solitaire.app.journey.radial
import solitaire.app.journey.stage
import solitaire.app.journey.svg
import solitaire.app.journey.toPath
import solitaire.app.kit.Ink
import solitaire.app.kit.panel
import solitaire.engine.families.Family

/**
 * Le plateau de jeu, vu du dessus : un cadre de noyer, un tapis incrusté, le plateau d'argent de la pioche et les
 * niches des familles creusées dans le bois. Rien n'y bouge : les cartes et les textes se posent par-dessus.
 */
internal object TableTop {
    /** Épaisseur du cadre. */
    const val RIM = 26f
    private const val APRON = 12f

    internal const val WALNUT = 0xFF85492B.toInt()
    internal const val WALNUT_DARK = 0xFF5A2E1C.toInt()
    internal const val WALNUT_LIGHT = 0xFFA9683F.toInt()
    private const val MAPLE = 0xFFE0B36E.toInt()
    internal const val BRASS = 0xFFE6A92F.toInt()
    private const val BRASS_DARK = 0xFFB97D1C.toInt()
    private const val SILVER = 0xFFC9D0DC.toInt()
    private const val SILVER_LIGHT = 0xFFEEF2F7.toInt()
    private const val SILVER_DARK = 0xFF8D97AB.toInt()
    private const val THREAD = 0xFF7FC0AE.toInt()
    private const val IRON = 0xFF5B5870.toInt()
    private val CANDLE = Glow(0xFFFFC978.toInt(), 0f to .5f, .5f to .22f, 1f to 0f)

    /** Le dessin ne dépend que de la taille et du nombre de colonnes : l'écran le garde dans son calque et ne le refait qu'à ce moment-là. */
    fun draw(
        pen: Pen,
        layout: FamilyLayout,
    ) = paint(pen, layout)

    private fun paint(
        pen: Pen,
        layout: FamilyLayout,
    ) = with(pen) {
        val w = layout.width
        val h = layout.height
        val (left, right) = layout.left to layout.right
        wall(h, w, layout.margin.width, layout.margin.right)
        at(layout.rail + layout.margin.niche, 0f, layout.margin.figure) { niche() }
        cage(layout)
        val body = round(left, 6f, right, h - 6 - APRON, 20f)
        // L'épaisseur de la table et son ombre.
        at(0f, APRON) { shape(body, WALNUT_DARK, 5f) }
        fill(body, WALNUT)
        clip(body) {
            grain(left, 0f, right + 8, h, 15f)
            line(round(left + 5, 10f, right - 5, h - 10 - APRON, 16f), 3f, WALNUT_LIGHT)
        }
        line(body, 5f)
        inlay(left + 34, right - 34, h - 6 - APRON - RIM / 2 + 1)
        felt(layout)
        for (family in Family.entries) home(layout.home(family), family)
        tray(layout)
    }

    /** Le mur lambrissé, derrière le Valet : du côté de la marge, large de [rail]. */
    internal fun Pen.wall(
        h: Float,
        w: Float,
        rail: Float = RAIL,
        right: Boolean = false,
    ) {
        val from = if (right) w - rail + 10 else 12f
        val to = from + rail - 22
        fill(box(-2f, -2f, w + 2, h + 2), Ink.Wall.toArgb())
        val panel = round(from, 12f, to, h - 10, 6f)
        fill(panel, Ink.WallLight.toArgb())
        line(panel, 2.5f, Ink.Gilt.toArgb(), .5f)
        line(round(from + 7, 19f, to - 7, h - 17, 4f), 1.5f, Ink.Gilt.toArgb(), .3f)
    }

    /** Sa loge : la même que son trône dans les jardins. */
    private fun Pen.niche() {
        for (i in -5..5) at(125f, 122f, turn = i * 15f) { shape(if (i % 2 == 0) svg("M-9,-90 L0,-119 L9,-90Z") else svg("M-8,-90 L0,-110 L8,-90Z"), BRASS_DARK, 3f) }
        shape(svg("M20,262 V122 Q20,16 125,16 Q230,16 230,122 V262Z"), BRASS, 4.5f)
        val inside = svg("M31,262 V124 Q31,27 125,27 Q219,27 219,124 V262Z")
        shape(inside, 0xFF7A2230.toInt(), 3.5f)
        clip(inside) {
            fill(svg("M31,20 H80 Q46,60 46,270 H31Z"), 0xFF531626.toInt())
            glow(125f, 110f, 120f, 130f, CANDLE)
        }
    }

    /** Le bord derrière lequel il se tient. */
    fun ledge(
        pen: Pen,
        layout: FamilyLayout,
    ) = with(pen) {
        at(layout.rail + layout.margin.niche, 0f, layout.margin.figure) {
            shape(round(14f, 254f, 236f, 270f, 5f), WALNUT, 4f)
            line(svg("M20,259 H230"), 2f, WALNUT_LIGHT)
        }
    }

    private fun Pen.cage(layout: FamilyLayout) {
        val a = layout.hostage(0)
        val frame = cageFrame(a)
        shape(frame, 0xFF241A2E.toInt(), 4.5f)
    }

    /** Les barreaux passent devant les otages, sans cacher leur chiffre. */
    fun bars(
        pen: Pen,
        layout: FamilyLayout,
    ) = with(pen) {
        val a = layout.hostage(0)
        val bottom = a.y + CARD_HEIGHT * HOSTAGE_SCALE + 6
        for (index in 0..1) {
            for (x in listOf(.45f, .94f)) {
                val at = layout.hostage(index).x + CARD_WIDTH * HOSTAGE_SCALE * x
                val bar = PathBuilder().moveTo(at, a.y - 6).lineTo(at, bottom).toPath()
                line(bar, 7.5f)
                line(bar, 3.5f, IRON)
            }
        }
        for (y in listOf(a.y - 7, bottom + 1)) {
            val rail = PathBuilder().moveTo(a.x - 9, y).lineTo(a.x + 177, y).toPath()
            line(rail, 10f)
            line(rail, 5.5f, IRON)
        }
        at(a.x + 84, bottom + 1) {
            shape(round(-9f, -5f, 9f, 11f, 3f), BRASS, 3f)
            line(svg("M0,1 V5"), 3f)
        }
    }

    private fun cageFrame(a: Offset) = round(a.x - 9, a.y - 8, a.x + 177, a.y + CARD_HEIGHT * HOSTAGE_SCALE + 8, 5f)

    /** Le tapis, brodé d'un couloir par colonne. Il contourne le bloc de bois où l'on range les familles. */
    private fun Pen.felt(layout: FamilyLayout) {
        val right = layout.right - RIM
        val bottom = layout.felt
        val shelf = layout.home(Family.entries.first()).x - 13
        val under = layout.stock.y + CARD_HEIGHT + 12
        val left = layout.left + RIM
        val cloth = rounded(listOf(left to 22f, shelf to 22f, shelf to under, right to under, right to bottom, left to bottom), 14f)
        val middle = (layout.left + layout.right) / 2 + 4
        canvas.drawPath(cloth, Paint().apply { shader = radial(middle, layout.height * .42f, layout.width * .5f, 0f to 0xFF3A8379.toInt(), .55f to Ink.Table.toArgb(), 1f to 0xFF1B4748.toInt()) })
        clip(cloth) {
            emblem(middle, (layout.tableau + bottom) / 2 + 40)
            for (x in layout.lanes) {
                val lane = round(x - 11, layout.tableau - 9, x + CARD_WIDTH + 11, bottom - 12, 13f)
                fill(lane, 0xFF0E2E33.toInt(), .2f)
                line(lane, 2f, THREAD, .5f)
            }
            glow(layout.stock.x + CARD_WIDTH, layout.stock.y + 90, 330f, 250f, CANDLE, .8f)
            // Le cadre dépasse du tapis : il y porte une ombre.
            canvas.save()
            canvas.translate(3f, 7f)
            shade(cloth)
            canvas.restore()
        }
        line(cloth, 9f)
        line(cloth, 4f, BRASS)
    }

    /** Un soleil brodé, ton sur ton. */
    private fun Pen.emblem(
        x: Float,
        y: Float,
    ) = at(x, y, 1.9f) {
        for (a in 0 until 360 step 15) at(0f, 0f, turn = a.toFloat()) { line(if (a % 30 == 0) svg("M-10,-50 L0,-88 L10,-50") else svg("M-9,-50 L0,-72 L9,-50"), 1.6f, THREAD, .3f) }
        for (r in listOf(24f, 28f)) line(Path().apply { addOval(Rect(Offset.Zero, r * 1.7f)) }, 1.4f, THREAD, .3f)
    }

    /** Une niche creusée dans le bois, doublée de velours aux couleurs de la famille. */
    private fun Pen.home(
        at: Offset,
        family: Family,
    ) {
        val hollow = round(at.x - 4, at.y - 4, at.x + CARD_WIDTH + 4, at.y + CARD_HEIGHT + 4, 12f)
        fill(hollow, family.color.toArgb())
        clip(hollow) {
            fill(hollow, Pen.NIGHT, .42f)
            canvas.save()
            canvas.translate(3f, 8f)
            shade(hollow)
            canvas.restore()
            val velvet = lerp(family.color, Ink.Line, .42f)
            at(at.x + CARD_WIDTH / 2, at.y + CARD_HEIGHT * .36f, 1.8f) { symbol(family, lerp(velvet, Ink.Paper, .8f).toArgb(), velvet.toArgb()) }
        }
        line(hollow, 3.5f)
        line(round(at.x - 6.2f, at.y - 6.2f, at.x + CARD_WIDTH + 6.2f, at.y + CARD_HEIGHT + 6.2f, 14f), 1.8f, MAPLE, .75f)
    }

    /** Le plateau d'argent du Valet : c'est lui qui sert les cartes. */
    private fun Pen.tray(layout: FamilyLayout) {
        val left = layout.stock.x - 11
        val right = layout.waste.x + CARD_WIDTH + 11
        val top = layout.stock.y - 9
        val bottom = layout.stock.y + CARD_HEIGHT + 10
        val middle = (top + bottom) / 2
        val plate = round(left, top, right, bottom, 26f)
        at(4f, 9f) { fill(plate, Pen.NIGHT, .35f) }
        for ((x, side) in listOf(left to -1f, right to 1f)) {
            val handle =
                PathBuilder()
                    .moveTo(x, middle - 34)
                    .quadTo(x + side * 21, middle - 30, x + side * 13, middle)
                    .quadTo(x + side * 21, middle + 30, x, middle + 34)
                    .toPath()
            line(handle, 11f)
            line(handle, 5.5f, SILVER)
        }
        shape(plate, SILVER_LIGHT, 4.5f)
        val basin = round(left + 6, top + 6, right - 6, bottom - 6, 20f)
        shape(basin, SILVER, 2.5f)
        clip(basin) {
            fill(rounded(listOf(left + 120 to top, left + 175 to top, left + 75 to bottom, left + 20 to bottom), 1f), SILVER_LIGHT, .8f)
            fill(rounded(listOf(left + 196 to top, left + 212 to top, left + 112 to bottom, left + 96 to bottom), 1f), SILVER_LIGHT, .8f)
            fill(rounded(listOf(right - 34 to top, right to top, right to bottom, right - 120 to bottom), 1f), SILVER_DARK, .4f)
        }
        // Une place gravée pour chaque pile.
        for (pile in listOf(layout.stock, layout.waste)) line(round(pile.x + 3, pile.y + 3, pile.x + CARD_WIDTH - 3, pile.y + CARD_HEIGHT - 3, 9f), 2f, 0xFF6E7890.toInt(), .8f)
    }

    /** Un chant de table vu de face, pour la bataille. */
    fun edge(
        pen: Pen,
        width: Float,
        y: Float,
    ) = with(pen) {
        val bar = box(-10f, y, width + 10, y + 26)
        fill(bar, WALNUT)
        clip(bar) { grain(0f, y, width, y + 26, 9f) }
        line(PathBuilder().moveTo(0f, y + 4).lineTo(width, y + 4).toPath(), 3f, WALNUT_LIGHT)
        inlay(20f, width - 20, y + 14)
        line(bar, 4.5f)
        val bead = PathBuilder().moveTo(-10f, y + 28).lineTo(width + 10, y + 28).toPath()
        line(bead, 9f)
        line(bead, 4f, BRASS)
    }

    /** Une frise de losanges clairs et sombres. */
    private fun Pen.inlay(
        from: Float,
        to: Float,
        y: Float,
    ) {
        val count = ((to - from) / 30).toInt()
        val step = (to - from) / count
        for (i in 0..count) {
            at(from + i * step, y) {
                fill(svg("M-9,0 L0,-5 L9,0 L0,5Z"), if (i % 2 == 0) MAPLE else WALNUT_DARK)
                if (i < count) dotLine(step)
            }
        }
    }

    private fun Pen.dotLine(step: Float) = line(PathBuilder().moveTo(12f, 0f).lineTo(step - 12, 0f).toPath(), 1.6f, MAPLE, .7f)

    /** Les veines du bois : de longs traits qui ondulent un peu. */
    internal fun Pen.grain(
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        gap: Float,
    ) {
        var y = top + 3
        var i = 0
        while (y < bottom) {
            val path = PathBuilder().moveTo(left, y)
            var x = left
            while (x < right) {
                val sway = 3.2f * sin(x * .013f + i * 1.7f) + 1.6f * sin(x * .031f + i)
                x += 60
                path.quadTo(x - 30, y + sway * 1.6f, x, y + sway)
            }
            line(path.toPath(), if (i % 3 == 0) 2.4f else 1.4f, WALNUT_DARK, if (i % 3 == 0) .5f else .35f)
            y += gap * (.7f + .5f * sin(i * 2.3f).let { it * it })
            i++
        }
    }

    /** Une ombre douce le long d'un bord. Trois traits superposés : un vrai flou coûterait trop cher à chaque image. */
    internal fun Pen.shade(edge: Path) {
        for ((width, alpha) in listOf(24f to .16f, 16f to .2f, 9f to .24f)) line(edge, width, Pen.NIGHT, alpha)
    }

    /**
     * Le plateau en image, rebord compris : la plongée de l'aventure y fond les jardins, et la table le pose tel quel. Tracé,
     * il coûterait une longue image chaque fois qu'on s'assoit, ses veines et ses ombres étant des contours courbes, lents
     * sur iOS. Gardée tant que la taille, l'échelle et le nombre de colonnes ne changent pas.
     */
    fun image(
        layout: FamilyLayout,
        scale: Float,
    ): ImageBitmap {
        val key = key(layout, scale)
        kept?.let { (of, image) -> if (of == key) return image }
        return render(layout, scale).also { kept = key to it }
    }

    /** L'image du plateau si elle est déjà faite, sans attendre. */
    fun ready(
        layout: FamilyLayout,
        scale: Float,
    ): ImageBitmap? = kept?.takeIf { it.first == key(layout, scale) }?.second

    // La dernière image faite, et ce dont elle dépend. Une seule : chaque taille de fenêtre en demanderait une autre.
    private var kept: Pair<List<Any>, ImageBitmap>? = null

    private fun key(
        layout: FamilyLayout,
        scale: Float,
    ) = listOf(layout.state.columns.size, layout.width, layout.height, layout.margin.width, layout.margin.right, scale)

    private fun render(
        layout: FamilyLayout,
        scale: Float,
    ) = ImageBitmap((layout.width * scale).roundToInt(), (layout.height * scale).roundToInt()).also { image ->
        val canvas = Canvas(image)
        canvas.scale(scale, scale)
        val pen = Pen(canvas, Camera.following(0f, 0f, 0f))
        paint(pen, layout)
        ledge(pen, layout)
    }
}

internal fun DrawScope.tableTop(layout: FamilyLayout) = stage(Offset.Zero) { TableTop.draw(it, layout) }

/** Le symbole d'une famille, le même que sur ses cartes, centré et haut d'une cinquantaine d'unités. */
internal fun Pen.symbol(
    family: Family,
    color: Int,
    eyes: Int = family.color.toArgb(),
) {
    when (family) {
        Family.Wig -> {
            fill(svg("M0,-25 Q-20,-25 -18,-10 Q-27,-8 -24,2 Q-30,8 -23,14 Q-22,24 -12,21 Q-6,16 -9,10 Q-13,0 -8,-8 H8 Q13,0 9,10 Q6,16 12,21 Q22,24 23,14 Q30,8 24,2 Q27,-8 18,-10 Q20,-25 0,-25Z"), color)
            line(svg("M-17,-3 q-4,5 1,8 M17,-3 q4,5 -1,8"), 3f, eyes)
        }

        Family.Knight -> {
            fill(svg("M-17,24 Q-20,-2 -14,-12 Q-8,-20 0,-20 Q8,-20 14,-12 Q20,-2 17,24 Q0,30 -17,24Z"), color)
            fill(svg("M0,-20 Q6,-32 24,-26 Q20,-14 12,-13Z"), color)
            fill(svg("M-17,-3.5 H-3 V1.5 H-17Z M3,-3.5 H17 V1.5 H3Z"), eyes)
            line(svg("M0,4 V24 M-9,9 V19 M9,9 V19"), 3f, eyes)
        }

        Family.Actor -> {
            fill(svg("M-22,-21 Q0,-13 22,-21 Q26,8 14,19 Q0,30 -14,19 Q-26,8 -22,-21Z"), color)
            line(svg("M-14,-5 Q-9,-12 -4,-5 M4,-5 Q9,-12 14,-5"), 3.8f, eyes)
            fill(svg("M-12,4 Q0,9 12,4 Q9,18 0,18 Q-9,18 -12,4Z"), eyes)
        }

        Family.Puppet -> {
            dot(0f, -13f, 11.5f, color)
            fill(svg("M-6,-1 H6 L9,4 L22,-9 Q28,-10 27,-3 L13,12 L17,25 H-17 L-13,12 L-27,-3 Q-28,-10 -22,-9 L-9,4Z"), color)
            dot(-4f, -14f, 2.2f, eyes)
            dot(4f, -14f, 2.2f, eyes)
            line(svg("M-4,-8.5 Q0,-5 4,-8.5"), 2.2f, eyes)
        }
    }
}

internal fun box(
    left: Float,
    top: Float,
    right: Float,
    bottom: Float,
): Path = Pen.polygon(listOf(Offset(left, top), Offset(right, top), Offset(right, bottom), Offset(left, bottom)), closed = true)

internal fun round(
    left: Float,
    top: Float,
    right: Float,
    bottom: Float,
    r: Float,
) = rounded(listOf(left to top, right to top, right to bottom, left to bottom), r)

/** Un contour à angles vifs, puis adoucis. */
internal fun rounded(
    corners: List<Pair<Float, Float>>,
    r: Float,
): Path =
    Path().apply {
        corners.forEachIndexed { i, (x, y) ->
            fun toward(other: Pair<Float, Float>): Offset {
                val length = hypot(other.first - x, other.second - y)
                val t = min(r, length / 2) / length
                return Offset(x + (other.first - x) * t, y + (other.second - y) * t)
            }
            val before = toward(corners[(i + corners.size - 1) % corners.size])
            val after = toward(corners[(i + 1) % corners.size])
            if (i == 0) moveTo(before.x, before.y) else lineTo(before.x, before.y)
            quadraticTo(x, y, after.x, after.y)
        }
        close()
    }
