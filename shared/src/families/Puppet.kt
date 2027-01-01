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
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Canvas as Sheet
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import solitaire.app.Memo
import solitaire.app.artwork
import solitaire.app.drawArtwork
import solitaire.app.kit.LocalMotion
import solitaire.app.resource

/**
 * Les mimiques au repos. Les tests qui vérifient que rien ne se redessine au repos les coupent ; les réactions
 * (changement d'humeur, paroles) restent, puisqu'elles s'arrêtent d'elles-mêmes.
 */
val LocalLively = staticCompositionLocalOf { true }

/**
 * Les calques d'une marionnette, dessinés par art/exporter.sh dans [folder], chacun à sa place dans un cadre de
 * 920 × 1120. [face] est le milieu du visage dans ce cadre, et [unit] la taille d'une unité du dessin d'origine.
 */
internal class PuppetLayers(
    private val folder: String,
    private val face: Offset,
    private val unit: Float,
) {
    companion object {
        const val WIDTH = 920f
        const val HEIGHT = 1120f
    }

    private val places: Map<String, IntOffset> by lazy {
        resource("/$folder/calques.txt").decodeToString().lines().filter { it.isNotBlank() }.associate { line ->
            val (name, x, y) = line.split(' ')
            name to IntOffset(x.toInt(), y.toInt())
        }
    }
    private val images = Memo<String, ImageBitmap>()

    fun has(name: String) = name in places

    fun at(name: String) = places.getValue(name)

    // Décodée tout de suite, et non au premier affichage.
    fun image(name: String): ImageBitmap = images.get(name) { artwork("/$folder/$name.webp") }

    fun warmUp() = places.keys.forEach(::image)

    /** Un point du dessin d'origine (origine au milieu du visage), dans le cadre. */
    fun spot(
        x: Float,
        y: Float,
    ) = Offset(face.x + unit * x, face.y + unit * y)

    /** Pose le calque [name] à sa place, décalé de [shift]. */
    fun draw(
        sheet: Sheet,
        name: String,
        shift: Offset = Offset.Zero,
        alpha: Float = 1f,
    ) {
        val image = image(name)
        val at = at(name)
        layered.alpha = alpha.coerceIn(0f, 1f)
        sheet.drawArtwork(image, at.x + shift.x, at.y + shift.y, image.width.toFloat(), image.height.toFloat(), layered)
    }
}

/** Le Valet : art/valet.py. */
internal val ValetLayers = PuppetLayers("valet", Offset(468f, 434f), 2.24f)

/** Où ça pivote : le cou pour la tête, les pieds pour le corps. */
private val NECK = ValetLayers.spot(8f, 75f)
private val FEET = ValetLayers.spot(0f, 310f)

/** Le pied de chaque carte posée sur le plateau. */
private val CARD_FEET = listOf(-164f, -138f, -112f).map { ValetLayers.spot(it, 214f) }

/** Tout ce qui bouge chez le Valet, de 0 au repos à 1 au plus fort. La table et les jardins le dessinent pareil. */
class ValetMotion internal constructor() {
    internal val blink = Animatable(0f)
    internal val glance = Animatable(0f)
    internal val brow = Animatable(0f)
    internal val glint = Animatable(0f)
    internal val tilt = Animatable(0f)
    internal val shuffle = Animatable(0f)
    internal val pop = Animatable(1f)
    internal val shake = Animatable(0f)

    /** Sa colère ne le secoue pas : voir `Motion.calm`. */
    internal var steady = false
    internal val laugh = Animatable(0f)
    internal val steam = Animatable(0f)
    internal var mouthOpen by mutableStateOf(false)
    internal var talkPhase by mutableStateOf(0f)
}
private typealias Motion = ValetMotion

/** Les mimiques qu'une mise en scène peut demander au Valet, au moment voulu. */
enum class Gesture { Blink, LookAround, Shuffle, Nod, Sly }

/** Joue [gesture] tout de suite, par-dessus les mimiques du repos. */
suspend fun ValetMotion.play(gesture: Gesture) =
    when (gesture) {
        Gesture.Blink -> blinkOnce()
        Gesture.LookAround -> sideways()
        Gesture.Shuffle -> shuffleCards()
        Gesture.Nod -> nod()
        Gesture.Sly -> slyLook()
    }

