package solitaire.arteditor

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import org.jetbrains.skia.PaintStrokeCap
import org.jetbrains.skia.PaintStrokeJoin
import org.jetbrains.skia.Path
import org.jetbrains.skia.Rect
import solitaire.arteditor.Visages.ACIER
import solitaire.arteditor.Visages.BLANC
import solitaire.arteditor.Visages.BOIS1
import solitaire.arteditor.Visages.BOIS2
import solitaire.arteditor.Visages.GRIS1
import solitaire.arteditor.Visages.GRIS2
import solitaire.arteditor.Visages.LIN
import solitaire.arteditor.Visages.LIN2
import solitaire.arteditor.Visages.NUITE
import solitaire.arteditor.Visages.OR1
import solitaire.arteditor.Visages.OR2
import solitaire.arteditor.Visages.ORANGE
import solitaire.arteditor.Visages.ORANGE2
import solitaire.arteditor.Visages.PEAU
import solitaire.arteditor.Visages.PEAU2
import solitaire.arteditor.Visages.V
import solitaire.arteditor.Visages.V2
import solitaire.arteditor.Visages.besicles
import solitaire.arteditor.Visages.blancsSourcils
import solitaire.arteditor.Visages.boutons
import solitaire.arteditor.Visages.bras
import solitaire.arteditor.Visages.buste
import solitaire.arteditor.Visages.ciel
import solitaire.arteditor.Visages.cils
import solitaire.arteditor.Visages.cou
import solitaire.arteditor.Visages.couronne
import solitaire.arteditor.Visages.joues
import solitaire.arteditor.Visages.miroir
import solitaire.arteditor.Visages.moustache
import solitaire.arteditor.Visages.nez
import solitaire.arteditor.Visages.noeud
import solitaire.arteditor.Visages.oeuf
import solitaire.arteditor.Visages.plume
import solitaire.arteditor.Visages.regard
import solitaire.arteditor.Visages.rides
import solitaire.arteditor.Visages.tete
import solitaire.arteditor.Visages.tresse

// Les Comédiens, un théâtre ambulant : l'âge se lit au rôle que chacun joue. Port de art/comediens.py.
// Le Python concatène des chaînes SVG ; ici chaque rôle renvoie une liste de dessins, du fond vers le devant.
// (Pas d'import à la demande depuis l'object Visages, que Kotlin refuse : d'où ces imports explicites.
// Le g() de visages.py reste préfixé Visages.g pour ne pas se mêler au g() de Dessin.kt.)

object Comediens : Famille {
    override val sombre = true

    override val couleur = color("#4c8a3f")

    /** Un pan du rideau de scène, que le Python répète dans deux groupes. */
    private val PAN =
        listOf(
            P("M-10,80 H34 Q32,240 4,360 H-10Z", color("#8f2f3c"), 5f),
            L("M10,84 Q10,220 -4,330", 4f, color("#5d1f2a")),
        )

    /** RIDEAU : deux pans, le second dans le groupe translate(300,0) scale(-1,1) du Python. */
    val RIDEAU: List<Node> = listOf(Group(PAN), Group(PAN, tx = 300f, sx = -1f))

    /** piece() : la pièce à croix, posée en (x, y) et tournée de [r] degrés. */
    private fun piece(
        x: Float,
        y: Float,
        c: Int,
        r: Float = 0f,
    ): Node =
        Visages.g(
            x,
            y,
            listOf(
                P("M-15,-13 H15 V13 H-15Z", c, 3.5f),
                L("M-19,-7 h8 M-19,5 h8 M11,-7 h8 M11,5 h8 M-6,-17 v8 M6,-17 v8 M-6,9 v8 M6,9 v8", 3f),
            ),
            1f,
            r,
        )

