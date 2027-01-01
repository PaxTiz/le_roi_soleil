package solitaire.app.journey

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import solitaire.app.Touch
import solitaire.app.Voice
import solitaire.app.awaitTouch
import solitaire.app.byFinger
import solitaire.app.families.FamilyLayout
import solitaire.app.families.FamilyScreen
import solitaire.app.families.LadyLayers
import solitaire.app.families.LocalLively
import solitaire.app.families.LocalRightSide
import solitaire.app.families.MIN_HEIGHT
import solitaire.app.families.MIN_WIDTH
import solitaire.app.families.Margin
import solitaire.app.families.Speech
import solitaire.app.families.TableTop
import solitaire.app.families.Typing
import solitaire.app.families.ValetLayers
import solitaire.app.families.lady
import solitaire.app.families.paneling
import solitaire.app.families.play
import solitaire.app.families.rememberLadyMotion
import solitaire.app.families.rememberTyping
import solitaire.app.families.rememberValetMotion
import solitaire.app.families.seal
import solitaire.app.families.valet
import solitaire.app.isFinger
import solitaire.app.kit.BackButton
import solitaire.app.kit.ButtonSize
import solitaire.app.kit.Choice
import solitaire.app.kit.Handheld
import solitaire.app.kit.Ink
import solitaire.app.kit.InkButton
import solitaire.app.kit.Legible
import solitaire.app.kit.LocalBleed
import solitaire.app.kit.LocalGrowth
import solitaire.app.kit.LocalHandheld
import solitaire.app.kit.LocalKeyboard
import solitaire.app.kit.Pane
import solitaire.app.kit.PaneHead
import solitaire.app.kit.Say
import solitaire.app.kit.SettingsPane
import solitaire.app.kit.Veil
import solitaire.app.kit.at
import solitaire.app.kit.grown
import solitaire.app.kit.overWindow
import solitaire.app.kit.paper
import solitaire.app.onPointer
import solitaire.app.settings.Command
import solitaire.app.settings.LocalSettings
import solitaire.engine.families.Act
import solitaire.engine.families.Place

