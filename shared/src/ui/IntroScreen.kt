package solitaire.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import solitaire.app.GameController
import solitaire.app.Sfx
import solitaire.app.families.LocalBleed
import solitaire.app.families.FamilyArt
import solitaire.app.families.Ink
import solitaire.app.families.MIN_HEIGHT
import solitaire.app.families.MIN_WIDTH
import solitaire.app.families.Say
import solitaire.app.families.at
import solitaire.app.journey.FrontStage
import solitaire.app.journey.Glow
import solitaire.app.journey.Pen
import solitaire.app.journey.Show
import solitaire.app.journey.stage
import solitaire.app.journey.svg
import solitaire.engine.families.Member
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt

/** Une carte du château, et sa taille. */
private const val CARD_W = 90f
private const val CARD_H = 126f

/** L'inclinaison des cartes appuyées deux à deux, en degrés. */
private const val LEAN = 16f

/** Le château se monte carte par carte… */
private const val BUILD = .35f
private const val EVERY = .095f
private const val FLIGHT = .34f

/** … puis la main du Valet vient en tirer une, et tout s'écroule. */
private const val REACH = 2.85f
private const val PULL = 3.15f
private const val LEAVE = 3.45f
private const val COLLAPSE = 3.65f
private const val GRAVITY = 2600f

/** Le titre tombe sur les ruines, la salle s'éclaire, et le menu prend le relais. */
private const val TITLE = 4.35f
private const val TITLE_FALL = .4f
const val INTRO_LENGTH = 5.6f

private val SPOT = Glow(0xFFFFE9B8.toInt(), 0f to .5f, .6f to .2f, 1f to 0f)
private val SUN = Glow(0xFFFFD36A.toInt(), 0f to .7f, .5f to .25f, 1f to 0f)

private const val GLOVE = 0xFFF6EEDB.toInt()
private const val SLEEVE = 0xFF34508F.toInt()
private const val CUFF = 0xFFA83A30.toInt()
private const val BRAID = 0xFFE6A92F.toInt()
private const val EDGE_BACK = 0xFF8F2F3C.toInt()

/** Une carte du château : où elle se pose, penchée ou à plat, à quel étage, et quel portrait elle montre. */
private class Slot(val x: Float, val y: Float, val turn: Float, val flat: Boolean, val level: Int, val order: Int) {
    val face = (order * 7) % 24

    // Chaque carte tombe à sa façon, mais toujours pareil d'une fois sur l'autre.
    private val seed = sin(order * 12.9898f + 1f) * 43758.547f
    fun noise(k: Int) = ((seed * (k + 1)) % 1f + 1f) % 1f
}

/** Les 24 cartes en trois étages : quatre, trois puis deux paires appuyées, et des cartes à plat entre les étages. */
private fun castle(floor: Float): List<Slot> {
    val lean = LEAN * PI.toFloat() / 180
    val spread = CARD_H / 2 * sin(lean)
    val step = 2 * spread + CARD_W * cos(lean) + 8
    val storey = CARD_H * cos(lean) + 8
    val slots = ArrayList<Slot>()
    for (level in 0 until 3) {
        val pairs = 4 - level
        val y = floor - level * storey - CARD_H * cos(lean) / 2
        for (i in 0 until pairs) {
            val x = 620 + (i - (pairs - 1) / 2f) * step
            slots += Slot(x - spread, y, LEAN, false, level, slots.size)
            slots += Slot(x + spread, y, -LEAN, false, level, slots.size)
        }
        val top = floor - level * storey - CARD_H * cos(lean) - 4
        for (i in 0 until pairs - 1) slots += Slot(620 + (i - (pairs - 2) / 2f) * step, top, 0f, true, level, slots.size)
    }
    return slots
}

/** La carte que tire le Valet : celle de droite, au rez-de-chaussée. */
private const val PULLED = 7

/**
 * L'écran de lancement : sur le devant de la scène, les 24 cartes des familles montent en château. La main gantée du
 * Valet en tire une, tout s'écroule, et le titre tombe sur les ruines. La dernière image est celle du menu : il n'y a
 * pas de coupure. Un clic ou une touche le passe.
 */
