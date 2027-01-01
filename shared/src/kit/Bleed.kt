package solitaire.app.kit

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.ceil
import solitaire.app.DisplayShape

/**
 * Ce qui reste de la fenêtre autour de l'écran de jeu (docs/MOBILE.md, la zone sûre). Le jeu se pose entre [left],
 * [top], [right] et [bottom] ; ses décors, eux, débordent jusqu'aux bords. Il prend toute la hauteur, mais ce qui se
 * touche reste au-dessus de [floor], la barre d'accueil, où ne passe que le décor. [cutouts] : les encoches, depuis le
 * coin de l'écran de jeu. [corner] : le rayon des coins de l'écran, et [dp] : un point. Nul sur ordinateur.
 */
data class Bleed(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
    val floor: Float = 0f,
    val cutouts: List<Rect> = emptyList(),
    val corner: Float = 0f,
    val dp: Float = 1f,
) {
    /** La même, dans une unité [scale] fois plus grande que le pixel. */
    operator fun div(scale: Float) =
        Bleed(
            left / scale,
            top / scale,
            right / scale,
            bottom / scale,
            floor / scale,
            cutouts.map { Rect(it.left / scale, it.top / scale, it.right / scale, it.bottom / scale) },
            corner / scale,
            dp / scale,
        )

    /** Assez pour couvrir les deux côtés à la fois : pour un décor qui se dessine en miroir, comme le théâtre. */
    val across get() = Offset(maxOf(left, right), maxOf(top, bottom))

    /**
     * De combien remonter ce qui se touche, dans une unité [scale] fois plus grande que le pixel, pour rester au-dessus
     * de la barre d'accueil : [room], la place qu'il laisse déjà sous lui jusqu'au bas de la fenêtre.
     */
    fun lift(
        room: Float,
        scale: Float,
    ) = (floor / scale + 4 - room).coerceAtLeast(0f)

    /** [rect], agrandi jusqu'aux bords de la fenêtre. */
    fun around(rect: Rect) = Rect(rect.left - left, rect.top - top, rect.right + right, rect.bottom + bottom)

    companion object {
        val None = Bleed(0f, 0f, 0f, 0f)

        /**
         * La place du jeu dans une fenêtre de [width] × [height], d'après la forme de l'écran et sa zone sûre
         * ([safeLeft]…, en pixels). Une bande côté encoche, de toute la hauteur : le jeu n'y entre jamais. Ailleurs, juste
         * de quoi tenir hors des coins arrondis. En bas, rien : la barre d'accueil ne garde que le décor. Une plateforme
         * qui ne dit pas où sont ses encoches garde sa zone sûre sur les côtés. [dp] : un point, en pixels.
         */
        fun of(
            width: Float,
            height: Float,
            shape: DisplayShape,
            dp: Float,
            safeLeft: Float,
            safeTop: Float,
            safeRight: Float,
            safeBottom: Float,
        ): Bleed {
            // En pixels entiers : la mise en page arrondit, le décor doit tomber juste sur les bords.
            val corner = ceil(shape.corner * CORNER_SHARE)
            if (shape.cutouts.isEmpty()) {
                return Bleed(maxOf(ceil(safeLeft), corner), ceil(safeTop), maxOf(ceil(safeRight), corner), 0f, ceil(safeBottom), corner = shape.corner, dp = dp)
            }
            var left = corner
            var top = 0f
            var right = corner
            for (cutout in shape.cutouts) {
                // Chaque encoche appartient au bord dont elle est le plus près, et lui demande toute sa profondeur.
                val gap = CUTOUT_GAP * dp
                val near = minOf(cutout.left, width - cutout.right, cutout.top)
                when (near) {
                    cutout.left -> left = maxOf(left, ceil(cutout.right + gap))
                    width - cutout.right -> right = maxOf(right, ceil(width - cutout.left + gap))
                    else -> top = maxOf(top, ceil(cutout.bottom + gap))
                }
            }
            return Bleed(left, top, right, 0f, ceil(safeBottom), shape.cutouts.map { it.translate(-left, -top) }, shape.corner, dp)
        }

        /**
         * Hors d'un coin arrondi de rayon R, ce qui se tient à 0,33 R des deux bords : un iPhone à îlot demande ainsi
         * 18 points sur le côté sans encoche, pour une niche posée à 15 points du haut.
         */
        private const val CORNER_SHARE = .33f

        /** Entre une encoche et le jeu, en points. */
        private const val CUTOUT_GAP = 14f
    }
}

/** En pixels. */
val LocalBleed = staticCompositionLocalOf { Bleed.None }

/** Dessine [draw] sur toute la fenêtre : l'origine passe au coin de la fenêtre, et [draw] reçoit sa taille. */
inline fun DrawScope.overWindow(
    bleed: Bleed,
    draw: DrawScope.(Size) -> Unit,
) = translate(-bleed.left, -bleed.top) { draw(Size(size.width + bleed.left + bleed.right, size.height + bleed.top + bleed.bottom)) }

/** Un fond qui déborde de la zone sûre jusqu'aux bords de la fenêtre. */
fun Modifier.bleeding(
    color: Color,
    bleed: Bleed,
) = drawBehind { overWindow(bleed) { drawRect(color, size = it) } }
