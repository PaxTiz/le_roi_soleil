package solitaire.app.journey

import solitaire.app.families.Words
import solitaire.engine.families.Answer
import solitaire.engine.families.Gift
import solitaire.engine.families.Journey
import solitaire.engine.families.Stop
import solitaire.engine.families.Tale
import solitaire.engine.families.Ware

/** Tous les textes de l'aventure. Le ton : la situation est dramatique, le personnage est ravi. */
internal object JourneyWords {
    const val ACT = "Acte I"
    const val ACT_NAME = "Les jardins"
    const val DUEL = "Le duel"
    const val DUEL_NAME = "Le Valet défend son fauteuil"

    fun name(stop: Stop) = when (stop) {
        Stop.Table -> "La partie"
        Stop.Encounter -> "La rencontre"
        Stop.Supper -> "Le souper"
        Stop.Painter -> "Le peintre"
        Stop.Merchant -> "Le marchand"
        Stop.Duel -> "Le duel"
    }

    /** Ce qu'on y gagne, en une phrase. */
    fun about(stop: Stop) = when (stop) {
        Stop.Table -> "La partie : bats le Valet et gagne ${Journey.REWARD} pièces. Perdre éteint une bougie."
        Stop.Encounter -> "La rencontre : quelqu'un t'attend. Tu choisiras quoi en faire."
        Stop.Supper -> "Le souper : rallume une bougie."
        Stop.Painter -> "Le peintre : réveille une compétence, pour toujours."
        Stop.Merchant -> "Le marchand : dépense tes pièces."
        Stop.Duel -> "Le duel : bats le Valet, qui jouera toutes les deux cartes, et l'acte est gagné."
    }

    const val START = "Choisis une passerelle : clique sur une estrade éclairée."
    const val NEXT = "Où vas-tu ensuite ?"
    const val PLAY = "Jouer"
    const val RESUME = "Reprendre"

    /** Le Valet passe la tête par le rideau, avant le lever. */
    val peek = listOf(
        "Déjà là ? Je n'ai pas fini de marquer les cartes.",
        "Une minute ! Je range les as… quelque part.",
        "C'est toi, le joueur ? On m'avait promis quelqu'un de plus riche.",
    )
    val welcome = listOf("Bienvenue ! Regarde bien où tu mets les pieds.", "Un invité ! Et il a l'air solvable.")
    val taken = listOf("Une bougie de moins. On économise la cire !", "Oh, il fait sombre d'un coup. Quel dommage.")
    val beaten = listOf("Un drapeau ? Dans MON gazon ?", "Vise un peu à côté, c'est du gazon anglais.")
    const val CONCEDED = "Je t'ai laissé gagner. Presque exprès."
    const val TRAP = "Ah oui. Il y a une trappe."
    const val DUEL_CALL = "Tu veux mon fauteuil ? Viens t'asseoir en face."

    fun gift(gift: Gift): String = listOfNotNull(
        "${signed(gift.coins)} ${if (gift.coins in -1..1) "pièce" else "pièces"}".takeIf { gift.coins != 0 },
        "${signed(gift.candles)} bougie".takeIf { gift.candles != 0 },
        "${signed(gift.passes)} ${if (gift.passes > 1) "passe-droits" else "passe-droit"}".takeIf { gift.passes != 0 },
    ).joinToString(", ")

    private fun signed(n: Int) = if (n > 0) "+$n" else "−${-n}"

    const val SUPPER = "Sous la cloche, un rôti te fait un clin d'œil. « Commence par la cuisse, c'est la meilleure ! »"
    const val SUPPER_FULL = "$SUPPER Tes bougies brûlent déjà toutes, mais l'argenterie est jolie."
    const val DINED = "Le rôti a adoré la soirée. Il en redemande."
    const val PILFERED = "Tu repars avec les couverts. Le rôti te couvre."

    const val PAINTER = "« Ne bouge surtout pas. Le modèle d'avant a bougé, et regarde où est son nez ! Il est enchanté. »"
    const val PAINTER_DONE = "« Je n'ai plus rien à t'apprendre. Mais quel profil ! Prends ça, et ne dis pas que ça vient de moi. »"
    fun lesson(age: Int) = "Réveiller ${if (Words.age(age).first() in "aeo") "l'" else "le "}${Words.age(age)}"
    fun learned(age: Int) = "${Words.skill(age)} L'éclair apparaîtra sur ces cartes, dans toutes tes aventures."
    const val POSED = "Tu as posé deux heures. Tu es très ressemblant, de dos."

    const val MERCHANT = "« Tout est d'époque ! Surtout le saucisson. »"
    fun ware(ware: Ware) = when (ware) {
        Ware.Pass -> "Un passe-droit"
        Ware.Candle -> "Une bougie"
    }

    fun title(tale: Tale) = when (tale) {
        Tale.Trapdoor -> "Le fantôme coincé"
        Tale.WoodenLeg -> "La jambe à vendre"
        Tale.Topiary -> "La tante taillée"
    }

    fun story(tale: Tale) = when (tale) {
        Tale.Trapdoor -> "Un fantôme est coincé dans la trappe depuis 1682. « Surtout, prends ton temps ! J'ai une vue imprenable sur les chevilles. »"
        Tale.WoodenLeg -> "Un pirate vend sa jambe de bois. « Elle brûle à merveille ! J'ai testé pendant que je la portais. »"
        Tale.Topiary -> "Un dinosaure jardinier a taillé sa tante à la place du buisson. « Elle n'a jamais été aussi symétrique ! »"
    }

    fun answer(tale: Tale, index: Int) = when (tale) {
        Tale.Trapdoor -> listOf("Le sortir de là", "Fouiller ses poches")
        Tale.WoodenLeg -> listOf("Acheter la jambe", "Applaudir le pirate")
        Tale.Topiary -> listOf("Admirer la tante", "Essayer la coupe")
    }[index]

    fun note(answer: Answer) = answer.bad?.let { "Une chance sur deux : ${gift(answer.good)}, ou ${gift(it)}" } ?: gift(answer.good)

    fun ending(tale: Tale, index: Int, lucky: Boolean) = when (tale) {
        Tale.Trapdoor -> listOf("Il te remercie en traversant le mur. Il a oublié un passe-droit, et son boulet.", "Il n'en avait plus l'usage. Ça le chatouille, il est aux anges.")
        Tale.WoodenLeg -> listOf("Une bougie se rallume, avec une petite odeur de rhum. Le pirate repart à cloche-pied, ravi.", "Il salue, tombe, salue encore. Le public jette des pièces.")
        Tale.Topiary -> listOf("La tante est flattée. Elle te glisse des pièces, avec ce qu'il lui reste de bras.", if (lucky) "Coupe magnifique ! Deux passe-droits étaient cachés dans tes cheveux." else "Il a un peu raté la mèche. Celle de ta bougie.")
    }[index]

    const val WON = "Le Valet est vaincu"
    const val WON_TEXT = "Il a quitté son fauteuil par la fenêtre. Il a salué pendant toute la chute."
    const val LOST = "Rideau !"
    const val LOST_TEXT = "Il est tombé sur toi. Le public a trouvé la fin très réussie, et toi aussi."
    fun kept(count: Int) = if (count == 0) "Les compétences que le peintre réveille restent acquises pour toujours." else if (count == 1) "Tu gardes la compétence déjà réveillée." else "Tu gardes les $count compétences déjà réveillées."
}
