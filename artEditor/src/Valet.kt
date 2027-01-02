package solitaire.arteditor

import org.jetbrains.skia.PaintStrokeCap
import org.jetbrains.skia.PaintStrokeJoin

// Le Valet, domestique de grande maison, en trois humeurs. Port de art/valet.py.
// Origine au milieu du visage. Chaque calque est une liste de dessins, du fond vers le devant.

private val BLEU = color("#34508f")
private val BLEU2 = color("#243a6d")
private val GILET = color("#a83a30")
private val GILET2 = color("#7d2822")
private val OR1 = color("#e6a92f")
private val OR2 = color("#b97d1c")
private val LIN = color("#f6eedb")
private val LIN2 = color("#cfc2a6")
private val CRIN = color("#6b3f26")
private val CRIN2 = color("#472818")

/** La petite carte à jouer que le Valet tient, tournée de [r] degrés. */
private fun carte(
    x: Float,
    y: Float,
    r: Float,
): Node =
    g(
        P("M-19,-54 h38 v72 h-38Z", color("#8f2f3c"), 5f),
        *Array(8) { i -> g(F("M-4,-8 L0,-17 L4,-8Z", OR1), ty = -24f, rot = (i * 45).toFloat()) },
        C(0f, -24f, 9f, OR1, 3f),
        tx = x,
        ty = y,
        rot = r,
    )

private fun livree(): List<Node> =
    buildList {
        add(P("M-44,96 H58 L74,130 L80,310 H-66 L-60,130Z", GILET, 6f))
        add(F("M40,130 H74 L80,310 H44Z", GILET2))
        for (y in listOf(226f, 258f, 290f)) add(C(7f, y, 7f, OR1, 4f))
        addAll(shaded("M-190,310 Q-186,168 -98,132 L-34,106 Q-58,200 -46,310Z", BLEU, BLEU2, "M-34,100 Q-74,200 -62,310 H-40Z", 6f))
        addAll(shaded("M200,310 Q194,168 110,132 L48,106 Q72,200 60,310Z", BLEU, BLEU2, "M210,100 V320 H112 Q142,220 104,110Z", 6f))
        // un seul galon
        add(L("M-52,128 Q-72,216 -60,310", 9f))
        add(L("M-52,128 Q-72,216 -60,310", 4f, OR1))
        add(L("M66,128 Q86,216 74,310", 9f))
        add(L("M66,128 Q86,216 74,310", 4f, OR2))
    }

/** Un linge noué simplement, le bout en dentelle. */
private fun cravate(): List<Node> =
    listOf(
        P("M-10,118 Q-26,160 -28,196 Q-20,206 -11,197 Q-2,208 7,198 Q16,208 25,197 Q34,206 42,196 Q40,160 24,118Z", LIN, 5.5f),
        L("M-6,146 L-11,182 M8,146 V184 M21,146 L27,182", 3f, LIN2),
        P("M-32,70 H48 V108 Q8,132 -32,108Z", LIN, 5.5f),
        P("M-14,104 Q8,96 30,104 L26,130 Q8,136 -10,130Z", LIN, 5f),
    )

/** La main gantée qui tient le plateau, et la carte qui dépasse de la manche. */
private fun mainGantee(): List<Node> =
    buildList {
        add(P("M-206,312 Q-204,276 -178,262 L-122,262 Q-112,286 -120,312Z", BLEU, 6f))
        add(carte(-120f, 276f, 38f))
        add(P("M-198,254 L-120,254 L-112,282 L-206,282Z", GILET, 5.5f))
        add(L("M-202,275 L-116,275", 3.5f, OR1))
        add(P("M-190,256 Q-206,236 -190,226 H-128 Q-112,236 -128,256Z", LIN, 5.5f))
        add(L("M-172,232 V246 M-156,232 V247 M-140,232 V246", 3.5f))
    }

/** (rotation, x) des trois cartes qui dépassent de la manche. */
private val CARTES = listOf(-20f to -186f, -3f to -160f, 15f to -134f)

private fun plateau(): List<Node> =
    listOf(
        E(-160f, 214f, 68f, 11f, color("#dfe3ea"), 5.5f),
        L("M-206,212 Q-160,220 -124,211", 3.5f, color("#9aa2b2")),
    )

private fun peau(humeur: String): Pair<Int, Int> = if (humeur == "furieux") color("#ef9a78") to color("#cf6f52") else color("#f2c6a2") to color("#d99f78")

