package solitaire.app.board

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.flow.first
import solitaire.app.art.CARD_H
import solitaire.app.art.CARD_W
import solitaire.app.art.Palette
import solitaire.app.kit.LocalMotion
import solitaire.engine.Card
import solitaire.engine.Move
import solitaire.engine.Pile

class CardSprite(
    var card: Card,
    var position: Offset,
) {
    var target = position
    var order = 0
    var pile: Pile = Pile.Stock

    /** 0 = dos visible, 1 = face visible. */
    var flip = if (card.faceUp) 1f else 0f
    var delay = 0f
    var tilt = 0f
    var shake = 0f

    /** Passe au-dessus des autres le temps de changer de pile. */
    var airborne = false
    var launched: Offset? = null // vitesse pendant la fête de victoire
    val trail = ArrayDeque<Offset>()
}

class Particle(
    var position: Offset,
    var velocity: Offset,
    val color: Color,
    var life: Float,
)

class Popup(
    val text: String,
    var position: Offset,
    val color: Color,
    var life: Float = 1f,
)

class HintMark(
    val move: Move,
    var life: Float = 2f,
)

/** Tout ce qui bouge à l'écran. Suit l'état du jeu sans jamais le modifier. */
class Stage {
    val sprites = LinkedHashMap<Int, CardSprite>()
    val particles = mutableListOf<Particle>()
    val popups = mutableListOf<Popup>()
    var hint: HintMark? = null
    var dragged: List<CardSprite> = emptyList()
        private set
    var hovered: Set<Int> = emptySet()
        private set

    /** Piles où les cartes tenues peuvent être posées. */
    var dropTargets: List<Pile> = emptyList()
        private set

    // Lumière de la table (voir Backdrop).
    var phase = 0f
        private set
    var progress = 0f
        private set
    var pulseCenter = Offset.Zero
        private set
    var pulse = 1f
        private set
    private var flow = 0f
    private var progressTarget = 0f

    private var height = 0f
    private var width = 0f

    /** Incrémenté à chaque image : le lire pendant le dessin suffit à rester à jour. */
    var frame by mutableIntStateOf(0)
        private set

    /** Faux quand plus rien ne bouge : la boucle d'animation s'arrête et l'app ne consomme rien. */
    var awake by mutableStateOf(true)
        private set

    fun wake() {
        awake = true
    }

    /** Aligne les cartes affichées sur l'état du jeu. */
    fun sync(
        layout: BoardLayout,
        animate: Boolean = true,
    ) {
        width = layout.width.toFloat()
        height = layout.height.toFloat()
        dragged = emptyList()
        dropTargets = emptyList()
        hovered = emptySet() // la carte survolée a pu changer de pile
        val total =
            layout.state.piles.values
                .sumOf { it.size }
                .coerceAtLeast(1)
        progressTarget = layout.state.foundations.sumOf { layout.state[it].size } / total.toFloat()
        if (animate) flow = maxOf(flow, 1.6f) else progress = progressTarget
        val seen = HashSet<Int>()
        var order = 0
        for (pile in layout.piles) {
            layout.state[pile].forEachIndexed { index, card ->
                seen += card.id
                val sprite = sprites.getOrPut(card.id) { CardSprite(card.copy(faceUp = false), layout.slot(Pile.Stock)) }
                sprite.card = card
                sprite.order = order++
                sprite.target = layout.card(pile, index)
                sprite.launched = null
                sprite.trail.clear()
                if (sprite.pile != pile) {
                    sprite.pile = pile
                    sprite.airborne = true
                }
                if (!animate) {
                    sprite.position = sprite.target
                    sprite.flip = if (card.faceUp) 1f else 0f
                    sprite.airborne = false
                    sprite.delay = 0f
                    sprite.tilt = 0f
                }
            }
        }
        sprites.keys.retainAll(seen)
        wake()
    }

    /** Nouvelle donne : toutes les cartes partent de la pioche, rangée après rangée. */
    fun dealIn(layout: BoardLayout) {
        sprites.clear()
        particles.clear()
        popups.clear()
        hint = null
        hovered = emptySet()
        sync(layout)
        flow = 5f
        var rank = 0
        val rows = layout.state.tableau.maxOf { layout.state[it].size }
        for (row in 0 until rows) {
            for (pile in layout.state.tableau) {
                val card = layout.state[pile].getOrNull(row) ?: continue
                sprites.getValue(card.id).delay = 0.1f + rank++ * 0.028f
            }
        }
    }

    fun startDrag(
        cards: List<Card>,
        targets: List<Pile>,
    ) {
        dragged = cards.mapNotNull { sprites[it.id] }
        dropTargets = targets
        hovered = emptySet()
        wake()
    }

    fun dragBy(delta: Offset) {
        for (sprite in dragged) sprite.position += delta
        val lean = (delta.x * 1.6f).coerceIn(-9f, 9f)
        for (sprite in dragged) sprite.tilt += (lean - sprite.tilt) * 0.25f
        wake()
    }

    fun endDrag() {
        for (sprite in dragged) sprite.airborne = true
        dragged = emptyList()
        dropTargets = emptyList()
        wake()
    }

    /** Soulève ces cartes, et éclaire les piles [targets]. */
    fun hover(
        cards: List<Card>,
        targets: List<Pile> = emptyList(),
    ) {
        if (dragged.isNotEmpty()) return
        val ids = cards.mapTo(HashSet()) { it.id }
        if (ids != hovered || targets != dropTargets) {
            hovered = ids
            dropTargets = targets
            wake()
        }
    }

    fun refuse(cards: List<Card>) {
        for (card in cards) sprites[card.id]?.shake = 0.3f
        wake()
    }

