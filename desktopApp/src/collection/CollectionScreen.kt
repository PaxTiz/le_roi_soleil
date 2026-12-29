package solitaire.app.collection

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.skiaCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isShiftPressed
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.jetbrains.skia.FilterBlurMode
import org.jetbrains.skia.FilterMipmap
import org.jetbrains.skia.FilterMode
import org.jetbrains.skia.Image
import org.jetbrains.skia.MaskFilter
import org.jetbrains.skia.Matrix33
import org.jetbrains.skia.MipmapMode
import org.jetbrains.skia.Paint
import org.jetbrains.skia.RRect
import org.jetbrains.skia.Rect
import solitaire.app.families.FamilyArt
import solitaire.app.families.Ink
import solitaire.app.families.InkButton
import solitaire.app.families.MIN_HEIGHT
import solitaire.app.families.MIN_WIDTH
import solitaire.app.families.Say
import solitaire.app.families.Words
import solitaire.app.families.at
import solitaire.app.families.color
import solitaire.app.families.glow
import solitaire.app.families.panel
import solitaire.app.families.paper
import solitaire.app.families.picture
import solitaire.app.families.symbol
import solitaire.app.journey.FrontStage
import solitaire.app.journey.Show
import solitaire.app.journey.stage
import solitaire.engine.families.Camp
import solitaire.engine.families.Family
import solitaire.engine.families.Member
import kotlin.math.atan2
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.PI

/** Une carte de la grille : sa place et sa taille, dans l'unité de l'écran. */
internal class Slot(val x: Float, val y: Float, val height: Float) {
    val width get() = height * CARD_RATIO
}

private const val CARD_RATIO = 464f / 632f

/** Toutes les cartes : une rangée par famille, sous son nom. */
private const val ALL_HEIGHT = 118f
private const val ALL_GAP = 12f
private const val ALL_TOP = 172f

/** Une famille : ses six cartes en grand, du bébé à l'ancêtre. */
private const val FAMILY_HEIGHT = 250f
private const val FAMILY_GAP = 14f
private const val FAMILY_TOP = 200f

/** Où la carte ouverte a son centre. */
internal val VIEW_CENTER = Offset(410f, 392f)

internal fun slot(who: Member, tab: Int): Slot {
    val column = who.age - 1
    return if (tab == 0) {
        val width = ALL_HEIGHT * CARD_RATIO
        val left = (MIN_WIDTH - COLUMNS * width - (COLUMNS - 1) * ALL_GAP) / 2 + 70
        Slot(left + column * (width + ALL_GAP), ALL_TOP + who.family.ordinal * (ALL_HEIGHT + ALL_GAP), ALL_HEIGHT)
    } else {
        val width = FAMILY_HEIGHT * CARD_RATIO
        val left = (MIN_WIDTH - COLUMNS * width - (COLUMNS - 1) * FAMILY_GAP) / 2
        Slot(left + column * (width + FAMILY_GAP), FAMILY_TOP, FAMILY_HEIGHT)
    }
}

