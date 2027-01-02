package solitaire.arteditor

import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.cos
import kotlin.math.sin
import org.jetbrains.skia.BlendMode
import org.jetbrains.skia.Path
import org.jetbrains.skia.Rect

// Les outils de dessin communs à toutes les images du jeu, port de art/dessin.py.
// Les couleurs sont des Int (voir color()) ; les tracés sont du chemin SVG, parsé par Skia.

val INK = color("#1c1826")
val OR = color("#ffd98a")

/**
 * Formate comme le Python, toujours en notation US : jamais de virgule décimale dans un chemin SVG.
 * L'arrondi est celui du Python (au plus près, égalités vers le pair) sur la valeur binaire exacte,
 * pas celui de String.format (égalités vers le haut).
 */
fun f0(v: Float): String = BigDecimal(v.toDouble()).setScale(0, RoundingMode.HALF_EVEN).toPlainString()

fun f1(v: Float): String = BigDecimal(v.toDouble()).setScale(1, RoundingMode.HALF_EVEN).toPlainString()

fun svg(d: String): Path = Path.makeFromSVGString(d)

/** P() : un tracé contouré à l'encre, rempli ou non. */
fun P(
    d: String,
    f: Int? = null,
    w: Float = 5.5f,
): Node = Shape(svg(d), f?.let { Fill.Solid(it) }, Stroke(INK, w))

/** L() : un trait seul, sans remplissage. */
fun L(
    d: String,
    w: Float = 4.5f,
    c: Int = INK,
): Node = Shape(svg(d), null, Stroke(c, w))

/** F() : un remplissage seul, sans contour. */
fun F(
    d: String,
    f: Fill,
    o: Float = 1f,
): Node = Shape(svg(d), f, null, o)

fun F(
    d: String,
    f: Int,
    o: Float = 1f,
): Node = F(d, Fill.Solid(f), o)

/** C() : un cercle rempli et contouré à l'encre. */
fun C(
    x: Float,
    y: Float,
    r: Float,
    f: Int,
    w: Float = 5f,
): Node = Shape(Path.Circle(x, y, r), Fill.Solid(f), Stroke(INK, w))

/** E() : une ellipse remplie et contourée, éventuellement tournée autour de son centre. */
fun E(
    x: Float,
    y: Float,
    a: Float,
    b: Float,
    f: Int,
    w: Float = 5f,
    rot: Float = 0f,
): Node {
    val oval = Shape(Path.Oval(Rect.makeXYWH(x - a, y - b, 2 * a, 2 * b)), Fill.Solid(f), Stroke(INK, w))
    return if (rot == 0f) oval else Group(listOf(oval), rot = rot, rotX = x, rotY = y)
}

/** dot() : un point plein, sans contour. */
fun dot(
    x: Float,
    y: Float,
    r: Float,
    f: Int = INK,
): Node = Shape(Path.Circle(x, y, r), Fill.Solid(f))

/** T() : un texte. */
fun T(
    x: Float,
    y: Float,
    s: Float,
    t: String,
    f: Int = INK,
    a: Anchor = Anchor.Middle,
    w: Int = 800,
    family: Family = Family.Lexend,
    letterSpacing: Float = 0f,
): Node = Text(x, y, s, t, f, a, w, family, letterSpacing)

/** clip() : dessine [content] découpé au tracé [d]. */
fun clip(
    d: String,
    vararg content: Node,
): Node = Group(content.toList(), clip = svg(d))

/** g() : un groupe, avec la transformation du SVG dans l'ordre translate, rotate, scale. */
fun g(
    vararg children: Node,
    tx: Float = 0f,
    ty: Float = 0f,
    rot: Float = 0f,
    rotX: Float = 0f,
    rotY: Float = 0f,
    sx: Float = 1f,
    sy: Float = 1f,
    clip: Path? = null,
    effect: Effect? = null,
    blend: BlendMode? = null,
    opacity: Float = 1f,
): Node = Group(children.toList(), tx, ty, rot, rotX, rotY, sx, sy, clip, effect, blend, opacity)

/** shaded() : une forme, son ombre franche découpée dedans, et son contour. */
fun shaded(
    d: String,
    f: Int,
    sh: Int,
    shape: String,
    w: Float = 5.5f,
): List<Node> = listOf(F(d, f), clip(d, F(shape, sh)), P(d, w = w))

/** ombre() : la même, avec par-dessus les hachures d'une gravure. */
fun ombre(
    d: String,
    f: Int,
    sh: Int,
    shape: String,
    w: Float = 5.5f,
): List<Node> = shaded(d, f, sh, shape, w) + Group(listOf(clip(d, F(shape, Fill.Hatch(INK)))), opacity = 0.38f)

/** Un rectangle plein, comme le `<rect>` SVG. */
fun rect(
    x: Float = 0f,
    y: Float,
    w: Float,
    h: Float,
    f: Int,
    o: Float = 1f,
): Node = Shape(svg("M$x,$y H${x + w} V${y + h} H$x Z"), Fill.Solid(f), null, o)

/** rayons() : un motif répété en étoile autour de (cx, cy). */
fun rayons(
    cx: Float,
    cy: Float,
    n: Int,
    c: Int,
    o: Float = 0.17f,
): Node {
    val pts =
        (0 until 2 * n).map { i ->
            val a = Math.PI * i / n
            (cx + 600 * cos(a).toFloat()) to (cy + 600 * sin(a).toFloat())
        }
    val triangles =
        (0 until 2 * n step 2).map { i ->
            F("M$cx,$cy L${f0(pts[i].first)},${f0(pts[i].second)} L${f0(pts[i + 1].first)},${f0(pts[i + 1].second)}Z", c)
        }
    return Group(triangles, opacity = o)
}

/** nimbe() : une auréole graduée. */
fun nimbe(
    cx: Float,
    cy: Float,
    r: Float,
): Node {
    val ticks =
        (0 until 360 step 12).map { a ->
            Group(listOf(Shape(svg("M0,${-r} V${-r + 11}"), null, Stroke(OR, 2f))), rot = a.toFloat())
        }
    return Group(
        listOf(
            Shape(Path.Circle(cx, cy, r), Fill.Solid(OR), null, 0.3f),
            Group(
                listOf(
                    Shape(Path.Circle(0f, 0f, r), null, Stroke(OR, 3.5f)),
                    Shape(Path.Circle(0f, 0f, r - 11), null, Stroke(OR, 2f)),
                ) + ticks,
                tx = cx,
                ty = cy,
                opacity = 0.85f,
            ),
        ),
    )
}

/** fire() : une flamme. */
fun fire(
    x: Float,
    y: Float,
    s: Float,
    r: Float = 0f,
): Node =
    g(
        P("M-22,0 Q-30,-26 -14,-40 Q-12,-26 -4,-28 Q-10,-54 10,-70 Q8,-48 20,-40 Q24,-34 24,-28 Q34,-12 22,0Z", color("#f08a24"), 4f),
        F("M-11,0 Q-16,-16 -4,-24 Q0,-14 6,-28 Q18,-12 11,0Z", color("#ffd65a")),
        tx = x,
        ty = y,
        rot = r,
        sx = s,
        sy = s,
    )
