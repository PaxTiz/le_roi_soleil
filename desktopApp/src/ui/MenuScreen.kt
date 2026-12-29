package solitaire.app.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.skia.Image
import solitaire.app.CARDS
import solitaire.app.GameController
import solitaire.app.MenuItem
import solitaire.app.Screen
import solitaire.app.families.Choice
import solitaire.app.families.FamilyArt
import solitaire.app.families.Ink
import solitaire.app.families.MIN_HEIGHT
import solitaire.app.families.MIN_WIDTH
import solitaire.app.families.Say
import solitaire.app.families.at
import solitaire.app.families.glow
import solitaire.app.families.panel
import solitaire.app.families.paper
import solitaire.app.families.picture
import solitaire.app.journey.Cast
import solitaire.app.journey.FrontStage
import solitaire.app.journey.Pen
import solitaire.app.journey.Show
import solitaire.app.journey.Tint
import solitaire.app.journey.stage
import solitaire.app.journey.svg

/** Le nom du jeu, écrit une seule fois. */
internal const val GAME_NAME = "La Roi Soleil"

private const val WIDTH = 190f
private const val HEIGHT = WIDTH * 904 / 664
/** L'éventail des cartes : leur écart, et la place du milieu. */
private const val SPREAD = 190f
private const val MIDDLE = 2.5f
private val ART = listOf("aventure", "table", "classique", "collection", "reglages", "quitter")

/** Où se trouve une carte du menu : son centre, son inclinaison et sa taille. */
private class Pose(val x: Float, val y: Float, val turn: Float = 0f, val scale: Float = 1f, val alpha: Float = 1f)

