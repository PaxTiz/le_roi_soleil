package solitaire.app.kit

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import solitaire.app.onPoint
import solitaire.app.settings.Command
import solitaire.app.settings.LocalKeys
import solitaire.app.ui.TextFont

// Dans cette interface, un `dp` est une unité de la table : l'écran règle lui-même la densité.

/**
 * [shown] : nombre de lettres déjà écrites. Les autres gardent leur place, invisibles : le texte ne bouge pas en s'écrivant.
 * [fit] : sur une seule ligne, un peu plus petit s'il le faut pour y tenir.
 */
@Composable
fun Say(
    text: String,
    size: Int,
    modifier: Modifier = Modifier,
    color: Color = Ink.Paper,
    align: TextAlign = TextAlign.Start,
    shown: Int = text.length,
    fit: Boolean = false,
) {
    val unbroken = text.unbroken()
    BasicText(
        if (shown >= text.length) {
            AnnotatedString(unbroken)
        } else {
            buildAnnotatedString {
                append(unbroken)
                addStyle(SpanStyle(color = Color.Transparent), shown.coerceAtLeast(0), unbroken.length)
            }
        },
        modifier,
        style = TextStyle(color = color, fontFamily = TextFont, fontWeight = FontWeight.SemiBold, fontSize = size.sp, lineHeight = (size * 1.28f).sp, textAlign = align),
        maxLines = if (fit) 1 else Int.MAX_VALUE,
        softWrap = !fit,
        autoSize = if (fit) TextAutoSize.StepBased((size * .6f).sp, size.sp, .5.sp) else null,
    )
}

/** Ni ponctuation seule en début de ligne, ni petit mot perdu sur la dernière. */
private fun String.unbroken() = replace(Regex(" (?=[!?:;»])"), "\u00A0").replace("« ", "«\u00A0").replace(Regex("(?<=.{14}) (?=\\S{1,5}$)"), "\u00A0")

fun Modifier.at(
    x: Float,
    y: Float,
) = offset(x.dp, y.dp)

/** Un panneau de boiserie : quatre coins rentrants et un filet doré. */
fun Modifier.panel(notch: Int = 20) =
    drawBehind {
        fun outline(
            inset: Float,
            r: Float,
        ) = Path().apply {
            val right = size.width - inset
            val bottom = size.height - inset

            fun corner(
                x: Float,
                y: Float,
                from: Float,
            ) = arcTo(Rect(Offset(x, y), r), from, -90f, false)
            moveTo(inset + r, inset)
            lineTo(right - r, inset)
            corner(right, inset, 180f)
            lineTo(right, bottom - r)
            corner(right, bottom, 270f)
            lineTo(inset + r, bottom)
            corner(inset, bottom, 0f)
            lineTo(inset, inset + r)
            corner(inset, inset, 90f)
            close()
        }
        val body = outline(0f, notch.dp.toPx())
        drawPath(body, Ink.Paper)
        drawPath(body, Ink.Line, style = Stroke(3.dp.toPx()))
        drawPath(outline(8.dp.toPx(), notch.dp.toPx()), Ink.Gilt, style = Stroke(2.dp.toPx()))
    }

/** Papier cerné d'encre. */
fun Modifier.paper(
    fill: Color = Ink.Paper,
    radius: Int = 14,
) = background(fill, RoundedCornerShape(radius.dp)).border(3.dp, Ink.Line, RoundedCornerShape(radius.dp))

/** L'appareil a-t-il un clavier ? Sans lui, les boutons taisent leur raccourci. */
val LocalKeyboard = staticCompositionLocalOf { true }

/** Les trois tailles de bouton, et pas une de plus. Sur téléphone, les trois ont la même hauteur : celle du doigt. */
enum class ButtonSize(
    val height: Int,
    val text: Int,
) {
    Small(38, 15),
    Medium(42, 17),
    Large(52, 19),
}

/** La hauteur où un contrôle réagit, et ce que son dessin y laisse libre en haut et en bas. */
@Composable
private fun reach(size: ButtonSize): Dp = (LocalHandheld.current?.button ?: size.height.toFloat()).dp

@Composable
private fun slack(): Dp = (LocalHandheld.current?.slack ?: 0f).dp

/**
 * Un bouton. [primary] : l'action principale, en jaune ; une seule par écran. [shortcut] : la commande qui fait la même chose au
 * clavier ; sa touche s'affiche. Sa hauteur vient de [size], pas de [modifier].
 */
