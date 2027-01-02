package solitaire.arteditor

import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import org.jetbrains.skia.Canvas
import org.jetbrains.skia.ClipMode
import org.jetbrains.skia.Color4f
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorChannel
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.FilterTileMode
import org.jetbrains.skia.Font
import org.jetbrains.skia.FontEdging
import org.jetbrains.skia.FontHinting
import org.jetbrains.skia.FontMgr
import org.jetbrains.skia.FontStyle
import org.jetbrains.skia.FontVariation
import org.jetbrains.skia.Gradient
import org.jetbrains.skia.IRect
import org.jetbrains.skia.Image
import org.jetbrains.skia.ImageFilter
import org.jetbrains.skia.ImageInfo
import org.jetbrains.skia.Matrix33
import org.jetbrains.skia.Paint
import org.jetbrains.skia.PaintMode
import org.jetbrains.skia.PaintStrokeCap
import org.jetbrains.skia.Path
import org.jetbrains.skia.Point
import org.jetbrains.skia.Rect
import org.jetbrains.skia.SamplingMode
import org.jetbrains.skia.Shader
import org.jetbrains.skia.Surface
import org.jetbrains.skia.Typeface

/**
 * Dessine les [Node] avec Skia, comme WebKit dessinait le SVG des scripts Python.
 * Le rendu se fait hors écran, sur une surface raster transparente, à raison de [scale] pixels par unité.
 *
 * L'ondulation « fait main » (feTurbulence + feDisplacementMap) est reproduite au pixel près :
 * le bruit est celui de l'implémentation logicielle de WebKit (voir [Turbulence]), évalué — comme
 * WebKit le fait — au point CTM⁻¹(pixel + (1, 1)) de l'espace utilisateur de l'élément filtré,
 * dans une image à la résolution device que Skia échantillonne ensuite 1:1.
 */
