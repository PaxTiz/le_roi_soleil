package solitaire.arteditor

import kotlin.math.sqrt
import org.jetbrains.skia.Path
import org.jetbrains.skia.Rect

// Ce que partagent les personnages des cartes : visages, bustes, coiffures. Port de art/visages.py.
// Tout se dessine autour du milieu du visage. Comme le Python concatène des chaînes, ici les
// fonctions renvoient des listes de dessins, et « o += x » devient « o + x » ou « o.addAll(x) ».

object Visages {
    val PEAU = color("#f2bf98")
    val PEAU2 = color("#d99a72")
    val LIN = color("#fbf6ec")
    val LIN2 = color("#d9cdb8")
    val ACIER = color("#cdd6de")
    val ACIER2 = color("#8795a6")
    val TETE = color("#f4cfa9")
    val TETE2 = color("#d8a478")
    val ORANGE = color("#d98a2b")
    val ORANGE2 = color("#a9641a")
    val V = color("#4c8a3f")
    val V2 = color("#34632b")
    val BLANC = color("#f5f1e6")
    val BLANC2 = color("#cdc6b5")
    val GRIS1 = color("#d3cfc8")
    val GRIS2 = color("#a39e95")
    val BOIS1 = color("#a9683f")
    val BOIS2 = color("#7c4a2b")
    val OR1 = color("#e6a92f")
    val OR2 = color("#b97d1c")
    val NUITE = color("#2b2030")

    fun ciel(
        f: Int,
        r: Int,
        x: Float = 150f,
        y: Float = 240f,
        o: Float = 0.2f,
    ): List<Node> = listOf(rect(y = 80f, w = 300f, h = 340f, f = f)) + rayons(x, y, 16, r, o)

    /** joues() : des ellipses pleines, sans contour, à l'opacité [o]. */
    fun joues(
        vararg a: Triple<Float, Float, Float>,
        c: Int = color("#e8806a"),
        o: Float = 0.6f,
    ): List<Node> =
        a.map { (x, y, r) ->
            Shape(Path.Oval(Rect.makeXYWH(x - r, y - r * 0.65f, 2 * r, 2 * r * 0.65f)), Fill.Solid(c), null, o)
        }

    fun oeil(
        x: Float,
        y: Float,
        a: Float,
        b: Float,
        px: Float,
        py: Float,
        p: Float = 8f,
    ): List<Node> =
        listOf(
            E(x, y, a, b, color("#fff"), 5f),
            dot(px, py, p),
            dot(px + p * 0.35f, py - p * 0.35f, p * 0.32f, color("#fff")),
        )

    /** feston() : un contour de boucles — chaque segment se gonfle vers l'extérieur. Rend le chemin SVG. */
    fun feston(
        pts: List<Pair<Float, Float>>,
        k: Float = 0.32f,
    ): String {
        val cx = pts.fold(0f) { acc, p -> acc + p.first } / pts.size
        val cy = pts.fold(0f) { acc, p -> acc + p.second } / pts.size
        var d = "M${pts[0].first},${pts[0].second}"
        for (i in pts.indices) {
            val (a, b) = pts[i]
            val (c, e) = pts[(i + 1) % pts.size]
            val mx = (a + c) / 2
            val my = (b + e) / 2
            var nx = e - b
            var ny = a - c
            if (nx * (mx - cx) + ny * (my - cy) < 0f) {
                nx = -nx
                ny = -ny
            }
            d += " C${f0(a + nx * k * 1.5f)},${f0(b + ny * k * 1.5f)} ${f0(c + nx * k * 1.5f)},${f0(e + ny * k * 1.5f)} $c,$e"
        }
        return d + "Z"
    }

    /** g() de visages.py : translate, rotate, scale — le contenu est une liste de dessins. */
    fun g(
        x: Float,
        y: Float,
        o: List<Node>,
        s: Float = 1f,
        r: Float = 0f,
    ): Node = Group(o, tx = x, ty = y, rot = r, sx = s, sy = s)

    fun g(
        x: Float,
        y: Float,
        o: Node,
        s: Float = 1f,
        r: Float = 0f,
    ): Node = g(x, y, listOf(o), s, r)

    /** miroir() : dessine [f](1), puis [f](-1) dans un groupe miroiré. */
    fun miroir(f: (Int) -> List<Node>): List<Node> = f(1) + Group(f(-1), sx = -1f)