@Composable
fun InkButton(
    label: String,
    modifier: Modifier = Modifier,
    shortcut: Command? = null,
    primary: Boolean = false,
    enabled: Boolean = true,
    size: ButtonSize = ButtonSize.Medium,
    fill: Color? = null,
    ink: Color = Ink.Line,
    onClick: () -> Unit,
) {
    val interactions = remember { MutableInteractionSource() }
    val hovered by interactions.collectIsHoveredAsState()
    val pressed by interactions.collectIsPressedAsState()
    val face =
        fill ?: if (primary) {
            (if (hovered) Ink.GoldLight else Ink.Gold)
        } else if (hovered) {
            Ink.Paper
        } else {
            Ink.PaperSoft
        }
    val alpha = if (enabled) 1f else 0.4f
    val sink = if (pressed && enabled) 3f else 0f
    Box(
        modifier.height(reach(size)).hoverable(interactions, enabled).clickable(interactions, indication = null, enabled = enabled, onClick = onClick).padding(vertical = slack()).drawBehind {
            val radius = CornerRadius(11.dp.toPx())
            val body = Size(this.size.width, this.size.height - 4.dp.toPx())
            drawRoundRect(Ink.Line.copy(alpha = alpha), Offset(0f, 4.dp.toPx()), body, radius)
            drawRoundRect(face.copy(alpha = alpha), Offset(0f, sink.dp.toPx()), body, radius)
            drawRoundRect(Ink.Line.copy(alpha = alpha), Offset(0f, sink.dp.toPx()), body, radius, style = Stroke(3.dp.toPx()))
        },
    ) {
        val key = shortcut?.takeIf { LocalKeyboard.current }?.let(LocalKeys.current::label)
        Row(
            Modifier
                .fillMaxSize()
                .padding(horizontal = if (key == null) 5.dp else 14.dp)
                .padding(bottom = 4.dp)
                .offset(y = sink.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val color = ink.copy(alpha = alpha)
            // La touche d'abord : le nom prend la place qui reste, et rétrécit un peu s'il n'y tient pas.
            Say(label, size.text, Modifier.weight(1f), color, if (key == null) TextAlign.Center else TextAlign.Start, fit = true)
            if (key != null) Say(key, size.text - 2, Modifier.padding(start = 8.dp), color.copy(alpha = alpha * 0.6f))
        }
    }
}

/** Quitte un écran entier, toujours en bas à gauche. Un panneau, lui, se referme par sa [Cross]. */
@Composable
fun BackButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) = InkButton("Retour", modifier.width(150.dp), Command.Back, onClick = onClick)

/** La croix qui referme un panneau, toujours en haut à droite. */
@Composable
fun Cross(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val interactions = remember { MutableInteractionSource() }
    val hovered by interactions.collectIsHoveredAsState()
    val pressed by interactions.collectIsPressedAsState()
    val side = reach(ButtonSize.Medium)
    Canvas(
        modifier
            .size(side)
            .semantics { contentDescription = "Fermer" }
            .hoverable(interactions)
            .clickable(interactions, indication = null, onClick = onClick)
            .padding(vertical = slack()),
    ) {
        val drop = 4.dp.toPx()
        val radius = (size.height - drop) / 2
        // Contre le bord droit, comme le reste du panneau : ce qui réagit autour s'étend vers la gauche.
        val middle = size.width - radius
        val center = Offset(middle, radius + if (pressed) 3.dp.toPx() else 0f)
        drawCircle(Ink.Line, radius, Offset(middle, radius + drop))
        drawCircle(if (hovered) Ink.Paper else Ink.PaperSoft, radius, center)
        drawCircle(Ink.Line, radius, center, style = Stroke(3.dp.toPx()))
        val arm = radius * .32f
        for (way in listOf(-1f, 1f)) drawLine(Ink.Line, center + Offset(-arm, -arm * way), center + Offset(arm, arm * way), 4.dp.toPx(), StrokeCap.Round)
    }
}

/**
 * Des onglets : une réglette, où celui qui est ouvert est en sombre. Le jaune reste aux actions. [width] : la largeur de
 * chacun ; sans elle, celle de son texte. [even] : ils se partagent toute la place. [badge] : une image devant le nom, si
 * l'onglet en a une.
 */
