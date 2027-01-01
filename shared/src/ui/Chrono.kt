package solitaire.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import solitaire.app.GameController
import solitaire.app.MemoryPass
import solitaire.app.MemoryPasses
import solitaire.app.Screen
import solitaire.app.clockNanos

/**
 * Le chronomètre d'images : un petit cadre par-dessus [content], et un compte rendu dans la console.
 *
 * Il faut deux choses : le drapeau [solitaire.app.CHRONO], sans lequel il n'est pas dans l'application iOS, puis le
 * demander au lancement, par l'argument `-chrono` ou `-chrono-direct` sur iOS, la variable SOLITAIRE_CHRONO sur ordinateur.
 */
@Composable
internal fun Chrono(
    controller: GameController,
    content: @Composable () -> Unit,
) {
    val watch = remember(controller) { Stopwatch(controller) }
    LaunchedEffect(watch) {
        val frame = watch::frame
        while (true) withFrameNanos(frame)
    }
    Box(
        Modifier.fillMaxSize().drawWithContent {
            val start = clockNanos()
            drawContent()
            watch.drawn(start)
        },
    ) { content() }
    Box(Modifier.fillMaxSize().safeDrawingPadding()) {
        // Dans son propre calque : le rafraîchir ne fait pas redessiner le jeu.
        BasicText(
            watch.shown,
            Modifier
                .padding(6.dp)
                .graphicsLayer()
                .background(Color(0xCC000000))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            style = TextStyle(color = Color.White, fontFamily = FontFamily.Monospace, fontSize = 11.sp, lineHeight = 14.sp),
        )
    }
}

private const val MS = 1_000_000L
private const val SLOW = 20 * MS
private const val WINDOW = 2_000 * MS

/** Une image trop longue, de son début ([start]) à celui de la suivante ([end]). */
private class Slow(
    val interval: Long,
    val work: Long,
    val draw: Long,
    val start: Long,
    val end: Long,
    val where: String,
    val cue: String?,
)

/** Les images d'une même phase. */
private class Tally {
    private var intervals = LongArray(256)
    private var count = 0
    private var slow = 0

    fun add(interval: Long) {
        if (count == intervals.size) intervals = intervals.copyOf(count * 2)
        intervals[count++] = interval
        if (interval > SLOW) slow++
    }

    override fun toString(): String {
        val sorted = intervals.copyOf(count).apply { sort() }
        return "$count images, médiane ${sorted[count / 2].ms}, pire ${sorted.last().ms}, $slow de plus de ${SLOW / MS} ms"
    }
}

/**
 * Chaque image va du début de sa boucle ([frame]) à celui de la suivante.
 *
 * - Le travail va de ce début à la fin du dessin : la recomposition, le placement et le dessin.
 * - Le dessin est celui de la racine. Un calque modifié peut être redessiné avant elle : il ne compte alors que dans le travail.
 *   Si seuls des calques ont changé, la racine n'est pas redessinée, et l'on ne connaît ni l'un ni l'autre.
 * - Ce qui reste de l'intervalle est l'attente de l'écran, ou du rendu quand il se fait sur le même fil.
 */
