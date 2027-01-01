package solitaire.app.journey

import androidx.compose.ui.geometry.Offset
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import solitaire.app.journey.Pen.Companion.INK
import solitaire.engine.families.Place

/*
 * Le changement à vue : au temps de Louis XIV, on changeait les décors sous les yeux du public, à la machine.
 * Le tapis se rembobine, les passerelles se démontent, les estrades descendent dans les dessous, la toile monte aux
 * cintres et découvre les treuils ; puis le nouvel acte se monte dans l'autre sens. Pendant ce temps, le villageois
 * traverse la scène sur un nuage.
 */

/** Où en est [progress] entre [from] et [to], de 0 à 1. */
internal fun during(
    progress: Float,
    from: Float,
    to: Float,
) = ((progress - from) / (to - from)).coerceIn(0f, 1f)

/**
 * La partition des machines. [t] va de 0, l'ancien décor en place, à 1, le nouveau. À [EMPTY], la scène est nue : c'est
 * là que l'aventure change d'acte. Rien d'autre ne distingue les deux moitiés.
 */
internal class Machinery(
    private val t: Float,
) {
    private val striking = t < EMPTY
    val running = t > 0f && t < 1f

    /** Les lumières de service : elles baissent au coup de sifflet et remontent quand tout est en place. */
    val dark = if (!running) 0f else smooth(during(t, 0f, .07f)) * (1 - smooth(during(t, .93f, 1f)))

    /** Longueur de tapis rouge qui reste sur la passerelle numéro [index], sur [count] : la dernière se rembobine d'abord. */
    fun carpet(
        index: Int,
        count: Int,
    ): Float = if (!running) 1f else (1 - (during(t, .01f, .10f) * count - (count - 1 - index))).coerceIn(0f, 1f)

    /** Part de la passerelle encore posée, ou déjà posée. */
    fun bridge(bridge: Bridge): Float {
        if (!running) return 1f
        val rank = BRIDGES.indexOf(bridge) / BRIDGES.size.toFloat()
        return if (striking) 1 - during(t, .07f + .09f * rank, .13f + .09f * rank) else during(t, .89f - .13f * rank, .95f - .13f * rank)
    }

    /** Hauteur de l'estrade : 1 en place, 0 dans les dessous. */
    fun deck(place: Place): Float {
        if (!running) return 1f
        val rank = DECKS.indexOf(place)
        if (striking) return 1 - smooth(during(t, sinks(rank), sinks(rank) + SINK))
        return (1 - during(t, rises(rank), rises(rank) + SINK)).let { 1 - it * it * it }
    }

    /** Ouverture de la trappe de cette estrade : elle se referme derrière l'une, et s'ouvre devant l'autre. */
    fun trap(place: Place): Float {
        if (!running) return 0f
        val rank = DECKS.indexOf(place)
        return if (striking) 1 - smooth(during(t, sinks(rank) + SINK, sinks(rank) + SINK + .03f)) else smooth(during(t, rises(rank) - .03f, rises(rank)))
    }

    /** La toile du fond : 0 en place, 1 dans les cintres. Elle rebondit un peu en touchant le plancher. */
    val fly =
        when {
            !running -> 0f
            striking -> smooth(during(t, .25f, .45f))
            else -> 1 - smooth(during(t, .52f, .68f)) + .012f * abs(sin(2 * PI.toFloat() * during(t, .665f, .72f))) * (1 - during(t, .665f, .72f))
        }

    /** Le plancher peint : la part encore cachée par le rouleau. */
    val bare =
        if (!running) {
            0f
        } else if (striking) {
            smooth(during(t, .33f, .49f))
        } else {
            1 - smooth(during(t, .51f, .64f))
        }

    /** Le chemin de la caméra, du trône à l'avant-scène. */
    val retreat = smooth(during(t, .04f, .7f))

    /** Où est le villageois, d'un bout à l'autre de la scène. */
    val rider: Spot3 get() {
        val u = smooth(during(t, .115f, .78f))
        val v = 1 - u

        fun mix(pick: (Spot3) -> Float) = v * v * v * pick(START) + 3 * v * v * u * pick(OVER) + 3 * v * u * u * pick(ASIDE) + u * u * u * pick(END)
        val hop = .38f * (sin(PI.toFloat() * during(t, .085f, .115f)) + sin(PI.toFloat() * during(t, .80f, .84f)))
        return Spot3(mix { it.x }, mix { it.y } + hop, mix { it.z })
    }

    /** Où est le nuage : il descend le chercher, le porte, puis remonte seul. */
    val cloud: Spot3 get() =
        when {
            t < .115f -> START.copy(y = START.y + 6.5f * (1 - smooth(during(t, 0f, .085f))))
            t < .84f -> rider.let { if (t > .80f) END else it }
            else -> END.copy(y = 9f * during(t, .84f, .97f).let { it * it })
        }

    /** Il a mis pied à terre, ou n'est pas encore monté : le nuage passe derrière lui. */
    val aboard = t in 0.10f..0.80f
    val sway = 3.2f * sin(t * 34) * smooth(during(t, .115f, .2f)) * (1 - smooth(during(t, .66f, .8f)))

    companion object {
        const val EMPTY = .5f
        private const val SINK = .11f
        private val DECKS = Place.entries.sortedBy { it.site.z }
        private val BRIDGES by lazy { Bridge.all.sortedBy { it.depth } }

        private fun sinks(rank: Int) = .165f + .02f * rank

        private fun rises(rank: Int) = .605f + .021f * (DECKS.size - 1 - rank)

        private val START = Garden.standAt(Place.Throne)
        private val END = Garden.standAt(null)
        private val OVER = Spot3(1.6f, 6f, 9.4f)
        private val ASIDE = Spot3(-6.4f, 4.6f, 4.2f)

        /** Ce qu'il faut enfoncer pour qu'une estrade et ce qu'elle porte disparaissent. */
        fun depth(place: Place) = place.site.height + if (place == Place.Throne) 3.4f else 2.2f
    }
}

