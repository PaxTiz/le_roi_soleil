package solitaire.app.journey

import org.jetbrains.skia.BlendMode
import org.jetbrains.skia.Canvas
import org.jetbrains.skia.Color4f
import org.jetbrains.skia.FilterBlurMode
import org.jetbrains.skia.FilterMipmap
import org.jetbrains.skia.FilterMode
import org.jetbrains.skia.FilterTileMode
import org.jetbrains.skia.Gradient
import org.jetbrains.skia.Image
import org.jetbrains.skia.MaskFilter
import org.jetbrains.skia.MipmapMode
import org.jetbrains.skia.Paint
import org.jetbrains.skia.PaintMode
import org.jetbrains.skia.PaintStrokeCap
import org.jetbrains.skia.PaintStrokeJoin
import org.jetbrains.skia.Path
import org.jetbrains.skia.PathBuilder
import org.jetbrains.skia.Point
import org.jetbrains.skia.Rect
import org.jetbrains.skia.Shader
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/** Un point du décor : x vers la droite, y vers le haut, z vers le fond. */
data class Spot3(val x: Float, val y: Float, val z: Float) {
    operator fun plus(o: Spot3) = Spot3(x + o.x, y + o.y, z + o.z)
    fun toward(o: Spot3, t: Float) = Spot3(x + (o.x - x) * t, y + (o.y - y) * t, z + (o.z - z) * t)
}

/** Vue plongeante depuis le balcon. L'œil est loin et zoome : les verticales restent presque droites. */
class Camera(val eyeX: Float, val eyeY: Float, val eyeZ: Float, val pitch: Float = PITCH, val focal: Float = FOCAL, val centerX: Float = 620f, val centerY: Float = 587f) {
    private val s = sin(pitch)
    private val c = cos(pitch)

    fun depth(y: Float, z: Float) = -(y - eyeY) * s + (z - eyeZ) * c
    private fun rise(y: Float, z: Float) = (y - eyeY) * c + (z - eyeZ) * s
    fun project(p: Spot3): Point {
        val d = depth(p.y, p.z).coerceAtLeast(0.05f)
        return Point(centerX + focal * (p.x - eyeX) / d, centerY - focal * rise(p.y, p.z) / d)
    }

    /** Pixels par unité du monde, à cet endroit. */
    fun scale(y: Float, z: Float) = focal / depth(y, z).coerceAtLeast(0.05f)

    /** Plonge vers [target] : à 1, la caméra est presque à la verticale et [radius] remplit l'écran. */
    fun dive(target: Spot3, t: Float, radius: Float): Camera {
        if (t <= 0f) return this
        val turn = pitch + (1.48f - pitch) * smooth(t)
        val near = depth(target.y, target.z)
        val distance = near + (7f - near) * smooth(t)
        val zoom = scale(target.y, target.z).toDouble()
        val wanted = zoom * Math.pow(820.0 / radius / zoom, (t * t * (1.6f - 0.6f * t)).toDouble())
        val left = 1 - smooth(t)
        // La cible garde sa place dans l'image au départ, puis glisse vers le centre.
        val view = project(target)
        val lens = (wanted * distance).toFloat()
        val x = (view.x - centerX) * left * distance / lens
        val y = (centerY - view.y) * left * distance / lens
        val down = sin(turn)
        val along = cos(turn)
        return Camera(target.x - x, target.y - y * along + distance * down, target.z - y * down - distance * along, turn, lens, centerX, centerY + (390f - centerY) * smooth(t))
    }

    companion object {
        const val PITCH = 0.7504916f // 43°
        const val FOCAL = 1549f
        fun following(x: Float, y: Float, z: Float) = Camera(x, y + 18.78f, z - 16.98f)
    }
}

fun smooth(t: Float) = t.coerceIn(0f, 1f).let { it * it * (3 - 2 * it) }

/** Dessine au trait d'encre, à plat ou dans la perspective de [camera]. L'unité est celle de l'écran de jeu, 1240 × 780. */
class Pen(val canvas: Canvas, var camera: Camera) {
    private val filler = Paint().apply { isAntiAlias = true }
    private val liner = Paint().apply {
        isAntiAlias = true
        mode = PaintMode.STROKE
        strokeCap = PaintStrokeCap.ROUND
        strokeJoin = PaintStrokeJoin.ROUND
    }

    // --- À plat ---

    fun fill(path: Path, color: Int, alpha: Float = 1f) {
        filler.color = color
        if (alpha < 1f) filler.setAlphaf(alpha.coerceAtLeast(0f))
        canvas.drawPath(path, filler)
    }

    fun line(path: Path, width: Float, color: Int = INK, alpha: Float = 1f) {
        liner.color = color
        liner.strokeWidth = width
        if (alpha < 1f) liner.setAlphaf(alpha.coerceAtLeast(0f))
        canvas.drawPath(path, liner)
    }

    fun shape(path: Path, color: Int, width: Float = 5.5f) {
        fill(path, color)
        if (width > 0) line(path, width)
    }

