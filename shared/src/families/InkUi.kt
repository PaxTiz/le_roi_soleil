package solitaire.app.families

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import solitaire.app.kit.Ink

fun DrawScope.picture(
    image: ImageBitmap,
    filter: ColorFilter? = null,
) = drawImage(image, dstSize = IntSize(size.width.toInt(), size.height.toInt()), colorFilter = filter, filterQuality = FilterQuality.Medium)

@Composable
fun Picture(
    image: ImageBitmap,
    width: Float,
    height: Float,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.size(width.dp, height.dp)) { picture(image) }
}

/** L'éclair d'une compétence, centré en [center]. */
fun DrawScope.bolt(
    center: Offset,
    radius: Float,
    lit: Boolean = false,
) {
    drawCircle(Ink.Line, radius * 1.18f, center)
    drawCircle(if (lit) Color.White else Ink.Gold, radius, center)
    val path =
        Path().apply {
            moveTo(center.x + radius * 0.22f, center.y - radius * 0.72f)
            lineTo(center.x - radius * 0.5f, center.y + radius * 0.14f)
            lineTo(center.x - radius * 0.02f, center.y + radius * 0.14f)
            lineTo(center.x - radius * 0.22f, center.y + radius * 0.72f)
            lineTo(center.x + radius * 0.5f, center.y - radius * 0.14f)
            lineTo(center.x + radius * 0.02f, center.y - radius * 0.14f)
            close()
        }
    drawPath(path, Ink.Line)
}

/** L'œil de la Dame, sur le haut d'une carte cachée qu'elle a lue : la seule partie qui dépasse dans une colonne. */
fun DrawScope.eye(
    center: Offset,
    unit: Float,
) {
    val violet = Color(0xFF9A3F86)
    drawRoundRect(
        violet,
        Offset(center.x - 30 * unit, center.y - 9 * unit),
        androidx.compose.ui.geometry
            .Size(60 * unit, 18 * unit),
        CornerRadius(9 * unit),
    )
    drawRoundRect(
        Ink.Line,
        Offset(center.x - 30 * unit, center.y - 9 * unit),
        androidx.compose.ui.geometry
            .Size(60 * unit, 18 * unit),
        CornerRadius(9 * unit),
        style = Stroke(2.5f * unit),
    )
    drawOval(
        Color.White,
        Offset(center.x - 13 * unit, center.y - 5.5f * unit),
        androidx.compose.ui.geometry
            .Size(26 * unit, 11 * unit),
    )
    drawOval(
        Ink.Line,
        Offset(center.x - 13 * unit, center.y - 5.5f * unit),
        androidx.compose.ui.geometry
            .Size(26 * unit, 11 * unit),
        style = Stroke(2f * unit),
    )
    drawCircle(Ink.Line, 3.6f * unit, center)
}

/** Un cachet de cire : la marque des passe-droits. */
fun DrawScope.seal(
    center: Offset,
    radius: Float,
) {
    val wax =
        listOf(0f to 0.86f, 60f to 0.8f, 130f to 0.88f, 190f to 0.8f, 250f to 0.87f, 310f to 0.82f)
            .map { (angle, reach) -> center + Offset(cos(angle * PI.toFloat() / 180), sin(angle * PI.toFloat() / 180)) * (radius * reach * 0.42f) }
    for (drop in wax) drawCircle(Ink.Line, radius * 0.72f + 2.5f.dp.toPx(), drop)
    for (drop in wax) drawCircle(Ink.Wax, radius * 0.72f, drop)
    drawCircle(Ink.Line.copy(alpha = 0.45f), radius * 0.62f, center, style = Stroke(1.8f.dp.toPx()))
    val star =
        Path().apply {
            for (i in 0 until 8) {
                val reach = radius * if (i % 2 == 0) 0.46f else 0.17f
                val x = center.x + sin(i * PI.toFloat() / 4) * reach
                val y = center.y - cos(i * PI.toFloat() / 4) * reach
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
    drawPath(star, Ink.Paper)
}

/** Contour lumineux autour d'une carte. */
fun DrawScope.glow(
    color: Color,
    width: Float = 5f,
) {
    val w = width.dp.toPx()
    drawRoundRect(color, Offset(-w / 2, -w / 2), Size(size.width + w, size.height + w), CornerRadius(size.width * 0.07f), style = Stroke(w))
}