/** La même vue, mais tout ce qu'on y dessine est monté de [dy]. */
internal inline fun Pen.raised(
    dy: Float,
    draw: () -> Unit,
) {
    val before = camera
    camera = Camera(before.eyeX, before.eyeY - dy, before.eyeZ, before.pitch, before.focal, before.centerX, before.centerY)
    draw()
    camera = before
}

/** Derrière la toile : le mur du théâtre, ses cordages, et les machinistes qui courent dans leurs roues. */
internal fun Pen.backstage(
    turn: Float,
    fly: Float,
) {
    val z = BACK + .05f
    wall(-6.6f, 6.6f, 0f, 9f, z, 0xFF6B566E.toInt(), 3f)
    for (row in 0 until 16) {
        val y = row * .5f
        trace(listOf(Spot3(-6.6f, y, z), Spot3(6.6f, y, z))).let { line(it, 1.6f, MORTAR) }
        for (i in -7..6) ((i + if (row % 2 == 0) .25f else .75f) * .9f).let { x -> trace(listOf(Spot3(x, y, z), Spot3(x, y + .5f, z))).let { line(it, 1.6f, MORTAR) } }
    }
    for (x in listOf(-5.1f, 0f, 5.1f)) rod(listOf(Spot3(x, 0f, z), Spot3(x, 9f, z)), .26f, Tint.WOOD)
    rod(listOf(Spot3(-6.6f, 5.3f, z), Spot3(6.6f, 5.3f, z)), .26f, Tint.WOOD)
    // Le tambour, et les cordes qu'il enroule.
    rod(listOf(Spot3(-2.6f, 2.5f, z), Spot3(2.6f, 2.5f, z)), .42f, Tint.WOOD_LIGHT)
    for (x in listOf(-1.9f, -.7f, .7f, 1.9f)) {
        rod(listOf(Spot3(x, 2.6f, z), Spot3(x, 9f, z)), .05f, ROPE)
        for (k in 0..3) rod(listOf(Spot3(x + .11f * k - .16f, 2.33f, z), Spot3(x + .11f * k - .1f, 2.68f, z)), .05f, ROPE)
    }
    // Les contrepoids descendent quand la toile monte.
    for (side in listOf(-1f, 1f)) {
        val y = .5f + 5.2f * (1 - fly)
        rod(listOf(Spot3(side * 5.85f, y + .9f, z), Spot3(side * 5.85f, 9f, z)), .05f, ROPE)
        standing(Spot3(side * 5.85f, y, z)) {
            shaded(svg("M-8,-92 Q-6,-74 -30,-56 Q-44,-14 -26,0 H26 Q44,-14 30,-56 Q6,-74 8,-92Z"), 0xFFCDB389.toInt(), 0xFF9C8259.toInt(), svg("M6,-100 Q20,-40 4,10 H60 V-100Z"), 4f)
            line(svg("M-12,-74 Q0,-68 12,-74"), 5f, ROPE)
        }
    }
    for (side in listOf(-1f, 1f)) standing(Spot3(side * 3.1f, 2.5f, z)) { treadwheel(turn * side) }
}