class Render(
    fontFile: String,
) {
    private val lexend: Typeface = FontMgr.default.makeFromFile(fontFile) ?: error("police introuvable : $fontFile")
    private val fonts = mutableMapOf<Triple<Family, Float, Int>, Font>()

    /** Le bruit de l'ondulation : feTurbulence type="fractalNoise" baseFrequency=".022" numOctaves="2" seed="3". */
    private val ondulation = Turbulence(Turbulence.Type.FractalNoise, 0.022f, 0.022f, 2, 3)

    /** Le grain du papier : feTurbulence baseFrequency=".35 .5" numOctaves="4" seed="11" (filter#papier). */
    private val papier = Turbulence(Turbulence.Type.FractalNoise, 0.35f, 0.5f, 4, 11)

    /** Les images de déplacement déjà générées, indexées par transformation et région (tous les calques partagent la même). */
    private val déplacementCache = mutableMapOf<CléDéplacement, ImageFilter>()

    private data class CléDéplacement(
        val xf: Affine,
        val région: Rect,
        val effet: Effect,
    )

    /** La police à la famille, taille et graisse voulues ; Lexend est variable (axe wght), Cochin non. */
    private fun font(
        family: Family,
        size: Float,
        weight: Int,
    ): Font =
        fonts.getOrPut(Triple(family, size, weight)) {
            val tf =
                when (family) {
                    // Lexend est une police variable : la graisse passe par l'axe wght.
                    Family.Lexend -> {
                        if (weight == 400) lexend else lexend.makeClone(FontVariation("wght", weight.toFloat()))
                    }

                    // Cochin n'est pas variable : WebKit choisissait la graisse Cochin-Bold.
                    Family.Cochin -> {
                        val style = if (weight >= 700) FontStyle.BOLD else FontStyle.NORMAL
                        FontMgr.default.matchFamilyStyle("Cochin", style)
                            ?: FontMgr.default.matchFamilyStyle("Georgia", style)
                            ?: lexend
                    }
                }
            Font(tf, size).apply {
                // Comme CoreText, qui rendait le SVG dans WebKit : pas de hinting, métriques linéaires.
                hinting = FontHinting.NONE
                edging = FontEdging.ANTI_ALIAS
                isLinearMetrics = true
                isBaselineSnapped = false
                isSubpixel = false
            }
        }

    /** Rend [root] dans une image de [width] x [height] pixels, à [scale] pixels par unité. */
    fun render(
        root: Node,
        width: Int,
        height: Int,
        scale: Float = 1f,
    ): Image {
        val surface = Surface.makeRasterN32Premul(width, height)
        val canvas = surface.canvas
        canvas.clear(0)
        canvas.scale(scale, scale)
        draw(canvas, root, Affine(scale, 0f, 0f, scale, 0f, 0f))
        return surface.makeImageSnapshot()
    }

    private fun draw(
        canvas: Canvas,
        node: Node,
        xf: Affine,
    ) {
        when (node) {
            is Shape -> drawShape(canvas, node)
            is Text -> drawText(canvas, node)
            is Group -> drawGroup(canvas, node, xf)
            is ImageNode -> drawImageNode(canvas, node)
        }
    }

    /** Le `<image>` SVG : une image matricielle étirée dans son rectangle, filtrée bilinéairement. */
    private fun drawImageNode(
        canvas: Canvas,
        n: ImageNode,
    ) {
        canvas.drawImageRect(
            n.image,
            Rect.makeWH(n.image.width.toFloat(), n.image.height.toFloat()),
            Rect.makeXYWH(n.x, n.y, n.w, n.h),
            SamplingMode.LINEAR,
            null,
            true,
        )
    }

    private fun drawShape(
        canvas: Canvas,
        s: Shape,
    ) {
        val layer = if (s.opacity != 1f) canvas.saveLayer(null, Paint().apply { setAlphaf(s.opacity) }) else -1
        when (val f = s.fill) {
            null -> {}

            is Fill.Solid -> {
                canvas.drawPath(
                    s.path,
                    Paint().apply {
                        isAntiAlias = true
                        mode = PaintMode.FILL
                        color = f.color
                    },
                )
            }

            is Fill.Hatch -> {
                drawHatch(canvas, s.path, f.color)
            }

            is Fill.Radial -> {
                // objectBoundingBox : le dégradé est défini dans le carré unité, puis étiré sur la boîte de la forme.
                val b = s.path.bounds
                val dégradé =
                    Gradient(
                        Gradient.Colors(
                            f.stops.map { it.second }.toTypedArray(),
                            f.stops.map { it.first }.toFloatArray(),
                            FilterTileMode.CLAMP,
                        ),
                        Gradient.Interpolation(),
                    )
                val matrice =
                    Matrix33.makeTranslate(b.left, b.top).makePreScale(b.width, b.height)
                canvas.drawPath(
                    s.path,
                    Paint().apply {
                        isAntiAlias = true
                        mode = PaintMode.FILL
                        shader = Shader.makeRadialGradient(Point(f.cx, f.cy), f.r, dégradé, matrice)
                    },
                )
            }
        }
        // En SVG, stroke-width="0" ne trace rien (Skia dessinerait un hairline d'1 pixel).
        if (s.stroke != null && s.stroke.width > 0f) {
            canvas.drawPath(
                s.path,
                Paint().apply {
                    isAntiAlias = true
                    mode = PaintMode.STROKE
                    color = s.stroke.color
                    strokeWidth = s.stroke.width
                    strokeCap = s.stroke.cap
                    strokeJoin = s.stroke.join
                },
            )
        }
        if (layer >= 0) canvas.restoreToCount(layer)
    }

    /**
     * Les hachures du motif « fin » : dans le repère du motif tourné de -45°, des rayures
     * horizontales de v = 7k à 7k + 2.2. Dessinées en vectoriel, nettes à toute échelle.
     */
    private fun drawHatch(
        canvas: Canvas,
        path: Path,
        color: Int,
    ) {
        val b = path.bounds
        val angle = Math.toRadians(-45.0)
        val ux = cos(angle).toFloat()
        val uy = sin(angle).toFloat()
        val vx = -uy
        val vy = ux
        val corners = listOf(b.left to b.top, b.right to b.top, b.left to b.bottom, b.right to b.bottom)
        val us = corners.map { (x, y) -> ux * x + uy * y }
        val vs = corners.map { (x, y) -> vx * x + vy * y }
        val u0 = us.min() - 2f
        val u1 = us.max() + 2f
        canvas.save()
        canvas.clipPath(path, ClipMode.INTERSECT, true)
        val paint =
            Paint().apply {
                isAntiAlias = true
                mode = PaintMode.STROKE
                this.color = color
                strokeWidth = 2.2f
                strokeCap = PaintStrokeCap.BUTT
            }
        var k = floor(vs.min() / 7f).toInt()
        while (7f * k <= vs.max() + 2f) {
            val o = 7f * k + 1.1f
            val qx = vx * o
            val qy = vy * o
            canvas.drawLine(qx + ux * u0, qy + uy * u0, qx + ux * u1, qy + uy * u1, paint)
            k++
        }
        canvas.restore()
    }

    private fun drawText(
        canvas: Canvas,
        t: Text,
    ) {
        val font = font(t.family, t.size, t.weight)
        val paint =
            Paint().apply {
                isAntiAlias = true
                color = t.fill
            }
        val width = font.measureTextWidth(t.text, paint) + t.letterSpacing * (t.text.length - 1).coerceAtLeast(0)
        val x =
            when (t.anchor) {
                Anchor.Start -> t.x
                Anchor.Middle -> t.x - width / 2f
                Anchor.End -> t.x - width
            }
        if (t.letterSpacing == 0f) {
            canvas.drawString(t.text, x, t.y, font, paint)
        } else {
            var cx = x
            for (ch in t.text) {
                val s = ch.toString()
                canvas.drawString(s, cx, t.y, font, paint)
                cx += font.measureTextWidth(s, paint) + t.letterSpacing
            }
        }
    }

    private fun drawGroup(
        canvas: Canvas,
        g: Group,
        xf: Affine,
    ) {
        val count = canvas.save()
        canvas.translate(g.tx, g.ty)
        if (g.rot != 0f) {
            if (g.rotX != 0f || g.rotY != 0f) canvas.rotate(g.rot, g.rotX, g.rotY) else canvas.rotate(g.rot)
        }
        if (g.sx != 1f || g.sy != 1f) canvas.scale(g.sx, g.sy)
        val gxf = xf * affine(g)
        var layer = -1
        if (g.effect != null || g.opacity != 1f || g.blend != null) {
            val région = region(g)
            val paint = Paint()
            if (g.opacity != 1f) paint.setAlphaf(g.opacity)
            if (g.blend != null) paint.blendMode = g.blend
            if (g.effect != null) {
                val filtre = filtre(g.effect, gxf, région)
                paint.imageFilter = filtre.first
                layer = canvas.saveLayer(filtre.second, paint)
            } else {
                layer = canvas.saveLayer(région, paint)
            }
        }
        if (g.clip != null) canvas.clipPath(g.clip, ClipMode.INTERSECT, true)
        for (c in g.children) draw(canvas, c, gxf)
        if (layer >= 0) canvas.restoreToCount(layer)
        canvas.restoreToCount(count)
    }

    /** La région du filtre, dans l'espace local du groupe (après sa transformation), comme le SVG. */
    private fun region(g: Group): Rect? =
        when (g.effect) {
            Effect.WobbleCalque -> {
                Rect.makeLTRB(-260f, -230f, 260f, 350f)
            }

            Effect.WobbleDame -> {
                Rect.makeLTRB(-260f, -260f, 260f, 360f)
            }

            Effect.WobbleMain -> {
                bounds(g.children)?.let {
                    Rect.makeLTRB(
                        it.left - 0.05f * it.width,
                        it.top - 0.05f * it.height,
                        it.right + 0.05f * it.width,
                        it.bottom + 0.05f * it.height,
                    )
                }
            }

            Effect.Paper -> {
                bounds(g.children)
            }

            null -> {
                null
            }
        }

    /**
     * Le filtre et les bornes de la couche, dans l'espace local. Pour l'ondulation, l'image de
     * déplacement est générée à la résolution device sur la région arrondie à l'entier, comme le
     * fait WebKit (enclosingIntRect), puis placée pour que Skia lise le pixel exact.
     */
    private fun filtre(
        effet: Effect,
        gxf: Affine,
        région: Rect?,
    ): Pair<ImageFilter, Rect?> {
        if (région == null) return ImageFilter.makeOffset(0f, 0f, null, null) to null
        val clé = CléDéplacement(gxf, région, effet)
        déplacementCache[clé]?.let { return it to gxf.inverse().mapRect(devRect(gxf, région).let { Rect.makeLTRB(it.left.toFloat(), it.top.toFloat(), it.right.toFloat(), it.bottom.toFloat()) }) }
        val dev = devRect(gxf, région)
        val w = dev.width
        val h = dev.height
        val inverse = gxf.inverse()
        // Pixel device (dev.left + i, dev.top + j) : WebKit lit le bruit en CTM⁻¹(pixel + (1, 1)).
        val bytes = ByteArray(w * h * 4)
        when (effet) {
            Effect.WobbleMain, Effect.WobbleCalque, Effect.WobbleDame -> {
                for (j in 0 until h) {
                    for (i in 0 until w) {
                        val p = inverse.mapPoint((dev.left + i + 1).toFloat(), (dev.top + j + 1).toFloat())
                        val r = ondulation.valueAt(p.x, p.y, 0)
                        val g = ondulation.valueAt(p.x, p.y, 1)
                        val k = (j * w + i) * 4
                        bytes[k] = r.toByte()
                        bytes[k + 1] = g.toByte()
                        bytes[k + 2] = 0
                        bytes[k + 3] = 255.toByte() // opaque : Skia ne prémultipliera pas les canaux lus
                    }
                }
            }

            Effect.Paper -> {
                // feTurbulence baseFrequency=".35 .5" numOctaves="4" seed="11" : l'alpha est la
                // carte de relief, puis feDiffuseLighting est calculé ici même (voir eclairagePapier).
                val alpha = ByteArray(w * h)
                for (j in 0 until h) {
                    for (i in 0 until w) {
                        val p = inverse.mapPoint((dev.left + i + 1).toFloat(), (dev.top + j + 1).toFloat())
                        alpha[j * w + i] = papier.valueAt(p.x, p.y, 3).toByte()
                    }
                }
                val eclaire = eclairagePapier(alpha, w, h)
                for (k in bytes.indices) bytes[k] = eclaire[k]
            }
        }
        val image = Image.makeRaster(ImageInfo(w, h, ColorType.RGBA_8888, ColorAlphaType.UNPREMUL), bytes, w * 4)
        val dst = inverse.mapRect(Rect.makeLTRB(dev.left.toFloat(), dev.top.toFloat(), dev.right.toFloat(), dev.bottom.toFloat()))
        val posé = ImageFilter.makeImage(image, Rect.makeWH(w.toFloat(), h.toFloat()), dst, SamplingMode.LINEAR)
        val crop = IRect.makeLTRB(floor(dst.left).toInt(), floor(dst.top).toInt(), ceil(dst.right).toInt(), ceil(dst.bottom).toInt())
        val filtre =
            when (effet) {
                Effect.WobbleMain, Effect.WobbleCalque, Effect.WobbleDame -> {
                    // feDisplacementMap scale="7" xChannelSelector="R" yChannelSelector="G".
                    ImageFilter.makeDisplacementMap(ColorChannel.R, ColorChannel.G, 7f, posé, null, crop)
                }

                Effect.Paper -> {
                    // Les octets sont déjà éclairés et ré-encodés sRGB : il ne reste qu'à poser l'image.
                    posé
                }
            }
        déplacementCache[clé] = filtre
        return filtre to dst
    }

    /**
     * L'éclairage diffus du filtre « papier », reproduit de WebKit à l'octet près
     * (FELightingSoftwareApplier.cpp, FELightingSoftwareApplierInlines.h,
     * FELightingSoftwareParallelApplier.cpp, DistantLightSource.cpp) : normales de Sobel sur
     * l'alpha, facteurs négatifs (-1/4 à l'intérieur, -2/3 aux coins, -1/3 et -1/2 sur les bords),
     * surfaceScale divisé par 255, lumière distante (azimuth 225, élévation 56), couleur de
     * lumière résolue en linearRGB, troncature à l'octet, puis ré-encodage linéaire → sRGB
     * en sortie de chaîne de filtres (défaut de color-interpolation-filters).
     */
    private fun eclairagePapier(
        alpha: ByteArray,
        w: Int,
        h: Int,
    ): ByteArray {
        val ss = 1.5f / 255f // surfaceScale="1.5", divisé par 255 dans WebKit
        val kd = 1.2f // diffuseConstant="1.2"
        // Vecteur de la lumière distante : (cos az · cos el, sin az · cos el, sin el), de longueur 1.
        val az = Math.toRadians(225.0)
        val el = Math.toRadians(56.0)
        val lx = (cos(az) * cos(el)).toFloat()
        val ly = (sin(az) * cos(el)).toFloat()
        val lz = sin(el).toFloat()
        // lighting-color="#fffaf0" résolu dans l'espace de travail linearRGB (flottants 0..1).
        val cx = 1f
        val cy = srgbVersLineaireFlottant(250)
        val cz = srgbVersLineaireFlottant(240)
        val out = ByteArray(w * h * 4)

        fun a(
            x: Int,
            y: Int,
        ): Int = alpha[y * w + x].toInt() and 0xff

        for (y in 0 until h) {
            for (x in 0 until w) {
                val nx: Int
                val ny: Int
                val fx: Float
                val fy: Float
                when {
                    x == 0 && y == 0 -> {
                        val c = a(0, 0)
                        val r = a(1, 0)
                        val b = a(0, 1)
                        val br = a(1, 1)
                        nx = -2 * c + 2 * r - b + br
                        ny = -2 * c - r + 2 * b + br
                        fx = -2f / 3f
                        fy = -2f / 3f
                    }

                    x == w - 1 && y == 0 -> {
                        val l = a(w - 2, 0)
                        val c = a(w - 1, 0)
                        val bl = a(w - 2, 1)
                        val b = a(w - 1, 1)
                        nx = -2 * l + 2 * c - bl + b
                        ny = -l - 2 * c + bl + 2 * b
                        fx = -2f / 3f
                        fy = -2f / 3f
                    }

                    x == 0 && y == h - 1 -> {
                        val c = a(0, h - 1)
                        val r = a(1, h - 1)
                        val t = a(0, h - 2)
                        val tr = a(1, h - 2)
                        nx = -t + tr - 2 * c + 2 * r
                        ny = -2 * t - tr + 2 * c + r
                        fx = -2f / 3f
                        fy = -2f / 3f
                    }

                    x == w - 1 && y == h - 1 -> {
                        val l = a(w - 2, h - 1)
                        val c = a(w - 1, h - 1)
                        val tl = a(w - 2, h - 2)
                        val t = a(w - 1, h - 2)
                        nx = -tl + t - 2 * l + 2 * c
                        ny = -tl - 2 * t + l + 2 * c
                        fx = -2f / 3f
                        fy = -2f / 3f
                    }

                    y == 0 -> {
                        val l = a(x - 1, 0)
                        val c = a(x, 0)
                        val r = a(x + 1, 0)
                        val bl = a(x - 1, 1)
                        val b = a(x, 1)
                        val br = a(x + 1, 1)
                        nx = -2 * l + 2 * r - bl + br
                        ny = -l - 2 * c - r + bl + 2 * b + br
                        fx = -1f / 3f
                        fy = -1f / 2f
                    }

                    y == h - 1 -> {
                        val l = a(x - 1, h - 1)
                        val c = a(x, h - 1)
                        val r = a(x + 1, h - 1)
                        val tl = a(x - 1, h - 2)
                        val t = a(x, h - 2)
                        val tr = a(x + 1, h - 2)
                        nx = -2 * l + 2 * r - tl + tr
                        ny = -tl - 2 * t - tr + l + 2 * c + r
                        fx = -1f / 3f
                        fy = -1f / 2f
                    }

                    x == 0 -> {
                        val c = a(0, y)
                        val r = a(1, y)
                        val t = a(0, y - 1)
                        val tr = a(1, y - 1)
                        val b = a(0, y + 1)
                        val br = a(1, y + 1)
                        nx = -t + tr - 2 * c + 2 * r - b + br
                        ny = -2 * t - tr + 2 * b + br
                        fx = -1f / 2f
                        fy = -1f / 3f
                    }

                    x == w - 1 -> {
                        val l = a(w - 2, y)
                        val c = a(w - 1, y)
                        val tl = a(w - 2, y - 1)
                        val t = a(w - 1, y - 1)
                        val bl = a(w - 2, y + 1)
                        val b = a(w - 1, y + 1)
                        nx = -tl + t - 2 * l + 2 * c - bl + b
                        ny = -tl - 2 * t + bl + 2 * b
                        fx = -1f / 2f
                        fy = -1f / 3f
                    }

                    else -> {
                        val tl = a(x - 1, y - 1)
                        val t = a(x, y - 1)
                        val tr = a(x + 1, y - 1)
                        val l = a(x - 1, y)
                        val r = a(x + 1, y)
                        val bl = a(x - 1, y + 1)
                        val b = a(x, y + 1)
                        val br = a(x + 1, y + 1)
                        nx = -tl + tr - 2 * l + 2 * r - bl + br
                        ny = -tl - 2 * t - tr + bl + 2 * b + br
                        fx = -1f / 4f
                        fy = -1f / 4f
                    }
                }
                val strength =
                    if (nx == 0 && ny == 0) {
                        // Normale (0, 0, 1) : le cas fréquent des zones plates.
                        (kd * lz).coerceIn(0f, 1f)
                    } else {
                        val nvx = fx * nx * ss
                        val nvy = fy * ny * ss
                        val nlen = sqrt(nvx * nvx + nvy * nvy + 1f)
                        (kd * (nvx * lx + nvy * ly + lz) / nlen).coerceIn(0f, 1f)
                    }
                val k = (y * w + x) * 4
                // static_cast<uint8_t> tronque ; la chaîne de filtres ré-encode ensuite en sRGB.
                out[k] = lineaireVersSrgb((strength * cx * 255f).toInt())
                out[k + 1] = lineaireVersSrgb((strength * cy * 255f).toInt())
                out[k + 2] = lineaireVersSrgb((strength * cz * 255f).toInt())
                out[k + 3] = 255.toByte() // feDiffuseLighting sort un alpha opaque
            }
        }
        return out
    }

    /** Une composante sRGB (0..255) convertie en linéaire flottant (0..1). */
    private fun srgbVersLineaireFlottant(v: Int): Float {
        val x = v / 255f
        return if (x <= 0.04045f) x / 12.92f else Math.pow(((x + 0.055f) / 1.055f).toDouble(), 2.4).toFloat()
    }

    /** Un octet linéaire ré-encodé en sRGB, comme la sortie de la chaîne de filtres de WebKit. */
    private fun lineaireVersSrgb(l: Int): Byte {
        val x = l / 255f
        val s = if (x <= 0.0031308f) 12.92f * x else 1.055f * Math.pow(x.toDouble(), 1.0 / 2.4).toFloat() - 0.055f
        return (s * 255f).roundToInt().coerceIn(0, 255).toByte()
    }

    /** La région du filtre en pixels device (surface), arrondie à l'entier englobant, comme WebKit. */
    private fun devRect(
        gxf: Affine,
        région: Rect,
    ): IRect {
        val r = gxf.mapRect(région)
        return IRect.makeLTRB(floor(r.left).toInt(), floor(r.top).toInt(), ceil(r.right).toInt(), ceil(r.bottom).toInt())
    }

    /** La boîte englobante des tracés de [nodes], transforms comprises (conservative, hors texte). */
    private fun bounds(nodes: List<Node>): Rect? {
        var box: Rect? = null

        fun add(r: Rect) {
            val b = box
            box =
                if (b == null) {
                    r
                } else {
                    Rect.makeLTRB(
                        minOf(b.left, r.left),
                        minOf(b.top, r.top),
                        maxOf(b.right, r.right),
                        maxOf(b.bottom, r.bottom),
                    )
                }
        }

        fun walk(
            n: Node,
            xf: Affine,
        ) {
            when (n) {
                is Shape -> {
                    add(xf.mapRect(n.path.bounds))
                }

                is Text -> {}

                // les textes ne sont pas dans les groupes filtrés du jeu
                is ImageNode -> {
                    add(xf.mapRect(Rect.makeXYWH(n.x, n.y, n.w, n.h)))
                }

                is Group -> {
                    for (c in n.children) walk(c, xf * affine(n))
                }
            }
        }
        for (n in nodes) walk(n, Affine.IDENTITY)
        return box
    }
}

