package solitaire.app

import java.lang.management.ManagementFactory

internal actual val chronoAsked: Boolean get() = CHRONO && (tourAsked || System.getenv("SOLITAIRE_CHRONO") != null)

/** SOLITAIRE_TOUR suffit : la tournée allume le chronomètre. */
internal actual val tourAsked: Boolean get() = CHRONO && System.getenv("SOLITAIRE_TOUR") != null

internal actual fun clockNanos(): Long = System.nanoTime()

/** Java ne donne que des cumuls, à la milliseconde : la pause est tout le temps passé depuis l'appel précédent. */
internal actual class MemoryPasses actual constructor() {
    private val beans = ManagementFactory.getGarbageCollectorMXBeans()
    private var count = beans.sumOf { it.collectionCount }
    private var time = beans.sumOf { it.collectionTime }

    actual fun poll(): MemoryPass? {
        val passes = beans.sumOf { it.collectionCount } - count
        if (passes == 0L) return null
        val spent = beans.sumOf { it.collectionTime } - time
        count += passes
        time += spent
        val now = clockNanos()
        val pause = spent * 1_000_000
        return MemoryPass(passes, pause, now - pause, now)
    }
}