/** Une cage d'écureuil : la roue des machines de théâtre, et celui qui la fait tourner. */
private fun Pen.treadwheel(turn: Float) {
    dot(0f, 0f, 172f, INK)
    dot(0f, 0f, 167f, Tint.WOOD)
    dot(0f, 0f, 143f, INK)
    dot(0f, 0f, 139f, 0xFF3B2B3E.toInt())
    for (i in 0 until 16) at(0f, 0f, turn = turn + i * 22.5f) { line(svg("M0,-141 V-165"), 4f) }
    for (i in 0 until 4) {
        at(0f, 0f, turn = turn + i * 45f) {
            line(svg("M0,-138 V138"), 13f)
            line(svg("M0,-138 V138"), 8f, Tint.WOOD_LIGHT)
        }
    }
    coin(0f, 0f, 20f, Tint.GOLD_DARK, 4f)
    // Il court sans avancer, comme tout le monde au théâtre.
    val stride = sin(turn * .14f)
    at(0f, 134f - 5 * abs(stride)) {
        canvas.scale(if (turn < 0) -1.15f else 1.15f, 1.15f)
        for (s in listOf(-1f, 1f)) {
            val x = 25 * stride * s
            polygonOf(0f to -44f, x * .7f + 5 to -22f, x to -3f).let { leg ->
                line(leg, 17f)
                line(leg, 11f, 0xFFF1E5CF.toInt())
            }
        }
        shape(svg("M-17,-40 Q-20,-84 4,-88 Q24,-84 20,-40Z"), 0xFF3F6A8C.toInt(), 4f)
        val hand = Offset(24 - 12 * stride, -62 + 6 * stride)
        polygonOf(4f to -76f, hand.x to hand.y).let { arm ->
            line(arm, 14f)
            line(arm, 8f, 0xFF3F6A8C.toInt())
        }
        coin(8f, -104f, 18f, Tint.SKIN, 4f)
        dot(15f, -106f, 2.6f, INK)
        line(svg("M12,-96 Q17,-92 21,-97"), 3f)
        shape(svg("M-14,-108 Q-14,-128 8,-128 Q28,-126 27,-111 Q8,-118 -14,-108Z"), Tint.RED, 4f)
    }
}

/** La trappe d'une estrade, vue de dessus : ses deux vantaux s'écartent sur le noir des dessous. */
internal fun Pen.trapdoor(
    deck: List<Spot3>,
    x: Float,
    radius: Float,
    open: Float,
    lid: Int,
) {
    face(deck, lid, 2.4f)
    if (open <= 0f) return
    val frame = outline(deck)
    clip(frame) {
        val half = radius * open
        face(listOf(deck.minOf { it.z }, deck.maxOf { it.z }).let { (a, b) -> listOf(Spot3(x - half, 0f, a), Spot3(x + half, 0f, a), Spot3(x + half, 0f, b), Spot3(x - half, 0f, b)) }, 0xFF0B0612.toInt(), 3f)
    }
    line(frame, 2.6f)
}

