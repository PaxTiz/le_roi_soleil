package solitaire.arteditor

import org.jetbrains.skia.Image
import org.jetbrains.skia.PaintStrokeCap
import org.jetbrains.skia.PaintStrokeJoin
import org.jetbrains.skia.Path

// Les six cartes du menu, dans le cadre des cartes du jeu : un chiffre romain, une scène,
// et un bandeau pour le titre. Port de art/menu.py.

object Menu {
    /** lampion() : une lanterne au bout de son fil. */
    fun lampion(
        x: Float,
        y: Float,
    ): List<Node> =
        listOf(
            L("M$x,$y V${y + 58f}", 9f, INK),
            L("M$x,$y V${y + 58f}", 4f, color("#8a5434")),
            P("M${x - 10f},${y - 24f} h20 v24 h-20Z", color("#ffe27f"), 4f),
            P("M${x - 13f},${y - 24f} L$x,${y - 36f} L${x + 13f},${y - 24f}Z", color("#6b3d22"), 4f),
        )

    /** aventure() : les jardins, le château peint, et quelqu'un de beaucoup trop content d'y aller. */
    fun aventure(face: Image): List<Node> =
        buildList {
            add(rect(y = 50f, w = 300f, h = 380f, f = color("#f09a5a")))
            add(F("M0,170 Q150,120 300,170 V300 H0Z", color("#ffcf86")))
            add(rayons(150f, 214f, 16, color("#fff1c0"), 0.4f))
            add(nimbe(150f, 196f, 104f))
            add(P("M18,206 H282 V266 H18Z", color("#f0d6a0"), 4.5f))
            add(P("M12,206 L30,180 H112 V206Z M288,206 L270,180 H188 V206Z", color("#5b6a94"), 4.5f))
            add(P("M106,186 H194 V266 H106Z", color("#f7e2b4"), 4.5f))
            add(P("M98,186 L116,152 H184 L202,186Z", color("#5b6a94"), 4.5f))
            for (x in listOf(34f, 60f, 84f, 204f, 228f, 254f)) add(P("M$x,220 h13 v26 h-13Z", color("#a8743f"), 3f))
            for (x in listOf(118f, 170f)) add(P("M$x,202 h13 v30 h-13Z", color("#a8743f"), 3f))
            add(P("M-10,262 H310 V430 H-10Z", color("#4c8a3f"), 5f))
            add(L("M30,300 q18,-16 30,0 t30,0 M214,290 q18,-16 30,0 t30,0", 3.5f, color("#7fb866")))
            add(P("M96,430 L122,262 H178 L204,430Z", color("#c8402f"), 5f))
            add(L("M106,424 L130,266 M194,424 L170,266", 3.5f, OR))
            addAll(lampion(56f, 316f))
            addAll(lampion(244f, 316f))
            // Le <image> de menu.py : le webp du journey, réencodé q90 comme le fait le Python.
            add(ImageNode(face, 54f, 176f, 196f, 220f))
        }

    /** table() : le Valet attend derrière sa table. */
    fun table(): List<Node> =
        buildList {
            add(rect(y = 50f, w = 300f, h = 380f, f = color("#452b41")))
            add(rayons(150f, 180f, 16, OR, 0.16f))
            add(nimbe(150f, 176f, 108f))
            add(Group(valet("malin"), tx = 148f, ty = 168f, sx = 0.7f, sy = 0.7f))
            add(P("M-10,296 Q150,266 310,296 V430 H-10Z", color("#8a5434"), 5.5f))
            add(P("M-10,310 Q150,281 310,310 V430 H-10Z", color("#2f6f6a"), 5f))
            add(cartePosée(98f, 326f, -14f, color("#8f2f3c"), color("#e6a92f")))
            add(cartePosée(204f, 326f, 12f, color("#fff6e0"), color("#c8402f")))
        }

    /** La petite carte posée sur la table (la lambda c de table() en Python). */
    private fun cartePosée(
        x: Float,
        y: Float,
        r: Float,
        f: Int,
        s: Int,
    ): Node = Group(listOf(P("M-19,-25 h38 v50 h-38Z", f, 4f), dot(0f, 0f, 8f, s)), tx = x, ty = y, rot = r)

