package solitaire.app.families

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import solitaire.app.kit.Bleed
import solitaire.app.kit.Ink
import solitaire.app.kit.overWindow
import solitaire.app.kit.panel

/**
 * Le mur des tables, jusqu'aux bords de la fenêtre. Dans la bande d'une encoche, un pilastre du même lambris que le
 * panneau derrière le Valet, et autour de l'encoche un médaillon doré au cœur noir, où elle disparaît. Une bande trop
 * étroite pour un pilastre, comme la marge d'un coin arrondi, reste du mur.
 */
fun Modifier.paneling(bleed: Bleed) = drawBehind { paneling(bleed) }

/** Le même, dessiné à la main : à la fin d'une plongée, il apparaît avec la table. */
fun DrawScope.paneling(
    bleed: Bleed,
    alpha: Float = 1f,
) = overWindow(bleed) { window ->
    drawRect(Ink.Wall, size = window, alpha = alpha)
    val pt = bleed.dp
    val ends = maxOf(bleed.corner * .9f, 12 * pt)
    for ((from, to) in listOf(0f to bleed.left, window.width - bleed.right to window.width)) {
        if (to - from < PILASTER * pt) continue
        val panel = Rect(from + 4 * pt, ends, to - 4 * pt, window.height - ends)
        drawRoundRect(Ink.WallLight, panel.topLeft, panel.size, CornerRadius(6 * pt), alpha = alpha)
        drawRoundRect(Ink.Gilt.copy(alpha = .55f), panel.topLeft, panel.size, CornerRadius(6 * pt), Stroke(1.9f * pt), alpha = alpha)
        val inner = panel.deflate(5 * pt)
        drawRoundRect(Ink.Gilt.copy(alpha = .3f), inner.topLeft, inner.size, CornerRadius(4 * pt), Stroke(1.25f * pt), alpha = alpha)
        for (cutout in bleed.cutouts.map { it.translate(bleed.left, bleed.top) }.filter { it.center.x in from..to }) {
            medallion(cutout, (from + to) / 2, pt, alpha)
        }
    }
}

/** Autour de l'encoche, assez large pour la couvrir : noir dedans, puis un filet d'or, un de mur, un d'or pâle. */
private fun DrawScope.medallion(
    cutout: Rect,
    middle: Float,
    pt: Float,
    alpha: Float,
) {
    val half = cutout.width / 2 + 6.5f * pt
    val box = Rect(middle - half, cutout.top - 12 * pt, middle + half, cutout.bottom + 12 * pt)
    val round = CornerRadius(half)
    drawRoundRect(Color(0x8CC99A45), box.inflate(4.4f * pt).topLeft, box.inflate(4.4f * pt).size, CornerRadius(half + 4.4f * pt), alpha = alpha)
    drawRoundRect(Ink.Wall, box.inflate(3.1f * pt).topLeft, box.inflate(3.1f * pt).size, CornerRadius(half + 3.1f * pt), alpha = alpha)
    drawRoundRect(Ink.Gilt, box.topLeft, box.size, round, alpha = alpha)
    val heart = box.deflate(3.1f * pt)
    drawRoundRect(HEART, heart.topLeft, heart.size, CornerRadius(half - 3.1f * pt), alpha = alpha)
    for (y in listOf(box.top - 15 * pt, box.bottom + 15 * pt)) {
        val side = 7.5f * pt
        rotate(45f, Offset(middle, y)) {
            drawRect(Ink.Gilt, Offset(middle - side / 2, y - side / 2), Size(side, side), alpha = alpha)
        }
    }
}

/** Le plus étroit des pilastres, en points : en deçà, la bande reste du mur. */
private const val PILASTER = 30f

/** Le cœur du médaillon : presque noir, pour que l'îlot, noir lui-même, s'y fonde. */
private val HEART = Color(0xFF050307)
