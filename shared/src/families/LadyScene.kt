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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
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
import solitaire.app.kit.Ink
import solitaire.app.kit.Legible
import solitaire.app.kit.Pane
import solitaire.app.kit.Say
import solitaire.app.kit.at
import solitaire.app.kit.atMost
import solitaire.app.kit.paper
import solitaire.app.onPoint
import solitaire.engine.families.BABY
import solitaire.engine.families.ELDER
import solitaire.engine.families.Family
import solitaire.engine.families.Member
import solitaire.engine.families.TableState

private const val CELL_W = 70f
private const val CELL_H = 95f

/** La marge de la Dame : son camée, ses répliques, sa main en éventail, et les commandes. */
@Composable
internal fun LadyRail(
    controller: FamilyController,
    layout: FamilyLayout,
    height: Float,
) {
    val state = controller.state
    val margin = layout.margin
    val phone = margin.handheld != null
    Box(Modifier.at(layout.rail, 0f).width(margin.width.dp).height(height.dp)) {
        val typing = rememberTyping(controller.speech, Voice.Lady)
        val k = margin.figure
        Lady(controller.mood, 184 * k, 224 * k, Modifier.at(margin.niche + 33 * k, 26 * k), talking = !typing.done)
        Canvas(Modifier.fillMaxSize()) { stage(Offset(-layout.rail, 0f)) { TableTop.ledge(it, layout) } }
        val cards = state.patience
        Say(
            when {
                state.over -> ""
                state.asking -> "À toi de demander"
                state.imposed -> "Elle se taira la prochaine fois"
                cards == 1 -> "Elle joue à la prochaine carte"
                else -> "Elle joue dans $cards cartes"
            },
            17,
            Modifier.at(14f, if (phone) 260f else 392f).width((margin.width - 28).dp),
            if (cards == 1 || state.asking) Ink.Gold else Ink.Paper,
            TextAlign.Center,
            fit = true,
        )
        // Le compte de sa main : à huit, elle a gagné.
        val full = TableState.FULL_HAND
        Box(Modifier.at(14f, if (phone) 452f else 530f).width((margin.width - 28).dp), contentAlignment = Alignment.Center) {
            Say(
                "Sa main : ${state.hand.size} sur $full",
                16,
                Modifier.paper(if (state.hand.size >= full - 2) Ink.Bad else Ink.PaperSoft, 7).padding(horizontal = 11.dp, vertical = 3.dp),
                if (state.hand.size >= full - 2) Ink.Paper else Ink.Line,
            )
        }
        Commands(controller, margin, passAt = 560f)
        Utterance(controller, typing, margin, at = 272f)
    }
}

/**
 * « Dans la famille…, je voudrais… » : les 24 cartes en grille, une famille par ligne. On clique sur celle qu'on lui
 * demande. Le carnet y note ce qui s'est dit : un cachet sur les cartes qu'elle nous a prises, du gris sur celles
 * qu'elle n'avait pas depuis sa dernière pioche, et les familles dans lesquelles elle a demandé.
 */
@Composable
internal fun AskScene(
    controller: FamilyController,
    layout: FamilyLayout,
    width: Float,
    height: Float,
) = Legible(layout.margin.handheld) {
    val rail = layout.margin.width
    // Sur téléphone, des cartes assez grandes pour le doigt.
    val size = if (layout.margin.handheld == null) 1f else 1.1f
    val gap = if (size == 1f) 8f else 16f
    // Assez large pour « Marionnette » d'un seul tenant.
    val label = if (size == 1f) 138f else 175f
    val arrival = remember { Animatable(0f) }
    LaunchedEffect(Unit) { arrival.animateTo(1f, tween(320, easing = FastOutSlowInEasing)) }
    val state = controller.state
    val notes = state.notebook
    Box(
        Modifier
            .at(if (layout.margin.right) 0f else rail, 0f)
            .size((width - rail).dp, height.dp)
            .graphicsLayer { alpha = arrival.value }
            .background(Ink.Line.copy(alpha = 0.55f))
            .clickable(interactionSource = null, indication = null) {},
        contentAlignment = Alignment.Center,
    ) {
        // Tout se compare d'un coup d'œil : ce panneau-là prend la hauteur qu'il lui faut, et ne défile qu'en dernier recours.
        Pane(
            Modifier.graphicsLayer { translationY = (1 - arrival.value) * 40 * density }.width((56 + label + 6 * (CELL_W * size + gap)).dp).atMost(.97f),
            PaddingValues(horizontal = 28.dp, vertical = 22.dp),
            if (size == 1f) 9.dp else 12.dp,
            head = { Say("Dans la famille…, je voudrais…", 30, color = Ink.Line) },
        ) {
            Say("Choisis la carte à lui demander. Si elle l'a, elle te la donne et tu redemandes.", 17, color = Ink.Line.copy(alpha = 0.8f))
            for (family in Family.entries) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(gap.dp)) {
                    Column(Modifier.width(label.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Say(Words.family(family).replaceFirstChar(Char::uppercase), 20, color = family.color)
                        if (family in notes.betrayed) Say("elle en a", 14, Modifier.paper(Ink.Gold, 7).padding(horizontal = 8.dp, vertical = 2.dp), Ink.Line)
                    }
                    for (age in BABY..ELDER) Cell(controller, Member(family, age), size)
                }
            }
            Say("Cachet rouge : prise par la Dame. Grise : elle ne l'a pas. Pâle : impossible à demander.", 15, color = Ink.Line.copy(alpha = 0.7f))
        }
    }
}

@Composable
private fun Cell(
    controller: FamilyController,
    who: Member,
    size: Float,
) {
    val state = controller.state
    val notes = state.notebook
    val askable = controller.game.canAsk(state, who)
    val known = who in state.known
    val interactions = remember { MutableInteractionSource() }
    val hovered by interactions.collectIsHoveredAsState()
    val alpha =
        when {
            known -> 0.18f
            !askable -> 0.4f
            who in notes.lacking -> 0.55f
            else -> 1f
        }
    Box(
        Modifier
            .size((CELL_W * size).dp, (CELL_H * size).dp)
            .hoverable(interactions, askable)
            .onPoint(hold = { controller.study(who) }) {}
            .clickable(interactions, indication = null, enabled = askable) { controller.ask(who) }
            .graphicsLayer { translationY = if (hovered && askable) -4 * density else 0f },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            picture(
                FamilyArt.face(who),
                if (who in notes.lacking && !known) {
                    androidx.compose.ui.graphics.ColorFilter
                        .lighting(Color(0xFF9A9AA8), Color.Black)
                } else {
                    null
                },
            )
            if (alpha < 1f) drawRect(Ink.Paper.copy(alpha = (1 - alpha) * 0.85f))
            if (controller.suggested == who) {
                glow(Ink.Gold)
            } else if (hovered && askable) {
                glow(Ink.Paper)
            }
            if (who in notes.held) seal(center, 15.dp.toPx())
        }
    }
}
