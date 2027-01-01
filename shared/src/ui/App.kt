package solitaire.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleStartEffect
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import solitaire.app.CHRONO
import solitaire.app.DEV
import solitaire.app.Dialog
import solitaire.app.DisplayShape
import solitaire.app.GameController
import solitaire.app.Screen
import solitaire.app.board.AnimationLoop
import solitaire.app.board.Backdrop
import solitaire.app.board.BoardLayout
import solitaire.app.board.BoardView
import solitaire.app.board.ClassicTable
import solitaire.app.board.ClassicTable.frame
import solitaire.app.board.ClassicTable.trim
import solitaire.app.chronoAsked
import solitaire.app.collection.CARD_RATIO
import solitaire.app.collection.CollectionScreen
import solitaire.app.displayShape
import solitaire.app.families.FamilyArt
import solitaire.app.families.FamilyScreen
import solitaire.app.families.LocalLively
import solitaire.app.families.LocalRightSide
import solitaire.app.families.LocalSound
import solitaire.app.families.paneling
import solitaire.app.journey.JourneyScreen
import solitaire.app.kit.Bleed
import solitaire.app.kit.Choice
import solitaire.app.kit.Handheld
import solitaire.app.kit.Ink
import solitaire.app.kit.InkButton
import solitaire.app.kit.Legible
import solitaire.app.kit.LocalBleed
import solitaire.app.kit.LocalGrowth
import solitaire.app.kit.LocalHandheld
import solitaire.app.kit.LocalKeyboard
import solitaire.app.kit.LocalMotion
import solitaire.app.kit.LocalPaneScroll
import solitaire.app.kit.Pane
import solitaire.app.kit.PaneHead
import solitaire.app.kit.Say
import solitaire.app.kit.SettingsPane
import solitaire.app.kit.Veil
import solitaire.app.kit.at
import solitaire.app.kit.atMost
import solitaire.app.kit.grown
import solitaire.app.kit.paper
import solitaire.app.settings.Command
import solitaire.app.settings.LocalKeys
import solitaire.app.settings.LocalSettings
import solitaire.app.tourAsked

/**
 * [safe] : ce qui borde la zone sûre de l'écran, et [shape] : ses encoches et ses coins. Un test en donne, pour jouer
 * comme sur un téléphone à encoche.
 */
@Composable
fun App(
    controller: GameController,
    safe: WindowInsets = WindowInsets.safeDrawing,
    shape: DisplayShape = displayShape(),
) {
    val settings = controller.settings
    CompositionLocalProvider(
        LocalSound provides controller.sound,
        LocalSettings provides settings,
        LocalMotion provides settings.motion,
        LocalKeys provides settings.keys,
        LocalKeyboard provides controller.keyboard,
        LocalPaneScroll provides controller.panes,
        LocalGrowth provides settings::grown,
        LocalRightSide provides settings.rightSide,
        LocalLively provides (LocalLively.current && !settings.thrifty),
    ) {
        Soundtrack(controller)
        if (!DEV) return@CompositionLocalProvider Game(controller, safe, shape)
        Box(Modifier.fillMaxSize()) {
            Game(controller, safe, shape)
            DevLayer(controller)
        }
    }
}

/** La musique suit le jeu, et se tait quand il n'est plus à l'écran ou, sur ordinateur, quand une autre fenêtre passe devant. */
@Composable
private fun Soundtrack(controller: GameController) {
    LaunchedEffect(controller) { snapshotFlow { controller.tune }.collect(controller.sound::play) }
    val behind = controller.window != null && controller.settings.quietBehind && !LocalWindowInfo.current.isWindowFocused
    LifecycleStartEffect(controller, behind) {
        if (!behind) controller.sound.wake()
        onStopOrDispose { controller.sound.sleep() }
    }
}

@Composable
private fun Game(
    controller: GameController,
    safe: WindowInsets,
    shape: DisplayShape,
) {
    if (CHRONO && remember { tourAsked }) LaunchedEffect(controller) { tour(controller) }
    if (CHRONO && remember { chronoAsked }) Chrono(controller) { Screens(controller, safe, shape) } else Screens(controller, safe, shape)
}

