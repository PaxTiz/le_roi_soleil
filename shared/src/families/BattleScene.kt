package solitaire.app.families

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import solitaire.app.Voice
import solitaire.app.journey.stage
import solitaire.app.kit.ButtonSize
import solitaire.app.kit.Ink
import solitaire.app.kit.InkButton
import solitaire.app.kit.LocalBleed
import solitaire.app.kit.Say
import solitaire.app.kit.at
import solitaire.app.kit.panel
import solitaire.app.kit.paper
import solitaire.app.onPoint
import solitaire.engine.families.Battle
import solitaire.engine.families.Family
import solitaire.engine.families.GRANDPARENT
import solitaire.engine.families.Member
import solitaire.engine.families.Outcome
import solitaire.engine.families.TableState.Companion.LANES
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos

private const val EDGE = 296f
private const val W = 118f
private const val H = 161f
private const val LANE_STEP = 235f

/** La bataille en trois manches : le Valet annonce trois cartes et ment sur une seule. */
@Composable
fun BattleScene(controller: FamilyController, width: Float, height: Float) {
    val verdict = controller.verdict
    val battle = verdict?.battle ?: controller.state.battle ?: return
    val arrival = remember { Animatable(0f) }
    LaunchedEffect(Unit) { arrival.animateTo(1f, tween(420, easing = FastOutSlowInEasing)) }
    LaunchedEffect(verdict) {
        if (verdict != null) repeat(LANES + 1) {
            delay(if (it == 0) 350 else 850)
            controller.unveilNext()
        }
    }
    var pointed: Member? by remember { mutableStateOf(null) }
    val center = width / 2
    fun laneX(lane: Int) = center + (lane - 1) * LANE_STEP - W / 2

    Box(Modifier.fillMaxSize().graphicsLayer { alpha = arrival.value }.clickable(interactionSource = null, indication = null) {}) {
        Wall()
        val valetY = EDGE - 300 + (1 - arrival.value) * 180
        val typing = rememberTyping(if (controller.unveiled > LANES) controller.speech else "${Words.claims(battle.claims)} ${controller.speech}", Voice.Valet)
        Valet(controller.mood, 246f, 300f, Modifier.at(center - 123, valetY), talking = !typing.done)
        Box(Modifier.at(0f, EDGE).fillMaxSize().drawBehind {
            drawRect(Brush.radialGradient(listOf(Ink.Table, Ink.Night), center = Offset(size.width / 2, 120.dp.toPx()), radius = size.width * 0.6f))
            stage(Offset.Zero) { TableTop.edge(it, width, -10f) }
        })

        Bubble(typing, center)
        Known(controller, width)

        for (lane in 0 until LANES) {
            ValetCard(controller, battle, lane, laneX(lane))
            Claim(controller, battle, lane, laneX(lane) + W / 2)
            val mine = controller.lanes[lane]
            Box(Modifier.at(laneX(lane), 536f).size(W.dp, H.dp).drawBehind {
                drawRoundRect(Ink.Line.copy(alpha = 0.35f), cornerRadius = CornerRadius(8.dp.toPx()))
            }, contentAlignment = Alignment.Center) {
                if (mine == null) Say("Ta carte ${lane + 1}", 16, color = Ink.Paper.copy(alpha = 0.7f)) else {
                    // Un proche a pu prendre la place du bébé.
                    val fighter = verdict?.takeIf { controller.unveiled > lane }?.ended?.lanes?.get(lane)?.mine ?: mine
                    Fighter(controller, mine, fighter, 0f, 0f) { pointed = it }
                }
            }
        }

        if (verdict == null) {
            val hand = controller.state.fighters.filter { it !in controller.lanes }
            val start = center - (hand.size * (W + 14) - 14) / 2
            hand.forEachIndexed { i, who -> Fighter(controller, who, who, start + i * (W + 14), height - 74) { pointed = it } }
        }
        Advice(controller, pointed, width)
        Decision(controller, width)
    }
}

/** Un salon lambrissé : de grands panneaux moulurés, la lumière au centre. */
@Composable
private fun Wall() {
    val bleed = LocalBleed.current
    // Le mur va jusqu'aux bords de la fenêtre, avec le pilastre des tables ; les panneaux du salon restent dans le jeu.
    Canvas(Modifier.fillMaxSize().paneling(bleed)) { salon(size, 1.dp.toPx(), EDGE.dp.toPx()) }
}

