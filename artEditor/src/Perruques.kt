package solitaire.arteditor

import kotlin.math.max
import kotlin.math.round
import org.jetbrains.skia.PaintStrokeCap
import org.jetbrains.skia.PaintStrokeJoin
import solitaire.arteditor.Visages.ACIER
import solitaire.arteditor.Visages.BOIS1
import solitaire.arteditor.Visages.GRIS1
import solitaire.arteditor.Visages.LIN
import solitaire.arteditor.Visages.LIN2
import solitaire.arteditor.Visages.OR1
import solitaire.arteditor.Visages.PEAU
import solitaire.arteditor.Visages.PEAU2
import solitaire.arteditor.Visages.besicles
import solitaire.arteditor.Visages.blancsSourcils
import solitaire.arteditor.Visages.boutons
import solitaire.arteditor.Visages.bras
import solitaire.arteditor.Visages.buste
import solitaire.arteditor.Visages.ciel
import solitaire.arteditor.Visages.cils
import solitaire.arteditor.Visages.cou
import solitaire.arteditor.Visages.feston
import solitaire.arteditor.Visages.joues
import solitaire.arteditor.Visages.miroir
import solitaire.arteditor.Visages.moustache
import solitaire.arteditor.Visages.noeud
import solitaire.arteditor.Visages.oeil
import solitaire.arteditor.Visages.rides
import solitaire.arteditor.Visages.tete

// Les Perruques, des nobles : plus on est vieux, plus la coiffure est haute. Port de art/perruques.py.
// Le Python concatène des chaînes SVG ; ici chaque fonction renvoie des listes de dessins (List<Node>),
// du fond vers le devant. Les g() du Python sont ceux de visages.py (from visages import *) : d'où
// les appels préfixés Visages.g pour lever l'ambiguïté avec le g() de dessin.py. Les autres membres
// de Visages sont importés un par un : le compilateur refuse le import on demand depuis un object.

object Perruques : Famille {
    val POUDRE = color("#f3ecf4")
    val POUDRE2 = color("#c5b6d2")
    val ROSE = color("#d9808f")
    val ROSE2 = color("#a9536a")
    val BORD = color("#8f2f3c")
    val BORD2 = color("#661f2b")
    val VP = color("#f0c9a8")
    val VP2 = color("#cb9a74")

    /** Le trait des mèches, défaut de perruque() en Python ; factorisé pour ne pas dupliquer la couleur. */
    private val TRAIT_MECHE = color("#a795bb")

    override val couleur: Int = color("#c8402f")