@Composable
fun IntroScreen(controller: GameController) {
    // Les images de la table, déjà prêtes pour elle ensuite.
    val faces = remember { Member.all.map(FamilyArt::face) }
    val back = remember { FamilyArt.back }
    var time by remember { mutableFloatStateOf(0f) }
    val show = remember { Show().apply { curtain = 1f } }
    // Décodées à leur premier affichage, les cartes du menu le feraient sursauter.
    LaunchedEffect(Unit) { withContext(Dispatchers.Default) { MenuArt.warmUp() } }
    LaunchedEffect(Unit) {
        val start = withFrameNanos { it }
        val cues = ArrayList<Pair<Float, Sfx>>()
        for (k in 0 until 24) cues += BUILD + k * EVERY + FLIGHT to Sfx.Place
        cues += PULL to Sfx.Draw
        cues += COLLAPSE to Sfx.Fall
        cues += COLLAPSE + .42f to Sfx.Thud
        cues += TITLE + TITLE_FALL to Sfx.Thud
        cues.sortBy { it.first }
        while (time < INTRO_LENGTH) {
            time = (withFrameNanos { it } - start) / 1e9f
            while (cues.isNotEmpty() && time >= cues.first().first) controller.sound.play(cues.removeAt(0).second)
            // Les ruines, puis le titre, font trembler le bas du rideau.
            val thud = listOf(COLLAPSE + .42f, TITLE + TITLE_FALL).lastOrNull { time >= it }
            show.shake = if (thud != null && time - thud < .6f) 1 - (time - thud) / .6f else 0f
        }
        controller.endIntro()
    }
    BoxWithConstraints(Modifier.fillMaxSize().clickable(interactionSource = null, indication = null) { controller.endIntro() }) {
        val scale = minOf(constraints.maxWidth / MIN_WIDTH, constraints.maxHeight / MIN_HEIGHT)
        val margin = Offset((constraints.maxWidth / scale - MIN_WIDTH) / 2, (constraints.maxHeight / scale - MIN_HEIGHT) / 2)
        val reach = margin + (LocalBleed.current / scale).across
        val drop = titleDrop(time)
        val floor = remember { FrontStage.floor(0f, -.5f).y - 4 }
        val slots = remember { castle(floor) }
        CompositionLocalProvider(LocalDensity provides Density(scale, 1f)) {
            Canvas(Modifier.fillMaxSize().graphicsLayer()) {
                stage(margin) { pen ->
                    FrontStage.draw(pen, show, 1f, reach.x, reach.y, crest = 601f)
                    pen.sunrise(time)
                    if (drop > -400f) pen.at(0f, drop) { pen.ribbon() }
                    pen.dim(time)
                    pen.house(time, slots, faces, back, floor, reach)
                }
            }
            Box(Modifier.at(margin.x + 270f, margin.y + 134f + drop).width(700.dp).alpha(if (drop > -400f) 1f else 0f), contentAlignment = Alignment.Center) {
                Say(GAME_NAME, 50, color = Ink.Line)
            }
        }
    }
}

private fun smooth(t: Float) = t.coerceIn(0f, 1f).let { it * it * (3 - 2 * it) }

/** De combien le titre est encore au-dessus de sa place : il tombe, rebondit un peu, puis s'arrête. */
private fun titleDrop(time: Float): Float {
    val t = time - TITLE
    if (t < 0f) return -1000f
    if (t < TITLE_FALL) return -360f * (1 - t / TITLE_FALL).let { it * it }
    val after = t - TITLE_FALL
    return -16f * exp(-after * 6f) * sin(after * 16f)
}

/** La salle reste dans la pénombre pendant la construction, et s'éclaire quand le titre arrive. */
private fun Pen.dim(time: Float) {
    val dark = (.92f - .22f * smooth(time / .4f)) * (1 - smooth((time - TITLE) / .9f))
    if (dark > 0f) flood(0xFF07040B.toInt(), dark)
}

/** Le soleil du rideau s'éclaire quand le titre arrive devant lui. */
private fun Pen.sunrise(time: Float) {
    val t = time - TITLE - TITLE_FALL
    if (t < 0f) return
    glow(620f, 168f, 330f, 220f, SUN, .9f * exp(-t * 1.6f))
}

private fun Pen.house(time: Float, slots: List<Slot>, faces: List<ImageBitmap>, back: ImageBitmap, floor: Float, margin: Offset) {
    // Le rond de lumière sur le château, qui se fond dans la salle éclairée.
    val spot = smooth(time / .4f) * (1 - smooth((time - TITLE) / .9f))
    glow(620f, floor - 190, 440f, 320f, SPOT, .8f * spot)
    // Les cartes tombées s'effacent pendant que le menu arrive.
    val fade = 1 - smooth((time - TITLE - .3f) / .8f)
    if (fade <= 0f) return
    val trembling = if (time in LEAVE..COLLAPSE) sin(time * 90f) * 2f * ((time - LEAVE) / (COLLAPSE - LEAVE)) else 0f
    for (slot in slots) {
        val arrive = BUILD + slot.order * EVERY
        if (time < arrive) continue
        var x = slot.x
        var y = slot.y
        var turn = slot.turn + trembling
        val flying = ((time - arrive) / FLIGHT).coerceAtMost(1f)
        if (flying < 1f) {
            // Elle arrive d'en haut, d'un côté ou de l'autre, en tournant sur elle-même.
            val side = if (slot.noise(0) < .5f) -1f else 1f
            val ease = 1 - (1 - flying).let { it * it * it }
            x += side * (260f + 200f * slot.noise(1)) * (1 - ease)
            y -= (560f + 120f * slot.noise(2)) * (1 - ease)
            turn += side * 220f * (1 - ease)
        }
        if (slot.order == PULLED) {
            x += smooth((time - PULL) / (LEAVE - PULL)) * 150f + smooth((time - LEAVE) / .4f) * (700f + margin.x)
        } else {
            val t = time - COLLAPSE - (2 - slot.level) * .04f - slot.noise(3) * .05f
            if (t > 0f) {
                val fall = fall(slot, t, floor)
                x += fall.x
                y += fall.y
                turn = fall.turn
            }
        }
        card(slot, x, y, turn, faces[slot.face], back, fade)
    }
    if (time in REACH..(LEAVE + .4f)) hand(time, slots[PULLED], margin)
}

