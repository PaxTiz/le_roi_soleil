package solitaire.app.kit

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import kotlin.math.roundToInt

/**
 * Ce que le joueur demande aux animations du jeu. [speed] : leur vitesse, 1 à l'ordinaire ; elle vaut pour les cartes, les
 * batailles, les dialogues et la scène, pas pour les mimiques ni pour l'interface. [calm] : ni secousse, ni plongée, ni
 * rideau qui traverse l'écran, mais des fondus.
 */
class Motion {
    var speed by mutableFloatStateOf(1f)
        internal set
    var calm by mutableStateOf(false)
        internal set

    /** Une durée en millisecondes, à la vitesse choisie. */
    fun ms(usual: Int): Int = (usual / speed).roundToInt()

    /** [usual], ou rien du tout si les grands déplacements sont coupés. */
    fun <T> glide(usual: FiniteAnimationSpec<T>): FiniteAnimationSpec<T> = if (calm) snap() else usual
}

val LocalMotion = staticCompositionLocalOf { Motion() }
