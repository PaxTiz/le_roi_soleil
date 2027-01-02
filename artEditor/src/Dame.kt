package solitaire.arteditor

import kotlin.math.abs
import org.jetbrains.skia.Path
import org.jetbrains.skia.Rect

// La Dame, joueuse de salon, en trois humeurs. Port de art/dame.py.
// Même origine que le Valet : le milieu du visage. Une coiffure à la Fontange (la dentelle
// dressée sur la tête), cinq cartes serrées contre elle, l'éventail fermé.
// Marionnette à calques, comme le Valet : chaque calque est une liste de dessins, du fond vers le devant.

object Dame {
    private val ROBE = color("#7a3a6e")
    private val ROBE2 = color("#5a2852")
    private val ROSE = color("#e889a8")
    private val ROSE2 = color("#c4637f")
    private val OR1 = color("#e6a92f")
    private val OR2 = color("#b97d1c") // inutilisée, comme dans dame.py
    private val DENTELLE = color("#fbf6ec")
    private val DENTELLE2 = color("#d9cdb8")
    private val CRIN = color("#a8492b")
    private val CRIN2 = color("#7c321d")
    private val LEVRES = color("#c8384a")
    private val PEAU = color("#f8dccb")

    /** peau(humeur) : la chair et son ombre, plus sanguines quand elle est furieuse. */
    private fun peau(humeur: String): Pair<Int, Int> = if (humeur == "furieux") color("#f9d2c4") to color("#e5ab98") else color("#f8dccb") to color("#e2b49d")

    /** Le dos d'une carte du jeu, le bas au point d'origine. */
    private fun dosCarte(): List<Node> =
        listOf(P("M-20,-80 h40 v80 h-40Z", color("#8f2f3c"), 5f)) +
            (0 until 360 step 45).map { a -> g(F("M-4,-8 L0,-17 L4,-8Z", OR1), ty = -40f, rot = a.toFloat()) } +
            listOf(C(0f, -40f, 9f, OR1, 3f))

    /** Les volants de dentelle au bout de la manche. */
    private fun engageantes(
        x: Int,
        y: Int,
    ): List<Node> =
        listOf(
            P("M${x - 36},${y + 10} Q${x - 50},${y - 6} ${x - 32},${y - 12} Q${x - 38},${y - 28} ${x - 18},${y - 26} Q${x - 12},${y - 40} ${x + 4},${y - 30} Q${x + 18},${y - 40} ${x + 26},${y - 24} Q${x + 44},${y - 24} ${x + 36},${y - 8} Q${x + 50},${y + 2} ${x + 36},${y + 10}Z", DENTELLE, 5f),
            L("M${x - 26},${y - 8} Q$x,${y - 2} ${x + 26},${y - 8}", 3f, DENTELLE2),
        )

    /** Une main de dessin : le dos de la main, le bout des doigts en festons sur les cartes. */
    private fun mainGauche(): List<Node> =
        buildList {
            add(P("M-206,320 Q-204,290 -186,276 L-130,276 Q-118,298 -124,320Z", ROBE, 6f))
            add(P("M-172,264 Q-170,242 -166,226 L-146,226 Q-146,246 -142,264Z", PEAU, 5f))
            addAll(engageantes(-158, 268))
            add(P("M-172,236 Q-182,204 -162,192 L-114,190 Q-98,194 -106,204 Q-96,212 -106,218 Q-98,228 -110,232 Q-108,242 -122,240 L-144,242 Q-160,244 -172,236Z", PEAU, 5.5f))
            add(L("M-106,204 L-128,206 M-106,218 L-128,219 M-110,232 L-130,231", 3.5f))
        }

    /** Fermé, tenu dans la main ; le gland rose qui pend. */
    private fun eventail(): List<Node> =
        buildList {
            add(P("M204,320 Q202,292 186,280 L136,280 Q126,300 130,320Z", ROBE, 6f))
            add(P("M160,270 Q162,250 160,240 L182,236 Q184,254 190,270Z", PEAU, 5f))
            addAll(engageantes(172, 276))
            add(P("M148,266 L90,122 Q104,106 124,116 L168,258Z", DENTELLE, 5.5f))
            add(P("M90,122 Q104,106 124,116 L114,142 Q104,136 98,142Z", ROSE, 4.5f))
            add(L("M152,258 L100,134 M160,256 L112,130", 3f, DENTELLE2))
            add(L("M148,266 L92,124", 5f))
            add(P("M194,212 Q202,240 186,250 L150,252 Q136,250 142,240 Q132,232 142,226 Q134,216 146,212 Q142,202 156,202 L178,200 Q190,202 194,212Z", PEAU, 5.5f))
            add(L("M142,226 L162,226 M142,240 L162,239 M146,212 L164,213", 3.5f))
            add(L("M164,268 Q176,288 170,302", 3.5f))
            add(P("M164,298 Q170,292 176,298 L180,320 H160Z", ROSE, 4f))
        }