    fun couronne(
        s: Float = 1f,
        r: Float = 0f,
    ): Node =
        g(
            0f,
            0f,
            listOf(
                P("M-54,8 L-62,-46 L-34,-22 L-22,-60 L0,-26 L22,-60 L34,-22 L62,-46 L54,8 Q0,24 -54,8Z", color("#e6a92f"), 6f / sqrt(s)),
                C(-62f, -50f, 7f, color("#c8402f"), 5f),
                C(-22f, -64f, 7f, color("#c8402f"), 5f),
                C(22f, -64f, 7f, color("#c8402f"), 5f),
                C(62f, -50f, 7f, color("#c8402f"), 5f),
                L("M-52,-4 Q0,10 52,-4", 5f, color("#b97d1c")),
            ),
            s,
            r,
        )

    fun noeud(
        x: Float,
        y: Float,
        c: Int,
        s: Float = 1f,
    ): Node =
        g(
            x,
            y,
            listOf(
                P("M0,0 L-20,-12 V12Z", c, 4f),
                P("M0,0 L20,-12 V12Z", c, 4f),
                C(0f, 0f, 5f, c, 3.5f),
            ),
            s,
        )

    /** oeuf() : un visage lisse, sans angle. */
    fun oeuf(
        w: Float,
        h: Float,
        c: Int = TETE,
        c2: Int = TETE2,
        bas: Float = 0.86f,
    ): List<Node> {
        val d =
            "M0,${-h} C${f0(w * 0.72f)},${-h} $w,${f0(-h * 0.5f)} $w,${f0(-h * 0.02f)}" +
                " C$w,${f0(h * 0.55f)} ${f0(w * 0.6f * bas)},$h 0,$h" +
                " C${f0(-w * 0.6f * bas)},$h ${-w},${f0(h * 0.55f)} ${-w},${f0(-h * 0.02f)}" +
                " C${-w},${f0(-h * 0.5f)} ${f0(-w * 0.72f)},${-h} 0,${-h}Z"
        return ombre(d, c, c2, "M${w * 1.3f},${-h * 1.1f} V${h * 1.1f} H0 Q${w * 0.74f},${h * 0.66f} ${w * 0.68f},${-h * 0.05f} Q${w * 0.64f},${-h * 0.7f} ${w * 0.26f},${-h}Z")
    }

    /** regard() : des yeux ronds, et des paupières plus ou moins lourdes. */
    fun regard(
        e: Float,
        y: Float,
        r: Float,
        px: Float,
        py: Float,
        c: Int,
        mi: Float = 0.35f,
        p: Float = 6.5f,
    ): List<Node> {
        val o = mutableListOf<Node>()
        for (s in listOf(-1, 1)) {
            val x = s * e
            o += E(x, y, r, r * 1.08f, color("#fff"), 4.5f)
            o += dot(x + px, y + py, p)
            o += dot(x + px + p * 0.35f, y + py - p * 0.35f, p * 0.32f, color("#fff"))
            if (mi != 0f) {
                val bas = y - r * 1.08f + r * 2.16f * mi
                o +=
                    clip(
                        "M${x - r - 1},${y - r * 1.3f} H${x + r + 1} V${f1(bas)} Q$x,${f1(bas - 6)} ${x - r - 1},${f1(bas)}Z",
                        E(x, y, r, r * 1.08f, c, 4.5f),
                    )
                o += L("M${f1(x - r * 0.96f)},${f1(bas)} Q$x,${f1(bas - 6)} ${f1(x + r * 0.96f)},${f1(bas)}", 4.5f)
            }
        }
        return o
    }

    fun sourcils(
        e: Float,
        y: Float,
        l: Float,
        d: Float = 0f,
        c: Int = INK,
        w: Float = 6f,
    ): List<Node> =
        listOf(
            L("M${-e - l},${y + 4} Q${-e},${y - 10} ${-e + l},${y + d}", w, c),
            L("M${e - l},${y - 2 + d} Q$e,${y - 15} ${e + l},$y", w, c),
        )

    fun sourire(
        y: Float,
        l: Float = 22f,
        c: Int = INK,
    ): List<Node> =
        listOf(
            L("M${-l},$y Q2,${y + 16} $l,${y - 4}", 5.5f, c),
            L("M${l - 5},${y - 8} Q${l + 4},${y - 5} ${l + 4},${y + 3}", 4.5f, c),
        )