    inline fun clip(path: Path, draw: () -> Unit) {
        canvas.save()
        canvas.clipPath(path, true)
        draw()
        canvas.restore()
    }

    /** Une forme et son ombre franche. */
    fun shaded(path: Path, color: Int, dark: Int, shade: Path, width: Float = 5.5f) {
        fill(path, color)
        clip(path) { fill(shade, dark) }
        line(path, width)
    }

    fun dot(x: Float, y: Float, r: Float, color: Int, alpha: Float = 1f) {
        filler.color = color
        if (alpha < 1f) filler.setAlphaf(alpha.coerceAtLeast(0f))
        canvas.drawCircle(x, y, r, filler)
    }

    fun coin(x: Float, y: Float, r: Float, color: Int, width: Float) {
        dot(x, y, r, color)
        liner.color = INK
        liner.strokeWidth = width
        canvas.drawCircle(x, y, r, liner)
    }

    fun oval(x: Float, y: Float, rx: Float, ry: Float, color: Int, alpha: Float = 1f) {
        filler.color = color
        if (alpha < 1f) filler.setAlphaf(alpha.coerceAtLeast(0f))
        canvas.drawOval(Rect.makeLTRB(x - rx, y - ry, x + rx, y + ry), filler)
    }

    inline fun at(x: Float, y: Float, scale: Float = 1f, turn: Float = 0f, draw: () -> Unit) {
        canvas.save()
        canvas.translate(x, y)
        if (turn != 0f) canvas.rotate(turn)
        if (scale != 1f) canvas.scale(scale, scale)
        draw()
        canvas.restore()
    }

    /** Lumière qui s'éteint du centre vers le bord. */
    fun glow(x: Float, y: Float, rx: Float, ry: Float, light: Glow, alpha: Float = 1f) {
        if (alpha <= 0.01f) return
        canvas.save()
        canvas.translate(x, y)
        canvas.scale(rx, ry)
        light.paint.setAlphaf(alpha.coerceAtMost(1f))
        canvas.drawCircle(0f, 0f, 1f, light.paint)
        canvas.restore()
    }

    fun picture(image: Image, left: Float, top: Float, width: Float, height: Float, alpha: Float = 1f) {
        val paint = if (alpha < 1f) Paint().apply { setAlphaf(alpha) } else null
        canvas.drawImageRect(image, 0f, 0f, image.width.toFloat(), image.height.toFloat(), left, top, left + width, top + height, FilterMipmap(FilterMode.LINEAR, MipmapMode.LINEAR), paint, false)
    }

    // --- Dans le décor ---

    fun at(p: Spot3): Point = camera.project(p)

    fun outline(points: List<Spot3>): Path = polygon(points.map(::at), closed = true)
    fun trace(points: List<Spot3>): Path = polygon(points.map(::at), closed = false)

    private fun visible(points: List<Spot3>) = points.none { camera.depth(it.y, it.z) < 1f }

    /** Une face plane. */
    fun face(points: List<Spot3>, color: Int, width: Float = 2.6f, alpha: Float = 1f) {
        if (!visible(points)) return
        val path = outline(points)
        fill(path, color, alpha)
        if (width > 0) line(path, width)
        path.close()
    }

    fun wall(x0: Float, x1: Float, y0: Float, y1: Float, z: Float, color: Int, width: Float = 2.2f) =
        face(listOf(Spot3(x0, y0, z), Spot3(x1, y0, z), Spot3(x1, y1, z), Spot3(x0, y1, z)), color, width)

    fun floor(x0: Float, x1: Float, z0: Float, z1: Float, y: Float, color: Int, width: Float = 2.6f) =
        face(listOf(Spot3(x0, y, z0), Spot3(x1, y, z0), Spot3(x1, y, z1), Spot3(x0, y, z1)), color, width)

    /** Un coffre : dessus clair, face moyenne, côté sombre. */
    fun box(x0: Float, x1: Float, y: Float, h: Float, z0: Float, z1: Float, top: Int, front: Int, side: Int, width: Float = 2.6f) {
        fun flank(x: Float) = face(listOf(Spot3(x, y, z0), Spot3(x, y, z1), Spot3(x, y + h, z1), Spot3(x, y + h, z0)), side, width)
        if (x1 < camera.eyeX - .02f) flank(x1)
        if (x0 > camera.eyeX + .02f) flank(x0)
        floor(x0, x1, z0, z1, y + h, top, width)
        wall(x0, x1, y, y + h, z0, front, width)
    }

    /** Une barre ronde. */
    fun rod(points: List<Spot3>, thickness: Float, color: Int) {
        if (!visible(points)) return
        val path = trace(points)
        val size = camera.scale(points[0].y, points[0].z) * thickness
        line(path, size + 4.6f)
        line(path, size, color)
        path.close()
    }

