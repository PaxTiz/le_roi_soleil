package solitaire.app.families

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import org.jetbrains.skia.Image
import solitaire.engine.families.Family
import solitaire.engine.families.Member

/** Les couleurs de la table, reprises des illustrations (voir art/). */
object Ink {
    val Line = Color(0xFF1C1826)
    val Paper = Color(0xFFF8EFD9)
    val PaperSoft = Color(0xFFE4D6B4)
    val Gold = Color(0xFFFFD13F)
    val GoldLight = Color(0xFFFFE27F)
    val Good = Color(0xFF4FAE5B)
    val Bad = Color(0xFFD8452F)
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
    private val cache = HashMap<String, ImageBitmap>()

    fun face(who: Member) = image("${who.family.ordinal}-${who.age}")
    val back get() = image("dos")
    fun valet(mood: Mood) = image("valet-${mood.file}")

    private fun image(name: String) = cache.getOrPut(name) {
        val bytes = FamilyArt::class.java.getResourceAsStream("/families/$name.webp")!!.readBytes()
        Image.makeFromEncoded(bytes).toComposeImageBitmap()
    }
}
