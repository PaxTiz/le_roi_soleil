package solitaire.app

import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.asComposeImageBitmap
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

private object Platform
