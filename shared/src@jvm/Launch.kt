package solitaire.app

/**
 * Les arguments du lancement, donnés par `./kotlin run -m desktopApp -- --dev` : `--dev` ouvre le menu développeur,
 * `--chrono` allume le chronomètre, `--tour` aussi, et joue la tournée. Les tests n'en donnent aucun.
 */
object DesktopApp {
    internal var options: Set<String> = emptySet()
        private set

    /** À appeler avant d'afficher le jeu, avec les arguments de `main`. */
    fun start(args: Array<String>) {
        options = args.toSet()
    }
}

internal actual val devAsked: Boolean get() = "--dev" in DesktopApp.options

internal actual val chronoAsked: Boolean get() = tourAsked || "--chrono" in DesktopApp.options

/** `--tour` suffit : la tournée allume le chronomètre. */
internal actual val tourAsked: Boolean get() = "--tour" in DesktopApp.options
