package solitaire.app.journey

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.LinearGradientShader
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.PaintingStyle
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RadialGradientShader
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.vector.toPath
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.sin
import solitaire.app.Memo
import solitaire.app.Still
import solitaire.app.drawArtwork

/** Un point du décor : x vers la droite, y vers le haut, z vers le fond. */
data class Spot3(
    val x: Float,
    val y: Float,
    val z: Float,
) {
    operator fun plus(o: Spot3) = Spot3(x + o.x, y + o.y, z + o.z)

    fun toward(
        o: Spot3,
        t: Float,
    ) = Spot3(x + (o.x - x) * t, y + (o.y - y) * t, z + (o.z - z) * t)
}

/** Vue plongeante depuis le balcon. L'œil est loin et zoome : les verticales restent presque droites. */
class Camera(
    val eyeX: Float,
    val eyeY: Float,
    val eyeZ: Float,
    val pitch: Float = PITCH,
    val focal: Float = FOCAL,
    val centerX: Float = 620f,
    val centerY: Float = 587f,
) {
    private val s = sin(pitch)
    private val c = cos(pitch)

    fun depth(
        y: Float,
        z: Float,
    ) = -(y - eyeY) * s + (z - eyeZ) * c

    private fun rise(
        y: Float,
        z: Float,
    ) = (y - eyeY) * c + (z - eyeZ) * s

    fun project(p: Spot3): Offset {
        val d = depth(p.y, p.z).coerceAtLeast(0.05f)
        return Offset(centerX + focal * (p.x - eyeX) / d, centerY - focal * rise(p.y, p.z) / d)
    }

    /** Pixels par unité du monde, à cet endroit. */
    fun scale(
        y: Float,
        z: Float,
    ) = focal / depth(y, z).coerceAtLeast(0.05f)

    /** Plonge vers [target] : à 1, la caméra est presque à la verticale et [radius] remplit l'écran. */
    fun dive(
        target: Spot3,
        t: Float,
        radius: Float,
    ): Camera {
        if (t <= 0f) return this
        val turn = pitch + (1.48f - pitch) * smooth(t)
        val near = depth(target.y, target.z)
        val distance = near + (7f - near) * smooth(t)
        val zoom = scale(target.y, target.z).toDouble()
        val wanted = zoom * (820.0 / radius / zoom).pow((t * t * (1.6f - 0.6f * t)).toDouble())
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

        fun following(
            x: Float,
            y: Float,
            z: Float,
        ) = Camera(x, y + 18.78f, z - 16.98f)
    }
}

fun smooth(t: Float) = t.coerceIn(0f, 1f).let { it * it * (3 - 2 * it) }

/**
 * Dessine au trait d'encre, à plat ou dans la perspective de [camera]. L'unité est celle de l'écran de jeu, 1240 × 780, et
 * [scale] dit combien de pixels elle fait.
 */
