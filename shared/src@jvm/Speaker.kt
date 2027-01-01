package solitaire.app

import java.util.concurrent.Executors
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip
import javax.sound.sampled.FloatControl
import kotlin.math.log10

internal actual class Speaker actual constructor() {
    private val clips = HashMap<Any, Clip>()
    private val thread = Executors.newSingleThreadExecutor { Thread(it, "sound").apply { isDaemon = true } }

    actual fun play(
        key: Any,
        volume: Float,
        samples: () -> ByteArray,
        failed: () -> Unit,
    ) {
        thread.execute {
            try {
                val clip =
                    clips.getOrPut(key) {
                        val bytes = samples()
                        AudioSystem.getClip().apply { open(AudioFormat(RATE, 16, 1, true, false), bytes, 0, bytes.size) }
                    }
                clip.stop()
                clip.framePosition = 0
                if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                    val gain = clip.getControl(FloatControl.Type.MASTER_GAIN) as FloatControl
                    gain.value = (20 * log10(volume.coerceAtLeast(1e-4f))).coerceIn(gain.minimum, gain.maximum)
                }
                clip.start()
            } catch (_: Exception) {
                failed()
            }
        }
    }
}
