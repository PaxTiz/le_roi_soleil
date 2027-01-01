package solitaire.app

/** La force d'une vibration. */
enum class Pulse { Light, Firm, Heavy }

/** Ce que l'appareil sait faire, ou ce que son propriétaire lui a déjà demandé. */
internal expect object Hardware {
    /** Il sait vibrer, et on le tient en main. */
    val vibrates: Boolean

    /** Un bouton, sur son côté, coupe aussi le son du jeu. */
    val silentSwitch: Boolean

    /** Le système demande de réduire les animations. */
    val calm: Boolean

    fun vibrate(pulse: Pulse)
}