    /** poignet() : la manche bouffante au bout du bras. */
    private fun poignet(
        x: Float,
        y: Float,
        r: Float = 0f,
        c: Int = PEAU,
    ): Node =
        Visages.g(
            x,
            y,
            listOf(
                P("M-18,12 Q-24,-8 -10,-14 H10 Q24,-10 19,6 Q14,18 0,17 Q-14,18 -18,12Z", c, 4.5f),
                L("M-4,-12 V0 M6,-12 V0", 3f),
            ),
            1f,
            r,
        )

    /** E() sans contour : en SVG un stroke-width nul ne trace rien, alors que Skia en ferait un trait hairline. */
    private fun ellipseSansContour(
        x: Float,
        y: Float,
        a: Float,
        b: Float,
        f: Int,
    ): Node = Shape(Path.Oval(Rect.makeXYWH(x - a, y - b, 2 * a, 2 * b)), Fill.Solid(f))

    /**
     * fraise() : la collerette. En Python range(-w, w+1, int(w/3)) : division entière, borne
     * supérieure incluse. Déroulé à la main : w=74 donne -74,-50,-26,-2,22,46,70 et
     * w=58 donne -58,-39,-20,-1,18,37,56 — ce que reproduit -w..w step (w/3).
     */
    private fun fraise(
        y: Int = 70,
        w: Int = 74,
    ): List<Node> {
        val pas = w / 3 // int(w/3) en Python : division entière
        return (-w..w step pas).flatMap { x ->
            ombre(
                "M${x - 13},${y + 14} Q${x - 18},${y - 14} $x,${y - 16} Q${x + 18},${y - 14} ${x + 13},${y + 14} Q$x,${y + 22} ${x - 13},${y + 14}Z",
                LIN,
                LIN2,
                "M${x + 4},${y - 20} V${y + 26} H${x + 30} V${y - 20}Z",
                4.5f,
            )
        }
    }

    /** malle() : née dans la malle aux costumes. */
    private fun malle(): List<Node> {
        var o =
            listOf(
                P("M-112,40 L-100,-84 Q0,-112 100,-84 L112,40Z", color("#8a5434"), 5.5f),
                P("M-94,34 L-84,-70 Q0,-94 84,-70 L94,34Z", color("#8f2f3c"), 4.5f),
                L("M-60,-100 L-66,36 M60,-100 L66,36", 5f, color("#e6a92f")),
            )
        o +=
            miroir { s ->
                listOf(
                    P("M44,-4 Q78,-22 92,2 Q82,0 86,14 Q74,8 72,24 Q58,14 46,16Z", if (s > 0) color("#c65a2b") else color("#964019"), 4.5f),
                    noeud(56f, 4f, color("#e889a8"), 0.8f),
                )
            }
        o +=
            oeuf(54f, 54f, PEAU, PEAU2) +
            joues(Triple(-34f, 16f, 12f), Triple(34f, 16f, 12f)) +
            regard(20f, -2f, 16f, 5f, 1f, PEAU, 0f, 7.5f) +
            listOf(
                L("M-4,14 Q0,20 5,14", 4f),
                P("M-20,22 Q0,32 21,20 Q18,40 0,41 Q-17,40 -20,22Z", color("#5c1a22"), 4.5f),
                P("M-5,28 v8 h10 v-9Z", color("#fff"), 3f),
            )
        o +=
            listOf(
                plume(34f, -44f, color("#c8402f"), color("#8f2620"), 0.95f, 18f),
                P("M-44,-34 Q-44,-82 2,-84 Q46,-82 46,-36Z", V, 5.5f),
                P("M-45,-42 Q0,-56 46,-44 V-32 Q0,-44 -46,-30Z", color("#e6a92f"), 4f),
                P("M-84,-18 Q-58,-44 0,-42 Q62,-44 86,-26 Q66,-20 50,-22 Q0,-34 -48,-18 Q-70,-10 -84,-18Z", V2, 5.5f),
            )
        o +=
            listOf(
                P("M-96,64 Q-104,38 -74,40 Q-60,26 -42,40 Q-22,32 -14,52 L-20,90 H-96Z", ORANGE, 5f),
                P("M96,64 Q104,36 72,40 Q52,28 36,44 Q18,38 10,54 L20,90 H96Z", color("#6a58b8"), 5f),
                P("M-30,58 Q-10,40 8,54 Q24,42 36,62 L30,90 H-30Z", LIN, 4.5f),
            )
        o +=
            ombre("M-118,74 H118 L108,220 H-108Z", color("#a9683f"), color("#7c4a2b"), "M70,60 H130 V230 H50Z", 5.5f) +
            listOf(
                P("M-122,66 H122 V86 H-122Z", color("#8a5434"), 5f),
                L("M-66,88 V216 M66,88 V216", 9f),
                L("M-66,88 V216 M66,88 V216", 3.5f, color("#e6a92f")),
            )
        return o +
            listOf(
                P("M-17,76 H17 V112 Q0,126 -17,112Z", color("#e6a92f"), 4.5f),
                dot(0f, 96f, 5f),
                P("M-58,64 Q-64,46 -48,46 Q-36,44 -34,58 L-36,74 H-54Z", PEAU, 4.5f),
                P("M58,64 Q64,46 48,46 Q36,44 34,58 L36,74 H54Z", PEAU, 4.5f),
            )
    }