/** Les calques de la marionnette, dans l'ordre d'insertion de valet.py (il compte pour l'export). */
fun calques(humeur: String): LinkedHashMap<String, List<Node>> {
    val (pe, om) = peau(humeur)
    val bas = if (humeur == "hilare") "62,50 Q42,100 8,102 Q-28,100 -50,50" else "58,42 Q38,86 8,88 Q-24,86 -46,44"
    val c = linkedMapOf<String, List<Node>>()
    c["corps"] = listOf(F("M-54,50 H70 V124 H-54Z", INK)) + livree()
    c["cheveux"] = shaded(
        "M8,-158 Q-72,-164 -88,-104 Q-106,-66 -94,-34 Q-118,-8 -102,28 Q-126,56 -106,88 Q-88,116 -58,104 Q-40,98 -42,80 H58 Q56,98 74,104 Q104,116 122,88 Q142,56 118,28 Q134,-8 110,-34 Q122,-66 104,-104 Q88,-164 8,-158Z",
        CRIN,
        CRIN2,
        "M60,-170 V120 H140 V-170Z",
        6f,
    ) +
        listOf(
            L("M-82,-26 Q-100,0 -84,30 M-86,40 Q-106,64 -90,84 Q-76,92 -70,78 Q-70,68 -80,70 M98,-26 Q116,0 100,30 M102,40 Q122,64 106,84 Q92,92 86,78 Q86,68 96,70", 4f),
        )
    c["cravate"] = cravate()
    // deux mèches de part et d'autre d'une raie
    c["visage"] = shaded(
        "M-62,-70 Q-66,-126 6,-130 Q78,-126 76,-66 Q78,0 $bas Q-62,6 -62,-70Z",
        pe,
        om,
        "M90,-134 V105 H-10 Q46,60 48,-10 Q50,-80 20,-134Z",
        6f,
    ) +
        listOf(
            P("M8,-150 Q-50,-158 -74,-112 Q-86,-72 -67,-32 Q-60,-88 8,-108Z", CRIN, 6f),
            P("M8,-150 Q66,-158 90,-112 Q100,-72 81,-32 Q74,-88 8,-108Z", CRIN2, 6f),
            L("M-8,-134 Q-48,-132 -65,-86 M24,-134 Q62,-132 79,-86", 3.5f),
        )
    c["nez"] =
        listOf(
            P("M6,-26 Q-18,8 -9,15 Q4,23 19,12", pe, 5.5f),
            L("M8,27 Q-14,18 -34,30 Q-52,36 -52,14", 6.5f),
            L("M8,27 Q30,17 50,28 Q68,32 66,10", 6.5f),
        )
    when (humeur) {
        "malin" -> {
            c["yeux"] = listOf(E(-22f, -34f, 21f, 23f, color("#fff"), 5.5f), E(38f, -38f, 24f, 28f, color("#fff"), 5.5f))
            c["pupilles"] = listOf(dot(-12f, -33f, 7.5f), dot(51f, -37f, 8f))
            c["fermes"] = listOf(L("M-43,-32 Q-22,-22 -1,-32", 7f), L("M14,-36 Q38,-24 62,-36", 7f))
            c["paupieres"] =
                listOf(
                    P("M-46,-36 Q-34,-60 -4,-50 L-3,-38 Q-26,-44 -42,-28Z", pe, 5f),
                    L("M-50,-52 Q-26,-62 0,-50", 7f),
                    L("M14,-78 Q38,-94 64,-72", 7f),
                )
            c["bouche"] =
                listOf(
                    P("M-32,42 Q12,52 52,32 Q48,70 12,70 Q-22,68 -32,42Z", color("#fff"), 5.5f),
                    L("M-14,47 V64 M2,48 V69 M18,46 V69 M34,41 V63", 3.5f),
                    P("M18,46 L34,41 V64 L18,69Z", OR1, 3.5f),
                )
            c["parle"] =
                listOf(
                    P("M-32,42 Q12,52 52,32 Q52,84 12,86 Q-26,84 -32,42Z", color("#5c1a22"), 5.5f),
                    P("M-30,43 Q12,53 50,34 L48,50 Q12,62 -28,55Z", color("#fff"), 3.5f),
                    P("M18,47 L34,42 V55 L18,59Z", OR1, 3f),
                    F("M-10,78 Q12,64 34,76 Q12,88 -10,78Z", color("#d4574f")),
                )
        }

        "furieux" -> {
            c["yeux"] = listOf(E(-22f, -34f, 22f, 22f, color("#fff"), 5.5f), E(36f, -34f, 23f, 24f, color("#fff"), 5.5f))
            c["pupilles"] = listOf(dot(-14f, -30f, 5.5f), dot(27f, -30f, 5.5f))
            c["fermes"] = listOf(L("M-44,-30 Q-22,-26 0,-30", 7f), L("M13,-30 Q36,-26 59,-30", 7f))
            c["paupieres"] =
                listOf(
                    L("M-50,-66 L-2,-44", 10f),
                    L("M66,-68 L16,-44", 10f),
                    L("M2,-62 V-52 M12,-62 V-52", 4f),
                )
            c["bouche"] =
                listOf(
                    P("M-36,66 Q-28,36 10,38 Q50,36 56,64 Q12,54 -36,66Z", color("#fff"), 5.5f),
                    L("M-18,43 V59 M-2,39 V57 M14,39 V56 M32,40 V58", 3.5f),
                    P("M14,39 L32,40 V58 L14,56Z", OR1, 3.5f),
                )
            c["parle"] =
                listOf(
                    P("M-38,70 Q-32,28 10,30 Q54,28 58,68 Q12,82 -38,70Z", color("#5c1a22"), 5.5f),
                    P("M-30,40 Q10,30 50,40 L48,52 Q10,44 -28,52Z", color("#fff"), 3.5f),
                    P("M14,35 L30,36 V48 L14,46Z", OR1, 3f),
                )
            c["extras"] =
                listOf(
                    Triple(-128f, -26f, 11f),
                    Triple(-147f, -41f, 15f),
                    Triple(144f, -26f, 11f),
                    Triple(164f, -41f, 15f),
                ).map { (x, y, r) -> C(x, y, r, color("#d8d0dc"), 4.5f) }
        }

        else -> {
            c["yeux"] = listOf(L("M-46,-30 Q-24,-56 0,-32", 8f), L("M16,-34 Q40,-62 66,-36", 8f))
            c["paupieres"] = listOf(L("M-48,-62 Q-26,-78 -2,-66", 7f), L("M14,-70 Q40,-88 66,-68", 7f))
            c["bouche"] =
                listOf(
                    P("M-38,36 Q10,48 58,30 Q58,88 10,90 Q-34,86 -38,36Z", color("#5c1a22"), 5.5f),
                    P("M-34,38 Q10,49 55,32 L52,48 Q10,62 -32,52Z", color("#fff"), 3.5f),
                    P("M20,44 L35,40 V54 L20,57Z", OR1, 3.5f),
                    F("M-14,80 Q10,56 38,76 Q12,92 -14,80Z", color("#d4574f")),
                )
            c["parle"] =
                listOf(
                    P("M-38,36 Q10,48 58,30 Q60,100 10,102 Q-36,98 -38,36Z", color("#5c1a22"), 5.5f),
                    P("M-34,38 Q10,49 55,32 L52,48 Q10,62 -32,52Z", color("#fff"), 3.5f),
                    P("M20,44 L35,40 V54 L20,57Z", OR1, 3.5f),
                    F("M-14,90 Q10,64 38,86 Q12,104 -14,90Z", color("#d4574f")),
                )
            c["extras"] =
                listOf(
                    P("M-58,-22 q-14,12 -8,24 q14,2 8,-24Z", color("#8fd0ea"), 4f),
                    P("M74,-24 q14,12 8,24 q-14,2 -8,-24Z", color("#8fd0ea"), 4f),
                )
        }
    }
    return c
}

