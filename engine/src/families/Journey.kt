package solitaire.engine.families

import kotlin.random.Random
import solitaire.engine.families.Place.BackLeft
import solitaire.engine.families.Place.BackRight
import solitaire.engine.families.Place.FrontLeft
import solitaire.engine.families.Place.FrontRight
import solitaire.engine.families.Place.Middle
import solitaire.engine.families.Place.MiddleLeft
import solitaire.engine.families.Place.MiddleRight
import solitaire.engine.families.Place.Throne
import solitaire.engine.shuffledWith

/** Les réglages d'une table : ils viennent de l'aventure, ou du choix fait dans le menu. */
data class TableRules(
    val skills: Set<Int> = FamilyGame.ALL_SKILLS,
    val patience: Int = FamilyGame.PATIENCE,
    /** Passe-droits déjà en poche en s'asseyant. */
    val passes: Int = 0,
    val rival: Rival = Rival.Valet,
    /** Cartes cachées que la Dame a lues dans notre jeu avant la donne : le carnet. */
    val spied: Int = 0,
    /** Cartes que la Dame prend en main, dont une de moins si elle a son carnet. */
    val hand: Int = FamilyGame.HAND,
    /** Otages que le Valet a déjà en s'asseyant. */
    val captives: Int = 0,
    /** Le Valet se bat avec les plus âgées des cartes cachées. */
    val picky: Boolean = false,
) {
    fun game(seed: Long) =
        FamilyGame(
            seed,
            skills,
            if (rival == Rival.Lady) FamilyGame.LADY_COLUMNS else FamilyGame.COLUMNS,
            patience,
            passes,
            rival,
            hand,
            spied,
            captives,
            picky,
        )
}

/** Les actes de l'aventure, chacun avec son lieu et son adversaire. */
enum class Act(
    val rival: Rival,
) {
    Gardens(Rival.Valet),
    Salons(Rival.Lady),
}

/** Le caprice du boss : une règle de plus à son duel, tirée au hasard et annoncée dès le début de l'acte. */
enum class Caprice(
    val rival: Rival,
) {
    /** Le Valet se bat avec les plus âgées des cartes qu'on ne voit pas. */
    OldGuard(Rival.Valet),

    /** Le Valet a déjà un otage : une seule bataille perdue suffit. */
    Hostage(Rival.Valet),

    /** La Dame a une carte de plus en main. */
    FullHand(Rival.Lady),

    /** La Dame a lu deux de nos cartes cachées. Elle s'en sert déjà à la première table de ses salons. */
    Notebook(Rival.Lady),
}

/** Ce qu'on fait à une étape. */
enum class Stop { Table, Encounter, Supper, Painter, Merchant, Duel }

/** Les estrades, de l'avant-scène au trône. [usual] : ce qu'elles portaient quand la carte ne changeait jamais. */
enum class Place(
    val row: Int,
    val usual: Stop,
) {
    FrontLeft(1, Stop.Table),
    FrontRight(1, Stop.Encounter),
    MiddleLeft(2, Stop.Painter),
    Middle(2, Stop.Table),
    MiddleRight(2, Stop.Supper),
    BackLeft(3, Stop.Merchant),
    BackRight(3, Stop.Encounter),
    Throne(4, Stop.Duel),
    ;

    /** Où mènent les passerelles de cette estrade. */
    val next: List<Place>
        get() =
            when (this) {
                FrontLeft -> listOf(MiddleLeft, Middle)
                FrontRight -> listOf(Middle, MiddleRight)
                MiddleLeft -> listOf(BackLeft)
                Middle -> listOf(BackLeft, BackRight)
                MiddleRight -> listOf(BackRight)
                BackLeft, BackRight -> listOf(Throne)
                Throne -> emptyList()
            }

    companion object {
        val first = listOf(FrontLeft, FrontRight)

        /** Tous les chemins de l'avant-scène au duel. */
        val roads: List<List<Place>> = first.flatMap(::roadsFrom)

        private fun roadsFrom(place: Place): List<List<Place>> = if (place.next.isEmpty()) listOf(listOf(place)) else place.next.flatMap(::roadsFrom).map { listOf(place) + it }
    }
}