    fun cou(c: Int = PEAU2): List<Node> = listOf(P("M-20,40 H20 V84 H-20Z", c, 5f))

    fun buste(
        c: Int,
        c2: Int,
        w: Float = 78f,
        y: Float = 70f,
    ): List<Node> =
        ombre(
            "M${-w},220 Q${-w - 4},${y + 28} ${-w * 0.5f},$y H${w * 0.5f} Q${w + 4},${y + 28} $w,220Z",
            c,
            c2,
            "M${w * 0.46f},${y - 10} H${w * 1.4f} V220 H${w * 0.24f} Q${w * 0.66f},${y + 50} ${w * 0.46f},${y - 10}Z",
        )

    fun plume(
        x: Float,
        y: Float,
        c: Int,
        c2: Int,
        s: Float = 1f,
        r: Float = 0f,
    ): Node =
        g(
            x,
            y,
            listOf(
                P("M0,0 Q-22,-40 -4,-66 Q14,-90 40,-78 Q30,-66 38,-58 Q24,-54 30,-44 Q16,-38 18,-28 Q8,-20 8,0Z", c, 5f),
                L("M2,-6 Q-4,-44 22,-68", 3.5f, c2),
            ),
            s,
            r,
        )

    fun bouche(
        b: String,
        y: Float = 34f,
        l: Float = 23f,
    ): List<Node> =
        when (b) {
            "rire" -> {
                listOf(
                    P("M${-l},$y Q0,${y + 10} ${l + 2},${y - 3} Q${l - 1},${y + 19} 0,${y + 20} Q${-l + 3},${y + 19} ${-l},${y}Z", color("#5c1a22"), 4.5f),
                    P("M${-l + 4},${y + 3} Q0,${y + 11} ${l - 2},$y L${l - 4},${y + 8} Q0,${y + 17} ${-l + 7},${y + 10}Z", color("#fff"), 2.5f),
                )
            }

            "dent" -> {
                listOf(
                    P("M${-l},$y Q0,${y + 10} ${l + 1},${y - 2} Q${l - 2},${y + 18} 0,${y + 19} Q${-l + 3},${y + 18} ${-l},${y}Z", color("#5c1a22"), 4.5f),
                    P("M-5,${y + 6} v8 h10 v-9Z", color("#fff"), 3f),
                )
            }

            "trou" -> {
                bouche("rire", y, l) + F("M2,${y + 8} h8 v6 h-8Z", color("#5c1a22"))
            }

            "moue" -> {
                listOf(L("M${-l * 0.7f},${y + 8} Q2,${y + 1} ${l * 0.7f},${y + 9}", 5.5f))
            }

            "o" -> {
                listOf(E(2f, y + 6, 8f, 8f, color("#5c1a22"), 4.5f))
            }

            else -> {
                sourire(y + 2, l * 0.85f)
            }
        }

    fun nez(
        n: String,
        c: Int = PEAU,
    ): List<Node> =
        when (n) {
            "gros" -> {
                listOf(P("M0,-2 Q-20,18 -10,27 Q-2,33 8,26 Q16,32 20,22 Q20,15 14,12", c, 5f))
            }

            else -> {
                listOf(
                    L(
                        mapOf("petit" to "M-4,12 Q0,18 5,12", "moyen" to "M0,8 Q-9,22 3,24").getValue(n),
                        4.5f,
                    ),
                )
            }
        }

    /** tete() : le visage complet, oreilles, joues, regard, sourcils, nez et bouche compris. */
    fun tete(
        w: Float = 56f,
        h: Float = 64f,
        c: Int = PEAU,
        c2: Int = PEAU2,
        o: Boolean = true,
        r: Float = 16f,
        px: Float = 6f,
        py: Float = 0f,
        mi: Float = 0.1f,
        p: Float = 7f,
        sc: Int? = INK,
        sw: Float = 5.5f,
        d: Float = 0f,
        n: String = "moyen",
        b: String = "sourire",
        j: Float = 0.5f,
        e: Float = 21f,
    ): List<Node> {
        var s = if (o) miroir { q -> listOf(E(w + 1, 6f, 8f, 12f, if (q > 0) c else c2, 4.5f)) } else emptyList()
        s = s + oeuf(w, h, c, c2)
        s = s + joues(Triple(-w * 0.62f, 22f, 11f), Triple(w * 0.62f, 22f, 11f), c = color("#e2705f"), o = j)
        s = s + regard(e, -2f, r, px, py, c, mi, p)
        if (sc != null) s = s + sourcils(e, -28f, 11f, d, sc, sw)
        s = s + nez(n, c)
        return s + bouche(b, h * 0.52f)
    }