/** L'aventure : les jardins, la table quand on y est assis, et le rideau devant les deux. */
@Composable
fun JourneyScreen(controller: JourneyController) {
    LaunchedEffect(controller, controller.cue, controller.take) { controller.perform() }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val scale = minOf(constraints.maxWidth / MIN_WIDTH, constraints.maxHeight / MIN_HEIGHT)
        val margin = Offset((constraints.maxWidth / scale - MIN_WIDTH) / 2, (constraints.maxHeight / scale - MIN_HEIGHT) / 2)
        // Les jardins, le rideau et le noir débordent de la zone sûre jusqu'aux bords ; le reste s'y tient.
        val bleed = LocalBleed.current
        val reach = margin + (bleed / scale).across
        // Les boutons du bas laissent 10 unités sous eux ; la ligne d'aide, 6 de plus que la marge.
        val lift = bleed.lift(10f, scale)
        val promptLift = bleed.lift(6 + margin.y, scale)
        val handheld = Handheld.of(MIN_WIDTH + 2 * margin.x, scale, bleed.dp)
        // Le haut des boutons du bas : ceux du téléphone réagissent sur plus de hauteur.
        val foot = margin.y * 2 + 728 - lift - if (handheld == null) 0f else handheld.button - ButtonSize.Medium.height
        val show = controller.show
        // Le maître des lieux remue la bouche tant que sa réplique s'écrit.
        val salons = show.act == Act.Salons
        val typing = rememberTyping(controller.says ?: "", if (salons) Voice.Lady else Voice.Valet)
        val valet = rememberValetMotion(show.mood, talking = controller.says != null && !typing.done)
        LaunchedEffect(show.gesture) { show.gesture?.let { valet.play(it.second) } }
        // Dans ses salons, c'est la Dame qui reçoit.
        val lady = rememberLadyMotion(show.mood, talking = salons && controller.says != null && !typing.done)
        LaunchedEffect(show.gesture) { show.gesture?.let { if (salons) lady.play(it.second) } }
        // Celui qui passe la tête par le rideau : le même que sur la scène, visage en (0, 0).
        val peeker: (Pen) -> Unit =
            remember(valet, lady) {
                { pen ->
                    pen.canvas.save()
                    if (show.act == Act.Salons) {
                        val face = LadyLayers.spot(0f, 0f)
                        pen.canvas.scale(1 / 2.12f, 1 / 2.12f)
                        pen.canvas.translate(-face.x, -face.y)
                        pen.canvas.lady(show.mood, lady)
                    } else {
                        val face = ValetLayers.spot(0f, 0f)
                        pen.canvas.scale(1 / 2.24f, 1 / 2.24f)
                        pen.canvas.translate(-face.x, -face.y)
                        pen.canvas.valet(show.mood, valet)
                    }
                    pen.canvas.restore()
                }
            }
        val stamp = remember { Animatable(0f) }
        if (LocalLively.current && controller.waiting) {
            LaunchedEffect(Unit) {
                while (true) {
                    delay(Random.nextLong(5000, 11000))
                    repeat(2) {
                        stamp.animateTo(1f, tween(320, easing = LinearEasing))
                        stamp.snapTo(0f)
                    }
                }
            }
        }
        val growth = LocalGrowth.current(handheld)
        val size = Offset(MIN_WIDTH + 2 * margin.x, MIN_HEIGHT + 2 * margin.y)
        val right = LocalRightSide.current
        val tabletop by produceState<ImageBitmap?>(null, scale, size, right) {
            val layout = FamilyLayout(controller.table.shown, size.x, size.y, Margin.of(size.x, scale, bleed.dp, right))
            value = withContext(Dispatchers.Default) { TableTop.image(layout, scale) }
        }

        fun placeAt(
            point: Offset,
            among: List<Place>,
        ): Place? {
            val at = point / scale - margin
            val camera = Garden.camera(show)
            // L'étiquette d'une étape vaut l'étape : « Jouer » se presse comme un bouton.
            val grown = (handheld?.text ?: 1f) * growth
            return controller.reachable.firstOrNull { it in among && Rect(labelOf(camera, it) - Offset(85f, 34f) * grown, Size(170f, 34f) * grown).contains(at) }
                ?: among.filter { Garden.outline(camera, it).surrounds(at.x, at.y) }.minByOrNull { it.row }
        }

        fun point(at: Offset) = controller.point(at, placeAt(at, controller.reachable), placeAt(at, controller.visible))

        fun choose(at: Offset) = placeAt(at, controller.reachable)?.let(controller::choose)
        if (controller.seated) FamilyScreen(controller.table)
        CompositionLocalProvider(LocalDensity provides Density(scale, 1f)) {
            if (!controller.seated) {
                Canvas(
                    Modifier
                        .fillMaxSize()
                        .onPointer(PointerEventType.Move) { if (!it.byFinger) point(it.changes.first().position) }
                        .onPointer(PointerEventType.Enter) { if (!it.byFinger) point(it.changes.first().position) }
                        .onPointer(PointerEventType.Press) { if (!it.byFinger) choose(it.changes.first().position) }
                        .pointerInput(controller, scale, margin) {
                            awaitEachGesture {
                                val down = awaitFirstDown()
                                if (!down.isFinger) return@awaitEachGesture
                                val touch =
                                    try {
                                        awaitTouch(down) {
                                            point(down.position)
                                            show.focus != null || show.glimpse != null
                                        }
                                    } finally {
                                        controller.unpoint()
                                    }
                                if (touch == Touch.Tap) choose(down.position)
                            }
                        },
                ) {
                    if (show.dive < .98f || tabletop == null) {
                        stage(margin) {
                            Garden.draw(it, show, valet, stamp.value, lady, peeker, (bleed / scale).around(Rect(-margin.x, -margin.y, size.x - margin.x, size.y - margin.y)))
                        }
                    }
                    // La fin de la plongée se confond avec la table.
                    if (show.dive > .74f) {
                        tabletop?.let { image ->
                            val appear = smooth((show.dive - .74f) / .24f)
                            paneling(bleed, appear)
                            stage(Offset.Zero) { it.picture(image, 0f, 0f, size.x, size.y, appear) }
                        }
                    }
                }
                Legible(handheld) { Overlay(controller, margin, typing) }
                if (show.sign > 0f) Billboard(show, margin)
            }
            Canvas(Modifier.fillMaxSize()) {
                val frame = if (controller.seated) show.curtain else FrontStage.frame(show)
                stage(margin) { FrontStage.draw(it, show, frame.coerceIn(0f, 1f), reach.x, reach.y, peeker = peeker) }
            }
            controller.bill?.let { Announcement(controller, it) }
            if (show.peek > .6f && show.curtain > 0f && !controller.seated) {
                controller.says?.let {
                    val face = FrontStage.peekFace
                    val grown = (handheld?.text ?: 1f) * growth
                    Legible(handheld) {
                        Speech(
                            typing,
                            20,
                            Modifier
                                .at(margin.x + face.x - 165 * grown, margin.y + face.y - 210 - 80 * grown)
                                .width((330 * grown).dp)
                                .paper()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            Ink.Line,
                            TextAlign.Center,
                        )
                    }
                }
            }
            if (!controller.seated) {
                Legible(handheld) {
                    Purse(controller, margin, foot)
                    Prompt(controller, margin, promptLift)
                    controller.board?.let { Panel(controller, it, margin, foot) }
                    if (controller.settingsOpen) Preferences(controller)
                }
            }
            if (show.fade > 0f) Canvas(Modifier.fillMaxSize()) { overWindow(bleed) { drawRect(Ink.Line.copy(alpha = show.fade), size = it) } }
            // Pendant un numéro, un clic n'importe où l'accélère ; une cinématique, elle, ne se passe qu'avec son bouton.
            if (controller.cue != null) Box(Modifier.fillMaxSize().clickable(interactionSource = null, indication = null) { controller.hurry() })
            if (controller.cinematic && show.fade == 0f) {
                Legible(handheld) {
                    Row(Modifier.fillMaxWidth().padding(top = foot.dp, end = 14.dp), Arrangement.End) {
                        InkButton(JourneyWords.SKIP, Modifier.width(128.dp)) { controller.skip() }
                    }
                }
            }
        }
    }
}

