package solitaire.arteditor

import java.nio.file.Path
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import org.jetbrains.skia.ImageInfo
import org.jetbrains.skia.Rect
import org.jetbrains.skia.SamplingMode
import org.jetbrains.skia.Surface

/** Les pixels d'une image, dans un Bitmap lisible pixel par pixel (pour le trim et les comparaisons). */
fun pixels(image: Image): Bitmap {
    val bmp = Bitmap()
    bmp.allocPixels(ImageInfo(image.width, image.height, ColorType.RGBA_8888, ColorAlphaType.UNPREMUL))
    check(image.readPixels(bmp)) { "impossible de lire les pixels de l'image" }
    return bmp
}

/** Une image recadrée sur ses pixels non transparents, et le décalage de son coin dans l'original. */
data class Trimmed(
    val image: Image,
    val x: Int,
    val y: Int,
)

/** Recadre sur les pixels d'alpha non nul, comme `magick -trim` sur le PNG transparent de WebKit. */
fun trim(image: Image): Trimmed {
    val bmp = pixels(image)
    val w = image.width
    val h = image.height
    var minX = w
    var minY = h
    var maxX = -1
    var maxY = -1
    for (y in 0 until h) {
        for (x in 0 until w) {
            if (bmp.getColor(x, y) ushr 24 != 0) {
                if (x < minX) minX = x
                if (x > maxX) maxX = x
                if (y < minY) minY = y
                if (y > maxY) maxY = y
            }
        }
    }
    if (maxX < 0) return Trimmed(image, 0, 0)
    val out = Surface.makeRasterN32Premul(maxX - minX + 1, maxY - minY + 1)
    out.canvas.drawImage(image, -minX.toFloat(), -minY.toFloat())
    return Trimmed(out.makeImageSnapshot(), minX, minY)
}

/** Écrit l'image en WebP, comme le faisait exporter.sh avec ImageMagick. */
fun writeWebp(
    image: Image,
    file: Path,
    quality: Int = 90,
) {
    file.toFile().writeBytes(checkNotNull(image.encodeToData(EncodedImageFormat.WEBP, quality)).bytes)
}

/** Décode une image (WebP, PNG…) depuis ses octets. */
fun decode(bytes: ByteArray): Image = Image.makeFromEncoded(bytes)

/** Une image recadrée sur le rectangle donné en pixels device, comme le `-crop` de magick. */
fun crop(
    image: Image,
    x: Int,
    y: Int,
    w: Int,
    h: Int,
): Image {
    val out = Surface.makeRasterN32Premul(w, h)
    out.canvas.drawImage(image, -x.toFloat(), -y.toFloat())
    return out.makeImageSnapshot()
}

/** Une image redimensionnée à [w] x [h], comme le `-resize` de magick (cubique de Mitchell par défaut). */
fun scaleTo(
    image: Image,
    w: Int,
    h: Int,
    sampling: SamplingMode = SamplingMode.MITCHELL,
): Image {
    val out = Surface.makeRasterN32Premul(w, h)
    out.canvas.drawImageRect(
        image,
        Rect.makeWH(image.width.toFloat(), image.height.toFloat()),
        Rect.makeWH(w.toFloat(), h.toFloat()),
        sampling,
        null,
        true,
    )
    return out.makeImageSnapshot()
}
