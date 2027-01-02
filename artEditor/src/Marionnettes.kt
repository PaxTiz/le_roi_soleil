package solitaire.arteditor

import kotlin.math.cos
import kotlin.math.sin
import org.jetbrains.skia.PaintStrokeCap
import org.jetbrains.skia.PaintStrokeJoin
import org.jetbrains.skia.Path
import solitaire.arteditor.Visages.BLANC
import solitaire.arteditor.Visages.GRIS1
import solitaire.arteditor.Visages.GRIS2
import solitaire.arteditor.Visages.LIN
import solitaire.arteditor.Visages.LIN2
import solitaire.arteditor.Visages.OR1
import solitaire.arteditor.Visages.OR2
import solitaire.arteditor.Visages.ORANGE
import solitaire.arteditor.Visages.ORANGE2
import solitaire.arteditor.Visages.TETE
import solitaire.arteditor.Visages.TETE2
import solitaire.arteditor.Visages.barbe
import solitaire.arteditor.Visages.blancsSourcils
import solitaire.arteditor.Visages.boutons
import solitaire.arteditor.Visages.ciel
import solitaire.arteditor.Visages.couronne
import solitaire.arteditor.Visages.joues
import solitaire.arteditor.Visages.miroir
import solitaire.arteditor.Visages.moustache
import solitaire.arteditor.Visages.nez
import solitaire.arteditor.Visages.noeud
import solitaire.arteditor.Visages.oeuf
import solitaire.arteditor.Visages.regard
import solitaire.arteditor.Visages.rides
import solitaire.arteditor.Visages.sourcils
import solitaire.arteditor.Visages.tete

// Les Marionnettes : la famille royale en caricature, à gaine, dans un castelet. Port de art/marionnettes.py.
// Comme le Python concatène des chaînes SVG, ici les fonctions renvoient des listes de dessins,
// du fond vers le devant. Tout se dessine autour du milieu du visage, comme dans visages.py.

object Marionnettes : Famille {
    override val sombre = true

    private val LILAS = color("#6a58b8")
    private val LILAS2 = color("#483a86")

    /** laine() : un trait doublé, large à l'encre puis fin dans la couleur [c]. */
    fun laine(
        d: String,
        c: Int,
        w: Float = 8f,
    ): List<Node> = listOf(L(d, w + 8), L(d, w, c))

    /** moufle() : la main de gant au bout des fils. */
    fun moufle(
        x: Float,
        y: Float,
        r: Float = 0f,
        c: Int = TETE,
    ): Node = Visages.g(x, y, P("M-13,12 Q-20,-10 -6,-18 Q6,-24 14,-12 Q24,-14 22,-3 Q20,6 13,8 L12,14Z", c, 4.5f), 1f, r)

    /**
     * gaine() : le corps en gaine, les manches et leurs poignets (si [bras]), le col.
     * [motif] est découpé dans la gaine ; [col2] est dans la signature du Python mais inutilisé, comme là-bas.
     */
    fun gaine(
        c: Int,
        c2: Int,
        col: Int,
        col2: Int,
        bras: Boolean = true,
        motif: List<Node> = emptyList(),
        h: Int = 210,
    ): List<Node> {
        var o =
            if (bras) {
                // les manches et leurs poignets
                miroir { s ->
                    ombre("M30,66 Q70,60 88,26 L112,42 Q100,104 46,122Z", if (s > 0) c else c2, c2, "M60,110 Q100,90 108,44 L120,60 V130 H50Z", 5.5f) +
                        P("M82,22 Q90,12 100,18 Q112,20 118,34 Q122,46 112,50 Q100,44 94,36 Q84,32 82,22Z", col, 4.5f)
                }
            } else {
                emptyList()
            }
        val d = "M-30,48 Q-44,110 -84,$h H84 Q44,110 30,48Z"
        return o + F(d, c) +
            Group(motif + F("M26,40 Q40,120 52,$h H100 V40Z", c2), clip = svg(d)) +
            P(d, null, 5.5f) +
            L("M-22,96 Q-34,150 -46,${h - 6} M4,104 Q6,150 4,${h - 6}", 3.5f, c2) +
            P("M-40,62 Q-48,46 -30,44 H30 Q48,46 40,62 Q34,78 20,68 Q10,82 0,70 Q-10,82 -20,68 Q-34,78 -40,62Z", col, 4.5f)
    }

