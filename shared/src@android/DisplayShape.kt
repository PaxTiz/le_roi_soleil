package solitaire.app

import android.os.Build
import android.view.RoundedCorner
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView

/**
 * Android dit tout : la forme exacte de chaque encoche, et depuis Android 12 le rayon de chaque coin. Les marges de
 * l'encoche, lues ici, préviennent quand elle change de côté, en retournant le téléphone.
 */
@Composable
internal actual fun displayShape(): DisplayShape {
    val view = LocalView.current
    val density = LocalDensity.current
    val direction = LocalLayoutDirection.current
    val cutout = WindowInsets.displayCutout
    val sides = listOf(cutout.getLeft(density, direction), cutout.getTop(density), cutout.getRight(density, direction), cutout.getBottom(density))
    return remember(view, sides) {
        val insets = view.rootWindowInsets ?: return@remember DisplayShape()
        val origin = IntArray(2).also(view::getLocationInWindow)
        val cutouts =
            insets.displayCutout?.boundingRects.orEmpty().filterNot { it.isEmpty }.map {
                Rect((it.left - origin[0]).toFloat(), (it.top - origin[1]).toFloat(), (it.right - origin[0]).toFloat(), (it.bottom - origin[1]).toFloat())
            }
        val corner =
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                0
            } else {
                listOf(
                    RoundedCorner.POSITION_TOP_LEFT,
                    RoundedCorner.POSITION_TOP_RIGHT,
                    RoundedCorner.POSITION_BOTTOM_LEFT,
                    RoundedCorner.POSITION_BOTTOM_RIGHT,
                ).maxOf { insets.getRoundedCorner(it)?.radius ?: 0 }
            }
        DisplayShape(cutouts, corner.toFloat())
    }
}
