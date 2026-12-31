package solitaire.app.families

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.runtime.produceState
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.unit.IntSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import solitaire.app.Touch
import solitaire.app.Voice
import solitaire.app.awaitTouch
import solitaire.app.isFinger
import solitaire.app.journey.stage
import solitaire.engine.families.Action
import solitaire.engine.families.BABY
import solitaire.engine.families.Camp
import solitaire.engine.families.Family
import solitaire.engine.families.Member
import solitaire.engine.families.Rival
import solitaire.engine.families.TableState
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos

private const val DRAG_THRESHOLD = 5f

/** La table des familles. Tout s'y mesure dans une unité fixe, agrandie pour remplir la fenêtre. */
@Composable
fun FamilyScreen(controller: FamilyController) {
    val bleed = LocalBleed.current
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val scale = minOf(constraints.maxWidth / MIN_WIDTH, constraints.maxHeight / MIN_HEIGHT)
        val width = constraints.maxWidth / scale
        val height = constraints.maxHeight / scale
        // La table prend toute la hauteur, son bois passe sous la barre d'accueil ; ce qui se touche reste au-dessus.
        val reach = height - bleed.floor / scale
        CompositionLocalProvider(LocalDensity provides Density(scale, 1f)) {
            Box(Modifier.fillMaxSize()) {
                val layout = remember(controller.shown, width, height) { FamilyLayout(controller.shown, width, height) }
                // Le plateau ne dépend que de la taille de la fenêtre : il ne se redessine pas à chaque coup.
                val board = remember(controller.shown.columns.size, width, height) { layout }
                // En image, faite hors du fil principal ; tracé, le temps qu'elle soit prête. Le rebord est aussi redessiné
                // par-dessus le maître des lieux, plus loin.
                val plate by produceState(TableTop.ready(board, scale), board, scale) {
                    value = TableTop.ready(board, scale) ?: withContext(Dispatchers.Default) { TableTop.image(board, scale) }
                }
                Canvas(Modifier.fillMaxSize().paneling(bleed).graphicsLayer()) {
                    plate?.let { image -> stage(Offset.Zero) { it.picture(image, 0f, 0f, board.width, board.height) } } ?: tableTop(board)
                }
                Table(controller, layout, scale)
                Rail(controller, layout, reach)
                InfoLine(controller, layout, width, reach)
                if (controller.inBattle) BattleScene(controller, width, reach)
                if (controller.state.asking && !controller.state.over) AskScene(controller, layout, width, height)
                if (controller.state.over && !controller.inBattle) TheEnd(controller)
                if (controller.rulesOpen) Rules(controller)
            }
        }
    }
}

@Composable
private fun Table(controller: FamilyController, layout: FamilyLayout, scale: Float) {
    val current by rememberUpdatedState(layout)
    Box(
        Modifier.fillMaxSize()
            .pointerInput(controller, scale) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    val start = down.position / scale
                    // La souris a déjà vu l'aide en survolant : elle agit dès l'appui. Un doigt peut encore vouloir se renseigner.
                    var dragging = false
                    val card = if (!down.isFinger) controller.press(current, start) else {
                        val touch = try {
                            awaitTouch(down) { controller.consult(current, start) }
                        } finally {
                            controller.leaveTable()
                        }
                        if (touch == Touch.Tap) controller.press(current, start)?.let(controller::tap)
                        dragging = touch == Touch.Drag
                        if (dragging) controller.grab(current, start)?.also(controller::lift) else null
                    }
                    if (card == null) return@awaitEachGesture
                    var last = start
                    while (true) {
                        val change = awaitPointerEvent().changes.first { it.id == down.id }
                        val point = change.position / scale
                        if (!dragging && (point - start).getDistance() > DRAG_THRESHOLD) {
                            dragging = true
                            controller.lift(card)
                        }
                        if (dragging) controller.drag(point - last)
                        last = point
                        change.consume()
                        if (!change.pressed) break
                    }
                    if (dragging) controller.drop(current) else controller.tap(card)
                }
            }
            .pointerInput(controller, scale) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        if (event.type == PointerEventType.Exit) controller.leaveTable()
                        else if ((event.type == PointerEventType.Move || event.type == PointerEventType.Enter) && event.changes.none { it.pressed }) controller.hover(current, event.changes.first().position / scale)
                    }
                }
            },
    ) {
        Slots(controller, layout)
        for ((who, place) in layout.places) key(who) { CardView(controller, layout, who, place) }
        if (controller.canResume && controller.held == null) Expected(layout)
        Targets(controller, layout)
        for (family in Family.entries) {
            val stored = layout.state.homes.getValue(family)
            val expected = layout.state.expected(family) ?: continue
            // Un passe-droit a laissé un trou : on rappelle quelle carte est attendue.
            if (stored.isNotEmpty() && stored.last().age + 1 != expected) {
                val at = layout.home(family)
                Say("attend le $expected", 15, Modifier.at(at.x + 14, at.y + CARD_HEIGHT - 32).zIndex(900f).paper(Ink.Gold, 9).padding(horizontal = 10.dp, vertical = 3.dp), Ink.Line)
            }
        }
    }
}

