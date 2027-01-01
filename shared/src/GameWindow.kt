package solitaire.app

/** La fenêtre du jeu, sur ordinateur. Ailleurs, il prend tout l'écran et il n'y a rien à régler. */
interface GameWindow {
    val full: Boolean
    val width: Int
    val height: Int

    /** La plus grande fenêtre que cet écran peut montrer. */
    val mostWidth: Int
    val mostHeight: Int

    fun fill(on: Boolean)

    fun resize(
        width: Int,
        height: Int,
    )
}
