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
    fun get(
        key: K,
        make: (K) -> V,
    ): V

    /** La valeur de [key], si elle est déjà calculée. */
    fun find(key: K): V?
}

// --- Les options du lancement (Launch.kt de chaque plateforme, et le README) ---
// Rien à changer dans le code : le menu développeur et le chronomètre sont dans chaque application, et dorment tant
// qu'aucune option ne les demande.

/**
 * Le menu développeur est-il demandé au lancement ? Un bouton en haut de l'écran, ou F2 sur ordinateur, l'ouvre alors
 * par-dessus le jeu, d'où qu'on soit, et mène droit à une étape de l'aventure ou à un autre écran.
 */
internal expect val devAsked: Boolean

/** Le chronomètre d'images (ui/Chrono.kt) est-il demandé au lancement ? */
internal expect val chronoAsked: Boolean

/** La tournée du chronomètre ([solitaire.app.ui.tour]) est-elle demandée au lancement ? Elle allume le chronomètre. */
internal expect val tourAsked: Boolean

// --- Le chronomètre d'images (ui/Chrono.kt) ---

/** L'heure en nanosecondes, sur l'horloge qui date les [MemoryPass]. */
internal expect fun clockNanos(): Long

/** Ce que le ramasse-miettes a fait : [count] passages, le dernier de [start] à [end], et sa plus longue [pause]. */
internal class MemoryPass(
    val count: Long,
    val pause: Long,
    val start: Long,
    val end: Long,
)

internal expect class MemoryPasses() {
    /** Ce qui s'est terminé depuis l'appel précédent, ou rien. */
    fun poll(): MemoryPass?
}