    /** dragon() : le dragon réclame son goûter. */
    private fun dragon(): List<Node> {
        val vert = color("#6aa84f")
        val vert2 = color("#478034")
        var o = ombre("M-118,140 Q-138,0 -112,-60 Q-92,-118 -40,-112 Q0,-96 40,-112 Q92,-118 112,-60 Q138,0 118,140Z", vert, vert2, "M60,-130 Q120,0 70,150 H150 V-130Z", 6f)
        o +=
            miroir { s ->
                listOf(
                    P("M52,-104 L72,-152 L90,-88Z", if (s > 0) OR1 else OR2, 5f),
                    C(50f, -84f, 25f, if (s > 0) vert else vert2, 5f),
                    C(50f, -86f, 16f, color("#fff"), 4.5f),
                    dot(54f, -84f, 7f),
                    ellipseSansContour(18f, -50f, 5f, 4f, INK), // E(..., 0) en Python : sans contour
                )
            }
        o +=
            clip(
                "M-92,-22 Q0,-52 92,-22 Q104,60 80,118 H-80 Q-104,60 -92,-22Z",
                F("M-120,-60 H120 V140 H-120Z", color("#5c1a22")),
                Visages.g(
                    0f,
                    44f,
                    buste(ORANGE, ORANGE2, 50f, 54f) +
                        tete(52f, 56f, mi = 0f, px = -6f, n = "petit", b = "trou") +
                        listOf(P("M-54,-10 Q-62,-62 0,-64 Q62,-62 54,-10 Q40,-38 20,-30 Q0,-46 -18,-30 Q-42,-38 -54,-10Z", color("#8a5434"), 5f)),
                ),
            )
        o += P("M-92,-22 Q0,-52 92,-22 Q104,60 80,118 H-80 Q-104,60 -92,-22Z", null, 6f)
        // Les dents : en Python une boucle interpole -30+abs(x)*.07 et -8+abs(x)*.07 avec :.0f,
        // qui arrondit à l'entier le plus proche, à égalité vers le pair. Le f0() du DSL arrondit
        // comme Java (vers le haut), ce qui donnerait -27 et -5 au lieu de -26 et -4 pour x = 50 :
        // la boucle est déroulée à la main, pour x dans (-76, -50, -25, 25, 50, 76).
        val ivoire = color("#fff6e0")
        o +=
            listOf(
                P("M-86,-25 L-76,-3 L-66,-25Z", ivoire, 4f),
                P("M-60,-26 L-50,-4 L-40,-26Z", ivoire, 4f),
                P("M-35,-28 L-25,-6 L-15,-28Z", ivoire, 4f),
                P("M15,-28 L25,-6 L35,-28Z", ivoire, 4f),
                P("M40,-26 L50,-4 L60,-26Z", ivoire, 4f),
                P("M66,-25 L76,-3 L86,-25Z", ivoire, 4f),
            )
        o += ombre("M-120,104 Q0,132 120,104 L112,180 H-112Z", vert, vert2, "M60,90 H130 V190 H50Z", 5.5f)
        o += piece(-70f, 140f, color("#d98a2b"), -10f)
        return o + L("M128,-6 q16,-8 12,-22 M134,14 q20,0 24,-14", 4.5f, color("#fff6e0"))
    }

