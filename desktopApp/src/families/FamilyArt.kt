package solitaire.app.families

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import org.jetbrains.skia.Image
import solitaire.engine.families.Family
import solitaire.engine.families.Member
import java.util.concurrent.ConcurrentHashMap

/** Les couleurs de la table, reprises des illustrations (voir art/). */
object Ink {
    val Line = Color(0xFF1C1826)
    val Paper = Color(0xFFF8EFD9)
    val PaperSoft = Color(0xFFE4D6B4)
    val Gold = Color(0xFFFFD13F)
    val GoldLight = Color(0xFFFFE27F)
    /** Le doré des moulures, plus sourd que celui des boutons. */
    val Gilt = Color(0xFFC99A45)
    val Good = Color(0xFF4FAE5B)
    val Bad = Color(0xFFD8452F)
    val Wax = Color(0xFFB3261E)

    /** Les cadres des deux camps. */
    val LightFrame = Color(0xFFF4EAD3)
    val DarkFrame = Color(0xFF2A2440)
    val Night = Color(0xFF14363A)
    val Table = Color(0xFF2F6F6A)
    val Wall = Color(0xFF3A2436)
    val WallLight = Color(0xFF452B41)
}

val Family.color: Color
    get() = when (this) {
        Family.Pirate -> Color(0xFFC8402F)
        Family.Dino -> Color(0xFF4C8A3F)
        Family.Ghost -> Color(0xFF6A58B8)
        Family.Robot -> Color(0xFFCF7F1F)
    }

enum class Mood(val file: String) { Sly("malin"), Angry("furieux"), Laughing("hilare") }

/** Images dessinées par art/exporter.sh, chargées une seule fois. */
object FamilyArt {
    private val cache = ConcurrentHashMap<String, ImageBitmap>()

    /** Décode tout d'avance, pendant que le joueur est au menu : la première table s'ouvre sans à-coup. */
    fun warmUp() {
        Member.all.forEach(::face)
        Mood.entries.forEach(::valet)
        back
    }

    fun face(who: Member) = image("${who.family.ordinal}-${who.age}")
    val back get() = image("dos")
    fun valet(mood: Mood) = image("valet-${mood.file}")

    /** Où se trouve le symbole de la famille dans l'image d'une carte. */
    val symbolAt = IntOffset(319, 34)
    val symbolSize = IntSize(98, 98)

    private fun image(name: String) = cache.computeIfAbsent(name) {
        val bytes = FamilyArt::class.java.getResourceAsStream("/families/$name.webp")!!.readBytes()
        Image.makeFromEncoded(bytes).toComposeImageBitmap()
    }
}