/** La collection : toutes les cartes du jeu, rangées sur le rideau, à ouvrir et à retourner dans tous les sens. */
@Composable
fun CollectionScreen(controller: CollectionController) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val scale = minOf(constraints.maxWidth / MIN_WIDTH, constraints.maxHeight / MIN_HEIGHT)
        val margin = Offset((constraints.maxWidth / scale - MIN_WIDTH) / 2, (constraints.maxHeight / scale - MIN_HEIGHT) / 2)
        val closed = remember { Show().apply { curtain = 1f } }
        CompositionLocalProvider(LocalDensity provides Density(scale, 1f)) {
            Canvas(Modifier.fillMaxSize().graphicsLayer()) {
                stage(margin) { FrontStage.draw(it, closed, 1f, margin.x, margin.y, crest = 601f) }
            }
            Box(Modifier.at(margin.x, margin.y).size(MIN_WIDTH.dp, MIN_HEIGHT.dp)) {
                Box(Modifier.at(370f, 22f).width(500.dp), contentAlignment = Alignment.Center) {
                    Say(CollectionWords.TITLE, 34, Modifier.paper().padding(horizontal = 26.dp, vertical = 6.dp), Ink.Line)
                }
                Tabs(controller)
                if (controller.tab == 0) for (family in Family.entries) {
                    val first = slot(Member(family, 1), 0)
                    Box(Modifier.at(first.x - 196, first.y + first.height / 2 - 22).width(180.dp), contentAlignment = Alignment.CenterEnd) {
                        Say(CollectionWords.family(family), 22, Modifier.paper(family.color.blend()).padding(horizontal = 14.dp, vertical = 5.dp), Ink.Line)
                    }
                }
                for (who in Member.all) key(who) { GridCard(controller, who) }
                Note(controller)
                if (controller.opened == null) Box(Modifier.at(150f, 751f).width(940.dp), contentAlignment = Alignment.Center) {
                    Say(CollectionWords.KEYS, 18)
                }
            }
            controller.opened?.let { Viewer(controller, it, margin) }
        }
    }
}

