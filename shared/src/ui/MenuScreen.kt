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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import solitaire.app.CARDS
import solitaire.app.GameController
import solitaire.app.MenuItem
import solitaire.app.artwork
import solitaire.app.Screen
import solitaire.app.families.Choice
import solitaire.app.families.InkButton
import solitaire.app.families.LocalBleed
import solitaire.app.families.LocalKeyboard
import solitaire.app.families.Lady
import solitaire.app.families.Mood
import solitaire.app.families.Pane
import solitaire.app.families.Valet
import solitaire.app.onPoint
import solitaire.engine.families.Rival
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.drawscope.clipRect
import solitaire.app.families.FamilyArt
import solitaire.app.families.Ink
import solitaire.app.families.MIN_HEIGHT
import solitaire.app.families.MIN_WIDTH
import solitaire.app.families.Say
import solitaire.app.families.at
import solitaire.app.families.glow
import solitaire.app.families.paper
import solitaire.app.families.picture
import solitaire.app.journey.Cast
import solitaire.app.journey.FrontStage
import solitaire.app.journey.Pen
import solitaire.app.journey.Show
import solitaire.app.journey.Tint
import solitaire.app.journey.stage
import solitaire.app.journey.svg
import kotlin.math.PI

/** Le nom du jeu, écrit une seule fois. */
internal const val GAME_NAME = "Le Roi Soleil"

private const val WIDTH = 190f
private const val HEIGHT = WIDTH * 904 / 664
/** L'éventail des cartes : leur écart. */
private const val SPREAD = 190f
private val ART = listOf("aventure", "table", "classique", "collection", "reglages", "quitter")

/** Où se trouve une carte du menu : son centre, son inclinaison et sa taille. */
private class Pose(val x: Float, val y: Float, val turn: Float = 0f, val scale: Float = 1f, val alpha: Float = 1f)

/** Le menu : le théâtre avant le lever du rideau. Cinq ou six cartes à choisir ; celle qu'on prend montre ce qu'elle propose. */
@Composable
fun MenuScreen(controller: GameController) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val scale = minOf(constraints.maxWidth / MIN_WIDTH, constraints.maxHeight / MIN_HEIGHT)
        val margin = Offset((constraints.maxWidth / scale - MIN_WIDTH) / 2, (constraints.maxHeight / scale - MIN_HEIGHT) / 2)
        // Les rideaux et la rampe débordent de la zone sûre jusqu'aux bords.
        val bleed = LocalBleed.current
        val reach = margin + (bleed / scale).across
        val closed = remember { Show().apply { curtain = 1f } }
        // « Une table » s'ouvre sur ses adversaires : les cartes du menu laissent toute la place.
        val table = controller.screen == Screen.Table || controller.screen == Screen.Rival
        val opened = if (table) Int.MAX_VALUE else CARDS.indexOf(controller.screen)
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
                    FrontStage.draw(it, closed, 1f, reach.x, reach.y, crest = 601f)
                    it.ribbon()
                }
            }
            Box(Modifier.at(margin.x, margin.y).size(MIN_WIDTH.dp, MIN_HEIGHT.dp)) {
                Box(Modifier.at(270f, 134f).width(700.dp), contentAlignment = Alignment.Center) { Say(GAME_NAME, 50, color = Ink.Line) }
                val cards = remember { controller.cards }
                val middle = (cards.size - 1) / 2f
                cards.forEachIndexed { index, item ->
                    val chosen = opened < 0 && controller.menuIndex == index
                    val pose = when {
                        !dealt -> Pose(620f, 1000f)
                        opened == index -> Pose(330f, 440f, -3f, 1.42f)
                        opened >= 0 -> Pose(620f + (index - middle) * 180, 900f, alpha = 0f)
                        chosen -> Pose(620f + (index - middle) * SPREAD, 392f, 0f, 1.14f)
                        else -> Pose(620f + (index - middle) * SPREAD, 408f + (index - middle) * (index - middle) * 6, (index - middle) * 2.4f)
                    }
                    MenuCard(controller, item, index, pose, chosen)
                }
                if (table) Rivals(controller)
                // L'éventail des adversaires n'a pas de ligne « Retour » : un bouton en tient lieu.
                if (controller.screen == Screen.Table) {
                    InkButton("Retour", Modifier.at(24f, 722f - bleed.lift(16 + margin.y, scale)).size(150.dp, 42.dp), "Échap") { controller.back() }
                }
                if (opened < 0 || controller.screen == Screen.Table) controller.menu.getOrNull(controller.menuIndex)?.let { item ->
                    Box(Modifier.at(150f, 598f).width(940.dp), contentAlignment = Alignment.Center) {
                        Say(item.note, 21, Modifier.paper().padding(horizontal = 20.dp, vertical = 9.dp), Ink.Line, TextAlign.Center)
                    }
                } else Options(controller, if (controller.screen == Screen.Rival) (if (controller.tableRival == Rival.Lady) "Contre la Dame" else "Contre le Valet") else cards[opened].label)
                if (LocalKeyboard.current) Box(Modifier.at(150f, 751f).width(940.dp), contentAlignment = Alignment.Center) {
                    Say(if (opened < 0) "Flèches pour choisir, Entrée pour jouer" else "Flèches pour choisir, Entrée pour valider, Échap pour revenir", 18)
                }
            }
        }
    }
}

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
            .onPoint(choosing) { controller.selectMenu(index) }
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

