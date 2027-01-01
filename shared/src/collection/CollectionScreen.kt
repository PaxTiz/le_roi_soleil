package solitaire.app.collection

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateRotation
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isShiftPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.exp
import kotlin.math.hypot
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import solitaire.app.Memo
import solitaire.app.artwork
import solitaire.app.blurred
import solitaire.app.drawArtwork
import solitaire.app.families.Fact
import solitaire.app.families.FamilyArt
import solitaire.app.families.MIN_HEIGHT
import solitaire.app.families.MIN_WIDTH
import solitaire.app.families.Words
import solitaire.app.families.color
import solitaire.app.families.glow
import solitaire.app.families.picture
import solitaire.app.families.symbol
import solitaire.app.journey.FrontStage
import solitaire.app.journey.Show
import solitaire.app.journey.stage
import solitaire.app.kit.BackButton
import solitaire.app.kit.ButtonSize
import solitaire.app.kit.Handheld
import solitaire.app.kit.Ink
import solitaire.app.kit.InkButton
import solitaire.app.kit.Legible
import solitaire.app.kit.LocalBleed
import solitaire.app.kit.LocalKeyboard
import solitaire.app.kit.LocalMotion
import solitaire.app.kit.Pane
import solitaire.app.kit.PaneHead
import solitaire.app.kit.Say
import solitaire.app.kit.Tabs
import solitaire.app.kit.at
import solitaire.app.kit.atMost
import solitaire.app.kit.overWindow
import solitaire.app.kit.paper
import solitaire.app.onPoint
import solitaire.app.onPointer
import solitaire.app.settings.Command
import solitaire.app.settings.LocalKeys
import solitaire.engine.families.Family
import solitaire.engine.families.Member

/** Une carte de la grille : sa place et sa taille, dans l'unité de l'écran. */
internal class Slot(
    val x: Float,
    val y: Float,
    val height: Float,
) {
    val width get() = height * CARD_RATIO
}

internal const val CARD_RATIO = 464f / 632f

/** Le voile derrière une carte ouverte. */
private val VEIL = Color(0xEE120A16)

/** La largeur d'un onglet : les cinq ont la même. */
internal const val TAB_WIDTH = 172
private const val PHONE_TAB_WIDTH = 232

/** Toutes les cartes : une rangée par famille, sous son nom. */
private const val ALL_HEIGHT = 118f
private const val ALL_GAP = 12f
private const val ALL_TOP = 172f

/** Une famille : ses six cartes en grand, du bébé à l'ancêtre. */
private const val FAMILY_HEIGHT = 250f
private const val FAMILY_GAP = 14f
private const val FAMILY_TOP = 200f

/** Sur téléphone, les cartes doublent : on fait défiler les familles, et une famille seule tient encore d'un coup d'œil. */
private const val PHONE_ALL_HEIGHT = 240f
private const val PHONE_ALL_GAP = 16f
private const val PHONE_ALL_TOP = 100f
private const val PHONE_FAMILY_HEIGHT = 285f
private const val PHONE_FAMILY_TOP = 180f

/** Où la carte ouverte a son centre. */
internal val VIEW_CENTER = Offset(410f, 392f)

