package solitaire.app.collection

import solitaire.app.families.Words
import solitaire.app.settings.Command
import solitaire.app.settings.Keys
import solitaire.engine.families.Family
import solitaire.engine.families.Member

/**
 * Les textes de la collection. Chaque carte a un titre, celui de son portrait (art/images.py l'écrit aussi sur l'image),
 * et une histoire qui raconte le gag et glisse le verbe de son âge : appelle, se faufile, désobéit, porte, devine, impose.
 */
object CollectionWords {
    const val TITLE = "La collection"
    fun help(keys: Keys) =
        "${keys.arrows} pour choisir, ${keys.label(Command.Confirm)} pour ouvrir, ${keys.label(Command.NextTab)} pour changer d'onglet, ${keys.label(Command.Back)} pour revenir"
    const val HANDLING = "Glisser : tourner. Maj + glisser : pivoter. Molette : zoomer. Double-clic : remettre droite."
    const val HANDLING_TOUCH = "Glisse pour la tourner, pince pour l'agrandir."
    const val SOLITAIRE = "Au solitaire"
    const val BATTLE = "En bataille"
    const val PREVIOUS = "Précédente"
    const val NEXT = "Suivante"
    const val STRAIGHTEN = "Redresser"

    fun tab(family: Family?) = family?.let(::family) ?: "Toutes"

    fun family(family: Family) = when (family) {
        Family.Pirate -> "Pirates"
        Family.Dino -> "Dinosaures"
        Family.Ghost -> "Fantômes"
        Family.Robot -> "Robots"
    }

    fun name(who: Member) = "${who.age}. " + Words.name(who).replaceFirstChar(Char::uppercase)

    fun title(who: Member) = cards.getValue(who).first
    fun story(who: Member) = cards.getValue(who).second

    private val cards: Map<Member, Pair<String, String>> = listOf(
        Family.Pirate to listOf(
            "Le naufrage" to "A coulé le navire familial avec son hochet. Au premier cri, toute la famille accourt.",
            "La planche" to "Puni, il devait marcher sur la planche. Il s'est faufilé jusqu'au bout et en a fait un plongeoir. Les requins l'attendent encore.",
            "Le tatouage" to "Interdit de tatouage avant ses 18 ans. « MAMAM » n'en saura rien.",
            "Le butin" to "Elle porte le coffre, le sabre et toute la famille. Le navire, lui, n'a pas tenu.",
            "La longue-vue" to "Il voit venir le danger de très loin. Enfin, de très près, mais à l'envers.",
            "Les termites" to "Plus de bois que d'os. Les termites attendent qu'il ait fini de parler. Ça peut durer.",
        ),
        Family.Dino to listOf(
            "Le nid" to "Premier jour, première éruption. Il appelle sa mère, et c'est le volcan qui répond.",
            "Cache-cache" to "Il se faufile dans n'importe quel arbre creux. La queue, elle, dépasse toujours. Celui qui cherche ne se cache pas du tout.",
            "Le selfie" to "Interdit de téléphone pendant la fin du monde. Il a quand même pris la photo, et elle est réussie.",
            "Le barbecue" to "Il porte la toque depuis trente millions d'années. La lave monte, mais on ne quitte pas un barbecue avant les saucisses.",
            "Le tricot" to "Elle avait deviné l'ère glaciaire, d'où l'écharpe. Elle compte la finir avant le dégel.",
            "Le musée" to "Le plus vieux pensionnaire du musée. Il impose le silence aux visiteurs, sauf quand il perd un os.",
        ),
        Family.Ghost to listOf(
            "La veilleuse" to "Il a peur du noir et appelle à chaque cauchemar. Ce soir, c'est son mouchoir qui crie.",
            "Le raccourci" to "Il se faufile à travers tous les murs pour sécher l'école. Celui-là était en béton armé.",
            "La séance" to "On lui demande s'il y a quelqu'un. Il pousse le verre vers NON, très fier de lui.",
            "La lessive" to "Elle porte le linge de toute la famille, chaînes comprises. Sous l'orage, ça sèche plus vite.",
            "Le repos" to "Elle avait deviné qu'on s'ennuierait sous terre. Elle a apporté les maracas.",
            "La pétanque" to "Il impose le terrain, les règles et le cochonnet. Le boulet est toujours attaché à sa cheville, mais c'est lui qui tire.",
        ),
        Family.Robot to listOf(
            "Le bain" to "Il adore le bain et appelle toute la maison pour le voir plonger. Les plombs, beaucoup moins.",
            "Le cerf-volant" to "Il s'est faufilé dehors un soir d'orage. Il voulait de l'électricité gratuite.",
            "La mise à jour" to "Il refuse la mise à jour depuis 1987. Quelque chose fume, mais c'est sûrement normal.",
            "Les courses" to "Il porte toutes les courses d'un seul aimant. Les couteaux, eux, arrivent tout seuls.",
            "La météo" to "Son baromètre a deviné juste : il annonce BEAU. La tornade n'a pas reçu le message.",
            "La sécurité" to "Chef de la sécurité depuis l'invention de la vapeur. Il impose zéro jour sans accident, et il en est très fier.",
        ),
    ).flatMap { (family, cards) -> cards.mapIndexed { i, card -> Member(family, i + 1) to card } }.toMap()
}
