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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import solitaire.app.onPoint
import solitaire.app.ui.TextFont
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// Dans cette interface, un `dp` est une unité de la table : l'écran règle lui-même la densité.

/** [shown] : nombre de lettres déjà écrites. Les autres gardent leur place, invisibles : le texte ne bouge pas en s'écrivant. */
@Composable
fun Say(text: String, size: Int, modifier: Modifier = Modifier, color: Color = Ink.Paper, align: TextAlign = TextAlign.Start, shown: Int = text.length) {
    val unbroken = text.unbroken()
    BasicText(
        if (shown >= text.length) AnnotatedString(unbroken) else buildAnnotatedString {
            append(unbroken)
            addStyle(SpanStyle(color = Color.Transparent), shown.coerceAtLeast(0), unbroken.length)
        },
        modifier,
        style = TextStyle(color = color, fontFamily = TextFont, fontWeight = FontWeight.SemiBold, fontSize = size.sp, lineHeight = (size * 1.28f).sp, textAlign = align),
    )
}

/** Ni ponctuation seule en début de ligne, ni petit mot perdu sur la dernière. */
private fun String.unbroken() = replace(Regex(" (?=[!?:;»])"), "\u00A0").replace("« ", "«\u00A0").replace(Regex("(?<=.{14}) (?=\\S{1,5}$)"), "\u00A0")

fun Modifier.at(x: Float, y: Float) = offset(x.dp, y.dp)

/** Un panneau de boiserie : quatre coins rentrants et un filet doré. */
fun Modifier.panel(notch: Int = 20) = drawBehind {
    fun outline(inset: Float, r: Float) = Path().apply {
        val right = size.width - inset
        val bottom = size.height - inset
        fun corner(x: Float, y: Float, from: Float) = arcTo(Rect(Offset(x, y), r), from, -90f, false)
        moveTo(inset + r, inset)
        lineTo(right - r, inset); corner(right, inset, 180f)
        lineTo(right, bottom - r); corner(right, bottom, 270f)
        lineTo(inset + r, bottom); corner(inset, bottom, 0f)
        lineTo(inset, inset + r); corner(inset, inset, 90f)
        close()
    }
    val body = outline(0f, notch.dp.toPx())
    drawPath(body, Ink.Paper)
    drawPath(body, Ink.Line, style = Stroke(3.dp.toPx()))
    drawPath(outline(8.dp.toPx(), notch.dp.toPx()), Ink.Gilt, style = Stroke(2.dp.toPx()))
}

/** Papier cerné d'encre. */
fun Modifier.paper(fill: Color = Ink.Paper, radius: Int = 14) =
    background(fill, RoundedCornerShape(radius.dp)).border(3.dp, Ink.Line, RoundedCornerShape(radius.dp))

/** L'appareil a-t-il un clavier ? Sans lui, les boutons taisent leur raccourci. */
val LocalKeyboard = staticCompositionLocalOf { true }

/** Le réglage du son, à portée des écrans qui l'affichent. */
class SoundSwitch(private val read: () -> Boolean, val toggle: () -> Unit) {
    val on get() = read()
}

val LocalSoundSwitch = staticCompositionLocalOf<SoundSwitch?> { null }

/** Ce que les boutons laissent libre en haut et en bas de leur dessin, où ils réagissent quand même. */
internal val LocalSlack = staticCompositionLocalOf { 0f }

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
    val slack = LocalSlack.current
    Box(
        modifier.hoverable(interactions, enabled).clickable(interactions, indication = null, enabled = enabled, onClick = onClick).padding(vertical = slack.dp).drawBehind {
            val radius = CornerRadius(11.dp.toPx())
            val body = Size(this.size.width, this.size.height - 4.dp.toPx())
            drawRoundRect(Ink.Line.copy(alpha = alpha), Offset(0f, 4.dp.toPx()), body, radius)
            drawRoundRect(face.copy(alpha = alpha), Offset(0f, sink.dp.toPx()), body, radius)
            drawRoundRect(Ink.Line.copy(alpha = alpha), Offset(0f, sink.dp.toPx()), body, radius, style = Stroke(3.dp.toPx()))
        },
    ) {
        val shortcut = shortcut.takeIf { LocalKeyboard.current }
        Row(Modifier.fillMaxSize().padding(horizontal = if (shortcut == null) 5.dp else 14.dp).padding(bottom = 4.dp).offset(y = sink.dp), verticalAlignment = Alignment.CenterVertically) {
            val color = Ink.Line.copy(alpha = alpha)
            if (shortcut == null) Spacer(Modifier.weight(1f))
            Say(label, size, color = color)
            Spacer(Modifier.weight(1f))
            if (shortcut != null) Say(shortcut, size - 2, color = color.copy(alpha = alpha * 0.6f))
        }
    }
}

