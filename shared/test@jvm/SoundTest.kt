package solitaire.app

import kotlin.test.Test
import kotlin.test.assertTrue

/** Un fichier manquant ne s'entend pas : le jeu continue en silence. Ce test le dit à sa place. */
class SoundTest {
    @Test
    fun `chaque bruitage a toutes ses versions`() {
        val sounds = Sfx.entries.map { it.file to it.takes } + Voice.entries.map { it.file to Sound.SYLLABLES } + ("fondation" to Sound.RANKS)
        for ((file, takes) in sounds) {
            for (take in 0 until takes) {
                val samples = Sound.samples(file, take)
                val header = resource("/sons/$file-$take.wav").copyOf(44).decodeToString()
                assertTrue(header.startsWith("RIFF") && "data" in header, "$file-$take n'est pas un fichier WAV")
                assertTrue(samples.size % 2 == 0 && samples.any { it != 0.toByte() }, "$file-$take est vide")
            }
        }
    }
}