/** Les adversaires d'« Une table » : une carte chacun, avec sa marionnette. Celle qu'on choisit passe à gauche. */
@Composable
private fun Rivals(controller: GameController) {
    val choosing = controller.screen == Screen.Table
    val rivals = controller.rivals
    val middle = (rivals.size - 1) / 2f
    var dealt by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { dealt = true }
    rivals.forEachIndexed { index, item ->
        val rival = Rival.entries[index]
        val chosen = choosing && controller.menuIndex == index
        val pose = when {
            !dealt -> Pose(620f + (index - middle) * 260, 1000f)
            !choosing && controller.tableRival == rival -> Pose(330f, 440f, -3f, 1.42f)
            !choosing -> Pose(620f + (index - middle) * 260, 1000f, alpha = 0f)
            chosen -> Pose(620f + (index - middle) * 250, 392f, 0f, 1.14f)
            else -> Pose(620f + (index - middle) * 250, 408f, (index - middle) * 3f)
        }
        val feel = spring<Float>(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow - index * 35)
        val x by animateFloatAsState(pose.x, feel)
        val y by animateFloatAsState(pose.y, feel)
        val turn by animateFloatAsState(pose.turn, feel)
        val size by animateFloatAsState(pose.scale, feel)
        val alpha by animateFloatAsState(pose.alpha)
        Box(
            Modifier.zIndex(2f).size(WIDTH.dp, HEIGHT.dp)
                .graphicsLayer {
                    translationX = (x - WIDTH / 2) * density
                    translationY = (y - HEIGHT / 2) * density
                    rotationZ = turn
                    scaleX = size
                    scaleY = size
                    this.alpha = alpha
                }
                .onPoint(choosing) { controller.selectMenu(index) }
                .clickable(interactionSource = null, indication = null, enabled = choosing) {
                    controller.selectMenu(index)
                    controller.activateMenu()
                },
        ) { RivalCard(rival, item.label, chosen) }
    }
}

/** Une carte d'adversaire, façon tarot : sa lettre en tête (V, D, puis R), son portrait sur fond de soleil, son nom. */
@Composable
private fun RivalCard(rival: Rival, label: String, chosen: Boolean) {
    val band = if (rival == Rival.Lady) Color(0xFF7A3A6E) else Color(0xFF34508F)
    Canvas(Modifier.fillMaxSize()) {
        val u = this.size.width / WIDTH
        val corner = CornerRadius(12 * u)
        drawRoundRect(Color.Black.copy(alpha = 0.35f), Offset(3 * u, 8 * u), this.size, corner)
        if (chosen) glow(Ink.Gold, 6f)
        drawRoundRect(Color(0xFFF3E6C8), size = this.size, cornerRadius = corner)
        drawRoundRect(band, Offset(10 * u, 10 * u), androidx.compose.ui.geometry.Size(this.size.width - 20 * u, 32 * u), CornerRadius(4 * u))
        val art = Offset(10 * u, 46 * u)
        val artSize = androidx.compose.ui.geometry.Size(this.size.width - 20 * u, 160 * u)
        drawRoundRect(Color(0xFF6B2A3A), art, artSize, CornerRadius(4 * u))
        clipRect(art.x, art.y, art.x + artSize.width, art.y + artSize.height) {
            for (i in 0 until 16) {
                val a = i * PI.toFloat() / 8
                val c = Offset(this.size.width / 2, art.y + 96 * u)
                drawLine(Color(0xFF8A3A48), c, c + Offset(kotlin.math.cos(a), kotlin.math.sin(a)) * 160f * u, 14 * u)
            }
        }
        drawRoundRect(Ink.Line, size = this.size, cornerRadius = corner, style = androidx.compose.ui.graphics.drawscope.Stroke(4 * u))
        drawRoundRect(Ink.Line, art, artSize, CornerRadius(4 * u), style = androidx.compose.ui.graphics.drawscope.Stroke(3 * u))
    }
    Box(Modifier.at(10f, 10f).size((WIDTH - 20).dp, 32.dp), contentAlignment = Alignment.Center) { Say(if (rival == Rival.Lady) "D" else "V", 22, color = Ink.Paper) }
    Box(Modifier.at(10f, 46f).size((WIDTH - 20).dp, 160.dp).clipToBounds()) {
        if (rival == Rival.Lady) Lady(Mood.Sly, 190f, 231f, Modifier.at(-12f, 4f))
        else Valet(Mood.Sly, 214f, 260f, Modifier.at(-22f, 2f))
    }
    Box(Modifier.at(0f, 210f).size(WIDTH.dp, (HEIGHT - 214).dp), contentAlignment = Alignment.Center) { Say(label, 22, color = Ink.Line) }
}

/** Ce que propose la carte choisie. */
@Composable
private fun Options(controller: GameController, title: String) {
    // Les lignes ne portent que leur titre ; la ligne choisie s'explique une seule fois, en bas : le panneau tient
    // autant de lignes qu'il faut sans déborder.
    Pane(
        Modifier.at(540f, 250f).width(490.dp).heightIn(max = (MIN_HEIGHT - 270).dp),
        PaddingValues(28.dp),
        11.dp,
        state = key(title) { rememberScrollState() },
        head = { Say(title, 32, color = Ink.Line) },
        foot = {
            Box(Modifier.fillMaxWidth().height(52.dp), contentAlignment = Alignment.CenterStart) {
                Say(controller.menu.getOrNull(controller.menuIndex)?.note.orEmpty(), 17, color = Ink.Line.copy(alpha = 0.8f))
            }
        },
    ) {
        controller.menu.forEachIndexed { index, item ->
            Choice(item.label, "", chosen = index == controller.menuIndex, onHover = { controller.selectMenu(index) }, onClick = item.action)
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

internal object MenuArt {
    private val images = ART.map { name -> lazy { artwork("/menu/$name.webp") } }

    /** Décode tout d'avance, pendant l'écran de lancement. */
    fun warmUp() = images.forEach { it.value }
    operator fun get(index: Int): ImageBitmap = images[index].value
}
