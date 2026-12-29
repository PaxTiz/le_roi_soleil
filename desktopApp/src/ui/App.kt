package solitaire.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import solitaire.app.Dialog
import solitaire.app.GameController
import solitaire.app.Screen
import solitaire.app.art.CARD_H
import solitaire.app.art.CARD_W
import solitaire.app.art.Icons
import solitaire.app.art.Palette
import solitaire.app.art.Sprites
import solitaire.app.board.AnimationLoop
import solitaire.app.board.Backdrop
import solitaire.app.board.BoardLayout
import solitaire.app.board.BoardView
import solitaire.app.collection.CollectionScreen
import solitaire.app.families.FamilyScreen
import solitaire.app.journey.JourneyScreen

const val RAIL_WIDTH = 124

@Composable
fun App(controller: GameController) {
    if (controller.screen == Screen.Families) return FamilyScreen(controller.families)
    if (controller.screen == Screen.Journey) return JourneyScreen(controller.journey)
    if (controller.screen == Screen.Collection) return CollectionScreen(controller.collection)
    if (controller.screen != Screen.Game) return MenuScreen(controller)
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        // Un nombre entier de pixels physiques par pixel d'art : l'image reste toujours nette.
        val unit = minOf(width / (RAIL_WIDTH + BoardLayout.MIN_WIDTH), height / BoardLayout.MIN_HEIGHT).coerceAtLeast(1)

        // Pas dans un effet : la table doit être prête avant d'être dessinée.
        remember(controller, unit, width, height) { controller.resize(width / unit - RAIL_WIDTH, height / unit) }

        CompositionLocalProvider(LocalPixel provides unit) {
            Backdrop(controller.stage, unit, RAIL_WIDTH, Modifier.fillMaxSize())
            AnimationLoop(controller.stage)
            Row(Modifier.fillMaxSize()) {
                Rail(controller, Modifier.width(px(RAIL_WIDTH)).fillMaxHeight())
                Box(Modifier.weight(1f).fillMaxHeight()) {
                    BoardView(controller, unit, Modifier.fillMaxSize())
                    if (controller.noHint) NoHintBanner(Modifier.align(Alignment.BottomCenter))
                }
            }
            controller.dialog?.let { DialogLayer(controller, it) }
        }
    }
}

@Composable
private fun Rail(controller: GameController, modifier: Modifier) {
    val scope = rememberCoroutineScope()
    val idle = !controller.finishing
    Column(
        // En haut, la place des boutons de fenêtre de macOS.
        modifier.padding(start = px(10), end = px(6), top = maxOf(px(12), 38.dp), bottom = px(10)),
        verticalArrangement = Arrangement.spacedBy(px(5)),
    ) {
        ScorePanel(controller)
        Spacer(Modifier.weight(1f))
        if (controller.finishPlan != null && idle) {
            ArcadeButton("Finir", Modifier.fillMaxWidth(), Icons.Finish, "F", primary = true) { scope.launch { controller.finish() } }
        }
        ArcadeButton("Indice", Modifier.fillMaxWidth(), Icons.Hint, "H", enabled = idle) { controller.hint() }
        ArcadeButton("Annuler", Modifier.fillMaxWidth(), Icons.Undo, "Z", enabled = controller.canUndo && idle) { controller.undo() }
        ArcadeButton("Nouvelle", Modifier.fillMaxWidth(), Icons.New, "N", enabled = idle) { controller.openNewGame() }
        ArcadeButton("Menu", Modifier.fillMaxWidth(), Icons.Menu, enabled = idle) { controller.openMenu() }
    }
}

@Composable
private fun ScorePanel(controller: GameController) {
    val stored = controller.state.foundations.sumOf { controller.state[it].size }
    val total = controller.state.piles.values.sumOf { it.size }
    Column(Modifier.fillMaxWidth().panel().padding(horizontal = px(10), vertical = px(6))) {
        Label("Score", Palette.TextSoft)
        Label(rollingNumber(controller.state.score).toString(), Palette.Accent, size = TextSize.Score)
        ProgressBar(stored / total.toFloat(), Modifier.fillMaxWidth())
        Spacer(Modifier.height(px(5)))
        Stat("Rangées", stored.toString())
        Stat("Coups", controller.state.moves.toString())
        Stat("Record", controller.record.toString())
    }
}

@Composable
private fun Stat(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Label(label, Palette.TextSoft)
        Label(value, Palette.Text)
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
    Box(modifier.padding(bottom = px(10)).panel(Palette.PanelSolid).padding(horizontal = px(12), vertical = px(4))) {
        Label("Aucun coup utile", Palette.Text)
    }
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
    Box(
        Modifier.fillMaxSize()
            // Laisse voir les cartes rebondir derrière l'écran de victoire.
            .background(Palette.Scrim.copy(alpha = if (victory) 0.15f else 0.6f))
            .clickable(interactionSource = null, indication = null) { controller.closeDialog() },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier.width(px(232))
                .clickable(interactionSource = null, indication = null) {}
                .panel(Palette.PanelSolid)
                .padding(start = px(14), end = px(14), top = px(8), bottom = px(12)),
            verticalArrangement = Arrangement.spacedBy(px(8)),
        ) {
            if (victory) VictoryHeader(controller) else Label("Nouvelle partie", Palette.Text, size = TextSize.Title)
            Row(horizontalArrangement = Arrangement.spacedBy(px(8))) {
                ModeTile("Pioche 1", "Tranquille", cards = 1, Modifier.weight(1f)) { controller.startNewGame(1) }
                ModeTile("Pioche 3", "Corsé", cards = 3, Modifier.weight(1f)) { controller.startNewGame(3) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(px(8))) {
                if (victory || controller.canResume) ArcadeButton("Même donne", Modifier.weight(1f)) { controller.replayDeal() }
                if (victory) ArcadeButton("Menu", Modifier.weight(1f)) { controller.openMenu() }
                else ArcadeButton("Retour", Modifier.weight(1f)) { controller.closeDialog() }
            }
        }
    }
}

/** Choix d'un mode, illustré par les cartes qu'on y pioche. */
@Composable
private fun ModeTile(title: String, subtitle: String, cards: Int, modifier: Modifier, onClick: () -> Unit) {
    val unit = LocalPixel.current
    Pressable(modifier.height(px(116)), onClick = onClick) {
        Column(Modifier.fillMaxSize().padding(top = px(10)), horizontalAlignment = Alignment.CenterHorizontally) {
            val fan = 9
            Canvas(Modifier.width(px(CARD_W + (cards - 1) * fan)).height(px(CARD_H + 4))) {
                repeat(cards) { i ->
                    drawImage(
                        Sprites.back,
                        dstOffset = IntOffset(i * fan * unit, 0),
                        dstSize = IntSize(CARD_W * unit, CARD_H * unit),
                        filterQuality = FilterQuality.None,
                    )
                }
            }
            Label(title, Palette.Text)
            Label(subtitle, Palette.TextSoft)
        }
    }
}

@Composable
private fun VictoryHeader(controller: GameController) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column {
            Label("Victoire !", Palette.Text, size = TextSize.Title)
            Label(
                if (controller.newRecord) "Nouveau record" else "En ${controller.state.moves} coups",
                if (controller.newRecord) Palette.Accent else Palette.TextSoft,
            )
        }
        Label(controller.state.score.toString(), Palette.Accent, size = TextSize.Score)
    }
}