private class Fall(val x: Float, val y: Float, val turn: Float)

/** Une carte qui tombe : la gravité, un peu de dérive vers l'extérieur, et elle finit couchée sur la rampe. */
private fun fall(slot: Slot, t: Float, floor: Float): Fall {
    val outward = if (slot.x < 620) -1f else 1f
    val drift = outward * (40f + 120f * slot.noise(4) + abs(slot.x - 620f) * .3f)
    val spin = (slot.noise(5) - .5f) * 520f
    val rest = (slot.noise(6) - .5f) * 50f + if (slot.noise(7) < .5f) 90f else -90f
    // Elle se couche à peu près à son épaisseur au-dessus des planches, chacune un peu plus haut que la précédente.
    val ground = floor - 10 - slot.noise(8) * 30f - slot.y
    val drop = .5f * GRAVITY * t * t
    if (drop < ground) return Fall(drift * t, drop, slot.turn + spin * t)
    val landed = sqrt(2 * ground / GRAVITY)
    val since = t - landed
    val bounce = -abs(sin(since * 14f)) * 18f * exp(-since * 7f)
    val turn = slot.turn + spin * landed
    return Fall(drift * landed, ground + bounce, turn + (rest - turn) * smooth(since / .25f))
}

private fun Pen.card(slot: Slot, x: Float, y: Float, turn: Float, face: ImageBitmap, back: ImageBitmap, alpha: Float) {
    at(x, y, turn = turn) {
        if (slot.flat && abs(turn) < 1f) {
            // Posée à plat, on ne voit que sa tranche.
            shape(svg("M${-CARD_H / 2},-5 H${CARD_H / 2} V5 H${-CARD_H / 2}Z"), EDGE_BACK, 3f)
            line(svg("M${-CARD_H / 2 + 6},0 H${CARD_H / 2 - 6}"), 1.6f, BRAID)
        } else {
            picture(if (slot.flat) back else face, -CARD_W / 2, -CARD_H / 2, CARD_W, CARD_H, alpha)
        }
    }
}

/** La main gantée du Valet entre par la droite, pince la carte, et repart avec. */
private fun Pen.hand(time: Float, pulled: Slot, margin: Offset) {
    val grip = Offset(pulled.x + CARD_W * .32f, pulled.y + CARD_H * .18f)
    val come = 1 - smooth((time - REACH) / (PULL - REACH))
    val away = smooth((time - PULL) / (LEAVE - PULL)) * 150f + smooth((time - LEAVE) / .4f) * (700f + margin.x)
    at(grip.x + come * (720f + margin.x) + away, grip.y, 1.3f, turn = -8f) {
        shape(svg("M92,-30 H900 V32 H92Z"), SLEEVE, 5f)
        line(svg("M112,-30 V32 M124,-30 V32"), 4f, BRAID)
        // La dentelle de la manchette, qui dépasse de la manche.
        shape(svg("M60,-34 Q70,-42 78,-34 Q86,-42 94,-34 V36 Q86,44 78,36 Q70,44 60,36Z"), GLOVE, 4f)
        line(svg("M70,-30 V32 M84,-30 V32"), 2f, 0x55000000)
        // La paume, puis l'index et le majeur posés sur la carte, le pouce dessous.
        shape(svg("M14,14 Q-6,20 -12,30 Q-12,40 0,38 Q16,34 30,26Z"), GLOVE, 4.5f)
        shape(svg("M20,-32 Q44,-38 64,-30 V30 Q44,36 22,30 Q6,22 8,0 Q6,-22 20,-32Z"), GLOVE, 5f)
        shape(svg("M18,-28 Q-14,-34 -30,-24 Q-38,-14 -28,-8 Q-8,-10 16,-8Z"), GLOVE, 4.5f)
        shape(svg("M14,-6 Q-18,-6 -26,4 Q-30,14 -18,16 Q0,14 14,14Z"), GLOVE, 4.5f)
        line(svg("M36,-16 Q46,-14 56,-16 M36,0 H58 M36,16 Q46,14 56,16"), 2.6f)
    }
}