    /** tomate() : elle les renvoie. */
    private fun tomate(): List<Node> {
        // En Python T, T2 : renommés rouge, rouge2 ici, car T est le helper texte du DSL.
        val rouge = color("#d8432f")
        val rouge2 = color("#9c2a1e")
        var o =
            cou() +
                buste(color("#34609f"), color("#24457a"), 80f) +
                fraise(72, 58) +
                tete(56f, 66f, mi = 0.3f, px = 8f, d = 2f, b = "sourire") +
                listOf(P("M-58,-4 Q-68,-74 -4,-80 Q66,-82 58,-4 Q48,-40 22,-38 Q-2,-28 -20,-42 Q-46,-34 -58,-4Z", color("#c98a3a"), 5f)) +
                boutons()
        o +=
            listOf(
                P("M-70,-46 L-58,-62 L-62,-82 L-42,-74 L-26,-90 L-18,-70 L4,-72 L-6,-54 L2,-36 L-20,-40 L-30,-20 L-40,-38 L-62,-30Z", rouge, 5f),
                dot(-34f, -56f, 9f, color("#f08a6a")), // C(..., 0) en Python : sans contour
                P("M-38,-26 Q-42,-6 -36,4 Q-28,-4 -32,-26Z", rouge, 3.5f),
            )
        o +=
            listOf(-46 to -52, -26 to -66, -20 to -50).map { (x, y) ->
                dot(x.toFloat(), y.toFloat(), 2.2f, color("#ffe2a0")) // C(..., 0) : sans contour
            }
        o += miroir { s -> tresse(62f, 24f, 3, if (s < 0) color("#c98a3a") else color("#9c6a26"), V, 2f, 13f) }
        o += cils()
        o += bras(60f, 122f, 96f, 62f, color("#34609f"))
        val t =
            ombre("M0,-22 Q30,-26 30,2 Q28,26 0,26 Q-28,26 -30,2 Q-30,-26 0,-22Z", rouge, rouge2, "M10,-30 Q24,0 0,30 H40 V-30Z", 5f) +
                listOf(P("M0,-16 L-14,-26 L-3,-25 L2,-36 L6,-25 L17,-24Z", V, 3.5f))
        o += Visages.g(104f, -8f, t)
        o += P("M78,18 Q78,2 92,8 Q106,24 124,6 Q134,8 130,24 Q124,42 108,44 L106,66 H86 L84,42Z", PEAU, 5f)
        return o +
            listOf(
                C(-92f, -84f, 4.5f, rouge, 3f),
                C(-98f, -50f, 4.5f, rouge, 3f),
                C(-10f, -106f, 4.5f, rouge, 3f),
                P("M-120,128 Q-118,100 -94,102 Q-72,102 -72,128Z", rouge, 5f),
            )
    }

