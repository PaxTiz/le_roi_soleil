package solitaire.arteditor

import org.jetbrains.skia.PaintStrokeCap
import org.jetbrains.skia.PaintStrokeJoin
import org.jetbrains.skia.Path
import solitaire.arteditor.Visages.ACIER
import solitaire.arteditor.Visages.ACIER2
import solitaire.arteditor.Visages.BOIS2
import solitaire.arteditor.Visages.GRIS1
import solitaire.arteditor.Visages.GRIS2
import solitaire.arteditor.Visages.NUITE
import solitaire.arteditor.Visages.OR1
import solitaire.arteditor.Visages.OR2
import solitaire.arteditor.Visages.PEAU
import solitaire.arteditor.Visages.PEAU2
import solitaire.arteditor.Visages.V
import solitaire.arteditor.Visages.barbe
import solitaire.arteditor.Visages.besicles
import solitaire.arteditor.Visages.blancsSourcils
import solitaire.arteditor.Visages.boutons
import solitaire.arteditor.Visages.buste
import solitaire.arteditor.Visages.cils
import solitaire.arteditor.Visages.joues
import solitaire.arteditor.Visages.moustache
import solitaire.arteditor.Visages.oeil
import solitaire.arteditor.Visages.plume
import solitaire.arteditor.Visages.rides
import solitaire.arteditor.Visages.sourcils
import solitaire.arteditor.Visages.tete
import solitaire.arteditor.Visages.tresse

// Les Chevaliers : l'armure est trop grande, puis à la bonne taille, puis rouillée. Port de art/chevaliers.py.
// Comme le Python concatène des chaînes SVG, ici les fonctions renvoient des listes de dessins,
// du fond vers le devant. Origine au milieu du visage pour les personnages en buste.

// Couleurs des plumes, partagées entre casque() et dansCasque() pour ne pas dupliquer les littéraux.
private val ROUGE_PLUME = color("#c8402f")
private val ROUGE_PLUME2 = color("#8f2620")

object Chevaliers : Famille {
    override val couleur: Int = color("#34609f")

    // Le SYMBOLE du Python est du SVG brut : décomposé en formes. Les tracés contourés n'ont pas
    // de stroke-linecap ni stroke-linejoin explicite (défauts SVG : bouts plats, jointures miter),
    // et leur remplissage par défaut est sans aire (segments de droite), donc fill = null.
    override fun symbole(c: Int): Node =
        Group(
            listOf(
                F("M-17,24 Q-20,-2 -14,-12 Q-8,-20 0,-20 Q8,-20 14,-12 Q20,-2 17,24 Q0,30 -17,24Z", color("#fff")),
                F("M0,-20 Q6,-32 24,-26 Q20,-14 12,-13Z", color("#fff")),
                Shape(svg("M-17,-1 H-3 M3,-1 H17"), null, Stroke(c, 5f, PaintStrokeCap.BUTT, PaintStrokeJoin.MITER)),
                Shape(svg("M0,4 V24 M-9,9 V19 M9,9 V19"), null, Stroke(c, 3f, PaintStrokeCap.ROUND, PaintStrokeJoin.MITER)),
            ),
        )

    override fun fond(): List<Node> = muraille() + nimbe(150f, 242f, 114f)

    // Titre (le même que dans CollectionWords.kt), dessin, taille et hauteur du personnage sur son fond.
    // Sans taille (null), le dessin remplit déjà la carte : il est seulement décalé.
    override val cartes: List<CarteFamille> =
        listOf(
            CarteFamille("LE HEAUME", ::heaume, null, -20f),
            CarteFamille("LA TRAPPE", ::trappe, 0.92f, 256f),
            CarteFamille("LA MÈCHE", ::meche, 0.98f, 262f),
            CarteFamille("LA MONTURE", ::monture, null, -14f),
            CarteFamille("LES MAILLES", ::mailles, 0.94f, 222f),
            CarteFamille("LE ROCHER", ::rocher, 0.94f, 208f),
        )

    // la pierre d'un château, à peine dessinée
    fun muraille(): List<Node> =
        listOf(
            F("M0,80 H300 V430 H0Z", color("#a9c0d6")),
            rayons(150f, 240f, 16, color("#ffffff"), 0.28f),
            L("M0,150 H60 M240,150 H300 M30,150 V190 M0,190 H46 M254,190 H300 M270,150 V190 M16,190 V230 M0,230 H40 M262,230 H300 M284,190 V230", 3.5f, color("#7f9ab8")),
        )

