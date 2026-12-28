package solitaire.app.families

import solitaire.engine.families.BABY
import solitaire.engine.families.CHILD
import solitaire.engine.families.Family
import solitaire.engine.families.GRANDPARENT
import solitaire.engine.families.Member
import solitaire.engine.families.PARENT
import solitaire.engine.families.TEEN

/** Tous les textes de la table, réunis pour être relus et réécrits facilement. */
object Words {
    fun age(age: Int) = when (age) {
        BABY -> "bébé"
        CHILD -> "enfant"
        TEEN -> "ado"
        PARENT -> "parent"
        GRANDPARENT -> "grand-parent"
        else -> "ancêtre"
    }

    private fun family(family: Family) = when (family) {
        Family.Pirate -> "pirate"
        Family.Dino -> "dinosaure"
        Family.Ghost -> "fantôme"
        Family.Robot -> "robot"
    }

    fun name(who: Member) = "${age(who.age)} ${family(who.family)}"

    fun skill(age: Int) = when (age) {
        BABY -> "Bébé : appelle. L'enfant de sa famille remonte sur le dessus de sa pile."
        CHILD -> "Enfant : se faufile. Il sort même avec une carte posée sur lui."
        TEEN -> "Ado : désobéit. Il se pose sur un parent du même camp."
        PARENT -> "Parent : porte. Il s'installe dans une colonne vide avec sa pile."
        GRANDPARENT -> "Grand-parent : devine. Il révèle deux cartes cachées."
        else -> "Ancêtre : impose. Le Valet passera son prochain tour."
    }

    fun fightingSkill(age: Int) = when (age) {
        BABY -> "Bébé : appelle. S'il perd, le plus âgé de ses proches visibles prend sa place."
        CHILD -> "Enfant : se faufile. S'il devait perdre, il s'enfuit et la manche est nulle."
        TEEN -> "Ado : désobéit. Dans sa manche, la plus petite carte gagne."
        PARENT -> "Parent : porte. Il ajoute l'âge d'un petit visible de sa famille."
        GRANDPARENT -> "Grand-parent : devine. Choisis la carte du Valet à regarder."
        else -> "Ancêtre : impose. Il gagne sa manche d'office."
    }

    val rules = listOf(
        "Pose les cartes du plus vieux au plus jeune, en alternant cadre clair et cadre sombre.",
        "Range chaque famille en haut, du plus jeune (1) au plus vieux (6).",
        "Toutes les trois cartes piochées, le Valet te provoque en bataille.",
        "Une bataille gagnée donne un passe-droit : un coup interdit devient permis.",
        "Une bataille perdue lui donne un otage. Au deuxième, la table est perdue.",
        "L'éclair sur une carte est sa compétence. Elle s'endort ensuite jusqu'au tour du Valet.",
        "Quand il reste moins de trois cartes cachées, il ne peut plus mentir : tu as gagné.",
    )

    val welcome = listOf("Installe-toi. Je ne triche jamais. Enfin, jamais deux fois de suite.", "Tiens, un pigeon. Euh, un ami !", "Prêt à perdre ? Moi non plus.")
    val challenge = listOf("Parole de Valet !", "Juré, craché, presque.", "Je te le jure sur ma dent en or.", "Regarde-moi dans l'œil. Pas celui-là.")
    val defeat = listOf("Quoi ? Recompte !", "Mon tailleur va m'entendre.", "C'était un échauffement.", "Tu as triché. Je le sais, je m'y connais.")
    val victory = listOf("Allez, viens là, toi. Un otage !", "Je l'installe près du radiateur.", "Ha ! Et je n'ai même pas triché. Beaucoup.")
    val tie = listOf("Égalité. On dira que j'ai gagné.", "Match nul. Comme mon coiffeur.")
    val caught = listOf("Menteur, moi ? Oui, bon.", "Ma manche a glissé.")
    val skipped = listOf("Oui, l'ancien. Pardon, l'ancien.", "Je me tais, je me tais.")
    val idle = listOf("Pas assez de monde pour se battre. Je boude.", "Je passe mon tour. Par élégance.")
    val freed = listOf("Reprends-le, il ronflait.", "Il mangeait trop, de toute façon.")
    val unmasked = "Plus rien à cacher... Je vais chercher ma voiture."
    val lost = "Deux otages ! Je vais devoir agrandir."

    fun claims(cards: List<Member>) = "J'ai posé un ${name(cards[0])}, un ${name(cards[1])} et un ${name(cards[2])}."
}
