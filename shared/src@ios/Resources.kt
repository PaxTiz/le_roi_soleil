package solitaire.app

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Foundation.NSBundle
import platform.Foundation.NSData
import platform.Foundation.NSRecursiveLock
import platform.Foundation.dataWithContentsOfFile
import platform.posix.memcpy

/** Les ressources sont rangées dans le paquet de l'application, avec leurs dossiers. */
@OptIn(ExperimentalForeignApi::class)
internal actual fun resource(path: String): ByteArray {
    val data = NSData.dataWithContentsOfFile("${NSBundle.mainBundle.resourcePath}/compose-resources/$RESOURCES$path") ?: error("Ressource introuvable : $path")
    val bytes = ByteArray(data.length.toInt())
    if (bytes.isNotEmpty()) bytes.usePinned { memcpy(it.addressOf(0), data.bytes, data.length) }
    return bytes
}

internal actual class Memo<K : Any, V : Any> actual constructor() {
    private val lock = NSRecursiveLock()
    private val map = HashMap<K, V>()

    actual fun get(
        key: K,
        make: (K) -> V,
    ): V {
        lock.lock()
        try {
            return map.getOrPut(key) { make(key) }
        } finally {
            lock.unlock()
        }
    }

    actual fun find(key: K): V? {
        lock.lock()
        try {
            return map[key]
        } finally {
            lock.unlock()
        }
    }
}
