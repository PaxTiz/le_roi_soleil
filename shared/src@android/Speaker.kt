package solitaire.app

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors

/** Une piste du système par son. Elles se mêlent à la musique que le joueur écoute déjà. */
internal actual class Speaker actual constructor() {
    private val sounds = HashMap<Any, ByteArray>()

    /** Les pistes prêtes, de la plus anciennement jouée à la plus récente. Android n'en donne qu'une quarantaine à une application. */
    private val tracks = LinkedHashMap<Any, AudioTrack>(TRACKS, .75f, true)
    private val thread = Executors.newSingleThreadExecutor { Thread(it, "sound").apply { isDaemon = true } }

    actual fun play(
        key: Any,
        volume: Float,
        samples: () -> ByteArray,
        failed: () -> Unit,
    ) {
        thread.execute {
            try {
                val ready = tracks[key]
                val track = ready ?: open(sounds.getOrPut(key, samples)).also { tracks[key] = it }
                if (ready != null) {
                    ready.stop()
                    ready.reloadStaticData()
                }
                track.setVolume(volume)
                track.play()
                if (tracks.size > TRACKS) {
                    tracks.entries.first().let { (oldest, worn) ->
                        tracks.remove(oldest)
                        worn.release()
                    }
                }
            } catch (_: Exception) {
                failed()
            }
        }
    }

    private fun open(samples: ByteArray) =
        AudioTrack
            .Builder()
            .setAudioAttributes(
                AudioAttributes
                    .Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            ).setAudioFormat(
                AudioFormat
                    .Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(RATE.toInt())
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build(),
            ).setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(samples.size)
            .build()
            .apply { write(samples, 0, samples.size) }

    private companion object {
        const val TRACKS = 16
    }
}
