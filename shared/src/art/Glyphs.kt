package solitaire.app.art

import solitaire.engine.ACE
import solitaire.engine.JACK
import solitaire.engine.KING
import solitaire.engine.QUEEN
import solitaire.engine.Suit

/** Dessins monochromes : '#' est un pixel allumé. */
object Glyphs {
    /** Lettre affichée pour les rangs qui ne sont pas des nombres. Pour J/Q/K : changer ici et dans [characters]. */
    fun rankLabel(rank: Int): String =
        when (rank) {
            ACE -> "A"
            JACK -> "V"
            QUEEN -> "D"
            KING -> "R"
            else -> rank.toString()
        }

    fun rank(rank: Int): List<String> = if (rank == 10) ten else characters.getValue(rankLabel(rank).first())

    fun small(suit: Suit) =
        when (suit) {
            Suit.Spades -> {
                listOf(
                    ".....#.....",
                    "....###....",
                    "...#####...",
                    "..#######..",
                    ".#########.",
                    "###########",
                    "###########",
                    "###########",
                    ".###.#.###.",
                    "....###....",
                    "...#####...",
                )
            }

            Suit.Hearts -> {
                listOf(
                    ".###...###.",
                    "#####.#####",
                    "###########",
                    "###########",
                    "###########",
                    "###########",
                    ".#########.",
                    "..#######..",
                    "...#####...",
                    "....###....",
                    ".....#.....",
                )
            }

            Suit.Clubs -> {
                listOf(
                    "....###....",
                    "...#####...",
                    "...#####...",
                    "....###....",
                    ".####.####.",
                    "###########",
                    "###########",
                    ".####.####.",
                    ".....#.....",
                    "....###....",
                    "...#####...",
                )
            }

            Suit.Diamonds -> {
                listOf(
                    ".....#.....",
                    "....###....",
                    "...#####...",
                    "..#######..",
                    ".#########.",
                    "###########",
                    ".#########.",
                    "..#######..",
                    "...#####...",
                    "....###....",
                    ".....#.....",
                )
            }
        }

    fun large(suit: Suit) =
        mirrorOdd(
            when (suit) {
                Suit.Spades -> {
                    listOf(
                        "........#",
                        ".......##",
                        "......###",
                        ".....####",
                        "....#####",
                        "...######",
                        "..#######",
                        ".########",
                        "#########",
                        "#########",
                        "#########",
                        "#########",
                        ".######.#",
                        "..####..#",
                        ".......##",
                        "......###",
                        ".....####",
                    )
                }

                Suit.Hearts -> {
                    listOf(
                        "...###...",
                        "..#####..",
                        ".#######.",
                        "#########",
                        "#########",
                        "#########",
                        "#########",
                        "#########",
                        ".########",
                        "..#######",
                        "...######",
                        "....#####",
                        ".....####",
                        "......###",
                        ".......##",
                        "........#",
                    )
                }

                Suit.Clubs -> {
                    listOf(
                        "......###",
                        ".....####",
                        "....#####",
                        "....#####",
                        "....#####",
                        ".....####",
                        "..###.###",
                        ".####.###",
                        "#########",
                        "#########",
                        "#########",
                        ".####..##",
                        "..##...##",
                        ".......##",
                        ".......##",
                        "......###",
                        ".....####",
                    )
                }

                Suit.Diamonds -> {
                    listOf(
                        "........#",
                        ".......##",
                        "......###",
                        ".....####",
                        "....#####",
                        "...######",
                        "..#######",
                        ".########",
                        "#########",
                        ".########",
                        "..#######",
                        "...######",
                        "....#####",
                        ".....####",
                        "......###",
                        ".......##",
                        "........#",
                    )
                }
            },
        )

    val redeal =
        listOf(
            ".....####...#..",
            "...########.##.",
            "..###....#####.",
            ".##.......####.",
            ".##......#####.",
            "##.............",
            "##.............",
            ".............##",
            ".............##",
            ".#####......##.",
            ".####.......##.",
            ".#####....###..",
            ".##.########...",
            "..#...####.....",
        )
    val cross =
        listOf(
            "##.......##",
            "###.....###",
            ".###...###.",
            "..###.###..",
            "...#####...",
            "....###....",
            "...#####...",
            "..###.###..",
            ".###...###.",
            "###.....###",
            "##.......##",
        )

