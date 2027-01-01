package solitaire.app

import kotlin.random.Random

/** Échantillons par seconde, sur 16 bits signés, petit-boutistes, en mono. */
internal const val RATE = 44_100f

/** La sortie audio de la plateforme. Elle joue au plus un son par [key] à la fois, et le garde pour la fois suivante. */
internal expect class Speaker() {
    /** Joue le son [key], lu par [samples] la première fois. [volume], de 0 à 1. Sans sortie audio, appelle [failed]. */
    fun play(key: Any, volume: Float, samples: () -> ByteArray, failed: () -> Unit)
}

/** Un bruitage : des enregistrements de vraies cartes, de bois et d'instruments. [takes] versions de [file], pour ne pas se répéter. */
enum class Sfx(val file: String, val takes: Int = 1) {
    Click("clic", 3),
    Draw("pioche", 5),
    Recycle("retourne", 2),
    Place("pose", 4),
    Refused("refus"),
    Undo("annule", 3),
    Hint("indice"),
    Step("pas", 5),
    Blow("souffle", 2),
    Fall("chute"),
    Thud("choc"),

    /** Les trois coups du théâtre : un toutes les 420 millisecondes. */
    Knocks("trois_coups"),

    /** Le coup de sifflet du chef machiniste : on change les décors. */
    Whistle("machiniste"),

    /** Un treuil qui tourne, cran par cran. */
    Winch("treuil", 2),
    Deal("distribue", 2),
    Victory("victoire"),
}

/** La voix d'un personnage quand il parle : des syllabes sans mots. */
enum class Voice(val file: String) {
    /** Médium et pincé : un domestique qui se retient de rire. */
    Valet("valet"),

    /** Haut perché et chantant : une précieuse qui se croit à l'opéra. */
    Lady("dame"),
}

/** Les sons du jeu, rangés dans `files/sons/`. Ils sont fabriqués par `art/son/bruitages.py`. */
class Sound(available: Boolean = true) {
    var enabled = true

    /** Ce que montre le curseur, de 0 à 1. */
    var volume = 1f
    private val speaker = if (available) Speaker() else null

    /** La dernière version jouée de chaque son. */
    private val last = HashMap<String, Int>()

    fun play(sfx: Sfx) = play(sfx.file, another(sfx.file, sfx.takes))

    /** Plus la carte est haute, plus la note est aiguë : on entend la fondation monter. */
    fun playFoundation(rank: Int) = play("fondation", (rank - 1).coerceIn(0, RANKS - 1))

    /** Une syllabe de babil. */
    fun babble(voice: Voice) = play(voice.file, another(voice.file, SYLLABLES))

    /** Une version au hasard, mais jamais deux fois la même de suite. */
    private fun another(file: String, takes: Int): Int {
        val before = last[file]
        val take = if (takes == 1 || before == null) Random.nextInt(takes) else (before + 1 + Random.nextInt(takes - 1)) % takes
        last[file] = take
        return take
    }

    private fun play(file: String, take: Int) {
        if (!enabled) return
        // Pas de sortie audio : le jeu reste jouable en silence.
        // L'oreille entend mal les petits écarts quand c'est fort : au carré, la moitié du curseur sonne à peu près moitié moins fort.
        speaker?.play("$file-$take", volume * volume, { samples(file, take) }) { enabled = false }
    }

    companion object {
        /** Les treize cartes d'une fondation, de l'as au roi. */
        internal const val RANKS = 13
        internal const val SYLLABLES = 8

        /** L'en-tête d'un fichier WAV, avant ses échantillons. */
        private const val HEADER = 44

        internal fun samples(file: String, take: Int) = resource("/sons/$file-$take.wav").let { it.copyOfRange(HEADER, it.size) }
    }
}