/** Dessine dans le repère de la scène, centrée dans la fenêtre. */
internal fun DrawScope.stage(
    margin: Offset,
    draw: (Pen) -> Unit,
) = drawIntoCanvas {
    val canvas = it
    canvas.save()
    canvas.scale(density, density)
    canvas.translate(margin.x, margin.y)
    draw(Pen(canvas, Camera.following(0f, 0f, 0f), density))
    canvas.restore()
}

/** Où pend l'étiquette d'une étape : le milieu de son bord bas. */
private fun labelOf(
    camera: Camera,
    place: Place,
): Offset {
    val site = place.site
    val throne = place == Place.Throne
    return camera.project(Spot3(site.x, site.height + if (throne) -.25f else 1.95f, if (throne) site.z - site.radius else site.z))
}

/** Les noms des étapes, les répliques du Valet et l'aide : du texte net par-dessus le dessin. */
@Composable
private fun Overlay(
    controller: JourneyController,
    margin: Offset,
    typing: Typing,
) {
    val show = controller.show
    // Les bulles et les étiquettes grandissent avec leur texte.
    val grown = grown()
    if (controller.waiting) {
        val camera = Garden.camera(show)
        for (place in controller.reachable) {
            val top = labelOf(camera, place)
            val lit = show.focus == place
            Box(Modifier.at(margin.x + top.x - 110 * grown, margin.y + top.y - 34 * grown).width((220 * grown).dp), contentAlignment = Alignment.Center) {
                Say(controller.label(place), if (lit) 21 else 18, Modifier.paper(if (lit) Ink.Gold else Ink.Paper, 9).padding(horizontal = 14.dp, vertical = 4.dp), Ink.Line)
            }
        }
    }
    val says = controller.says
    if (says != null && show.dive < .05f && (show.peek == 0f || show.curtain <= 0f)) {
        val seat by remember(controller) { derivedStateOf { Garden.onScreen(show, Place.Throne.site.let { Spot3(it.x - 1.1f, it.height + 2.65f + .55f * show.close, it.z) }) } }
        // En gros plan, la bulle grandit avec le reste.
        val near = show.close > .5f
        val width = (if (near) 340f else 250f) * grown
        Speech(
            typing,
            if (near) 24 else 18,
            Modifier
                .at(margin.x + seat.x - 12 - width, margin.y + seat.y)
                .width(width.dp)
                .paper()
                .padding(horizontal = 14.dp, vertical = 9.dp),
            Ink.Line,
            TextAlign.Center,
        )
    }
}