@Composable
fun Tabs(
    labels: List<String>,
    chosen: Int,
    modifier: Modifier = Modifier,
    width: Dp? = null,
    even: Boolean = false,
    size: ButtonSize = ButtonSize.Large,
    badge: (Int) -> (@Composable () -> Unit)? = { null },
    onSelect: (Int) -> Unit,
) {
    val slack = slack()
    val fixed = even || width != null
    Row(
        modifier
            .height(reach(size))
            .drawBehind {
                val top = Offset(0f, slack.toPx())
                val body = Size(this.size.width, this.size.height - 2 * slack.toPx())
                drawRoundRect(Ink.PaperSoft, top, body, CornerRadius(12.dp.toPx()))
                drawRoundRect(Ink.Line, top, body, CornerRadius(12.dp.toPx()), style = Stroke(3.dp.toPx()))
            }.padding(horizontal = 6.dp),
    ) {
        labels.forEachIndexed { index, label ->
            val interactions = remember { MutableInteractionSource() }
            val hovered by interactions.collectIsHoveredAsState()
            val open = index == chosen
            Row(
                (
                    if (even) {
                        Modifier.weight(1f)
                    } else if (width == null) {
                        Modifier
                    } else {
                        Modifier.width(width)
                    }
                ).fillMaxHeight()
                    .hoverable(interactions)
                    .clickable(interactions, indication = null) { onSelect(index) }
                    .padding(vertical = slack + 6.dp)
                    .drawBehind {
                        if (open || hovered) drawRoundRect(if (open) Ink.Line else Ink.Paper, cornerRadius = CornerRadius(8.dp.toPx()))
                    }.padding(horizontal = if (fixed) 6.dp else 18.dp),
                Arrangement.spacedBy(9.dp, Alignment.CenterHorizontally),
                Alignment.CenterVertically,
            ) {
                badge(index)?.invoke()
                Say(label, size.text - 1, color = if (open) Ink.Paper else Ink.Line, fit = fixed)
            }
        }
    }
}

/**
 * Une possibilité dans un panneau : ce qu'on fait, ce qu'on y gagne, et parfois une image ([art]). En jaune, celle qu'on
 * désigne : souris et clavier partagent la même sélection.
 */
@Composable
fun Choice(
    label: String,
    note: String,
    chosen: Boolean,
    enabled: Boolean = true,
    art: (@Composable () -> Unit)? = null,
    onHover: () -> Unit,
    onClick: () -> Unit,
) {
    // Choisi au clavier hors de la vue, il y revient : le panneau défile jusqu'à lui.
    val view = remember { BringIntoViewRequester() }
    LaunchedEffect(chosen) { if (chosen) view.bringIntoView() }
    Row(
        Modifier
            .bringIntoViewRequester(view)
            .fillMaxWidth()
            .heightIn(min = (LocalHandheld.current?.button ?: 0f).dp)
            .onPoint(enabled, show = onHover)
            .clickable(interactionSource = null, indication = null, onClick = onClick)
            .drawBehind {
                val radius = CornerRadius(11.dp.toPx())
                val body = Size(size.width, size.height - 4.dp.toPx())
                val alpha = if (enabled) 1f else .35f
                drawRoundRect(Ink.Line.copy(alpha = alpha), Offset(0f, 4.dp.toPx()), body, radius)
                drawRoundRect(if (chosen) Ink.Gold else Color.White, Offset.Zero, body, radius)
                drawRoundRect(Ink.Line.copy(alpha = alpha), Offset.Zero, body, radius, style = Stroke(3.dp.toPx()))
            }.padding(start = 16.dp, end = 16.dp, top = 9.dp, bottom = 13.dp),
        Arrangement.spacedBy(16.dp),
        Alignment.CenterVertically,
    ) {
        art?.invoke()
        Column(Modifier.weight(1f)) {
            Say(label, 20, color = Ink.Line.copy(alpha = if (enabled) 1f else .55f))
            if (note.isNotEmpty()) Say(note, 17, color = Ink.Line.copy(alpha = if (enabled) .75f else .5f))
        }
        if (enabled) {
            Canvas(Modifier.size(8.dp, 14.dp)) {
                val tip = Offset(size.width, size.height / 2)
                for (y in listOf(0f, size.height)) drawLine(Ink.Line.copy(alpha = .6f), Offset(0f, y), tip, 3.dp.toPx(), StrokeCap.Round)
            }
        }
    }
}
