package solitaire.app

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.Density
import solitaire.app.families.Typing
import solitaire.app.families.rememberTyping
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SpeechTest {
    @Test
    fun `la réplique s'écrit au fil des images, puis un clic la termine`() {
        var typing: Typing? = null
        val text = "Tiens, un pigeon. Euh, un ami !"
        val scene = ImageComposeScene(200, 100, Density(1f)) { typing = rememberTyping(text, voice = null) }
        var time = 0L
        fun run(ms: Int) = repeat(ms / 16) { scene.render(time); time += 16_000_000 }
        run(16)
        assertEquals(0, typing!!.shown)
        run(150)
        val early = typing!!.shown
        assertTrue(early in 3..7, "après 150 ms : $early lettres")
        // La virgule marque une pause : « Tiens, » reste affiché un moment.
        run(100)
        assertEquals("Tiens,", text.take(typing!!.shown).trimEnd())
        typing!!.finish()
        run(32)
        assertTrue(typing!!.done)
        assertEquals(text.length, typing!!.shown)
        scene.close()
    }

    @Test
    fun `une phrase courte se lit en moins de deux secondes`() {
        val typing = Typing("Tiens, un pigeon. Euh, un ami !")
        assertTrue(typing.schedule.last() < 2000, "${typing.schedule.last()} ms")
    }
}