    // Le SVG brut <g transform="translate(x,y) rotate(r) scale(sx,1)"> du Python : un seul Group,
    // qui applique translate, puis rotate, puis scale dans cet ordre.
    fun gantelet(
        x: Float,
        y: Float,
        r: Float = 0f,
        sx: Float = 1f,
    ): Node =
        Group(
            listOf(
                P("M-22,10 Q-28,-12 -12,-20 H14 Q26,-16 22,-8 Q28,-2 22,4 Q24,14 12,16 H-6 Q-18,18 -22,10Z", ACIER, 5f),
                L("M22,-8 L4,-7 M22,4 L4,4", 3.5f),
            ),
            tx = x,
            ty = y,
            rot = r,
            sx = sx,
            sy = 1f,
        )

    // le bébé des Chevaliers, dans le casque de son père
    fun heaume(): List<Node> =
        buildList {
            addAll(muraille())
            add(nimbe(150f, 240f, 118f))
            addAll(ombre("M84,430 Q84,372 116,354 H184 Q216,372 216,430Z", ACIER, ACIER2, "M178,340 H240 V440 H160 Q194,396 178,340Z"))
            for (y in listOf(378, 392)) {
                for (x in ((if (y == 378) 96 else 103) until 196 step 18)) {
                    add(L("M$x,$y q7,8 14,0", 3f, color("#66768a")))
                }
            }
            add(P("M164,140 Q176,96 226,104 Q262,112 264,148 Q250,140 244,152 Q232,142 224,156 Q208,148 190,166Z", color("#c8402f"), 5.5f))
            add(L("M178,146 Q206,118 246,136", 3.5f, color("#8f2620")))
            val h = "M150,140 Q66,142 64,232 L68,326 Q72,350 108,358 H192 Q228,350 232,326 L236,232 Q234,142 150,140Z"
            addAll(ombre(h, ACIER, ACIER2, "M250,130 V370 H150 Q208,330 210,240 Q208,170 172,136Z", 6f))
            add(L("M150,142 V196", 5f))
            add(P("M58,220 Q50,232 58,246 H78 V220Z", color("#e6a92f"), 4.5f))
            add(P("M242,220 Q250,232 242,246 H222 V220Z", color("#b97d1c"), 4.5f))
            // la visière relevée, et deux yeux très contents au fond
            val f = "M88,238 Q88,214 112,212 H188 Q212,214 212,238 V300 Q206,336 150,338 Q94,336 88,300Z"
            add(P(f, color("#2b2334"), 5.5f))
            // C(150,282,60,PEAU,0) en Python : un stroke-width à zéro ne peint pas le contour,
            // d'où ce cercle rempli sans Stroke (le helper C mettrait un contour à l'encre).
            add(
                clip(
                    f,
                    Shape(Path.Circle(150f, 282f, 60f), Fill.Solid(PEAU)),
                    F("M170,210 Q196,280 160,340 H230 V210Z", PEAU2),
                    *joues(Triple(106f, 302f, 13f), Triple(192f, 302f, 13f)).toTypedArray(),
                ),
            )
            add(P(f, null, 5.5f))
            addAll(oeil(120f, 262f, 23f, 25f, 128f, 268f, 9f))
            addAll(oeil(177f, 261f, 23f, 25f, 185f, 267f, 9f))
            add(L("M143,282 Q150,289 157,282", 4f))
            add(P("M118,300 Q150,314 182,298 Q180,328 150,329 Q121,328 118,300Z", color("#5c1a22"), 4.5f))
            add(P("M143,307 v12 h14 v-12Z", color("#fff"), 3f))
            add(P("M76,214 Q82,178 150,176 Q218,178 224,214 Q150,194 76,214Z", ACIER, 5.5f))
            for ((x, y, dd) in listOf(Triple(110, 186, -2), Triple(130, 183, -1), Triple(170, 183, 1), Triple(190, 186, 2))) {
                add(L("M$x,$y l$dd,12", 4f))
            }
            // il appelle, et ça résonne
            add(L("M46,262 Q32,286 46,312 M28,248 Q6,286 28,326 M254,262 Q268,286 254,312", 5f, color("#fff6e0")))
            // le marteau, en SVG brut dans un <g transform="translate(252,352) rotate(24)">
            add(
                Group(
                    listOf(
                        P("M-8,-10 L-7,-84 L0,-98 L7,-84 L8,-10Z", color("#dba56a"), 5f),
                        P("M-24,-12 H24 V0 H-24Z", color("#a9683f"), 4.5f),
                        P("M-6,0 H6 V26 H-6Z", color("#8a5434"), 4.5f),
                    ),
                    tx = 252f,
                    ty = 352f,
                    rot = 24f,
                ),
            )
            add(P("M214,384 Q206,366 222,362 H242 Q256,368 250,378 Q252,390 238,392 H226 Q216,392 214,384Z", PEAU, 5f))
        }

