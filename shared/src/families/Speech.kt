package solitaire.app.families

import androidx.compose.foundation.clickable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import solitaire.app.Sound
import solitaire.app.Voice
import solitaire.app.kit.Ink
import solitaire.app.kit.LocalMotion
import solitaire.app.kit.Say

/** Le son du jeu, pour les voix des personnages. Absent dans les aperçus : ils parlent alors en silence. */
val LocalSound = staticCompositionLocalOf<Sound?> { null }

/** Millisecondes par lettre, et les pauses qui suivent la ponctuation. */
private const val LETTER = 25
private const val COMMA = 140
private const val STOP = 320

/** Une syllabe toutes les [SYLLABLE] lettres. */
private const val SYLLABLE = 3

/** Une réplique en train de s'écrire. */
class Typing(
    val text: String,
) {
    var shown by mutableIntStateOf(0)
        internal set
    val done get() = shown >= text.length

    /** Écrit d'un coup ce qui reste. */
    fun finish() {
        shown = text.length
    }

    /** Le moment, en millisecondes, où chaque lettre apparaît. */
    internal val schedule: IntArray =
        IntArray(text.length).also { times ->
            var t = 0
            text.forEachIndexed { i, c ->
                times[i] = t
                t += LETTER +
                    when {
                        text.getOrNull(i + 1)?.isWhitespace() == false -> 0
                        c in ",;:" -> COMMA
                        c in ".!?…" -> STOP
                        else -> 0
                    }
            }
        }
}

/**
 * Écrit [typing] lettre à lettre, au rythme de l'horloge d'animation, avec la voix de celui qui parle.
 * Rien ne se bloque : on peut jouer pendant qu'il parle.
 */
@Composable
fun rememberTyping(
    text: String,
    voice: Voice?,
): Typing {
    val typing = remember(text) { Typing(text) }
    val sound = LocalSound.current
    val motion = LocalMotion.current
    LaunchedEffect(typing) {
        val start = withFrameNanos { it }
        var letters = 0
        while (!typing.done) {
            val elapsed = (withFrameNanos { it } - start) / 1_000_000 * motion.speed
            var next = typing.shown
            while (next < typing.text.length && typing.schedule[next] <= elapsed) next++
            if (next <= typing.shown) continue
            val before = letters
            letters += (typing.shown until next).count { typing.text[it].isLetterOrDigit() }
            // Une seule syllabe par image, même si plusieurs lettres arrivent ensemble.
            if (voice != null && letters / SYLLABLE > before / SYLLABLE) sound?.babble(voice, letters / SYLLABLE - 1)
            typing.shown = next
        }
    }
    return typing
}

/** Une réplique : elle s'écrit à la machine, et un clic la termine. */
@Composable
fun Speech(
    text: String,
    size: Int,
    modifier: Modifier = Modifier,
    color: Color = Ink.Line,
    align: TextAlign = TextAlign.Start,
    voice: Voice? = Voice.Valet,
) = Speech(rememberTyping(text, voice), size, modifier, color, align)

/** La même, quand celui qui parle doit savoir s'il a fini : sa bouche bouge pendant qu'elle s'écrit. */
@Composable
fun Speech(
    typing: Typing,
    size: Int,
    modifier: Modifier = Modifier,
    color: Color = Ink.Line,
    align: TextAlign = TextAlign.Start,
) {
    val text = typing.text
    Say(text, size, modifier.clickable(interactionSource = null, indication = null, enabled = !typing.done) { typing.finish() }, color, align, typing.shown)
}
