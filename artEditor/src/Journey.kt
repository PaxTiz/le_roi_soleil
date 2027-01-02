package solitaire.arteditor

// Les personnages de la carte du voyage (journey), port de art/carte/base.py (le G),
// art/carte/scene.py (villageois) et art/carte/personnages.py (la planche des six cases).
// Seuls ces trois morceaux servent à exporter.sh ; le reste de carte/ est pour une autre page.

object Journey {
    private val BLANC = color("#fff6e0")

    /** Une case de la planche, et la ligne où se posent les pieds (personnages.py). */
    const val LARG = 240f
    const val HAUT = 270f
    const val PIED = 250f

    /** G() de base.py : translate, rotate, scale — le contenu est une liste de dessins. */
    fun g(
        x: Float,
        y: Float,
        o: List<Node>,
        s: Float = 1f,
        r: Float = 0f,
    ): Node = Group(o, tx = x, ty = y, rot = r, sx = s, sy = s)

    /** villageois() de scene.py : le joueur, de face, ou vu de dos quand il monte ([pas] : -1..1, le pied levé). */
    fun villageois(
        dos: Boolean = false,
        pas: Float = 0f,
    ): List<Node> {
        val leveG = 12f * maxOf(0f, pas)
        val leveD = 12f * maxOf(0f, -pas)
        var o =
            listOf(
                g(0f, -leveG, listOf(P("M-22,-34 L-24,-6 H-4 L-2,-34Z", color("#8a6a48"), 5f), P("M-30,-8 Q-30,4 -4,2 V-10 H-24Z", color("#c99a5b"), 4.5f))),
                g(0f, -leveD, listOf(P("M22,-34 L24,-6 H4 L2,-34Z", color("#6f5338"), 5f), P("M30,-8 Q30,4 4,2 V-10 H24Z", color("#a87c44"), 4.5f))),
            )
        // le baluchon sur l'épaule
        o +=
            listOf(
                L("M30,-62 L66,-150", 10f),
                L("M30,-62 L66,-150", 5f, color("#c99a5b")),
            ) +
            shaded("M50,-146 Q36,-190 66,-196 Q104,-196 96,-160 Q88,-136 62,-140Z", color("#c8402f"), color("#96291f"), "M74,-200 V-130 H110 V-200Z", 5f) +
            listOf(
                dot(64f, -172f, 5f, BLANC),
                dot(80f, -158f, 5f, BLANC),
                P("M60,-142 L48,-128 L66,-132 L72,-120 L76,-140Z", color("#c8402f"), 4f),
            )
        o +=
            shaded("M-34,-30 Q-40,-88 -22,-98 H22 Q40,-88 34,-30Z", color("#f0e2c4"), color("#cdb98f"), "M10,-100 V-24 H44 V-100Z", 5f) +
            shaded("M-34,-30 Q-40,-88 -22,-98 L-8,-94 L-12,-28Z", color("#5d7a34"), color("#44592a"), "M-14,-100 V-20 H0 V-100Z", 5f) +
            listOf(
                P("M34,-30 Q40,-88 22,-98 L8,-94 L12,-28Z", color("#44592a"), 5f),
                P("M-34,-40 H34 V-28 H-34Z", color("#6b4630"), 4f),
            )
        o +=
            listOf(
                P("M-30,-86 Q-54,-66 -46,-42 L-32,-46 Q-34,-60 -24,-68Z", color("#f0e2c4"), 5f),
                C(-40f, -40f, 9f, color("#f2c6a2"), 4.5f),
                P("M28,-88 Q48,-82 44,-66 L30,-62Z", color("#cdb98f"), 5f),
                C(38f, -66f, 9f, color("#f2c6a2"), 4.5f),
            )
        val peau = color("#f2c6a2")
        val om = color("#d99f78")
        if (dos) {
            // vu de dos, quand il monte
            o +=
                shaded("M-34,-30 Q-40,-88 -22,-98 H22 Q40,-88 34,-30Z", color("#5d7a34"), color("#44592a"), "M10,-100 V-24 H44 V-100Z", 5f) +
                listOf(
                    L("M0,-94 V-32", 3.5f, color("#44592a")),
                    P("M-34,-40 H34 V-28 H-34Z", color("#6b4630"), 4f),
                )
            o +=
                listOf(
                    E(-42f, -138f, 9f, 12f, peau, 5f),
                    E(42f, -138f, 9f, 12f, om, 5f),
                ) +
                shaded("M-42,-150 Q-42,-184 0,-184 Q42,-184 42,-150 Q42,-92 2,-92 Q-40,-92 -42,-150Z", peau, om, "M20,-190 Q30,-120 0,-88 H50 V-190Z", 5.5f)
            o +=
                shaded("M-42,-170 H42 Q46,-128 32,-112 L22,-120 L12,-106 L0,-116 L-12,-106 L-22,-120 L-32,-112 Q-46,-128 -42,-170Z", color("#8a5434"), color("#6b3d22"), "M14,-180 V-100 H50 V-180Z", 5f)
            o +=
                listOf(
                    g(
                        -8f,
                        6f,
                        listOf(
                            L("M30,-62 L66,-150", 10f),
                            L("M30,-62 L66,-150", 5f, color("#c99a5b")),
                        ) +
                            shaded("M50,-146 Q36,-190 66,-196 Q104,-196 96,-160 Q88,-136 62,-140Z", color("#c8402f"), color("#96291f"), "M74,-200 V-130 H110 V-200Z", 5f) +
                            listOf(dot(64f, -172f, 5f, BLANC), dot(80f, -158f, 5f, BLANC)),
                    ),
                )
            return o +
                listOf(P("M-74,-160 Q-40,-184 0,-182 Q42,-184 76,-160 Q40,-146 0,-146 Q-40,-146 -74,-160Z", color("#e2bc62"), 5f)) +
                shaded("M-38,-166 Q-38,-222 0,-224 Q40,-222 40,-166 Q0,-156 -38,-166Z", color("#f0cf7a"), color("#c99a45"), "M10,-230 Q20,-190 16,-150 H50 V-230Z", 5f) +
                listOf(P("M-38,-176 Q0,-166 40,-176 L40,-164 Q0,-154 -38,-164Z", color("#c8402f"), 4f))
        }
        o +=
            listOf(
                E(-42f, -138f, 9f, 12f, peau, 5f),
                E(42f, -138f, 9f, 12f, om, 5f),
            ) +
            shaded("M-42,-150 Q-42,-184 0,-184 Q42,-184 42,-150 Q42,-92 2,-92 Q-40,-92 -42,-150Z", peau, om, "M20,-190 Q30,-120 0,-88 H50 V-190Z", 5.5f)
        o +=
            listOf(
                E(-15f, -144f, 13f, 15f, color("#fff"), 4.5f),
                E(17f, -144f, 14f, 17f, color("#fff"), 4.5f),
                dot(-11f, -142f, 5f),
                dot(20f, -143f, 5f),
                L("M-30,-166 Q-18,-172 -6,-164 M8,-168 Q20,-176 32,-166", 5f),
                P("M2,-138 Q-10,-122 0,-118 Q10,-116 12,-124", peau, 4.5f),
                P("M-20,-112 Q4,-104 26,-116 Q22,-96 4,-96 Q-14,-96 -20,-112Z", color("#5c1a22"), 4.5f),
                F("M-13,-110 Q4,-104 20,-112 L18,-106 Q4,-100 -10,-105Z", color("#fff")),
            )
        // le chapeau de paille
        return o +
            listOf(P("M-74,-160 Q-40,-184 0,-182 Q42,-184 76,-160 Q40,-172 0,-171 Q-40,-172 -74,-160Z", color("#e2bc62"), 5f)) +
            shaded("M-38,-176 Q-38,-222 0,-224 Q40,-222 40,-176 Q0,-184 -38,-176Z", color("#f0cf7a"), color("#c99a45"), "M10,-230 Q20,-190 16,-170 H50 V-230Z", 5f) +
            listOf(P("M-39,-184 Q0,-194 41,-184 L40,-175 Q0,-184 -38,-175Z", color("#c8402f"), 4f))
    }

    /** Les six cases de personnages.py : le villageois de face, puis cinq pas vu de dos. */
    val cases: List<List<Node>> =
        listOf(villageois()) + listOf(-1f, -0.5f, 0f, 0.5f, 1f).map { villageois(true, it) }

    /** La planche entière, comme le carte.html de personnages.py : six cases de 240 x 270. */
    fun pagePersonnages(): Node =
        Group(
            cases.mapIndexed { i, c ->
                g(LARG * (i + 0.5f), PIED, c)
            },
        )
}
