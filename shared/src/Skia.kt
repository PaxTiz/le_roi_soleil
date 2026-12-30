package solitaire.app

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.asComposeImageBitmap
import androidx.compose.ui.graphics.asComposeShader
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.graphics.skiaCanvas
import androidx.compose.ui.graphics.skiaPaint
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.platform.Font
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.FilterBlurMode
import org.jetbrains.skia.FilterMipmap
import org.jetbrains.skia.FilterMode
import org.jetbrains.skia.Image
import org.jetbrains.skia.MaskFilter
import org.jetbrains.skia.MipmapMode
import org.jetbrains.skia.Rect
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder

// Ce que le dessin commun de Compose ne sait pas faire seul, écrit pour Skia : Compose dessine avec lui sur ordinateur
// et sur iOS, toutes les plateformes construites aujourd'hui. Avec Android, ce fichier passera dans src@skia/, et
// Android écrira le sien. Le Toolchain 0.13 ne relie pas au code commun un groupe qui couvre toutes les plateformes.

internal fun artwork(path: String): ImageBitmap {
    val bitmap = Bitmap.makeFromImage(Image.makeFromEncoded(resource(path))).apply { setImmutable() }
    val image = bitmap.asComposeImageBitmap()
    // Compose referait l'image Skia, donc ses tailles réduites, à chaque dessin : on garde la nôtre.
    skiaImages.get(image) { Image.makeFromBitmap(bitmap) }
    return image
}

internal fun Canvas.drawArtwork(image: ImageBitmap, left: Float, top: Float, width: Float, height: Float, paint: Paint) {
    val skia = skiaImages.find(image) ?: last?.takeIf { it.first === image }?.second ?: Image.makeFromBitmap(image.asSkiaBitmap()).also { last = image to it }
    skiaCanvas.drawImageRect(skia, Rect.makeWH(image.width.toFloat(), image.height.toFloat()), Rect.makeXYWH(left, top, width, height), SMOOTH, paint.skiaPaint, false)
}

private val skiaImages = Memo<ImageBitmap, Image>()

/** La dernière image dessinée qui ne vient pas des ressources, comme le plateau peint pour la plongée. */
private var last: Pair<ImageBitmap, Image>? = null
private val SMOOTH = FilterMipmap(FilterMode.LINEAR, MipmapMode.LINEAR)

internal fun Paint.blurred(sigma: Float): Paint = apply { skiaPaint.maskFilter = blurs.get(sigma) { MaskFilter.makeBlur(FilterBlurMode.NORMAL, it) } }

private val blurs = Memo<Float, MaskFilter>()

internal fun fontOf(path: String, weight: FontWeight): FontFamily = FontFamily(
    Font(path, resource(path), weight, variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight))),
)

internal class Effect(code: String) {
    private val builder = RuntimeShaderBuilder(RuntimeEffect.makeForShader(code))

    fun uniform(name: String, vararg values: Float) {
        when (values.size) {
            1 -> builder.uniform(name, values[0])
            2 -> builder.uniform(name, values[0], values[1])
            3 -> builder.uniform(name, values[0], values[1], values[2])
            else -> builder.uniform(name, values[0], values[1], values[2], values[3])
        }
    }

    fun brush(): Brush = ShaderBrush(builder.makeShader().asComposeShader())
}
