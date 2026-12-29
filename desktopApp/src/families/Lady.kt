package solitaire.app.families

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import org.jetbrains.skia.PathBuilder
import org.jetbrains.skia.Rect
import solitaire.app.journey.Pen
import solitaire.app.journey.stage
import solitaire.app.journey.svg
import kotlin.math.abs
import kotlin.math.sin

private const val CAMEO = 0xFFF3DCC8.toInt()
private const val CAMEO_DARK = 0xFFD9B49C.toInt()
private const val SHADOW = 0xFF3B2638.toInt()
private const val GOLD = 0xFFE6A92F.toInt()
private const val GOLD_DARK = 0xFFB97D1C.toInt()
private const val PEARL = 0xFFFFF6E0.toInt()
private const val RIBBON = 0xFFC8402F.toInt()

/**
 * La Dame, en attendant son portrait : un camée, son profil en ombre chinoise dans un médaillon doré. Elle se redresse
 * quand elle parle, cache son rire derrière son éventail et lève le menton quand on la vexe.
 */
@Composable
fun Lady(mood: Mood, width: Float, height: Float, modifier: Modifier = Modifier, talking: Boolean = false) {
    val pop = remember { Animatable(1f) }
    var shown by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(mood) {
        pop.snapTo(1.06f)
        pop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 300f))
    }
    LaunchedEffect(talking) {
        if (!talking) { shown = 0f; return@LaunchedEffect }
        val start = withFrameNanos { it }
        while (true) withFrameNanos { shown = (it - start) / 1e9f }
    }
    Canvas(modifier.size(width.dp, height.dp)) {
        stage(Offset.Zero) { pen -> pen.at(0f, 0f, width / 200f) { pen.cameo(mood, pop.value, shown) } }
    }
}

private fun Pen.cameo(mood: Mood, pop: Float, talk: Float) {
    val frame = PathBuilder().addOval(Rect(14f, 18f, 186f, 238f)).detach()
    val inside = PathBuilder().addOval(Rect(26f, 30f, 174f, 226f)).detach()
    shape(frame, GOLD, 5f)
    for (i in 0 until 28) {
        val a = i * 2 * Math.PI.toFloat() / 28
        dot(100 + 80 * kotlin.math.cos(a), 128 + 104 * sin(a), 3.2f, GOLD_DARK)
    }
    shape(inside, CAMEO, 4f)
    clip(inside) {
        fill(svg("M26,150 Q100,120 174,150 V230 H26Z"), CAMEO_DARK, .55f)
        val bob = if (talk > 0f) -abs(sin(talk * 9f)) * 2.5f else 0f
        val chin = when (mood) { Mood.Angry -> -7f; Mood.Laughing -> 4f; Mood.Sly -> 0f }
        at(100f, 238f + bob, pop) {
            at(0f, 0f, turn = chin) { profile() }
            if (mood == Mood.Laughing) fan()
        }
    }
    line(inside, 4f)
}

/** Son profil, tourné vers la gauche : la haute coiffure, le nez fier, le collier de perles. */
private fun Pen.profile() {
    at(-100f, -238f) {
        // La fontange : un éventail de dentelle planté sur le chignon.
        shape(svg("M90,40 L96,6 Q112,-2 128,6 L140,36 Q116,44 90,40Z"), PEARL, 3f)
        line(svg("M100,38 L104,8 M112,40 L114,4 M124,38 L126,8"), 2f, CAMEO_DARK)
        for ((x, y, r) in listOf(Triple(96f, 60f, 17f), Triple(114f, 48f, 19f), Triple(133f, 54f, 18f), Triple(146f, 74f, 16f), Triple(150f, 96f, 14f), Triple(146f, 118f, 13f))) dot(x, y, r, SHADOW)
        fill(svg("M86,66 Q120,52 142,80 Q156,104 146,130 Q140,146 132,160 L134,190 Q150,200 174,208 L180,240 H26 L32,214 Q76,206 86,192 L88,170 Q80,168 76,160 Q72,154 73,148 Q66,146 68,141 Q64,137 70,133 Q64,131 66,126 Q57,123 60,117 L70,104 Q72,92 76,84 Q80,72 86,66Z"), SHADOW)
        // Une boucle d'oreille et un nœud dans le chignon : les seules couleurs qu'elle s'autorise.
        dot(122f, 150f, 4.5f, PEARL)
        fill(svg("M150,108 Q164,98 168,110 Q164,120 150,114 Q160,126 152,132 Q144,124 150,114Z"), RIBBON)
        for (i in 0..7) dot(92f + i * 6.5f, 188f + (i - 3.5f) * (i - 3.5f) * .5f, 3.2f, PEARL)
    }
}

/** L'éventail déplié devant la bouche : elle rit, mais il ne faut pas que ça se voie. */
private fun Pen.fan() {
    at(-38f, -96f, turn = -14f) {
        shape(svg("M0,0 L-46,-34 Q-30,-56 -4,-60 Q22,-56 34,-36Z"), GOLD, 3.5f)
        line(svg("M0,0 L-40,-40 M0,0 L-24,-54 M0,0 L-4,-60 M0,0 L16,-52 M0,0 L30,-40"), 1.8f, GOLD_DARK)
        dot(0f, 0f, 4f, RIBBON)
    }
}