/**
 * Fait vivre le Valet : au repos, il cligne des yeux, regarde en coin, bat les cartes de son plateau ; quand il est
 * malin, il hausse les sourcils et sa dent en or brille. Son regard en coin ne dit rien de ses bluffs : il en fait
 * autant quand il dit vrai. Il sursaute quand son humeur change, et remue la bouche tant que [talking].
 */
@Composable
fun rememberValetMotion(
    mood: Mood,
    talking: Boolean,
): ValetMotion {
    val motion = remember { ValetMotion() }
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

/** Le Valet en marionnette, dans un cadre de [width] × [height]. */
@Composable
fun Valet(
    mood: Mood,
    width: Float,
    height: Float,
    modifier: Modifier = Modifier,
    talking: Boolean = false,
) {
    val motion = rememberValetMotion(mood, talking)
    Canvas(modifier.size(width.dp, height.dp)) { valet(mood, motion) }
}

private fun DrawScope.valet(
    mood: Mood,
    motion: ValetMotion,
) = drawIntoCanvas {
    val canvas = it
    canvas.save()
    canvas.scale(size.width / PuppetLayers.WIDTH, size.width / PuppetLayers.WIDTH)
    canvas.valet(mood, motion)
    canvas.restore()
}

private suspend fun Motion.talk(talking: Boolean) {
    if (!talking) {
        mouthOpen = false
        talkPhase = 0f
        return
    }
    val start = withFrameNanos { it }
    while (true) {
        withFrameNanos { now ->
            val ms = (now - start) / 1_000_000f
            mouthOpen = (ms / 110).toInt() % 2 == 0
            talkPhase = ms / 1000f
        }
    }
}

private suspend fun Motion.idle(mood: Mood) =
    coroutineScope {
        // Les clignements vivent à leur rythme ; les autres mimiques, plus rares, se relaient.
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
                1 -> shuffleCards()
                2 -> nod()
                else -> slyLook()
            }
        }
    }

/** Une courte attente comptée en images : une mimique se déroule au même rythme que son dessin. */
internal suspend fun hold(ms: Int) {
    val start = withFrameNanos { it }
    while (withFrameNanos { it } - start < ms * 1_000_000L) continue
}

private suspend fun Motion.blinkOnce() {
    blink.animateTo(1f, tween(60))
    hold(50)
    blink.animateTo(0f, tween(90))
}

/** Un coup d'œil à gauche, un à droite, comme s'il vérifiait qu'on ne le regarde pas. */
private suspend fun Motion.sideways() {
    glance.animateTo(-1f, tween(160, easing = FastOutSlowInEasing))
    hold(450)
    glance.animateTo(1f, tween(240, easing = FastOutSlowInEasing))
    hold(380)
    glance.animateTo(0f, tween(200))
}

/** Il bat les cartes de son plateau, l'une après l'autre. */
private suspend fun Motion.shuffleCards() {
    shuffle.snapTo(0f)
    shuffle.animateTo(1f, tween(760, easing = LinearEasing))
    shuffle.snapTo(0f)
}

/** Un petit salut de domestique : la tête penche, puis se redresse. */
private suspend fun Motion.nod() {
    tilt.animateTo(1f, tween(260, easing = FastOutSlowInEasing))
    hold(220)
    tilt.animateTo(0f, spring(dampingRatio = 0.5f, stiffness = 180f))
}

/** Deux haussements de sourcils, et la dent en or qui brille. */
private suspend fun Motion.slyLook() {
    repeat(2) {
        brow.animateTo(1f, tween(110))
        brow.animateTo(0f, tween(130))
    }
    glint.snapTo(0f)
    glint.animateTo(1f, tween(520, easing = LinearEasing))
    glint.snapTo(0f)
}

/** Un changement d'humeur se voit : il sursaute, puis tremble de colère ou se tord de rire. */
private suspend fun Motion.react(mood: Mood) =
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
            }

            Mood.Sly -> {
                launch { slyLook() }
            }
        }
    }