    /** E() avec un contour de largeur 0 : en SVG le trait n'est pas peint, d'où une ellipse pleine. */
    private fun ellipsePleine(
        x: Float,
        y: Float,
        a: Float,
        b: Float,
        f: Int,
    ): Node = Shape(Path.Oval(Rect.makeXYWH(x - a, y - b, 2 * a, 2 * b)), Fill.Solid(f), null)

    /** Les calques de la marionnette, du fond vers le devant, dans l'ordre d'insertion de dame.py (il compte pour l'export). */
    fun calques(humeur: String): LinkedHashMap<String, List<Node>> {
        val (pe, om) = peau(humeur)
        val c = linkedMapOf<String, List<Node>>()

        // la robe à épaules basses, le corsage piqué d'une échelle de rubans, le collier de perles
        var corps = listOf(P("M-28,56 Q-30,108 -78,128 Q-126,140 -136,164 H152 Q142,140 94,128 Q46,108 44,56Z", pe, 5.5f))
        corps += shaded("M-198,320 Q-206,196 -146,160 Q8,190 162,160 Q222,196 214,320Z", ROBE, ROBE2, "M110,150 Q170,220 150,330 H230 V150Z", 6f)
        corps += listOf(P("M-150,162 Q-140,176 -128,166 Q-118,182 -104,170 Q-92,186 -78,174 Q-64,188 -50,177 Q-36,190 -22,180 Q-8,192 8,182 Q24,192 38,180 Q52,190 66,177 Q80,188 94,174 Q108,186 120,170 Q134,182 144,166 Q156,176 166,162", DENTELLE, 4.5f))
        corps += listOf(P("M-40,186 Q8,196 56,186 L22,322 H-6Z", ROSE, 5.5f), F("M30,190 L56,186 L22,322 H12Z", ROSE2))
        for ((y, w) in listOf(210 to 26, 250 to 21, 288 to 16)) {
            corps +=
                listOf(
                    P("M8,$y L${8 - w},${y - 11} V${y + 11}Z", ROSE2, 4f),
                    P("M8,$y L${8 + w},${y - 11} V${y + 11}Z", ROSE2, 4f),
                    C(8f, y.toFloat(), 5f, ROSE, 3.5f),
                )
        }
        corps +=
            listOf(-38 to 112, -28 to 121, -17 to 128, -5 to 133, 8 to 135, 21 to 133, 33 to 128, 44 to 121, 54 to 112)
                .map { (x, y) -> C(x.toFloat(), y.toFloat(), 4.6f, color("#fff"), 2.5f) }
        corps += listOf(C(8f, 148f, 6.5f, color("#fff"), 3f))
        c["corps"] = corps

        // les boucles qui tombent sur les épaules, derrière la tête
        val boucles =
            listOf(
                Triple(-80f, 20f, 20f),
                Triple(-88f, 52f, 19f),
                Triple(-82f, 84f, 17f),
                Triple(96f, 20f, 20f),
                Triple(104f, 52f, 19f),
                Triple(98f, 84f, 17f),
            ).map { (x, y, r) -> C(x, y, r, CRIN, 5f) }
        c["cheveux"] =
            shaded("M8,-150 Q-72,-152 -84,-94 Q-94,-46 -78,0 L94,0 Q110,-46 100,-94 Q88,-152 8,-150Z", CRIN, CRIN2, "M60,-160 V10 H130 V-160Z", 6f) +
            boucles +
            listOf(L("M-80,34 Q-70,22 -86,12 M-88,66 Q-76,54 -92,44 M96,34 Q86,22 102,12 M104,66 Q92,54 108,44", 3.5f))

        // la Fontange : des étages de dentelle dressés sur la tête, un nœud rose à la base
        val feston: (Float, Float, Float, Float, Int) -> String = { x0, x1, y, h, n ->
            val nf = n.toFloat()
            (0 until n).joinToString("") { i ->
                val fi = i.toFloat()
                " Q${f0(x0 + (x1 - x0) * (fi + 0.5f) / nf)},${f0(y - h - abs(fi + 0.5f - nf / 2f) * -1.2f)} ${f0(x0 + (x1 - x0) * (fi + 1f) / nf)},${f0(y + abs(fi + 1f - nf / 2f) * 2.2f)}"
            }
        }
        val haut = "M-92,-222" + feston(-92f, 108f, -222f, 18f, 9) + " L60,-130 H-44Z"
        var fontange = shaded(haut, DENTELLE, DENTELLE2, "M50,-250 L120,-220 L60,-120 H30Z", 5.5f)
        fontange += listOf(L("M-36,-136 L-78,-214 M-16,-134 L-40,-226 M8,-134 V-232 M32,-134 L56,-226 M52,-136 L94,-214", 3f, DENTELLE2))
        fontange += listOf(P("M-62,-178" + feston(-62f, 78f, -178f, 14f, 7) + " L58,-150 Q8,-162 -42,-150Z", DENTELLE, 4.5f))
        fontange += listOf(L("M-44,-150 Q8,-164 60,-150", 4f))
        fontange +=
            listOf(
                P("M8,-140 L-30,-156 Q-36,-140 -30,-124Z", ROSE, 4.5f),
                P("M8,-140 L46,-156 Q52,-140 46,-124Z", ROSE, 4.5f),
                C(8f, -140f, 8f, ROSE2, 4f),
            )
        c["coiffe"] = fontange

        // le visage, un ovale plus fin que celui du Valet, les joues roses, et les frisettes du front
        var visage =
            shaded("M-58,-62 Q-62,-120 8,-122 Q76,-120 72,-60 Q74,8 44,58 Q26,86 8,88 Q-10,86 -28,58 Q-60,8 -58,-62Z", pe, om, "M90,-130 V100 H0 Q40,70 46,-10 Q48,-80 20,-130Z", 6f)
        visage +=
            if (humeur != "furieux") {
                listOf(ellipsePleine(-30f, 10f, 15f, 9f, color("#f08a96")), ellipsePleine(50f, 8f, 14f, 9f, color("#f08a96")))
            } else {
                listOf(ellipsePleine(-30f, 10f, 18f, 11f, color("#ee6f80")), ellipsePleine(50f, 8f, 17f, 11f, color("#ee6f80")))
            }
        visage += listOf(P("M8,-142 Q-62,-142 -70,-84 Q-74,-60 -62,-44 Q-58,-92 -22,-102 Q-4,-96 8,-110 Q20,-96 38,-102 Q72,-92 78,-44 Q90,-60 86,-84 Q78,-142 8,-142Z", CRIN, 6f))
        visage +=
            listOf(
                L("M-30,-104 q-6,10 4,14 q10,-2 4,-12 M46,-104 q6,10 -4,14 q-10,-2 -4,-12", 3.5f),
                L("M-6,-130 Q-40,-128 -56,-90 M22,-130 Q56,-128 70,-90", 3.5f),
            )
        c["visage"] = visage
        c["nez"] = listOf(L("M12,-24 Q2,0 6,8 Q12,14 22,8", 5f), dot(42f, 34f, 3.6f)) // et la mouche, au coin de la bouche

        when (humeur) {
            "malin" -> {
                // elle sait : un œil plissé, l'autre sourcil très haut, le regard en coin
                c["yeux"] = listOf(E(-22f, -30f, 17f, 15f, color("#fff"), 5f), E(38f, -32f, 19f, 20f, color("#fff"), 5f))
                c["pupilles"] = listOf(dot(-12f, -28f, 6.5f), dot(49f, -31f, 7f))
                c["fermes"] = listOf(L("M-40,-28 Q-22,-20 -4,-28", 6f), L("M18,-30 Q38,-20 58,-30", 6f))
                c["paupieres"] =
                    listOf(
                        P("M-42,-30 Q-30,-50 -2,-42 L-3,-32 Q-24,-36 -40,-24Z", pe, 4.5f),
                        L("M-42,-31 Q-24,-40 -2,-34", 5.5f),
                        L("M-44,-50 Q-24,-56 -2,-48", 5.5f),
                        L("M18,-72 Q40,-90 64,-66", 5.5f),
                    )
                c["cils"] =
                    listOf(
                        L("M-41,-30 L-52,-38", 5f),
                        L("M18,-40 Q38,-58 60,-40 L70,-48", 6.5f),
                        L("M24,-48 l-4,-8 M36,-52 l0,-9 M48,-50 l4,-8", 3.5f),
                    )
                c["bouche"] =
                    listOf(
                        P("M-16,48 Q-6,38 6,44 Q14,38 32,42 Q28,60 8,62 Q-8,62 -16,48Z", LEVRES, 4.5f),
                        L("M-14,48 Q8,52 30,43", 3.5f),
                        L("M32,42 Q38,38 40,32", 3.5f),
                        F("M2,54 Q10,52 16,55", color("#e86a78")),
                    )
                c["parle"] =
                    listOf(
                        P("M-16,46 Q8,38 32,44 Q28,72 8,72 Q-10,72 -16,46Z", color("#5c1a22"), 4.5f),
                        P("M-14,46 Q8,40 30,45 L28,52 Q8,48 -12,53Z", color("#fff"), 3f),
                        L("M-16,46 Q8,38 32,44", 4.5f, LEVRES),
                    )
            }

            "furieux" -> {
                // outrée : elle nous fusille du regard, les sourcils fins plongés, les dents serrées entre ses lèvres rouges
                c["yeux"] = listOf(E(-22f, -30f, 18f, 18f, color("#fff"), 5f), E(38f, -30f, 19f, 19f, color("#fff"), 5f))
                c["pupilles"] = listOf(dot(-16f, -27f, 5.5f), dot(32f, -27f, 5.5f))
                c["fermes"] = listOf(L("M-40,-28 Q-22,-22 -4,-28", 6f), L("M18,-28 Q38,-22 58,-28", 6f))
                c["paupieres"] =
                    listOf(
                        P("M-42,-34 Q-30,-50 -2,-38 L-2,-32 Q-24,-40 -42,-29Z", pe, 4.5f),
                        P("M18,-38 Q46,-50 58,-34 L58,-29 Q40,-40 18,-32Z", pe, 4.5f),
                        L("M-50,-62 Q-28,-60 -4,-44", 6.5f),
                        L("M66,-64 Q44,-62 20,-44", 6.5f),
                    )
                c["cils"] =
                    listOf(
                        L("M-42,-32 Q-22,-42 -2,-36 M18,-36 Q38,-42 58,-32", 5.5f),
                        L("M-42,-32 L-54,-40 M58,-32 L70,-40", 5f),
                        L("M-30,-40 l-3,-7 M44,-40 l3,-7", 3f),
                    )
                c["bouche"] =
                    listOf(
                        P("M-14,50 Q8,40 30,50 Q8,62 -14,50Z", color("#fff"), 4.5f),
                        L("M-6,46 V56 M4,44 V58 M14,44 V58 M23,46 V56", 3f),
                        L("M-16,49 Q-4,38 8,42 Q20,38 32,49", 5.5f, LEVRES),
                        L("M-14,53 Q8,66 30,53", 5.5f, LEVRES),
                    )
                c["parle"] =
                    listOf(
                        P("M-14,46 Q8,36 30,46 Q30,74 8,76 Q-14,74 -14,46Z", color("#5c1a22"), 4.5f),
                        P("M-10,47 Q8,40 26,47 L24,54 Q8,50 -8,54Z", color("#fff"), 3f),
                        L("M-14,46 Q-2,36 8,40 Q18,36 30,46", 5.5f, LEVRES),
                    )
                c["extras"] =
                    listOf(L("M62,-104 q6,6 0,12 M70,-110 q6,6 12,0 M70,-90 q6,-6 12,0 M88,-104 q-6,6 0,12", 4.5f, color("#d0303c"))) +
                    listOf(Triple(-118f, -30f, 10f), Triple(-136f, -46f, 14f), Triple(134f, -30f, 10f), Triple(152f, -46f, 14f))
                        .map { (x, y, r) -> C(x, y, r, color("#d8d0dc"), 4.5f) }
            }

            else -> {
                // elle rit aux éclats, les yeux fermés en croissants
                c["yeux"] = listOf(L("M-42,-26 Q-22,-50 -2,-28", 7f), L("M18,-28 Q38,-54 60,-30", 7f))
                c["paupieres"] = listOf(L("M-44,-56 Q-24,-70 -2,-60", 5.5f), L("M18,-64 Q40,-80 62,-62", 5.5f))
                c["cils"] =
                    listOf(
                        L("M-42,-26 L-52,-30 M60,-30 L70,-34", 5f),
                        L("M-34,-38 l-5,-6 M-22,-42 l0,-8 M-10,-38 l4,-6 M26,-42 l-4,-7 M38,-46 l0,-8 M50,-42 l4,-7", 3f),
                    )
                c["bouche"] =
                    listOf(
                        P("M-24,40 Q8,50 40,38 Q38,80 8,82 Q-22,80 -24,40Z", color("#5c1a22"), 4.5f),
                        P("M-21,41 Q8,51 37,39 L35,50 Q8,58 -19,51Z", color("#fff"), 3f),
                        F("M-10,74 Q8,60 26,72 Q8,84 -10,74Z", color("#d4574f")),
                        L("M-24,40 Q8,50 40,38", 5f, LEVRES),
                    )
                c["parle"] =
                    listOf(
                        P("M-24,40 Q8,50 40,38 Q40,92 8,94 Q-24,92 -24,40Z", color("#5c1a22"), 4.5f),
                        P("M-21,41 Q8,51 37,39 L35,50 Q8,58 -19,51Z", color("#fff"), 3f),
                        F("M-10,84 Q8,68 26,82 Q8,96 -10,84Z", color("#d4574f")),
                        L("M-24,40 Q8,50 40,38", 5f, LEVRES),
                    )
                c["extras"] =
                    listOf(
                        P("M-54,-18 q-14,12 -8,24 q14,2 8,-24Z", color("#8fd0ea"), 4f),
                        P("M70,-20 q14,12 8,24 q-14,2 -8,-24Z", color("#8fd0ea"), 4f),
                    )
            }
        }
        return c
    }