/** Une transformation affine 2D : x' = a*x + c*y + e ; y' = b*x + d*y + f. */
private data class Affine(
    val a: Float,
    val b: Float,
    val c: Float,
    val d: Float,
    val e: Float,
    val f: Float,
) {
    operator fun times(o: Affine): Affine =
        Affine(
            a * o.a + c * o.b,
            b * o.a + d * o.b,
            a * o.c + c * o.d,
            b * o.c + d * o.d,
            a * o.e + c * o.f + e,
            b * o.e + d * o.f + f,
        )

    fun mapX(
        x: Float,
        y: Float,
    ): Float = a * x + c * y + e

    fun mapY(
        x: Float,
        y: Float,
    ): Float = b * x + d * y + f

    fun mapPoint(
        x: Float,
        y: Float,
    ): org.jetbrains.skia.Point = org.jetbrains.skia.Point(mapX(x, y), mapY(x, y))

    /** La boîte englobante des quatre coins de [r] transformés (conservative). */
    fun mapRect(r: Rect): Rect {
        var l = Float.MAX_VALUE
        var t = Float.MAX_VALUE
        var rr = Float.MIN_VALUE
        var b = Float.MIN_VALUE
        for (x in floatArrayOf(r.left, r.right)) {
            for (y in floatArrayOf(r.top, r.bottom)) {
                val px = mapX(x, y)
                val py = mapY(x, y)
                if (px < l) l = px
                if (px > rr) rr = px
                if (py < t) t = py
                if (py > b) b = py
            }
        }
        return Rect.makeLTRB(l, t, rr, b)
    }

    /** L'inverse de la partie linéaire, puis de la translation. */
    fun inverse(): Affine {
        val det = a * d - b * c
        val ia = d / det
        val ib = -b / det
        val ic = -c / det
        val id = a / det
        return Affine(ia, ib, ic, id, -(ia * e + ic * f), -(ib * e + id * f))
    }

    companion object {
        val IDENTITY = Affine(1f, 0f, 0f, 1f, 0f, 0f)
    }
}

/** La transformation d'un groupe, dans le même ordre que le canvas : translate, rotate, scale. */
private fun affine(g: Group): Affine {
    var m = Affine(1f, 0f, 0f, 1f, g.tx, g.ty)
    if (g.rot != 0f) {
        val r = Math.toRadians(g.rot.toDouble())
        val rotation = Affine(cos(r).toFloat(), sin(r).toFloat(), -sin(r).toFloat(), cos(r).toFloat(), 0f, 0f)
        m = m *
            if (g.rotX != 0f || g.rotY != 0f) {
                Affine(1f, 0f, 0f, 1f, g.rotX, g.rotY) * rotation * Affine(1f, 0f, 0f, 1f, -g.rotX, -g.rotY)
            } else {
                rotation
            }
    }
    if (g.sx != 1f || g.sy != 1f) m = m * Affine(g.sx, 0f, 0f, g.sy, 0f, 0f)
    return m
}