private fun Color.blend() = Color(red * .35f + .65f * Ink.Paper.red, green * .35f + .65f * Ink.Paper.green, blue * .35f + .65f * Ink.Paper.blue)

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun Tabs(controller: CollectionController) {
    val width = 168f
    val gap = 12f
    val left = (MIN_WIDTH - CollectionController.TABS * width - (CollectionController.TABS - 1) * gap) / 2
    for (index in 0 until CollectionController.TABS) {
        val family = Family.entries.getOrNull(index - 1)
        val chosen = controller.tab == index
        Box(
            Modifier.at(left + index * (width + gap), 96f).size(width.dp, 56.dp)
                .clickable(interactionSource = null, indication = null) { controller.selectTab(index) }
                .drawBehind {
                    val radius = CornerRadius(12.dp.toPx())
                    val body = Size(size.width, size.height - 5.dp.toPx())
                    val sink = if (chosen) 3.dp.toPx() else 0f
                    drawRoundRect(Ink.Line, Offset(0f, 5.dp.toPx()), body, radius)
                    drawRoundRect(if (chosen) Ink.Gold else Ink.Paper, Offset(0f, sink), body, radius)
                    drawRoundRect(Ink.Line, Offset(0f, sink), body, radius, style = Stroke(3.dp.toPx()))
                    if (family != null) {
                        val center = Offset(26.dp.toPx(), sink + body.height / 2)
                        drawCircle(Ink.Line, 17.dp.toPx(), center)
                        drawCircle(family.color, 14.5f.dp.toPx(), center)
                        stage(Offset.Zero) { it.at(center.x / density, center.y / density, 0.42f) { it.symbol(family, Ink.Paper.toArgb()) } }
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            Box(Modifier.padding(start = if (family == null) 0.dp else 34.dp, bottom = if (chosen) 0.dp else 6.dp)) {
                Say(CollectionWords.tab(family), 19, color = Ink.Line)
            }
        }
    }
}

/** Une carte de la grille. Elle glisse d'un onglet à l'autre, et s'efface quand sa famille n'est pas montrée. */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun GridCard(controller: CollectionController, who: Member) {
    val index = controller.shown.indexOf(who)
    val visible = index >= 0
    val target = slot(who, if (visible) controller.tab else 0)
    val feel = spring<Float>(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow)
    val x by animateFloatAsState(target.x, feel)
    val y by animateFloatAsState(target.y, feel)
    val height by animateFloatAsState(target.height, feel)
    val alpha by animateFloatAsState(if (visible) 1f else 0f, tween(220))
    val focused = visible && controller.opened == null && controller.focus == index
    val lift by animateFloatAsState(if (focused) 1.07f else 1f, spring(dampingRatio = 0.6f))
    if (alpha <= 0f) return
    val width = height * CARD_RATIO
    Box(
        Modifier.zIndex(if (focused) 2f else if (visible) 1f else 0f).at(x, y).size(width.dp, height.dp)
            .graphicsLayer {
                scaleX = lift
                scaleY = lift
                this.alpha = alpha
            }
            .onPointerEvent(PointerEventType.Enter) { if (visible && controller.opened == null) controller.hover(index) }
            .clickable(interactionSource = null, indication = null, enabled = visible) { controller.open(who) },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawRoundRect(Color.Black.copy(alpha = 0.35f), Offset(2.dp.toPx(), 6.dp.toPx()), size, CornerRadius(size.width * 0.07f))
            if (focused) glow(Ink.Gold, 5f)
            picture(FamilyArt.face(who))
        }
    }
    if (visible && controller.tab != 0) {
        Column(Modifier.at(target.x, target.y + target.height + 12).width(target.width.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Say(Words.age(who.age).replaceFirstChar(Char::uppercase), 19, color = if (focused) Ink.Gold else Ink.Paper)
        }
    }
}

/** Ce que fait la carte désignée. */
@Composable
private fun Note(controller: CollectionController) {
    val who = controller.focused
    val top = if (controller.tab == 0) 690f else 560f
    Box(Modifier.at(150f, top).width(940.dp), contentAlignment = Alignment.Center) {
        Column(Modifier.paper().padding(horizontal = 22.dp, vertical = 9.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Say(CollectionWords.name(who), 21, color = Ink.Line, align = TextAlign.Center)
            if (controller.tab != 0) Say(Words.skill(who.age).substringAfter(". "), 18, color = Ink.Line.copy(alpha = .8f), align = TextAlign.Center)
        }
    }
}

/** La carte ouverte en grand : on la tourne en la faisant glisser, on la grossit à la molette. */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun Viewer(controller: CollectionController, who: Member, margin: Offset) {
    val scope = rememberCoroutineScope()
    val motion = remember { arrayOfNulls<Job>(1) }
    fun stop() = motion[0]?.cancel()
    fun straighten() {
        stop()
        motion[0] = scope.launch {
            val spin = controller.spin
            val zoom = controller.zoom
            val pan = controller.pan
            animate(0f, 1f, animationSpec = tween(520, easing = FastOutSlowInEasing)) { t, _ ->
                controller.spin = spin.toward(Spin.Straight, t)
                controller.moveTo(zoom + (1 - zoom) * t, pan * (1 - t))
            }
        }
    }
    LaunchedEffect(controller.straighten) { straighten() }
    val appear = remember { Animatable(0f) }
    LaunchedEffect(Unit) { appear.animateTo(1f, tween(200)) }
    val center by rememberUpdatedState(margin + VIEW_CENTER)

    Box(
        Modifier.fillMaxSize().zIndex(10f).graphicsLayer { alpha = appear.value }
            .background(Color(0xEE120A16))
            .onPointerEvent(PointerEventType.Scroll) { event ->
                val change = event.changes.first()
                controller.zoomBy(exp(-change.scrollDelta.y * 0.12f), change.position / density - center)
            }
            .pointerInput(controller) {
                var lastTap = 0L
                awaitEachGesture {
                    val down = awaitFirstDown()
                    stop()
                    var last = down.position
                    var lastTime = down.uptimeMillis
                    var moved = false
                    var velocity = floatArrayOf(0f, 0f, 0f)
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        val point = change.position
                        if (!moved && (point - down.position).getDistance() > 4f) moved = true
                        val delta = (point - last) / density
                        val dt = ((change.uptimeMillis - lastTime) / 1000f).coerceAtLeast(1e-3f)
                        if (moved && delta != Offset.Zero) {
                            val axis = if (event.keyboardModifiers.isShiftPressed) {
                                // À plat : la carte pivote autour de son centre, comme une aiguille.
                                val c = (center + controller.pan) * density
                                val before = atan2(last.y - c.y, last.x - c.x)
                                val after = atan2(point.y - c.y, point.x - c.x)
                                floatArrayOf(0f, 0f, wrap(after - before))
                            } else {
                                // Une boule sous la main : la carte suit le doigt.
                                val k = PI.toFloat() / VIEW_WIDTH
                                floatArrayOf(-delta.y * k, delta.x * k, 0f)
                            }
                            val angle = hypot(hypot(axis[0], axis[1]), axis[2])
                            controller.spin = controller.spin.turned(axis[0], axis[1], axis[2], angle)
                            velocity = FloatArray(3) { velocity[it] * 0.4f + axis[it] / dt * 0.6f }
                            lastTime = change.uptimeMillis
                        }
                        last = point
                        change.consume()
                        if (!change.pressed) break
                    }
                    if (!moved) {
                        val card = (down.position / density - center - controller.pan)
                        val outside = kotlin.math.abs(card.x) > VIEW_WIDTH * controller.zoom / 2 || kotlin.math.abs(card.y) > VIEW_HEIGHT * controller.zoom / 2
                        if (outside) controller.close()
                        else if (down.uptimeMillis - lastTap < 350) controller.straighten().also { lastTap = 0L }
                        else lastTap = down.uptimeMillis
                    } else if (currentEvent.changes.first().uptimeMillis - lastTime < 80) {
                        // Lâchée en mouvement, elle continue de tourner sur son élan.
                        motion[0] = scope.launch {
                            var spin = velocity
                            var before = -1L
                            while (isActive) {
                                val now = androidx.compose.runtime.withFrameNanos { it }
                                if (before > 0) {
                                    val dt = (now - before) / 1e9f
                                    val speed = hypot(hypot(spin[0], spin[1]), spin[2])
                                    if (speed < 0.25f) break
                                    controller.spin = controller.spin.turned(spin[0], spin[1], spin[2], speed * dt)
                                    val decay = exp(-2.6f * dt)
                                    spin = FloatArray(3) { spin[it] * decay }
                                }
                                before = now
                            }
                        }
                    }
                }
            },
    ) {
        Box(Modifier.at(margin.x, margin.y).size(MIN_WIDTH.dp, MIN_HEIGHT.dp)) {
            Details(controller, who)
            Box(Modifier.at(40f, 751f).width(740.dp), contentAlignment = Alignment.Center) {
                Say(CollectionWords.HANDLING, 17, color = Ink.Paper.copy(alpha = .8f))
            }
        }
        Canvas(Modifier.fillMaxSize()) { card(who, center, controller.spin, controller.zoom, controller.pan, appear.value) }
    }
}

private fun wrap(angle: Float): Float = when {
    angle > PI -> angle - 2 * PI.toFloat()
    angle < -PI -> angle + 2 * PI.toFloat()
    else -> angle
}

/** Le panneau à côté de la carte : qui c'est, ce qu'il sait faire. */
@Composable
private fun Details(controller: CollectionController, who: Member) {
    Column(
        Modifier.at(770f, 110f).width(420.dp).clickable(interactionSource = null, indication = null) {}.panel().padding(28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Say(CollectionWords.name(who), 30, color = Ink.Line)
        Say(CollectionWords.camp(who.family), 18, color = Ink.Line.copy(alpha = .7f))
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Say(CollectionWords.SOLITAIRE, 17, color = who.family.color)
            Say(Words.skill(who.age), 18, color = Ink.Line)
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Say(CollectionWords.BATTLE, 17, color = who.family.color)
            Say(Words.fightingSkill(who.age), 18, color = Ink.Line)
        }
        Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            InkButton(CollectionWords.PREVIOUS, Modifier.weight(1f).height(46.dp)) { controller.move(-1, 0) }
            InkButton(CollectionWords.NEXT, Modifier.weight(1f).height(46.dp)) { controller.move(1, 0) }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            InkButton(CollectionWords.STRAIGHTEN, Modifier.weight(1f).height(46.dp), shortcut = "R") { controller.straighten() }
            InkButton(CollectionWords.CLOSE, Modifier.weight(1f).height(46.dp), shortcut = "Échap", primary = true) { controller.close() }
        }
    }
}

/**
 * La carte, en perspective : sa face tant qu'elle regarde le joueur, son dos sinon.
 * Un plan qui tourne puis s'éloigne revient à une homographie, que Skia applique telle quelle.
 */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.card(who: Member, center: Offset, spin: Spin, zoom: Float, pan: Offset, appear: Float) {
    val unit = density
    val height = VIEW_HEIGHT * zoom * (0.9f + 0.1f * appear) * unit
    val width = height * VIEW_WIDTH / VIEW_HEIGHT
    val m = spin.matrix()
    val distance = 3.4f * height
    val front = m[8] > 0
    val perspective = Matrix33(m[0], m[1], 0f, m[3], m[4], 0f, -m[6] / distance, -m[7] / distance, 1f)
    val at = (center + pan) * unit
    drawIntoCanvas {
        val canvas = it.skiaCanvas
        // L'ombre tombe un peu plus bas que la carte, comme posée sous une lampe.
        canvas.save()
        canvas.translate(at.x + 10 * unit, at.y + 24 * unit)
        canvas.concat(perspective)
        canvas.drawRRect(RRect.makeXYWH(-width * .48f, -height * .48f, width * .96f, height * .96f, width * .06f), shadow(unit))
        canvas.restore()
        canvas.save()
        canvas.translate(at.x, at.y)
        canvas.concat(perspective)
        if (!front) canvas.scale(-1f, 1f)
        val image = if (front) CollectionArt.face(who) else CollectionArt.back
        canvas.drawImageRect(image, Rect.makeWH(image.width.toFloat(), image.height.toFloat()), Rect.makeXYWH(-width / 2, -height / 2, width, height), SMOOTH, PAINT, true)
        canvas.restore()
    }
}

private val shadows = HashMap<Float, Paint>()
private fun shadow(unit: Float) = shadows.getOrPut(unit) {
    Paint().apply {
        color = 0x8C000000.toInt()
        isAntiAlias = true
        maskFilter = MaskFilter.makeBlur(FilterBlurMode.NORMAL, 16 * unit)
    }
}
private val PAINT = Paint().apply { isAntiAlias = true }
private val SMOOTH = FilterMipmap(FilterMode.LINEAR, MipmapMode.LINEAR)

/** Les cartes en grand (art/exporter.sh les rend trois fois plus fines que celles de la table). */
object CollectionArt {
    private val cache = java.util.concurrent.ConcurrentHashMap<String, Image>()
    fun face(who: Member) = image("${who.family.ordinal}-${who.age}")
    val back get() = image("dos")
    private fun image(name: String) = cache.computeIfAbsent(name) {
        Image.makeFromEncoded(CollectionArt::class.java.getResourceAsStream("/collection/$name.webp")!!.readBytes())
    }
}

/** Les textes de la collection. */
object CollectionWords {
    const val TITLE = "La collection"
    const val KEYS = "Flèches pour choisir, Entrée pour ouvrir, Tab pour changer d'onglet, Échap pour revenir"
    const val HANDLING = "Glisser : tourner. Maj + glisser : pivoter. Molette : zoomer. Double-clic : remettre droite."
    const val SOLITAIRE = "Au solitaire"
    const val BATTLE = "En bataille"
    const val PREVIOUS = "Précédente"
    const val NEXT = "Suivante"
    const val STRAIGHTEN = "Redresser"
    const val CLOSE = "Fermer"

    fun tab(family: Family?) = family?.let(::family) ?: "Tous"

    fun family(family: Family) = when (family) {
        Family.Pirate -> "Pirates"
        Family.Dino -> "Dinosaures"
        Family.Ghost -> "Fantômes"
        Family.Robot -> "Robots"
    }

    fun camp(family: Family) = "${family(family)} : " + if (family.camp == Camp.Living) "les vivants, cadre clair" else "les pas très vivants, cadre sombre"

    fun name(who: Member) = "${who.age}. " + Words.name(who).replaceFirstChar(Char::uppercase)
}