    // son cheval était fatigué
    fun monture(): List<Node> =
        buildList {
            val cheval = color("#b9794a")
            val cheval2 = color("#8d5430")
            addAll(muraille())
            add(nimbe(150f, 246f, 116f))
            // le cheval, en travers des épaules
            add(L("M40,238 Q16,250 22,292 Q24,312 14,324", 17f))
            add(L("M40,238 Q16,250 22,292 Q24,312 14,324", 8f, color("#4a2c1a")))
            val d = "M36,250 Q30,196 84,188 Q150,172 204,192 L226,160 Q236,150 246,160 L262,168 Q284,200 288,240 Q284,258 268,254 Q254,250 250,228 L240,216 Q226,258 196,262 H70 Q42,266 36,250Z"
            addAll(ombre(d, cheval, cheval2, "M30,236 Q150,250 226,228 L262,262 V290 H20Z", 5.5f))
            add(P("M92,186 Q140,176 186,188 L190,262 H88Z", color("#34609f"), 5f))
            add(L("M93,196 Q140,186 187,198", 4f, color("#e6a92f")))
            add(soleilSimple(112f, 222f))
            add(P("M206,194 Q196,160 222,146 Q236,140 240,156 Q226,168 222,196Z", color("#4a2c1a"), 5f))
            add(P("M234,160 L232,138 L248,154Z", cheval, 4.5f))
            add(E(256f, 190f, 10f, 12f, color("#fff"), 4f))
            add(dot(259f, 194f, 4.5f))
            add(L("M244,176 Q254,170 264,178", 4.5f))
            add(L("M270,232 q6,-2 8,4 M262,246 Q274,246 282,238", 4f))
            for ((x0, x1) in listOf(62 to 70, 84 to 96, 206 to 214, 226 to 236)) {
                add(L("M$x0,250 Q${x0 - 4},290 ${x1 - 4},332", 21f))
                add(L("M$x0,250 Q${x0 - 4},290 ${x1 - 4},332", 11f, if (x0 == 84 || x0 == 206) cheval else cheval2))
                add(P("M${x1 - 15},330 h20 l5,18 h-30Z", color("#3a2a3a"), 4f))
            }
            // le chevalier, ravi
            addAll(ombre("M66,430 Q66,372 112,356 H188 Q234,372 234,430Z", ACIER, ACIER2, "M186,340 H250 V440 H164 Q200,396 186,340Z", 5.5f))
            add(P("M104,352 Q150,376 196,352 L192,338 H108Z", ACIER, 5f))
            val h = "M150,196 Q90,196 90,258 V318 Q94,352 150,356 Q206,352 210,318 V258 Q210,196 150,196Z"
            addAll(ombre(h, ACIER, ACIER2, "M224,190 V360 H150 Q194,330 194,260 Q192,214 166,194Z", 6f))
            val f = "M104,258 Q104,234 150,234 Q196,234 196,258 V312 Q190,342 150,343 Q110,342 104,312Z"
            addAll(ombre(f, PEAU, PEAU2, "M206,230 V350 H150 Q184,320 182,270 Q180,246 166,232Z", 5f))
            addAll(joues(Triple(116f, 306f, 10f), Triple(186f, 306f, 10f)))
            addAll(oeil(130f, 266f, 17f, 19f, 136f, 262f, 7f))
            addAll(oeil(171f, 265f, 18f, 20f, 177f, 261f, 7.5f))
            add(L("M112,246 Q128,234 144,245", 6f))
            add(L("M158,243 Q174,230 190,243", 6f))
            add(P("M150,276 Q138,294 146,298 Q154,300 160,294", PEAU, 4.5f))
            add(P("M120,310 Q150,322 182,308 Q180,334 150,335 Q123,334 120,310Z", color("#5c1a22"), 4.5f))
            add(P("M123,312 Q150,322 179,310 L176,320 Q150,329 126,321Z", color("#fff"), 3f))
            add(P("M150,302 Q130,294 112,310 Q104,314 100,304 Q112,288 150,296 Q188,288 200,304 Q196,314 188,310 Q170,294 150,302Z", color("#a8492b"), 4f))
            add(P("M84,232 Q92,188 150,186 Q208,188 216,232 Q150,210 84,232Z", ACIER, 5.5f))
            for ((x, y, dd) in listOf(Triple(112, 198, -2), Triple(131, 194, -1), Triple(169, 194, 1), Triple(188, 198, 2))) {
                add(L("M$x,$y l$dd,12", 4f))
            }
            add(P("M150,188 Q134,146 156,126 Q176,112 196,130 Q184,134 186,146 Q172,146 172,160 Q162,166 160,188Z", color("#c8402f"), 5f))
            add(gantelet(82f, 306f, -4f))
            add(gantelet(222f, 306f, 4f, -1f))
        }