/** Chaque écran se pose hors des encoches et des coins arrondis (Bleed.of) ; ses décors débordent jusqu'aux bords. */
@Composable
private fun Screens(
    controller: GameController,
    safe: WindowInsets,
    shape: DisplayShape,
) = BoxWithConstraints(Modifier.fillMaxSize()) {
    val density = LocalDensity.current
    val direction = LocalLayoutDirection.current
    val bleed =
        Bleed.of(
            constraints.maxWidth.toFloat(),
            constraints.maxHeight.toFloat(),
            shape,
            density.density,
            safe.getLeft(density, direction).toFloat(),
            safe.getTop(density).toFloat(),
            safe.getRight(density, direction).toFloat(),
            safe.getBottom(density).toFloat(),
        )
    val place =
        with(density) {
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
        val unit =
            minOf(
                width / (ClassicTable.EXTRA_WIDTH + BoardLayout.MIN_WIDTH),
                height / (ClassicTable.EXTRA_HEIGHT + BoardLayout.MIN_HEIGHT),
            ).coerceAtLeast(1)
        val art = IntSize(width / unit, height / unit)
        val wide = art.width * ClassicTable.UNITS
        // Les cartes grandissent par pixels entiers : la scène reste parfois plus petite qu'ailleurs, et ses textes grossissent plus.
        val handheld = Handheld.of(wide, unit / ClassicTable.UNITS, LocalDensity.current.density, most = 1.75f)
        val rail =
            if (handheld == null) {
                ClassicTable.RAIL
            } else {
                (230 * handheld.text / ClassicTable.UNITS).toInt().coerceIn(ClassicTable.RAIL, ClassicTable.RAIL + art.width - ClassicTable.EXTRA_WIDTH - BoardLayout.MIN_WIDTH)
            }
        val right = LocalRightSide.current
        val felt = ClassicTable.felt(art, rail, right)

        // Pas dans un effet : la table doit être prête avant d'être dessinée.
        remember(controller, unit, width, height) { controller.resize(felt.width, felt.height) }

        // En haut de la marge, la place des boutons de fenêtre de macOS.
        val windowButtons = with(LocalDensity.current) { 38.dp.toPx() } / unit * ClassicTable.UNITS
        // Tout se mesure en unités de table, comme chez les familles ; les cartes, elles, restent en pixels d'art.
        CompositionLocalProvider(LocalPixel provides unit, LocalDensity provides Density(unit / ClassicTable.UNITS, 1f)) {
            Canvas(Modifier.fillMaxSize().paneling(LocalBleed.current).graphicsLayer()) { frame(art, rail, right) }
            val feltPlace = Modifier.offset(px(felt.left), px(felt.top)).size(px(felt.width), px(felt.height))
            Backdrop(controller.stage, unit, 0, feltPlace.clip(RoundedCornerShape(ClassicTable.FELT_CORNER.dp)))
            Canvas(Modifier.fillMaxSize().graphicsLayer()) { trim(art, rail, right) }
            AnimationLoop(controller.stage)
            Legible(handheld) { Rail(controller, if (right) (art.width - rail) * ClassicTable.UNITS else 0f, rail * ClassicTable.UNITS, art.height * ClassicTable.UNITS, if (handheld == null) maxOf(26f, windowButtons) else 20f) }
            Box(feltPlace) {
                BoardView(controller, unit, Modifier.fillMaxSize())
                if (controller.noHint) Legible(handheld) { NoHintBanner(Modifier.align(Alignment.BottomCenter)) }
            }
            controller.dialog?.let { Legible(handheld) { DialogLayer(controller, it) } }
        }
    }
}

/** Le mur : la partie en cours, et les commandes. */
@Composable
private fun Rail(
    controller: GameController,
    left: Float,
    width: Float,
    height: Float,
    top: Float,
) {
    val scope = rememberCoroutineScope()
    val idle = !controller.finishing
    val handheld = LocalHandheld.current
    Column(
        Modifier.at(left + 22, top).width((width - 44).dp).height((height - top - if (handheld == null) 24 else 9).dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Say("Le classique", 26, color = Ink.Paper)
        Say(if (controller.drawCount == 1) "Pioche 1 · Tranquille" else "Pioche 3 · Corsé", 15, color = Ink.Gilt)
        Spacer(Modifier.height(10.dp))
        ScoreCard(controller)
        Spacer(Modifier.weight(1f))
        val button = Modifier.fillMaxWidth()
        val finish = @Composable { if (controller.finishPlan != null && idle) InkButton("Finir", button, Command.Finish, primary = true) { scope.launch { controller.finish() } } }
        if (handheld != null) {
            Column(verticalArrangement = Arrangement.spacedBy(handheld.stack.dp)) {
                finish()
                InkButton("Nouvelle partie", button, enabled = idle) { controller.openNewGame() }
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    InkButton("Indice", Modifier.weight(1f), enabled = idle) { controller.hint() }
                    InkButton("Annuler", Modifier.weight(1f), enabled = controller.canUndo && idle) { controller.undo() }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    InkButton("Réglages", Modifier.weight(1f), enabled = idle) { controller.openSettings() }
                    InkButton("Menu", Modifier.weight(1f), enabled = idle) { controller.openMenu() }
                }
            }
            return@Column
        }
        finish()
        InkButton("Indice", button, Command.Hint, enabled = idle) { controller.hint() }
        InkButton("Annuler", button, Command.Undo, enabled = controller.canUndo && idle) { controller.undo() }
        InkButton("Nouvelle", button, Command.NewGame, enabled = idle) { controller.openNewGame() }
        InkButton("Réglages", button, Command.Infos, enabled = idle) { controller.openSettings() }
        InkButton("Menu", button, Command.Back, enabled = idle) { controller.openMenu() }
    }
}

