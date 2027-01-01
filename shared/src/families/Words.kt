package solitaire.app.families

import solitaire.engine.families.BABY
import solitaire.engine.families.CHILD
import solitaire.engine.families.Camp
import solitaire.engine.families.ELDER
import solitaire.engine.families.Family
import solitaire.engine.families.FamilyGame
import solitaire.engine.families.GRANDPARENT
import solitaire.engine.families.Member
import solitaire.engine.families.PARENT
import solitaire.engine.families.TEEN

/** Tous les textes de la table, réunis pour être relus et réécrits facilement. */
object Words {
    fun age(age: Int) =
        when (age) {
            BABY -> "bébé"
            CHILD -> "enfant"
            TEEN -> "ado"
            PARENT -> "parent"
            GRANDPARENT -> "grand-parent"
            else -> "ancêtre"
        }

    /** Un nom de famille, comme aux 7 familles : il garde sa majuscule. */
    fun family(family: Family) =
        when (family) {
            Family.Wig -> "Perruque"
            Family.Knight -> "Chevalier"
            Family.Actor -> "Comédien"
            Family.Puppet -> "Marionnette"
        }

    fun name(who: Member) = "${age(who.age)} ${family(who.family)}"

    /** Où peut aller cette carte, en une phrase. */
    fun placement(who: Member): String {
        val card = "${name(who).replaceFirstChar(Char::uppercase)} (${who.age})"
        if (who.age == ELDER) return "$card : ouvre une colonne vide."
        val frame = if (who.family.camp == Camp.Court) "sombre" else "clair"
        val families = Family.entries.filter { it.camp != who.family.camp }.joinToString(" ou ", transform = ::family)
        return "$card : se pose sur un ${who.age + 1} à cadre $frame, $families."
    }

    /** La même, sans rappeler de quelle carte il s'agit. */
    fun destination(who: Member) = placement(who).substringAfter(" : ").replaceFirstChar(Char::uppercase)

    const val READY = "Prête : touche son éclair."
    const val IDLE = "Elle ne peut pas servir pour l'instant."
    const val ASLEEP = "Elle dort jusqu'au prochain tour de ton adversaire."
    const val EXHAUSTED = "Elle dort jusqu'à la fin de la table."
    const val UNLEARNED = "Pas encore réveillée : cherche le peintre."
    const val UNUSED = "Elle ne sert pas à cette table."

    const val PASS_READY = "Passe-droit : fais glisser une carte où tu veux, même si c'est interdit."
    const val PASS_WON = "Tu gagnes un passe-droit. Active-le quand tu veux t'en servir."
    const val SEALED = "Cachet rouge : carte posée hors règle, par un passe-droit ou une compétence."
    const val STUCK = "La carte du dessus est posée hors règle : ces cartes ne bougent pas ensemble."

    /** Dit sur les écrans tactiles, où l'on ne survole pas. */
    const val HOLD = "Garde le doigt posé sur une carte pour la voir en grand : où elle va, et ce qu'elle sait faire."

    fun skill(age: Int) =
        when (age) {
            BABY -> "Bébé : appelle. L'enfant de sa famille remonte sur le dessus de sa pile."
            CHILD -> "Enfant : se faufile. Il sort même avec une carte posée sur lui."
            TEEN -> "Ado : désobéit. Il se pose sur un parent du même camp."
            PARENT -> "Parent : porte. Il s'installe dans une colonne vide avec sa pile."
            GRANDPARENT -> "Grand-parent : devine. Il révèle deux cartes cachées."
            else -> "Ancêtre : impose. Ton adversaire passera son prochain tour."
        }

    fun fightingSkill(age: Int) =
        when (age) {
            BABY -> "Bébé : appelle. S'il perd, le plus âgé de ses proches visibles prend sa place."
            CHILD -> "Enfant : se faufile. S'il devait perdre, il s'enfuit et la manche est nulle."
            TEEN -> "Ado : désobéit. Dans sa manche, la plus petite carte gagne."
            PARENT -> "Parent : porte. Il ajoute l'âge d'un petit visible de sa famille."
            GRANDPARENT -> "Grand-parent : devine. Choisis la carte du Valet à regarder."
            else -> "Ancêtre : impose. Il gagne sa manche d'office."
        }

    fun rules(game: FamilyGame) =
        listOfNotNull(
            "Pose chaque carte sur l'âge juste au-dessus, en alternant les cadres : un 5 clair sur un 6 sombre.",
            "L'étiquette sous une colonne montre la carte attendue. Une colonne vide attend un 6.",
            "Range chaque famille en haut, du plus jeune (1) au plus vieux (6).",
            "Toutes les ${if (game.patience == 2) "deux" else "trois"} cartes piochées, le Valet te provoque en bataille.",
            "Une bataille gagnée donne un passe-droit : active-le, puis pose une carte où tu veux.",
            "Une bataille perdue lui donne un otage. Au deuxième, la table est perdue.",
            "L'éclair apparaît quand la compétence d'une carte peut servir. Elle s'endort ensuite jusqu'au tour du Valet.",
            "Quand il reste moins de trois cartes cachées, il ne peut plus mentir : tu as gagné.",
            "Son caprice : il a déjà un otage. Gagne une bataille pour le libérer.".takeIf { game.captives > 0 },
            "Son caprice : il se bat avec les plus âgées des cartes que tu ne vois pas.".takeIf { game.picky },
        )

