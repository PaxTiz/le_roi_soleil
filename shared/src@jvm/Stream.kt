package solitaire.app.music

import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import solitaire.app.RATE

internal actual class Stream actual constructor(
    private val fill: (ShortArray) -> Boolean,
) {
    @Suppress("PLATFORM_CLASS_MAPPED_TO_KOTLIN")
    private val lock = Object()
    private var on = false

    /** [play] a été appelé depuis le dernier remplissage : ne pas s'endormir. */
    private var asked = false
    private val thread by lazy {
        Thread(::run, "music").apply {
            isDaemon = true
            priority = Thread.MAX_PRIORITY
            start()
        }
    }

    actual fun play() {
        synchronized(lock) {
            on = true
            asked = true
            lock.notifyAll()
        }
        thread
    }

    actual fun pause() = synchronized(lock) { on = false }

    private fun run() {
        val format = AudioFormat(RATE, 16, 2, true, false)
        val line =
            try {
                AudioSystem.getSourceDataLine(format).apply {
                    open(format, CHUNK * 4 * AHEAD)
                    start()
                }
            } catch (_: Exception) {
                return // Pas de sortie audio.
            }
        val samples = ShortArray(CHUNK * 2)
        val bytes = ByteArray(CHUNK * 4)
        while (true) {
            synchronized(lock) {
                if (!on) {
                    line.stop()
                    while (!on) lock.wait()
                    line.start()
                }
                asked = false
            }
            val more = fill(samples)
            for (i in samples.indices) {
                bytes[2 * i] = samples[i].toByte()
                bytes[2 * i + 1] = (samples[i].toInt() shr 8).toByte()
            }
            line.write(bytes, 0, bytes.size) // Attend qu'il y ait de la place : c'est lui qui donne le rythme.
            if (!more) synchronized(lock) { if (!asked) on = false }
        }
    }

    private companion object {
        /** 46 millisecondes par remplissage, et quatre d'avance. */
        const val CHUNK = 2048
        const val AHEAD = 4
    }
}

/** Sur ordinateur, chaque application garde son son. */
internal actual fun othersPlay() = false
