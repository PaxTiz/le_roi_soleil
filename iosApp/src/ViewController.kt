package solitaire.app

import androidx.compose.runtime.remember
import androidx.compose.ui.window.ComposeUIViewController
import platform.UIKit.UIViewController
import solitaire.app.ui.App

/** L'écran du jeu, que l'application en Swift affiche en entier. */
@Suppress("FunctionName", "unused")
fun ViewController(): UIViewController = ComposeUIViewController {
    App(remember { GameController(SaveStore(), Sound(), intro = true) })
}
