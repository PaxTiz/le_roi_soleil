package solitaire.app.journey

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.skiaCanvas
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import solitaire.app.families.FamilyScreen
import solitaire.app.families.Ink
import solitaire.app.families.InkButton
import solitaire.app.families.MIN_HEIGHT
import solitaire.app.families.MIN_WIDTH
import solitaire.app.families.Say
import solitaire.app.families.at
import solitaire.app.families.felt
import solitaire.app.families.panel
import solitaire.app.families.paper
import solitaire.app.families.seal
import solitaire.engine.families.Place

/** L'aventure : les jardins, la table quand on y est assis, et le rideau devant les deux. */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun JourneyScreen(controller: JourneyController) {
    LaunchedEffect(controller, controller.cue) { controller.perform() }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val scale = minOf(constraints.maxWidth / MIN_WIDTH, constraints.maxHeight / MIN_HEIGHT)
        val margin = Offset((constraints.maxWidth / scale - MIN_WIDTH) / 2, (constraints.maxHeight / scale - MIN_HEIGHT) / 2)
        val show = controller.show
        fun placeAt(point: Offset): Place? {
            val at = point / scale - margin
            val camera = Garden.camera(show)
            return controller.reachable.filter { Garden.outline(camera, it).surrounds(at.x, at.y) }.minByOrNull { it.row }
        }
        if (controller.seated) FamilyScreen(controller.table)
        CompositionLocalProvider(LocalDensity provides Density(scale, 1f)) {
            if (!controller.seated) {
                Canvas(
                    Modifier.fillMaxSize()
                        .onPointerEvent(PointerEventType.Move) { it.changes.first().position.let { at -> controller.point(at, placeAt(at)) } }
                        .onPointerEvent(PointerEventType.Enter) { it.changes.first().position.let { at -> controller.point(at, placeAt(at)) } }
                        .onPointerEvent(PointerEventType.Press) { event -> placeAt(event.changes.first().position)?.let(controller::choose) },
                ) {
                    stage(margin) { Garden.draw(it, show) }
                    // La fin de la plongée se confond avec la table.
                    if (show.dive > .74f) felt(smooth((show.dive - .74f) / .24f))
                }
                Overlay(controller, margin)
            }
            Canvas(Modifier.fillMaxSize()) {
                val frame = if (controller.seated) show.curtain else 1 - smooth(show.dive * 1.7f)
                stage(margin) { FrontStage.draw(it, show, frame.coerceIn(0f, 1f), margin.x, margin.y) }
            }
            controller.bill?.let { Announcement(controller, it) }
            if (!controller.seated) {
                Purse(controller, margin)
                Prompt(controller, margin)
                controller.board?.let { Panel(controller, it, margin) }
            }
            // Pendant un numéro, un clic n'importe où l'accélère.
            if (controller.cue != null) Box(Modifier.fillMaxSize().clickable(interactionSource = null, indication = null) { controller.hurry() })
        }
    }
}

/** Dessine dans le repère de la scène, centrée dans la fenêtre. */
private fun DrawScope.stage(margin: Offset, draw: (Pen) -> Unit) = drawIntoCanvas {
    val canvas = it.skiaCanvas
    canvas.save()
    canvas.scale(density, density)
    canvas.translate(margin.x, margin.y)
    draw(Pen(canvas, Camera.following(0f, 0f, 0f)))
    canvas.restore()
}

/** Les noms des étapes, les répliques du Valet et l'aide : du texte net par-dessus le dessin. */
@Composable
private fun Overlay(controller: JourneyController, margin: Offset) {
    val show = controller.show
    if (controller.waiting) {
        val camera = Garden.camera(show)
        for (place in controller.reachable) {
            val site = place.site
            val top = camera.project(Spot3(site.x, site.height + if (place == Place.Throne) -.25f else 1.95f, if (place == Place.Throne) site.z - site.radius else site.z))
            val lit = show.focus == place
            Box(Modifier.at(margin.x + top.x - 110, margin.y + top.y - 34).width(220.dp), contentAlignment = Alignment.Center) {
                Say(controller.label(place), if (lit) 21 else 18, Modifier.paper(if (lit) Ink.Gold else Ink.Paper, 9).padding(horizontal = 14.dp, vertical = 4.dp), Ink.Line)
            }
        }
    }
    val says = controller.says
    if (says != null && show.dive < .05f) {
        val seat by remember(controller) { derivedStateOf { Garden.camera(show).project(Place.Throne.site.let { Spot3(it.x - 1.1f, it.height + 2.65f, it.z) }) } }
        Say(says, 18, Modifier.at(margin.x + seat.x - 262, margin.y + seat.y).width(250.dp).paper().padding(horizontal = 14.dp, vertical = 9.dp), Ink.Line, TextAlign.Center)
    }
}