    /** La mère, un navire de guerre dans la coiffure. */
    fun fregate(): List<Node> {
        val o = mutableListOf<Node>()
        o += ciel(color("#eeb08a"), color("#fff3d8"))
        o += nimbe(150f, 236f, 116f)
        o += F("M0,80 H300 V112 Q150,146 0,112Z", color("#d98a68"))
        o += P("M36,430 Q40,386 96,374 H204 Q260,386 264,430Z", color("#c8402f"), 5.5f)
        o += P("M84,380 Q94,390 104,382 Q114,392 126,384 Q138,394 150,386 Q162,394 174,384 Q186,392 196,382 Q206,390 216,380 L204,366 H96Z", LIN, 4.5f)
        o += P("M128,340 V372 Q150,388 172,372 V340Z", PEAU2, 5f)
        // la perruque poudrée, de plus en plus haute
        val d = "M150,172 Q106,166 96,196 Q70,204 76,234 Q54,252 68,278 Q52,300 72,320 Q74,344 98,342 L202,342 Q226,344 228,320 Q248,300 232,278 Q246,252 224,234 Q230,204 204,196 Q194,166 150,172Z"
        o += ombre(d, POUDRE, POUDRE2, "M206,150 Q226,250 190,360 H260 V150Z")
        for ((x, y) in listOf(72f to 300f, 72f to 334f, 228f to 300f, 228f to 334f)) {
            o += C(x, y, 17f, if (x < 150) POUDRE else POUDRE2, 5f)
            o += L("M${x - 7},${y + 3} Q${x - 6},${y - 8} ${x + 3},${y - 6} Q${x + 9},$y ${x + 2},${y + 5}", 3.5f, color("#8f7ba6"))
        }
        o += L("M100,232 Q118,200 142,196 M92,262 Q112,222 146,214 M200,232 Q182,200 158,196 M208,262 Q188,222 154,214", 4f, color("#a795bb"))
        val f = "M150,236 Q98,238 100,292 Q102,352 150,362 Q198,352 200,292 Q202,238 150,236Z"
        o += ombre(f, color("#f8dccb"), color("#e2b49d"), "M214,230 V370 H140 Q184,340 184,292 Q184,256 166,230Z")
        o += joues(Triple(116f, 318f, 13f), Triple(184f, 318f, 13f), c = color("#e8607a"), o = 0.75f)
        o += oeil(128f, 288f, 18f, 20f, 132f, 281f, 7f)
        o += oeil(174f, 286f, 18f, 21f, 178f, 278f, 7f)
        o += L("M108,262 Q126,248 142,260 M160,258 Q176,244 194,260", 5.5f)
        o += L("M112,276 l-10,-6 M192,274 l10,-6", 4.5f)
        o += L("M150,294 Q142,308 152,310", 4.5f)
        o += dot(188f, 334f, 3.6f)
        o += P("M122,322 Q150,334 180,318 Q178,350 150,352 Q124,350 122,322Z", color("#5c1a22"), 4.5f)
        o += P("M125,324 Q150,334 177,320 L174,332 Q150,342 128,334Z", color("#fff"), 3f)
        o += L("M122,322 Q150,334 180,318", 5f, color("#c8384a"))
        // la mer est une rangée de boucles ; le navire tire sa bordée.
        // Le groupe SVG translaté de 6 en y du Python devient un Group.
        o +=
            Group(
                buildList {
                    add(L("M150,150 V92 M120,152 V106 M182,152 V104", 6f))
                    add(L("M150,150 V92 M120,152 V106 M182,152 V104", 2.5f, color("#a9683f")))
                    add(P("M104,110 Q126,104 138,112 Q142,126 136,138 Q118,144 102,138 Q110,124 104,110Z", LIN, 4.5f))
                    add(P("M132,98 Q156,92 170,100 Q176,120 168,136 Q148,144 130,136 Q138,116 132,98Z", LIN, 4.5f))
                    add(P("M168,108 Q188,102 202,112 Q206,126 200,138 Q182,144 166,138 Q174,124 168,108Z", LIN, 4.5f))
                    add(P("M82,138 L92,148 H206 L230,128 Q226,168 198,186 H112 Q88,170 82,138Z", color("#8a5434"), 5f))
                    add(L("M92,156 H212", 4f, color("#e6a92f")))
                    for (x in listOf(112f, 138f, 164f, 190f)) add(P("M$x,162 h13 v11 h-13Z", INK, 2f))
                    add(P("M202,162 h20 v11 h-20Z", color("#565269"), 4f))
                    for ((x, y, r) in listOf(Triple(240f, 150f, 13f), Triple(252f, 172f, 16f), Triple(234f, 182f, 12f))) {
                        add(C(x, y, r, color("#fff6e0"), 4.5f))
                    }
                    add(C(284f, 160f, 9f, color("#2c2a3a"), 4f))
                    add(L("M262,150 h10 M266,160 h6", 3.5f))
                },
                ty = 6f,
            )
        o += P("M88,196 Q98,176 112,190 Q122,172 138,186 Q150,170 164,186 Q178,172 190,190 Q204,176 214,198 Q204,212 190,204 Q178,216 164,204 Q150,216 136,204 Q122,216 110,204 Q96,212 88,196Z", POUDRE, 5f)
        return o
    }

    /** L'habit : le cou, le buste et le col. */
    fun habit(
        c: Int,
        c2: Int,
        w: Float = 78f,
        y: Float = 66f,
    ): List<Node> =
        cou() + buste(c, c2, w, y) +
            listOf(
                P("M-20,${y - 4} Q-34,${y + 40} -28,${y + 66} Q-18,${y + 74} -9,${y + 66} Q0,${y + 76} 10,${y + 66} Q20,${y + 74} 29,${y + 64} Q34,${y + 40} 20,${y - 4}Z", LIN, 4.5f),
                P("M-34,${y - 12} Q0,${y + 10} 34,${y - 12} L30,${y + 8} Q0,${y + 22} -30,${y + 8}Z", LIN, 4.5f),
            )