    fun burst(
        at: Offset,
        color: Color,
    ) {
        val center = at + Offset(CARD_W / 2f, CARD_H / 2f)
        pulseCenter = center
        pulse = 0f
        repeat(18) {
            val angle = Random.nextFloat() * 2 * PI.toFloat()
            val speed = 50f + Random.nextFloat() * 110f
            particles +=
                Particle(
                    center + Offset(cos(angle) * CARD_W / 2, sin(angle) * CARD_H / 2),
                    Offset(cos(angle) * speed, sin(angle) * speed - 40f),
                    if (it % 3 == 0) Palette.Yellow else color,
                    0.4f + Random.nextFloat() * 0.35f,
                )
        }
        wake()
    }

    fun popup(
        points: Int,
        at: Offset,
    ) {
        val text = if (points > 0) "+$points" else points.toString()
        popups += Popup(text, at + Offset(CARD_W / 2f, 10f), if (points > 0) Palette.Yellow else Palette.Red)
        wake()
    }

    /** Les cartes jaillissent des fondations et rebondissent, comme il se doit. */
    fun celebrate() {
        flow = 9f
        sprites.values
            .sortedWith(compareByDescending<CardSprite> { it.card.rank }.thenBy { it.pile.toString() })
            .forEachIndexed { i, sprite ->
                sprite.delay = 0.5f + i * 0.11f
                sprite.airborne = false
                val speed = 45f + Random.nextFloat() * 90f
                sprite.launched = Offset(if (Random.nextInt(4) == 0) speed else -speed, -Random.nextFloat() * 110f)
            }
        wake()
    }

    fun update(dt: Float) {
        var moving = dragged.isNotEmpty() && dragged.any { it.tilt != 0f }
        for (sprite in sprites.values) moving = updateSprite(sprite, dt) || moving

        particles.removeAll { particle ->
            particle.life -= dt
            particle.velocity += Offset(0f, 260f * dt)
            particle.position += particle.velocity * dt
            particle.life <= 0f
        }
        popups.removeAll { popup ->
            popup.life -= dt * 1.1f
            popup.position -= Offset(0f, 22f * dt)
            popup.life <= 0f
        }
        hint?.let {
            it.life -= dt
            if (it.life <= 0f) hint = null
        }
        phase += flow * dt
        flow = settle(flow * exp(-1.3f * dt), 0f, 0.03f)
        progress = settle(progress + (progressTarget - progress) * (1f - exp(-3f * dt)), progressTarget, 0.002f)
        pulse = (pulse + dt * 1.3f).coerceAtMost(1f)
        moving = moving || flow != 0f || progress != progressTarget || pulse < 1f
        awake = moving || particles.isNotEmpty() || popups.isNotEmpty() || hint != null
        frame++
    }

    private fun updateSprite(
        sprite: CardSprite,
        dt: Float,
    ): Boolean {
        if (sprite in dragged) {
            sprite.tilt = settle(sprite.tilt * exp(-6f * dt), 0f, 0.05f)
            return sprite.tilt != 0f
        }
        val launched = sprite.launched
        if (sprite.delay > 0f) {
            sprite.delay -= dt
            if (launched == null) return true
            // Avant la fête, la carte finit d'abord de rejoindre sa fondation.
        } else if (launched != null) {
            return updateLaunched(sprite, launched, dt)
        }

        val target = if (sprite.card.id in hovered) sprite.target - Offset(0f, 2f) else sprite.target
        val ease = 1f - exp(-17f * dt)
        val step = (target - sprite.position) * ease
        sprite.position += step
        val distance = target - sprite.position
        if (hypot(distance.x, distance.y) < 0.15f) {
            sprite.position = target
            sprite.airborne = false
        }
        val lean = (step.x * 1.2f).coerceIn(-10f, 10f)
        sprite.tilt = settle(sprite.tilt + (lean - sprite.tilt) * (1f - exp(-20f * dt)), 0f, 0.05f)

        val side = if (sprite.card.faceUp) 1f else 0f
        val turn = dt * 6.5f
        sprite.flip = if (sprite.flip < side) minOf(side, sprite.flip + turn) else maxOf(side, sprite.flip - turn)
        sprite.shake = (sprite.shake - dt).coerceAtLeast(0f)
        return launched != null || sprite.position != target || sprite.flip != side || sprite.shake > 0f || sprite.tilt != 0f
    }

    private fun updateLaunched(
        sprite: CardSprite,
        velocity: Offset,
        dt: Float,
    ): Boolean {
        if (sprite.position.x < -CARD_W * 3 || sprite.position.x > width + CARD_W * 2) return false
        sprite.trail.addLast(sprite.position)
        if (sprite.trail.size > 14) sprite.trail.removeFirst()
        var next = velocity + Offset(0f, 420f * dt)
        sprite.position += next * dt
        val floor = height - CARD_H
        if (sprite.position.y > floor && next.y > 0) {
            sprite.position = sprite.position.copy(y = floor)
            next = next.copy(y = -next.y * 0.82f)
        }
        sprite.launched = next
        return true
    }

    private fun settle(
        value: Float,
        rest: Float,
        threshold: Float,
    ) = if (kotlin.math.abs(value - rest) < threshold) rest else value
}

/** Fait avancer [stage] à chaque image, et dort quand plus rien ne bouge. */
@Composable
fun AnimationLoop(stage: Stage) {
    val motion = LocalMotion.current
    LaunchedEffect(stage) {
        while (true) {
            snapshotFlow { stage.awake }.first { it }
            var last = withFrameNanos { it }
            while (stage.awake) {
                withFrameNanos { now ->
                    stage.update(((now - last) / 1e9f).coerceAtMost(0.05f) * motion.speed)
                    last = now
                }
            }
        }
    }
}