/** Le plancher peint, à moitié enroulé : le rouleau avance en grossissant. */
internal fun Pen.roll(
    z: Float,
    share: Float,
) {
    val r = .07f + .19f * share
    rod(listOf(Spot3(-7f, r, z), Spot3(7f, r, z)), 2 * r, 0xFFD8C39B.toInt())
    for (s in listOf(-1f, 1f)) at(Spot3(s * 7f, r, z)).let { coin(it.x, it.y, camera.scale(r, z) * r * .9f, 0xFFB79C6B.toInt(), 2.4f) }
}

/** Le nuage de machinerie, une « gloire » de bois peint pendue à deux cordes. [front] : ce qui passe devant les pieds. */
internal fun Pen.cloud(
    p: Spot3,
    sway: Float,
    front: Boolean,
) = standing(p, .92f) {
    canvas.translate(0f, -700f)
    canvas.rotate(sway)
    canvas.translate(0f, 700f)
    if (!front) {
        for (s in listOf(-1f, 1f)) {
            val rope = polygonOf(s * 104 to -50f, s * 96 to -2400f)
            line(rope, 9f)
            line(rope, 4.5f, ROPE)
        }
        // Les rayons dorés, comme derrière les dieux qui descendaient des cintres.
        for (i in -5..5) at(0f, -118f, turn = i * 21f) { shape(if (i % 2 == 0) svg("M-13,-60 L0,-176 L13,-60Z") else svg("M-11,-60 L0,-142 L11,-60Z"), if (i % 2 == 0) Tint.GOLD else Tint.BRIGHT, 4f) }
        shaded(svg("M-122,4 Q-164,-30 -120,-62 Q-116,-110 -66,-104 Q-34,-140 8,-114 Q56,-138 80,-96 Q134,-96 128,-50 Q160,-20 118,6Z"), 0xFFE3DAF0.toInt(), 0xFFBFB0D8.toInt(), svg("M-170,-24 Q0,-60 170,-24 V20 H-170Z"), 5f)
    } else {
        shaded(CLOUD_FRONT, 0xFFFBF6FF.toInt(), 0xFFCFC2E4.toInt(), svg("M-170,20 Q-80,34 0,24 Q90,36 170,14 V80 H-170Z"), 5f)
        line(svg("M-96,6 Q-84,-16 -62,-4 M-14,8 Q2,-14 22,0 M70,4 Q88,-14 106,2"), 4f, 0xFFB7A7D2.toInt())
        for (x in listOf(-118f, 116f)) coin(x, 12f, 7f, Tint.GOLD, 3f)
    }
}

/** Ce que le Valet avait dans ses manches, quand la trappe s'ouvre sous lui : tout remonte. [t] de 0 à 1. */
internal fun Pen.sleeves(
    foot: Spot3,
    t: Float,
) {
    if (t <= 0f || t >= 1f) return
    standing(foot) {
        repeat(5) {
            val u = during(t, 0f, .5f)
            glow((it - 2) * 40f * (1 + u), -20 - 50 * u, 60f + 60 * u, 34f + 40 * u, PUFF, .7f * (1 - u))
        }
        repeat(11) { i ->
            val u = during(t, i * .022f, .74f + i * .022f)
            if (u <= 0f || u >= 1f) return@repeat
            val spread = (i - 5) * 21f + 13 * sin(i * 9f)
            val x = spread * (.25f + u) + 14 * sin(u * 9 + i)
            // Elles jaillissent, puis retombent en feuilles mortes.
            val y = -40 - (190 + 55 * sin(i * 4f)) * sin(PI.toFloat() * during(u, 0f, 1f).let { 1 - (1 - it) * (1 - it) } * .82f)
            at(x, y, turn = 60 * sin(u * 7 + i * 2f)) {
                canvas.scale(cos(u * 11 + i).let { if (abs(it) < .12f) .12f else it }, 1f)
                val alpha = 1 - during(u, .82f, 1f)
                fill(CARD, if (i % 3 == 0) 0xFF8F2F3C.toInt() else Tint.CREAM, alpha)
                line(CARD, 3f, alpha = alpha)
                dot(
                    0f,
                    0f,
                    5.5f,
                    if (i % 3 == 0) {
                        Tint.GOLD
                    } else if (i % 2 == 0) {
                        Tint.RED
                    } else {
                        INK
                    },
                    alpha,
                )
            }
        }
    }
}