class Pen(
    val canvas: Canvas,
    var camera: Camera,
    val scale: Float = 1f,
) {
    private val filler = Paint()
    private val liner =
        Paint().apply {
            style = PaintingStyle.Stroke
            strokeCap = StrokeCap.Round
            strokeJoin = StrokeJoin.Round
        }
    private val tinted = Paint()

    // Des tracés de brouillon pour les formes les plus fréquentes : on en dessine des centaines par image, et un tracé
    // neuf ne libère sa mémoire qu'au passage du ramasse-miettes, d'où des à-coups.
    private val facet = Path()
    private val stick = Path()
    private val bulk = Path()
    private val umbra = Path()
    private val rim = Path()
    private val core = Path()

    // --- À plat ---

    fun fill(
        path: Path,
        color: Int,
        alpha: Float = 1f,
    ) {
        filler.color = Color(color)
        if (alpha < 1f) filler.alpha = alpha.coerceAtLeast(0f)
        canvas.drawPath(path, filler)
    }

    fun line(
        path: Path,
        width: Float,
        color: Int = INK,
        alpha: Float = 1f,
    ) {
        liner.color = Color(color)
        liner.strokeWidth = width
        if (alpha < 1f) liner.alpha = alpha.coerceAtLeast(0f)
        canvas.drawPath(path, liner)
    }

    fun shape(
        path: Path,
        color: Int,
        width: Float = 5.5f,
    ) {
        fill(path, color)
        if (width > 0) line(path, width)
    }

    inline fun clip(
        path: Path,
        draw: () -> Unit,
    ) {
        canvas.save()
        canvas.clipPath(path)
        draw()
        canvas.restore()
    }

    /** Une forme et son ombre franche. */
    fun shaded(
        path: Path,
        color: Int,
        dark: Int,
        shade: Path,
        width: Float = 5.5f,
    ) {
        fill(path, color)
        clip(path) { fill(shade, dark) }
        line(path, width)
    }

    fun dot(
        x: Float,
        y: Float,
        r: Float,
        color: Int,
        alpha: Float = 1f,
    ) {
        filler.color = Color(color)
        if (alpha < 1f) filler.alpha = alpha.coerceAtLeast(0f)
        canvas.drawCircle(Offset(x, y), r, filler)
    }

    fun coin(
        x: Float,
        y: Float,
        r: Float,
        color: Int,
        width: Float,
    ) {
        dot(x, y, r, color)
        liner.color = Color(INK)
        liner.strokeWidth = width
        canvas.drawCircle(Offset(x, y), r, liner)
    }

    fun oval(
        x: Float,
        y: Float,
        rx: Float,
        ry: Float,
        color: Int,
        alpha: Float = 1f,
    ) {
        filler.color = Color(color)
        if (alpha < 1f) filler.alpha = alpha.coerceAtLeast(0f)
        canvas.drawOval(x - rx, y - ry, x + rx, y + ry, filler)
    }

    inline fun at(
        x: Float,
        y: Float,
        scale: Float = 1f,
        turn: Float = 0f,
        draw: () -> Unit,
    ) {
        canvas.save()
        canvas.translate(x, y)
        if (turn != 0f) canvas.rotate(turn)
        if (scale != 1f) canvas.scale(scale, scale)
        draw()
        canvas.restore()
    }

    /** Lumière qui s'éteint du centre vers le bord. */
    fun glow(
        x: Float,
        y: Float,
        rx: Float,
        ry: Float,
        light: Glow,
        alpha: Float = 1f,
    ) {
        if (alpha <= 0.01f) return
        canvas.save()
        canvas.translate(x, y)
        canvas.scale(rx, ry)
        light.paint.alpha = alpha.coerceAtMost(1f)
        canvas.drawCircle(Offset.Zero, 1f, light.paint)
        canvas.restore()
    }

    /** Une image étirée dans ce rectangle. */
    fun picture(
        image: ImageBitmap,
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        alpha: Float = 1f,
    ) {
        tinted.alpha = alpha.coerceIn(0f, 1f)
        canvas.drawArtwork(image, left, top, width, height, tinted)
    }

    /** Recouvre tout ce qu'on voit. */
    fun flood(
        color: Int,
        alpha: Float = 1f,
    ) {
        filler.color = Color(color)
        if (alpha < 1f) filler.alpha = alpha.coerceAtLeast(0f)
        canvas.drawRect(EVERYWHERE, filler)
    }

    /** Dessine à part, puis pose le résultat avec [paint] : sa transparence, sa façon de se mélanger. */
    inline fun layer(
        paint: Paint,
        draw: () -> Unit,
    ) {
        canvas.saveLayer(EVERYWHERE, paint)
        draw()
        canvas.restore()
    }

    fun layer(
        alpha: Float,
        draw: () -> Unit,
    ) = if (alpha >= 1f) draw() else layer(Paint().apply { this.alpha = alpha.coerceAtLeast(0f) }, draw)

    /** Un dessin qu'on garde tant que [key] ne change pas : voir [Still]. */
    internal fun still(
        still: Still,
        key: Any,
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        mode: BlendMode = BlendMode.SrcOver,
        draw: (Pen) -> Unit,
    ) = still.draw(canvas, key, left, top, width, height, scale, mode) { draw(Pen(it, camera, scale)) }

    // --- Dans le décor ---

    fun at(p: Spot3): Offset = camera.project(p)

    fun outline(points: List<Spot3>): Path = polygon(points.map(::at), closed = true)

    fun trace(points: List<Spot3>): Path = polygon(points.map(::at), closed = false)

    private fun visible(points: List<Spot3>) = points.none { camera.depth(it.y, it.z) < 1f }

    // Skia ne sait pas tracer vite un contour à angles ronds : sur iOS, ces contours prenaient presque tout le temps de
    // rendu. Une forme convexe pleine, elle, ne coûte presque rien. Les traits droits et les faces planes en sont donc faits.

    /** Une ligne brisée à bouts ronds, faite d'une forme pleine par segment. Opaque : les formes se recouvrent aux angles. */
    fun stroke(
        points: List<Offset>,
        width: Float,
        color: Int,
    ) {
        val r = width / 2
        // Le demi-tour d'un bout tient en quatre points, ou en treize pour une grosse barre vue de près.
        val step = if (r > 3) 1 else 4
        for (i in 0 until points.size - 1) {
            val a = points[i]
            val b = points[i + 1]
            val length = hypot(b.x - a.x, b.y - a.y)
            if (length < 1e-3f) continue
            val ux = (b.x - a.x) / length * r
            val uy = (b.y - a.y) / length * r
            stick.rewind()
            for (side in 0..1) {
                for (k in 0..12 step step) {
                    val end = if (side == 0) b else a
                    val c = if (side == 0) CAP_COS[k] else -CAP_COS[k]
                    val s = if (side == 0) CAP_SIN[k] else -CAP_SIN[k]
                    val x = end.x + ux * c - uy * s
                    val y = end.y + uy * c + ux * s
                    if (side == 0 && k == 0) stick.moveTo(x, y) else stick.lineTo(x, y)
                }
            }
            stick.close()
            fill(stick, color)
        }
    }

    /**
     * Une forme convexe et son contour : la forme agrandie à l'encre, puis rétrécie en couleur, qui reste dans [core]. Ne
     * dessine rien et rend faux si la forme est creuse, ou plus fine que son trait.
     */
    private fun inked(
        points: List<Offset>,
        color: Int,
        width: Float,
    ): Boolean {
        if (!core.swell(points, -width / 2) || !rim.swell(points, width / 2)) return false
        fill(rim, INK)
        fill(core, color)
        return true
    }

    /** Trace [p] en écartant ses bords de [by], ou en les rapprochant s'il est négatif. Faux si c'est impossible. */
    private fun Path.swell(
        p: List<Offset>,
        by: Float,
    ): Boolean {
        val n = p.size
        if (n < 3) return false
        var area = 0f
        for (i in 0 until n) area += turn(p[0], p[i], p[(i + 1) % n])
        if (abs(area) < 1f) return false
        val out = if (area > 0) by else -by
        rewind()
        // Le bord qui arrive à chaque sommet : son sens, de longueur 1.
        var inX = p[0].x - p[n - 1].x
        var inY = p[0].y - p[n - 1].y
        val last = hypot(inX, inY)
        if (last < .01f) return false
        inX /= last
        inY /= last
        var firstX = 0f
        var firstY = 0f
        var x = 0f
        var y = 0f
        for (i in 0 until n) {
            val a = p[i]
            val b = p[(i + 1) % n]
            var outX = b.x - a.x
            var outY = b.y - a.y
            val length = hypot(outX, outY)
            if (length < .01f) return false
            outX /= length
            outY /= length
            // Un angle rentrant, ou un demi-tour.
            if ((inX * outY - inY * outX) * area < -1e-4f * abs(area)) return false
            val dot = inX * outX + inY * outY
            if (dot < -.98f) return false
            val cornerX = (inY + outY) / (1 + dot) * out
            val cornerY = -(inX + outX) / (1 + dot) * out
            if (by > 0 && dot < .94f) {
                // Dehors, un angle marqué s'arrondit, en trois points.
                val k = by / hypot(cornerX, cornerY)
                if (i == 0) moveTo(a.x + inY * out, a.y - inX * out) else lineTo(a.x + inY * out, a.y - inX * out)
                lineTo(a.x + cornerX * k, a.y + cornerY * k)
                lineTo(a.x + outY * out, a.y - outX * out)
            } else {
                val nextX = a.x + cornerX
                val nextY = a.y + cornerY
                if (i == 0) {
                    moveTo(nextX, nextY)
                    firstX = nextX
                    firstY = nextY
                } else {
                    // Rétréci au point que le bord s'est retourné : il n'y a plus d'intérieur.
                    if (by < 0 && (nextX - x) * inX + (nextY - y) * inY <= 0) return false
                    lineTo(nextX, nextY)
                }
                x = nextX
                y = nextY
            }
            inX = outX
            inY = outY
        }
        if (by < 0 && (firstX - x) * inX + (firstY - y) * inY <= 0) return false
        close()
        return true
    }

    /** Une face plane et convexe, avec [inside] dessiné dedans, sans déborder sur son contour. */
    fun framed(
        points: List<Spot3>,
        color: Int,
        width: Float,
        inside: () -> Unit,
    ) {
        val spots = points.map(::at)
        if (inked(spots, color, width)) return clip(core, inside)
        val path = polygon(spots, closed = true)
        fill(path, color)
        clip(path, inside)
        line(path, width)
    }

    /** Une face plane. */
    fun face(
        points: List<Spot3>,
        color: Int,
        width: Float = 2.6f,
        alpha: Float = 1f,
    ) {
        if (!visible(points)) return
        val spots = points.map(::at)
        if (width > 0 && alpha >= 1f && inked(spots, color, width)) return
        val path = polygon(spots, closed = true, into = facet)
        fill(path, color, alpha)
        if (width > 0) line(path, width)
    }

    fun wall(
        x0: Float,
        x1: Float,
        y0: Float,
        y1: Float,
        z: Float,
        color: Int,
        width: Float = 2.2f,
    ) = face(listOf(Spot3(x0, y0, z), Spot3(x1, y0, z), Spot3(x1, y1, z), Spot3(x0, y1, z)), color, width)

    fun floor(
        x0: Float,
        x1: Float,
        z0: Float,
        z1: Float,
        y: Float,
        color: Int,
        width: Float = 2.6f,
    ) = face(listOf(Spot3(x0, y, z0), Spot3(x1, y, z0), Spot3(x1, y, z1), Spot3(x0, y, z1)), color, width)

    /** Un coffre : dessus clair, face moyenne, côté sombre. */
    fun box(
        x0: Float,
        x1: Float,
        y: Float,
        h: Float,
        z0: Float,
        z1: Float,
        top: Int,
        front: Int,
        side: Int,
        width: Float = 2.6f,
    ) {
        fun flank(x: Float) = face(listOf(Spot3(x, y, z0), Spot3(x, y, z1), Spot3(x, y + h, z1), Spot3(x, y + h, z0)), side, width)
        if (x1 < camera.eyeX - .02f) flank(x1)
        if (x0 > camera.eyeX + .02f) flank(x0)
        floor(x0, x1, z0, z1, y + h, top, width)
        wall(x0, x1, y, y + h, z0, front, width)
    }

    /** Une barre ronde. */
    fun rod(
        points: List<Spot3>,
        thickness: Float,
        color: Int,
    ) {
        if (!visible(points)) return
        val spots = points.map(::at)
        val size = camera.scale(points[0].y, points[0].z) * thickness
        stroke(spots, size + 4.6f, INK)
        stroke(spots, size, color)
    }

    /** Un cylindre ou un cône tronqué, de rayon [r] en bas et [top] en haut. */
    fun drum(
        x: Float,
        y: Float,
        z: Float,
        r: Float,
        h: Float,
        lid: Int,
        color: Int,
        dark: Int,
        top: Float = r,
        width: Float = 2.6f,
    ) {
        val n = if (camera.scale(y, z) * r > 90) 108 else 36
        val low = ring(x, y, z, r, n)
        val high = ring(x, y + h, z, top, n)
        if (!visible(low + high)) return
        val foot = at(Spot3(x + r * .3f, y - .3f, z - r))
        val head = at(Spot3(x + top * .3f, y + h, z - top))
        val around = hullOf((low + high).map(::at))
        val shade = polygon(listOf(Offset(head.x, head.y - 900), head, foot, Offset(foot.x + 4000, foot.y), Offset(foot.x + 4000, head.y - 900)), true, into = umbra)
        if (width > 0 && inked(around, color, width)) {
            clip(core) { fill(shade, dark) }
        } else {
            shaded(polygon(around, closed = true, into = bulk), color, dark, shade, width)
        }
        if (top > .02f) face(high, lid, width)
    }

    /** Un disque horizontal, d'autant plus lisse qu'on le voit de près. */
    fun disc(
        x: Float,
        y: Float,
        z: Float,
        r: Float,
        color: Int,
        width: Float,
    ) = face(ring(x, y, z, r, if (camera.scale(y, z) * r > 90) 108 else 36), color, width)

    fun ball(
        x: Float,
        y: Float,
        z: Float,
        r: Float,
        color: Int,
        dark: Int,
        light: Int? = null,
        width: Float = 2.8f,
    ) {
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
    fun shadow(
        x: Float,
        y: Float,
        z: Float,
        r: Float = .42f,
    ) {
        val p = at(Spot3(x + r * .35f, y, z + .03f))
        val size = camera.scale(y, z) * r
        oval(p.x, p.y, size * 1.15f, size * .62f, NIGHT, .3f)
    }

    /** Un dessin plat posé debout : 100 unités de dessin font une unité du décor. */
    inline fun standing(
        p: Spot3,
        scale: Float = 1f,
        draw: () -> Unit,
    ) {
        val at = at(p)
        at(at.x, at.y, camera.scale(p.y, p.z) / 100 * scale, draw = draw)
    }

    companion object {
        // Un demi-tour, de 15 en 15 degrés.
        private val CAP_COS = FloatArray(13) { cos((-90 + 15 * it) * PI.toFloat() / 180) }
        private val CAP_SIN = FloatArray(13) { sin((-90 + 15 * it) * PI.toFloat() / 180) }

        const val INK = 0xFF1C1826.toInt()
        const val NIGHT = 0xFF120A1C.toInt()

        /** Plus grand que tout ce qu'on peut voir, même en gros plan. */
        val EVERYWHERE = Rect(-1e5f, -1e5f, 1e5f, 1e5f)
        private val BALL = svg("M-1,0 a1,1 0 0 1 2,0 a1,1 0 0 1 -2,0Z")
        private val MOON = svg("M.62,-1.1 Q.75,.55 -.95,.62 V1.2 H1.2 V-1.1Z")

        fun ring(
            x: Float,
            y: Float,
            z: Float,
            r: Float,
            n: Int = 36,
        ) = List(n) {
            val a = 2 * PI.toFloat() * it / n
            Spot3(x + r * cos(a), y, z + r * sin(a))
        }

        /** Relie [points] dans [into], vidé d'abord : un tracé neuf par défaut. */
        fun polygon(
            points: List<Offset>,
            closed: Boolean,
            into: Path = Path(),
        ): Path =
            into.apply {
                rewind()
                points.forEachIndexed { i, p -> if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y) }
                if (closed) close()
            }
    }
}

