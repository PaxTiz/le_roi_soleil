package solitaire.engine.families

import solitaire.engine.families.Place.BackLeft
import solitaire.engine.families.Place.BackRight
import solitaire.engine.families.Place.FrontLeft
import solitaire.engine.families.Place.FrontRight
import solitaire.engine.families.Place.Middle
import solitaire.engine.families.Place.MiddleLeft
import solitaire.engine.families.Place.MiddleRight
import solitaire.engine.families.Place.Throne
import solitaire.engine.shuffledWith
import kotlin.random.Random

/** Les réglages d'une table : ils viennent de l'aventure, ou du choix fait dans le menu. */
data class TableRules(
    val skills: Set<Int> = FamilyGame.ALL_SKILLS,
    val patience: Int = FamilyGame.PATIENCE,
    /** Passe-droits déjà en poche en s'asseyant. */
    val passes: Int = 0,
    val rival: Rival = Rival.Valet,
) {
    fun game(seed: Long) = FamilyGame(seed, skills, if (rival == Rival.Lady) FamilyGame.LADY_COLUMNS else FamilyGame.COLUMNS, patience, passes, rival)
}

/** Ce qu'on fait à une étape. */
enum class Stop { Table, Encounter, Supper, Painter, Merchant, Duel }

/** Les estrades du premier acte, de l'avant-scène au trône. */
enum class Place(val row: Int, val stop: Stop) {
    FrontLeft(1, Stop.Table), FrontRight(1, Stop.Encounter),
    MiddleLeft(2, Stop.Painter), Middle(2, Stop.Table), MiddleRight(2, Stop.Supper),
    BackLeft(3, Stop.Merchant), BackRight(3, Stop.Encounter),
    Throne(4, Stop.Duel);

    /** Où mènent les passerelles de cette estrade. */
    val next: List<Place>
        get() = when (this) {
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
    }
}

/** Ce que gagne ou perd le joueur. */
data class Gift(val coins: Int = 0, val passes: Int = 0, val candles: Int = 0)

/** Une réponse possible à une rencontre. [bad] : ce qui arrive une fois sur deux, quand elle est risquée. */
class Answer(val good: Gift, val bad: Gift? = null)

enum class Tale(val answers: List<Answer>) {
    /** Un fantôme coincé dans la trappe. */
    Trapdoor(listOf(Answer(Gift(passes = 1)), Answer(Gift(coins = 8)))),

    /** Un pirate vend sa jambe de bois. */
    WoodenLeg(listOf(Answer(Gift(coins = -5, candles = 1)), Answer(Gift(coins = 4)))),

    /** Un dinosaure a taillé sa tante au lieu du buisson. */
    Topiary(listOf(Answer(Gift(coins = 5)), Answer(Gift(passes = 2), bad = Gift(candles = -1)))),
}

enum class Ware(val price: Int, val gift: Gift) { Pass(6, Gift(passes = 1)), Candle(9, Gift(candles = 1)) }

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
) {
    val at: Place? get() = path.lastOrNull()
    val row: Int get() = at?.row ?: 0
    val won: Boolean get() = settled && at == Throne
    val lost: Boolean get() = candles <= 0
    val over: Boolean get() = won || lost

    /** Le Valet triche : une trappe s'ouvre sous les pieds du joueur et le fait tomber à une table avant l'étape prévue. */
    val trapped: Boolean get() = !settled && !over && !sprung && at?.stop != Stop.Table && row == 2 + (seed and 1).toInt()

    /** L'étape à jouer maintenant, s'il y en a une. */
    val pending: Stop? get() = if (trapped) Stop.Table else at?.stop?.takeIf { !settled && !over }
    val choices: List<Place> get() = if (!settled || over) emptyList() else at?.next ?: Place.first

    fun go(to: Place): Journey {
        require(to in choices) { "Aucune passerelle vers $to" }
        return copy(path = path + to, settled = false)
    }

    // --- Tables ---

    val table: TableRules get() = TableRules(skills, if (at?.stop == Stop.Duel) DUEL_PATIENCE else FamilyGame.PATIENCE, passes)

    /** La donne de la table à jouer : la même si l'on recharge la partie, une autre si l'on rejoue après une défaite. */
    val tableSeed: Long get() = Random(seed * 31 + path.size * 8 + candles * 2 + if (sprung) 1 else 0).nextLong()

    /** Une table perdue éteint une bougie, mais l'étape reste à jouer. Les passe-droits apportés sont dépensés. */
    fun endTable(won: Boolean): Journey {
        require(pending == Stop.Table || pending == Stop.Duel)
        // Tombé par la trappe, le joueur remonte et retrouve l'étape prévue, qu'il ait gagné ou perdu.
        val after = if (trapped) copy(sprung = true) else copy(settled = won)
        return if (won) after.copy(coins = coins + REWARD, passes = 0) else after.copy(candles = candles - 1, passes = 0)
    }

    // --- Les autres étapes ---

    private fun receive(gift: Gift) = copy(
        coins = (coins + gift.coins).coerceAtLeast(0),
        passes = passes + gift.passes,
        candles = (candles + gift.candles).coerceAtMost(CANDLES),
    )

    fun settle() = copy(settled = true)

    /** Le souper rallume une bougie ; si elles brûlent déjà toutes, on repart avec l'argenterie. */
    val supper: Gift get() = if (candles < CANDLES) Gift(candles = 1) else Gift(coins = 6)
    fun dine() = also { require(pending == Stop.Supper) }.receive(supper).settle()

    /** Les compétences que le peintre propose de réveiller : deux au plus. */
    val lessons: List<Int> get() = (FamilyGame.ALL_SKILLS - skills).sorted().shuffledWith(seed).take(2).sorted()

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

    /** L'histoire racontée ici : jamais deux fois la même dans une aventure. */
    val tale: Tale get() = Tale.entries.shuffledWith(seed).let { it[path.dropLast(1).count { place -> place.stop == Stop.Encounter } % it.size] }

    /** Impossible de payer ce qu'on n'a pas, de rallumer une bougie allumée, ou de jouer sa dernière bougie. */
    fun canAnswer(answer: Answer) = pending == Stop.Encounter && coins + answer.good.coins >= 0 &&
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

        /** Pendant le duel, le Valet joue plus souvent. */
        const val DUEL_PATIENCE = 2
    }
}
