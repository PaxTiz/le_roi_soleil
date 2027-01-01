package solitaire.app.families

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Canvas as Sheet
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import solitaire.app.kit.LocalMotion

/** La Dame : art/dame.py. Sa Fontange monte haut, son visage est donc plus bas dans le cadre que celui du Valet. */
internal val LadyLayers = PuppetLayers("dame", Offset(468f, 524f), 2.12f)

/** Où ça pivote : le cou pour la tête, la taille pour le corps, les poings pour les cartes et l'éventail. */
private val NECK = LadyLayers.spot(8f, 70f)
private val WAIST = LadyLayers.spot(0f, 300f)
private val HAND = LadyLayers.spot(-128f, 214f)
private val FAN_HAND = LadyLayers.spot(168f, 230f)
private val LACE = LadyLayers.spot(8f, -134f)

/** L'angle de chaque carte de son éventail, comme art/dame.py les dessine. */
private val CARD_TURNS = listOf(-36f, -18f, 0f, 18f, 36f)

/** Tout ce qui bouge chez la Dame, de 0 au repos à 1 au plus fort. */
class LadyMotion internal constructor() {
    internal val blink = Animatable(0f)
    internal val glance = Animatable(0f)
    internal val brow = Animatable(0f)
    internal val tilt = Animatable(0f)
    internal val fold = Animatable(0f)
    internal val flutter = Animatable(0f)
    internal val pop = Animatable(1f)
    internal val shake = Animatable(0f)

    /** Sa colère ne la secoue pas : voir `Motion.calm`. */
    internal var steady = false
    internal val laugh = Animatable(0f)
    internal val steam = Animatable(0f)
    internal var mouthOpen by mutableStateOf(false)
    internal var talkPhase by mutableStateOf(0f)
}

/** Les mimiques qu'une mise en scène demande, traduites dans les manières de la Dame. */
suspend fun LadyMotion.play(gesture: Gesture) =
    when (gesture) {
        Gesture.Blink -> blinkOnce()
        Gesture.LookAround -> sideways()
        Gesture.Shuffle -> foldCards()
        Gesture.Nod -> tapFan()
        Gesture.Sly -> archBrow()
    }

/**
 * Fait vivre la Dame : au repos, elle cligne des yeux, jette un regard de côté, resserre son jeu contre elle, tapote
 * son éventail ; maligne, elle hausse les sourcils. Comme pour le Valet, ses mimiques ne disent rien de ce qu'elle
 * cache. Elle sursaute quand son humeur change, et remue les lèvres tant que [talking].
 */
@Composable
fun rememberLadyMotion(
    mood: Mood,
    talking: Boolean,
): LadyMotion {
    val motion = remember { LadyMotion() }
    motion.steady = LocalMotion.current.calm
    val lively = LocalLively.current
    if (lively) LaunchedEffect(mood) { motion.idle(mood) }
    var shown by remember { mutableStateOf(mood) }
    LaunchedEffect(mood) {
        if (mood == shown) return@LaunchedEffect
        shown = mood
        motion.react(mood)
    }
    LaunchedEffect(talking) { motion.talk(talking) }
    return motion
}

/** La Dame en marionnette, dans un cadre de [width] × [height]. */
@Composable
fun Lady(
    mood: Mood,
    width: Float,
    height: Float,
    modifier: Modifier = Modifier,
    talking: Boolean = false,
) {
    val motion = rememberLadyMotion(mood, talking)
    Canvas(modifier.size(width.dp, height.dp)) { lady(mood, motion) }
}

private fun DrawScope.lady(
    mood: Mood,
    motion: LadyMotion,
) = drawIntoCanvas {
    val canvas = it
    canvas.save()
    canvas.scale(size.width / PuppetLayers.WIDTH, size.width / PuppetLayers.WIDTH)
    canvas.lady(mood, motion)
    canvas.restore()
}