    private const val PIQUE = "M0,-30 Q-30,-4 -28,10 Q-24,26 -6,16 L-12,32 H12 L6,16 Q24,26 28,10 Q30,-4 0,-30Z"
    private const val COEUR = "M0,30 Q-34,4 -28,-16 Q-16,-32 0,-12 Q16,-32 28,-16 Q34,4 0,30Z"
    private const val TREFLE = "M0,-30 A14,14 0 0 1 11,-7 A14,14 0 1 1 6,14 L12,32 H-12 L-6,14 A14,14 0 1 1 -11,-7 A14,14 0 0 1 0,-30Z"

    /** classique() : trois cartes ordinaires, avec un seul roi. */
    fun classique(): List<Node> =
        buildList {
            add(rect(y = 50f, w = 300f, h = 380f, f = color("#2f6f6a")))
            add(parquet(color("#7fc0ae"), 0.3f))
            add(rayons(150f, 300f, 16, color("#fff1c0"), 0.14f))
            add(nimbe(150f, 226f, 122f))
            add(carteRang(-28f, "V", TREFLE, INK))
            add(carteRang(26f, "D", COEUR, color("#c8402f")))
            add(carteRang(-1f, "R", PIQUE, INK))
        }

    /** La carte à rang (la lambda c de classique()) : translate, rotate, puis translate(0,-188). */
    private fun carteRang(
        r: Float,
        t: String,
        d: String,
        f: Int,
    ): Node =
        Group(
            listOf(
                Group(
                    listOf(
                        P("M-58,-88 Q-58,-98 -48,-98 H48 Q58,-98 58,-88 V88 Q58,98 48,98 H-48 Q-58,98 -58,88Z", color("#fff6e0"), 5.5f),
                        T(-34f, -58f, 38f, t, f),
                        Group(listOf(F(d, f)), tx = 6f, ty = 16f, sx = 1.35f, sy = 1.35f),
                    ),
                    ty = -188f,
                ),
            ),
            tx = 150f,
            ty = 420f,
            rot = r,
        )

    /** collection() : trois cartes épinglées sur le velours, et la loupe pour les regarder de près. */
    fun collection(): List<Node> =
        buildList {
            add(rect(y = 50f, w = 300f, h = 380f, f = color("#6e3248")))
            add(parquet(color("#d98aa6"), 0.14f))
            add(rayons(150f, 220f, 16, color("#fff1c0"), 0.16f))
            add(nimbe(150f, 214f, 116f))
            add(carteÉpinglée(82f, 214f, -12f, Perruques, color("#eeb08a")))
            add(carteÉpinglée(218f, 212f, 11f, Chevaliers, color("#b9cbe0")))
            add(carteÉpinglée(150f, 190f, -1f, Marionnettes, color("#4d5f8c")))
            add(P("M-10,322 H310 V430 H-10Z", color("#6b3d22"), 5f))
            add(L("M-10,338 H310", 3.5f, color("#8a5434")))
            add(
                Group(
                    listOf(
                        P("M-10,52 h20 v76 q0,8 -10,8 q-10,0 -10,-8Z", color("#8a5434"), 5f),
                        L("M-10,62 h20 M-10,72 h20", 3.5f, color("#e6a92f")),
                    ),
                    tx = 184f,
                    ty = 262f,
                    rot = -32f,
                ),
            )
            add(C(166f, 234f, 58f, color("#e6a92f"), 6f))
            // Le verre de la loupe : fill-opacity .45 (le trait reste plein).
            add(Shape(Path.Circle(166f, 234f, 46f), Fill.Solid(color("#d6f0f6", 0.45f)), Stroke(INK, 4f)))
            // Le .replace("#fff","#fff6e0") de menu.py sur le SYMBOLE des Comédiens.
            add(Group(listOf(Comediens.symbole(Comediens.couleur, color("#fff6e0"))), tx = 166f, ty = 236f, sx = 1.7f, sy = 1.7f))
            add(L("M136,212 Q148,198 166,196", 5f, color("#fff")))
        }

