package solitaire.app

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.AVFAudio.AVAudioPlayer
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryAmbient
import platform.Foundation.NSData
import platform.Foundation.create
import platform.darwin.dispatch_async
import platform.darwin.dispatch_queue_create

/**
 * Un lecteur du système par son. Le son du jeu est une ambiance : le bouton silence le coupe, et il se mêle à la musique
 * que le joueur écoute déjà. Le système reprend seul après un appel.
 */
@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
internal actual class Speaker actual constructor() {
    private val players = HashMap<Any, AVAudioPlayer>()

    // Hors du fil de l'interface : calculer un son, ou réveiller la sortie audio, ferait sauter des images.
    private val queue = dispatch_queue_create("solitaire.sound", null)

    init {
        dispatch_async(queue) { AVAudioSession.sharedInstance().setCategory(AVAudioSessionCategoryAmbient, null) }
    }

    actual fun play(
        key: Any,
        volume: Float,
        samples: () -> ByteArray,
        failed: () -> Unit,
    ) = dispatch_async(queue) {
        val player = players[key] ?: load(samples())?.also { players[key] = it }
        if (player == null) {
            failed()
        } else {
            player.currentTime = 0.0
            player.volume = volume
            // Refusé pendant un appel, par exemple : ce son est perdu, pas les suivants.
            player.play()
        }
    }

    private fun load(samples: ByteArray): AVAudioPlayer? {
        val file = wav(samples)
        val data = file.usePinned { NSData.create(bytes = it.addressOf(0), length = file.size.toULong()) }
        return AVAudioPlayer(data, null).takeIf { it.prepareToPlay() }
    }
}

/** Les échantillons, précédés de l'en-tête d'un fichier WAV : le lecteur du système ne lit que des fichiers. */
private fun wav(samples: ByteArray): ByteArray {
    fun number(
        value: Int,
        size: Int,
    ) = ByteArray(size) { (value shr (8 * it)).toByte() }
    val rate = RATE.toInt()
    return "RIFF".encodeToByteArray() + number(36 + samples.size, 4) + "WAVEfmt ".encodeToByteArray() + number(16, 4) +
        number(1, 2) + number(1, 2) + number(rate, 4) + number(rate * 2, 4) + number(2, 2) + number(16, 2) +
        "data".encodeToByteArray() + number(samples.size, 4) + samples
}