private suspend fun LadyMotion.talk(talking: Boolean) {
    if (!talking) {
        mouthOpen = false
        talkPhase = 0f
        return
    }
    val start = withFrameNanos { it }
    while (true) {
        withFrameNanos { now ->
            val ms = (now - start) / 1_000_000f
            // Elle parle un peu plus vite que le Valet, d'une voix plus haute.
            mouthOpen = (ms / 95).toInt() % 2 == 0
            talkPhase = ms / 1000f
        }
    }
}

private suspend fun LadyMotion.idle(mood: Mood) =
    coroutineScope {
        launch {
            while (true) {
                delay(Random.nextLong(1800, 4800))
                blinkOnce()
                if (Random.nextInt(4) == 0) {
                    hold(120)
                    blinkOnce()
                }
            }
        }
        while (true) {
            delay(Random.nextLong(4000, 9000))
            when (Random.nextInt(if (mood == Mood.Sly) 4 else 3)) {
                0 -> sideways()
                1 -> foldCards()
                2 -> tapFan()
                else -> archBrow()
            }
        }
    }

private suspend fun LadyMotion.blinkOnce() {
    blink.animateTo(1f, tween(60))
    hold(50)
    blink.animateTo(0f, tween(90))
}

/** Un regard de côté, lent, puis l'autre : elle observe tout. */
private suspend fun LadyMotion.sideways() {
    glance.animateTo(1f, tween(260, easing = FastOutSlowInEasing))
    hold(650)
    glance.animateTo(-1f, tween(320, easing = FastOutSlowInEasing))
    hold(500)
    glance.animateTo(0f, tween(260))
}

/** Elle resserre son jeu contre elle, puis le rouvre en éventail. */
private suspend fun LadyMotion.foldCards() {
    fold.animateTo(1f, tween(240, easing = FastOutSlowInEasing))
    hold(380)
    fold.animateTo(0f, spring(dampingRatio = 0.55f, stiffness = 260f))
}

/** Deux petits coups d'éventail, et un hochement de tête gracieux. */
private suspend fun LadyMotion.tapFan() =
    coroutineScope {
        launch {
            tilt.animateTo(1f, tween(300, easing = FastOutSlowInEasing))
            hold(300)
            tilt.animateTo(0f, spring(dampingRatio = 0.6f, stiffness = 160f))
        }
        repeat(2) {
            flutter.animateTo(1f, tween(110))
            flutter.animateTo(0f, tween(150))
        }
    }

/** Un sourcil qui se hausse, deux fois : elle sait quelque chose. */
private suspend fun LadyMotion.archBrow() {
    repeat(2) {
        brow.animateTo(1f, tween(120))
        brow.animateTo(0f, tween(150))
    }
}

/** Un changement d'humeur se voit : elle sursaute, puis trépigne de colère ou se tord de rire. */
private suspend fun LadyMotion.react(mood: Mood) =
    coroutineScope {
        launch {
            pop.snapTo(1.07f)
            pop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 300f))
        }
        when (mood) {
            Mood.Angry -> {
                if (!steady) {
                    launch {
                        shake.snapTo(1f)
                        shake.animateTo(0f, tween(700))
                    }
                }
                launch {
                    steam.snapTo(0f)
                    steam.animateTo(3f, tween(2400, easing = LinearEasing))
                    steam.snapTo(0f)
                }
            }

            Mood.Laughing -> {
                launch {
                    laugh.snapTo(1f)
                    laugh.animateTo(0f, tween(1800, easing = LinearEasing))
                }
                launch {
                    repeat(4) {
                        flutter.animateTo(1f, tween(90))
                        flutter.animateTo(0f, tween(110))
                    }
                }
            }

            Mood.Sly -> {
                launch { archBrow() }
            }
        }
    }