    /** La carte épinglée (la lambda c de collection()). */
    private fun carteÉpinglée(
        x: Float,
        y: Float,
        r: Float,
        f: Famille,
        fond: Int,
    ): Node =
        Group(
            listOf(
                P("M-44,-62 H44 V62 H-44Z", fond, 4.5f),
                P("M-44,-62 H44 V-34 H-44Z", f.couleur, 4.5f),
                Group(listOf(f.symbole(f.couleur)), tx = 26f, ty = -48f, sx = 0.42f, sy = 0.42f),
                C(0f, 10f, 24f, f.couleur, 4f),
                Group(listOf(f.symbole(f.couleur)), tx = 0f, ty = 11f, sx = 0.75f, sy = 0.75f),
                C(0f, -70f, 7f, color("#c8402f"), 3.5f),
                dot(-2f, -72f, 2.2f, color("#fff")),
            ),
            tx = x,
            ty = y,
            rot = r,
        )

    /** reglages() : un cor de chasse qui ne connaît pas le mot « moderato ». */
    fun reglages(): List<Node> =
        buildList {
            add(rect(y = 50f, w = 300f, h = 380f, f = color("#34508f")))
            add(rayons(120f, 250f, 16, color("#cfe0ff"), 0.2f))
            add(nimbe(146f, 240f, 118f))
            add(
                Group(
                    buildList {
                        add(P("M172,214 Q222,236 272,204 Q292,268 262,330 Q222,292 168,286Z", color("#e6a92f"), 5.5f))
                        add(E(268f, 267f, 17f, 64f, color("#b97d1c"), 5.5f, -6f))
                        add(E(270f, 267f, 8f, 46f, color("#6b3d22"), 3f, -6f))
                        add(L("M180,250 A62,62 0 1 1 118,188 Q82,186 62,150", 25f))
                        add(L("M180,250 A62,62 0 1 1 118,188 Q82,186 62,150", 14f, color("#e6a92f")))
                        add(L("M168,226 A54,54 0 0 0 118,194", 4f, color("#ffe9a8")))
                        add(P("M48,138 L74,130 L80,146 L56,156Z", color("#cfd6da"), 4.5f))
                        add(L("M94,208 Q110,290 150,306", 6f, color("#c8402f")))
                        add(P("M142,300 L164,300 L160,334 H146Z", color("#c8402f"), 4f))
                    },
                    tx = 6f,
                    ty = 10f,
                ),
            )
            add(note(204f, 170f, 1f, 10f))
            add(note(254f, 150f, 1.15f, 18f))
            add(note(156f, 150f, 0.8f, -10f))
        }

    /** La note de musique (la lambda n de reglages()) ; le E de largeur 0 ne trace rien (SVG). */
    private fun note(
        x: Float,
        y: Float,
        s: Float,
        r: Float,
    ): Node =
        Group(
            listOf(
                L("M0,0 V-46 Q18,-40 20,-22", 7f),
                E(-9f, 2f, 13f, 10f, INK, 2f, -20f),
                L("M0,-2 V-44", 2.5f, color("#fff6e0")),
                E(-9f, 2f, 8f, 5.5f, color("#fff6e0"), 0f, -20f),
            ),
            tx = x,
            ty = y,
            rot = r,
            sx = s,
            sy = s,
        )