    /** ingenue() : seize ans, depuis soixante-dix ans. */
    private fun ingenue(): List<Node> {
        val jaune = color("#f2c94c")
        val jaune2 = color("#c9992a")
        val c = color("#ecc8ab")
        val c2 = color("#c6997a")
        var o =
            cou(c2) +
                buste(color("#e889a8"), color("#b75c7c"), 80f) +
                listOf(P("M-46,72 Q0,106 46,72 L38,60 H-38Z", LIN, 5f))

        fun natte(s: Int): List<Node> =
            (0 until 4).map { i -> C(66f + i * 4f, 20f + i * 24f, 15f - i, if (s < 0) jaune else jaune2, 5f) } +
                listOf(noeud(80f, 110f, color("#c8402f"), 1f))

        o +=
            miroir { s -> natte(s) } +
            // en Python, b vaut "moue" and "sourire", c'est-à-dire "sourire" (le and renvoie son dernier opérande)
            tete(w = 54f, h = 66f, c = c, c2 = c2, o = false, mi = 0.35f, px = 4f, py = -5f, sc = null, n = "gros", b = "sourire", j = 1f) +
            blancsSourcils() +
            rides(c2) +
            listOf(
                L("M-37,-2 l-10,-6 M-36,-7 l-7,-9 M37,-3 l10,-6 M36,-8 l7,-9", 4f),
                dot(34f, 38f, 3f),
            )
        o +=
            listOf(
                P("M0,-74 Q-66,-72 -62,2 Q-50,-30 0,-46 Q50,-30 62,2 Q66,-72 0,-74Z", jaune, 5f),
                L("M0,-72 V-48 M-12,-64 Q-42,-54 -52,-24 M12,-64 Q42,-54 52,-24", 3.5f, jaune2),
                L("M-54,-6 q-12,6 -8,18 M-50,-12 q-14,0 -18,10", 4.5f, BLANC),
            )

        // fl() : une fleur de cinq pétales autour d'un cœur.
        fun fl(
            x: Float,
            y: Float,
            cc: Int,
        ): Node =
            Visages.g(
                x,
                y,
                (0 until 5).map { i ->
                    val a = i * 2.0 * PI / 5.0 // math.tau vaut 2*pi
                    C((8.0 * cos(a)).toFloat(), (8.0 * sin(a)).toFloat(), 6.5f, cc, 3.5f)
                } + listOf(C(0f, 0f, 5f, OR, 3f)),
            )

        o += listOf(fl(-44f, -52f, color("#fff")), fl(-16f, -68f, color("#e889a8")), fl(16f, -68f, color("#fff")), fl(44f, -52f, color("#e889a8")))

        return bras(-58f, 120f, -92f, 96f, color("#b75c7c")) + o +
            listOf(
                Visages.g(
                    -92f,
                    62f,
                    listOf(
                        L("M0,40 V-8", 8f),
                        L("M0,40 V-8", 3.5f, V),
                    ) +
                        (0 until 360 step 45).map { a ->
                            // Le 4e argument de P() en Python est un attribut transform brut :
                            // translate(0,-14) rotate(a) enveloppe le tracé dans un groupe.
                            Group(listOf(P("M0,0 Q-9,-16 0,-28 Q9,-16 0,0Z", color("#fff"), 3.5f)), ty = -14f, rot = a.toFloat())
                        } +
                        listOf(C(0f, -14f, 8f, OR1, 4f)),
                ),
                poignet(-92f, 92f, 0f, c),
                Visages.g(-118f, 40f, listOf(P("M0,0 Q-9,-16 0,-28 Q9,-16 0,0Z", color("#fff"), 3.5f)), 1f, -60f),
            )
    }