/** Dessine la Dame dans son cadre de 920 × 1120 : à l'appelant de la mettre à l'échelle. */
internal fun Sheet.lady(
    mood: Mood,
    motion: LadyMotion,
) {
    val m = mood.file
    val shakeX = sin(motion.shake.value * 46f) * motion.shake.value * 14f
    val hop = -abs(sin(motion.laugh.value * 30f)) * motion.laugh.value * 22f
    val talkBob = if (motion.talkPhase > 0f) -abs(sin(motion.talkPhase * 10f)) * 4f else 0f
    moved(Offset(shakeX, hop), scale = motion.pop.value, pivot = WAIST) {
        // La tête, ses boucles et sa Fontange pivotent ensemble sur le cou ; la dentelle tremble quand elle s'emporte.
        val head: (() -> Unit) -> Unit = { draw -> moved(Offset(0f, talkBob + hop * 0.35f), turn = motion.tilt.value * 4f, pivot = NECK, draw = draw) }
        head { layer("cheveux") }
        layer("corps")
        head {
            layer("$m-visage")
            moved(Offset.Zero, turn = shakeX * 0.4f, pivot = LACE) { layer("coiffe") }
            val closed = motion.blink.value > 0.5f && LadyLayers.has("$m-fermes")
            if (closed) {
                layer("$m-fermes")
            } else {
                layer("$m-yeux")
                if (LadyLayers.has("$m-pupilles")) layer("$m-pupilles", Offset(motion.glance.value * 9f, 0f))
            }
            layer("$m-paupieres", Offset(0f, -motion.brow.value * 12f))
            if (!closed) layer("$m-cils")
            layer("$m-nez")
            layer(if (motion.mouthOpen) "$m-parle" else "$m-bouche")
            if (LadyLayers.has("$m-extras")) extras(mood, "$m-extras", motion)
        }
        // Ses cartes se resserrent autour du poing, la plus à l'extérieur d'abord.
        for (i in CARD_TURNS.indices) moved(Offset.Zero, turn = -CARD_TURNS[i] * motion.fold.value * 0.85f, pivot = HAND) { layer("carte-$i") }
        layer("main")
        moved(Offset.Zero, turn = motion.flutter.value * -9f, pivot = FAN_HAND) { layer("eventail") }
    }
}

/** La vapeur de colère monte et se renouvelle ; les larmes de rire tremblent. */
private fun Sheet.extras(
    mood: Mood,
    name: String,
    motion: LadyMotion,
) {
    when (mood) {
        Mood.Angry -> {
            val rise = if (motion.steam.value > 0f) motion.steam.value % 1f else 0f
            layer(name, Offset(0f, -rise * 40f), alpha = 1f - rise * 0.7f)
        }

        Mood.Laughing -> {
            layer(name, Offset(0f, sin(motion.laugh.value * 60f) * motion.laugh.value * 6f))
        }

        Mood.Sly -> {
            layer(name)
        }
    }
}

private fun Sheet.layer(
    name: String,
    shift: Offset = Offset.Zero,
    alpha: Float = 1f,
) = LadyLayers.draw(this, name, shift, alpha)

/** Toutes les mimiques à la suite, pour les regarder : les captures des tests et la mise au point. */
@Composable
internal fun LadyDemo(
    width: Float,
    height: Float,
) {
    val motion = remember { LadyMotion() }
    var mood by remember { mutableStateOf(Mood.Sly) }
    var talking by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        hold(400)
        motion.blinkOnce()
        hold(500)
        motion.sideways()
        hold(400)
        motion.foldCards()
        hold(300)
        motion.tapFan()
        hold(300)
        motion.archBrow()
        hold(300)
        talking = true
        hold(1600)
        talking = false
        hold(400)
        mood = Mood.Angry
        motion.react(Mood.Angry)
        hold(300)
        mood = Mood.Laughing
        motion.react(Mood.Laughing)
        hold(300)
    }
    LaunchedEffect(talking) { motion.talk(talking) }
    Canvas(Modifier.size(width.dp, height.dp)) { lady(mood, motion) }
}