    /** quitter() : la sortie des artistes. */
    fun quitter(): List<Node> =
        buildList {
            add(rect(y = 50f, w = 300f, h = 380f, f = color("#7a2230")))
            for (x in listOf(8f, 66f, 124f, 182f, 240f)) add(F("M$x,50 h26 l4,240 h-34Z", color("#5d1519"), 0.8f))
            add(rayons(150f, 330f, 16, OR, 0.22f))
            add(nimbe(150f, 236f, 104f))
            add(P("M-10,286 H310 V430 H-10Z", color("#a9683f"), 5f))
            for (x in listOf(-10f, 50f, 110f, 190f, 250f, 310f)) {
                add(L("M${150f + (x - 150f) * 0.7f},288 L${x + (x - 150f) * 0.35f},430", 3.5f, color("#5a2e1c")))
            }
            add(P("M196,322 L282,296 L262,254 L186,296Z", color("#8a5434"), 5f))
            add(E(140f, 340f, 86f, 28f, color("#120a1c"), 5.5f))
            add(
                Group(
                    listOf(jambe(112f, -12f, -1), jambe(166f, 10f, 1)),
                    clip = svg("M-20,0 H320 V340 Q220,372 140,364 Q60,366 40,340 H-20Z"),
                ),
            )
            add(
                Group(
                    listOf(
                        P("M-74,14 Q-40,-10 0,-8 Q42,-10 76,14 Q40,28 0,28 Q-40,28 -74,14Z", color("#e2bc62"), 6f),
                        P("M-38,8 Q-38,-48 0,-50 Q40,-48 40,8 Q0,18 -38,8Z", color("#f0cf7a"), 6f),
                        P("M-38,-2 Q0,8 40,-2 V10 Q0,20 -38,10Z", color("#c8402f"), 5f),
                    ),
                    tx = 222f,
                    ty = 150f,
                    rot = 24f,
                    sx = 0.8f,
                    sy = 0.8f,
                ),
            )
            add(L("M176,190 l-6,16 M204,204 l-4,18", 5f, color("#fff6e0")))
        }

    /** La jambe qui danse (la lambda jambe de quitter()). */
    private fun jambe(
        x: Float,
        r: Float,
        k: Int,
    ): Node =
        Group(
            listOf(
                P("M-13,6 V-66 H13 V6Z", color("#7d5a33"), 5f),
                P("M-14,-62 V-84 H14 V-62Z", color("#fff6e0"), 4.5f),
                P("M-15,-82 V-104 Q-12,-118 ${k * 14},-116 L${k * 42},-112 Q${k * 46},-96 ${k * 16},-92 V-82Z", color("#4a2c1a"), 5f),
            ),
            tx = x,
            ty = 342f,
            rot = r,
        )

    /** arcane() : le cadre du menu, avec son chiffre romain en Cochin. */
    fun arcane(
        n: String,
        dessin: List<Node>,
        c: Int,
    ): Node =
        support(
            color("#f4ead3"),
            listOf(
                Group(
                    listOf(
                        Group(dessin + angles(56f, 352f, P("M-6,-6 H27 Q26,24 -6,27Z", color("#f4ead3"), 5f)), effect = Effect.WobbleMain),
                    ) +
                        listOf(
                            Shape(svg("M-5,-5 H305 V56 H-5Z"), Fill.Solid(c), Stroke(INK, 5f, PaintStrokeCap.BUTT, PaintStrokeJoin.MITER)),
                            Shape(svg("M-5,352 H305 V430 H-5Z"), Fill.Solid(color("#f4ead3")), Stroke(INK, 5f, PaintStrokeCap.BUTT, PaintStrokeJoin.MITER)),
                        ),
                    clip = CADRE,
                ),
                T(150f, 42f, 38f, n, color("#fff6e0"), Anchor.Middle, 700, Family.Cochin, 4f),
            ),
        )

    /** La planche du menu, comme le menu.html de menu.py : six cases de 332 x 452, marge de 16. */
    fun pageMenu(face: Image): Node {
        val entrees =
            listOf(
                Triple("I", { aventure(face) }, color("#c8402f")),
                Triple("II", { table() }, color("#34508f")),
                Triple("III", { classique() }, color("#2a5b57")),
                Triple("IIII", { collection() }, color("#a8743f")),
                Triple("V", { reglages() }, color("#6a58b8")),
                Triple("VI", { quitter() }, color("#4a2c3a")),
            )
        return Group(
            entrees.mapIndexed { i, (n, dessin, c) ->
                Group(listOf(arcane(n, dessin(), c)), tx = (i * LW + 16).toFloat(), ty = 16f)
            },
        )
    }
}
