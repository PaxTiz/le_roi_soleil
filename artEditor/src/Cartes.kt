package solitaire.arteditor

import org.jetbrains.skia.BlendMode
import org.jetbrains.skia.PaintStrokeCap
import org.jetbrains.skia.PaintStrokeJoin
import org.jetbrains.skia.Path

// La machinerie des cartes du jeu, port de art/images.py : le support (carton, cadre, vieux
// papier), les motifs des coins, la boiserie, le parquet, la carte elle-même, et le soleil du dos.

const val LW = 332
const val LH = 452

// Les clipPaths de images.py : le cadre de la carte, et le bord du support.
val CADRE: Path = rrect(0f, 0f, 300f, 420f, 9f)
val BORDURE: Path = rrect(-15f, -15f, 330f, 450f, 21f)

/** Un rectangle aux coins arrondis de rayon [rx], comme le `<rect rx>` du SVG. */
fun rrect(
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    rx: Float,
): Path =
    svg(
        "M${x + rx},$y H${x + w - rx} A$rx,$rx 0 0 1 ${x + w},${y + rx} V${y + h - rx} " +
            "A$rx,$rx 0 0 1 ${x + w - rx},${y + h} H${x + rx} A$rx,$rx 0 0 1 $x,${y + h - rx} " +
            "V${y + rx} A$rx,$rx 0 0 1 ${x + rx},$y Z",
    )

/** Le tracé d'un rectangle plein, pour les remplissages autres que solides (dégradés, filtres). */
fun rectPath(
    x: Float,
    y: Float,
    w: Float,
    h: Float,
): Path = svg("M$x,$y H${x + w} V${y + h} H$x Z")

/** angles() : un motif répété aux quatre coins, en miroir comme le SVG. */
fun angles(
    haut: Float,
    bas: Float,
    o: List<Node>,
    m: Float = 0f,
): List<Node> =
    listOf(
        Group(o, tx = m, ty = haut + m),
        Group(o, tx = 300f - m, ty = haut + m, sx = -1f),
        Group(o, tx = m, ty = bas - m, sy = -1f),
        Group(o, tx = 300f - m, ty = bas - m, sx = -1f, sy = -1f),
    )

fun angles(
    haut: Float,
    bas: Float,
    o: Node,
    m: Float = 0f,
): List<Node> = angles(haut, bas, listOf(o), m)

/** boiserie() : un filet à coins rentrants, comme un panneau de Versailles. */
fun boiserie(c: Int): Node {
    // Le coin hérite du trait du groupe (défauts SVG : bouts plats, jointures en pointe) ;
    // le point est plein, sans contour.
    val trait = Stroke(c, 2.6f, PaintStrokeCap.BUTT, PaintStrokeJoin.MITER)
    val coin =
        listOf(
            Shape(svg("M0,46 Q0,27 13,26 Q27,24 26,13 Q27,0 46,0"), null, trait),
            Shape(Path.Circle(12f, 12f, 3.2f), Fill.Solid(c), null),
        )
    return Group(
        angles(0f, 420f, coin, 9f) +
            listOf(Shape(svg("M55,9 H245 M55,411 H245 M9,55 V365 M291,55 V365"), null, trait)),
        opacity = 0.9f,
    )
}

/** parquet() : le parquet de Versailles, en filigrane. */
fun parquet(
    c: Int,
    o: Float,
): Node {
    val lignes =
        buildList {
            for (x in listOf(0f, 100f, 200f)) {
                for (i in 0 until 5) {
                    val y = -40f + 100f * i
                    add(
                        Shape(
                            svg(
                                "M$x,$y m50,0 l50,50 l-50,50 l-50,-50Z M${x + 25f},${y + 25f} l50,50" +
                                    " M${x + 75f},${y + 25f} l-50,50 M$x,$y h100 v100 h-100Z",
                            ),
                            null,
                            Stroke(c, 3f, PaintStrokeCap.BUTT, PaintStrokeJoin.MITER),
                        ),
                    )
                }
            }
        }
    return Group(lignes, opacity = o)
}

/** support() : le carton, son cadre et sa matière de vieux papier. */
fun support(
    bord: Int,
    o: List<Node>,
): Node =
    Group(
        listOf(
            Shape(rrect(-13f, -13f, 326f, 446f, 20f), Fill.Solid(bord), Stroke(INK, 5f)),
        ) + o +
            listOf(
                Shape(rrect(0f, 0f, 300f, 420f, 9f), null, Stroke(INK, 5f)),
                // Le grain du papier et la patine, en multiplication par-dessus le carton.
                Group(
                    listOf(
                        Group(listOf(rect(x = -13f, y = -13f, w = 326f, h = 446f, f = color("#000000"))), effect = Effect.Paper),
                        Shape(
                            rectPath(-13f, -13f, 326f, 446f),
                            Fill.Radial(
                                0.5f,
                                0.5f,
                                0.75f,
                                listOf(
                                    0.62f to color4f("#4a2c14", 0f),
                                    1f to color4f("#4a2c14", 0.45f),
                                ),
                            ),
                        ),
                    ),
                    clip = BORDURE,
                    opacity = 0.6f,
                    blend = BlendMode.MULTIPLY,
                ),
            ),
    )