    /** LAMBREQUIN : le rideau à festons qui passe devant la scène (DEVANT dans images.py). */
    private val LAMBREQUIN: List<Node> =
        listOf(
            P(
                "M-10,80 H310 V116 " + (0 until 8).joinToString(" ") { i -> "Q${310 - i * 40 - 20},146 ${310 - i * 40 - 40},116" } + "Z",
                color("#c8402f"),
                5f,
            ),
            L(
                "M-10,112 " + (0 until 8).joinToString(" ") { i -> "Q${-10 + i * 40 + 20},140 ${-10 + i * 40 + 40},112" },
                4f,
                color("#e6a92f"),
            ),
        )

    /** mt() : la tête de marionnette, sans oreilles. Le **k du Python est énuméré ici (mi, px, py, p, sc, d, n, b, j). */
    fun mt(
        w: Float = 58f,
        h: Float = 62f,
        mi: Float = 0.1f,
        px: Float = 6f,
        py: Float = 0f,
        p: Float = 7f,
        sc: Int? = INK,
        d: Float = 0f,
        n: String = "moyen",
        b: String = "sourire",
        j: Float = 0.5f,
    ): List<Node> = tete(w, h, TETE, TETE2, false, px = px, py = py, mi = mi, p = p, sc = sc, d = d, n = n, b = b, j = j)

    fun petiteMain(
        x: Float,
        y: Float,
        r: Float = 0f,
    ): Node = moufle(x, y, r)

    /** chaise_haute() : la couronne lui sert de chaise haute. */
    fun chaiseHaute(): List<Node> {
        val cercles =
            (0 until 10).map { i ->
                val a = Math.PI * (0.9 + 1.2 * i / 9)
                C((60 * cos(a)).toFloat(), (-4 + 60 * sin(a)).toFloat(), 14f, if (cos(a) < 0.35) LIN else LIN2, 4.5f)
            }
        var o =
            listOf(
                Visages.g(
                    0f,
                    -32f,
                    cercles + mt(54f, 52f, mi = 0f, px = -5f, p = 7.5f, n = "petit", b = "dent", j = 0.7f) +
                        L("M0,-48 Q-12,-38 -2,-30 Q10,-26 8,-38", 4.5f, color("#a8492b")),
                ),
            )
        val d = "M-108,148 L-126,-8 L-76,46 L-44,-2 L0,50 L44,-2 L76,46 L126,-8 L108,148 Q0,172 -108,148Z"
        o = o + ombre(d, OR1, OR2, "M60,-20 Q80,80 50,180 H140 V-20Z", 6f) +
            listOf(-126 to -14, -44 to -10, 44 to -10, 126 to -14).map { (x, y) -> C(x.toFloat(), y.toFloat(), 10f, color("#c8402f"), 5f) } +
            L("M-104,92 Q0,116 104,92", 4.5f, OR2) +
            listOf(Triple(-62, 62, "#34609f"), Triple(0, 70, "#c8402f"), Triple(62, 62, "#4c8a3f")).map { (x, y, c) ->
                P("M$x,$y l12,14 l-12,14 l-12,-14Z", color(c), 4.5f)
            }
        return o + petiteMain(-84f, 26f, -20f) + petiteMain(84f, 26f, 20f)
    }

