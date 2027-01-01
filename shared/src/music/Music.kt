package solitaire.app.music

import kotlin.concurrent.Volatile
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource
import solitaire.app.resource

/**
 * Une sortie audio qui joue en continu, en stéréo à [solitaire.app.RATE]. [fill] prépare la suite, hors du fil de l'interface ;
 * quand il renvoie faux, la sortie s'endort jusqu'au prochain [play]. Sans sortie audio, rien ne joue, et le jeu continue.
 */
internal expect class Stream(
    fill: (ShortArray) -> Boolean,
) {
    fun play()

    fun pause()
}

/** Le joueur écoute-t-il déjà sa propre musique ? Celle du jeu lui laisse alors la place. */
internal expect fun othersPlay(): Boolean

/** La musique du jeu, telle que le reste du jeu la voit : ce qu'il faut jouer, et à quel volume. */
internal class Music {
    /** Ce qu'il faut jouer. Rien : le silence, après un fondu. */
    @Volatile
    var tune: Tune? = null

    /** De 0 à 1, tel que la sortie l'applique. */
    @Volatile
    var loud = 0f
        set(value) {
            field = value
            update()
        }

    private var awake = false
    private val orchestra = Orchestra { Tape(resource("/musiques/$it.qoa")) }
    private val stream = Stream { orchestra.fill(it, tune, loud, hush = quietUntil?.hasPassedNow() == false) }

    @Volatile
    private var quietUntil: TimeMark? = null

    /** S'efface un peu pendant [seconds], le temps qu'une voix ou une fanfare se fasse entendre. */
    fun hush(seconds: Float) {
        quietUntil = TimeSource.Monotonic.markNow() + seconds.toDouble().seconds
    }

    /** Le jeu revient à l'écran. */
    fun wake() {
        awake = !othersPlay()
        update()
    }

    /** Le jeu quitte l'écran : sa musique s'arrête, et reprendra où elle en était. */
    fun sleep() {
        awake = false
        update()
    }

    private fun update() =
        if (!awake) {
            stream.pause()
        } else if (loud > 0f) {
            stream.play()
        } else {
            Unit
        }
}
