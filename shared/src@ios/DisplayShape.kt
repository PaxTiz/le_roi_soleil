package solitaire.app

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.uikit.LocalUIViewController
import kotlinx.coroutines.delay
import platform.UIKit.UIInterfaceOrientationLandscapeLeft
import platform.UIKit.UIInterfaceOrientationLandscapeRight
import platform.UIKit.UIViewController

/**
 * iOS ne dit ni où est l'îlot, ni le rayon des coins : seulement une zone sûre, la même des deux côtés. Sa largeur
 * suffit à reconnaître la famille de l'iPhone, et le sens de l'écran, le côté de l'îlot. Les tailles sont celles
 * d'Apple, arrondies vers le haut pour couvrir toute la famille.
 */
@Composable
internal actual fun displayShape(): DisplayShape {
    val controller = LocalUIViewController.current
    var island by remember { mutableStateOf(islandSide(controller)) }
    // Un demi-tour ne change pas la taille de l'écran : rien ne le signale à Compose, on le guette.
    LaunchedEffect(controller) {
        while (true) {
            island = islandSide(controller)
            delay(400)
        }
    }
    val density = LocalDensity.current
    val direction = LocalLayoutDirection.current
    val safe = WindowInsets.safeDrawing
    val point = density.density
    val side = maxOf(safe.getLeft(density, direction), safe.getRight(density, direction)) / point
    val window = LocalWindowInfo.current.containerSize
    return remember(side, island, window, point) {
        val family =
            when {
                side >= 55 -> Family.Island
                side >= 40 -> Family.Notch
                else -> null
            }
        val corner = (family?.corner ?: if (safe.getBottom(density) > 0) 20f else 0f) * point
        val at = island ?: return@remember DisplayShape(corner = corner)
        family ?: return@remember DisplayShape(corner = corner)
        val width = family.width * point
        val height = family.height * point
        val top = (window.height - height) / 2
        val left = if (at == Side.Left) family.edge * point else window.width - family.edge * point - width
        DisplayShape(listOf(Rect(left, top, left + width, top + height)), corner)
    }
}

/** En points : l'écart au bord, la taille couchée, et le rayon des coins de l'écran. */
private enum class Family(
    val edge: Float,
    val width: Float,
    val height: Float,
    val corner: Float,
) {
    /** L'îlot dynamique, de l'iPhone 14 Pro à l'iPhone 17. */
    Island(11f, 37f, 126f, 62f),

    /** L'encoche, de l'iPhone X à l'iPhone 14. */
    Notch(0f, 32f, 210f, 47f),
}

private enum class Side { Left, Right }

/** Couché « à gauche », le bouton d'accueil serait à gauche : le haut du téléphone, et son îlot, sont à droite. */
private fun islandSide(controller: UIViewController): Side? =
    when (
        controller.view.window
            ?.windowScene
            ?.interfaceOrientation
    ) {
        UIInterfaceOrientationLandscapeLeft -> Side.Right
        UIInterfaceOrientationLandscapeRight -> Side.Left
        else -> null
    }
