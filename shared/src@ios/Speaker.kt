package solitaire.app

/** Muet pour l'instant : le son sur iOS viendra avec l'application (voir docs/FEUILLE-DE-ROUTE.md). */
internal actual class Speaker actual constructor() {
    actual fun play(key: Any, volume: Float, samples: () -> ByteArray, failed: () -> Unit) = Unit
}