/** Une réponse dans un panneau : ce qu'on fait, et ce qu'on y gagne. Souris et clavier partagent la même sélection. */
@Composable
fun Choice(label: String, note: String, chosen: Boolean, enabled: Boolean = true, onHover: () -> Unit, onClick: () -> Unit) {
    // Choisi au clavier hors de la vue, il y revient : le panneau défile jusqu'à lui.
    val view = remember { BringIntoViewRequester() }
    LaunchedEffect(chosen) { if (chosen) view.bringIntoView() }
    Column(
        Modifier.bringIntoViewRequester(view).fillMaxWidth().onPoint(enabled, show = onHover)
            .clickable(interactionSource = null, indication = null, onClick = onClick)
            .drawBehind {
                val radius = CornerRadius(11.dp.toPx())
                val body = Size(size.width, size.height - 4.dp.toPx())
                val alpha = if (enabled) 1f else .35f
                drawRoundRect(Ink.Line.copy(alpha = alpha), Offset(0f, 4.dp.toPx()), body, radius)
                drawRoundRect(if (chosen) Ink.Gold else Color.White, Offset.Zero, body, radius)
                drawRoundRect(Ink.Line.copy(alpha = alpha), Offset.Zero, body, radius, style = Stroke(3.dp.toPx()))
            }.padding(start = 16.dp, end = 16.dp, top = 9.dp, bottom = 13.dp),
    ) {
        Say(label, 20, color = Ink.Line.copy(alpha = if (enabled) 1f else .55f))
        if (note.isNotEmpty()) Say(note, 17, color = Ink.Line.copy(alpha = if (enabled) .75f else .5f))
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

/** Un cachet de cire : la marque des passe-droits. */
/** L'œil de la Dame, sur le haut d'une carte cachée qu'elle a lue : la seule partie qui dépasse dans une colonne. */
fun DrawScope.eye(center: Offset, unit: Float) {
    val violet = Color(0xFF9A3F86)
    drawRoundRect(violet, Offset(center.x - 30 * unit, center.y - 9 * unit), androidx.compose.ui.geometry.Size(60 * unit, 18 * unit), CornerRadius(9 * unit))
    drawRoundRect(Ink.Line, Offset(center.x - 30 * unit, center.y - 9 * unit), androidx.compose.ui.geometry.Size(60 * unit, 18 * unit), CornerRadius(9 * unit), style = Stroke(2.5f * unit))
    drawOval(Color.White, Offset(center.x - 13 * unit, center.y - 5.5f * unit), androidx.compose.ui.geometry.Size(26 * unit, 11 * unit))
    drawOval(Ink.Line, Offset(center.x - 13 * unit, center.y - 5.5f * unit), androidx.compose.ui.geometry.Size(26 * unit, 11 * unit), style = Stroke(2f * unit))
    drawCircle(Ink.Line, 3.6f * unit, center)
}

fun DrawScope.seal(center: Offset, radius: Float) {
    val wax = listOf(0f to 0.86f, 60f to 0.8f, 130f to 0.88f, 190f to 0.8f, 250f to 0.87f, 310f to 0.82f)
        .map { (angle, reach) -> center + Offset(cos(angle * PI.toFloat() / 180), sin(angle * PI.toFloat() / 180)) * (radius * reach * 0.42f) }
    for (drop in wax) drawCircle(Ink.Line, radius * 0.72f + 2.5f.dp.toPx(), drop)
    for (drop in wax) drawCircle(Ink.Wax, radius * 0.72f, drop)
    drawCircle(Ink.Line.copy(alpha = 0.45f), radius * 0.62f, center, style = Stroke(1.8f.dp.toPx()))
    val star = Path().apply {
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
fun DrawScope.glow(color: Color, width: Float = 5f) {
    val w = width.dp.toPx()
    drawRoundRect(color, Offset(-w / 2, -w / 2), Size(size.width + w, size.height + w), CornerRadius(size.width * 0.07f), style = Stroke(w))
}