private fun DrawScope.salon(size: Size, u: Float, edge: Float) {
    val side = (size.width - 380 * u) / 4
    for ((x, w) in listOf(0f to side, side to side, 2 * side to 380 * u, 2 * side + 380 * u to side, 3 * side + 380 * u to side)) {
        val at = Offset(x + 14 * u, 34 * u)
        val box = Size(w - 28 * u, edge)
        drawRoundRect(Ink.WallLight, at, box, CornerRadius(5 * u))
        drawRoundRect(Ink.Gilt.copy(alpha = 0.5f), at, box, CornerRadius(5 * u), style = Stroke(2.5f * u))
        drawRoundRect(Ink.Gilt.copy(alpha = 0.25f), at + Offset(9 * u, 9 * u), Size(box.width - 18 * u, box.height), CornerRadius(3 * u), style = Stroke(1.5f * u))
    }
    // La corniche.
    drawRect(Ink.Wall, size = Size(size.width, 20 * u))
    drawRect(Ink.Gilt.copy(alpha = 0.6f), Offset(0f, 18 * u), Size(size.width, 3 * u))
    val light = Path().apply {
        moveTo(size.width * 0.38f, 0f); lineTo(size.width * 0.62f, 0f); lineTo(size.width * 0.8f, edge); lineTo(size.width * 0.2f, edge); close()
    }
    drawPath(light, Color(0xFFF2C56A).copy(alpha = 0.12f))
}

@Composable
private fun Bubble(typing: Typing, center: Float) {
    Box(Modifier.at(36f, 52f).width((center - 36 - 150).dp).drawBehind {
        val y = minOf(44.dp.toPx(), size.height / 2 - 13.dp.toPx())
        val tail = Path().apply { moveTo(size.width - 4.dp.toPx(), y); lineTo(size.width + 26.dp.toPx(), y + 14.dp.toPx()); lineTo(size.width - 4.dp.toPx(), y + 26.dp.toPx()); close() }
        drawPath(tail, Ink.Paper)
        drawPath(tail, Ink.Line, style = Stroke(3.dp.toPx()))
    }.paper(radius = 18).padding(horizontal = 20.dp, vertical = 14.dp)) { Speech(typing, 21) }
}

/** Aide-mémoire : les 24 cartes, en couleur quand on sait où elles sont. Une annonce en couleur est donc un mensonge. */
@Composable
private fun Known(controller: FamilyController, width: Float) {
    val hidden = controller.state.hidden.toSet()
    Column(Modifier.at(width - 316, 40f).width(280.dp).background(Ink.Line.copy(alpha = 0.9f), RoundedCornerShape(14.dp)).padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Say("En couleur : ce que tu vois", 15)
        for (family in Family.entries) Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            for (who in Member.all.filter { it.family == family }) {
                val seen = who !in hidden
                Box(
                    Modifier.size(38.dp).background(if (seen) family.color else Color.Transparent, RoundedCornerShape(7.dp))
                        .border(2.dp, family.color.copy(alpha = if (seen) 1f else 0.55f), RoundedCornerShape(7.dp)),
                    contentAlignment = Alignment.Center,
                ) { Say(who.age.toString(), 20, color = Ink.Paper.copy(alpha = if (seen) 1f else 0.35f)) }
            }
        }
    }
}

@Composable
private fun ValetCard(controller: FamilyController, battle: Battle, lane: Int, x: Float) {
    val open = controller.unveiled > lane || lane in battle.peeked
    val flip by animateFloatAsState(if (open) 1f else 0f, tween(300))
    val choosing = controller.peeker != null
    Box(Modifier.at(x, 322f).size(W.dp, H.dp).clickable(interactionSource = null, indication = null) { controller.touchValetCard(lane) }) {
        Canvas(Modifier.fillMaxSize().graphicsLayer { scaleX = abs(cos(flip * PI.toFloat())).coerceAtLeast(0.03f) }) {
            drawRoundRect(Color.Black.copy(alpha = 0.3f), Offset(0f, 5.dp.toPx()), size, CornerRadius(8.dp.toPx()))
            if (choosing) glow(Ink.Gold)
            picture(if (flip > 0.5f) FamilyArt.face(battle.cards[lane]) else FamilyArt.back)
        }
        if (controller.verdict == null && !choosing) {
            val accused = controller.accused == lane
            InkButton("Menteur !", Modifier.at(-4f, 116f).width(126.dp).rotate(if (accused) -5f else 0f), size = ButtonSize.Small, fill = if (accused) Ink.Gold else null) { controller.accuse(lane) }
        } else if (controller.unveiled > lane && battle.lie == lane) {
            Say("Mensonge !", 17, Modifier.at(-2f, 66f).rotate(-9f).paper(Ink.Gold, 8).padding(horizontal = 9.dp, vertical = 3.dp), Ink.Line)
        }
    }
}

