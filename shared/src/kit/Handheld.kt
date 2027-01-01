package solitaire.app.kit

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

/**
 * Un téléphone couché : la scène y est réduite de moitié, mais il reste de la place en largeur. Les textes et les boutons
 * y grossissent d'autant. [point] : un point de l'écran, dans l'unité de la scène. [most] : le grossissement au plus.
 */
class Handheld(
    point: Float,
    most: Float = 1.4f,
) {
    /** Ce qui fait passer un texte de 17 unités, le plus courant, à 11 points et demi. */
    val text = (11.5f * point / 17).coerceIn(1.15f, most)

    /** La hauteur où un bouton réagit : 44 points, de quoi ne pas le manquer. */
    val button = (44 * point).coerceIn(70f, 92f * most / 1.4f)

    /** Ce que son dessin laisse libre en haut et en bas : on n'en voit que 28 points, à la mesure de son texte. */
    val slack = button * 8 / 44

    /** L'écart entre deux rangées de boutons : leurs marges libres se recouvrent un peu, pour qu'elles restent voisines. */
    val stack = 18 - 2 * slack

    companion object {
        /** La scène est-elle aussi réduite que sur un téléphone, et assez large ? [scale] : une unité, et [dp] : un point, en pixels. */
        fun of(
            width: Float,
            scale: Float,
            dp: Float,
            most: Float = 1.4f,
        ): Handheld? = if (scale / dp < .68f && width >= 1360) Handheld(dp / scale, most) else null
    }
}

/** Le téléphone sur lequel on joue, s'il y a lieu : les contrôles prennent d'eux-mêmes sa taille. */
val LocalHandheld = staticCompositionLocalOf<Handheld?> { null }

/** De combien le joueur a fait grossir l'interface, selon l'appareil : voir `Settings.grown`. */
val LocalGrowth = staticCompositionLocalOf<(Handheld?) -> Float> { { 1f } }

/** Des textes lisibles sur téléphone, et à la taille que le joueur a choisie. */
@Composable
fun Legible(
    handheld: Handheld?,
    content: @Composable () -> Unit,
) {
    val text = (handheld?.text ?: 1f) * LocalGrowth.current(handheld)
    CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, text), LocalHandheld provides handheld, content = content)
}

/** De combien les textes grossissent ici : ce qui les porte s'élargit d'autant. */
@Composable
fun grown(): Float = LocalDensity.current.fontScale
