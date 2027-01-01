package solitaire.app

import kotlin.native.runtime.GC
import kotlin.native.runtime.NativeRuntimeApi
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSProcessInfo
import platform.posix.CLOCK_MONOTONIC_RAW
import platform.posix.clock_gettime_nsec_np

/**
 * L'argument `-chrono-direct` : comme `-chrono`, mais le rendu se fait sur le fil principal. Sur son propre fil, un rendu en
 * retard saute des images sans que la boucle d'images, donc le chronomètre, s'en aperçoive. Sans [CHRONO], il est ignoré.
 */
val directRendering: Boolean get() = CHRONO && "-chrono-direct" in NSProcessInfo.processInfo.arguments

internal actual val chronoAsked: Boolean get() = CHRONO && (directRendering || tourAsked || "-chrono" in NSProcessInfo.processInfo.arguments)

/** `-chrono-tour` suffit : la tournée allume le chronomètre. */
internal actual val tourAsked: Boolean get() = CHRONO && "-chrono-tour" in NSProcessInfo.processInfo.arguments

/** L'horloge de Kotlin/Native, qui date les passages du ramasse-miettes. */
@OptIn(ExperimentalForeignApi::class)
internal actual fun clockNanos(): Long = clock_gettime_nsec_np(CLOCK_MONOTONIC_RAW.toUInt()).toLong()

/**
 * La pause n'est pas tout : quand la mémoire déborde, Kotlin/Native arrête aussi nos fils jusqu'à la fin du passage
 * (`GC.pauseOnTargetHeapOverflow`), sans le compter. D'où le début et la fin.
 */
@OptIn(NativeRuntimeApi::class, ExperimentalStdlibApi::class)
internal actual class MemoryPasses actual constructor() {
    private var epoch = GC.lastGCInfo?.epoch ?: 0

    actual fun poll(): MemoryPass? {
        val info = GC.lastGCInfo ?: return null
        val count = info.epoch - epoch
        if (count == 0L) return null
        epoch = info.epoch
        val first = info.firstPauseEndTimeNs - info.firstPauseRequestTimeNs
        val second = (info.secondPauseEndTimeNs ?: 0) - (info.secondPauseRequestTimeNs ?: 0)
        return MemoryPass(count, maxOf(first, second), info.startTimeNs, info.endTimeNs)
    }
}
