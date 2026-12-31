package solitaire.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import solitaire.app.CHRONO
import solitaire.app.DEV
import solitaire.app.Dialog
import solitaire.app.DisplayShape
import solitaire.app.GameController
import solitaire.app.Screen
import solitaire.app.displayShape
import solitaire.app.art.CARD_H
import solitaire.app.art.CARD_W
import solitaire.app.art.Sprites
import solitaire.app.board.AnimationLoop
import solitaire.app.board.Backdrop
import solitaire.app.board.BoardLayout
import solitaire.app.board.BoardView
import solitaire.app.board.ClassicTable
import solitaire.app.board.ClassicTable.frame
import solitaire.app.board.ClassicTable.trim
import solitaire.app.chronoAsked
import solitaire.app.families.LocalPaneScroll
import solitaire.app.families.Pane
import solitaire.app.families.atMost
import solitaire.app.tourAsked
import solitaire.app.collection.CollectionScreen
import solitaire.app.families.Bleed
import solitaire.app.families.FamilyScreen
import solitaire.app.families.Ink
import solitaire.app.families.InkButton
import solitaire.app.families.LocalBleed
import solitaire.app.families.LocalKeyboard
import solitaire.app.families.LocalSound
import solitaire.app.families.LocalSoundSwitch
import solitaire.app.families.Say
import solitaire.app.families.SoundSwitch
import solitaire.app.families.Veil
import solitaire.app.families.paneling
import solitaire.app.families.at
import solitaire.app.families.paper
import solitaire.app.journey.JourneyScreen

/**
 * [safe] : ce qui borde la zone sûre de l'écran, et [shape] : ses encoches et ses coins. Un test en donne, pour jouer
 * comme sur un téléphone à encoche.
 */
@Composable
fun App(controller: GameController, safe: WindowInsets = WindowInsets.safeDrawing, shape: DisplayShape = displayShape()) {
    val sound = remember(controller) { SoundSwitch({ controller.soundOn }, controller::toggleSound) }
    CompositionLocalProvider(LocalSound provides controller.sound, LocalSoundSwitch provides sound, LocalKeyboard provides controller.keyboard, LocalPaneScroll provides controller.panes) {
        if (!DEV) return@CompositionLocalProvider Game(controller, safe, shape)
        Box(Modifier.fillMaxSize()) {
            Game(controller, safe, shape)
            DevLayer(controller)
        }
    }
}

@Composable
private fun Game(controller: GameController, safe: WindowInsets, shape: DisplayShape) {
    if (CHRONO && remember { tourAsked }) LaunchedEffect(controller) { tour(controller) }
    if (CHRONO && remember { chronoAsked }) Chrono(controller) { Screens(controller, safe, shape) } else Screens(controller, safe, shape)
}

/** Chaque écran se pose hors des encoches et des coins arrondis (Bleed.of) ; ses décors débordent jusqu'aux bords. */
@Composable
private fun Screens(controller: GameController, safe: WindowInsets, shape: DisplayShape) = BoxWithConstraints(Modifier.fillMaxSize()) {
    val density = LocalDensity.current
    val direction = LocalLayoutDirection.current
    val bleed = Bleed.of(
        constraints.maxWidth.toFloat(), constraints.maxHeight.toFloat(), shape, density.density,
        safe.getLeft(density, direction).toFloat(), safe.getTop(density).toFloat(),
        safe.getRight(density, direction).toFloat(), safe.getBottom(density).toFloat(),
    )
    val place = with(density) {
        Modifier.fillMaxSize().padding(start = bleed.left.toDp(), top = bleed.top.toDp(), end = bleed.right.toDp(), bottom = bleed.bottom.toDp())
    }
    Box(place) {
        CompositionLocalProvider(LocalBleed provides bleed) { CurrentScreen(controller) }
    }
}

