package solitaire.app

import java.util.concurrent.Executors
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip
import kotlin.math.exp
import kotlin.math.roundToInt

private const val RATE = 44_100f

/** Une note de synthé : [from] et [to] en hertz (glissando), durée en millisecondes. */
class Note(val from: Float, val to: Float, val ms: Int, val volume: Float = 1f) {
    constructor(pitch: Float, ms: Int, volume: Float = 1f) : this(pitch, pitch, ms, volume)
}

enum class Sfx(vararg val notes: Note) {
    Click(Note(660f, 35)),
    Draw(Note(420f, 620f, 45)),
    Recycle(Note(300f, 700f, 70), Note(420f, 880f, 70)),
    Place(Note(240f, 170f, 50)),
    Refused(Note(150f, 60), Note(0f, 20), Note(120f, 80)),
    Undo(Note(520f, 260f, 90)),
    Hint(Note(784f, 60), Note(1047f, 90)),
    Step(Note(190f, 150f, 28, 0.5f)),
    Blow(Note(700f, 180f, 260, 0.6f)),
    Fall(Note(1100f, 160f, 620)),
    Thud(Note(110f, 42f, 190, 2.2f), Note(0f, 90), Note(80f, 44f, 90, 1.1f)),

    /** Les trois coups du théâtre. */
    Knocks(Note(130f, 90f, 90, 1.8f), Note(0f, 330), Note(130f, 90f, 90, 1.8f), Note(0f, 330), Note(130f, 80f, 130, 2.2f)),
    /** Le coup de sifflet du chef machiniste : on change les décors. */
    Whistle(Note(1500f, 2100f, 90, 0.5f), Note(2100f, 60, 0.5f), Note(0f, 50), Note(1700f, 2300f, 220, 0.5f)),

    /** Un treuil qui tourne, cran par cran. */
    Winch(*Array(12) { if (it % 2 == 0) Note(170f + 6 * it, 120f, 22, 0.8f) else Note(0f, 50) }),
    Deal(Note(262f, 55), Note(330f, 55), Note(392f, 55), Note(523f, 100)),
    Victory(
        Note(523f, 110), Note(659f, 110), Note(784f, 110), Note(1047f, 220), Note(0f, 40),
        Note(784f, 110), Note(1047f, 420),
    ),
}

/** La voix d'un personnage quand il parle : [pitch] en hertz, [fall] la retombée de chaque syllabe. */
class Voice(val pitch: Float, val fall: Float = 0.85f, val volume: Float = 0.45f) {
    companion object {
        /** Médium et pincé : un domestique qui se retient de rire. */
        val Valet = Voice(330f, fall = 0.8f)

        /** Haut perché et chantant : une précieuse qui se croit à l'opéra. */
        val Lady = Voice(560f, fall = 0.92f, volume = 0.38f)
    }
}

/** Bips d'arcade synthétisés à la volée, sans aucun fichier audio. */
class Sound(private val available: Boolean = true) {
    var enabled = true
    private val clips = HashMap<Any, Clip>()
    private val thread = Executors.newSingleThreadExecutor { Thread(it, "sound").apply { isDaemon = true } }

    fun play(sfx: Sfx) = play(sfx, sfx.notes.asList())

    /** Plus la carte est haute, plus la note est aiguë : on entend la fondation monter. */
    fun playFoundation(rank: Int) {
        val scale = intArrayOf(0, 2, 4, 7, 9)
        val semitones = scale[(rank - 1) % scale.size] + 12 * ((rank - 1) / scale.size)
        val pitch = 392f * Math.pow(2.0, semitones / 12.0).toFloat()
        play("foundation$rank", listOf(Note(pitch, 55), Note(pitch * 1.5f, 95)))
    }

    /** Une syllabe de babil : quatre hauteurs voisines, pour qu'une phrase ne sonne pas comme un bip répété. */
    fun babble(voice: Voice, syllable: Int) {
        val step = intArrayOf(0, 3, -2, 5)[syllable % 4]
        val pitch = voice.pitch * Math.pow(2.0, step / 12.0).toFloat()
        play(voice to step, listOf(Note(pitch, pitch * voice.fall, 45, voice.volume)))
    }

    private fun play(key: Any, notes: List<Note>) {
        if (!enabled || !available) return
        thread.execute {
            try {
                val clip = clips.getOrPut(key) {
                    val samples = synthesize(notes)
                    AudioSystem.getClip().apply { open(AudioFormat(RATE, 16, 1, true, false), samples, 0, samples.size) }
                }
                clip.stop()
                clip.framePosition = 0
                clip.start()
            } catch (_: Exception) {
                enabled = false // pas de sortie audio : le jeu reste jouable en silence
            }
        }
    }

    private fun synthesize(notes: List<Note>): ByteArray {
        val bytes = ArrayList<Byte>()
        var phase = 0f
        for (note in notes) {
            val count = (RATE * note.ms / 1000).roundToInt()
            for (i in 0 until count) {
                val progress = i / count.toFloat()
                phase = (phase + (note.from + (note.to - note.from) * progress) / RATE) % 1f
                val square = if (phase < 0.25f) 1f else -0.33f
                val envelope = exp(-2.5f * progress) * minOf(1f, (count - i) / 120f, i / 40f)
                val sample = if (note.from == 0f) 0 else (square * envelope * note.volume * 4200).roundToInt()
                bytes += (sample and 0xFF).toByte()
                bytes += (sample shr 8).toByte()
            }
        }
        return bytes.toByteArray()
    }
}