    // Le SVG brut du Python : un <g transform="translate(x,y)"> de rayons tournés (rotate(a)
    // autour de l'origine, d'où un Group par rayon) et un point central.
    fun soleilSimple(
        x: Float,
        y: Float,
    ): Node =
        Group(
            buildList {
                for (a in 0 until 360 step 45) {
                    add(Group(listOf(F("M-4,-10 L0,-19 L4,-10Z", color("#e6a92f"))), rot = a.toFloat()))
                }
                add(dot(0f, 0f, 9f, color("#e6a92f")))
            },
            tx = x,
            ty = y,
        )

    fun levres(y: Float = 44f): List<Node> = listOf(L("M-14,${f0(y)} Q0,${f0(y + 11f)} 16,${f0(y - 2f)}", 5f))

    fun plastron(
        c: Int = ACIER,
        c2: Int = ACIER2,
        w: Float = 84f,
        y: Float = 66f,
    ): List<Node> =
        buildList {
            addAll(buste(c, c2, w, y))
            add(L("M0,${f0(y + 14f)} V220", 4f, c2))
            add(P("M-46,${f0(y - 4f)} Q0,${f0(y + 24f)} 46,${f0(y - 4f)} L40,${f0(y - 22f)} H-40Z", c, 5f))
            add(dot(-w + 22f, y + 26f, 3.4f))
            add(dot(w - 22f, y + 26f, 3.4f))
        }

    // derrière, puis la visière relevée : le Python renvoie un tuple (a, v).
    // pl peut être null (pas de plume), comme dans les sites d'appel meche et rocher.
    fun casque(
        c: Int = ACIER,
        c2: Int = ACIER2,
        pl: Int? = ROUGE_PLUME,
        pl2: Int = ROUGE_PLUME2,
    ): Pair<List<Node>, List<Node>> {
        val a =
            buildList {
                if (pl != null) add(plume(4f, -84f, pl, pl2, 0.9f, 18f))
                addAll(ombre("M0,-84 Q-76,-84 -76,-10 V42 Q-70,80 0,84 Q70,80 76,42 V-10 Q76,-84 0,-84Z", c, c2, "M90,-90 V90 H0 Q62,60 58,-10 Q56,-66 20,-88Z", 5.5f))
            }
        val v =
            buildList {
                add(P("M-82,-32 Q-72,-94 0,-96 Q72,-94 82,-32 Q0,-64 -82,-32Z", c, 5.5f))
                for ((x, y, dd) in listOf(Triple(-42, -78, -3), Triple(-20, -84, -1), Triple(20, -84, 1), Triple(42, -78, 3))) {
                    add(L("M$x,$y l$dd,12", 4f))
                }
                add(C(-76f, -28f, 7f, OR1, 4f))
                add(C(76f, -28f, 7f, OR2, 4f))
            }
        return a to v
    }

    // déballe le tuple de casque() : derrière, puis le personnage, puis la visière
    fun dansCasque(
        t: List<Node>,
        c: Int = ACIER,
        c2: Int = ACIER2,
        pl: Int? = ROUGE_PLUME,
        pl2: Int = ROUGE_PLUME2,
    ): List<Node> {
        val (a, v) = casque(c, c2, pl, pl2)
        return a + t + v
    }

    fun frange(
        c: Int,
        w: Float = 58f,
    ): List<Node> =
        listOf(
            P("M${f0(-w)},-6 Q${f0(-w - 8f)},-70 0,-72 Q${f0(w + 8f)},-70 ${f0(w)},-6 Q${f0(w * 0.7f)},-40 ${f0(w * 0.1f)},-46 Q${f0(-w * 0.5f)},-34 ${f0(-w)},-6Z", c, 5f),
        )

