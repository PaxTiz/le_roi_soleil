package solitaire.app

import android.os.Debug

/**
 * Les options du lancement, données par `adb shell am start -n local.solitaire/solitaire.android.MainActivity --ez chrono
 * true` : `chrono` allume le chronomètre, `tour` aussi, et joue la tournée. Sans [CHRONO], elles sont ignorées.
 */
internal actual val chronoAsked: Boolean get() = CHRONO && (tourAsked || "chrono" in AndroidApp.options)

internal actual val tourAsked: Boolean get() = CHRONO && "tour" in AndroidApp.options

internal actual fun clockNanos(): Long = System.nanoTime()

/** Android ne donne que des cumuls, à la milliseconde : la pause est tout le temps passé depuis l'appel précédent. */
internal actual class MemoryPasses actual constructor() {
    private var count = stat("art.gc.gc-count")
    private var time = stat("art.gc.gc-time")

    actual fun poll(): MemoryPass? {
        val passes = stat("art.gc.gc-count") - count
        if (passes <= 0L) return null
        val spent = stat("art.gc.gc-time") - time
        count += passes
        time += spent
        val now = clockNanos()
        val pause = spent * 1_000_000
        return MemoryPass(passes, pause, now - pause, now)
    }

    private fun stat(name: String) = Debug.getRuntimeStat(name)?.toLongOrNull() ?: 0L
}
