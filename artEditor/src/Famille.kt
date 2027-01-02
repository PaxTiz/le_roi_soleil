package solitaire.arteditor

// Le contrat que art/images.py attend de chaque famille de cartes : perruques, chevaliers,
// comediens, marionnettes. Chaque famille est un `object` qui implémente cette interface.
// (L'interface s'appelle Familie et non Family, nom déjà pris par l'enum des polices.)

/** Une carte d'une famille : son titre, son dessin, et la place du personnage sur son fond. */
data class CarteFamille(
    val titre: String,
    val dessin: () -> List<Node>,
    /** null : le dessin remplit déjà la carte, il n'y a alors ni fond ni échelle (images.py). */
    val taille: Float?,
    val y: Float,
)

interface Familie {
    /** Les Comédiens et les Marionnettes sont côté scène : le cadre de leurs cartes est sombre. */
    val sombre: Boolean
        get() = false

    val couleur: Int

    /** Le symbole de la famille, dessiné dans la couleur [c] (le paramètre h de SYMBOLE en Python). */
    fun symbole(c: Int): Node

    /** Le fond derrière le personnage (ciel, muraille…). */
    fun fond(): List<Node>

    /** Ce qui se dessine par-dessus le personnage (le lambrequin des Marionnettes). */
    fun devant(): List<Node> = emptyList()

    /** Les six cartes, dans l'ordre du jeu. */
    val cartes: List<CarteFamille>
}
