package solitaire.app.families

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import solitaire.app.Voice
import solitaire.app.journey.stage
import solitaire.engine.families.BABY
import solitaire.engine.families.ELDER
import solitaire.engine.families.Family
import solitaire.engine.families.Member
import solitaire.engine.families.TableState

private const val CELL_W = 70f
private const val CELL_H = 95f

/** La marge de la Dame : son camée, ses répliques, sa main en éventail, et les commandes. */
@Composable
internal fun LadyRail(controller: FamilyController, height: Float) {
    val state = controller.state
    Box(Modifier.width(RAIL.dp).height(height.dp)) {
        val typing = rememberTyping(controller.speech, Voice.Lady)
        Lady(controller.mood, 184f, 224f, Modifier.at(33f, 26f), talking = !typing.done)
        Canvas(Modifier.fillMaxSize()) { stage(Offset.Zero) { TableTop.ledge(it) } }
        Speech(typing, 16, Modifier.at(18f, 272f).width(214.dp).paper().padding(horizontal = 12.dp, vertical = 9.dp), Ink.Line, TextAlign.Center)
        val cards = state.patience
        Say(
            when {
                state.over -> ""
                state.asking -> "À toi de demander"
                state.imposed -> "Elle se taira la prochaine fois"
                cards == 1 -> "Elle joue à la prochaine carte"
                else -> "Elle joue dans $cards cartes"
            },
            17, Modifier.at(14f, 392f).width(222.dp), if (cards == 1 || state.asking) Ink.Gold else Ink.Paper, TextAlign.Center,
        )
        // Le compte de sa main : à huit, elle a gagné.
        val full = TableState.FULL_HAND
        Box(Modifier.at(14f, 530f).width(222.dp), contentAlignment = Alignment.Center) {
            Say(
                "Sa main : ${state.hand.size} sur $full", 16,
                Modifier.paper(if (state.hand.size >= full - 2) Ink.Bad else Ink.PaperSoft, 7).padding(horizontal = 11.dp, vertical = 3.dp),
                if (state.hand.size >= full - 2) Ink.Paper else Ink.Line,
            )
        }
        if (state.passes > 0) {
            val armed = controller.passArmed
            InkButton(
                if (armed) "Choisis une carte" else if (state.passes == 1) "Passe-droit" else "Passe-droit × ${state.passes}",
                Modifier.at(22f, 560f).size(206.dp, 42.dp), if (armed) null else "P", fill = if (armed) Color.White else Ink.Gold,
            ) { controller.togglePass() }
            Canvas(Modifier.at(10f, 548f).size(30.dp)) { seal(center, 13.dp.toPx()) }
        }
        Column(Modifier.align(Alignment.BottomStart).padding(start = 22.dp, bottom = 24.dp).width(206.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            InkButton("Indice", Modifier.fillMaxWidth().height(41.dp), "H") { controller.hint() }
            InkButton("Annuler", Modifier.fillMaxWidth().height(41.dp), "Z", enabled = controller.canUndo) { controller.undo() }
            InkButton("Règles", Modifier.fillMaxWidth().height(41.dp), "R") { controller.openRules() }
            InkButton(if (controller.inJourney) "Les salons" else "Menu", Modifier.fillMaxWidth().height(41.dp), "Échap") { controller.back() }
        }
    }
}

/**
 * « Dans la famille…, je voudrais… » : les 24 cartes en grille, une famille par ligne. On clique sur celle qu'on lui
 * demande. Le carnet y note ce qui s'est dit : un cachet sur les cartes qu'elle nous a prises, du gris sur celles
 * qu'elle n'avait pas depuis sa dernière pioche, et les familles dans lesquelles elle a demandé.
 */
@Composable
internal fun AskScene(controller: FamilyController, layout: FamilyLayout, width: Float, height: Float) {
    val arrival = remember { Animatable(0f) }
    LaunchedEffect(Unit) { arrival.animateTo(1f, tween(320, easing = FastOutSlowInEasing)) }
    val state = controller.state
    val notes = state.notebook
    Box(
        Modifier.at(RAIL, 0f).size((width - RAIL).dp, height.dp).graphicsLayer { alpha = arrival.value }
            .background(Ink.Line.copy(alpha = 0.55f)).clickable(interactionSource = null, indication = null) {},
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier.graphicsLayer { translationY = (1 - arrival.value) * 40 * density }.panel().padding(horizontal = 28.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Say("Dans la famille…, je voudrais…", 30, color = Ink.Line)
            Say("Clique sur la carte à lui demander. Si elle l'a, elle te la donne et tu redemandes.", 17, color = Ink.Line.copy(alpha = 0.8f))
            for (family in Family.entries) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.width(118.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Say(Words.family(family).replaceFirstChar(Char::uppercase), 20, color = family.color)
                    if (family in notes.betrayed) Say("elle en a", 14, Modifier.paper(Ink.Gold, 7).padding(horizontal = 8.dp, vertical = 2.dp), Ink.Line)
                }
                for (age in BABY..ELDER) Cell(controller, Member(family, age))
            }
            Say("Cachet rouge : prise par la Dame. Grise : elle ne l'a pas. Pâle : impossible à demander.", 15, color = Ink.Line.copy(alpha = 0.7f))
        }
    }
}

@Composable
private fun Cell(controller: FamilyController, who: Member) {
    val state = controller.state
    val notes = state.notebook
    val askable = controller.game.canAsk(state, who)
    val known = who in state.known
    val interactions = remember { MutableInteractionSource() }
    val hovered by interactions.collectIsHoveredAsState()
    val alpha = when {
        known -> 0.18f
        !askable -> 0.4f
        who in notes.lacking -> 0.55f
        else -> 1f
    }
    Box(
        Modifier.size(CELL_W.dp, CELL_H.dp).hoverable(interactions, askable)
            .clickable(interactions, indication = null, enabled = askable) { controller.ask(who) }
            .graphicsLayer { translationY = if (hovered && askable) -4 * density else 0f },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            picture(FamilyArt.face(who), if (who in notes.lacking && !known) androidx.compose.ui.graphics.ColorFilter.lighting(Color(0xFF9A9AA8), Color.Black) else null)
            if (alpha < 1f) drawRect(Ink.Paper.copy(alpha = (1 - alpha) * 0.85f))
            if (controller.suggested == who) glow(Ink.Gold)
            else if (hovered && askable) glow(Ink.Paper)
            if (who in notes.held) seal(Offset(size.width * 0.5f, size.height * 0.5f), 15.dp.toPx())
        }
    }
}