/** L'aide, toujours au même endroit : sur le bord de la scène ou, au téléphone, sur le rideau, en face des pièces. */
@Composable
private fun Prompt(
    controller: JourneyController,
    margin: Offset,
    lift: Float,
) {
    if (!controller.waiting) return
    val show = controller.show
    val line = (show.focus ?: show.glimpse)?.let(controller::about) ?: if (show.path.isEmpty()) (if (LocalKeyboard.current) JourneyWords.START else JourneyWords.START_TOUCH) else JourneyWords.NEXT.takeIf { controller.journey.settled }
    if (line == null) return
    // Au téléphone, le bord de la scène est sous la barre d'accueil, et les bougies juste au-dessus.
    if (LocalHandheld.current != null) {
        Say(
            line,
            17,
            Modifier
                .at(22f, 24 + margin.y)
                .widthIn(max = (margin.x + 236).dp)
                .paper(radius = 10)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            Ink.Line,
        )
    } else {
        Box(Modifier.at(margin.x + 220, margin.y + 751 - lift).width(800.dp), contentAlignment = Alignment.Center) {
            Say(line, 18, color = Ink.Paper, align = TextAlign.Center)
        }
    }
}

/** Les réglages, par-dessus la scène. */
@Composable
private fun Preferences(controller: JourneyController) {
    val settings = LocalSettings.current ?: return
    Veil(onClick = controller::toggleSettings) {
        Box(Modifier.fillMaxHeight(.84f), contentAlignment = Alignment.TopCenter) { SettingsPane(settings, close = controller::toggleSettings) }
    }
}

/** Les pièces, et les passe-droits gardés pour la prochaine table. Devant eux, les réglages : en bas, l'aide n'y laisse pas de place. */
@Composable
private fun Purse(
    controller: JourneyController,
    margin: Offset,
    foot: Float,
) {
    val show = controller.show
    if (show.dive > 0f || show.curtain > 0f || show.staging) return
    Row(Modifier.fillMaxWidth().padding(top = (24 + margin.y).dp, end = 22.dp), Arrangement.spacedBy(10.dp, Alignment.End), Alignment.CenterVertically) {
        if (controller.cue == null) InkButton("Réglages", Modifier.width(if (LocalHandheld.current == null) 150.dp else 170.dp), Command.Infos) { controller.toggleSettings() }
        if (show.passes > 0) Counter(show.passes) { seal(center, 13.dp.toPx()) }
        Counter(show.coins) {
            drawCircle(Ink.Line, 14.dp.toPx())
            drawCircle(Ink.Gold, 11.dp.toPx())
        }
    }
    if (controller.cue == null) BackButton(Modifier.at(14f, foot)) { controller.back() }
    if (controller.canGiveUp) {
        Row(Modifier.fillMaxWidth().padding(top = foot.dp, end = 14.dp), Arrangement.End) {
            InkButton(if (controller.givingUp) "Sûr ? −1 bougie" else "Abandonner", Modifier.width(if (LocalHandheld.current == null) 200.dp else 250.dp), Command.GiveUp, fill = if (controller.givingUp) Ink.Gold else null) { controller.giveUp() }
        }
    }
}