@Composable
private fun Slots(controller: FamilyController, layout: FamilyLayout) {
    val state = layout.state
    val draw = when {
        state.stock.isNotEmpty() || state.over -> ""
        state.waste.isNotEmpty() -> "Retourner la défausse"
        controller.canResume && controller.game.isLegal(state, Action.Draw) -> if (controller.rival == Rival.Lady) "Défier la Dame" else "Défier le Valet"
        else -> ""
    }
    Slot(layout.stock, draw, Ink.Line, 19)
    for (family in Family.entries) Box(Modifier.at(layout.home(family).x, layout.home(family).y + 112).width(CARD_WIDTH.dp), contentAlignment = Alignment.Center) { Say("1", 46, color = Ink.Paper.copy(alpha = 0.9f)) }
    state.columns.indices.forEach { Slot(layout.column(it), if (state.over) "" else "6", Ink.Paper.copy(alpha = 0.8f), 54) }
}

/** Ce qu'attend un emplacement vide, écrit sur le plateau. */

@Composable
private fun Slot(at: Offset, text: String, color: Color, size: Int) {
    if (text.isNotEmpty()) Box(
        Modifier.at(at.x, at.y).size(CARD_WIDTH.dp, CARD_HEIGHT.dp).padding(6.dp),
        contentAlignment = Alignment.Center,
    ) { Say(text, size, color = color, align = TextAlign.Center) }
}

/** Sous chaque colonne, une étiquette aux couleurs du cadre attendu : l'âge et les deux familles possibles. */
@Composable
private fun Expected(layout: FamilyLayout) {
    layout.state.columns.forEachIndexed { index, column ->
        val top = column.lastOrNull()?.who ?: return@forEachIndexed
        if (top.age == BABY) return@forEachIndexed
        val wanted = Member.all.filter { it.follows(top) }
        val light = wanted.first().family.camp == Camp.Living
        val at = layout.places.getValue(top).at
        Row(
            Modifier.at(at.x + (CARD_WIDTH - 104) / 2, at.y + CARD_HEIGHT + 9).size(104.dp, 34.dp).paper(if (light) Ink.LightFrame else Ink.DarkFrame, 9),
            Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally), Alignment.CenterVertically,
        ) {
            Say(wanted.first().age.toString(), 23, color = if (light) Ink.Line else Ink.Paper)
            for (who in wanted) Canvas(Modifier.size(25.dp).clip(RoundedCornerShape(5.dp))) {
                drawImage(
                    FamilyArt.face(who), FamilyArt.symbolAt, FamilyArt.symbolSize,
                    dstSize = IntSize(this.size.width.toInt(), this.size.height.toInt()), filterQuality = FilterQuality.Medium,
                )
            }
        }
    }
}