    fun besicles(
        e: Float = 21f,
        r: Float = 20f,
    ): List<Node> =
        listOf(-1, 1).flatMap { s ->
            listOf(
                Shape(Path.Circle(s * e, 0f, r), null, Stroke(INK, 9.5f)),
                Shape(Path.Circle(s * e, 0f, r), null, Stroke(OR1, 4.5f)),
            )
        }

    fun boutons(): List<Node> = listOf(Triple(-40f, 20f, 3.2f), Triple(-33f, 28f, 3.2f), Triple(41f, 18f, 3.2f)).map { (x, y, r) -> dot(x, y, r, color("#d9694f")) }

    fun rides(c: Int = PEAU2): List<Node> = listOf(L("M-44,14 q6,4 12,1 M32,14 q6,4 12,0 M-12,-46 H10", 3f, c))

    /** barbe() : elle part des joues, la moustache passe dessus. */
    fun barbe(
        l: Float = 92f,
        c: Int = BLANC,
        c2: Int = BLANC2,
        w: Float = 50f,
    ): List<Node> {
        val f =
            feston(
                listOf(
                    0f to 30f,
                    -w * 0.7f to 24f,
                    -w to 34f,
                    -w * 1.02f to l * 0.62f,
                    -w * 0.7f to l * 0.88f,
                    -w * 0.3f to l,
                    w * 0.3f to l,
                    w * 0.7f to l * 0.88f,
                    w * 1.02f to l * 0.62f,
                    w to 34f,
                    w * 0.7f to 24f,
                ),
                0.24f,
            )
        return ombre(f, c, c2, "M${w * 0.4f},16 Q${w * 0.7f},${l * 0.7f} 0,${l + 20} H${w * 1.6f} V16Z", 5f) +
            listOf(L("M${-w * 0.4f},${l * 0.6f} Q${-w * 0.44f},${l * 0.74f} ${-w * 0.28f},${l * 0.84f} M${w * 0.4f},${l * 0.6f} Q${w * 0.44f},${l * 0.74f} ${w * 0.28f},${l * 0.84f}", 3.5f, c2))
    }

    fun moustache(
        c: Int = BLANC,
        y: Float = 0f,
        l: Float = 44f,
    ): List<Node> =
        listOf(
            P(
                "M0,${30 + y} Q${-l * 0.45f},${17 + y} ${-l * 0.84f},${33 + y} Q${-l * 1.05f},${38 + y} ${-l * 1.06f},${27 + y}" +
                    " Q${-l * 0.66f},${10 + y} 0,${22 + y} Q${l * 0.66f},${10 + y} ${l * 1.06f},${27 + y} Q${l * 1.05f},${38 + y} ${l * 0.84f},${33 + y}" +
                    " Q${l * 0.45f},${17 + y} 0,${30 + y}Z",
                c,
                4.5f,
            ),
        )

    fun blancsSourcils(
        c: Int = BLANC,
        y: Float = -28f,
    ): List<Node> {
        val d = "M-40,${y + 4} Q-24,${y - 14} -6,$y M6,${y - 2} Q24,${y - 18} 42,$y"
        return listOf(L(d, 13f), L(d, 7f, c))
    }

    fun tresse(
        x: Float,
        y: Float,
        n: Int,
        c: Int,
        ruban: Int,
        dx: Float = 3f,
        r: Float = 12f,
    ): List<Node> =
        (0 until n).map { i -> C(x + i * dx, y + i * r * 1.45f, r - i * 0.6f, c, 4.5f) } +
            listOf(noeud(x + n * dx, y + n * r * 1.45f - 2, ruban, 0.85f))

    fun cils(
        e: Float = 21f,
        y: Float = -4f,
    ): List<Node> = listOf(L("M${-e - 16},$y l-9,-5 M${-e - 14},${y - 6} l-6,-8 M${e + 16},${y - 1} l9,-5 M${e + 14},${y - 7} l6,-8", 4f))

    fun bras(
        x: Float,
        y: Float,
        X: Float,
        Y: Float,
        c: Int,
    ): List<Node> {
        val d = "M$x,$y Q$X,$y $X,$Y"
        return listOf(L(d, 27f), L(d, 17f, c))
    }
}
