package solitaire.app.collection

import solitaire.app.families.Words
import solitaire.app.settings.Command
import solitaire.app.settings.Keys
import solitaire.engine.families.Family
import solitaire.engine.families.Member

/**
 * Les textes de la collection. Chaque carte a un titre, celui de son portrait (`CARTES`, dans le fichier de sa famille, dans art/, l'écrit aussi sur l'image),
 * et une histoire qui raconte le gag et glisse le verbe de son âge : appelle, se faufile, désobéit, porte, devine, impose.
 */
object CollectionWords {
    const val TITLE = "La collection"

    fun help(keys: Keys) = "${keys.arrows} pour choisir, ${keys.label(Command.Confirm)} pour ouvrir, ${keys.label(Command.NextTab)} pour changer d'onglet, ${keys.label(Command.Back)} pour revenir"

    const val HANDLING = "Glisser : tourner. Maj + glisser : pivoter. Molette : zoomer. Double-clic : remettre droite."
    const val HANDLING_TOUCH = "Glisse pour la tourner, pince pour l'agrandir."
    const val SOLITAIRE = "Au solitaire"
    const val BATTLE = "En bataille"
    const val PREVIOUS = "Précédente"
    const val NEXT = "Suivante"
    const val STRAIGHTEN = "Redresser"

    fun tab(family: Family?) = family?.let(::family) ?: "Toutes"

    fun family(family: Family) =
        when (family) {
            Family.Wig -> "Perruques"
            Family.Knight -> "Chevaliers"
            Family.Actor -> "Comédiens"
            Family.Puppet -> "Marionnettes"
        }

    fun name(who: Member) = "${who.age}. " + Words.name(who).replaceFirstChar(Char::uppercase)

    fun title(who: Member) = cards.getValue(who).first

    fun story(who: Member) = cards.getValue(who).second

    private val cards: Map<Member, Pair<String, String>> =
        listOf(
            Family.Wig to
                listOf(
                    "L'héritière" to "Sa perruque pèse plus lourd qu'elle. Quand elle appelle, on soulève tout pour vérifier qu'elle est dessous.",
                    "Le buffet" to "Il se faufile sous la nappe du banquet. La pièce montée avance toute seule.",
                    "La teinture" to "Perruque blanche obligatoire. Il a désobéi : la sienne est verte, et le portrait de son père ne s'en remet pas.",
                    "La frégate" to "Elle porte un navire de guerre dans les cheveux. Il a déjà coulé deux cousins.",
                    "Le face-à-main" to "Il devine les dettes, les amants et l'heure du souper. Pas le chat qui vit dans sa coiffure.",
                    "Le lustre" to "Sa perruque a pris feu. Elle impose qu'on fasse comme si de rien n'était.",
                ),
            Family.Knight to
                listOf(
                    "Le heaume" to "Né dans le casque de son père. Quand il appelle, ça résonne dans tout le château.",
                    "La trappe" to "Elle s'est faufilée dans l'armure de son père. Elle a même ajouté une porte.",
                    "La mèche" to "Casque obligatoire. Elle a désobéi, et fait percer le sien pour laisser passer sa mèche.",
                    "La monture" to "Son cheval était fatigué, alors il le porte. Le cheval trouve ça tout à fait normal.",
                    "Les mailles" to "Elle devine la taille de chacun d'un coup d'œil. Une maille à l'endroit, une maille en fer.",
                    "Le rocher" to "Il tire sur cette épée depuis soixante ans. Il impose à tout le monde d'attendre son tour.",
                ),
            Family.Actor to
                listOf(
                    "La malle" to "Née dans la malle aux costumes. Elle appelle, et le public croit que c'est dans la pièce.",
                    "Le dragon" to "Il s'est faufilé dans le dragon. Depuis, le dragon réclame un goûter.",
                    "La tomate" to "Interdit de répondre au public. Elle ne répond pas : elle renvoie.",
                    "Les rôles" to "Il porte tous les rôles. Il a rasé la moitié de sa moustache pour jouer aussi la princesse.",
                    "Le souffleur" to "Il devine le trou de mémoire avant l'acteur. Il lui souffle la réplique, et la fin de la pièce.",
                    "L'ingénue" to "Elle joue Juliette depuis soixante-dix ans. Elle impose qu'on lui en donne seize.",
                ),
            Family.Puppet to
                listOf(
                    "La couronne" to "La couronne lui sert de chaise haute. Il appelle, et tout le royaume apporte la purée.",
                    "La boîte" to "Elle s'est faufilée dans la boîte à surprise. Tout le monde a sursauté, surtout la surprise.",
                    "Les ciseaux" to "Interdit de toucher aux ciseaux. Le rideau est maintenant beaucoup plus court.",
                    "Les marmots" to "Elle porte un enfant au bout de chaque bras. Personne ne lui a demandé son avis.",
                    "Les cartes" to "Elle devine toujours ta carte. Elle en a cousu quatre dans sa manche.",
                    "Le bonnet" to "Il dort depuis le premier acte. Il impose qu'on joue tout bas.",
                ),
        ).flatMap { (family, cards) -> cards.mapIndexed { i, card -> Member(family, i + 1) to card } }.toMap()
}