    /** Un cylindre ou un cône tronqué, de rayon [r] en bas et [top] en haut. */
    fun drum(x: Float, y: Float, z: Float, r: Float, h: Float, lid: Int, color: Int, dark: Int, top: Float = r, width: Float = 2.6f) {
        val n = if (camera.scale(y, z) * r > 90) 108 else 36
        val low = ring(x, y, z, r, n)
        val high = ring(x, y + h, z, top, n)
        if (!visible(low + high)) return
        val foot = at(Spot3(x + r * .3f, y - .3f, z - r))
        val head = at(Spot3(x + top * .3f, y + h, z - top))
        val body = hull(low + high)
        val shade = polygon(listOf(Point(head.x, head.y - 900), head, foot, Point(foot.x + 4000, foot.y), Point(foot.x + 4000, head.y - 900)), true)
        shaded(body, color, dark, shade, width)
        if (top > .02f) face(high, lid, width)
        body.close()
        shade.close()
    }

    /** Un disque horizontal, d'autant plus lisse qu'on le voit de près. */
    fun disc(x: Float, y: Float, z: Float, r: Float, color: Int, width: Float) =
        face(ring(x, y, z, r, if (camera.scale(y, z) * r > 90) 108 else 36), color, width)

    fun ball(x: Float, y: Float, z: Float, r: Float, color: Int, dark: Int, light: Int? = null, width: Float = 2.8f) {
        val p = at(Spot3(x, y, z))
        val size = r * camera.scale(y, z)
        at(p.x, p.y, size) {
            shaded(BALL, color, dark, MOON, width / size)
            if (light != null) clip(BALL) { oval(-.3f, -.45f, .42f, .3f, light) }
        }
    }

    /** L'enveloppe à l'écran d'un volume rond. */
    fun hull(points: List<Spot3>): Path = polygon(hullOf(points.map(::at)), closed = true)

    /** L'ombre au pied d'un personnage ou d'un objet. */
    fun shadow(x: Float, y: Float, z: Float, r: Float = .42f) {
        val p = at(Spot3(x + r * .35f, y, z + .03f))
        val size = camera.scale(y, z) * r
        oval(p.x, p.y, size * 1.15f, size * .62f, NIGHT, .3f)
    }

    /** Un dessin plat posé debout : 100 unités de dessin font une unité du décor. */
    inline fun standing(p: Spot3, scale: Float = 1f, draw: () -> Unit) {
        val at = at(p)
        at(at.x, at.y, camera.scale(p.y, p.z) / 100 * scale, draw = draw)
    }

    companion object {
        const val INK = 0xFF1C1826.toInt()
        const val NIGHT = 0xFF120A1C.toInt()
        private val BALL = svg("M-1,0 a1,1 0 0 1 2,0 a1,1 0 0 1 -2,0Z")
        private val MOON = svg("M.62,-1.1 Q.75,.55 -.95,.62 V1.2 H1.2 V-1.1Z")

        fun ring(x: Float, y: Float, z: Float, r: Float, n: Int = 36) = List(n) {
            val a = 2 * PI.toFloat() * it / n
            Spot3(x + r * cos(a), y, z + r * sin(a))
        }

        fun polygon(points: List<Point>, closed: Boolean): Path = PathBuilder().use { builder ->
            builder.addPoly(points.toTypedArray(), closed)
            builder.detach()
        }
    }
}

/** L'enveloppe convexe d'un nuage de points. */
fun hullOf(points: List<Point>): List<Point> {
    val sorted = points.sortedWith(compareBy({ it.x }, { it.y }))
    fun half(list: List<Point>): List<Point> {
        val out = ArrayList<Point>()
        for (p in list) {
            while (out.size > 1 && turn(out[out.size - 2], out.last(), p) <= 0) out.removeLast()
            out += p
        }
        return out.dropLast(1)
    }
    return half(sorted) + half(sorted.reversed())
}

private fun turn(a: Point, b: Point, c: Point) = (b.x - a.x) * (c.y - a.y) - (b.y - a.y) * (c.x - a.x)

/** Ce point est-il dans cette enveloppe convexe ? */
fun List<Point>.surrounds(x: Float, y: Float): Boolean = size > 2 && indices.all { turn(this[it], this[(it + 1) % size], Point(x, y)) >= 0 }

private val paths = ConcurrentHashMap<String, Path>()

/** Un tracé écrit comme dans les maquettes. Lu une seule fois. */
fun svg(d: String): Path = paths.computeIfAbsent(d) { Path.makeFromSVGString(d) }

/** Un dégradé rond, du centre au bord. */
class Glow(color: Int, vararg stops: Pair<Float, Float>) {
    val paint = Paint().apply {
        isAntiAlias = true
        blendMode = BlendMode.SCREEN
        val base = Color4f(color)
        shader = Shader.makeRadialGradient(0f, 0f, 1f, Gradient(Gradient.Colors(stops.map { Color4f(base.r, base.g, base.b, it.second) }.toTypedArray(), stops.map { it.first }.toFloatArray(), FilterTileMode.CLAMP)))
    }
}

fun blur(sigma: Float) = MaskFilter.makeBlur(FilterBlurMode.NORMAL, sigma)

fun flatDistance(a: Spot3, b: Spot3) = hypot(b.x - a.x, b.z - a.z)