/** Ce que porte chaque estrade. Toutes les cartes de [all] tiennent leurs promesses, et chaque acte en tire une. */
object Maps {
    val usual: Map<Place, Stop> = Place.entries.associateWith { it.usual }

    val all: List<Map<Place, Stop>> by lazy {
        val places = Place.entries - Throne

        fun fill(
            from: Int,
            map: Map<Place, Stop>,
        ): List<Map<Place, Stop>> =
            if (from == places.size) {
                listOf(map + (Throne to Stop.Duel)).filter(::fair)
            } else {
                (Stop.entries - Stop.Duel).filter { fits(it, places[from], map) }.flatMap { fill(from + 1, map + (places[from] to it)) }
            }
        fill(0, emptyMap())
    }

    /** Au premier rang, on n'a encore rien à dépenser, ni bougie à rallumer. Et une seule table à souper, un seul peintre. */
    private fun fits(
        stop: Stop,
        place: Place,
        map: Map<Place, Stop>,
    ) = when (stop) {
        Stop.Supper -> place.row > 1 && stop !in map.values
        Stop.Merchant -> place.row > 1
        Stop.Painter -> stop !in map.values
        else -> true
    }

    private fun fair(map: Map<Place, Stop>): Boolean {
        val roads = Place.roads.map { road -> road.map(map::getValue) }

        fun from(first: Place) = Place.roads.filter { it.first() == first }.map { road -> road.map(map::getValue) }
        return map.values.toSet().size == Stop.entries.size &&
            // Un embranchement propose toujours deux choses différentes.
            (listOf(Place.first) + Place.entries.map { it.next }).all { ways -> ways.map(map::getValue).toSet().size == ways.size } &&
            // Où que l'on commence, un chemin mène au marchand. Et un seul, au plus, évite toute table avant le duel.
            Place.first.all { first -> from(first).any { Stop.Merchant in it } } && roads.count { Stop.Table !in it } <= 1 &&
            roads.all { road -> road.count { it == Stop.Merchant } <= 1 && road.count { it == Stop.Encounter } <= 2 && road.count { it == Stop.Table } <= 2 }
    }
}

/** Ce que gagne ou perd le joueur. */
data class Gift(
    val coins: Int = 0,
    val passes: Int = 0,
    val candles: Int = 0,
)

/** Une réponse possible à une rencontre. [bad] : ce qui arrive une fois sur deux, quand elle est risquée. */
class Answer(
    val good: Gift,
    val bad: Gift? = null,
)

enum class Tale(
    val answers: List<Answer>,
    val act: Act = Act.Gardens,
) {
    /** Un souffleur coincé dans la trappe. */
    Trapdoor(listOf(Answer(Gift(passes = 1)), Answer(Gift(coins = 8)))),

    /** Un Chevalier vend son heaume. */
    Helmet(listOf(Answer(Gift(coins = -5, candles = 1)), Answer(Gift(coins = 4)))),

    /** Un jardinier a taillé la perruque de sa tante au lieu du buisson. */
    Topiary(listOf(Answer(Gift(coins = 5)), Answer(Gift(passes = 2), bad = Gift(candles = -1)))),

    /** Une Marionnette a renversé le thé de la Dame : il faut un coupable. */
    Teapot(listOf(Answer(Gift(coins = 6)), Answer(Gift(passes = 1, coins = -3), bad = Gift(coins = -3))), Act.Salons),

    /** Une ingénue de quatre-vingt-six ans cherche son cavalier pour le menuet. */
    Minuet(listOf(Answer(Gift(candles = 1), bad = Gift(coins = -4)), Answer(Gift(coins = 3))), Act.Salons),
}

enum class Ware(
    val price: Int,
    val gift: Gift,
) {
    Pass(6, Gift(passes = 1)),
    Candle(9, Gift(candles = 1)),
}