@Composable
private fun CurrentScreen(controller: GameController) {
    if (controller.screen == Screen.Intro) return IntroScreen(controller)
    if (controller.screen == Screen.Families) return FamilyScreen(controller.families)
    if (controller.screen == Screen.Journey) return JourneyScreen(controller.journey)
    if (controller.screen == Screen.Collection) return CollectionScreen(controller.collection)
    if (controller.screen != Screen.Game) return MenuScreen(controller)
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val width = constraints.maxWidth
        // Au-dessus de la barre d'accueil : sous elle, le mur seul. Les cartes y descendraient, et la scène ne s'agrandit
        // que par pixels entiers.
        val height = constraints.maxHeight - LocalBleed.current.floor.toInt()
        // Un nombre entier de pixels physiques par pixel d'art : les cartes restent toujours nettes.
        val unit = minOf(
            width / (ClassicTable.EXTRA_WIDTH + BoardLayout.MIN_WIDTH),
            height / (ClassicTable.EXTRA_HEIGHT + BoardLayout.MIN_HEIGHT),
        ).coerceAtLeast(1)
        val art = IntSize(width / unit, height / unit)
        val felt = ClassicTable.felt(art)

        // Pas dans un effet : la table doit être prête avant d'être dessinée.
        remember(controller, unit, width, height) { controller.resize(felt.width, felt.height) }

        // En haut de la marge, la place des boutons de fenêtre de macOS.
        val windowButtons = with(LocalDensity.current) { 38.dp.toPx() } / unit * ClassicTable.UNITS
        // Tout se mesure en unités de table, comme chez les familles ; les cartes, elles, restent en pixels d'art.
        CompositionLocalProvider(LocalPixel provides unit, LocalDensity provides Density(unit / ClassicTable.UNITS, 1f)) {
            Canvas(Modifier.fillMaxSize().paneling(LocalBleed.current).graphicsLayer()) { frame(art) }
            val feltPlace = Modifier.offset(px(felt.left), px(felt.top)).size(px(felt.width), px(felt.height))
            Backdrop(controller.stage, unit, 0, feltPlace.clip(RoundedCornerShape(ClassicTable.FELT_CORNER.dp)))
            Canvas(Modifier.fillMaxSize().graphicsLayer()) { trim(art) }
            AnimationLoop(controller.stage)
            Rail(controller, art.height * ClassicTable.UNITS, maxOf(26f, windowButtons))
            Box(feltPlace) {
                BoardView(controller, unit, Modifier.fillMaxSize())
                if (controller.noHint) NoHintBanner(Modifier.align(Alignment.BottomCenter))
            }
            controller.dialog?.let { DialogLayer(controller, it) }
        }
    }
}

/** Le mur, à gauche : la partie en cours, et les commandes. */
@Composable
private fun Rail(controller: GameController, height: Float, top: Float) {
    val scope = rememberCoroutineScope()
    val idle = !controller.finishing
    Column(
        Modifier.at(22f, top).width(206.dp).height((height - top - 24).dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Say("Le classique", 26, color = Ink.Paper)
        Say(if (controller.drawCount == 1) "Pioche 1 · Tranquille" else "Pioche 3 · Corsé", 15, color = Ink.Gilt)
        Spacer(Modifier.height(10.dp))
        ScoreCard(controller)
        Spacer(Modifier.weight(1f))
        val button = Modifier.fillMaxWidth().height(41.dp)
        if (controller.finishPlan != null && idle) {
            InkButton("Finir", button, "F", primary = true) { scope.launch { controller.finish() } }
        }
        InkButton("Indice", button, "H", enabled = idle) { controller.hint() }
        InkButton("Annuler", button, "Z", enabled = controller.canUndo && idle) { controller.undo() }
        InkButton("Nouvelle", button, "N", enabled = idle) { controller.openNewGame() }
        InkButton("Menu", button, "Échap", enabled = idle) { controller.openMenu() }
    }
}

@Composable
private fun ScoreCard(controller: GameController) {
    val stored = controller.state.foundations.sumOf { controller.state[it].size }
    val total = controller.state.piles.values.sumOf { it.size }
    Column(Modifier.fillMaxWidth().paper().padding(horizontal = 16.dp, vertical = 10.dp)) {
        Say("Score", 16, color = Ink.Line.copy(alpha = 0.7f))
        Say(rollingNumber(controller.state.score).toString(), 44, color = Ink.Line)
        Gauge(stored / total.toFloat())
        Spacer(Modifier.height(8.dp))
        Stat("Rangées", "$stored / $total")
        Stat("Coups", controller.state.moves.toString())
        Stat("Record", controller.record.toString())
    }
}

/** Avancement de la partie : se remplit d'or à chaque carte rangée. */
@Composable
private fun Gauge(progress: Float) {
    Canvas(Modifier.fillMaxWidth().height(14.dp)) {
        val radius = CornerRadius(size.height / 2)
        drawRoundRect(Ink.PaperSoft, cornerRadius = radius)
        if (progress > 0f) drawRoundRect(Ink.Gold, size = Size(size.height + (size.width - size.height) * progress, size.height), cornerRadius = radius)
        drawRoundRect(Ink.Line, cornerRadius = radius, style = Stroke(2.5f.dp.toPx()))
    }
}

@Composable
private fun Stat(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Say(label, 17, color = Ink.Line.copy(alpha = 0.7f))
        Say(value, 17, color = Ink.Line)
    }
}