    /** roles() : une moitié de princesse, une moitié de roi. */
    private fun roles(): List<Node> {
        var o =
            cou() +
                buste(V, V2, 80f) +
                listOf(P("M-46,76 Q0,112 46,76 L38,66 H-38Z", LIN, 5f)) +
                miroir { s -> listOf(E(57f, 6f, 8f, 12f, if (s > 0) PEAU else PEAU2, 4.5f)) } +
                oeuf(56f, 66f, PEAU, PEAU2) +
                listOf(P("M0,-66 Q-60,-66 -60,-6 Q-50,-38 0,-44 Q50,-38 60,-6 Q60,-66 0,-66Z", color("#7a4326"), 5f))
        o +=
            joues(Triple(-35f, 20f, 14f), c = color("#e0506a"), o = 0.85f) +
            joues(Triple(35f, 20f, 11f)) +
            regard(21f, 0f, 16f, 6f, 0f, PEAU, 0.1f, 7f) +
            listOf(
                L("M-32,-24 Q-22,-36 -10,-28", 5f),
                L("M9,-26 Q24,-40 36,-26", 9f),
                L("M-37,-4 l-9,-5 M-35,-10 l-6,-8", 4f),
            ) +
            nez("moyen")
        o +=
            listOf(
                P("M-23,36 Q0,46 25,33 Q22,55 0,56 Q-20,55 -23,36Z", color("#5c1a22"), 4.5f),
                P("M-19,39 Q0,47 21,36 L19,44 Q0,53 -16,46Z", color("#fff"), 2.5f),
            )
        o +=
            listOf(P("M2,31 Q20,17 38,30 Q48,36 54,24 Q52,46 34,43 Q16,38 2,36Z", color("#3a2a3a"), 3.5f)) +
            listOf(-8 to 30, -15 to 33, -22 to 30, -28 to 35, -14 to 27).map { (x, y) -> dot(x.toFloat(), y.toFloat(), 1.7f, color("#8a5434")) }
        o +=
            listOf(
                P("M-76,-44 Q-40,-62 0,-60 Q40,-62 76,-44 Q62,-30 46,-38 Q0,-50 -46,-38 Q-62,-30 -76,-44Z", color("#3a4f86"), 5f),
                P("M-46,-50 Q-44,-82 0,-84 Q44,-82 46,-50 Q0,-62 -46,-50Z", color("#3a4f86"), 5f),
                L("M-44,-56 Q0,-68 44,-56", 4f, color("#e6a92f")),
            )
        o +=
            listOf(
                P("M-50,-80 Q-54,-108 -36,-112 Q0,-124 36,-112 Q54,-108 50,-80 Q0,-94 -50,-80Z", LIN, 5f),
                L("M-28,-112 l-3,24 M0,-116 V-90 M28,-112 l3,24", 3.5f, LIN2),
                noeud(0f, -86f, color("#e889a8"), 0.9f),
            )
        o +=
            listOf(
                P("M-38,-108 Q-38,-146 0,-148 Q38,-146 38,-108 Q0,-120 -38,-108Z", ACIER, 5f),
                L("M0,-146 V-118 M-24,-124 H-8 M8,-124 H24", 4f),
                plume(8f, -142f, color("#c8402f"), color("#8f2620"), 0.62f, 30f),
            )
        return o + Visages.g(-6f, -146f, couronne(0.58f, -9f))
    }