internal fun slot(
    who: Member,
    tab: Int,
    phone: Boolean = false,
): Slot {
    val column = who.age - 1
    return if (phone) {
        val height = if (tab == 0) PHONE_ALL_HEIGHT else PHONE_FAMILY_HEIGHT
        val step = height * CARD_RATIO + 13
        // À gauche des rangées, la place du nom de leur famille.
        val left = (MIN_WIDTH - COLUMNS * step + 13) / 2 + if (tab == 0) 90 else 0
        Slot(left + column * step, if (tab == 0) PHONE_ALL_TOP + who.family.ordinal * (PHONE_ALL_HEIGHT + PHONE_ALL_GAP) else PHONE_FAMILY_TOP, height)
    } else if (tab == 0) {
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
        val bleed = LocalBleed.current
        val reach = margin + (bleed / scale).across
        val closed = remember { Show().apply { curtain = 1f } }
        CompositionLocalProvider(LocalDensity provides Density(scale, 1f)) {
            Canvas(Modifier.fillMaxSize().graphicsLayer()) {
                stage(margin) { FrontStage.draw(it, closed, 1f, reach.x, reach.y, crest = 601f) }
            }
            val lift = bleed.lift(16 + margin.y, scale)
            val handheld = Handheld.of(MIN_WIDTH + 2 * margin.x, scale, bleed.dp)
            if (handheld != null) {
                Legible(handheld) { PhoneCollection(controller, handheld, margin, lift, bleed.bottom / scale) }
            } else {
                Box(Modifier.at(margin.x, margin.y).size(MIN_WIDTH.dp, MIN_HEIGHT.dp)) {
                    Box(Modifier.at(370f, 22f).width(500.dp), contentAlignment = Alignment.Center) {
                        Say(CollectionWords.TITLE, 34, Modifier.paper().padding(horizontal = 26.dp, vertical = 6.dp), Ink.Line)
                    }
                    Families(controller)
                    Grid(controller, phone = false)
                    Note(controller, if (controller.tab == 0) 690f else 560f)
                    if (controller.opened == null) {
                        if (LocalKeyboard.current) Box(Modifier.at(150f, 751f).width(940.dp), contentAlignment = Alignment.Center) { Say(CollectionWords.help(LocalKeys.current), 18) }
                        BackButton(Modifier.at(24f, 722f - lift)) { controller.back() }
                    }
                }
            }
            controller.opened?.let { who -> Viewer(controller, who, margin, handheld) { Details(controller, who, margin, handheld) } }
        }
    }
}

/**
 * La collection sur téléphone : ses cartes défilent derrière les onglets, jusqu'aux bords de l'écran. Le titre laisse sa
 * place aux cartes. [bottom] : ce que la fenêtre a de plus sous la zone sûre.
 */
@Composable
private fun PhoneCollection(
    controller: CollectionController,
    handheld: Handheld,
    margin: Offset,
    lift: Float,
    bottom: Float,
) {
    val all = controller.tab == 0
    val state = rememberScrollState()
    val scrolled by remember { derivedStateOf { state.value > 0 } }
    val view = MIN_HEIGHT + 2 * margin.y + bottom
    val whole = PHONE_ALL_TOP + Family.entries.size * (PHONE_ALL_HEIGHT + PHONE_ALL_GAP) + lift + 14 + bottom
    val unit = LocalDensity.current.density
    // La carte désignée revient à l'écran : au clavier, ou quand on referme une autre carte que celle qu'on avait ouverte.
    LaunchedEffect(all, controller.focus) {
        val card = slot(controller.focused, controller.tab, phone = true)
        val top = if (all) card.y - PHONE_ALL_TOP else 0f
        val low = (card.y + card.height + 40 + lift + bottom - view).coerceAtMost(top)
        val to = state.value.toFloat().coerceIn((low * unit).coerceAtLeast(0f), top * unit)
        if (to.toInt() != state.value) state.animateScrollTo(to.toInt())
    }
    Box(
        Modifier
            .wrapContentHeight(Alignment.Top, unbounded = true)
            .fillMaxWidth()
            .height(view.dp)
            .verticalScroll(state),
    ) {
        // En quittant « Toutes », la hauteur reste le temps de remonter : les cartes glissent sans sauter.
        Box(Modifier.fillMaxWidth().height((if (all || scrolled) whole else view).dp)) {
            Box(Modifier.at(margin.x, 0f).width(MIN_WIDTH.dp)) { Grid(controller, phone = true) }
        }
    }
    Box(Modifier.at(margin.x, 0f).width(MIN_WIDTH.dp)) {
        Families(controller, PHONE_TAB_WIDTH, 4f)
        // Toutes ensemble, les cartes prennent l'écran : l'aide n'y vient que le temps d'un doigt posé.
        if (controller.opened == null && (!all || controller.pointing)) Note(controller, if (all) 690f - lift else 550f)
    }
    if (controller.opened == null) BackButton(Modifier.at(14f, 722f + 2 * margin.y - lift - (handheld.button - ButtonSize.Medium.height))) { controller.back() }
}