    /** boite() : surtout la surprise. */
    fun boite(): List<Node> {
        val rouge = color("#c65a2b")
        var o =
            listOf(104, 88, 72).flatMap { y ->
                listOf(
                    L("M-38,$y Q0,${y + 18} 38,${y - 6}", 13f),
                    L("M-38,$y Q0,${y + 18} 38,${y - 6}", 5.5f, color("#cdd6de")),
                )
            }
        o = o +
            miroir { s ->
                ombre("M20,62 Q66,58 86,22 L108,38 Q96,98 36,100Z", if (s > 0) ORANGE else ORANGE2, ORANGE2, "M60,100 Q96,80 104,40 L116,60 V110Z", 5.5f)
            } + petiteMain(-104f, 14f, -10f) + petiteMain(104f, 14f, 10f)
        o = o +
            miroir { s ->
                listOf(
                    P("M44,-38 Q92,-66 104,-22 Q92,-30 86,-12 Q74,-26 54,-10Z", if (s > 0) rouge else color("#964019"), 5f),
                    noeud(56f, -30f, LILAS, 0.8f),
                )
            }
        o = o + mt(58f, 60f, mi = 0f, px = 6f, py = -3f, n = "petit", b = "trou", j = 0.8f) +
            listOf(-40 to 14, -33 to 20, 40 to 14, 33 to 20).map { (x, y) -> dot(x.toFloat(), y.toFloat(), 2.4f, color("#b9714c")) } +
            P("M0,-68 Q-64,-66 -64,-4 Q-44,-40 0,-44 Q44,-40 64,-4 Q64,-66 0,-68Z", rouge, 5f) +
            Visages.g(0f, -66f, couronne(0.42f, -10f)) +
            P("M-40,64 Q-46,50 -30,48 H30 Q46,50 40,64 Q34,78 20,68 Q10,82 0,70 Q-10,82 -20,68 Q-34,78 -40,64Z", LIN, 4.5f)
        o = o + P("M-86,118 L-122,62 L-112,54 L-70,112Z", color("#8f2620"), 5f) +
            ombre("M-86,112 H86 V230 H-86Z", color("#c8402f"), color("#8f2620"), "M44,100 H100 V240 H40Z", 5.5f) +
            P("M-92,104 H92 V120 H-92Z", OR1, 5f)
        return o + L("M-118,-44 l-14,-10 M118,-44 l14,-10 M-90,-76 l-10,-14 M90,-76 l10,-14", 5f, color("#fff6e0"))
    }

    /** ciseaux() : le rideau est beaucoup plus court. */
    fun ciseaux(): List<Node> {
        val rougeFonce = color("#a8322a")
        var o =
            gaine(LILAS, LILAS2, ORANGE, ORANGE2) +
                laine("M-58,-20 Q-74,0 -66,18 M58,-20 Q74,0 66,18", rougeFonce) +
                mt(60f, 66f, mi = 0.35f, px = 7f, d = 2f, b = "sourire") +
                boutons()
        o = o + laine("M-44,-48 Q-60,-34 -52,-20 M-28,-58 Q-46,-44 -38,-26 M-10,-62 Q-28,-44 -18,-30 M10,-62 Q-4,-50 2,-36 M28,-58 Q20,-46 26,-36 M44,-48 Q46,-36 52,-28", rougeFonce) +
            Visages.g(-18f, -66f, couronne(0.58f, -12f))
        // les ciseaux : les anneaux sont des <circle> bruts dans le Python (fill none, caps et joins SVG par défaut)
        val c =
            Visages.g(
                106f,
                -32f,
                listOf(
                    P("M-5,30 L-22,-36 Q-20,-44 -14,-42 L4,24Z", color("#cdd6de"), 4f),
                    P("M5,30 L22,-36 Q20,-44 14,-42 L-4,24Z", color("#dfe6ec"), 4f),
                    C(0f, 14f, 4f, INK, 0f),
                    Shape(Path.Circle(-12f, 44f, 11f), null, Stroke(INK, 10f, PaintStrokeCap.BUTT, PaintStrokeJoin.MITER)),
                    Shape(Path.Circle(12f, 44f, 11f), null, Stroke(INK, 10f, PaintStrokeCap.BUTT, PaintStrokeJoin.MITER)),
                    Shape(Path.Circle(-12f, 44f, 11f), null, Stroke(OR1, 4f, PaintStrokeCap.BUTT, PaintStrokeJoin.MITER)),
                    Shape(Path.Circle(12f, 44f, 11f), null, Stroke(OR1, 4f, PaintStrokeCap.BUTT, PaintStrokeJoin.MITER)),
                ),
                1f,
                8f,
            )
        o = o + c + petiteMain(104f, 26f, 8f)
        val m =
            listOf(
                P(
                    "M-26,-6 L-14,-14 L-6,-4 L6,-14 L16,-4 L26,-12 L28,54 " +
                        (0 until 4).joinToString(" ") { i -> "Q${28 - i * 14 - 7},72 ${28 - (i + 1) * 14},54" } + "Z",
                    color("#c8402f"),
                    5f,
                ),
                L("M-27,52 " + (0 until 4).joinToString(" ") { i -> "Q${-27 + i * 14 + 7},68 ${-27 + (i + 1) * 14},52" }, 4f, OR1),
                L("M-10,4 V46 M10,4 V46", 3.5f, color("#8f2620")),
            )
        return o + Visages.g(-108f, 34f, m, 1f, -6f) + petiteMain(-106f, 22f, -8f)
    }