    /**
     * Lettres et chiffres des cartes, et points flottants. Traits épais et formes ouvertes : ils doivent
     * rester reconnaissables avec une vue floue ou fatiguée.
     */
    val characters: Map<Char, List<String>> =
        mapOf(
            '0' to
                listOf(
                    "..#####..",
                    ".#######.",
                    "###...###",
                    "###...###",
                    "###...###",
                    "###...###",
                    "###...###",
                    "###...###",
                    "###...###",
                    "###...###",
                    ".#######.",
                    "..#####..",
                ),
            '1' to
                listOf(
                    "..###..",
                    ".####..",
                    "#####..",
                    "..###..",
                    "..###..",
                    "..###..",
                    "..###..",
                    "..###..",
                    "..###..",
                    "..###..",
                    "#######",
                    "#######",
                ),
            '2' to
                listOf(
                    "..#####..",
                    ".#######.",
                    "###...###",
                    "......###",
                    "......###",
                    ".....###.",
                    "....###..",
                    "...###...",
                    "..###....",
                    ".###.....",
                    "#########",
                    "#########",
                ),
            '3' to
                listOf(
                    "..#####..",
                    ".#######.",
                    "###...###",
                    "......###",
                    "......###",
                    "...#####.",
                    "...#####.",
                    "......###",
                    "......###",
                    "###...###",
                    ".#######.",
                    "..#####..",
                ),
            '4' to
                listOf(
                    ".....###.",
                    "....####.",
                    "...#####.",
                    "..######.",
                    ".###.###.",
                    "###..###.",
                    "###..###.",
                    "#########",
                    "#########",
                    ".....###.",
                    ".....###.",
                    ".....###.",
                ),
            '5' to
                listOf(
                    "#########",
                    "#########",
                    "###......",
                    "###......",
                    "#######..",
                    "########.",
                    "......###",
                    "......###",
                    "......###",
                    "###...###",
                    ".#######.",
                    "..#####..",
                ),
            '6' to
                listOf(
                    "....###..",
                    "...###...",
                    "..###....",
                    ".###.....",
                    "#######..",
                    "########.",
                    "###...###",
                    "###...###",
                    "###...###",
                    "###...###",
                    ".#######.",
                    "..#####..",
                ),
            '7' to
                listOf(
                    "#########",
                    "#########",
                    "......###",
                    ".....###.",
                    ".....###.",
                    "....###..",
                    "....###..",
                    "...###...",
                    "...###...",
                    "...###...",
                    "...###...",
                    "...###...",
                ),
            '8' to
                listOf(
                    "..#####..",
                    ".#######.",
                    "###...###",
                    "###...###",
                    ".#######.",
                    "..#####..",
                    ".#######.",
                    "###...###",
                    "###...###",
                    "###...###",
                    ".#######.",
                    "..#####..",
                ),
            '9' to
                listOf(
                    "..#####..",
                    ".#######.",
                    "###...###",
                    "###...###",
                    "###...###",
                    "###...###",
                    ".########",
                    "..#######",
                    ".....###.",
                    "....###..",
                    "...###...",
                    "..###....",
                ),
            'A' to
                listOf(
                    "...###...",
                    "..#####..",
                    "..#####..",
                    ".###.###.",
                    ".###.###.",
                    "###...###",
                    "###...###",
                    "#########",
                    "#########",
                    "###...###",
                    "###...###",
                    "###...###",
                ),
            'V' to
                listOf(
                    "###...###",
                    "###...###",
                    "###...###",
                    "###...###",
                    "###...###",
                    "###...###",
                    ".###.###.",
                    ".###.###.",
                    ".###.###.",
                    "..#####..",
                    "..#####..",
                    "...###...",
                ),
            'D' to
                listOf(
                    "#######..",
                    "########.",
                    "###...###",
                    "###...###",
                    "###...###",
                    "###...###",
                    "###...###",
                    "###...###",
                    "###...###",
                    "###...###",
                    "########.",
                    "#######..",
                ),
            'R' to
                listOf(
                    "#######..",
                    "########.",
                    "###...###",
                    "###...###",
                    "###...###",
                    "########.",
                    "#######..",
                    "###.###..",
                    "###..###.",
                    "###..###.",
                    "###...###",
                    "###...###",
                ),
            '+' to
                listOf(
                    ".........",
                    ".........",
                    "...###...",
                    "...###...",
                    "...###...",
                    "#########",
                    "#########",
                    "#########",
                    "...###...",
                    "...###...",
                    "...###...",
                    ".........",
                ),
            '-' to
                listOf(
                    ".........",
                    ".........",
                    ".........",
                    ".........",
                    ".........",
                    "#########",
                    "#########",
                    "#########",
                    ".........",
                    ".........",
                    ".........",
                    ".........",
                ),
        )

