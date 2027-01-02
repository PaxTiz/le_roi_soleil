package solitaire.arteditor

import kotlin.math.roundToInt
import org.jetbrains.skia.BlendMode
import org.jetbrains.skia.Color4f
import org.jetbrains.skia.Image
import org.jetbrains.skia.PaintStrokeCap
import org.jetbrains.skia.PaintStrokeJoin
import org.jetbrains.skia.Path

/** Une couleur « #rrggbb », « #rrggbbaa », ou en raccourci « #rgb » / « #rgba », comme dans les scripts Python. */
fun color(hex: String): Int {
    var h = hex.removePrefix("#")
    if (h.length == 3 || h.length == 4) h = h.map { "$it$it" }.joinToString("")
    val r = h.substring(0, 2).toInt(16)
    val g = h.substring(2, 4).toInt(16)
    val b = h.substring(4, 6).toInt(16)
    val a = if (h.length >= 8) h.substring(6, 8).toInt(16) else 255
    return (a shl 24) or (r shl 16) or (g shl 8) or b
}

/** Une couleur « #rrggbb » avec une alpha flottante, pour les arrêts de dégradé (stop-opacity du SVG). */
fun color4f(
    hex: String,
    alpha: Float = 1f,
): Color4f {
    val c = color(hex)
    return Color4f(((c ushr 16) and 0xff) / 255f, ((c ushr 8) and 0xff) / 255f, (c and 0xff) / 255f, alpha)
}

/** Une couleur « #rrggbb » avec une alpha (le fill-opacity du SVG), arrondie à l'octet près. */
fun color(
    hex: String,
    alpha: Float,
): Int = (color(hex) and 0x00ffffff) or ((alpha * 255f).roundToInt() shl 24)

/** Ce qui remplit une forme : une couleur unie, ou les hachures de gravure du motif « fin ». */
sealed interface Fill {
    data class Solid(
        val color: Int,
    ) : Fill

    /** Rayures à -45°, larges de 2.2, une tous les 7 : le `<pattern id="fin">` des scripts Python. */
    data class Hatch(
        val color: Int,
    ) : Fill

    /**
     * Un dégradé radial en unités objectBoundingBox, comme le `<radialGradient id="patine">` :
     * centre (cx, cy) et rayon r en fractions de la boîte de la forme, arrêts (offset, couleur).
     */
    data class Radial(
        val cx: Float,
        val cy: Float,
        val r: Float,
        val stops: List<Pair<Float, Color4f>>,
    ) : Fill
}

/** Le contour d'une forme. Bouts et jointures ronds, sauf mention contraire. */
data class Stroke(
    val color: Int,
    val width: Float,
    val cap: PaintStrokeCap = PaintStrokeCap.ROUND,
    val join: PaintStrokeJoin = PaintStrokeJoin.ROUND,
)

/** Les filtres SVG du jeu, rendus par Skia. */
enum class Effect {
    /** filter#main : l'ondulation « fait main », sur la boîte du groupe élargie de 5 %. */
    WobbleMain,

    /** filter#calque : la même ondulation sur une zone fixe, pour que les calques se superposent au pixel près. */
    WobbleCalque,

    /** filter#calque-dame : zone fixe plus haute, la Fontange monte au-dessus de la perruque du Valet. */
    WobbleDame,

    /** filter#papier : le grain du vieux papier (turbulence + éclairage diffus). */
    Paper,
}

enum class Anchor { Start, Middle, End }

enum class Family { Lexend, Cochin }

sealed interface Node

/** Un tracé SVG, rempli et/ou contouré. */
data class Shape(
    val path: Path,
    val fill: Fill? = null,
    val stroke: Stroke? = null,
    val opacity: Float = 1f,
) : Node

/** Un texte, posé sur sa ligne de base, comme le `<text>` SVG. */
data class Text(
    val x: Float,
    val y: Float,
    val size: Float,
    val text: String,
    val fill: Int,
    val anchor: Anchor = Anchor.Middle,
    val weight: Int = 800,
    val family: Family = Family.Lexend,
    val letterSpacing: Float = 0f,
) : Node

/**
 * Un groupe de dessins. La transformation s'applique dans l'ordre du SVG : translate, puis rotate
 * (autour de l'origine, ou de (rotX, rotY)), puis scale. Le clip découpe les enfants, le filtre
 * s'applique au résultat du groupe, puis l'opacité et le mode de mélange.
 */
data class Group(
    val children: List<Node>,
    val tx: Float = 0f,
    val ty: Float = 0f,
    val rot: Float = 0f,
    val rotX: Float = 0f,
    val rotY: Float = 0f,
    val sx: Float = 1f,
    val sy: Float = 1f,
    val clip: Path? = null,
    val effect: Effect? = null,
    val blend: BlendMode? = null,
    val opacity: Float = 1f,
) : Node

/** Une image matricielle dessinée dans le rectangle (x, y, w, h), comme le `<image>` SVG du menu. */
data class ImageNode(
    val image: Image,
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
) : Node

/**
 * Une scène de l'éditeur (Scenes.kt) : son rang dans la liste, et tout ce qu'il faut pour la
 * rendre et l'exporter. Ce n'est pas un [Node] : c'est le descripteur d'une scène du catalogue,
 * avec la géométrie de son export.
 */
data class Scene(
    /** La section de la liste (Valet, Dame, une famille, Journey, Menu). */
    val section: String,
    /** Le libellé dans la liste. */
    val nom: String,
    /** Le nom de fichier proposé à l'export, comme celui des exports en ligne de commande. */
    val fichier: String,
    /** Le DSL de la scène ; le [Render] sert aux scènes qui en réutilisent le rendu (le menu). */
    val racine: (Render) -> Node,
    /** Le cadre en unités, comme celui de l'export correspondant. */
    val largeur: Int,
    val hauteur: Int,
    /** Les pixels par unité, comme le rendu de l'export correspondant. */
    val echelle: Float = 2f,
    /** Le recadrage final de l'export (trim, réduction…) ; l'identité si l'export n'en fait pas. */
    val recadrage: (Image) -> Image = { it },
    /** La qualité WebP de l'export correspondant. */
    val qualite: Int = 90,
    /** Pour une scène de marionnette (Valet, Dame) : la marionnette et son humeur, pour l'aperçu « jeu » (Edit.kt). */
    val marionnette: Marionnette? = null,
    val humeur: String? = null,
) {
    /** L'image exacte que l'export écrirait : rendue à [echelle] pixels par unité, puis recadrée. */
    fun rendre(render: Render): Image {
        val image =
            render.render(
                racine(render),
                (largeur * echelle).roundToInt(),
                (hauteur * echelle).roundToInt(),
                echelle,
            )
        return recadrage(image)
    }
}
