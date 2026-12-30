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
import java.util.Collections
import java.util.WeakHashMap
import java.util.concurrent.ConcurrentHashMap

// Ce que le dessin commun de Compose ne sait pas faire seul. Sur ordinateur, ça passe par Skia ; Android et iOS
// auront chacun leur version de ce fichier.

/** Une image des ressources, décodée une fois pour toutes : la dessiner ne la décode pas de nouveau. */
internal fun artwork(path: String): ImageBitmap {
    val encoded = Image.makeFromEncoded(Platform::class.java.getResourceAsStream(path)!!.readBytes())
    return Bitmap.makeFromImage(encoded).apply { setImmutable() }.asComposeImageBitmap()
}

/**
 * Pose [image] dans ce rectangle, aux coordonnées non entières près. Réduite, elle mêle ses deux tailles précalculées
 * les plus proches : sans ce mélange, elle changerait de netteté d'un coup en s'éloignant. Compose ne le propose pas,
 * et refait l'image Skia, donc ses tailles réduites, à chaque dessin.
 */
internal fun Canvas.drawArtwork(image: ImageBitmap, left: Float, top: Float, width: Float, height: Float, paint: Paint) {
    val skia = skiaImages.getOrPut(image) { Image.makeFromBitmap(image.asSkiaBitmap()) }
    skiaCanvas.drawImageRect(skia, Rect.makeWH(image.width.toFloat(), image.height.toFloat()), Rect.makeXYWH(left, top, width, height), SMOOTH, paint.skiaPaint, false)
}

private val skiaImages: MutableMap<ImageBitmap, Image> = Collections.synchronizedMap(WeakHashMap())
private val SMOOTH = FilterMipmap(FilterMode.LINEAR, MipmapMode.LINEAR)

/** Floute les bords de ce que peint [this]. */
internal fun Paint.blurred(sigma: Float): Paint = apply { skiaPaint.maskFilter = blurs.computeIfAbsent(sigma) { MaskFilter.makeBlur(FilterBlurMode.NORMAL, it) } }

private val blurs = ConcurrentHashMap<Float, MaskFilter>()

/**
 * Un dégradé calculé pixel par pixel par [code], écrit en SkSL. Sur Android, AGSL en dérive et le lit presque tel
 * quel, à partir d'Android 13 ; sur iOS, Compose dessine aussi avec Skia.
 */
internal class Effect(code: String) {
    private val builder = RuntimeShaderBuilder(RuntimeEffect.makeForShader(code))

    fun uniform(name: String, vararg values: Float) = when (values.size) {
        1 -> builder.uniform(name, values[0])
        2 -> builder.uniform(name, values[0], values[1])
        3 -> builder.uniform(name, values[0], values[1], values[2])
        else -> builder.uniform(name, values[0], values[1], values[2], values[3])
    }

    fun brush(): Brush = ShaderBrush(builder.makeShader().asComposeShader())
}

private object Platform
