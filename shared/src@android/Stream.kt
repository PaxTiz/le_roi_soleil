package solitaire.app.music

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Process
import solitaire.app.AndroidApp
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
        Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO)
        var track: AudioTrack? = null
        val samples = ShortArray(CHUNK * 2)
        while (true) {
            synchronized(lock) {
                if (!on) {
                    track?.pause()
                    while (!on) lock.wait()
                    track?.play()
                }
                asked = false
            }
            val line = track ?: open()?.also { track = it } ?: return // Pas de sortie audio.
            val more = fill(samples)
            // Attend qu'il y ait de la place : c'est lui qui donne le rythme. Une piste que le système a perdue se rouvre.
            if (line.write(samples, 0, samples.size) < 0) {
                line.release()
                track = null
            }
            if (!more) synchronized(lock) { if (!asked) on = false }
        }
    }

    private fun open(): AudioTrack? =
        try {
            val format =
                AudioFormat
                    .Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(RATE.toInt())
                    .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                    .build()
            val least = AudioTrack.getMinBufferSize(RATE.toInt(), AudioFormat.CHANNEL_OUT_STEREO, AudioFormat.ENCODING_PCM_16BIT)
            AudioTrack
                .Builder()
                .setAudioAttributes(
                    AudioAttributes
                        .Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build(),
                ).setAudioFormat(format)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .setBufferSizeInBytes(maxOf(least, CHUNK * 4 * AHEAD))
                .build()
                .apply { play() }
        } catch (_: Exception) {
            null
        }

    private companion object {
        /** 46 millisecondes par remplissage, et quatre d'avance. */
        const val CHUNK = 2048
        const val AHEAD = 4
    }
}

internal actual fun othersPlay() = (AndroidApp.context.getSystemService(Context.AUDIO_SERVICE) as AudioManager).isMusicActive