/** carte() : le cadre est clair côté cour, sombre côté scène. */
fun carte(
    f: Famille,
    age: Int,
): Node {
    val bord = if (f.sombre) color("#2a2440") else color("#f4ead3")
    val c = f.couleur
    val (titre, dessin, taille, y) = f.cartes[age - 1]
    val art =
        if (taille == null) {
            // Sans taille, le dessin remplit déjà la carte : il est seulement décalé.
            listOf(Group(dessin(), ty = y))
        } else {
            f.fond() + listOf(Group(dessin(), tx = 150f, ty = y, sx = taille, sy = taille)) + f.devant()
        }
    val (corps, espace) = if (titre.length > 11) 20f to 1f else 25f to 4f
    return support(
        bord,
        listOf(
            Group(
                listOf(
                    Group(listOf(rect(y = 360f, w = 300f, h = 70f, f = INK)) + art, effect = Effect.WobbleMain),
                ) + angles(92f, 376f, P("M-6,-6 H27 Q26,24 -6,27Z", bord, 5f)) +
                    listOf(
                        Shape(svg("M-5,-5 H305 V92 H-5Z"), Fill.Solid(c), Stroke(INK, 5f, PaintStrokeCap.BUTT, PaintStrokeJoin.MITER)),
                        Shape(svg("M-5,376 H305 V430 H-5Z"), Fill.Solid(bord), Stroke(INK, 5f, PaintStrokeCap.BUTT, PaintStrokeJoin.MITER)),
                    ),
                clip = CADRE,
            ),
            T(20f, 77f, 84f, age.toString(), color("#fff"), Anchor.Start, 800),
            Group(listOf(f.symbole(c)), tx = 247f, ty = 47f, sx = 1.42f, sy = 1.42f),
            T(
                150f + espace / 2f,
                408f,
                corps,
                titre,
                if (f.sombre) color("#ead9b3") else color("#241b19"),
                Anchor.Middle,
                700,
                Family.Cochin,
                espace,
            ),
        ),
    )
}

/** soleil() : l'œil du Roi-Soleil : il surveille, et il triche peut-être. */
fun soleil(
    x: Float,
    y: Float,
): Node {
    val rayons =
        (0 until 24).map { i ->
            val (l, b) = if (i % 2 == 0) 112f to 14f else 94f to 12f
            val d = "M${-b},-58 Q${-b * 0.4f},${-l * 0.75f} 0,${-l} Q${b * 0.4f},${-l * 0.75f} $b,-58Z"
            Group(listOf(P(d, if (i % 2 == 0) color("#e6a92f") else color("#b97d1c"), 4f)), rot = (i * 15).toFloat())
        }
    return Group(
        rayons +
            listOf(
                C(0f, 0f, 62f, color("#e6a92f"), 5f),
                Shape(Path.Circle(0f, 0f, 51f), null, Stroke(INK, 2.5f, PaintStrokeCap.BUTT, PaintStrokeJoin.MITER)),
                E(0f, 0f, 39f, 25f, color("#fff"), 5f),
                dot(0f, 0f, 12f),
            ),
        tx = x,
        ty = y,
    )
}

/** dos() : le dos d'une carte, avec le soleil. */
fun dos(): Node =
    support(
        color("#f4ead3"),
        listOf(
            Group(
                listOf(rect(y = 0f, w = 300f, h = 420f, f = color("#8f2f3c"))) +
                    listOf(parquet(OR, 0.2f), boiserie(OR)) +
                    listOf(Group(listOf(soleil(150f, 210f)), effect = Effect.WobbleMain)),
                clip = CADRE,
            ),
        ),
    )

/** Les tuiles de la page cartes.html : les six cartes de chaque famille, puis le dos. */
fun tuilesCartes(familles: List<Famille>): List<Node> = familles.flatMap { f -> (1..6).map { age -> carte(f, age) } } + listOf(dos())

/** La page entière, comme le cartes.html de images.py : 6 colonnes de 332, 5 rangs de 452, marge de 16. */
fun pageCartes(familles: List<Famille>): Node =
    Group(
        tuilesCartes(familles).mapIndexed { i, t ->
            Group(listOf(t), tx = (i % 6 * LW + 16).toFloat(), ty = (i / 6 * LH + 16).toFloat())
        },
    )

/** Les quatre familles, dans l'ordre du moteur (le FAMILLES de images.py). */
val FAMILLES: List<Famille> = listOf(Perruques, Chevaliers, Comediens, Marionnettes)