    /**
     * La perruque : la masse derrière (a), puis la ligne du front (d).
     * Renvoie le couple (a, d), comme le tuple du Python.
     */
    fun perruque(
        haut: Int = 120,
        c: Int = POUDRE,
        c2: Int = POUDRE2,
        w: Int = 64,
        trait: Int = TRAIT_MECHE,
        roul: Boolean = true,
    ): Pair<List<Node>, List<Node>> {
        // round() du Python arrondit au pair le plus proche ; aucun appel ne tombe sur un .5
        val n = max(1, round((haut - 70) / 36.0).toInt())
        val cote =
            buildList {
                add(-w * 0.55f to (-haut + 4).toFloat())
                for (i in 0 until n) {
                    // .98 si i est impair, 1.06 sinon : le i%2 du Python
                    val k = if (i % 2 != 0) 0.98f else 1.06f
                    add(-w * k to (-haut + 4 + (haut - 50) * (i + 1).toFloat() / (n + 1)))
                }
                add(-w * 1.1f to -34f)
                add(-w * 1.14f to 8f)
                add(-w * 0.98f to 44f)
            }
        val pts = listOf(0f to -haut.toFloat()) + cote + listOf(0f to 46f) + cote.asReversed().map { (-it.first) to it.second }
        var a =
            ombre(
                feston(pts, 0.3f),
                c,
                c2,
                "M${w * 0.36f},${-haut - 40} Q${w * 0.9f},-40 ${w * 0.3f},70 H${w * 2f} V${-haut - 40}Z",
                5.5f,
            )
        // range(-88, -haut+20, -30) du Python : -88, -118, ... tant que la valeur dépasse la borne
        for (y in generateSequence(-88) { it - 30 }.takeWhile { it > -haut + 20 }) {
            a += L("M${-w * 0.55f},$y Q0,${y - 16} ${w * 0.55f},$y", 4f, trait)
        }
        var d = listOf(P("M0,-72 Q-62,-70 -62,-8 Q-44,-44 0,-48 Q44,-44 62,-8 Q62,-70 0,-72Z", c, 5f))
        if (roul) {
            d +=
                miroir { s ->
                    listOf(14f, 38f).flatMap { y ->
                        listOf(
                            C(70f, y, 13f, if (s > 0) c else c2, 4.5f),
                            L("M65,${y + 3} q1,-8 8,-6 q5,4 0,8", 3f, trait),
                        )
                    }
                }
        }
        return a to d
    }

    /** coiffe(t, **k) du Python : déballe le couple de perruque() — les paramètres sont explicites ici. */
    fun coiffe(
        t: List<Node>,
        haut: Int = 120,
        c: Int = POUDRE,
        c2: Int = POUDRE2,
        w: Int = 64,
        trait: Int = TRAIT_MECHE,
        roul: Boolean = true,
    ): List<Node> {
        val (a, d) = perruque(haut, c, c2, w, trait, roul)
        return a + t + d
    }