/** Le menu : le théâtre avant le lever du rideau. Six cartes à choisir ; celle qu'on prend montre ce qu'elle propose. */
@Composable
fun MenuScreen(controller: GameController) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val scale = minOf(constraints.maxWidth / MIN_WIDTH, constraints.maxHeight / MIN_HEIGHT)
        val margin = Offset((constraints.maxWidth / scale - MIN_WIDTH) / 2, (constraints.maxHeight / scale - MIN_HEIGHT) / 2)
        val closed = remember { Show().apply { curtain = 1f } }
        val opened = CARDS.indexOf(controller.screen)
        var dealt by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) {
            dealt = true
            withContext(Dispatchers.Default) {
                FamilyArt.warmUp()
                Cast.warmUp()
            }
        }
        CompositionLocalProvider(LocalDensity provides Density(scale, 1f)) {
            Canvas(Modifier.fillMaxSize().graphicsLayer()) {
                stage(margin) {
                    FrontStage.draw(it, closed, 1f, margin.x, margin.y, crest = 601f)
                    it.ribbon()
                }
            }
            Box(Modifier.at(margin.x, margin.y).size(MIN_WIDTH.dp, MIN_HEIGHT.dp)) {
                Box(Modifier.at(270f, 134f).width(700.dp), contentAlignment = Alignment.Center) { Say(GAME_NAME, 50, color = Ink.Line) }
                val cards = remember { controller.cards }
                cards.forEachIndexed { index, item ->
                    val chosen = opened < 0 && controller.menuIndex == index
                    val pose = when {
                        !dealt -> Pose(620f, 1000f)
                        opened == index -> Pose(330f, 440f, -3f, 1.42f)
                        opened >= 0 -> Pose(620f + (index - MIDDLE) * 180, 900f, alpha = 0f)
                        chosen -> Pose(620f + (index - MIDDLE) * SPREAD, 392f, 0f, 1.14f)
                        else -> Pose(620f + (index - MIDDLE) * SPREAD, 408f + (index - MIDDLE) * (index - MIDDLE) * 6, (index - MIDDLE) * 2.4f)
                    }
                    MenuCard(controller, item, index, pose, chosen)
                }
                if (opened < 0) controller.menu.getOrNull(controller.menuIndex)?.let { item ->
                    Box(Modifier.at(150f, 598f).width(940.dp), contentAlignment = Alignment.Center) {
                        Say(item.note, 21, Modifier.paper().padding(horizontal = 20.dp, vertical = 9.dp), Ink.Line, TextAlign.Center)
                    }
                } else Options(controller, cards[opened].label)
                Box(Modifier.at(150f, 751f).width(940.dp), contentAlignment = Alignment.Center) {
                    Say(if (opened < 0) "Flèches pour choisir, Entrée pour jouer" else "Flèches pour choisir, Entrée pour valider, Échap pour revenir", 18)
                }
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun MenuCard(controller: GameController, item: MenuItem, index: Int, pose: Pose, chosen: Boolean) {
    // Les cartes arrivent l'une après l'autre : les dernières sont un peu plus molles.
    val feel = spring<Float>(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow - index * 35)
    val x by animateFloatAsState(pose.x, feel)
    val y by animateFloatAsState(pose.y, feel)
    val turn by animateFloatAsState(pose.turn, feel)
    val size by animateFloatAsState(pose.scale, feel)
    val alpha by animateFloatAsState(pose.alpha)
    val choosing = controller.screen == Screen.Menu
    Box(
        Modifier.zIndex(if (pose.scale > 1f) 1f else 0f).size(WIDTH.dp, HEIGHT.dp)
            .graphicsLayer {
                translationX = (x - WIDTH / 2) * density
                translationY = (y - HEIGHT / 2) * density
                rotationZ = turn
                scaleX = size
                scaleY = size
                this.alpha = alpha
            }
            .onPointerEvent(PointerEventType.Enter) { if (choosing) controller.selectMenu(index) }
            .clickable(interactionSource = null, indication = null, enabled = choosing) {
                controller.selectMenu(index)
                controller.activateMenu()
            },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawRoundRect(Color.Black.copy(alpha = 0.35f), Offset(3.dp.toPx(), 8.dp.toPx()), this.size, CornerRadius(12.dp.toPx()))
            if (chosen) glow(Ink.Gold, 6f)
            picture(MenuArt[index])
        }
        Box(Modifier.at(0f, HEIGHT * 0.812f).size(WIDTH.dp, (HEIGHT * 0.15f).dp), contentAlignment = Alignment.Center) { Say(item.label, 22, color = Ink.Line) }
    }
}

/** Ce que propose la carte choisie. */
@Composable
private fun Options(controller: GameController, title: String) {
    Box(Modifier.at(540f, 250f).size(490.dp, 400.dp), contentAlignment = Alignment.CenterStart) {
        Column(Modifier.width(490.dp).panel().padding(28.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Say(title, 32, color = Ink.Line)
            controller.menu.forEachIndexed { index, item ->
                Choice(item.label, item.note, chosen = index == controller.menuIndex, onHover = { controller.selectMenu(index) }, onClick = item.action)
            }
        }
    }
}

/** Le ruban du titre, tendu devant le soleil. */
internal fun Pen.ribbon() = at(620f, 166f) {
    for (side in listOf(-1f, 1f)) {
        canvas.save()
        canvas.scale(side, 1f)
        shape(svg("M200,-14 H306 L278,17 L306,48 H200Z"), Tint.RED, 5f)
        fill(svg("M212,-14 H236 V48 H212Z"), Tint.RED_DARK)
        shape(svg("M212,37 H236 L212,48Z"), Pen.INK, 3f)
        canvas.restore()
    }
    shape(svg("M-236,-37 Q0,-49 236,-37 V37 Q0,25 -236,37Z"), Tint.CREAM, 5.5f)
    line(svg("M-224,-28 Q0,-39 224,-28 M-224,27 Q0,16 224,27"), 2f, Tint.GOLD)
}

private object MenuArt {
    private val images = ART.map { name -> lazy { Image.makeFromEncoded(MenuArt::class.java.getResourceAsStream("/menu/$name.webp")!!.readBytes()).toComposeImageBitmap() } }
    operator fun get(index: Int): ImageBitmap = images[index].value
}