    /** souffleur() : dans son trou, il souffle aussi la fin. */
    private fun souffleur(): List<Node> {
        var o =
            ombre("M-122,96 Q-126,-108 0,-112 Q126,-108 122,96Z", BOIS1, BOIS2, "M60,-120 Q100,0 90,110 H140 V-120Z", 6f) +
                listOf(
                    L("M0,-110 V-70 M-62,-90 L-44,-52 M62,-90 L44,-52 M-106,-32 L-84,-10 M106,-32 L84,-10", 4f, BOIS2),
                    P("M-98,100 Q-102,-76 0,-80 Q102,-76 98,100Z", NUITE, 5f),
                )
        o +=
            buste(color("#4a5f86"), color("#33456a"), 66f, 62f) +
            listOf(P("M-40,68 Q0,96 40,68 L32,56 H-32Z", LIN, 4.5f))
        o +=
            miroir { s ->
                listOf(
                    E(55f, 8f, 8f, 12f, if (s > 0) PEAU else PEAU2, 4f),
                    P("M44,-34 Q74,-32 70,0 Q66,14 54,6 Q56,-12 42,-20Z", if (s < 0) GRIS1 else GRIS2, 4.5f),
                )
            } +
            oeuf(52f, 60f, PEAU, PEAU2) +
            rides(PEAU2) +
            joues(Triple(-33f, 24f, 11f), Triple(33f, 24f, 11f)) +
            regard(20f, 2f, 15f, -4f, 3f, PEAU, 0.25f, 6.5f)
        o += Visages.g(0f, 2f, besicles(20f, 19.5f))
        o +=
            blancsSourcils(GRIS1, -26f) +
            listOf(L("M-8,-58 q-6,-14 6,-16 M4,-60 q4,-12 14,-10", 4.5f, GRIS1)) +
            nez("gros") +
            moustache(GRIS1, 2f, 32f) +
            listOf(E(4f, 46f, 8f, 7f, color("#5c1a22"), 4.5f))
        o +=
            Visages.g(
                6f,
                4f,
                listOf(
                    P("M30,62 Q22,44 32,32 Q40,20 50,26 Q60,24 60,36 Q68,42 62,52 Q62,68 48,72Z", PEAU, 4.5f),
                    L("M34,38 Q40,44 38,54 M48,30 Q52,40 49,50", 3f),
                ),
            )
        o +=
            listOf(
                P("M-2,112 Q-50,86 -112,100 L-104,156 Q-46,142 0,166 Q46,142 104,156 L112,100 Q50,86 -2,112Z", color("#fff6e0"), 5f),
                L("M0,112 V164", 4.5f),
                L("M-88,112 Q-50,104 -16,120 M-84,126 Q-50,118 -16,134 M88,112 Q50,104 16,120 M84,126 Q50,118 16,134", 3.5f, color("#a8916a")),
            )
        return o +
            listOf(
                P("M-132,148 H132 V230 H-132Z", color("#8a5434"), 5.5f),
                L("M-128,162 H128", 4f, color("#e6a92f")),
            )
    }

    override fun fond(): List<Node> = ciel(color("#6b3348"), color("#ffb0a0"), 150f, 250f, 0.16f) + listOf(nimbe(150f, 240f, 112f)) + RIDEAU

    override fun symbole(c: Int): Node = symbole(c, color("#fff"))

    /**
     * Le symbole de la famille, dessiné dans la couleur [c]. [blanc] est le remplissage du masque :
     * en Python c'est le #fff du SVG, que menu.py remplace par #fff6e0 — d'où ce second paramètre.
     */
    fun symbole(
        c: Int,
        blanc: Int,
    ): Node =
        Group(
            listOf(
                Shape(svg("M-22,-21 Q0,-13 22,-21 Q26,8 14,19 Q0,30 -14,19 Q-26,8 -22,-21Z"), Fill.Solid(blanc)),
                // stroke-linecap rond explicite ; stroke-linejoin absent du SVG, dont le défaut est miter.
                Shape(svg("M-14,-5 Q-9,-12 -4,-5 M4,-5 Q9,-12 14,-5"), null, Stroke(c, 3.8f, PaintStrokeCap.ROUND, PaintStrokeJoin.MITER)),
                Shape(svg("M-12,4 Q0,9 12,4 Q9,18 0,18 Q-9,18 -12,4Z"), Fill.Solid(c)),
            ),
        )

    override val cartes: List<CarteFamille> =
        listOf(
            CarteFamille("LA MALLE", ::malle, 0.98f, 236f),
            CarteFamille("LE DRAGON", ::dragon, 0.92f, 250f),
            CarteFamille("LA TOMATE", ::tomate, 0.98f, 244f),
            CarteFamille("LES RÔLES", ::roles, 0.86f, 286f),
            CarteFamille("LE SOUFFLEUR", ::souffleur, 0.94f, 232f),
            CarteFamille("L’INGÉNUE", ::ingenue, 0.96f, 240f),
        )
}