/** Les cartes de l'onglet ouvert et, quand elles y sont toutes, le nom de chaque famille devant sa rangée. */
@Composable
private fun Grid(
    controller: CollectionController,
    phone: Boolean,
) {
    if (controller.tab == 0) {
        for (family in Family.entries) {
            val first = slot(Member(family, 1), 0, phone)
            // Sur téléphone, en haut de la rangée : au milieu, « Retour » cacherait le troisième dès l'ouverture.
            Box(Modifier.at(first.x - 216, first.y + if (phone) 8f else first.height / 2 - 22).width(200.dp), contentAlignment = Alignment.CenterEnd) {
                Say(CollectionWords.family(family), if (phone) 18 else 22, Modifier.paper(family.color.blend()).padding(horizontal = if (phone) 10.dp else 14.dp, vertical = 5.dp), Ink.Line, fit = true)
            }
        }
    }
    for (who in Member.all) key(who) { GridCard(controller, who, phone) }
}

private fun Color.blend() = Color(red * .35f + .65f * Ink.Paper.red, green * .35f + .65f * Ink.Paper.green, blue * .35f + .65f * Ink.Paper.blue)

/** Les familles, en onglets, chacune avec son symbole. */
@Composable
private fun Families(
    controller: CollectionController,
    width: Int = TAB_WIDTH,
    y: Float = 98f,
) {
    val families = listOf(null) + Family.entries
    Tabs(
        families.map(CollectionWords::tab),
        controller.tab,
        Modifier.at((MIN_WIDTH - families.size * width - 12) / 2, y),
        width.dp,
        badge = { index ->
            families[index]?.let { family ->
                {
                    Canvas(Modifier.size(32.dp)) {
                        drawCircle(Ink.Line)
                        drawCircle(family.color, 13.5f.dp.toPx())
                        stage(Offset.Zero) { it.at(16f, 16f, .4f) { it.symbol(family, Ink.Paper.toArgb()) } }
                    }
                }
            }
        },
        onSelect = controller::selectTab,
    )
}

