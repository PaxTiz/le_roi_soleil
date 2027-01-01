package solitaire.app.kit

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/**
 * Tout ce qui vient par-dessus le jeu : un panneau dont le milieu défile quand il ne tient pas. [head], le titre ou les
 * onglets, et [foot], les boutons, ne bougent jamais. C'est [modifier] qui borne sa hauteur (voir [atMost]). Toucher le
 * panneau ne touche pas ce qu'il cache.
 */
@Composable
internal fun Pane(
    modifier: Modifier,
    padding: PaddingValues = PaddingValues(34.dp),
    spacing: Dp = 16.dp,
    state: ScrollState = rememberScrollState(),
    head: (@Composable ColumnScope.() -> Unit)? = null,
    foot: (@Composable ColumnScope.() -> Unit)? = null,
    body: @Composable ColumnScope.() -> Unit,
) = Scrolling(modifier.pointerInput(Unit) { detectTapGestures {} }.panel().padding(padding), spacing, state, head, foot, body)

/** Le haut d'un panneau : son titre ou ses onglets à gauche et, s'il se referme, la croix à droite. */
@Composable
internal fun PaneHead(
    close: (() -> Unit)? = null,
    title: @Composable () -> Unit,
) = Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
    Box(Modifier.weight(1f)) { title() }
    if (close != null) Cross(onClick = close)
}

/** Le contenu d'un [Pane] sans son papier, pour le poser à côté d'autre chose. */
@Composable
internal fun Scrolling(
    modifier: Modifier,
    spacing: Dp = 16.dp,
    state: ScrollState = rememberScrollState(),
    head: (@Composable ColumnScope.() -> Unit)? = null,
    foot: (@Composable ColumnScope.() -> Unit)? = null,
    body: @Composable ColumnScope.() -> Unit,
) {
    val scope = rememberCoroutineScope()
    val keys = LocalPaneScroll.current
    DisposableEffect(state, keys) {
        val turn: (Int) -> Boolean = { step ->
            (state.maxValue > 0).also { if (it) scope.launch { state.animateScrollBy(step * state.viewportSize * .5f) } }
        }
        keys?.panes?.add(turn)
        onDispose { keys?.panes?.remove(turn) }
    }
    Column(modifier, Arrangement.spacedBy(spacing)) {
        head?.invoke(this)
        Column(
            // Deux unités en haut et en bas : le trait d'un bouton déborde un peu, et le défilement le couperait.
            Modifier
                .weight(1f, fill = false)
                .fillMaxWidth()
                .scrollMarks(state)
                .verticalScroll(state)
                .padding(vertical = 2.dp),
            Arrangement.spacedBy(spacing),
            content = body,
        )
        foot?.invoke(this)
    }
}

/** Au plus cette [share] de la hauteur disponible. */
internal fun Modifier.atMost(share: Float) =
    layout { measurable, constraints ->
        val most = if (constraints.hasBoundedHeight) (constraints.maxHeight * share).toInt() else constraints.maxHeight
        val placeable = measurable.measure(constraints.copy(minHeight = 0, maxHeight = most))
        layout(placeable.width, placeable.height) { placeable.place(0, 0) }
    }

/** Ce qui reste à lire s'efface dans le papier, et un curseur doré, dans la marge, dit où l'on en est. */
private fun Modifier.scrollMarks(state: ScrollState) =
    drawWithContent {
        drawContent()
        val most = state.maxValue.toFloat()
        if (most <= 0f || most == Int.MAX_VALUE.toFloat()) return@drawWithContent
        val fade = 34.dp.toPx()
        val clear = Ink.Paper.copy(alpha = 0f)
        // Franc dès quelques unités : une seule ligne coupée doit déjà s'effacer.
        val ramp = 8.dp.toPx()
        val above = (state.value / ramp).coerceAtMost(1f)
        val below = ((most - state.value) / ramp).coerceAtMost(1f)
        // Un peu plus large que le texte : le bord d'un bouton dépasse.
        val left = -4.dp.toPx()
        val wide = size.width + 8.dp.toPx()
        if (above > 0f) drawRect(Brush.verticalGradient(listOf(Ink.Paper, clear), 0f, fade), Offset(left, 0f), Size(wide, fade), above)
        if (below > 0f) drawRect(Brush.verticalGradient(listOf(clear, Ink.Paper), size.height - fade, size.height), Offset(left, size.height - fade), Size(wide, fade), below)
        val x = size.width + 9.dp.toPx()
        val thick = 5.dp.toPx()
        val round = CornerRadius(thick / 2)
        val length = (size.height * size.height / (size.height + most)).coerceAtLeast(30.dp.toPx())
        drawRoundRect(Ink.Line.copy(alpha = .12f), Offset(x, 0f), Size(thick, size.height), round)
        drawRoundRect(Ink.Gilt, Offset(x, (size.height - length) * state.value / most), Size(thick, length), round)
    }

/** Fait défiler au clavier le panneau du dessus. */
class PaneScroll {
    internal val panes = mutableListOf<(Int) -> Boolean>()

    /** Vers le bas si [step] vaut 1, vers le haut s'il vaut −1. Faux s'il n'y a rien à faire défiler. */
    fun turn(step: Int): Boolean = panes.lastOrNull()?.invoke(step) ?: false
}

val LocalPaneScroll = staticCompositionLocalOf<PaneScroll?> { null }

/** Assombrit le jeu derrière un panneau. Toucher à côté le referme. */
@Composable
internal fun Veil(
    alpha: Float = 0.6f,
    onClick: () -> Unit = {},
    content: @Composable () -> Unit,
) {
    Box(
        Modifier.fillMaxSize().bleeding(Ink.Line.copy(alpha = alpha), LocalBleed.current).clickable(interactionSource = null, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { content() }
}
