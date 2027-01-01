package solitaire.app.families

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import solitaire.app.Memo
import solitaire.app.artwork
import solitaire.engine.families.Family
import solitaire.engine.families.Member

val Family.color: Color
    get() =
        when (this) {
            Family.Wig -> Color(0xFFC8402F)
            Family.Knight -> Color(0xFF34609F)
            Family.Actor -> Color(0xFF4C8A3F)
            Family.Puppet -> Color(0xFFCF7F1F)
        }

enum class Mood(
    val file: String,
) {
    Sly("malin"),
    Angry("furieux"),
    Laughing("hilare"),
}

/** Images dessinées par art/exporter.sh, chargées une seule fois. */
object FamilyArt {
    private val cache = Memo<String, ImageBitmap>()

    /** Décode tout d'avance, pendant que le joueur est au menu : la première table s'ouvre sans à-coup. */
    fun warmUp() {
        Member.all.forEach(::face)
        ValetLayers.warmUp()
        LadyLayers.warmUp()
        back
    }

    fun face(who: Member) = image("${who.family.ordinal}-${who.age}")

    val back get() = image("dos")

    /** Où se trouve le symbole de la famille dans l'image d'une carte. */
    val symbolAt = IntOffset(319, 34)
    val symbolSize = IntSize(98, 98)

    private fun image(name: String) =
        cache.get(name) {
            artwork("/families/$name.webp")
        }
}