    /** On soulève la perruque pour vérifier qu'elle est dessous. */
    fun heritiere(): List<Node> {
        val c =
            listOf(
                0f to -138f,
                -50f to -140f,
                -96f to -112f,
                -122f to -66f,
                -130f to -14f,
                -128f to 38f,
                -114f to 86f,
                -78f to 112f,
            )
        // le Python miroire reversed(c[1:]) : le premier point n'est pas répété
        val pts = c + listOf(0f to 112f) + c.drop(1).asReversed().map { (-it.first) to it.second }
        val o = mutableListOf<Node>()
        o += ombre(feston(pts, 0.3f), POUDRE, POUDRE2, "M50,-180 Q110,0 50,130 H170 V-180Z", 6f)
        for ((x, y) in listOf(-60f to -90f, -92f to -30f, -94f to 34f, 64f to -90f, 94f to -30f, 92f to 34f, 0f to -104f)) {
            o += L("M${x - 10},${y + 6} q-2,-16 12,-14 q12,4 4,14 q-6,4 -10,-2", 4f, color("#a795bb"))
        }
        o += P("M-64,96 Q-62,70 0,70 Q62,70 64,96 V170 H-64Z", LIN, 5f)
        o += Visages.g(0f, 40f, tete(50f, 50f, mi = 0f, py = -5f, p = 7.5f, n = "petit", b = "dent"), 1f)
        o += P("M-66,18 Q-52,-46 0,-46 Q54,-46 66,18 Q46,-8 30,-6 Q16,-22 0,-6 Q-16,-22 -30,-6 Q-48,-8 -66,18Z", POUDRE, 5.5f)
        for ((x, y) in listOf(-30f to 92f, -16f to 99f, 0f to 102f, 16f to 99f, 30f to 92f)) {
            o += C(x, y, 5.5f, color("#fff"), 3.5f)
        }
        o += cils(20f, 38f)
        o += noeud(50f, -92f, ROSE, 2.3f)
        return o
    }

    /** La pièce montée avance toute seule. */
    fun buffet(): List<Node> {
        // la lambda et du Python : un étage de la pièce montée, son ombre et sa dentelle
        fun et(
            y: Float,
            w: Float,
            h: Float,
            c: Int,
            c2: Int,
        ): List<Node> {
            val vagues =
                (0 until 5).joinToString(" ") { i ->
                    "Q${f0(w + 4 - (i + 0.5f) * (2 * w + 8) / 5)},${y - h + 24} ${f0(w + 4 - (i + 1) * (2 * w + 8) / 5)},${y - h + 6}"
                }
            return ombre(
                "M${-w},$y V${y - h} H$w V${y}Z",
                c,
                c2,
                "M${w * 0.4f},${y - h - 6} H${w + 10} V${y + 6} H${w * 0.3f}Z",
                5f,
            ) + listOf(P("M${-w - 4},${y - h - 4} H${w + 4} V${y - h + 6} " + vagues + "Z", LIN, 4.5f))
        }
        val o = mutableListOf<Node>()
        o += tete(52f, 54f, mi = 0f, px = -8f, n = "petit", b = "trou")
        o += et(-26f, 66f, 34f, color("#f0b9c4"), color("#cf8a9b"))
        o += et(-64f, 46f, 30f, color("#f6dfa4"), color("#d6b468"))
        o += et(-98f, 28f, 24f, color("#f0b9c4"), color("#cf8a9b"))
        o += C(0f, -134f, 10f, color("#c8402f"), 4.5f)
        o += L("M2,-143 q4,-10 14,-10", 3.5f)
        for ((x, y) in listOf(-40f to -40f, 0f to -38f, 40f to -40f, -24f to -74f, 24f to -74f)) {
            o += C(x, y, 5.5f, color("#c8402f"), 3.5f)
        }
        o += ombre("M-150,66 Q-120,40 -66,48 Q-30,70 0,62 Q36,72 70,48 Q120,42 150,66 V180 H-150Z", LIN, LIN2, "M70,40 Q100,110 60,190 H160 V40Z", 5.5f)
        o += L("M-100,70 Q-104,120 -116,170 M-50,76 Q-52,130 -60,170 M0,80 V170 M52,78 Q56,130 62,170", 4f, LIN2)
        o += P("M-60,62 Q-66,44 -50,42 Q-36,42 -34,56 L-38,70 H-56Z", PEAU, 4.5f)
        o += P("M60,62 Q66,44 50,42 Q36,42 34,56 L38,70 H56Z", PEAU, 4.5f)
        return o
    }