@Composable
private fun Counter(
    value: Int,
    icon: DrawScope.() -> Unit,
) {
    Row(Modifier.paper(radius = 10).padding(horizontal = 12.dp, vertical = 6.dp), Arrangement.spacedBy(9.dp), Alignment.CenterVertically) {
        Canvas(Modifier.size(30.dp)) { icon() }
        Say(value.toString(), 25, color = Ink.Line)
    }
}

/** Ce que le rideau annonce, écrit dessus : le texte suit l'étoffe. */
@Composable
private fun Announcement(
    controller: JourneyController,
    bill: Bill,
) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(Modifier.at(0f, 70 - (1 - controller.show.curtain) * MIN_HEIGHT), horizontalAlignment = Alignment.CenterHorizontally) {
            Say(bill.title, 76, color = Ink.Gold, align = TextAlign.Center)
            Say(bill.subtitle, 32, color = Ink.Paper, align = TextAlign.Center)
        }
    }
}

/** L'enseigne du nouvel acte, descendue des cintres : elle se balance au bout de ses cordes. */
@Composable
private fun Billboard(
    show: Show,
    margin: Offset,
) {
    Box(
        Modifier.at(margin.x + (MIN_WIDTH - SIGN_WIDTH) / 2, margin.y + 170).size(SIGN_WIDTH.dp, SIGN_HEIGHT.dp).graphicsLayer {
            transformOrigin = TransformOrigin(.5f, -1.6f)
            translationY = -(SIGN_HEIGHT + 240 + margin.y) * (1 - show.sign) * density
            rotationZ = show.swing
        },
    ) {
        Canvas(Modifier.fillMaxSize()) { stage(Offset.Zero) { it.sign() } }
        Column(Modifier.fillMaxSize().padding(top = 42.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Say(JourneyWords.act(show.act), 62, color = Ink.Gold, align = TextAlign.Center)
            Say(JourneyWords.place(show.act), 28, color = Ink.Paper, align = TextAlign.Center)
        }
    }
}

/** Un panneau, du côté opposé à l'estrade où l'on se trouve ; au centre s'il est posé sur le rideau. */
@Composable
private fun Panel(
    controller: JourneyController,
    board: Board,
    margin: Offset,
    foot: Float,
) {
    val curtain = controller.show.curtain > 0f
    val left =
        (
            controller.show.at
                ?.site
                ?.x ?: 0f
        ) < 0f
    val phone = LocalHandheld.current != null
    if (phone) {
        // Entre les pièces et les boutons du bas, qui restent visibles, et contre le bord : l'étape se voit encore.
        val top = margin.y + 90
        Box(
            Modifier
                .at(0f, top)
                .fillMaxWidth()
                .height((foot - top).dp)
                .padding(horizontal = 40.dp),
            if (curtain) {
                Alignment.Center
            } else if (left) {
                Alignment.CenterEnd
            } else {
                Alignment.CenterStart
            },
        ) {
            Panel(controller, board, Modifier.width(640.dp))
        }
    } else {
        val x =
            if (curtain) {
                370f
            } else if (left) {
                650f
            } else {
                110f
            }
        val y = if (curtain) 290f else 200f
        Panel(controller, board, Modifier.at(margin.x + x, margin.y + y).width(500.dp).heightIn(max = (MIN_HEIGHT - y - 20).dp))
    }
}

@Composable
private fun Panel(
    controller: JourneyController,
    board: Board,
    modifier: Modifier,
) {
    Pane(
        modifier,
        PaddingValues(30.dp),
        12.dp,
        state = key(board) { rememberScrollState() },
        head = { PaneHead { Say(board.title, 32, color = Ink.Line) } },
    ) {
        Say(board.text, if (LocalHandheld.current == null) 20 else 18, color = Ink.Line)
        board.options.forEachIndexed { index, option ->
            val chosen = controller.selected == index && option.enabled
            Choice(option.label, option.note, chosen, option.enabled, onHover = { controller.select(index) }) { controller.pick(index) }
        }
    }
}