/** L'annonce du Valet, remplacée par le résultat une fois la manche dévoilée. */
@Composable
private fun Claim(controller: FamilyController, battle: Battle, lane: Int, center: Float) {
    val claim = battle.claims[lane]
    val outcome = controller.verdict?.takeIf { controller.unveiled > lane }?.ended?.lanes?.get(lane)?.outcome
    if (outcome == null) return Row(
        // Le chiffre, l'âge et le symbole : la famille se lit à la couleur et à la silhouette, comme sur les cartes.
        Modifier.at(center - 111, 488f).size(222.dp, 42.dp).paper(claim.family.color, 12).padding(horizontal = 12.dp),
        Arrangement.SpaceBetween, Alignment.CenterVertically,
    ) {
        Say(claim.age.toString(), 28)
        Say(Words.age(claim.age), 19)
        Canvas(Modifier.size(32.dp)) { stage(Offset(16f, 15f)) { it.at(0f, 0f, .6f) { it.symbol(claim.family, Ink.Paper.toArgb()) } } }
    }
    val (text, fill) = when (outcome) {
        Outcome.Win -> "Manche gagnée" to Ink.Good
        Outcome.Tie -> "Manche nulle" to Color(0xFF7C7689)
        Outcome.Loss -> "Manche perdue" to Ink.Bad
    }
    Box(Modifier.at(center - 111, 488f).size(222.dp, 42.dp).paper(fill, 12), contentAlignment = Alignment.Center) { Say(text, 19) }
}

@Composable
private fun Fighter(controller: FamilyController, who: Member, shown: Member, x: Float, y: Float, point: (Member?) -> Unit) {
    val usable = controller.canUseInBattle(who)
    val active = controller.fightingSkill == who || controller.peeker == who
    Box(
        Modifier.at(x, y).size(W.dp, H.dp)
            .onPoint(usable, leave = { point(null) }, hold = { controller.study(shown) }) { point(who) }
            .clickable(interactionSource = null, indication = null) { controller.toggleFighter(who) },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawRoundRect(Color.Black.copy(alpha = 0.3f), Offset(0f, 5.dp.toPx()), size, CornerRadius(8.dp.toPx()))
            if (active) glow(Ink.Gold)
            picture(FamilyArt.face(shown))
        }
        // Une compétence ne sert que sur une carte engagée, sauf celle du grand-parent, qui regarde avant.
        if (usable && (who in controller.lanes || who.age == GRANDPARENT)) {
            Canvas(Modifier.at(W * 0.52f - 17, 4f).size(34.dp).clickable(interactionSource = null, indication = null) { controller.toggleFightingSkill(who) }) {
                bolt(Offset(size.width / 2, size.height / 2), 13.dp.toPx(), lit = active)
            }
        }
    }
}

@Composable
private fun Advice(controller: FamilyController, pointed: Member?, width: Float) {
    val subject = controller.peeker ?: controller.fightingSkill ?: pointed?.takeIf { controller.canUseInBattle(it) }
    val text = when {
        controller.verdict != null -> return
        subject != null -> Words.fightingSkill(subject.age)
        !controller.readyToFight -> "Clique sur trois de tes cartes, en bas, pour les placer dans l'ordre."
        else -> "Si une annonce te paraît fausse, crie « Menteur ! ». Juste : manche gagnée. Raté : manche perdue."
    }
    Column(Modifier.at(24f, 336f).width((width / 2 - 24 - LANE_STEP - 112 - 14).dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Say("Bataille", 30)
        Say("La carte la plus âgée gagne la manche. Une seule annonce est fausse.", 17, color = Ink.Paper.copy(alpha = 0.85f))
        Say(text, 17, Modifier.paper().padding(horizontal = 14.dp, vertical = 10.dp), Ink.Line)
    }
}

/** Le bouton pour se battre, puis l'issue et ses conséquences. */
@Composable
private fun Decision(controller: FamilyController, width: Float) {
    val ended = controller.verdict?.ended
    val left = width / 2 + LANE_STEP + 112 + 14
    Column(Modifier.at(left, 336f).width((width - left - 24).dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (ended == null) {
            Box(Modifier.height(200.dp))
            InkButton("Se battre", Modifier.fillMaxWidth(), "Entrée", primary = true, enabled = controller.readyToFight, size = ButtonSize.Large) { controller.fight() }
        } else if (controller.unveiled > LANES) {
            Column(Modifier.fillMaxWidth().panel(14).padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val title = when (ended.outcome) { Outcome.Win -> "Gagné !"; Outcome.Tie -> "Égalité"; Outcome.Loss -> "Perdu" }
                val effect = when (ended.outcome) {
                    Outcome.Win -> "Tu gagnes un passe-droit." + if (controller.state.hostages.isNotEmpty()) " Ton otage revient." else ""
                    Outcome.Tie -> "Personne ne gagne rien."
                    Outcome.Loss -> "Le Valet garde ton ${Words.name(ended.hostage!!)} en otage."
                }
                Say(title, 30, color = Ink.Line)
                Say(effect, 18, color = Ink.Line)
            }
            InkButton("Continuer", Modifier.fillMaxWidth(), "Entrée", primary = true, size = ButtonSize.Large) { controller.closeVerdict() }
        }
    }
}
