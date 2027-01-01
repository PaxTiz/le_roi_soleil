package solitaire.app

import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeUIViewController
import platform.UIKit.UIViewController
import solitaire.app.ui.App

/** L'écran du jeu, que l'application en Swift affiche en entier. */
@Suppress("FunctionName", "unused")
@OptIn(ExperimentalComposeUiApi::class)
fun ViewController(): UIViewController =
    ComposeUIViewController(configure = { if (directRendering) parallelRendering = false }) {
        App(remember { GameController(SaveStore(), Sound(), intro = true) })
    }