/** Fait défiler les chiffres jusqu'à [target], comme un compteur de borne. */
@Composable
private fun rollingNumber(target: Int): Int {
    var shown by remember { mutableIntStateOf(target) }
    LaunchedEffect(target) {
        while (shown != target) {
            val gap = target - shown
            shown += if (gap > 0) (gap / 8).coerceAtLeast(1) else (gap / 8).coerceAtMost(-1)
            delay(25)
        }
    }
    return shown
}

@Composable
private fun NoHintBanner(modifier: Modifier) {
    Say("Aucun coup utile", 17, modifier.padding(bottom = 14.dp).paper().padding(horizontal = 16.dp, vertical = 6.dp), Ink.Line)
}

@Composable
private fun DialogLayer(controller: GameController, dialog: Dialog) {
    val victory = dialog == Dialog.Victory
    if (victory) {
        // Laisse d'abord la vedette aux cartes qui rebondissent.
        var ready by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { delay(2200); ready = true }
        if (!ready) return
    }
    // Laisse voir les cartes rebondir derrière l'écran de victoire.
    Veil(alpha = if (victory) 0.15f else 0.6f, onClick = controller::closeDialog) {
        Pane(
            Modifier.width(520.dp).atMost(.92f),
            PaddingValues(30.dp),
            14.dp,
            head = { if (victory) VictoryHeader(controller) else Say("Nouvelle partie", 32, color = Ink.Line) },
            foot = {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    val button = Modifier.weight(1f).height(46.dp)
                    if (victory || controller.canResume) InkButton("Même donne", button) { controller.replayDeal() }
                    if (victory) InkButton("Menu", button) { controller.openMenu() }
                    else InkButton("Retour", button, "Échap") { controller.closeDialog() }
                }
            },
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ModeTile("Pioche 1", "Tranquille", cards = 1, Modifier.weight(1f)) { controller.startNewGame(1) }
                ModeTile("Pioche 3", "Corsé", cards = 3, Modifier.weight(1f)) { controller.startNewGame(3) }
            }
        }
    }
}

/** Choix d'un mode, illustré par les cartes qu'on y pioche. */
@Composable
private fun ModeTile(title: String, subtitle: String, cards: Int, modifier: Modifier, onClick: () -> Unit) {
    val interactions = remember { MutableInteractionSource() }
    val hovered by interactions.collectIsHoveredAsState()
    val pressed by interactions.collectIsPressedAsState()
    val sink = if (pressed) 3f else 0f
    val unit = LocalPixel.current
    Column(
        modifier.hoverable(interactions).clickable(interactions, indication = null, onClick = onClick)
            .drawBehind {
                val radius = CornerRadius(11.dp.toPx())
                val body = Size(size.width, size.height - 4.dp.toPx())
                drawRoundRect(Ink.Line, Offset(0f, 4.dp.toPx()), body, radius)
                drawRoundRect(if (hovered) Ink.Gold else Color.White, Offset(0f, sink.dp.toPx()), body, radius)
                drawRoundRect(Ink.Line, Offset(0f, sink.dp.toPx()), body, radius, style = Stroke(3.dp.toPx()))
            }
            .padding(top = 16.dp, bottom = 16.dp).offset(y = sink.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val fan = 9
        Canvas(Modifier.size(px(CARD_W + (cards - 1) * fan), px(CARD_H))) {
            repeat(cards) { i ->
                drawImage(
                    Sprites.back,
                    dstOffset = IntOffset(i * fan * unit, 0),
                    dstSize = IntSize(CARD_W * unit, CARD_H * unit),
                    filterQuality = FilterQuality.None,
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Say(title, 20, color = Ink.Line)
        Say(subtitle, 17, color = Ink.Line.copy(alpha = 0.7f))
    }
}

@Composable
private fun VictoryHeader(controller: GameController) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column {
            Say("Victoire !", 36, color = Ink.Line)
            Say(
                if (controller.newRecord) "Nouveau record !" else "En ${controller.state.moves} coups",
                17, color = if (controller.newRecord) Ink.Wax else Ink.Line.copy(alpha = 0.7f),
            )
        }
        Say(controller.state.score.toString(), 44, color = Ink.Line, align = TextAlign.End)
    }
}
