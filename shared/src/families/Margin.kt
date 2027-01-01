package solitaire.app.families

import androidx.compose.runtime.staticCompositionLocalOf
import solitaire.app.kit.Handheld

/**
 * La marge à côté de la table, où se tient l'adversaire : à gauche, ou à droite si [right]. Sur téléphone, elle s'élargit
 * pour les boutons, et le personnage rétrécit un peu. Les hauteurs sont celles de ce qui s'y range, de haut en bas.
 */
class Margin private constructor(
    val width: Float,
    val handheld: Handheld? = null,
    val right: Boolean = false,
) {
    val middle = width / 2

    /** La taille du personnage et de sa loge. */
    val figure = if (handheld == null) 1f else .92f

    /** Le bord gauche de sa loge, large de 250 unités à taille normale. */
    val niche = middle - 125 * figure
    val cage = if (handheld == null) 410f else 312f
    val hand = if (handheld == null) 418f else 312f

    companion object {
        val Wide = Margin(RAIL)

        /** Le plateau d'argent et les niches des familles demandent 1009 unités à eux deux. */
        fun of(
            width: Float,
            scale: Float,
            dp: Float,
            right: Boolean,
        ): Margin = Handheld.of(width, scale, dp)?.let { Margin((width - 1009).coerceIn(RAIL, 380f), it, right) } ?: if (right) Margin(RAIL, right = true) else Wide
    }
}

/** Le joueur préfère les commandes des tables à droite. */
val LocalRightSide = staticCompositionLocalOf { false }