/** Dessine le Valet dans son cadre de 920 × 1120 : à l'appelant de le mettre à l'échelle. */
internal fun Sheet.valet(
    mood: Mood,
    motion: ValetMotion,
) {
    val m = mood.file
    val shakeX = sin(motion.shake.value * 46f) * motion.shake.value * 14f
    // Le rire secoue tout le corps, de plus en plus doucement.
    val hop = -abs(sin(motion.laugh.value * 30f)) * motion.laugh.value * 26f
    val talkBob = if (motion.talkPhase > 0f) -abs(sin(motion.talkPhase * 9f)) * 5f else 0f
    moved(Offset(shakeX, hop), scale = motion.pop.value, pivot = FEET) {
        layer("corps")
        // La tête et ses cheveux pivotent ensemble sur le cou ; la cravate, devant, reste avec le corps.
        val head: (() -> Unit) -> Unit = { draw -> moved(Offset(0f, talkBob + hop * 0.35f), turn = motion.tilt.value * -4f, pivot = NECK, draw = draw) }
        head { layer("cheveux") }
        layer("cravate")
        head {
            layer("$m-visage")
            val closed = motion.blink.value > 0.5f && ValetLayers.has("$m-fermes")
            if (closed) {
                layer("$m-fermes")
            } else {
                layer("$m-yeux")
                if (ValetLayers.has("$m-pupilles")) layer("$m-pupilles", Offset(motion.glance.value * 10f, 0f))
            }
            layer("$m-paupieres", Offset(0f, -motion.brow.value * 14f))
            layer("$m-nez")
            layer(if (motion.mouthOpen) "$m-parle" else "$m-bouche")
            if (ValetLayers.has("$m-extras")) extras(mood, "$m-extras", motion)
            val glint = motion.glint.value
            if (glint > 0f && mood == Mood.Sly) {
                val grow = sin(glint * PI.toFloat()) * 1.5f
                moved(Offset.Zero, turn = glint * 90f, scale = grow, pivot = ValetLayers.spot(30f, 48f)) { layer("eclat") }
            }
        }
        layer("main")
        for (i in 0..2) {
            // Chaque carte saute à son tour, et retombe un peu de travers.
            val t = (motion.shuffle.value * 3f - i * 0.7f).coerceIn(0f, 1f)
            val jump = sin(t * PI.toFloat())
            moved(Offset(0f, -jump * 80f), turn = jump * if (i == 1) 14f else -14f, pivot = CARD_FEET[i]) { layer("carte-$i") }
        }
        layer("plateau")
    }
}

/** Décale de [shift], puis tourne de [turn] degrés et grandit de [scale] autour de [pivot]. */
internal inline fun Sheet.moved(
    shift: Offset,
    turn: Float = 0f,
    scale: Float = 1f,
    pivot: Offset = Offset.Zero,
    draw: () -> Unit,
) {
    save()
    translate(shift.x + pivot.x, shift.y + pivot.y)
    if (turn != 0f) rotate(turn)
    if (scale != 1f) scale(scale, scale)
    translate(-pivot.x, -pivot.y)
    draw()
    restore()
}

/** La vapeur de colère monte et se renouvelle ; les larmes de rire tremblent. */
private fun Sheet.extras(
    mood: Mood,
    name: String,
    motion: Motion,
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

private val layered = Paint()

private fun Sheet.layer(
    name: String,
    shift: Offset = Offset.Zero,
    alpha: Float = 1f,
) = ValetLayers.draw(this, name, shift, alpha)

/** Toutes les mimiques à la suite, pour les regarder : les captures des tests et la mise au point. */
@Composable
internal fun ValetDemo(
    width: Float,
    height: Float,
) {
    val motion = remember { ValetMotion() }
    var mood by remember { mutableStateOf(Mood.Sly) }
    var talking by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        hold(400)
        motion.blinkOnce()
        hold(500)
        motion.sideways()
        hold(400)
        motion.shuffleCards()
        hold(300)
        motion.nod()
        hold(300)
        motion.slyLook()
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
    Canvas(Modifier.size(width.dp, height.dp)) { valet(mood, motion) }
}
