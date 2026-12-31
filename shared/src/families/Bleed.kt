package solitaire.app.families

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate

/**
 * Ce qui reste de la fenêtre autour de la zone sûre : l'îlot ou l'encoche, la barre d'accueil. Les écrans se posent dans
 * la zone sûre ; leurs décors, eux, débordent jusqu'aux bords (docs/MOBILE.md). Nul sur ordinateur.
 */
data class Bleed(val left: Float, val top: Float, val right: Float, val bottom: Float) {
    /** La même, dans une unité [scale] fois plus grande que le pixel. */
    operator fun div(scale: Float) = Bleed(left / scale, top / scale, right / scale, bottom / scale)

    /** Assez pour couvrir les deux côtés à la fois : pour un décor qui se dessine en miroir, comme le théâtre. */
    val across get() = Offset(maxOf(left, right), maxOf(top, bottom))

    /** [rect], agrandi jusqu'aux bords de la fenêtre. */
    fun around(rect: Rect) = Rect(rect.left - left, rect.top - top, rect.right + right, rect.bottom + bottom)

    companion object {
        val None = Bleed(0f, 0f, 0f, 0f)
    }
}

/** En pixels. */
val LocalBleed = staticCompositionLocalOf { Bleed.None }

/** Dessine [draw] sur toute la fenêtre : l'origine passe au coin de la fenêtre, et [draw] reçoit sa taille. */
inline fun DrawScope.overWindow(bleed: Bleed, draw: DrawScope.(Size) -> Unit) =
    translate(-bleed.left, -bleed.top) { draw(Size(size.width + bleed.left + bleed.right, size.height + bleed.top + bleed.bottom)) }

/** Un fond qui déborde de la zone sûre jusqu'aux bords de la fenêtre. */
fun Modifier.bleeding(color: Color, bleed: Bleed) = drawBehind { overWindow(bleed) { drawRect(color, size = it) } }