    /** Perruque blanche obligatoire — ici teinte en vert (N, N2 du Python, en minuscules). */
    fun teinture(): List<Node> {
        val n = color("#8ecf3f")
        val n2 = color("#5b9a24")
        val o = mutableListOf<Node>()
        o += habit(BORD, BORD2)
        o += coiffe(tete(54f, 64f, mi = 0.3f, px = 7f, d = 2f, b = "sourire") + boutons(), haut = 112, c = n, c2 = n2, trait = n2)
        for ((x, y) in listOf(-72f to 52f, 74f to 54f, -46f to -30f)) {
            o += P("M${x - 5},$y Q${x - 8},${y + 16} $x,${y + 22} Q${x + 8},${y + 16} ${x + 5},${y}Z", n, 3.5f)
        }
        o += bras(-58f, 118f, -92f, 100f, BORD2)
        o += bras(58f, 118f, 96f, 90f, BORD)
        val seau = P("M-118,104 Q-118,90 -102,90 H-88 Q-74,92 -76,104 Q-82,116 -98,114 Q-114,116 -118,104Z", PEAU, 4.5f)
        o +=
            Visages.g(
                -98f,
                64f,
                listOf(
                    P("M-22,-18 H22 L18,34 H-18Z", color("#9aa2b2"), 5f),
                    E(0f, -18f, 22f, 7f, n, 4.5f),
                    P("M12,-14 q4,20 9,22 q5,-4 1,-22Z", n, 3.5f),
                ),
            )
        o += seau
        o +=
            Visages.g(
                98f,
                48f,
                listOf(
                    L("M0,40 V-20", 11f),
                    L("M0,40 V-20", 5f, BOIS1),
                    P("M-12,-20 H12 V-30 H-12Z", ACIER, 4f),
                    P("M-12,-30 L-9,-54 L0,-46 L8,-56 L12,-30Z", n, 4f),
                ),
                1f,
                12f,
            )
        o += P("M84,92 Q78,76 92,72 H106 Q116,78 112,90 Q106,100 96,98 Q86,100 84,92Z", PEAU, 4.5f)
        return o
    }

    /** Le chat que le Face-à-main devine mal — un seul groupe, comme le g() du Python. */
    private fun chat(): Node =
        Visages.g(
            0f,
            0f,
            listOf(
                P("M-24,8 L-28,-26 L-10,-14 H10 L28,-26 L24,8 Q0,26 -24,8Z", color("#3a3444"), 4.5f),
                E(-10f, -2f, 6f, 7f, color("#f2d54a"), 3f),
                E(10f, -2f, 6f, 7f, color("#f2d54a"), 3f),
                dot(-9f, -2f, 2.6f),
                dot(11f, -2f, 2.6f),
                P("M-3,7 H3 L0,11Z", color("#e889a8"), 2.5f),
            ),
        )

    /** Il devine tout, sauf le chat. */
    fun faceAMain(): List<Node> {
        val o = mutableListOf<Node>()
        o += habit(color("#34609f"), color("#24457a"))
        o +=
            coiffe(
                tete(52f, 64f, c = VP, c2 = VP2, px = 6f, mi = 0.35f, sc = color("#8d877a"), n = "gros", b = "sourire") +
                    rides(VP2) + moustache(GRIS1, 4f, 36f),
                haut = 172,
                w = 64,
                c = color("#e9e6ea"),
                c2 = color("#b9b2c2"),
                trait = color("#9c93a8"),
            )
        o += Visages.g(18f, -122f, chat(), 0.95f)
        o += L("M-54,-110 Q-92,-104 -84,-140 Q-78,-154 -90,-164", 13f)
        o += L("M-54,-110 Q-92,-104 -84,-140 Q-78,-154 -90,-164", 7f, color("#3a3444"))
        o += besicles(21f, 19f)
        o += bras(56f, 106f, 84f, 86f, color("#34609f"))
        o += L("M40,8 L84,78", 10f)
        o += L("M40,8 L84,78", 4.5f, OR1)
        o += P("M70,88 Q64,70 78,66 H94 Q106,72 100,86 Q96,96 84,94 Q74,96 70,88Z", VP, 4.5f)
        return o
    }