/** Une carte de la grille. Elle glisse d'un onglet à l'autre, et s'efface quand sa famille n'est pas montrée. */
@Composable
private fun GridCard(
    controller: CollectionController,
    who: Member,
    phone: Boolean,
) {
    val index = controller.shown.indexOf(who)
    val visible = index >= 0
    val target = slot(who, if (visible) controller.tab else 0, phone)
    val feel = LocalMotion.current.glide(spring<Float>(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow))
    val x by animateFloatAsState(target.x, feel)
    val y by animateFloatAsState(target.y, feel)
    val height by animateFloatAsState(target.height, feel)
    val alpha by animateFloatAsState(if (visible) 1f else 0f, tween(220))
    val focused = visible && controller.opened == null && controller.focus == index && (!phone || controller.tab != 0 || controller.pointing)
    val lift by animateFloatAsState(if (focused) 1.07f else 1f, spring(dampingRatio = 0.6f))
    if (alpha <= 0f) return
    val width = height * CARD_RATIO
    Box(
        Modifier
            .zIndex(
                if (focused) {
                    2f
                } else if (visible) {
                    1f
                } else {
                    0f
                },
            ).at(x, y)
            .size(width.dp, height.dp)
            .graphicsLayer {
                scaleX = lift
                scaleY = lift
                this.alpha = alpha
            }.onPoint(visible && controller.opened == null, leave = controller::unhover) { controller.hover(index) }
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
private fun Note(
    controller: CollectionController,
    top: Float,
) {
    val who = controller.focused
    Box(Modifier.at(150f, top).width(940.dp), contentAlignment = Alignment.Center) {
        Column(Modifier.paper().padding(horizontal = 22.dp, vertical = 9.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Say("${CollectionWords.title(who)} · ${CollectionWords.name(who)}", 21, color = Ink.Line, align = TextAlign.Center)
            if (controller.tab != 0) Say(Words.skill(who.age).substringAfter(". "), 18, color = Ink.Line.copy(alpha = .8f), align = TextAlign.Center)
        }
    }
}

/** La carte ouverte en grand : on la tourne en la faisant glisser, on la grossit à la molette ou en écartant deux doigts. [details] : ce qu'on en dit, à côté. */
@Composable
internal fun Viewer(
    controller: CollectionController,
    who: Member,
    margin: Offset,
    handheld: Handheld?,
    details: @Composable () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val motion = remember { arrayOfNulls<Job>(1) }

    fun stop() = motion[0]?.cancel()

    fun straighten() {
        stop()
        motion[0] =
            scope.launch {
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
    val density = LocalDensity.current.density
    val bleed = LocalBleed.current

    Box(
        // Le voile va jusqu'aux bords de la fenêtre : posé avant la couche, qui ne dessine que dans ses limites.
        Modifier
            .fillMaxSize()
            .zIndex(10f)
            .drawBehind { overWindow(bleed) { drawRect(VEIL, size = it, alpha = appear.value) } }
            .graphicsLayer { alpha = appear.value }
            .onPointer(PointerEventType.Scroll) { event ->
                val change = event.changes.first()
                // Au-dessus du panneau qui défile, la molette ne grossit pas la carte.
                if (!change.isConsumed) controller.zoomBy(exp(-change.scrollDelta.y * 0.12f), change.position / density - center)
            }.pointerInput(controller) {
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
                        if (event.changes.count { it.pressed } > 1) {
                            // À deux doigts : on l'écarte pour l'agrandir, on la fait pivoter, on la déplace.
                            val middle = event.calculateCentroid(useCurrent = false)
                            if (middle.isSpecified) {
                                controller.zoomBy(event.calculateZoom(), middle / density - center)
                                controller.moveTo(controller.zoom, controller.pan + event.calculatePan() / density)
                                val turn = event.calculateRotation() * PI.toFloat() / 180
                                controller.spin = controller.spin.turned(0f, 0f, turn, abs(turn))
                            }
                            moved = true
                            velocity = floatArrayOf(0f, 0f, 0f)
                            last = point
                            lastTime = change.uptimeMillis
                            event.changes.forEach { it.consume() }
                            if (!change.pressed) break
                            continue
                        }
                        if (!moved && (point - down.position).getDistance() > 4f) moved = true
                        val delta = (point - last) / density
                        val dt = ((change.uptimeMillis - lastTime) / 1000f).coerceAtLeast(1e-3f)
                        if (moved && delta != Offset.Zero) {
                            val axis =
                                if (event.keyboardModifiers.isShiftPressed) {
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
                        if (outside) {
                            controller.close()
                        } else if (down.uptimeMillis - lastTap < 350) {
                            controller.straighten().also { lastTap = 0L }
                        } else {
                            lastTap = down.uptimeMillis
                        }
                    } else if (currentEvent.changes.first().uptimeMillis - lastTime < 80) {
                        // Lâchée en mouvement, elle continue de tourner sur son élan.
                        motion[0] =
                            scope.launch {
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
            details()
            val phone = handheld != null
            Box(Modifier.at(40f, if (phone) 744f - bleed.lift(0f, density) else 751f).width((if (phone) 620 else 740).dp), contentAlignment = Alignment.Center) {
                Legible(handheld) { Say(if (LocalKeyboard.current) CollectionWords.HANDLING else CollectionWords.HANDLING_TOUCH, 17, color = Ink.Paper.copy(alpha = .8f), fit = true) }
            }
        }
        Canvas(Modifier.fillMaxSize()) { card(who, center, controller.spin, controller.zoom, controller.pan, appear.value) }
    }
}

private fun wrap(angle: Float): Float =
    when {
        angle > PI -> angle - 2 * PI.toFloat()
        angle < -PI -> angle + 2 * PI.toFloat()
        else -> angle
    }

/** Le panneau à côté de la carte : son titre, son nom, puis [facts], et [foot] en bas. Sur téléphone, il prend toute la largeur qui reste. */
@Composable
internal fun CardPanel(
    who: Member,
    margin: Offset,
    handheld: Handheld?,
    close: () -> Unit,
    foot: (@Composable ColumnScope.() -> Unit)? = null,
    facts: @Composable ColumnScope.() -> Unit,
) = Legible(handheld) {
    val left = if (handheld == null) 770f else 670f
    val width = if (handheld == null) 420f else (MIN_WIDTH + margin.x - left - 24).coerceAtMost(720f)
    // Centré en hauteur sur la carte, et guère plus haut qu'elle.
    Box(Modifier.at(left, VIEW_CENTER.y - 380).size(width.dp, 760.dp), contentAlignment = Alignment.Center) {
        Pane(
            Modifier.fillMaxWidth().atMost(.84f),
            PaddingValues(start = 34.dp, end = 34.dp, top = 32.dp, bottom = if (handheld == null || foot == null) 32.dp else 20.dp),
            18.dp,
            state = key(who) { rememberScrollState() },
            head = {
                PaneHead(close) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Say(CollectionWords.title(who), 30, color = Ink.Line)
                        Say(CollectionWords.name(who), 18, color = Ink.Line.copy(alpha = .65f))
                    }
                }
            },
            foot = foot,
            body = facts,
        )
    }
}

/** Dans la collection : son histoire, ce qu'elle sait faire, et les autres cartes. */
@Composable
private fun Details(
    controller: CollectionController,
    who: Member,
    margin: Offset,
    handheld: Handheld?,
) = CardPanel(who, margin, handheld, controller::close, { Browse(controller, handheld) }) {
    Say(CollectionWords.story(who), 19, color = Ink.Line)
    Fact(CollectionWords.SOLITAIRE, who, listOf(Words.skill(who.age)))
    Fact(CollectionWords.BATTLE, who, listOf(Words.fightingSkill(who.age)))
}

@Composable
private fun Browse(
    controller: CollectionController,
    handheld: Handheld?,
) = Column(Modifier.padding(top = 8.dp), Arrangement.spacedBy(12.dp)) {
    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp)) {
        InkButton(CollectionWords.PREVIOUS, Modifier.weight(1f)) { controller.move(-1, 0) }
        InkButton(CollectionWords.NEXT, Modifier.weight(1f)) { controller.move(1, 0) }
    }
    // Toucher deux fois la carte la redresse : sur téléphone, pas besoin d'un bouton.
    if (handheld == null) InkButton(CollectionWords.STRAIGHTEN, Modifier.fillMaxWidth(), Command.Straighten) { controller.straighten() }
}

/**
 * La carte, en perspective : sa face tant qu'elle regarde le joueur, son dos sinon.
 * Un plan qui tourne puis s'éloigne revient à une homographie, que le dessin applique telle quelle.
 */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.card(
    who: Member,
    center: Offset,
    spin: Spin,
    zoom: Float,
    pan: Offset,
    appear: Float,
) {
    val unit = density
    val height = VIEW_HEIGHT * zoom * (0.9f + 0.1f * appear) * unit
    val width = height * VIEW_WIDTH / VIEW_HEIGHT
    val m = spin.matrix()
    val distance = 3.4f * height
    val front = m[8] > 0
    // Compose range ses matrices 4 × 4 colonne par colonne : la ligne du bas porte la perspective.
    val perspective =
        Matrix().apply {
            values[Matrix.ScaleX] = m[0]
            values[Matrix.SkewX] = m[1]
            values[Matrix.SkewY] = m[3]
            values[Matrix.ScaleY] = m[4]
            values[Matrix.Perspective0] = -m[6] / distance
            values[Matrix.Perspective1] = -m[7] / distance
        }
    val at = (center + pan) * unit
    drawIntoCanvas {
        val canvas = it
        // L'ombre tombe un peu plus bas que la carte, comme posée sous une lampe.
        canvas.save()
        canvas.translate(at.x + 10 * unit, at.y + 24 * unit)
        canvas.concat(perspective)
        canvas.drawRoundRect(-width * .48f, -height * .48f, width * .48f, height * .48f, width * .06f, width * .06f, shadow(unit))
        canvas.restore()
        canvas.save()
        canvas.translate(at.x, at.y)
        canvas.concat(perspective)
        if (!front) canvas.scale(-1f, 1f)
        val image = if (front) CollectionArt.face(who) else CollectionArt.back
        canvas.drawArtwork(image, -width / 2, -height / 2, width, height, PAINT)
        canvas.restore()
    }
}

private val shadows = HashMap<Float, Paint>()

private fun shadow(unit: Float) =
    shadows.getOrPut(unit) {
        Paint().apply { color = Color(0x8C000000) }.blurred(16 * unit)
    }

private val PAINT = Paint()

/** Les cartes en grand (art/exporter.sh les rend trois fois plus fines que celles de la table). */
object CollectionArt {
    private val cache = Memo<String, ImageBitmap>()

    fun face(who: Member) = image("${who.family.ordinal}-${who.age}")

    val back get() = image("dos")

    private fun image(name: String) =
        cache.get(name) {
            artwork("/collection/$name.webp")
        }
}
