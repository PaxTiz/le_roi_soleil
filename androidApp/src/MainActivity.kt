package solitaire.android

import android.media.AudioManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import solitaire.app.AndroidApp
import solitaire.app.GameController
import solitaire.app.SaveStore
import solitaire.app.Sound
import solitaire.app.ui.App

/** L'écran du jeu, en entier : les barres du système ne reviennent que d'un glissement depuis le bord. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val extras = intent.extras
        AndroidApp.start(
            this,
            extras
                ?.keySet()
                ?.filter { extras.getBoolean(it) }
                ?.toSet()
                .orEmpty(),
        )
        WindowCompat.getInsetsController(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
        // Les boutons de volume règlent le jeu, même quand rien ne joue à cet instant.
        volumeControlStream = AudioManager.STREAM_MUSIC
        setContent {
            val controller = remember { GameController(SaveStore(), Sound(), intro = true) }
            // Le geste de retour remonte d'un cran ; au menu, il quitte le jeu.
            BackHandler(!controller.atRoot) { controller.goBack() }
            App(controller)
        }
    }
}
