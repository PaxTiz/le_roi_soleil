package solitaire.app

import java.util.concurrent.ConcurrentHashMap

/** Le Toolchain range les ressources de Compose parmi celles de l'application, avec leurs dossiers. */
internal actual fun resource(path: String): ByteArray =
    AndroidApp.context.assets
        .open("$RESOURCES$path")
        .use { it.readBytes() }

internal actual class Memo<K : Any, V : Any> actual constructor() {
    private val map = ConcurrentHashMap<K, V>()

    actual fun get(
        key: K,
        make: (K) -> V,
    ): V = map.computeIfAbsent(key, make)

    actual fun find(key: K): V? = map[key]
}
