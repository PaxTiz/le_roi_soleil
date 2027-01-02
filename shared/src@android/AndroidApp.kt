package solitaire.app

import android.content.Context

/** Ce qu'Android donne au lancement, et que le jeu ne peut pas trouver seul : l'application, et les options passées. */
object AndroidApp {
    internal lateinit var context: Context
        private set
    internal var options: Set<String> = emptySet()
        private set

    /** À appeler avant d'afficher le jeu. [options] : `dev`, `chrono`, `tour` (voir Launch.kt). */
    fun start(
        context: Context,
        options: Set<String>,
    ) {
        this.context = context.applicationContext
        this.options = options
    }
}
