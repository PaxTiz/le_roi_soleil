package solitaire.app

import java.util.concurrent.ConcurrentHashMap

internal actual fun resource(path: String): ByteArray = Resources::class.java.getResourceAsStream("/$RESOURCES$path")?.use { it.readBytes() } ?: error("Ressource introuvable : $path")

private object Resources

internal actual class Memo<K : Any, V : Any> actual constructor() {
    private val map = ConcurrentHashMap<K, V>()

    actual fun get(
        key: K,
        make: (K) -> V,
    ): V = map.computeIfAbsent(key, make)

    actual fun find(key: K): V? = map[key]
}