/** Où peuvent aller les cartes tenues, la compétence choisie ou le coup conseillé. */
@Composable
private fun Targets(controller: FamilyController, layout: FamilyLayout) {
    val state = controller.state
    val marks = buildList {
        controller.held?.let { hand ->
            val who = hand.cards.first()
            for (spot in hand.targets) add(Triple(spot, who, if (controller.game.needsPass(state, Action.Move(who, spot))) 0.4f else 1f))
        }
        // Au survol, les mêmes places s'éclairent plus discrètement.
        controller.hovered?.takeIf { controller.held == null && !controller.passArmed }?.let { who -> for (spot in controller.targets(who)) add(Triple(spot, who, 0.55f)) }
        controller.armed?.let { who -> for (spot in controller.game.skillTargets(state, who)) add(Triple(spot, who, 1f)) }
        controller.tip?.let { tip -> tip.spot?.let { add(Triple(it, tip.cards.first(), 1f)) } }
    }
    for ((spot, who, alpha) in marks) {
        val at = layout.outline(spot, who)
        Canvas(Modifier.at(at.x, at.y).size(CARD_WIDTH.dp, CARD_HEIGHT.dp).zIndex(800f)) { glow(Ink.Gold.copy(alpha = alpha)) }
    }
    if (controller.tip?.stock == true) Canvas(Modifier.at(layout.stock.x, layout.stock.y).size(CARD_WIDTH.dp, CARD_HEIGHT.dp).zIndex(800f)) { glow(Ink.Gold) }
    LaunchedEffect(controller.tip) {
        if (controller.tip != null) {
            delay(3000)
            controller.tip = null
        }
    }
}

@Composable
private fun CardView(controller: FamilyController, layout: FamilyLayout, who: Member, place: CardPlace) {
    val hand = controller.held?.takeIf { who in it.cards }
    val position = remember { Animatable(layout.stock, Offset.VectorConverter) }
    val flip = remember { Animatable(0f) }
    val size = remember { Animatable(1f) }
    var dealt by remember { mutableIntStateOf(-1) }
    val won = layout.state.won
    val open = place.side != Side.Back

    LaunchedEffect(place.at, hand?.offset, controller.dealNumber, open, place.scale) {
        if (hand != null) {
            position.snapTo(place.at + hand.offset)
            return@LaunchedEffect
        }
        if (dealt != controller.dealNumber) {
            dealt = controller.dealNumber
            position.snapTo(layout.stock)
            flip.snapTo(0f)
            if (place.at != layout.stock) delay(120L + place.order * 22)
        } else if (won) delay(who.age * 130L + who.family.ordinal * 45)
        val move = tween<Offset>(260, easing = FastOutSlowInEasing)
        launch { size.animateTo(place.scale, tween(260)) }
        launch { flip.animateTo(if (open) 1f else 0f, tween(240)) }
        position.animateTo(place.at, move)
    }

    val state = controller.state
    val live = !state.over && open
    val asleep = live && place.scale == 1f && place.side == Side.Face && !state.awake(who)
    val ready = live && place.side == Side.Face && controller.canResume && controller.game.skillReady(state, who)
    val lit = controller.tip?.cards?.contains(who) == true || controller.armed == who
    val sealed = !state.over && who in layout.sealed
    val spied = !state.over && place.side == Side.Back && who in layout.spied
    val hovered = controller.hovered == who
    // Dans une pile, seule la carte du dessus porte une ombre.
    val casts = layout.state.columns.any { column -> column.any { it.who == who } } || hand != null ||
        who == layout.state.stock.lastOrNull() || who == layout.state.waste.lastOrNull()

    Box(
        Modifier.at(0f, 0f)
            .zIndex(if (hand != null) 2000f + place.order else if (position.isRunning) 1000f + place.order else place.order.toFloat())
            .graphicsLayer {
                translationX = position.value.x * density
                translationY = (position.value.y - if (hovered) 3f else 0f) * density
                transformOrigin = TransformOrigin(0f, 0f)
                scaleX = size.value
                scaleY = size.value
            }
            .size(CARD_WIDTH.dp, CARD_HEIGHT.dp),
    ) {
        Canvas(Modifier.fillMaxSize().graphicsLayer { scaleX = abs(cos(flip.value * PI.toFloat())).coerceAtLeast(0.03f) }) {
            val lift = if (hand != null) 12f else 4f
            if (casts) drawRoundRect(Color.Black.copy(alpha = 0.3f), Offset(0f, lift.dp.toPx()), this.size, CornerRadius(9.dp.toPx()))
            if (lit) glow(Ink.Gold)
            val dim = when {
                place.side == Side.Guessed -> ColorFilter.lighting(Color(0xFF8A8AA8), Color.Black)
                asleep -> ColorFilter.lighting(Color(0xFFB9B9C6), Color.Black)
                else -> null
            }
            picture(if (flip.value > 0.5f) FamilyArt.face(who) else FamilyArt.back, dim)
            if (ready) bolt(FamilyLayout.BADGE * density, FamilyLayout.BADGE_RADIUS * density, lit = controller.hoveredSkill == who)
            if (sealed) seal(Offset(CARD_WIDTH * 0.35f, 4f) * density, 13f * density)
            if (spied) eye(Offset(CARD_WIDTH * 0.5f, 7f) * density, density)
        }
        if (asleep) Say("zzz", 17, Modifier.at(CARD_WIDTH * 0.41f, 12f))
        if (place.side == Side.Guessed) Say("cachée", 13, Modifier.at(CARD_WIDTH * 0.33f, 16f))
    }
}

