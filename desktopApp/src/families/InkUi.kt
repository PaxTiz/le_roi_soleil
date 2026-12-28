package solitaire.app.families

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import solitaire.app.ui.TextFont

// Dans cette interface, un `dp` est une unité de la table : l'écran règle lui-même la densité.

@Composable
fun Say(text: String, size: Int, modifier: Modifier = Modifier, color: Color = Ink.Paper, align: TextAlign = TextAlign.Start) {
    BasicText(
        text, modifier,
        style = TextStyle(color = color, fontFamily = TextFont, fontWeight = FontWeight.SemiBold, fontSize = size.sp, lineHeight = (size * 1.28f).sp, textAlign = align),
    )
}

fun Modifier.at(x: Float, y: Float) = offset(x.dp, y.dp)

/** Papier cerné d'encre. */
fun Modifier.paper(fill: Color = Ink.Paper, radius: Int = 14) =
    background(fill, RoundedCornerShape(radius.dp)).border(3.dp, Ink.Line, RoundedCornerShape(radius.dp))

@Composable
fun InkButton(
    label: String,
    modifier: Modifier = Modifier,
    shortcut: String? = null,
    primary: Boolean = false,
    enabled: Boolean = true,
    size: Int = 17,
    fill: Color? = null,
    onClick: () -> Unit,
) {
    val interactions = remember { MutableInteractionSource() }
    val hovered by interactions.collectIsHoveredAsState()
    val pressed by interactions.collectIsPressedAsState()
    val face = fill ?: if (primary) (if (hovered) Ink.GoldLight else Ink.Gold) else if (hovered) Ink.Paper else Ink.PaperSoft
    val alpha = if (enabled) 1f else 0.4f
    val sink = if (pressed && enabled) 3f else 0f
    Box(
        modifier.hoverable(interactions, enabled).clickable(interactions, indication = null, enabled = enabled, onClick = onClick).drawBehind {
            val radius = CornerRadius(11.dp.toPx())
            val body = Size(this.size.width, this.size.height - 4.dp.toPx())
            drawRoundRect(Ink.Line.copy(alpha = alpha), Offset(0f, 4.dp.toPx()), body, radius)
            drawRoundRect(face.copy(alpha = alpha), Offset(0f, sink.dp.toPx()), body, radius)
            drawRoundRect(Ink.Line.copy(alpha = alpha), Offset(0f, sink.dp.toPx()), body, radius, style = Stroke(3.dp.toPx()))
        },
    ) {
        Row(Modifier.fillMaxSize().padding(horizontal = 14.dp).padding(bottom = 4.dp).offset(y = sink.dp), verticalAlignment = Alignment.CenterVertically) {
            val color = Ink.Line.copy(alpha = alpha)
            if (shortcut == null) Spacer(Modifier.weight(1f))
            Say(label, size, color = color)
            Spacer(Modifier.weight(1f))
            if (shortcut != null) Say(shortcut, size - 2, color = color.copy(alpha = alpha * 0.6f))
        }
    }
}

fun DrawScope.picture(image: ImageBitmap, filter: ColorFilter? = null) =
    drawImage(image, dstSize = IntSize(size.width.toInt(), size.height.toInt()), colorFilter = filter, filterQuality = FilterQuality.Medium)

@Composable
fun Picture(image: ImageBitmap, width: Float, height: Float, modifier: Modifier = Modifier) {
    Canvas(modifier.size(width.dp, height.dp)) { picture(image) }
}

/** L'éclair d'une compétence, centré en [center]. */
fun DrawScope.bolt(center: Offset, radius: Float, lit: Boolean = false) {
    drawCircle(Ink.Line, radius * 1.18f, center)
    drawCircle(if (lit) Color.White else Ink.Gold, radius, center)
    val path = Path().apply {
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

/** Contour lumineux autour d'une carte. */
fun DrawScope.glow(color: Color, width: Float = 5f) {
    val w = width.dp.toPx()
    drawRoundRect(color, Offset(-w / 2, -w / 2), Size(size.width + w, size.height + w), CornerRadius(size.width * 0.07f), style = Stroke(w))
}
