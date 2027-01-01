package solitaire.engine.families

/** Une carte dans une colonne. [known] : encore face cachée, mais un grand-parent l'a devinée. */
data class Placed(
    val who: Member,
    val faceUp: Boolean,
    val known: Boolean = false,
)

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

/** L'adversaire assis en face : le Valet joue à la bataille, la Dame aux 7 familles. */
enum class Rival { Valet, Lady }

/**
 * Une demande des 7 familles, que tout le monde a entendue. [granted] : la carte a changé de main. [drew] : la Dame a
 * ensuite pioché, une carte que personne n'a vue.
 */
data class Question(
    val card: Member,
    val byLady: Boolean,
    val granted: Boolean,
    val drew: Boolean = false,
)

/**
 * Ce qu'on peut savoir de la main de la Dame en écoutant : [held], les cartes qu'elle nous a prises et pas rendues ;
 * [lacking], celles qu'elle n'avait pas, ou qu'elle a demandées, depuis sa dernière pioche ; [betrayed], les familles
 * dans lesquelles elle a demandé, donc qu'elle tenait.
 */
class Notebook(
    val held: Set<Member>,
    val lacking: Set<Member>,
    val betrayed: Set<Family>,
)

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
    /** Les cartes que la Dame a en main, cachées au joueur. */
    val hand: List<Member> = emptyList(),
    /** Aux 7 familles, c'est au joueur de demander une carte à la Dame. */
    val asking: Boolean = false,
    /** Tout ce qui s'est demandé depuis le début de la table. */
    val questions: List<Question> = emptyList(),
    /** La Dame n'a plus rien en main : la table est gagnée. */
    val emptied: Boolean = false,
    /** Le carnet de la Dame : des cartes de nos colonnes qu'elle a lues avant la donne. */
    val spied: Set<Member> = emptySet(),
    val turns: Int = 0,
    val moves: Int = 0,
    val victories: Int = 0,
) {
    val won: Boolean get() = unmasked || emptied
    val lost: Boolean get() = hostages.size >= MAX_HOSTAGES || hand.size >= FULL_HAND
    val over: Boolean get() = won || lost

    /** Cartes des colonnes que tout le monde voit. */
    val visible: List<Member> get() = columns.flatten().filter { it.faceUp }.map { it.who }

    /** Celles qui peuvent se battre : le dessus de chaque colonne. */
    val fighters: List<Member> get() = columns.mapNotNull { column -> column.lastOrNull()?.takeIf { it.faceUp }?.who }

    /** Là où le Valet se sert : tout ce que le joueur ne voit pas. */
    val hidden: List<Member> get() = columns.flatten().filter { !it.faceUp && !it.known }.map { it.who } + stock + waste.dropLast(1)

    /** Ce que le joueur sait déjà où trouver : les cartes visibles, devinées, rangées ou passées par la défausse. */
    val known: Set<Member> get() = (columns.flatten().filter { it.faceUp || it.known }.map { it.who } + waste + homes.values.flatten()).toSet()

    /** Les cartes du carnet encore cachées dans les colonnes : elle sait où elles sont, nous non. */
    val spiedHidden: List<Member> get() = columns.flatten().filter { !it.faceUp && it.who in spied }.map { it.who }

    /** Le dessus des colonnes et de la défausse : ce que la Dame peut prendre. */
    val free: List<Member> get() = fighters + listOfNotNull(waste.lastOrNull())

    val notebook: Notebook get() {
        val held = mutableSetOf<Member>()
        val lacking = mutableSetOf<Member>()
        val betrayed = mutableSetOf<Family>()
        for (q in questions) {
            when {
                q.byLady && q.granted -> held += q.card
                !q.byLady && q.granted -> held -= q.card
                else -> lacking += q.card
            }
            if (q.byLady) betrayed += q.card.family
            // Une pioche peut lui avoir apporté n'importe quelle carte : ce qu'on croyait absent ne l'est plus forcément.
            if (q.drew) lacking.clear()
        }
        return Notebook(held, lacking - held, betrayed)
    }

    /** Âge attendu à la maison : le plus petit qui manque, car un passe-droit peut avoir laissé un trou. */
    fun expected(family: Family): Int? = (BABY..ELDER).firstOrNull { age -> homes.getValue(family).none { it.age == age } }

    fun awake(who: Member) = who !in asleep && who !in exhausted

    companion object {
        const val MAX_HOSTAGES = 2

        /** La Dame gagne quand elle tient autant de cartes. */
        const val FULL_HAND = 8
        const val LANES = 3
    }
}

