package solitaire.app.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import solitaire.app.families.TableTop
import solitaire.app.families.TableTop.grain
import solitaire.app.families.TableTop.shade
import solitaire.app.families.TableTop.wall
import solitaire.app.families.round
import solitaire.app.journey.stage

/**
 * La table du solitaire classique : le même mur et le même noyer que la table des familles, autour d'un tapis
 * dont la lumière suit la partie. Les cotes sont en pixels d'art ; le dessin, en unités de table.
 */
internal object ClassicTable {
    /** Unités de table par pixel d'art : à la taille habituelle de la fenêtre, le classique et les familles se ressemblent. */
    const val UNITS = 2.5f

    /** La marge, côté mur : à gauche, ou à droite si on le demande. Sur téléphone, elle s'élargit avec ses textes. */
    const val RAIL = 100
    private const val EDGE = 2
    private const val RIM = 8
    private const val APRON = 2

    /** Coin du tapis, en unités. */
    const val FELT_CORNER = 14f

    /** Ce que le cadre prend autour du tapis. */
    const val EXTRA_WIDTH = RAIL + 2 * RIM + EDGE
    const val EXTRA_HEIGHT = 2 * EDGE + APRON + 2 * RIM

    const val FELT_LEFT = RAIL + RIM
    const val FELT_TOP = EDGE + RIM

    /** Le tapis, où se posent les cartes, dans une fenêtre de [size] pixels d'art. */
    fun felt(
        size: IntSize,
        rail: Int = RAIL,
        right: Boolean = false,
    ) = body(size, rail, right).let { (from, to) -> IntRect(from + RIM, FELT_TOP, to - RIM, size.height - EDGE - APRON - RIM) }

    /** Les deux bords du bois. */
    private fun body(
        size: IntSize,
        rail: Int,
        right: Boolean,
    ) = if (right) EDGE to size.width - rail else rail to size.width - EDGE

    /** Le mur, la marge et le bois. Rien n'y bouge. */
    fun DrawScope.frame(
        size: IntSize,
        rail: Int,
        right: Boolean,
    ) = stage(Offset.Zero) { pen ->
        with(pen) {
            val w = size.width * UNITS
            val h = size.height * UNITS
            wall(h, w, rail * UNITS, right)
            val (from, to) = body(size, rail, right).let { (from, to) -> from * UNITS to to * UNITS }
            val body = round(from, EDGE * UNITS, to, h - (EDGE + APRON) * UNITS, 20f)
            at(0f, APRON * UNITS) { shape(body, TableTop.WALNUT_DARK, 5f) }
            fill(body, TableTop.WALNUT)
            clip(body) {
                grain(from, 0f, to + EDGE * UNITS, h, 15f)
                line(round(from + 5, EDGE * UNITS + 4, to - 5, h - (EDGE + APRON) * UNITS - 4, 16f), 3f, TableTop.WALNUT_LIGHT)
            }
            line(body, 5f)
        }
    }

    /** Par-dessus la lumière du tapis : l'ombre du cadre et le jonc de laiton. */
    fun DrawScope.trim(
        size: IntSize,
        rail: Int,
        right: Boolean,
    ) = stage(Offset.Zero) { pen ->
        with(pen) {
            val felt = felt(size, rail, right)
            val cloth = round(felt.left * UNITS, felt.top * UNITS, felt.right * UNITS, felt.bottom * UNITS, FELT_CORNER)
            clip(cloth) {
                canvas.save()
                canvas.translate(3f, 7f)
                shade(cloth)
                canvas.restore()
            }
            line(cloth, 9f)
            line(cloth, 4f, TableTop.BRASS)
        }
    }
}
