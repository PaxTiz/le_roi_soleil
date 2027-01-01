package solitaire.app.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlin.math.PI
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import solitaire.app.CARDS
import solitaire.app.GameController
import solitaire.app.MenuItem
import solitaire.app.Screen
import solitaire.app.artwork
import solitaire.app.families.FamilyArt
import solitaire.app.families.Lady
import solitaire.app.families.MIN_HEIGHT
import solitaire.app.families.MIN_WIDTH
import solitaire.app.families.Mood
import solitaire.app.families.Valet
import solitaire.app.families.glow
import solitaire.app.families.picture
import solitaire.app.journey.Cast
import solitaire.app.journey.FrontStage
import solitaire.app.journey.Pen
import solitaire.app.journey.Show
import solitaire.app.journey.stage
import solitaire.app.kit.BackButton
import solitaire.app.kit.ButtonSize
import solitaire.app.kit.Choice
import solitaire.app.kit.Handheld
import solitaire.app.kit.Ink
import solitaire.app.kit.Legible
import solitaire.app.kit.LocalBleed
import solitaire.app.kit.LocalHandheld
import solitaire.app.kit.LocalKeyboard
import solitaire.app.kit.LocalMotion
import solitaire.app.kit.Pane
import solitaire.app.kit.PaneHead
import solitaire.app.kit.Say
import solitaire.app.kit.SettingsPane
import solitaire.app.kit.at
import solitaire.app.kit.paper
import solitaire.app.onPoint
import solitaire.app.settings.Command
import solitaire.app.settings.LocalKeys
import solitaire.engine.families.Rival

/** Le nom du jeu, pour la fenêtre. Au menu, il est dessiné sur la bannière (`art/identite.py`). */
const val GAME_NAME = "The Shady Court"

private const val WIDTH = 190f
private const val HEIGHT = WIDTH * 904 / 664

/** L'éventail des cartes : leur écart et leur taille. Au téléphone, elles prennent un peu de la place libre. */
private fun spread(handheld: Handheld?) = if (handheld == null) 190f else 210f

private fun size(handheld: Handheld?) = if (handheld == null) 1f else 1.1f

/** La largeur de la bannière du titre. */
private const val BANNER = 625f
private val ART = listOf("aventure", "table", "classique", "collection", "reglages", "quitter")

/** Où se trouve une carte du menu : son centre, son inclinaison et sa taille. */
private class Pose(
    val x: Float,
    val y: Float,
    val turn: Float = 0f,
    val scale: Float = 1f,
    val alpha: Float = 1f,
)

