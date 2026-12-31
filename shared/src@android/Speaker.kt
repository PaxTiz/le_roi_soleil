package solitaire.app

/** Muet pour l'instant, comme sur iOS : le son viendra avec les corrections mobiles (voir docs/MOBILE.md). */
internal actual class Speaker actual constructor() {
    actual fun play(key: Any, volume: Float, samples: () -> ByteArray, failed: () -> Unit) = Unit
}
