package solitaire.engine.families

/** Une carte dans une colonne. [known] : encore face cachée, mais un grand-parent l'a devinée. */
data class Placed(val who: Member, val faceUp: Boolean, val known: Boolean = false)

/** La bataille en cours : les cartes du Valet, et ce qu'il prétend avoir posé. Une seule annonce est fausse. */
data class Battle(
    val cards: List<Member>,
    val claims: List<Member>,
    /** Manches dont un grand-parent a vu la carte. */
    val peeked: Set<Int> = emptySet(),
    val skillSpent: Boolean = false,
) {
    val lie: Int get() = cards.indices.first { cards[it] != claims[it] }
}

/** État immuable d'une table. Dans chaque pile, la dernière carte est celle du dessus. */
data class TableState(
    val columns: List<List<Placed>>,
    val stock: List<Member>,
    val waste: List<Member> = emptyList(),
    val homes: Map<Family, List<Member>> = Family.entries.associateWith { emptyList() },
    val hostages: List<Member> = emptyList(),
    /** Cartes que l'on peut encore piocher avant que le Valet ne joue. */
    val patience: Int = FamilyGame.PATIENCE,
    /** Dorment jusqu'au prochain tour du Valet. */
    val asleep: Set<Member> = emptySet(),
    /** Dorment jusqu'à la fin de la table. */
    val exhausted: Set<Member> = emptySet(),
    /** Coups interdits que le joueur a gagné le droit de jouer. */
    val passes: Int = 0,
    /** Un ancêtre a parlé : le Valet passera son prochain tour. */
    val imposed: Boolean = false,
    /** Trop peu de cartes cachées : le Valet ne peut plus mentir, la table est gagnée. */
    val unmasked: Boolean = false,
    val battle: Battle? = null,
    val turns: Int = 0,
    val moves: Int = 0,
    val victories: Int = 0,
) {
    val won: Boolean get() = unmasked
    val lost: Boolean get() = hostages.size >= MAX_HOSTAGES
    val over: Boolean get() = won || lost

    /** Cartes des colonnes que tout le monde voit. */
    val visible: List<Member> get() = columns.flatten().filter { it.faceUp }.map { it.who }

    /** Celles qui peuvent se battre : le dessus de chaque colonne. */
    val fighters: List<Member> get() = columns.mapNotNull { column -> column.lastOrNull()?.takeIf { it.faceUp }?.who }

    /** Là où le Valet se sert : tout ce que le joueur ne voit pas. */
    val hidden: List<Member> get() = columns.flatten().filter { !it.faceUp && !it.known }.map { it.who } + stock + waste.dropLast(1)

    /** Âge attendu à la maison : le plus petit qui manque, car un passe-droit peut avoir laissé un trou. */
    fun expected(family: Family): Int? = (BABY..ELDER).firstOrNull { age -> homes.getValue(family).none { it.age == age } }

    fun awake(who: Member) = who !in asleep && who !in exhausted

    companion object {
        const val MAX_HOSTAGES = 2
        const val LANES = 3
    }
}

sealed interface Spot {
    data class Column(val index: Int) : Spot
    data object Home : Spot
}

sealed interface Action {
    /** Pioche une carte, ce qui use la patience du Valet, ou retourne la défausse. */
    data object Draw : Action
    data class Move(val who: Member, val to: Spot) : Action

    /** Compétence utilisée au solitaire. [to] ne sert qu'à celles qui déplacent la carte. */
    data class Skill(val who: Member, val to: Spot? = null) : Action

    /** Pendant une bataille, un grand-parent regarde la carte de la manche [lane]. */
    data class Peek(val who: Member, val lane: Int) : Action

    /** [skill] : la carte engagée qui utilise sa compétence. */
    data class Fight(val mine: List<Member>, val accuse: Int? = null, val skill: Member? = null) : Action
}

enum class Outcome { Win, Tie, Loss }

/** Le résultat d'une manche. [mine] peut différer de la carte posée quand un proche a pris la place du bébé. */
data class Lane(val mine: Member, val theirs: Member, val claim: Member, val outcome: Outcome)

/** Ce qui vient de se passer, pour l'affichage et les sons. */
sealed interface Happening {
    data class Drawn(val who: Member) : Happening
    data object Recycled : Happening
    data class Moved(val cards: List<Member>, val to: Spot) : Happening
    data class Revealed(val who: Member) : Happening
    data class SkillUsed(val who: Member) : Happening
    data class Raised(val who: Member) : Happening
    data class Guessed(val cards: List<Member>) : Happening
    data class BattleStarted(val battle: Battle) : Happening
    data object ValetSkipped : Happening
    data object ValetIdle : Happening
    data class BattleEnded(val lanes: List<Lane>, val outcome: Outcome, val accused: Boolean?, val hostage: Member?) : Happening
    data class HostageFreed(val who: Member) : Happening
    data object Unmasked : Happening
    data object Lost : Happening
}

class Result(val state: TableState, val happenings: List<Happening>)
