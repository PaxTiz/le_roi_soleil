package solitaire.app.journey

import solitaire.app.families.Words
import solitaire.engine.families.Act
import solitaire.engine.families.Answer
import solitaire.engine.families.Caprice
import solitaire.engine.families.Gift
import solitaire.engine.families.Journey
import solitaire.engine.families.Stop
import solitaire.engine.families.Tale
import solitaire.engine.families.Ware

/** Tous les textes de l'aventure. Le ton : la situation est dramatique, le personnage est ravi. */
internal object JourneyWords {
    fun act(act: Act) =
        when (act) {
            Act.Gardens -> "Acte I"
            Act.Salons -> "Acte II"
        }

    fun place(act: Act) =
        when (act) {
            Act.Gardens -> "Les jardins"
            Act.Salons -> "Les salons"
        }

    const val DUEL = "Le duel"

    /** Ce que dit le maître des lieux : le Valet dans ses jardins, la Dame dans ses salons. Elle vouvoie. */
    class Host(
        val name: String,
        val peek: List<String>,
        val welcome: List<String>,
        val taken: List<String>,
        val beaten: List<String>,
        val conceded: String,
        val duelCall: String,
        val duelName: String,
    )

    fun host(act: Act) =
        when (act) {
            Act.Gardens -> VALET
            Act.Salons -> LADY
        }

    private val VALET =
        Host(
            "le Valet",
            peek =
                listOf(
                    "Déjà là ? Je n'ai pas fini de marquer les cartes.",
                    "Une minute ! Je range les as… quelque part.",
                    "C'est toi, le joueur ? On m'avait promis quelqu'un de plus riche.",
                ),
            welcome = listOf("Bienvenue ! Regarde bien où tu mets les pieds.", "Un invité ! Et il a l'air solvable."),
            taken = listOf("Une bougie de moins. On économise la cire !", "Oh, il fait sombre d'un coup. Quel dommage."),
            beaten = listOf("Un drapeau ? Dans MON gazon ?", "Vise un peu à côté, c'est du gazon anglais."),
            conceded = "Je t'ai laissé gagner. Presque exprès.",
            duelCall = "Tu veux mon fauteuil ? Viens t'asseoir en face.",
            duelName = "Le Valet défend son fauteuil",
        )

    private val LADY =
        Host(
            "la Dame",
            peek =
                listOf(
                    "Vous êtes en avance. J'adore les gens pressés : ils oublient de compter.",
                    "Un instant, je relis mon carnet. Tiens, vous y êtes déjà.",
                    "Vous avez battu le Valet ? Entre nous, ce n'était pas bien difficile.",
                ),
            welcome = listOf("Entrez donc. Essuyez vos pieds, c'est du parquet de Versailles.", "Bienvenue dans mes salons. Ne touchez à rien, surtout pas aux cartes."),
            taken = listOf("Une bougie de moins. La pénombre me va si bien.", "Il fait sombre, tout à coup. C'est tellement plus intime."),
            beaten = listOf("Un drapeau, sur mon parquet ? Quel manque de goût.", "Plantez, plantez. Je note tout."),
            conceded = "Je vous ai laissé gagner. Cela s'appelle la politesse.",
            duelCall = "Mon fauteuil vous fait envie ? Asseyez-vous, nous allons parler famille.",
            duelName = "La Dame défend son fauteuil",
        )

    /** L'entracte : le Valet a perdu son fauteuil, mais il ne le quitte pas de son plein gré. */
    val DETHRONED =
        listOf(
            "Tu as gagné, soit. Mais c'est mon fauteuil, et j'y reste !",
            "Vaincu, moi ? Je suis encore assis, que je sache.",
            "Ce fauteuil est à moi. Il faudrait une trappe pour m'en déloger !",
        )
    const val OWN_TRAP = "Ah oui. C'est moi qui l'ai fait installer."
    const val BELOW = "Tout va bien ! Je suis tombé sur mon orgueil."

