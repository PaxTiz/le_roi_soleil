package solitaire.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.platform.Font
import androidx.compose.ui.unit.Dp
import solitaire.app.art.Palette
import kotlin.math.roundToInt

/** Taille à l'écran d'un pixel d'art, en pixels physiques. Toute l'interface se mesure avec [px]. */
val LocalPixel = staticCompositionLocalOf { 1 }

@Composable
fun px(count: Int): Dp = with(LocalDensity.current) { (count * LocalPixel.current).toDp() }

/**
 * Lexend, une police dessinée pour le confort de lecture. Les dessins sont en pixels, les textes jamais :
 * ils doivent se lire sans effort en fin de soirée.
 */
internal val TextFont: FontFamily by lazy {
    val bytes = LocalPixel::class.java.getResourceAsStream("/fonts/Lexend.ttf")!!.readBytes()
    FontFamily(
        Font(
            "Lexend", bytes, FontWeight.SemiBold,
            variationSettings = FontVariation.Settings(FontVariation.weight(FontWeight.SemiBold.weight)),
        ),
    )
}

/** Tailles en pixels d'art, pour suivre celle de la fenêtre. */
enum class TextSize(val units: Int) { Body(12), Menu(15), Title(24), Score(32), Logo(46) }

@Composable
fun Label(text: String, color: Color, modifier: Modifier = Modifier, size: TextSize = TextSize.Body) {
    val fontSize = with(LocalDensity.current) { (size.units * LocalPixel.current).toFloat().toSp() }
    BasicText(
        text, modifier, softWrap = false,
        style = TextStyle(color = color, fontFamily = TextFont, fontWeight = FontWeight.SemiBold, fontSize = fontSize),
    )
}

@Composable
fun PixelIcon(icon: List<String>, color: Color, modifier: Modifier = Modifier) {
    val unit = LocalPixel.current.toFloat()
    Canvas(modifier.size(px(icon[0].length), px(icon.size))) {
        icon.forEachIndexed { y, row ->
            row.forEachIndexed { x, c -> if (c == '#') drawRect(color, Offset(x * unit, y * unit), Size(unit, unit)) }
        }
    }
}

/** Retrait de chaque ligne de pixels dans un angle arrondi, en partant du bord. */
private val corner = intArrayOf(4, 2, 1, 1)

/** Rectangle aux angles arrondis en escalier. Aucun pixel n'est peint deux fois : [fill] peut être translucide. */
private fun DrawScope.pixelRounded(unit: Int, fill: Color, top: Int = 0, bottom: Int = 0) {
    val u = unit.toFloat()
    val y0 = top * u
    val y1 = size.height - bottom * u
    corner.forEachIndexed { row, inset ->
        val line = Size(size.width - 2 * inset * u, u)
        drawRect(fill, Offset(inset * u, y0 + row * u), line)
        drawRect(fill, Offset(inset * u, y1 - (row + 1) * u), line)
    }
    drawRect(fill, Offset(0f, y0 + corner.size * u), Size(size.width, y1 - y0 - 2 * corner.size * u))
}

/** Panneau flottant, avec un filet de lumière sur l'arête supérieure. */
@Composable
fun Modifier.panel(fill: Color = Palette.Panel): Modifier {
    val unit = LocalPixel.current
    return drawBehind {
        pixelRounded(unit, fill)
        drawRect(Palette.Text.copy(alpha = 0.14f), Offset(corner[0] * unit.toFloat(), 0f), Size(size.width - 2f * corner[0] * unit, unit.toFloat()))
    }
}

/** Surface cliquable qui s'éclaire au survol et s'enfonce quand on appuie. */
@Composable
fun Pressable(
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit,
    content: @Composable BoxScope.() -> Unit,
) {
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val hovered by interactions.collectIsHoveredAsState()
    val unit = LocalPixel.current
    val down = pressed && enabled
    val lit = hovered && enabled
    Box(
        modifier
            .hoverable(interactions, enabled)
            .clickable(interactions, indication = null, enabled = enabled, onClick = onClick)
            .drawBehind {
                val sink = if (down) 2 else 0
                if (primary) {
                    pixelRounded(unit, Palette.AccentShade, top = sink)
                    pixelRounded(unit, if (lit) Palette.AccentLight else Palette.Accent, top = sink, bottom = 2 - sink)
                } else {
                    val alpha = if (!enabled) 0.04f else if (lit) 0.20f else 0.10f
                    pixelRounded(unit, Palette.Text.copy(alpha = alpha), top = sink, bottom = 2 - sink)
                }
            },
    ) {
        Box(Modifier.matchParentSize().padding(bottom = px(2)).offset(y = px(if (down) 2 else 0)), content = content)
    }
}

@Composable
fun ArcadeButton(
    label: String,
    modifier: Modifier = Modifier,
    icon: List<String>? = null,
    shortcut: String? = null,
    primary: Boolean = false,
    enabled: Boolean = true,
    size: TextSize = TextSize.Body,
    onClick: () -> Unit,
) {
    val color = (if (primary) Palette.OnAccent else Palette.Text).copy(alpha = if (enabled) 1f else 0.35f)
    Pressable(modifier.height(px(size.units + 12)), primary, enabled, onClick) {
        Row(
            Modifier.fillMaxSize().padding(horizontal = px(8)),
            horizontalArrangement = if (icon == null) Arrangement.Center else Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                PixelIcon(icon, color)
                Spacer(Modifier.size(px(7)))
            }
            Label(label, color, size = size)
            if (shortcut != null) {
                Spacer(Modifier.weight(1f))
                Label(shortcut, color.copy(alpha = color.alpha * 0.6f))
            }
        }
    }
}

/** Avancement de la partie, une case par carte rangée. */
@Composable
fun ProgressBar(progress: Float, modifier: Modifier) {
    val unit = LocalPixel.current.toFloat()
    Canvas(modifier.height(px(4))) {
        drawRect(Palette.Text.copy(alpha = 0.14f))
        drawRect(Palette.Accent, size = Size((size.width * progress / unit).roundToInt() * unit, size.height))
    }
}