/** Le petit rideau de la loge : [closed] vaut 1 quand il cache celle qui y est assise. */
internal fun Pen.veil(
    x: Float,
    y: Float,
    z: Float,
    half: Float,
    height: Float,
    closed: Float,
) {
    if (closed <= 0f) return
    for (side in listOf(-1f, 1f)) {
        val edge = half * (1 - closed)

        fun across(k: Float) = x + side * (edge + (half + .05f - edge) * k)
        face(listOf(Spot3(across(0f), y, z), Spot3(across(1f), y, z), Spot3(across(1f), y + height, z), Spot3(across(0f), y + height, z)), 0xFFA92F29.toInt(), 2.6f)
        for (k in listOf(.2f, .45f, .7f, .92f)) {
            trace(listOf(Spot3(across(k), y, z), Spot3(across(k), y + height, z))).let { line(it, 3f, 0xFF6D1C1C.toInt()) }
            trace(listOf(Spot3(across(k - .1f), y, z), Spot3(across(k - .1f), y + height, z))).let { line(it, 2f, 0xFFC8443A.toInt()) }
        }
        trace(listOf(Spot3(across(0f), y + .1f, z), Spot3(across(1f), y + .1f, z))).let { line(it, 5f, Tint.GOLD) }
    }
}

/** L'enseigne de l'acte, pendue aux cintres : un cartouche de [SIGN_WIDTH] × [SIGN_HEIGHT], et ses cordes. */
internal fun Pen.sign() {
    for (x in listOf(96f, SIGN_WIDTH - 96)) {
        val rope = polygonOf(x to 14f, x to -1400f)
        line(rope, 10f)
        line(rope, 5f, ROPE)
    }
    at(7f, 9f) { fill(CARTOUCHE, Pen.NIGHT, .35f) }
    shaded(CARTOUCHE, Tint.GOLD, Tint.GOLD_DARK, svg("M0,170 Q260,196 520,150 V230 H0Z"), 6f)
    at(SIGN_WIDTH / 2, SIGN_HEIGHT / 2) {
        canvas.scale(.9f, .8f)
        at(-SIGN_WIDTH / 2, -SIGN_HEIGHT / 2) {
            shaded(CARTOUCHE, 0xFF9A2B2B.toInt(), 0xFF7D1F22.toInt(), svg("M0,150 Q260,180 520,130 V230 H0Z"), 5f)
        }
    }
    for (x in listOf(30f, SIGN_WIDTH - 30)) coin(x, SIGN_HEIGHT / 2, 8f, Tint.BRIGHT, 3.5f)
    at(SIGN_WIDTH / 2, 6f, .5f) { FrontStage.sun(this) }
}

internal const val SIGN_WIDTH = 520f
internal const val SIGN_HEIGHT = 210f
private val CARTOUCHE = svg("M44,18 Q66,18 74,4 H446 Q454,18 476,18 Q478,46 512,54 V156 Q478,164 476,192 Q454,192 446,206 H74 Q66,192 44,192 Q42,164 8,156 V54 Q42,46 44,18Z")
private val CLOUD_FRONT = svg("M-140,16 Q-172,-12 -130,-30 Q-116,-60 -76,-40 Q-48,-62 -18,-34 Q12,-56 44,-34 Q78,-58 108,-30 Q156,-32 148,4 Q162,36 112,38 Q90,58 56,44 Q26,62 -6,44 Q-40,62 -70,44 Q-120,58 -140,16Z")
private val CARD = svg("M-15,-21 H15 V21 H-15Z")
private val PUFF = Glow(0xFFE9D9C6.toInt(), 0f to .8f, .4f to .5f, .75f to .15f, 1f to 0f)
private const val MORTAR = 0xFF4E3D53.toInt()
private const val ROPE = 0xFFE3C98F.toInt()