    fun name(stop: Stop) =
        when (stop) {
            Stop.Table -> "La partie"
            Stop.Encounter -> "La rencontre"
            Stop.Supper -> "Le souper"
            Stop.Painter -> "Le peintre"
            Stop.Merchant -> "Le marchand"
            Stop.Duel -> "Le duel"
        }

    /** Ce qu'on y gagne, en une phrase. */
    fun about(
        stop: Stop,
        act: Act,
        caprice: Caprice,
    ) = when (stop) {
        Stop.Table -> "La partie : bats ${host(act).name} et gagne ${Journey.REWARD} pièces. Perdre éteint une bougie."
        Stop.Encounter -> "La rencontre : quelqu'un t'attend. Tu choisiras quoi en faire."
        Stop.Supper -> "Le souper : rallume une bougie."
        Stop.Painter -> "Le peintre : réveille une compétence, pour toujours."
        Stop.Merchant -> "Le marchand : dépense tes pièces."
        Stop.Duel -> "Le duel : ${caprice(caprice)} Gagner rallume une bougie."
    }

    /** Au bal masqué, on ne sait pas ce qu'une étape cache avant d'y être. */
    const val MASKED = "Le bal masqué"
    const val MASKED_ABOUT = "Le bal masqué : un loup cache cette étape. Tu sauras ce que c'est en y arrivant."

    const val START = "Choisis l'une des estrades éclairées."
    const val START_TOUCH = "Touche une estrade éclairée. Garde le doigt posé pour te renseigner."
    const val NEXT = "Où vas-tu ensuite ?"
    const val PLAY = "Jouer"
    const val SKIP = "Passer"
    const val RESUME = "Reprendre"

    const val TRAP = "Ah oui. Il y a une trappe."

    /** Un soir sur deux, dans les salons. */
    const val MASKS_WARNING = "Ce soir, c'est bal masqué. Certaines étapes portent un loup. Moi, je n'en ai pas besoin."

    /** Au début de l'acte, le boss annonce la règle de plus de son duel. */
    fun warning(caprice: Caprice) =
        when (caprice) {
            Caprice.OldGuard -> "Pour notre duel, je garde mes plus vieilles cartes. Elles mordent encore."
            Caprice.Hostage -> "Pour notre duel, j'ai déjà un otage. Il est venu de lui-même, dans un sac."
            Caprice.FullHand -> "Pour notre duel, je prendrai six cartes. Cinq, c'est pour les gens modestes."
            Caprice.Notebook -> "J'ai jeté un œil à votre jeu. Un seul œil. Je le garde aussi pour notre duel."
        }

    /** Le même caprice, en clair. */
    private fun caprice(caprice: Caprice) =
        when (caprice) {
            Caprice.OldGuard -> "le Valet se battra avec ses cartes les plus âgées."
            Caprice.Hostage -> "le Valet a déjà un otage, il ne lui en faut plus qu'un."
            Caprice.FullHand -> "la Dame aura six cartes en main au lieu de cinq."
            Caprice.Notebook -> "la Dame a lu deux de tes cartes cachées, et viendra les prendre."
        }