sealed interface Spot {
    data class Column(
        val index: Int,
    ) : Spot

    data object Home : Spot
}

sealed interface Action {
    /** Pioche une carte, ce qui use la patience du Valet, ou retourne la défausse. */
    data object Draw : Action

    data class Move(
        val who: Member,
        val to: Spot,
    ) : Action

    /** Compétence utilisée au solitaire. [to] ne sert qu'à celles qui déplacent la carte. */
    data class Skill(
        val who: Member,
        val to: Spot? = null,
    ) : Action

    /** Pendant une bataille, un grand-parent regarde la carte de la manche [lane]. */
    data class Peek(
        val who: Member,
        val lane: Int,
    ) : Action

    /** Aux 7 familles : « Dans la famille…, je voudrais… » */
    data class Ask(
        val card: Member,
    ) : Action

    /** [skill] : la carte engagée qui utilise sa compétence. */
    data class Fight(
        val mine: List<Member>,
        val accuse: Int? = null,
        val skill: Member? = null,
    ) : Action
}

enum class Outcome { Win, Tie, Loss }

/** Le résultat d'une manche. [mine] peut différer de la carte posée quand un proche a pris la place du bébé. */
data class Lane(
    val mine: Member,
    val theirs: Member,
    val claim: Member,
    val outcome: Outcome,
)

/** Ce qui vient de se passer, pour l'affichage et les sons. */
sealed interface Happening {
    data class Drawn(
        val who: Member,
    ) : Happening

    data object Recycled : Happening

    data class Moved(
        val cards: List<Member>,
        val to: Spot,
    ) : Happening

    data class Revealed(
        val who: Member,
    ) : Happening

    data class SkillUsed(
        val who: Member,
    ) : Happening

    data class Raised(
        val who: Member,
    ) : Happening

    data class Guessed(
        val cards: List<Member>,
    ) : Happening

    data class BattleStarted(
        val battle: Battle,
    ) : Happening

    data object ValetSkipped : Happening

    data object ValetIdle : Happening

    data class BattleEnded(
        val lanes: List<Lane>,
        val outcome: Outcome,
        val accused: Boolean?,
        val hostage: Member?,
    ) : Happening

    data class HostageFreed(
        val who: Member,
    ) : Happening

    data object Unmasked : Happening

    /** Les 7 familles commencent : le joueur demande le premier. */
    data object RoundStarted : Happening

    /** Le joueur a demandé [card] ; la Dame la donne, ou dit « Pioche ! » et prend [drawn] dans la pioche. */
    data class Answered(
        val card: Member,
        val granted: Boolean,
        val drawn: Member?,
    ) : Happening

    /** La Dame a demandé [card] ; le joueur la donne, ou elle pioche [drawn]. */
    data class LadyAsked(
        val card: Member,
        val granted: Boolean,
        val drawn: Member?,
    ) : Happening

    /** Un ancêtre a parlé : la Dame ne demande rien cette fois. */
    data object LadySilenced : Happening

    /** Avec son carnet, la Dame a tiré [card] de sous nos cartes, sans la demander. */
    data class LadyReached(
        val card: Member,
    ) : Happening

    /** La Dame n'a plus une carte en main. */
    data object Emptied : Happening

    data object Lost : Happening
}

class Result(
    val state: TableState,
    val happenings: List<Happening>,
)