    /** Communs aux trois humeurs. */
    val COMMUNS = listOf("corps", "cheveux", "coiffe", "carte-0", "carte-1", "carte-2", "carte-3", "carte-4", "main", "eventail")

    /** L'angle de chaque carte de l'éventail, dans l'ordre carte-0 à carte-4. */
    val EVENTAIL_CARTES = listOf(-36, -18, 0, 18, 36)

    fun commun(nom: String): List<Node> =
        when {
            nom.startsWith("carte-") -> {
                val a = EVENTAIL_CARTES[nom.last().digitToInt()]
                listOf(g(g(*dosCarte().toTypedArray(), ty = -6f), tx = -128f, ty = 214f, rot = a.toFloat()))
            }

            nom == "main" -> {
                mainGauche()
            }

            nom == "eventail" -> {
                eventail()
            }

            else -> {
                calques("malin")[nom]!!
            }
        }

    /** L'ordre de jointure des calques pour l'image au repos (ORDRE de dame.py). */
    val ORDRE =
        listOf("cheveux", "corps", "visage", "coiffe", "yeux", "pupilles", "fermes", "paupieres", "cils", "nez", "bouche", "parle", "extras", "carte-0", "carte-1", "carte-2", "carte-3", "carte-4", "main", "eventail")

    /**
     * Les calques dessinés au repos, dans l'ordre du jeu (shared/src/families/Lady.kt) : ORDRE sans
     * les yeux fermés ni la bouche qui parle, et sans ceux que l'humeur n'a pas. Noms du DSL, sans
     * préfixe d'humeur.
     */
    fun ordreRepos(humeur: String): List<String> {
        val c = calques(humeur)
        return ORDRE.filter { n -> n != "fermes" && n != "parle" && (n in COMMUNS || n in c) }
    }

    /** L'image entière, au repos : la jointure sur ORDRE de dame.py. */
    fun dame(humeur: String): List<Node> {
        val c = calques(humeur)
        return ordreRepos(humeur).flatMap { n -> if (n in COMMUNS) commun(n) else c.getValue(n) }
    }

    /**
     * La liste des calques à exporter, dans le même ordre que art/images.py :
     * les communs d'abord, puis pour chaque humeur ceux qui changent.
     */
    fun listeCalques(): List<Pair<String, List<Node>>> =
        buildList {
            for (n in COMMUNS) add(n to commun(n))
            for (h in listOf("malin", "furieux", "hilare")) {
                for ((n, calque) in calques(h)) {
                    if (n !in COMMUNS) add("$h-$n" to calque)
                }
            }
        }
}