    private val ten =
        listOf(
            "..###...#####..",
            ".####..#######.",
            "#####.###...###",
            "..###.###...###",
            "..###.###...###",
            "..###.###...###",
            "..###.###...###",
            "..###.###...###",
            "..###.###...###",
            "..###.###...###",
            "..###..#######.",
            "..###...#####..",
        )

    private fun mirrorOdd(half: List<String>) = half.map { it + it.dropLast(1).reversed() }
}

/**
 * Portraits en couleurs, dont seule la moitié gauche est dessinée.
 * O contour, G/g or, S/s peau, H/h cheveux, C/c couleur de la carte, W blanc, E œil, M bouche.
 */
object Portraits {
    fun of(rank: Int): List<String> =
        when (rank) {
            KING -> king
            QUEEN -> queen
            else -> jack
        }.map { it + it.reversed() }

    private val king =
        listOf(
            "....O.....OOO",
            "...OGO...OGGG",
            "...OGGO.OGGCC",
            "...OGGGOGGGCC",
            "...OGGGGGGGGG",
            "...OGCGGCGGGG",
            "...OggggggggG",
            "...OOOOOOOOOO",
            "..OhHSSSSSSSS",
            "..OhHSHHHSSSS",
            "..OhHSSSSSSSS",
            "..OhHSWEESSSS",
            "..OhHSWEESSss",
            "..OhHSSSSSSss",
            "..OhHHSSHHHHH",
            "..OhHHHHHHHHH",
            "...OhHHHHMMMM",
            "...OhHHHHHHHH",
            "....OhHHHHHHH",
            "...OOOhHHHHHH",
            "..OCCCOhHHHHH",
            ".OCCCCCOhHHHH",
            "OCCWWCCCOOhHH",
            "OCCWWWCCCCOOO",
            "OCCCWWWCCCGGG",
            "OCcCCWWWCCGgg",
            "OCcCCCWWWCGgG",
            "OCcCCCCWWWGgg",
            "OOOOOOOOOOOOO",
        )
    private val queen =
        listOf(
            "............O",
            "....O......OG",
            "...OGO..O.OGG",
            "...OGGOOGOGCC",
            "...OGGGGGGGCC",
            "...OggggggggG",
            "..OOOOOOOOOOO",
            ".OhHHHHHHHHHH",
            ".OhHHHHSSSSSS",
            "OhHHHSSSSSSSS",
            "OhHHSSHHHSSSS",
            "OhHHSEEEESSSS",
            "OhHHSSWEESSSS",
            "OhHHSSWEESSss",
            "OhHHSSSSSSSss",
            "OhHHSSSSSSSSS",
            "OhHHHSSSSSMMM",
            "OhHHHHSSSSSMM",
            "OhHHHHHsSSSSS",
            ".OhHHHHOsssss",
            ".OhHHHOCOSSSS",
            ".OhHHOCCCOSSS",
            "..OOOCCCCCOGG",
            ".OCCCCCCCCWOG",
            "OCCcCCCCCWWWG",
            "OCcCCCCCCCWWW",
            "OCcCCCCCCCCWG",
            "OCcCCCCCCCCCG",
            "OOOOOOOOOOOOO",
        )
    private val jack =
        listOf(
            "..OO.........",
            ".OGGO........",
            ".OGgGOOOOOOOO",
            "..OGCCCCCCCCC",
            "..OCCCCCCCCCC",
            ".OCCCCCCCCCCC",
            ".OCcccccccccc",
            ".OGGGGGGGGGGG",
            "..OOOOOOOOOOO",
            "..OhHHHHHHHHH",
            "..OhHHSSHHSSS",
            "..OhHSSSSSSSS",
            "..OhHSHHHSSSS",
            "..OhHSWEESSSS",
            "..OhHSWEESSss",
            "..OhHSSSSSSss",
            "..OhHSSSSSSSS",
            "...OHSSSSMMMM",
            "....OSSSSSSSS",
            "....OOsSSSSSS",
            "......OssssSS",
            "...OOOOOsssss",
            "..OCCCWWOOOOO",
            ".OCCCCCWWWWWW",
            "OCCCCCCCWWWWG",
            "OCcCCGCCCCWWG",
            "OCcCCCCCCCCCC",
            "OCcCCGCCCCCCG",
            "OOOOOOOOOOOOO",
        )
}