    fun gift(gift: Gift): String =
        listOfNotNull(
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

    fun lesson(age: Int) = "Réveiller ${if (Words.age(age).first() in "aeéio") "l'" else "le "}${Words.age(age)}"

    fun learned(age: Int) = "${Words.skill(age)} L'éclair apparaîtra sur ces cartes, dans toutes tes aventures."

    const val POSED = "Tu as posé deux heures. Tu es très ressemblant, de dos."

    const val MERCHANT = "« Tout est d'époque ! Surtout le saucisson. »"

    fun ware(ware: Ware) =
        when (ware) {
            Ware.Pass -> "Un passe-droit"
            Ware.Candle -> "Une bougie"
        }

    fun title(tale: Tale) =
        when (tale) {
            Tale.Trapdoor -> "Le souffleur coincé"
            Tale.Helmet -> "Le heaume à vendre"
            Tale.Topiary -> "La tante taillée"
            Tale.Teapot -> "Le thé renversé"
            Tale.Minuet -> "Le menuet"
        }

    fun story(tale: Tale) =
        when (tale) {
            Tale.Trapdoor -> "Un souffleur est coincé dans la trappe depuis 1682. « Surtout, prends ton temps ! J'ai une vue imprenable sur les chevilles. »"
            Tale.Helmet -> "Un Chevalier vend son heaume. « Une bougie dedans, et c'est une lanterne ! J'ai testé pendant que je le portais. »"
            Tale.Topiary -> "Un jardinier a taillé la perruque de sa tante à la place du buisson. « Elle n'a jamais été aussi symétrique ! »"
            Tale.Teapot -> "Une Marionnette a renversé le thé sur la robe de la Dame. « Il me faut un coupable avant qu'elle se retourne. Tu as une tête de coupable, c'est un compliment ! »"
            Tale.Minuet -> "Une ingénue attend son cavalier pour le menuet depuis 1661. « Il est sûrement en route. Il était déjà très lent à l'entracte. »"
        }

    fun answer(
        tale: Tale,
        index: Int,
    ) = when (tale) {
        Tale.Trapdoor -> listOf("Le sortir de là", "Fouiller ses poches")
        Tale.Helmet -> listOf("Acheter le heaume", "Applaudir le Chevalier")
        Tale.Topiary -> listOf("Admirer la tante", "Essayer la coupe")
        Tale.Teapot -> listOf("Accuser le chat", "Porter le chapeau")
        Tale.Minuet -> listOf("Danser avec elle", "Lui trouver un cavalier")
    }[index]

    fun note(answer: Answer) = answer.bad?.let { "Une chance sur deux : ${gift(answer.good)}, ou ${gift(it)}" } ?: gift(answer.good)

    fun ending(
        tale: Tale,
        index: Int,
        lucky: Boolean,
    ) = when (tale) {
        Tale.Trapdoor -> listOf("Il te remercie en te soufflant la fin de la pièce. Il a oublié un passe-droit, et son texte.", "Il te souffle dans quelle poche chercher. Ça le chatouille, il est aux anges.")
        Tale.Helmet -> listOf("Une bougie se rallume derrière la visière. Le Chevalier repart tête nue, ravi de voir enfin où il va.", "Il salue, sa visière tombe, il salue encore. Le public jette des pièces.")
        Tale.Topiary -> listOf("La tante est flattée. Elle te glisse des pièces, cachées dans ses dernières boucles.", if (lucky) "Coupe magnifique ! Deux passe-droits étaient cachés dans tes cheveux." else "Il a un peu raté la mèche. Celle de ta bougie.")
        Tale.Teapot -> listOf("Il n'y a pas de chat. La Marionnette te paie quand même, pour la discrétion.", if (lucky) "La Dame te pardonne d'un coup d'éventail, et d'un passe-droit. La Marionnette pleure de la sciure." else "La Dame te fait payer la robe. Et le thé. La Marionnette, elle te l'offre.")
        Tale.Minuet -> listOf(if (lucky) "Elle danse comme en 1661. Elle te rend une bougie : elle la tenait pour s'éclairer." else "Tu lui marches sur les pieds. Elle trouve ça très 1661, mais elle te fait payer quand même.", "Tu lui présentes le Valet. Elle le trouve « un peu jeune ». Elle te glisse un pourboire.")
    }[index]

    const val WON = "La Dame est vaincue"
    const val WON_TEXT = "Elle a refermé son éventail d'un coup sec. Puis elle a demandé ton nom, pour son carnet."
    const val LOST = "Rideau !"
    const val LOST_TEXT = "Il est tombé sur toi. Le public a trouvé la fin très réussie, et toi aussi."

    fun kept(count: Int) =
        if (count == 0) {
            "Les compétences que le peintre réveille restent acquises pour toujours."
        } else if (count == 1) {
            "Tu gardes la compétence déjà réveillée."
        } else {
            "Tu gardes les $count compétences déjà réveillées."
        }
}