    /** Les caprices du duel, rappelés quand on s'assoit. */
    const val CAPTIVE = "Tu reconnais mon otage ? Il ne m'en faut plus qu'un."
    const val PICKY = "Mes plus vieilles cartes sont de sortie. Parle fort."

    val welcome = listOf("Installe-toi. Je ne triche jamais. Enfin, jamais deux fois de suite.", "Tiens, un pigeon. Euh, un ami !", "Monsieur est servi. Et bientôt plumé.")
    val challenge = listOf("Parole de Valet !", "Juré, craché, presque.", "Je te le jure sur ma dent en or.", "Regarde-moi dans l'œil. Pas celui-là.")
    val defeat = listOf("Quoi ? Recompte !", "Mon perruquier en entendra parler.", "C'était un échauffement.", "Tu as triché. Je le sais, je m'y connais.")
    val victory = listOf("Allez, viens là, toi. Un otage !", "Je l'installe près de la cheminée.", "Ha ! Et je n'ai même pas triché. Beaucoup.")
    val tie = listOf("Égalité. On dira que j'ai gagné.", "Match nul. Comme mon salaire.")
    val caught = listOf("Menteur, moi ? Oui, bon.", "La carte dans ma manche ? Quelle manche ?")
    val skipped = listOf("Oui, l'ancien. Pardon, l'ancien.", "Je me tais, je me tais.")
    val idle = listOf("Pas assez de monde pour se battre. Je boude.", "Je passe mon tour. Par élégance.")
    val freed = listOf("Reprends-le, il ronflait.", "Il mangeait trop, de toute façon.")
    val unmasked = "Plus rien à cacher… Je fais atteler le carrosse."
    val lost = "Deux otages ! Il va falloir agrandir le château."

    fun claims(cards: List<Member>) = "J'ai posé un ${name(cards[0])}, un ${name(cards[1])} et un ${name(cards[2])}."
}

/** Les mots de la Dame et de ses 7 familles. */
object LadyWords {
    /** « le bébé », « l'enfant »… */
    fun the(age: Int) = Words.age(age).let { if (it.first() in "aeéio") "l'$it" else "le $it" }

    /** La phrase rituelle : « Dans la famille Perruque, je voudrais l'enfant. » */
    fun ask(card: Member) = "Dans la famille ${Words.family(card.family)}, je voudrais ${the(card.age)}."

    val welcome =
        listOf(
            "Asseyez-vous. Je ne joue pas pour gagner, je joue pour que vous perdiez.",
            "Encore un admirateur ? Mettez-vous là, on va causer.",
            "Je retiens tout, vous savez. Surtout ce qui ne me regarde pas.",
        )
    val round = listOf("À vous, très cher. Demandez-moi une carte.", "Les 7 familles ! Mon moment préféré de la conversation.", "Une petite question ? Je suis tout ouïe.")
    val given = listOf("Oh. Vous avez de la chance, ou des oreilles.", "La voilà. Prenez-en soin, elle m'est chère.", "Tsss. Qui vous l'a dit ?", "Bien vu. Je vous déteste un peu.")
    val refused = listOf("Pioche ! Dans la vôtre, bien sûr.", "Que nenni ! Je me sers.", "Absolument pas. Pioche !")
    val took = listOf("Merci !", "Je la garde.", "À moi !")
    val missed = listOf("Pas là ? Pioche !", "Tant pis, pioche !")
    val silenced = listOf("L'ancêtre a raison, je me tais. Pour une fois.", "Bon, bon. Je garde mes questions.")

    /** Le carnet : elle a lu deux de nos cartes cachées, et viendra les chercher. */
    const val SPIED = "Deux cartes cachées portent mon œil. Je viendrai les chercher."
    val reached = listOf("Et celle-ci, je la prends sous votre nez.", "Je savais exactement où elle était.", "Mon carnet ne ment jamais.")

    /** Son autre caprice : une carte de plus en main. */
    const val FULL_HAND = "Six cartes en main. J'ai de grandes mains, que voulez-vous."
    const val EMPTIED = "Je n'ai plus rien en main, ni rien à dire. C'est bien la première fois."
    const val LOST = "Huit cartes ! La famille est au complet. Vous pouvez disposer."
    const val PICK = "Dans la famille…, je voudrais… Choisis la carte à lui demander."

    fun rules(game: FamilyGame) =
        listOfNotNull(
            "Pose chaque carte sur l'âge juste au-dessus, en alternant les cadres. Une colonne vide attend un 6.",
            "Range chaque famille en haut, du plus jeune (1) au plus vieux (6).",
            "La Dame cache ${listOf("quatre", "cinq", "six")[game.deal().hand.size - 4]} cartes en main. Toutes les ${if (game.patience == 2) "deux" else "trois"} cartes piochées, on joue aux 7 familles.",
            "Demande-lui une carte d'une famille que tu montres déjà sur la table, ou dans laquelle elle t'en a demandé une. Si elle l'a, elle te la donne et tu redemandes.",
            "Sinon, « Pioche ! » : elle prend le dessus de ta pioche. Puis elle t'en demande une à son tour : elle peut prendre le dessus de tes colonnes et de ta défausse.",
            "Le carnet note tout ce qui s'est dit. Vide sa main pour gagner. Si elle tient huit cartes, tu as perdu.",
            SPIED_RULE.takeIf { game.spied > 0 },
        )

    private const val SPIED_RULE = "Son caprice : elle a lu deux de tes cartes cachées (elles portent son œil) : à chacun de ses tours, elle en prend une, en plus de sa demande. Découvre-les avant elle."
}
