package solitaire.app

import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

// Ce que le dessin commun de Compose ne sait pas faire seul. Sur ordinateur et sur iOS, Compose dessine avec Skia :
// src@skia/Skia.kt. Sur Android, avec le dessin d'Android : src@android/Drawing.kt.

/** Une image des ressources, décodée une fois, avec ses tailles réduites pour rester nette en petit. */
internal expect fun artwork(path: String): ImageBitmap

/** Pose [image] dans le rectangle donné, lissée : Compose ne mêle pas deux tailles réduites, d'où ce dessin à part. */
internal expect fun Canvas.drawArtwork(
    image: ImageBitmap,
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    paint: Paint,
)

/** Un dessin qui ne change pas : la puce graphique le peint une fois, garde le résultat et le repose à chaque image. */
internal expect class Still() {
    /**
     * Pose le dessin de [width] sur [height] dont le coin est en ([left], [top]). [draw] ne le refait que si [key] change.
     * [scale] : les pixels par unité, pour qu'il reste net. [mode] : sa façon de se mélanger à ce qui est dessous.
     */
    fun draw(
        canvas: Canvas,
        key: Any,
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        scale: Float,
        mode: BlendMode = BlendMode.SrcOver,
        draw: (Canvas) -> Unit,
    )
}

/** Ce pinceau floute ce qu'il dessine, d'un écart de [sigma] unités. */
internal expect fun Paint.blurred(sigma: Float): Paint

/** La police variable des ressources, à la graisse [weight]. */
internal expect fun fontOf(
    path: String,
    weight: FontWeight,
): FontFamily

/** Un shader écrit en SkSL, qu'Android lit en AGSL. Sans lui (Android avant la version 13), une couleur unie. */
internal expect class Effect(
    code: String,
) {
    fun uniform(
        name: String,
        vararg values: Float,
    )

    fun brush(): Brush
}
