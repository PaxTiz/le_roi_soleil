package solitaire.app

// Ce que le code commun ne sait pas faire seul : chaque plateforme l'écrit dans src@jvm/ et src@ios/. Le dessin qui
// demande Skia est dans Skia.kt ; les sauvegardes dans SaveFile.kt, le son dans Sound.kt.

/** Le contenu d'un fichier des ressources du jeu. [path] commence par « / », comme `/journey/face.webp`. */
internal expect fun resource(path: String): ByteArray

/** Où le Toolchain range les fichiers de shared/composeResources/files/, une fois l'application construite. */
internal const val RESOURCES = "composeResources/solitaire.app.resources/files"

/** Un cache qu'on peut lire et remplir depuis plusieurs fils d'exécution à la fois. */
internal expect class Memo<K : Any, V : Any>() {
    /** La valeur de [key], calculée par [make] la première fois. */
    fun get(key: K, make: (K) -> V): V

    /** La valeur de [key], si elle est déjà calculée. */
    fun find(key: K): V?
}