    // elle s'est faufilée dans l'armure de son père
    fun trappe(): List<Node> =
        buildList {
            val (a, _) = casque()
            add(
                Visages.g(
                    0f,
                    -96f,
                    a +
                        listOf(
                            P("M-60,-20 Q-60,-44 0,-46 Q60,-44 60,-20 V10 Q50,40 0,62 Q-50,40 -60,10Z", ACIER, 5f),
                            L("M-46,-12 H-8 M8,-12 H46", 9f),
                            L("M0,0 V44 M-18,8 V34 M18,8 V34", 4f),
                        ),
                    0.66f,
                ),
            )
            addAll(ombre("M-124,170 Q-134,-30 -56,-50 H56 Q134,-30 124,170Z", ACIER, ACIER2, "M70,-60 Q110,40 80,180 H150 V-60Z", 6f))
            addAll(Visages.miroir { s -> listOf(P("M60,-48 Q126,-50 134,24 Q100,40 78,20Z", if (s > 0) ACIER else ACIER2, 5.5f)) })
            add(dot(-92f, 140f, 3.6f))
            add(dot(92f, 140f, 3.6f))
            add(dot(-70f, 0f, 3.6f))
            add(dot(70f, 0f, 3.6f))
            add(P("M-58,10 Q-58,-4 -44,-4 H44 Q58,-4 58,10 V104 Q58,116 44,116 H-44 Q-58,116 -58,104Z", NUITE, 6f))
            add(
                clip(
                    "M-58,-4 H58 V116 H-58Z",
                    Visages.g(
                        0f,
                        60f,
                        tete(w = 56f, h = 58f, mi = 0f, px = -6f, n = "petit", b = "trou") +
                            frange(color("#c65a2b")) +
                            cils() +
                            tresse(-60f, 14f, 2, color("#c65a2b"), OR1, -2f),
                        0.84f,
                    ),
                    P("M-50,108 Q-54,92 -38,92 Q-26,92 -26,104 V120 H-48Z", PEAU, 4.5f),
                ),
            )
            add(P("M-58,10 Q-58,-4 -44,-4 H44 Q58,-4 58,10 V104 Q58,116 44,116 H-44 Q-58,116 -58,104Z", null, 6f))
            addAll(tresse(43f, 76f, 3, color("#c65a2b"), OR1, 1f, 11f))
            addAll(ombre("M58,2 L112,-14 V122 L58,110Z", ACIER, ACIER2, "M90,-20 H130 V130 H84Z", 5f))
            add(C(100f, 54f, 5f, OR1, 3.5f))
            add(P("M52,10 h12 v16 h-12Z M52,84 h12 v16 h-12Z", OR2, 3.5f))
        }

    // casque obligatoire, mais percé
    fun meche(): List<Node> =
        buildList {
            // cheminR est une chaîne de chemin, pas un helper
            val cheminR = "M10,-96 Q-6,-132 26,-132 M24,-92 Q22,-126 50,-118 M-4,-94 Q-30,-122 -10,-134"
            addAll(plastron())
            addAll(dansCasque(tete(w = 54f, h = 60f, o = false, px = 5f, py = -5f, mi = 0.3f, d = 2f, b = "moue") + boutons(), pl = null))
            add(L(cheminR, 16f))
            add(L(cheminR, 8f, color("#c8402f")))
            add(P("M-6,-64 Q-60,-58 -50,18 Q-34,2 -28,-16 Q-16,-44 16,-58Z", color("#c8402f"), 5f))
            add(L("M-14,-54 Q-40,-38 -42,-6", 3.5f, color("#8f2620")))
            add(C(78f, 20f, 6f, OR1, 4f))
            // C(78,34,7,"none",4) en Python : remplissage none, seul le contour est peint.
            add(Shape(Path.Circle(78f, 34f, 7f), null, Stroke(INK, 4f)))
            addAll(cils())
            addAll(tresse(-50f, 66f, 2, color("#c8402f"), OR1, -4f, 14f))
            add(P("M34,86 Q28,56 42,46 Q56,38 66,48 L72,96Z", ACIER, 5f))
            add(L("M46,52 L52,72 M58,48 L62,70", 3.5f))
        }

