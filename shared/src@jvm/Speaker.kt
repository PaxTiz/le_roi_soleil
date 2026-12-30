package solitaire.app

import java.util.concurrent.Executors
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip

internal actual class Speaker actual constructor() {
    private val clips = HashMap<Any, Clip>()
    private val thread = Executors.newSingleThreadExecutor { Thread(it, "sound").apply { isDaemon = true } }

    actual fun play(key: Any, samples: () -> ByteArray, failed: () -> Unit) {
        thread.execute {
            try {
                val clip = clips.getOrPut(key) {
                    val bytes = samples()
                    AudioSystem.getClip().apply { open(AudioFormat(RATE, 16, 1, true, false), bytes, 0, bytes.size) }
                }
                clip.stop()
                clip.framePosition = 0
                clip.start()
            } catch (_: Exception) {
                failed()
            }
        }
    }
}