/** L'enveloppe convexe d'un nuage de points. */
fun hullOf(points: List<Offset>): List<Offset> {
    val sorted = points.sortedWith(compareBy({ it.x }, { it.y }))

    fun half(list: List<Offset>): List<Offset> {
        val out = ArrayList<Offset>()
        for (p in list) {
            while (out.size > 1 && turn(out[out.size - 2], out.last(), p) <= 0) out.removeLast()
            out += p
        }
        return out.dropLast(1)
    }
    return half(sorted) + half(sorted.reversed())
}

private fun turn(
    a: Offset,
    b: Offset,
    c: Offset,
) = (b.x - a.x) * (c.y - a.y) - (b.y - a.y) * (c.x - a.x)

/** Ce point est-il dans cette enveloppe convexe ? */
fun List<Offset>.surrounds(
    x: Float,
    y: Float,
): Boolean = size > 2 && indices.all { turn(this[it], this[(it + 1) % size], Offset(x, y)) >= 0 }

private val paths = Memo<String, Path>()

/** Le tracé décrit pas à pas, d'une traite. */
fun PathBuilder.toPath(): Path = nodes.toPath()

/** Un tracé écrit comme dans les maquettes. Lu une seule fois. */
fun svg(d: String): Path = paths.get(d) { PathParser().parsePathString(it).toPath() }