    /** Même visage que les autres ancêtres ; elle n'a rien remarqué. */
    fun lustre(): List<Node> {
        // F1, F2, T du Python, renommés : T masquait le helper T() et F1/F2 prêtaient à confusion avec F().
        val lustreClair = color("#f4f1f4")
        val lustreFonce = color("#c5bdcd")
        val lustreTrait = color("#a89fb5")
        val b = mutableListOf<Node>()
        b += L("M0,-250 V-196", 9f)
        b += L("M0,-250 V-196", 4f, OR1)
        b += L("M-128,-196 Q0,-150 128,-196", 16f)
        b += L("M-128,-196 Q0,-150 128,-196", 8f, OR1)
        for ((x, y) in listOf(-126f to -198f, -82f to -184f, 82f to -184f, 126f to -198f)) {
            b += P("M${x - 8},${y - 4} v-22 h16 v22Z", color("#fff6e0"), 4f)
            b += fire(x, y - 26f, 0.3f)
            b += P("M${x - 15},${y - 6} h30 l-6,11 h-18Z", OR1, 4.5f)
        }
        b += fire(-38f, -116f, 1.05f, -16f)
        b += fire(38f, -116f, 1.05f, 16f)
        b += fire(0f, -124f, 1.4f)
        val v =
            tete(50f, 66f, c = color("#ecc8ab"), c2 = color("#c6997a"), px = 5f, mi = 0.5f, sc = null, n = "gros", b = "sourire", j = 0.9f) +
                blancsSourcils(lustreClair) + rides(color("#c6997a")) + cils() + listOf(dot(34f, 38f, 3.2f))
        val o = mutableListOf<Node>()
        o += habit(BORD, BORD2, 80f)
        o += coiffe(v, haut = 136, w = 62, c = lustreClair, c2 = lustreFonce, trait = lustreTrait)
        o += P("M-34,-118 Q-20,-98 -6,-112 Q6,-94 18,-110 Q30,-100 36,-118 Q18,-138 0,-138 Q-20,-138 -34,-118Z", color("#4a3a44"), 4.5f)
        for ((x, y) in listOf(-34f to 74f, -18f to 83f, 0f to 86f, 18f to 83f, 34f to 74f)) {
            o += C(x, y, 6f, color("#fff"), 3.5f)
        }
        return b + o + listOf(L("M-70,-150 q-10,-12 2,-22 q8,-10 0,-20 M72,-148 q10,-12 0,-22", 4.5f, color("#6b5560")))
    }

    override fun fond(): List<Node> =
        ciel(color("#eeb08a"), color("#fff3d8"), 150f, 250f) +
            listOf(
                nimbe(150f, 242f, 114f),
                F("M0,80 H300 V112 Q150,142 0,112Z", color("#d98a68")),
            )

    /**
     * SYMBOLE du Python : deux tracés SVG bruts. Le premier est rempli de blanc sans contour ;
     * le second est contouré dans la couleur [c] (le h du lambda), bouts ronds et jointures
     * mitre — le SVG brut n'a pas de stroke-linejoin, dont le défaut est miter et non round.
     */
    override fun symbole(c: Int): Node =
        Group(
            listOf(
                Shape(
                    svg("M0,-25 Q-20,-25 -18,-10 Q-27,-8 -24,2 Q-30,8 -23,14 Q-22,24 -12,21 Q-6,16 -9,10 Q-13,0 -8,-8 H8 Q13,0 9,10 Q6,16 12,21 Q22,24 23,14 Q30,8 24,2 Q27,-8 18,-10 Q20,-25 0,-25Z"),
                    Fill.Solid(color("#fff")),
                ),
                Shape(
                    svg("M-17,-3 q-4,5 1,8 M17,-3 q4,5 -1,8"),
                    null,
                    Stroke(c, 3f, PaintStrokeCap.ROUND, PaintStrokeJoin.MITER),
                ),
            ),
        )

    override val cartes: List<CarteFamille> =
        listOf(
            CarteFamille("L’HÉRITIÈRE", ::heritiere, 0.98f, 246f),
            CarteFamille("LE BUFFET", ::buffet, 0.96f, 262f),
            CarteFamille("LA TEINTURE", ::teinture, 0.96f, 254f),
            // taille None en Python : le dessin remplit déjà la carte, ni fond ni échelle
            CarteFamille("LA FRÉGATE", ::fregate, null, -4f),
            CarteFamille("LE FACE-À-MAIN", ::faceAMain, 0.88f, 284f),
            CarteFamille("LE LUSTRE", ::lustre, 0.86f, 286f),
        )
}
