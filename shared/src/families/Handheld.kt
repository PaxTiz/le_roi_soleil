package solitaire.app.families

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

/**
 * Un téléphone couché : la scène y est réduite de moitié, mais il reste de la place en largeur. Les textes et les boutons
 * y grossissent d'autant. [point] : un point de l'écran, dans l'unité de la scène.
 */
class Handheld(point: Float) {
    /** Ce qui fait passer un texte de 17 unités, le plus courant, à 11 points et demi. */
    val text = (11.5f * point / 17).coerceIn(1.15f, 1.4f)

    /** La hauteur où un bouton réagit : 44 points, de quoi ne pas le manquer. */
    val button = (44 * point).coerceIn(70f, 92f)

    /** Ce que son dessin laisse libre en haut et en bas : on n'en voit que 28 points, à la mesure de son texte. */
    val slack = button * 8 / 44

    /** L'écart entre deux rangées de boutons : leurs marges libres se recouvrent un peu, pour qu'elles restent voisines. */
    val stack = 18 - 2 * slack

    companion object {
        /** La scène est-elle aussi réduite que sur un téléphone, et assez large ? [scale] : une unité, et [dp] : un point, en pixels. */
        fun of(width: Float, scale: Float, dp: Float): Handheld? = if (scale / dp < .68f && width >= 1360) Handheld(dp / scale) else null
    }
}

/** Des textes lisibles sur téléphone ; ailleurs, les mêmes qu'avant. */
@Composable
fun Legible(handheld: Handheld?, content: @Composable () -> Unit) =
    CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, handheld?.text ?: 1f), LocalSlack provides (handheld?.slack ?: 0f), content = content)

/**
 * La marge à gauche de la table, où se tient l'adversaire. Sur téléphone, elle s'élargit pour les boutons, et le
 * personnage rétrécit un peu. Les hauteurs sont celles de ce qui s'y range, de haut en bas.
 */
class Margin private constructor(val width: Float, val handheld: Handheld? = null) {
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
        fun of(width: Float, scale: Float, dp: Float): Margin = Handheld.of(width, scale, dp)?.let { Margin((width - 1009).coerceIn(RAIL, 380f), it) } ?: Wide
    }
}
