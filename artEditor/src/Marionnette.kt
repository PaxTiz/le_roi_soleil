package solitaire.arteditor

import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import org.jetbrains.skia.Surface

// Le compositing des marionnettes (Valet, Dame) tel que le jeu l'affiche : chaque calque exporté
// est posé à sa place dans le cadre de 920 x 1120, dans l'ordre de dessin du jeu
// (shared/src/families/Puppet.kt pour le Valet, Lady.kt pour la Dame). L'export en ligne de
// commande (Main.kt) et l'aperçu « jeu » de l'éditeur (Edit.kt) partagent le rendu des calques.

/** Le cadre des marionnettes, comme PuppetLayers.WIDTH/HEIGHT du jeu. */
const val CADRE_LARGEUR = 920
const val CADRE_HAUTEUR = 1120

/** Un calque rendu comme à l'export : l'image recadrée au plus juste, et sa place dans le cadre. */
data class CalqueRendu(
    val nom: String,
    val image: Image,
    val x: Int,
    val y: Int,
)

/** L'état de l'aperçu « jeu » d'une marionnette : les calques masqués, et les mimiques. */
data class ÉtatJeu(
    val cachés: Set<String> = emptySet(),
    val yeuxFermes: Boolean = false,
    val boucheParle: Boolean = false,
)

/**
 * Une marionnette à calques : de quoi rendre ses calques comme à l'export, et les recomposer comme
 * le jeu le fait. [ordreRepos] donne les calques dessinés au repos pour une humeur (noms du DSL,
 * sans préfixe) ; le nom de fichier d'un calque est préfixé de l'humeur hors communaux.
 */
class Marionnette(
    val dossier: String,
    val tx: Float,
    val ty: Float,
    val echelle: Float,
    val effect: Effect,
    val liste: List<Pair<String, List<Node>>>,
    val commons: Set<String>,
    val ordreRepos: (String) -> List<String>,
) {
    /** Les calques rendus comme à l'export : même cadre de 920 x 1120 à 2x, même ondulation, même recadrage. */
    fun rendreCalques(render: Render): List<CalqueRendu> =
        liste.map { (nom, noeuds) ->
            val image =
                render.render(
                    Group(noeuds, tx = tx, ty = ty, sx = echelle, sy = echelle, effect = effect),
                    CADRE_LARGEUR,
                    CADRE_HAUTEUR,
                    scale = 2f,
                )
            val t = trim(image)
            CalqueRendu(nom, t.image, t.x, t.y)
        }

    /** Le nom de fichier du calque [n] du DSL pour [humeur] : préfixé de l'humeur hors communaux. */
    private fun fichier(
        n: String,
        humeur: String,
    ): String = if (n in commons) n else "$humeur-$n"

    /** Le calque « fermes » existe-t-il pour cette humeur : le jeu ne ferme les yeux que si oui (has() de PuppetLayers). */
    fun aYeuxFermes(humeur: String): Boolean = liste.any { it.first == "$humeur-fermes" }

    /**
     * Les calques que le jeu dessine pour [humeur], dans l'ordre, avec les mimiques : yeux fermés
     * (les pupilles et les cils s'effacent, comme dans Puppet.kt et Lady.kt) et bouche qui parle.
     */
    fun nomsDessines(
        humeur: String,
        yeuxFermes: Boolean,
        boucheParle: Boolean,
    ): List<String> {
        val fermés = yeuxFermes && aYeuxFermes(humeur)
        return ordreRepos(humeur).flatMap { n ->
            when (n) {
                "yeux" -> listOf(if (fermés) "$humeur-fermes" else fichier(n, humeur))
                "pupilles", "cils" -> if (fermés) emptyList() else listOf(fichier(n, humeur))
                "bouche" -> listOf(if (boucheParle) "$humeur-parle" else fichier(n, humeur))
                else -> listOf(fichier(n, humeur))
            }
        }
    }

    /** L'image que le jeu montre : les calques dessinés (moins ceux masqués de [état]) posés dans le cadre. */
    fun composer(
        calques: List<CalqueRendu>,
        humeur: String,
        état: ÉtatJeu,
    ): Image {
        val parNom = calques.associateBy { it.nom }
        val out = Surface.makeRasterN32Premul(CADRE_LARGEUR, CADRE_HAUTEUR)
        for (nom in nomsDessines(humeur, état.yeuxFermes, état.boucheParle)) {
            if (nom in état.cachés) continue
            val c = parNom[nom] ?: continue
            out.canvas.drawImage(c.image, c.x.toFloat(), c.y.toFloat())
        }
        return out.makeImageSnapshot()
    }
}

/** Le Valet (Puppet.kt) : le translate(234, 217) scale(1.12) de images.py, ondulation du calque. */
val MARIONNETTE_VALET =
    Marionnette(
        dossier = "valet",
        tx = 234f,
        ty = 217f,
        echelle = 1.12f,
        effect = Effect.WobbleCalque,
        liste = listeCalques(),
        commons = COMMUNS.toSet(),
        ordreRepos = ::ordreRepos,
    )

/** La Dame (Lady.kt) : translate(234, 262) scale(1.06), son ondulation plus haute pour la Fontange. */
val MARIONNETTE_DAME =
    Marionnette(
        dossier = "dame",
        tx = 234f,
        ty = 262f,
        echelle = 1.06f,
        effect = Effect.WobbleDame,
        liste = Dame.listeCalques(),
        commons = Dame.COMMUNS.toSet(),
        ordreRepos = Dame::ordreRepos,
    )

/** Le calque tel que le jeu le décodera : l'aller-retour WebP q90 de l'export, artefacts compris. */
fun CalqueRendu.aTraversWebp(): CalqueRendu = copy(image = decode(checkNotNull(image.encodeToData(EncodedImageFormat.WEBP, 90)).bytes))