/** La marge : l'adversaire, ses menaces, et les commandes. */
@Composable
private fun Rail(controller: FamilyController, layout: FamilyLayout, height: Float) {
    if (controller.rival == Rival.Lady) return LadyRail(controller, height)
    val state = controller.state
    Box(Modifier.width(RAIL.dp).height(height.dp)) {
        // Sa bouche bouge tant que sa réplique s'écrit.
        val typing = rememberTyping(controller.speech, Voice.Valet)
        // À chaque donne, il surgit derrière le bord de la table.
        val rise = remember { Animatable(0f) }
        LaunchedEffect(controller.dealNumber) {
            rise.snapTo(0f)
            rise.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 260f))
        }
        Box(Modifier.at(32f, 0f).size(186.dp, 256.dp).clipToBounds()) { Valet(controller.mood, 186f, 226f, Modifier.at(0f, 34f + 240 * (1 - rise.value)), talking = !typing.done) }
        Canvas(Modifier.fillMaxSize()) { stage(Offset.Zero) { TableTop.ledge(it); TableTop.bars(it, layout) } }
        Speech(typing, 16, Modifier.at(18f, 276f).width(214.dp).paper().padding(horizontal = 12.dp, vertical = 9.dp), Ink.Line, TextAlign.Center)
        // Tant que la cage est vide, un écriteau dit à quoi elle sert.
        if (state.hostages.isEmpty()) Box(Modifier.at(14f, 442f).width(222.dp), contentAlignment = Alignment.Center) { Say("Otages", 16, Modifier.paper(Ink.PaperSoft, 7).padding(horizontal = 11.dp, vertical = 3.dp), Ink.Line) }
        val cards = state.patience
        Say(
            if (state.over) "" else if (state.imposed) "Il passera son tour" else if (cards == 1) "Il joue à la prochaine carte" else "Il joue dans $cards cartes",
            17, Modifier.at(14f, 368f).width(222.dp), if (cards == 1 && !state.imposed) Ink.Gold else Ink.Paper, TextAlign.Center,
        )
        if (state.passes > 0) {
            val armed = controller.passArmed
            InkButton(
                if (armed) "Choisis une carte" else if (state.passes == 1) "Passe-droit" else "Passe-droit × ${state.passes}",
                Modifier.at(22f, 535f).size(206.dp, 42.dp), if (armed) null else "P", fill = if (armed) Color.White else Ink.Gold,
            ) { controller.togglePass() }
            Canvas(Modifier.at(10f, 523f).size(30.dp)) { seal(center, 13.dp.toPx()) }
        }
        Column(Modifier.align(Alignment.BottomStart).padding(start = 22.dp, bottom = 24.dp).width(206.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            InkButton("Indice", Modifier.fillMaxWidth().height(41.dp), "H") { controller.hint() }
            InkButton("Annuler", Modifier.fillMaxWidth().height(41.dp), "Z", enabled = controller.canUndo) { controller.undo() }
            InkButton("Règles", Modifier.fillMaxWidth().height(41.dp), "R") { controller.openRules() }
            InkButton(if (controller.inJourney) "Les jardins" else "Menu", Modifier.fillMaxWidth().height(41.dp), "Échap") { controller.back() }
        }
    }
}