/** L'aide, toujours au même endroit : sur le bord de la scène. */
@Composable
private fun Prompt(controller: JourneyController, margin: Offset) {
    if (!controller.waiting) return
    val show = controller.show
    val line = show.focus?.let { JourneyWords.about(it.stop) } ?: if (show.path.isEmpty()) JourneyWords.START else JourneyWords.NEXT.takeIf { controller.journey.settled }
    if (line != null) Box(Modifier.at(margin.x + 220, margin.y + 751).width(800.dp), contentAlignment = Alignment.Center) {
        Say(line, 18, color = Ink.Paper, align = TextAlign.Center)
    }
}

/** Les pièces, et les passe-droits gardés pour la prochaine table. */
@Composable
private fun Purse(controller: JourneyController, margin: Offset) {
    val show = controller.show
    if (show.dive > 0f || show.curtain > 0f) return
    Row(Modifier.fillMaxWidth().padding(top = (24 + margin.y).dp, end = 22.dp), Arrangement.spacedBy(10.dp, Alignment.End)) {
        if (show.passes > 0) Counter(show.passes) { seal(center, 13.dp.toPx()) }
        Counter(show.coins) {
            drawCircle(Ink.Line, 14.dp.toPx())
            drawCircle(Ink.Gold, 11.dp.toPx())
        }
    }
    if (controller.cue == null) InkButton("Menu", Modifier.at(14f, margin.y * 2 + 728).size(128.dp, 42.dp), "Échap") { controller.back() }
    if (controller.canGiveUp) Row(Modifier.fillMaxWidth().padding(top = (margin.y * 2 + 728).dp, end = 14.dp), Arrangement.End) {
        InkButton(if (controller.givingUp) "Sûr ? −1 bougie" else "Abandonner", Modifier.size(200.dp, 42.dp), "A", fill = if (controller.givingUp) Ink.Gold else null) { controller.giveUp() }
    }
}

@Composable
private fun Counter(value: Int, icon: DrawScope.() -> Unit) {
    Row(Modifier.paper(radius = 10).padding(horizontal = 12.dp, vertical = 6.dp), Arrangement.spacedBy(9.dp), Alignment.CenterVertically) {
        Canvas(Modifier.size(30.dp)) { icon() }
        Say(value.toString(), 25, color = Ink.Line)
    }
}

/** Ce que le rideau annonce, écrit dessus : le texte suit l'étoffe. */
@Composable
private fun Announcement(controller: JourneyController, bill: Bill) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(Modifier.at(0f, 70 - (1 - controller.show.curtain) * MIN_HEIGHT), horizontalAlignment = Alignment.CenterHorizontally) {
            Say(bill.title, 76, color = Ink.Gold, align = TextAlign.Center)
            Say(bill.subtitle, 32, color = Ink.Paper, align = TextAlign.Center)
        }
    }
}

/** Un panneau, du côté opposé à l'estrade où l'on se trouve ; au centre s'il est posé sur le rideau. */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun Panel(controller: JourneyController, board: Board, margin: Offset) {
    val x = if (controller.show.curtain > 0f) 370f else if ((controller.show.at?.site?.x ?: 0f) < 0f) 650f else 110f
    Column(
        Modifier.at(margin.x + x, margin.y + if (controller.show.curtain > 0f) 290f else 200f).width(500.dp).panel().padding(30.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Say(board.title, 32, color = Ink.Line)
        Say(board.text, 20, color = Ink.Line)
        board.options.forEachIndexed { index, option ->
            val chosen = controller.selected == index && option.enabled
            Column(
                Modifier.fillMaxWidth().onPointerEvent(PointerEventType.Enter) { if (option.enabled) controller.select(index) }
                    .clickable(interactionSource = null, indication = null) { controller.pick(index) }
                    .drawBehind {
                        val radius = CornerRadius(11.dp.toPx())
                        val body = Size(size.width, size.height - 4.dp.toPx())
                        val alpha = if (option.enabled) 1f else .35f
                        drawRoundRect(Ink.Line.copy(alpha = alpha), Offset(0f, 4.dp.toPx()), body, radius)
                        drawRoundRect(if (chosen) Ink.Gold else Color.White, Offset.Zero, body, radius)
                        drawRoundRect(Ink.Line.copy(alpha = alpha), Offset.Zero, body, radius, style = Stroke(3.dp.toPx()))
                    }.padding(start = 16.dp, end = 16.dp, top = 9.dp, bottom = 13.dp),
            ) {
                Say(option.label, 20, color = Ink.Line.copy(alpha = if (option.enabled) 1f else .55f))
                if (option.note.isNotEmpty()) Say(option.note, 17, color = Ink.Line.copy(alpha = if (option.enabled) .75f else .5f))
            }
        }
    }
}
