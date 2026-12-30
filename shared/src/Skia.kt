package solitaire.app

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.asComposeCanvas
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
import org.jetbrains.skia.FilterTileMode
import org.jetbrains.skia.Image
import org.jetbrains.skia.MaskFilter
import org.jetbrains.skia.MipmapMode
import org.jetbrains.skia.Picture
import org.jetbrains.skia.PictureRecorder
import org.jetbrains.skia.Rect
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder
import kotlin.math.ceil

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

/**
 * Un dessin qui ne change pas : la puce graphique le peint une fois, garde le résultat et le repose à chaque image. Skia
 * retrouve ce résultat tant qu'on lui redonne le même enregistrement, à la même échelle.
 */
internal class Still {
    private var key: Any? = null
    private var paints = emptyList<Paint>()
    private var band = Size.Zero

    /**
     * Pose le dessin de [width] sur [height] dont le coin est en ([left], [top]). [draw] ne le refait que si [key] change.
     * [scale] : les pixels par unité, pour qu'il reste net. [mode] : sa façon de se mélanger à ce qui est dessous.
     */
    fun draw(canvas: Canvas, key: Any, left: Float, top: Float, width: Float, height: Float, scale: Float, mode: BlendMode = BlendMode.SrcOver, draw: (Canvas) -> Unit) {
        val now = listOf(key, left, width, height, scale)
        if (now != this.key) {
            val w = ceil(width * scale)
            val h = ceil(height * scale)
            val whole = record(w, h) {
                scale(scale, scale)
                translate(-left, -top)
                draw(asComposeCanvas())
            }
            // Au-delà de quatre millions de pixels, Skia peindrait en plus petit : on coupe en bandes.
            val bands = ceil(w * h / MOST_PIXELS).toInt().coerceAtLeast(1)
            val across = ceil(w / bands)
            paints = List(bands) {
                val part = if (bands == 1) whole else record(across, h) { translate(-it * across, 0f).drawPicture(whole) }
                Paint().apply {
                    blendMode = mode
                    skiaPaint.shader = part.makeShader(FilterTileMode.CLAMP, FilterTileMode.CLAMP, FilterMode.LINEAR)
                }
            }
            band = Size(across, h)
            this.key = now
        }
        canvas.save()
        canvas.translate(left, top)
        // Skia arrondit la taille au-dessus : un rien de trop, et il étirerait l'image d'un pixel, donc la rendrait floue.
        canvas.scale(JUST_UNDER / scale, JUST_UNDER / scale)
        for (paint in paints) {
            canvas.drawRect(0f, 0f, band.width, band.height, paint)
            canvas.translate(band.width, 0f)
        }
        canvas.restore()
    }

    private inline fun record(width: Float, height: Float, draw: org.jetbrains.skia.Canvas.() -> Unit): Picture {
        val recorder = PictureRecorder()
        recorder.beginRecording(Rect.makeWH(width, height)).draw()
        return recorder.finishRecordingAsPicture().also { recorder.close() }
    }

    private companion object {
        const val MOST_PIXELS = 2048f * 2048f
        const val JUST_UNDER = 1 - 1e-6f
    }
}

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