private class Stopwatch(
    private val controller: GameController,
) {
    var shown by mutableStateOf("chrono")
        private set

    private val reader = MemoryPasses()
    private val passes = ArrayDeque<MemoryPass>()

    // Les dernières images, dans des tableaux qui tournent : mesurer ne doit rien allouer, ou presque.
    private val ends = LongArray(512)
    private val intervals = LongArray(ends.size)
    private val works = LongArray(ends.size)
    private val draws = LongArray(ends.size)
    private var frames = 0

    private var lastFrame = 0L
    private var start = 0L
    private var drawEnd = 0L
    private var draw = 0L
    private var refreshed = 0L

    private val slow = mutableListOf<Slow>()
    private val tallies = LinkedHashMap<String, Tally>()
    private var played = false
    private var lastPlayed = 0L
    private var reported = clockNanos()

    fun drawn(from: Long) {
        drawEnd = clockNanos()
        draw += drawEnd - from
    }

    /** Une image commence, à l'heure [time] de l'écran : on range la précédente. */
    fun frame(time: Long) {
        val now = clockNanos()
        reader.poll()?.let(passes::addLast)
        val interval = time - lastFrame
        // Au-delà d'une seconde, l'application dormait. Et lastFrame est nul au départ, et juste après un compte rendu.
        if (lastFrame != 0L && interval in 1..1_000 * MS) record(interval, now)
        lastFrame = time
        start = now
        drawEnd = now
        draw = 0
        if (now - refreshed > 500 * MS) {
            refreshed = now
            shown = summary(now)
        }
        if (due(now)) {
            report(now)
            // L'écriture elle-même ralentit cette image : on ne la compte pas.
            lastFrame = 0
        }
    }

    /** Les animations avancent après le début d'une image : l'état lu ici est encore celui qu'elle a montré. */
    private fun record(
        interval: Long,
        now: Long,
    ) {
        val index = frames++ % ends.size
        val work = drawEnd - start
        ends[index] = now
        intervals[index] = interval
        works[index] = work
        draws[index] = draw
        val journey = controller.journey.takeIf { controller.screen == Screen.Journey }
        val where = journey?.phase ?: controller.screen.name
        tallies.getOrPut(where, ::Tally).add(interval)
        if (interval > SLOW) slow += Slow(interval, work, draw, start, now, where, journey?.cue?.name)
        if (journey?.cue != null) {
            played = true
            lastPlayed = now
        }
    }

    private fun summary(now: Long): String {
        val recent = (0 until minOf(frames, ends.size)).filter { now - ends[it] < WINDOW }
        if (recent.isEmpty()) return shown
        val redrawn = recent.filter { draws[it] > 0 }

        fun line(
            name: String,
            values: LongArray,
        ) = if (redrawn.isEmpty()) "$name : rien" else "$name ${(redrawn.sumOf { values[it] } / redrawn.size).ms}, pire ${redrawn.maxOf { values[it] }.ms}"
        val passes = passes.filter { now - it.end < WINDOW }
        return listOf(
            "${(recent.size * 1_000 * MS + recent.sumOf { intervals[it] } / 2) / recent.sumOf { intervals[it] }} images/s, pire ${recent.maxOf { intervals[it] }.ms}",
            line("travail", works),
            line("dessin ", draws),
            if (passes.isEmpty()) "mémoire : rien" else "mémoire ${passes.sumOf { it.count }}×, pause ${passes.maxOf { it.pause }.ms}, passage ${passes.maxOf { it.end - it.start }.ms}",
        ).joinToString("\n")
    }

    /**
     * On écrit après un numéro, jamais pendant : écrire ralentit. La demi-seconde laisse finir un passage du
     * ramasse-miettes commencé sur la dernière image. Hors d'un numéro, toutes les dix secondes s'il y a de quoi.
     */
    private fun due(now: Long) = now - lastPlayed > 500 * MS && (played || (slow.isNotEmpty() && now - reported > 10_000 * MS))

    private fun report(now: Long) {
        val since = passes.filter { it.end > reported }
        val lines =
            slow.map { image ->
                val during = passes.filter { it.start < image.end && it.end > image.start }
                val memory = if (during.isEmpty()) "sans passage mémoire" else "pause ${during.maxOf { it.pause }.ms}, passage ${during.maxOf { it.end - it.start }.ms}"
                val time = if (image.draw == 0L) "racine non redessinée" else "travail ${image.work.ms}, dessin ${image.draw.ms}"
                "chrono : ${image.interval.ms}, ${listOfNotNull(image.where, image.cue).joinToString(" / ")}, $time, $memory"
            } + tallies.map { (where, tally) -> "chrono : bilan $where : $tally" } +
                "chrono : bilan mémoire : ${since.sumOf { it.count }} passages, pause la plus longue ${(since.maxOfOrNull { it.pause } ?: 0).ms}, passage le plus long ${(since.maxOfOrNull { it.end - it.start } ?: 0).ms}"
        println(lines.joinToString("\n"))
        slow.clear()
        tallies.clear()
        passes.removeAll { now - it.end > WINDOW } // le cadre montre encore les autres
        played = false
        reported = now
    }
}

/** En millisecondes, au dixième. */
private val Long.ms: String get() = (this + 50_000).let { "${it / MS},${it % MS / 100_000} ms" }