/** Une aventure en cours. Tout ce qui paraît aléatoire découle de [seed] : recharger la partie ne change rien. */
data class Journey(
    val seed: Long,
    val skills: Set<Int> = FamilyGame.FIRST_SKILLS,
    val path: List<Place> = emptyList(),
    /** L'étape où se trouve le joueur est terminée : il peut repartir. */
    val settled: Boolean = true,
    /** Les vies. */
    val candles: Int = CANDLES,
    val coins: Int = 0,
    val passes: Int = 0,
    /** La trappe s'est déjà ouverte : elle ne sert qu'une fois par aventure. */
    val sprung: Boolean = false,
    val act: Act = Act.Gardens,
    /** La carte est tirée au hasard. Seule une aventure commencée avant garde l'ancienne jusqu'à la fin de l'acte. */
    val drawn: Boolean = true,
) {
    /** Ce que porte chaque estrade, pour tout l'acte. */
    val map: Map<Place, Stop> = if (drawn) Maps.all.let { it[Random(seed * 31 + act.ordinal * 1009 + 17).nextInt(it.size)] } else Maps.usual

    fun stop(place: Place): Stop = map.getValue(place)

    val at: Place? get() = path.lastOrNull()
    private val here: Stop? get() = at?.let(::stop)
    val row: Int get() = at?.row ?: 0
    val rival: Rival get() = act.rival

    /** Le duel du dernier acte est gagné. */
    val won: Boolean get() = settled && at == Throne && act == Act.entries.last()

    /** Le duel d'un acte est gagné, mais il en reste un : le rideau tombe, et l'on change de décor. */
    val intermission: Boolean get() = settled && at == Throne && !won && !lost
    val lost: Boolean get() = candles <= 0
    val over: Boolean get() = won || lost

    /** Le Valet triche : une trappe s'ouvre sous les pieds du joueur et le fait tomber à une table avant l'étape prévue. */
    val trapped: Boolean get() = act == Act.Gardens && !settled && !over && !sprung && here != Stop.Table && row == 2 + (seed and 1).toInt()

    /** L'étape à jouer maintenant, s'il y en a une. */
    val pending: Stop? get() = if (trapped) Stop.Table else here?.takeIf { !settled && !over }
    val choices: List<Place> get() = if (!settled || over || intermission) emptyList() else at?.next ?: Place.first

    /** Passe à l'acte suivant : le joueur repart de l'avant-scène, avec tout ce qu'il porte. */
    fun nextAct(): Journey {
        require(intermission)
        return copy(act = Act.entries[act.ordinal + 1], path = emptyList(), settled = true, drawn = true)
    }

    // --- Le caprice du boss et le bal de la Dame ---

    val caprice: Caprice get() = Caprice.entries.filter { it.rival == rival }[(seed ushr (2 + act.ordinal) and 1).toInt()]

    /** Un soir sur deux, bal masqué : les étapes d'un rang des salons portent un loup, et on ne les découvre qu'en y arrivant. */
    val maskedRow: Int? get() = if (act == Act.Salons && (seed ushr 7 and 1) == 0L) 2 + (seed ushr 5 and 1).toInt() else null

    fun masked(place: Place) = place.row == maskedRow && place !in path

    /** Le carnet sert à la première table des salons, pour qu'on apprenne à s'en méfier, puis au duel. */
    val spied: Boolean get() = caprice == Caprice.Notebook && (pending == Stop.Duel || (pending == Stop.Table && path.dropLast(1).none { stop(it) == Stop.Table }))

    fun go(to: Place): Journey {
        require(to in choices) { "Aucune passerelle vers $to" }
        return copy(path = path + to, settled = false)
    }

    // --- Tables ---

    val table: TableRules get() =
        TableRules(skills, passes = passes, rival = rival, spied = if (spied) SPIED else 0).let {
            if (here != Stop.Duel) {
                it
            } else {
                it.copy(
                    patience = DUEL_PATIENCE,
                    hand = if (rival == Rival.Lady) DUEL_HAND else it.hand,
                    captives = if (caprice == Caprice.Hostage) 1 else 0,
                    picky = caprice == Caprice.OldGuard,
                )
            }
        }

    /** La donne de la table à jouer : la même si l'on recharge la partie, une autre si l'on rejoue après une défaite. */
    val tableSeed: Long get() = Random(seed * 31 + act.ordinal * 1009 + path.size * 8 + candles * 2 + if (sprung) 1 else 0).nextLong()

    /**
     * Une table perdue éteint une bougie, mais l'étape reste à jouer. Un duel gagné en rallume une. Les passe-droits
     * apportés sont dépensés.
     */
    fun endTable(won: Boolean): Journey {
        require(pending == Stop.Table || pending == Stop.Duel)
        // Tombé par la trappe, le joueur remonte et retrouve l'étape prévue, qu'il ait gagné ou perdu.
        val after = if (trapped) copy(sprung = true) else copy(settled = won)
        return if (won) after.receive(Gift(coins = REWARD, candles = if (pending == Stop.Duel) 1 else 0)).copy(passes = 0) else after.copy(candles = candles - 1, passes = 0)
    }

    // --- Les autres étapes ---

    private fun receive(gift: Gift) =
        copy(
            coins = (coins + gift.coins).coerceAtLeast(0),
            passes = passes + gift.passes,
            candles = (candles + gift.candles).coerceAtMost(CANDLES),
        )

    fun settle() = copy(settled = true)

    /** Le souper rallume une bougie ; si elles brûlent déjà toutes, on repart avec l'argenterie. */
    val supper: Gift get() = if (candles < CANDLES) Gift(candles = 1) else Gift(coins = 6)

    fun dine() = also { require(pending == Stop.Supper) }.receive(supper).settle()

    /** Les compétences que le peintre propose de réveiller : deux au plus. */
    val lessons: List<Int> get() =
        (FamilyGame.ALL_SKILLS - skills)
            .sorted()
            .shuffledWith(seed)
            .take(2)
            .sorted()

    fun learn(age: Int): Journey {
        require(pending == Stop.Painter && age in lessons)
        return copy(skills = skills + age).settle()
    }

    /** Quand il n'y a plus rien à apprendre, le peintre se rend utile autrement. */
    fun pose(): Journey {
        require(pending == Stop.Painter && lessons.isEmpty())
        return receive(Gift(passes = 1)).settle()
    }

    fun canBuy(ware: Ware) = pending == Stop.Merchant && coins >= ware.price && (ware != Ware.Candle || candles < CANDLES)

    fun buy(ware: Ware): Journey {
        require(canBuy(ware))
        return receive(ware.gift).copy(coins = coins - ware.price)
    }

    /** L'histoire racontée ici : chaque acte a les siennes, et ne raconte jamais deux fois la même. */
    val tale: Tale get() =
        Tale.entries
            .filter { it.act == act }
            .shuffledWith(seed)
            .let { it[path.dropLast(1).count { place -> stop(place) == Stop.Encounter } % it.size] }

    /** Impossible de payer ce qu'on n'a pas, de rallumer une bougie allumée, ou de jouer sa dernière bougie. */
    fun canAnswer(answer: Answer) =
        pending == Stop.Encounter && coins + answer.good.coins >= 0 &&
            (answer.good.candles == 0 || candles < CANDLES) && candles + (answer.bad?.candles ?: 0) > 0

    /** Ce que donnera cette réponse, chance comprise. */
    fun outcome(answer: Answer): Gift = answer.bad?.takeIf { Random(seed + path.size).nextBoolean() } ?: answer.good

    fun reply(answer: Answer): Journey {
        require(canAnswer(answer))
        return receive(outcome(answer)).settle()
    }

    companion object {
        const val CANDLES = 3
        const val REWARD = 8

        /** Pendant le duel, l'adversaire joue plus souvent. */
        const val DUEL_PATIENCE = 2

        /** À son duel, la Dame prend six cartes, ou cinq et son carnet. */
        const val DUEL_HAND = 6

        /** Les cartes que le carnet de la Dame lui a apprises. */
        const val SPIED = 2
    }
}