    /** cartes() : quatre, cousues dans la manche. Renommée lesCartes() : cartes est déjà le val de Famille. */
    fun lesCartes(): List<Node> {
        // le dos d'une carte, tourné de [r] ; [f] est le motif cousu dessus (null = losange d'or, comme le f='' falsy du Python)
        fun dos(
            r: Float,
            f: Node? = null,
        ): Node =
            Visages.g(
                0f,
                0f,
                listOf(
                    P("M-18,-62 H18 Q22,-62 22,-58 V-4 Q22,0 18,0 H-18 Q-22,0 -22,-4 V-58 Q-22,-62 -18,-62Z", if (f != null) color("#fff6e0") else color("#8f2f3c"), 4.5f),
                    f ?: P("M0,-50 L12,-31 L0,-12 L-12,-31Z", OR1, 3.5f),
                ),
                1f,
                r,
            )
        var o =
            gaine(color("#7a4a6a"), color("#563249"), ORANGE, ORANGE2) +
                C(0f, -88f, 28f, GRIS1, 5f) +
                L("M-18,-94 Q0,-108 18,-94", 3.5f, GRIS2) +
                mt(56f, 62f, mi = 0.35f, px = 8f, py = 1f, sc = color("#8d877a"), b = "sourire") +
                P("M0,-70 Q-64,-68 -62,2 Q-48,-36 0,-44 Q48,-36 62,2 Q64,-68 0,-70Z", GRIS1, 5f) +
                L("M-10,-60 Q-40,-52 -50,-20 M10,-60 Q40,-52 50,-20", 3.5f, GRIS2) +
                rides(TETE2) +
                Visages.g(-2f, -112f, couronne(0.36f))
        val coeur = P("M0,-16 C-24,-34 -14,-52 0,-40 C14,-52 24,-34 0,-16Z", color("#c8402f"), 3.5f)
        o = o + Visages.g(110f, -2f, listOf(dos(-24f), dos(-4f), dos(16f))) +
            Visages.g(-110f, -2f, dos(-8f, coeur)) +
            petiteMain(-106f, 18f, -8f) + petiteMain(106f, 20f, 8f)
        return o +
            Visages.g(
                -92f,
                86f,
                listOf(
                    P("M-15,-24 H15 V22 H-15Z", color("#fff6e0"), 4f),
                    F("M0,-12 l8,11 l-8,11 l-8,-11Z", color("#c8402f")),
                ),
                1f,
                38f,
            ) + L("M-118,76 l8,6 M-112,66 l8,6 M-78,106 l8,6", 3.5f)
    }

