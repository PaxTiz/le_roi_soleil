package solitaire.app.music

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.get
import kotlinx.cinterop.set
import platform.AVFAudio.AVAudioEngine
import platform.AVFAudio.AVAudioEngineConfigurationChangeNotification
import platform.AVFAudio.AVAudioFormat
import platform.AVFAudio.AVAudioPCMBuffer
import platform.AVFAudio.AVAudioPlayerNode
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionInterruptionNotification
import platform.AVFAudio.AVAudioSessionInterruptionTypeEnded
import platform.AVFAudio.AVAudioSessionInterruptionTypeKey
import platform.AVFAudio.secondaryAudioShouldBeSilencedHint
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSNumber
import platform.darwin.dispatch_async
import platform.darwin.dispatch_queue_create
import solitaire.app.RATE

/** Le moteur audio du système, à qui l'on donne des tampons l'un après l'autre. La session est celle des bruitages. */
@OptIn(ExperimentalForeignApi::class)
internal actual class Stream actual constructor(
    private val fill: (ShortArray) -> Boolean,
) {
    private val queue = dispatch_queue_create("solitaire.music", null)

    // Tout ce qui suit ne se touche que depuis [queue].
    private val engine by lazy { AVAudioEngine() }
    private val node by lazy { AVAudioPlayerNode() }
    private val format by lazy { AVAudioFormat(standardFormatWithSampleRate = RATE.toDouble(), channels = 2u) }
    private val buffers by lazy { List(AHEAD) { AVAudioPCMBuffer(pCMFormat = format, frameCapacity = CHUNK.toUInt()) } }
    private val samples = ShortArray(CHUNK * 2)
    private var ready = false
    private var on = false

    /** Change à chaque démarrage : les tampons d'avant ne se remplissent plus. */
    private var take = 0

    actual fun play() = dispatch_async(queue) { if (!on) start() }

    actual fun pause() = dispatch_async(queue) { stop() }

    private fun start() {
        if (!ready) prepare()
        // Refusé pendant un appel, par exemple : la fin de l'appel, ou le retour à l'écran, relancera la musique.
        on = true
        if (!engine.startAndReturnError(null)) return
        val current = ++take
        node.play()
        for (buffer in buffers) feed(buffer, current)
    }

    private fun stop() {
        on = false
        take++
        if (!ready) return
        node.stop()
        engine.pause()
    }

    private fun prepare() {
        ready = true
        engine.attachNode(node)
        engine.connect(node, engine.mainMixerNode, format)
        // Un casque branché ou débranché arrête le moteur ; un appel aussi.
        val center = NSNotificationCenter.defaultCenter
        center.addObserverForName(AVAudioEngineConfigurationChangeNotification, engine, null) { _ -> restart() }
        center.addObserverForName(AVAudioSessionInterruptionNotification, null, null) { note ->
            val type = (note?.userInfo?.get(AVAudioSessionInterruptionTypeKey) as? NSNumber)?.unsignedIntegerValue
            if (type == AVAudioSessionInterruptionTypeEnded) restart()
        }
    }

    private fun restart() =
        dispatch_async(queue) {
            if (on) {
                stop()
                start()
            }
        }

    private fun feed(
        buffer: AVAudioPCMBuffer,
        current: Int,
    ) {
        if (current != take) return
        if (!fill(samples)) return stop()
        val left = buffer.floatChannelData!![0]!!
        val right = buffer.floatChannelData!![1]!!
        for (i in 0 until CHUNK) {
            left[i] = samples[2 * i] / 32768f
            right[i] = samples[2 * i + 1] / 32768f
        }
        buffer.frameLength = CHUNK.toUInt()
        node.scheduleBuffer(buffer) { dispatch_async(queue) { feed(buffer, current) } }
    }

    private companion object {
        /** 46 millisecondes par tampon, et quatre d'avance. */
        const val CHUNK = 2048
        const val AHEAD = 4
    }
}

internal actual fun othersPlay() = AVAudioSession.sharedInstance().secondaryAudioShouldBeSilencedHint