/** Le menu : le théâtre avant le lever du rideau. Cinq ou six cartes à choisir ; celle qu'on prend montre ce qu'elle propose. */
@Composable
fun MenuScreen(controller: GameController) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val scale = minOf(constraints.maxWidth / MIN_WIDTH, constraints.maxHeight / MIN_HEIGHT)
        val margin = Offset((constraints.maxWidth / scale - MIN_WIDTH) / 2, (constraints.maxHeight / scale - MIN_HEIGHT) / 2)
        // Les rideaux et la rampe débordent de la zone sûre jusqu'aux bords.
        val bleed = LocalBleed.current
        val reach = margin + (bleed / scale).across
        val handheld = Handheld.of(MIN_WIDTH + 2 * margin.x, scale, bleed.dp)
        val (spread, grown) = spread(handheld) to size(handheld)
        val lift = bleed.lift(16 + margin.y, scale)
        val closed = remember { Show().apply { curtain = 1f } }
        // « Une table » s'ouvre sur ses adversaires, et les réglages sur leur panneau : les cartes du menu laissent toute la place.
        val table = controller.screen == Screen.Table || controller.screen == Screen.Rival
        val settings = controller.screen == Screen.Settings
        val opened = if (table || settings) Int.MAX_VALUE else CARDS.indexOf(controller.screen)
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
                stage(margin) { FrontStage.draw(it, closed, 1f, reach.x, reach.y, crest = null) }
            }
            // La bannière remonte dans les cintres pour laisser la place aux réglages.
            val raised by animateFloatAsState(if (settings) -320f else 0f, LocalMotion.current.glide(spring(stiffness = Spring.StiffnessMediumLow)))
            Canvas(Modifier.fillMaxSize().graphicsLayer { translationY = raised * density }) { stage(margin) { it.banner() } }
            Box(Modifier.at(margin.x, margin.y).size(MIN_WIDTH.dp, MIN_HEIGHT.dp)) {
                val cards = remember { controller.cards }
                val middle = (cards.size - 1) / 2f
                cards.forEachIndexed { index, item ->
                    val chosen = opened < 0 && controller.menuIndex == index
                    val pose =
                        when {
                            !dealt -> Pose(620f, 1000f)
                            opened == index -> Pose(330f, 440f, -3f, 1.42f)
                            opened >= 0 -> Pose(620f + (index - middle) * 180, 900f, alpha = 0f)
                            chosen -> Pose(620f + (index - middle) * spread, 392f, 0f, 1.14f * grown)
                            else -> Pose(620f + (index - middle) * spread, 408f + (index - middle) * (index - middle) * 6, (index - middle) * 2.4f, grown)
                        }
                    MenuCard(controller, item, index, pose, chosen)
                }
                if (table) Rivals(controller, grown)
                // Au téléphone, au même endroit que sur les autres écrans : contre le bord, et plus haut à toucher.
                if (controller.screen != Screen.Menu) {
                    Legible(handheld) {
                        BackButton(if (handheld == null) Modifier.at(24f, 722f - lift) else Modifier.at(14 - margin.x, 722f - lift - (handheld.button - ButtonSize.Medium.height))) { controller.back() }
                    }
                }
                if (opened < 0 || controller.screen == Screen.Table) {
                    controller.menu.getOrNull(controller.menuIndex)?.let { item ->
                        Box(Modifier.at(70f, 598f).width(1100.dp), contentAlignment = Alignment.Center) {
                            Legible(handheld) { Say(item.note, if (handheld == null) 21 else 18, Modifier.paper().padding(horizontal = 20.dp, vertical = 9.dp), Ink.Line, TextAlign.Center) }
                        }
                    }
                } else if (settings) {
                    Legible(handheld) { Preferences(controller, lift) }
                } else {
                    Legible(handheld) { Options(controller, lift, if (controller.screen == Screen.Rival) (if (controller.tableRival == Rival.Lady) "Contre la Dame" else "Contre le Valet") else cards[opened].label) }
                }
                if (LocalKeyboard.current) {
                    Box(Modifier.at(150f, 751f).width(940.dp), contentAlignment = Alignment.Center) {
                        val keys = LocalKeys.current
                        val (ok, back) = keys.label(Command.Confirm) to keys.label(Command.Back)
                        Say(
                            if (opened < 0) {
                                "${keys.arrows} pour choisir, $ok pour jouer"
                            } else if (controller.screen == Screen.Settings) {
                                "${keys.arrows} pour régler, ${keys.label(Command.NextTab)} pour changer d'onglet, $back pour revenir"
                            } else {
                                "${keys.arrows} pour choisir, $ok pour valider, $back pour revenir"
                            },
                            18,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuCard(
    controller: GameController,
    item: MenuItem,
    index: Int,
    pose: Pose,
    chosen: Boolean,
) {
    // Les cartes arrivent l'une après l'autre : les dernières sont un peu plus molles.
    val feel = LocalMotion.current.glide(spring<Float>(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow - index * 35))
    val x by animateFloatAsState(pose.x, feel)
    val y by animateFloatAsState(pose.y, feel)
    val turn by animateFloatAsState(pose.turn, feel)
    val size by animateFloatAsState(pose.scale, feel)
    val alpha by animateFloatAsState(pose.alpha)
    val choosing = controller.screen == Screen.Menu
    Box(
        Modifier
            .zIndex(if (pose.scale > 1f) 1f else 0f)
            .size(WIDTH.dp, HEIGHT.dp)
            .graphicsLayer {
                translationX = (x - WIDTH / 2) * density
                translationY = (y - HEIGHT / 2) * density
                rotationZ = turn
                scaleX = size
                scaleY = size
                this.alpha = alpha
            }.onPoint(choosing) { controller.selectMenu(index) }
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
private fun Rivals(
    controller: GameController,
    grown: Float,
) {
    val choosing = controller.screen == Screen.Table
    val rivals = controller.rivals
    val middle = (rivals.size - 1) / 2f
    var dealt by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { dealt = true }
    rivals.forEachIndexed { index, item ->
        val rival = Rival.entries[index]
        val chosen = choosing && controller.menuIndex == index
        val pose =
            when {
                !dealt -> Pose(620f + (index - middle) * 260, 1000f)
                !choosing && controller.tableRival == rival -> Pose(330f, 440f, -3f, 1.42f)
                !choosing -> Pose(620f + (index - middle) * 260, 1000f, alpha = 0f)
                chosen -> Pose(620f + (index - middle) * 250 * grown, 392f, 0f, 1.14f * grown)
                else -> Pose(620f + (index - middle) * 250 * grown, 408f, (index - middle) * 3f, grown)
            }
        val feel = LocalMotion.current.glide(spring<Float>(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow - index * 35))
        val x by animateFloatAsState(pose.x, feel)
        val y by animateFloatAsState(pose.y, feel)
        val turn by animateFloatAsState(pose.turn, feel)
        val size by animateFloatAsState(pose.scale, feel)
        val alpha by animateFloatAsState(pose.alpha)
        Box(
            Modifier
                .zIndex(2f)
                .size(WIDTH.dp, HEIGHT.dp)
                .graphicsLayer {
                    translationX = (x - WIDTH / 2) * density
                    translationY = (y - HEIGHT / 2) * density
                    rotationZ = turn
                    scaleX = size
                    scaleY = size
                    this.alpha = alpha
                }.onPoint(choosing) { controller.selectMenu(index) }
                .clickable(interactionSource = null, indication = null, enabled = choosing) {
                    controller.selectMenu(index)
                    controller.activateMenu()
                },
        ) { RivalCard(rival, item.label, chosen) }
    }
}

/** Une carte d'adversaire, façon tarot : sa lettre en tête (V, D, puis R), son portrait sur fond de soleil, son nom. */
@Composable
private fun RivalCard(
    rival: Rival,
    label: String,
    chosen: Boolean,
) {
    val band = if (rival == Rival.Lady) Color(0xFF7A3A6E) else Color(0xFF34508F)
    Canvas(Modifier.fillMaxSize()) {
        val u = this.size.width / WIDTH
        val corner = CornerRadius(12 * u)
        drawRoundRect(Color.Black.copy(alpha = 0.35f), Offset(3 * u, 8 * u), this.size, corner)
        if (chosen) glow(Ink.Gold, 6f)
        drawRoundRect(Color(0xFFF3E6C8), size = this.size, cornerRadius = corner)
        drawRoundRect(
            band,
            Offset(10 * u, 10 * u),
            androidx.compose.ui.geometry
                .Size(this.size.width - 20 * u, 32 * u),
            CornerRadius(4 * u),
        )
        val art = Offset(10 * u, 46 * u)
        val artSize =
            androidx.compose.ui.geometry
                .Size(this.size.width - 20 * u, 160 * u)
        drawRoundRect(Color(0xFF6B2A3A), art, artSize, CornerRadius(4 * u))
        clipRect(art.x, art.y, art.x + artSize.width, art.y + artSize.height) {
            for (i in 0 until 16) {
                val a = i * PI.toFloat() / 8
                val c = Offset(this.size.width / 2, art.y + 96 * u)
                drawLine(Color(0xFF8A3A48), c, c + Offset(kotlin.math.cos(a), kotlin.math.sin(a)) * 160f * u, 14 * u)
            }
        }
        drawRoundRect(
            Ink.Line,
            size = this.size,
            cornerRadius = corner,
            style =
                androidx.compose.ui.graphics.drawscope
                    .Stroke(4 * u),
        )
        drawRoundRect(
            Ink.Line,
            art,
            artSize,
            CornerRadius(4 * u),
            style =
                androidx.compose.ui.graphics.drawscope
                    .Stroke(3 * u),
        )
    }
    Box(Modifier.at(10f, 10f).size((WIDTH - 20).dp, 32.dp), contentAlignment = Alignment.Center) { Say(if (rival == Rival.Lady) "D" else "V", 22, color = Ink.Paper) }
    Box(Modifier.at(10f, 46f).size((WIDTH - 20).dp, 160.dp).clipToBounds()) {
        if (rival == Rival.Lady) {
            Lady(Mood.Sly, 190f, 231f, Modifier.at(-12f, 4f))
        } else {
            Valet(Mood.Sly, 214f, 260f, Modifier.at(-22f, 2f))
        }
    }
    Box(Modifier.at(0f, 210f).size(WIDTH.dp, (HEIGHT - 214).dp), contentAlignment = Alignment.Center) { Say(label, 22, color = Ink.Line) }
}

/** Les réglages, seuls sur le rideau, sous leur titre. Au téléphone, le titre leur laisse sa place. Ils s'arrêtent avant « Retour », ou à côté. */
@Composable
private fun Preferences(
    controller: GameController,
    lift: Float,
) {
    val phone = LocalHandheld.current != null
    if (!phone) Box(Modifier.at(370f, 22f).width(500.dp), contentAlignment = Alignment.Center) { Say("Réglages", 34, Modifier.paper().padding(horizontal = 26.dp, vertical = 6.dp), Ink.Line) }
    val top = if (phone) 34f else 102f
    Box(Modifier.at(0f, top).size(MIN_WIDTH.dp, ((if (phone) 746f else 714f) - top - lift).dp), contentAlignment = Alignment.TopCenter) { SettingsPane(controller.settings) }
}

/** Ce que propose la carte choisie. */
@Composable
private fun Options(
    controller: GameController,
    lift: Float,
    title: String,
) {
    val room = MIN_HEIGHT - 270 - lift
    val width = if (LocalHandheld.current != null) 680 else 490
    Pane(
        Modifier.at(540f, 250f).width(width.dp).heightIn(max = room.dp),
        PaddingValues(30.dp),
        12.dp,
        state = key(title) { rememberScrollState() },
        head = { PaneHead { Say(title, 32, color = Ink.Line) } },
    ) {
        controller.menu.forEachIndexed { index, item ->
            val art: (@Composable () -> Unit)? = if (item.cards > 0) ({ Deck(item.cards) }) else null
            Choice(item.label, item.note, chosen = index == controller.menuIndex, art = art, onHover = { controller.selectMenu(index) }, onClick = item.action)
        }
    }
}

/** La bannière du titre, tendue devant le rideau. */
internal fun Pen.banner() {
    val image = MenuArt.title
    val height = BANNER * image.height / image.width
    picture(image, 620f - BANNER / 2, 150f - height / 2, BANNER, height)
}

internal object MenuArt {
    /** La bannière du titre. */
    val title by lazy { artwork("/menu/titre.webp") }
    private val images = ART.map { name -> lazy { artwork("/menu/$name.webp") } }

    /** Décode tout d'avance, pendant l'écran de lancement. */
    fun warmUp() {
        title
        images.forEach { it.value }
    }

    operator fun get(index: Int): ImageBitmap = images[index].value
}