    /** vieux_roi() : le roi âgé ; [yeux] remplace le regard (null = regard ouvert, comme le yeux=None du Python). */
    fun vieuxRoi(
        c: Int = color("#8f2f3c"),
        c2: Int = color("#661f2b"),
        motif: List<Node> = emptyList(),
        yeux: List<Node>? = null,
    ): List<Node> {
        val o =
            gaine(c, c2, LIN, LIN2, motif = motif) +
                petiteMain(-106f, 18f, -8f) + petiteMain(106f, 20f, 8f) +
                laine("M-54,-34 Q-82,-16 -70,6 Q-84,24 -72,44 M54,-34 Q82,-16 70,6 Q84,24 72,44", BLANC, 11f) +
                oeuf(58f, 64f, color("#ecc39c"), color("#c9966b")) +
                joues(Triple(-38f, 16f, 10f), Triple(38f, 16f, 10f), c = color("#e2705f"), o = 0.6f)
        return o + (yeux ?: regard(21f, -4f, 15.5f, 6f, 0f, color("#ecc39c"), 0.45f)) + blancsSourcils(BLANC)
    }

    /** bonnet() : on joue tout bas. */
    fun bonnet(): List<Node> {
        val dort =
            listOf(
                L("M-37,0 Q-21,12 -6,0 M6,0 Q21,12 37,0", 6f),
                L("M-32,8 l-4,6 M-21,11 v7 M32,8 l4,6 M21,11 v7", 3.5f),
            )
        var o =
            vieuxRoi(color("#3f6d8c"), color("#2a4d66"), yeux = dort) +
                barbe(112f, w = 50f) + moustache() + nez("gros", color("#ecc39c")) +
                E(2f, 46f, 8f, 9f, color("#5c1a22"), 4.5f)
        o = o + ombre("M-60,-28 Q-58,-96 6,-100 Q84,-104 104,-24 Q92,-30 88,-22 Q72,-62 52,-60 Q62,-44 60,-26 Q0,-52 -60,-28Z", LIN, LIN2, "M30,-110 Q70,-60 60,-20 H120 V-110Z", 5.5f) +
            L("M-40,-66 Q0,-86 44,-74 M-20,-90 Q16,-100 52,-88", 4.5f, color("#c8402f")) +
            C(100f, -10f, 13f, color("#c8402f"), 5f) +
            P("M-64,-22 Q0,-48 64,-22 L62,-38 Q0,-62 -62,-38Z", color("#c8402f"), 4.5f) +
            Visages.g(-12f, -90f, couronne(0.56f, -12f))
        // z : une croix de fils, à l'échelle s
        val z: (Float, Float, Float) -> Node = { x, y, s ->
            Visages.g(x, y, listOf(L("M-10,-10 H10 L-10,10 H10", 11f), L("M-10,-10 H10 L-10,10 H10", 5f, color("#fff6e0"))), s)
        }
        return o + z(-88f, -34f, 0.8f) + z(-112f, -66f, 1.05f)
    }

