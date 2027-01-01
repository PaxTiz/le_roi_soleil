package solitaire.app

import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Rect

/**
 * Ce que l'écran ne montre pas, en pixels de la fenêtre : ses encoches (l'îlot d'un iPhone, le trou d'une caméra) et le
 * rayon de ses coins. Chaque plateforme le dit à sa façon ; la zone sûre de Compose donne le reste, la barre d'accueil.
 */
data class DisplayShape(
    val cutouts: List<Rect> = emptyList(),
    val corner: Float = 0f,
)

/** Celui de l'écran où le jeu s'affiche. Rien sur ordinateur. */
@Composable
internal expect fun displayShape(): DisplayShape