/**
 * Assombrit ce qui est dessous. Comme [BlendMode.Multiply] tant que tout est opaque, mais la puce graphique sait le faire
 * seule : sur iOS, Skia interrompt le rendu et recopie l'image à chaque Multiply.
 */
internal val SHADE = BlendMode.Modulate

/** Un dégradé rond, du centre au bord. */
class Glow(
    color: Int,
    vararg stops: Pair<Float, Float>,
) {
    val paint =
        Paint().apply {
            blendMode = BlendMode.Screen
            val base = Color(color)
            shader = RadialGradientShader(Offset.Zero, 1f, stops.map { base.copy(alpha = it.second) }, stops.map { it.first })
        }
}

/** Un dégradé en ligne droite, de ([x0], [y0]) à ([x1], [y1]) : chaque arrêt donne une position de 0 à 1 et une couleur. */
fun linear(
    x0: Float,
    y0: Float,
    x1: Float,
    y1: Float,
    vararg stops: Pair<Float, Int>,
): Shader = LinearGradientShader(Offset(x0, y0), Offset(x1, y1), stops.map { Color(it.second) }, stops.map { it.first })

/** Un dégradé rond, de [x], [y] jusqu'à [r]. */
fun radial(
    x: Float,
    y: Float,
    r: Float,
    vararg stops: Pair<Float, Int>,
): Shader = RadialGradientShader(Offset(x, y), r, stops.map { Color(it.second) }, stops.map { it.first })

fun flatDistance(
    a: Spot3,
    b: Spot3,
) = hypot(b.x - a.x, b.z - a.z)