    /** marmots() : la Reine, avec les boucles de la voyageuse. */
    fun marmots(): List<Node> {
        val blond = color("#e2b45a")
        val blond2 = color("#b98733")
        // petit : un marmot en gaine ; r y est la couleur de sa laine
        val petit: (Int, Int, Int) -> List<Node> = { c, c2, r ->
            listOf(
                P("M-15,20 Q-20,44 -28,64 H28 Q20,44 15,20Z", c, 4.5f),
                P("M-16,26 Q-24,16 -12,14 H12 Q24,16 16,26 Q0,34 -16,26Z", LIN, 3.5f),
                Visages.g(0f, -4f, oeuf(25f, 25f), 1f),
                dot(-8f, -3f, 3.6f),
                dot(9f, -3f, 3.6f),
                L("M-7,7 Q1,14 9,6", 3.5f),
            ) + laine("M-20,-16 Q-10,-32 0,-22 Q12,-34 21,-15", r, 5f)
        }
        var o =
            gaine(color("#c8402f"), color("#8f2620"), LIN, LIN2) +
                Visages.g(-110f, -6f, petit(color("#6a58b8"), color("#483a86"), color("#a8322a")), 0.95f, -7f) +
                Visages.g(110f, -4f, petit(ORANGE, ORANGE2, color("#c65a2b")), 0.95f, 7f)
        o = o + miroir { s -> listOf(-6f, 17f, 39f).map { y -> C(62f, y, 12.5f, if (s > 0) blond else blond2, 4.5f) } } +
            oeuf(56f, 64f) +
            joues(Triple(-34f, 20f, 12f), Triple(34f, 20f, 12f), c = color("#d9503f"), o = 0.6f) +
            regard(21f, -2f, 15.5f, 6f, 0f, TETE, 0.4f) +
            sourcils(21f, -28f, 11f, w = 4.5f) +
            L("M-36,-4 l-9,-5 M36,-5 l9,-5", 4f) +
            L("M2,8 Q-5,20 4,21", 4.5f) +
            dot(32f, 34f, 3f)
        o = o + P("M0,-70 Q-62,-68 -60,-8 Q-42,-44 0,-48 Q42,-44 60,-8 Q62,-68 0,-70Z", blond, 5f) +
            L("M-12,-62 Q-38,-54 -48,-28 M12,-62 Q38,-54 48,-28", 3.5f, blond2) +
            Visages.g(0f, -66f, couronne(0.72f))
        return o + P("M-15,36 Q-6,30 0,34 Q6,30 15,35 Q10,46 0,46 Q-10,46 -15,36Z", color("#c8384a"), 4f) +
            L("M-13,37 Q0,41 14,35", 3f)
    }

    override fun fond(): List<Node> = ciel(color("#4d5f8c"), color("#dfe6ff"), 150f, 250f, 0.16f) + nimbe(150f, 240f, 106f)

    override fun devant(): List<Node> = LAMBREQUIN

    override val couleur = color("#cf7f1f")

    /** SYMBOLE : le casque blanc, les yeux et la bouche dans la couleur c. Décomposé depuis le SVG brut du Python. */
    override fun symbole(c: Int): Node =
        Group(
            listOf(
                Shape(Path.Circle(0f, -13f, 11.5f), Fill.Solid(color("#fff"))),
                Shape(
                    svg("M-6,-1 H6 L9,4 L22,-9 Q28,-10 27,-3 L13,12 L17,25 H-17 L-13,12 L-27,-3 Q-28,-10 -22,-9 L-9,4Z"),
                    Fill.Solid(color("#fff")),
                    Stroke(color("#fff"), 2f, PaintStrokeCap.BUTT, PaintStrokeJoin.ROUND),
                ),
                dot(-4f, -14f, 2.2f, c),
                dot(4f, -14f, 2.2f, c),
                Shape(svg("M-4,-8.5 Q0,-5 4,-8.5"), null, Stroke(c, 2.2f, PaintStrokeCap.ROUND, PaintStrokeJoin.MITER)),
            ),
        )

    override val cartes =
        listOf(
            CarteFamille("LA COURONNE", { chaiseHaute() }, 0.9f, 246f),
            CarteFamille("LA BOÎTE", { boite() }, 0.96f, 246f),
            CarteFamille("LES CISEAUX", { ciseaux() }, 1f, 252f),
            CarteFamille("LES MARMOTS", { marmots() }, 0.94f, 262f),
            CarteFamille("LES CARTES", { lesCartes() }, 0.94f, 268f),
            CarteFamille("LE BONNET", { bonnet() }, 0.92f, 254f),
        )
}