    // une maille à l'endroit, une maille en fer
    fun mailles(): List<Node> =
        buildList {
            addAll(plastron(color("#b6bcc6"), color("#838c9a")))
            add(C(0f, -84f, 24f, GRIS1, 5f))
            add(L("M-16,-90 Q0,-102 16,-90", 3.5f, GRIS2))
            addAll(tete(w = 54f, h = 64f, c = color("#f0c49e"), c2 = color("#cc966c"), px = -3f, py = 5f, mi = 0.2f, sc = null, b = "sourire"))
            addAll(besicles())
            addAll(sourcils(21f, -28f, 11f, 0f, color("#8d877a"), 5f))
            addAll(rides(color("#cc966c")))
            add(P("M0,-72 Q-62,-70 -60,2 Q-46,-38 0,-44 Q46,-38 60,2 Q62,-70 0,-72Z", GRIS1, 5f))
            add(L("M-10,-62 Q-40,-54 -50,-22 M10,-62 Q40,-54 50,-22", 3.5f, GRIS2))
            val t = "M-62,96 H62 L70,190 H-70Z"
            add(P(t, color("#8795a6"), 5.5f))
            val trame =
                buildList {
                    var r = 0
                    for (y in 104..192 step 11) {
                        for (x in ((-78 + (r % 2) * 7) until 78 step 14)) {
                            add(L("M$x,$y q7,9 14,0", 3.2f, color("#dfe5ec")))
                        }
                        r++
                    }
                }
            add(clip(t, *trame.toTypedArray()))
            add(P(t, null, 5.5f))
            // le SVG brut <g transform="scale(s,1)"> pour s dans (1, -1)
            for (s in listOf(1f, -1f)) {
                add(
                    Group(
                        listOf(
                            L("M-104,66 L24,104", 9f),
                            L("M-104,66 L24,104", 4f, color("#dba56a")),
                            C(-106f, 65f, 7f, color("#c8402f"), 4f),
                        ),
                        sx = s,
                        sy = 1f,
                    ),
                )
            }
            add(P("M-86,98 Q-92,80 -74,76 L-56,80 Q-46,88 -52,100 Q-60,110 -72,108 Q-82,108 -86,98Z", PEAU, 4.5f))
            add(P("M86,98 Q92,80 74,76 L56,80 Q46,88 52,100 Q60,110 72,108 Q82,108 86,98Z", PEAU, 4.5f))
        }

    // le Python passe **k à tete ; les seuls sites d'appel utilisent px et mi
    fun vieux(
        px: Float = 6f,
        mi: Float = 0.1f,
    ): List<Node> = tete(w = 52f, h = 62f, o = false, c = color("#e6b88f"), c2 = color("#bf8b62"), sc = null, n = "gros", px = px, mi = mi)

    // il tire sur cette épée depuis soixante ans
    fun rocher(): List<Node> =
        buildList {
            addAll(plastron(color("#aaa79b"), color("#787467")))
            addAll(
                dansCasque(
                    vieux(px = 6f, mi = 0.3f) + blancsSourcils(y = -30f) + barbe(l = 150f, w = 52f) + moustache() + levres(44f),
                    c = color("#b9b5a8"),
                    c2 = color("#857f70"),
                    pl = null,
                ),
            )
            add(
                Visages.g(
                    0f,
                    24f,
                    ombre("M-150,190 Q-148,126 -100,116 Q-60,92 -10,104 Q50,90 96,114 Q146,124 150,190Z", color("#8a93a0"), color("#5f6875"), "M50,90 Q90,140 60,200 H160 V90Z", 6f) +
                        listOf(
                            L("M-96,140 l20,12 l-6,18 M60,130 l-12,16 l16,14", 4f, color("#5f6875")),
                            P("M-118,120 q14,-14 28,-4 q12,-8 20,4 q-22,10 -48,0Z", V, 4f),
                        ),
                ),
            )
            add(
                Visages.g(
                    0f,
                    136f,
                    listOf(
                        P("M-9,0 V-18 H9 V0Z", color("#cdd6de"), 4.5f),
                        P("M-50,-30 H50 V-18 H-50Z", OR1, 4.5f),
                        P("M-7,-30 V-62 H7 V-30Z", BOIS2, 4.5f),
                        C(0f, -68f, 9f, OR1, 4.5f),
                        L("M-14,0 H14", 5f),
                    ),
                ),
            )
            add(gantelet(-2f, 90f, 0f))
            add(L("M-62,92 l-14,-6 M62,92 l14,-6", 4.5f, color("#fff6e0")))
        }
}
