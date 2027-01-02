package solitaire.app.ui

import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import solitaire.app.GameController
import solitaire.app.Screen
import solitaire.engine.families.Place

/**
 * La tournée du chronomètre : toujours le même parcours, joué tout seul, pour comparer deux versions sans rejouer à la
 * main. Le lever du rideau, des tables où l'on s'assoit puis se lève, une marche, les deux duels et l'entracte. Chaque
 * étape s'annonce dans la console, avant les images lentes qu'elle provoque. Demandée par `-chrono-tour` sur iOS,
 * `--tour` sur ordinateur, `--ez tour true` sur Android, avec le chronomètre.
 */
internal suspend fun tour(controller: GameController) {
    val journey = controller.journey

    fun say(step: String) = println("chrono : tournée, $step")

    fun go(
        column: String,
        label: String,
    ) {
        say("$column, $label")
        controller.shortcuts
            .first { it.first == column }
            .second
            .first { it.label == label }
            .action()
    }

    suspend fun idle() = snapshotFlow { journey.cue == null }.first { it }

    suspend fun seated() = snapshotFlow { journey.seated && journey.cue == null }.first { it }

    suspend fun rise(won: Boolean = true) {
        // Le temps qu'on joue : les images de la table, au repos.
        delay(3000)
        say("on se lève")
        journey.leaveTable(won)
        idle()
        delay(1000)
    }

    // Le menu a préparé les images de la table et des personnages : la tournée part de là, comme un joueur.
    snapshotFlow { controller.screen }.first { it != Screen.Intro }
    delay(3000)
    for (act in listOf("Acte I", "Acte II")) {
        go(act, "Lever du rideau")
        idle()
        delay(1000)
        // Trois fois de suite : la première fois coûte-t-elle plus que les suivantes ?
        repeat(3) {
            go(act, "À une table")
            seated()
            rise()
        }
        go(act, "Devant le trône")
        idle()
        delay(1000)
        say("marche vers le trône")
        journey.choose(Place.Throne)
        seated()
        // Le premier duel gagné mène à l'entracte, le second à la fin.
        rise()
        delay(2000)
    }
    say("finie")
}