/** Communs aux trois humeurs : ils ne changent pas avec elle. */
val COMMUNS = listOf("corps", "cheveux", "cravate", "main", "carte-0", "carte-1", "carte-2", "plateau", "eclat")

fun commun(nom: String): List<Node> =
    when {
        nom.startsWith("carte-") -> {
            val (r, x) = CARTES[nom.last().digitToInt()]
            listOf(g(carte(x, 196f, r), tx = 22f))
        }

        nom == "main" -> {
            listOf(g(*mainGantee().toTypedArray(), tx = 22f))
        }

        nom == "plateau" -> {
            listOf(g(*plateau().toTypedArray(), tx = 22f))
        }

        nom == "eclat" -> {
            listOf(
                g(
                    Shape(
                        svg("M0,-16 L4,-4 L16,0 L4,4 L0,16 L-4,4 L-16,0 L-4,-4Z"),
                        Fill.Solid(color("#fff8d0")),
                        Stroke(INK, 3f, PaintStrokeCap.BUTT, PaintStrokeJoin.ROUND),
                    ),
                    tx = 30f,
                    ty = 48f,
                ),
            )
        }

        else -> {
            calques("malin")[nom]!!
        }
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

/** L'ordre de superposition de l'image entière, comme le ORDRE de valet.py. */
val ORDRE =
    listOf(
        "corps",
        "cheveux",
        "cravate",
        "visage",
        "yeux",
        "pupilles",
        "fermes",
        "paupieres",
        "nez",
        "bouche",
        "parle",
        "extras",
        "eclat",
        "main",
        "carte-0",
        "carte-1",
        "carte-2",
        "plateau",
    )

/**
 * Les calques dessinés au repos, dans l'ordre du jeu (shared/src/families/Puppet.kt) : ORDRE sans
 * les yeux fermés, la bouche qui parle ni l'éclat, et sans ceux que l'humeur n'a pas. Noms du DSL,
 * sans préfixe d'humeur.
 */
fun ordreRepos(humeur: String): List<String> {
    val c = calques(humeur)
    return ORDRE.filter { it !in listOf("fermes", "parle", "eclat") && (it in COMMUNS || it in c) }
}

/** L'image entière au repos, pour le menu : les calques dans l'ordre, sans les yeux fermés, la bouche qui parle ni l'éclat. */
fun valet(humeur: String): List<Node> {
    val c = calques(humeur)
    return ordreRepos(humeur).flatMap { n -> if (n in COMMUNS) commun(n) else c.getValue(n) }
}
