package solitaire.app

import android.graphics.BitmapFactory
import android.graphics.BlurMaskFilter
import android.graphics.RectF
import android.graphics.RenderNode
import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.nativePaint
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import java.io.File
import kotlin.math.ceil

// Drawing.kt, écrit pour le dessin d'Android. Ordinateur et iOS ont le leur, dans src@skia/.

internal actual fun artwork(path: String): ImageBitmap {
    val bytes = resource(path)
    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: error("Image illisible : $path")
    bitmap.setHasMipMap(true)
    bitmap.prepareToDraw()
    return bitmap.asImageBitmap()
}

internal actual fun Canvas.drawArtwork(
    image: ImageBitmap,
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    paint: Paint,
) {
    val smooth = paint.nativePaint.apply { isFilterBitmap = true }
    nativeCanvas.drawBitmap(image.asAndroidBitmap(), null, RectF(left, top, left + width, top + height), smooth)
}

/** Android garde ce qu'il a peint dans un calque, tant que son enregistrement ne change pas. */
internal actual class Still actual constructor() {
    private var key: Any? = null
    private val node = RenderNode("Still")

    actual fun draw(
        canvas: Canvas,
        key: Any,
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        scale: Float,
        mode: BlendMode,
        draw: (Canvas) -> Unit,
    ) {
        // Dans une image hors écran, comme le plateau peint pour la plongée, il n'y a pas de calque : on dessine tout.
        if (!canvas.nativeCanvas.isHardwareAccelerated) return draw(canvas)
        val now = listOf(key, left, width, height, scale)
        // Android jette ce qu'une image a enregistré dès qu'elle n'est plus dessinée, en quittant l'écran par exemple.
        if (now != this.key || !node.hasDisplayList()) {
            val w = ceil(width * scale).toInt()
            val h = ceil(height * scale).toInt()
            node.setPosition(0, 0, w, h)
            node.setUseCompositingLayer(true, Paint().apply { blendMode = mode }.nativePaint)
            val recording = node.beginRecording(w, h)
            try {
                recording.scale(scale, scale)
                recording.translate(-left, -top)
                draw(Canvas(recording))
            } finally {
                node.endRecording()
            }
            this.key = now
        }
        canvas.save()
        canvas.translate(left, top)
        canvas.scale(1 / scale, 1 / scale)
        canvas.nativeCanvas.drawRenderNode(node)
        canvas.restore()
    }
}

/** Android parle en rayon, Skia en écart : le rayon que Skia convertit en [sigma]. */
internal actual fun Paint.blurred(sigma: Float): Paint =
    apply {
        nativePaint.maskFilter = blurs.get(sigma) { BlurMaskFilter(((it - .5f) / .57735f).coerceAtLeast(.1f), BlurMaskFilter.Blur.NORMAL) }
    }

private val blurs = Memo<Float, BlurMaskFilter>()

/** Android ne lit une police variable que depuis un fichier : on la recopie à côté de l'application. */
internal actual fun fontOf(
    path: String,
    weight: FontWeight,
): FontFamily {
    val file = File(AndroidApp.context.cacheDir, "fonts/${path.substringAfterLast('/')}")
    val bytes = resource(path)
    if (!file.exists() || file.length() != bytes.size.toLong()) {
        file.parentFile?.mkdirs()
        file.writeBytes(bytes)
    }
    return FontFamily(Font(file, weight, variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight))))
}

/** AGSL, le langage de shaders d'Android, lit le SkSL presque tel quel, à partir d'Android 13. */
internal actual class Effect actual constructor(
    code: String,
) {
    private val shader: Any? = if (Build.VERSION.SDK_INT >= 33) RuntimeShader(code) else null

    actual fun uniform(
        name: String,
        vararg values: Float,
    ) {
        if (Build.VERSION.SDK_INT >= 33) (shader as RuntimeShader).setFloatUniform(name, values)
    }

    actual fun brush(): Brush = if (Build.VERSION.SDK_INT >= 33) ShaderBrush(shader as RuntimeShader) else STILL_LIGHT

    private companion object {
        /** La lumière moyenne de la table, sans ondulation. */
        val STILL_LIGHT = SolidColor(Color(0xFF0E3B3F))
    }
}