@Composable
private fun ScoreCard(controller: GameController) {
    val stored = controller.state.foundations.sumOf { controller.state[it].size }
    val total =
        controller.state.piles.values
            .sumOf { it.size }
    Column(Modifier.fillMaxWidth().paper().padding(horizontal = 16.dp, vertical = 10.dp)) {
        Say("Score", 16, color = Ink.Line.copy(alpha = 0.7f))
        Say(rollingNumber(controller.state.score).toString(), if (LocalHandheld.current == null) 44 else 34, color = Ink.Line)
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
private fun Stat(
    label: String,
    value: String,
) {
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
private fun DialogLayer(
    controller: GameController,
    dialog: Dialog,
) {
    val victory = dialog == Dialog.Victory
    if (victory) {
        // Laisse d'abord la vedette aux cartes qui rebondissent.
        var ready by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) {
            delay(2200)
            ready = true
        }
        if (!ready) return
    }
    // Un panneau grandit avec son texte.
    val width = (520 * grown()).dp
    if (dialog == Dialog.Settings) {
        return Veil(onClick = controller::closeDialog) {
            // Pendu toujours à la même hauteur : les onglets et la croix ne bougent pas quand on passe de l'un à l'autre.
            Box(Modifier.fillMaxHeight(.84f), contentAlignment = Alignment.TopCenter) { SettingsPane(controller.settings, close = controller::closeDialog) }
        }
    }
    // Laisse voir les cartes rebondir derrière l'écran de victoire.
    Veil(alpha = if (victory) 0.15f else 0.6f, onClick = controller::closeDialog) {
        Pane(
            Modifier.width(width).atMost(.92f),
            PaddingValues(30.dp),
            14.dp,
            head = { if (victory) VictoryHeader(controller) else PaneHead(controller::closeDialog) { Say("Nouvelle partie", 32, color = Ink.Line) } },
            foot =
                if (!victory && !controller.canResume) {
                    null
                } else {
                    {
                        Row(Modifier.padding(top = 8.dp), Arrangement.spacedBy(12.dp)) {
                            InkButton("Même donne", Modifier.weight(1f)) { controller.replayDeal() }
                            if (victory) InkButton("Menu", Modifier.weight(1f)) { controller.openMenu() }
                        }
                    }
                },
        ) {
            // Les mêmes lignes qu'au menu.
            var pointed by remember { mutableIntStateOf(-1) }
            controller.deals.forEachIndexed { index, item ->
                Choice(item.label, item.note, index == pointed, art = { Deck(item.cards) }, onHover = { pointed = index }, onClick = item.action)
            }
        }
    }
}

/** Les cartes qu'on pioche d'un coup, en éventail serré. */
@Composable
internal fun Deck(cards: Int) =
    Canvas(Modifier.size(56.dp, 46.dp)) {
        val width = size.height * CARD_RATIO
        val left = (size.width - width - (cards - 1) * 9.dp.toPx()) / 2
        repeat(cards) { index ->
            translate(left + index * 9.dp.toPx()) {
                drawImage(FamilyArt.back, dstSize = IntSize(width.toInt(), size.height.toInt()), filterQuality = FilterQuality.Medium)
                drawRoundRect(Ink.Line, size = Size(width, size.height), cornerRadius = CornerRadius(3.dp.toPx()), style = Stroke(1.5f.dp.toPx()))
            }
        }
    }

@Composable
private fun VictoryHeader(controller: GameController) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column {
            Say("Victoire !", 36, color = Ink.Line)
            Say(
                if (controller.newRecord) "Nouveau record !" else "En ${controller.state.moves} coups",
                17,
                color = if (controller.newRecord) Ink.Wax else Ink.Line.copy(alpha = 0.7f),
            )
        }
        Say(controller.state.score.toString(), 44, color = Ink.Line, align = TextAlign.End)
    }
}