/** L'aide, toujours au même endroit : où va la carte survolée, et ce que fait son éclair. */
@Composable
private fun InfoLine(controller: FamilyController, layout: FamilyLayout, width: Float, height: Float) {
    val armed = controller.armed
    val pointed = controller.pointed
    val skill = controller.hoveredSkill
    val lines = when {
        controller.held != null || !controller.canResume -> return
        armed != null -> listOf("Choisis où poser cette carte.")
        controller.passArmed -> listOf(Words.PASS_READY)
        skill != null -> listOf(Words.skill(skill.age))
        controller.notice != null -> listOf(controller.notice!!)
        pointed != null -> listOfNotNull(
            Words.placement(pointed),
            Words.SEALED.takeIf { pointed in layout.sealed },
            Words.skill(pointed.age).takeIf { controller.game.skillReady(controller.state, pointed) },
        )
        else -> return
    }
    Box(Modifier.at(RAIL, height - 110).size((width - RAIL).dp, 100.dp), contentAlignment = Alignment.BottomCenter) {
        Column(Modifier.paper().padding(horizontal = 16.dp, vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            for (line in lines) Say(line, 17, color = Ink.Line)
        }
    }
}

@Composable
internal fun Veil(alpha: Float = 0.6f, onClick: () -> Unit = {}, content: @Composable () -> Unit) {
    Box(
        Modifier.fillMaxSize().bleeding(Ink.Line.copy(alpha = alpha), LocalBleed.current).clickable(interactionSource = null, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
private fun Rules(controller: FamilyController) {
    Veil(onClick = controller::closeRules) {
        Column(Modifier.width(760.dp).panel().padding(34.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
            val lady = controller.rival == Rival.Lady
            Say(if (lady) "Contre la Dame" else "Contre le Valet", 32, color = Ink.Line)
            for (rule in if (lady) LadyWords.rules(controller.game) else Words.rules(controller.game)) Say(rule, 19, color = Ink.Line)
            if (!LocalKeyboard.current) Say(Words.HOLD, 19, color = Ink.Line)
            InkButton("Compris", Modifier.align(Alignment.End).size(190.dp, 50.dp), primary = true, size = 19) { controller.closeRules() }
        }
    }
}

@Composable
private fun TheEnd(controller: FamilyController) {
    val won = controller.state.won
    var ready by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(if (won) 1700 else 700)
        ready = true
    }
    if (!ready) return
    Veil(alpha = if (won) 0.3f else 0.6f) {
        Row(Modifier.panel().padding(30.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            val lady = controller.rival == Rival.Lady
            if (lady) Lady(if (won) Mood.Angry else Mood.Laughing, 200f, 243f) else Valet(if (won) Mood.Angry else Mood.Laughing, 200f, 243f)
            Column(Modifier.width(380.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Say(if (won) (if (lady) "Plus une carte !" else "Démasqué !") else "Table perdue", 36, color = Ink.Line)
                Say(if (lady) (if (won) LadyWords.EMPTIED else LadyWords.LOST) else if (won) Words.unmasked else Words.lost, 19, color = Ink.Line)
                val tables = controller.tablesWon
                if (won) Say("En ${controller.state.moves} coups. ${if (tables == 1) "Première table gagnée !" else "$tables tables gagnées."}", 17, color = Ink.Line.copy(alpha = 0.75f))
                if (controller.inJourney) InkButton(if (won) "Continuer" else "Remonter", Modifier.fillMaxWidth().height(50.dp), primary = true, size = 19) { controller.back() }
                else InkButton("Nouvelle table", Modifier.fillMaxWidth().height(50.dp), primary = true, size = 19) { controller.startSame() }
                if (!controller.inJourney) Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    InkButton("Même donne", Modifier.weight(1f).height(46.dp)) { controller.again() }
                    InkButton("Menu", Modifier.weight(1f).height(46.dp)) { controller.back() }
                }
            }
        }
    }
}
