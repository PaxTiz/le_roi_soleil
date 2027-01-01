package solitaire.app

import kotlin.random.Random
import solitaire.app.music.Music
import solitaire.app.music.Tune

/** Échantillons par seconde, sur 16 bits signés, petit-boutistes, en mono. */
internal const val RATE = 44_100f

/** La sortie audio de la plateforme. Elle joue au plus un son par [key] à la fois, et le garde pour la fois suivante. */
internal expect class Speaker() {
    /** Joue le son [key], lu par [samples] la première fois. [volume], de 0 à 1. Sans sortie audio, appelle [failed]. */
    fun play(
        key: Any,
        volume: Float,
        samples: () -> ByteArray,
        failed: () -> Unit,
    )
}

/**
 * Un bruitage : des enregistrements de vraies cartes, de bois et d'instruments. [takes] versions de [file], pour ne pas se
 * répéter. [weight] : quand un seul geste en demande plusieurs, on n'entend que celui qui en dit le plus. [pulse] : ce qu'il
 * fait sentir au téléphone, même quand le son est coupé.
 */
enum class Sfx(
    val file: String,
    val takes: Int = 1,
    internal val weight: Int = 1,
    internal val pulse: Pulse? = null,
) {
    Click("clic", 3),
    Draw("pioche", 5),
    Recycle("retourne", 2),
    Place("pose", 4, pulse = Pulse.Light),
    Refused("refus", weight = 5, pulse = Pulse.Firm),
    Undo("annule", 3),
    Hint("indice", 2, weight = 3),

    /** Un point pour le joueur : une manche, une carte obtenue, une bonne affaire. */
    Score("manche", 3, weight = 4),
    Step("pas", 5),
    Blow("souffle", 2),
    Fall("chute"),
    Thud("choc", pulse = Pulse.Heavy),

    /** Les trois coups du théâtre : un toutes les 420 millisecondes. */
    Knocks("trois_coups"),

    /** Le coup de sifflet du chef machiniste : on change les décors. */
    Whistle("machiniste"),

    /** Un treuil qui tourne, cran par cran. */
    Winch("treuil", 2),
    Deal("distribue", 2, weight = 2),
    Victory("victoire", weight = 6, pulse = Pulse.Heavy),
}

/** La voix d'un personnage quand il parle : des syllabes sans mots. */
enum class Voice(
    val file: String,
) {
    /** Médium et pincé : un domestique qui se retient de rire. */
    Valet("valet"),

    /** Haut perché et chantant : une précieuse qui se croit à l'opéra. */
    Lady("dame"),
}

/**
 * Les sons du jeu. Les bruitages, rangés dans `files/sons/`, sont fabriqués par `art/son/bruitages.py` ; les musiques, dans
 * `files/musiques/`, par `art/son/musiques.py`.
 */
class Sound(
    available: Boolean = true,
) {
    private var enabled = true
    private var effects = 1f
    private var voices = 1f

    /** Les gestes importants se sentent aussi dans la main. */
    var vibrates = false

    private val speaker = if (available) Speaker() else null
    private val music = if (available) Music() else null

    /** Règle les volumes, tels que les curseurs les montrent, de 0 à 1. */
    fun level(
        effects: Float,
        music: Float,
        voices: Float,
    ) {
        // L'oreille entend mal les petits écarts quand c'est fort : au carré, la moitié du curseur sonne à peu près moitié moins fort.
        this.effects = effects * effects
        this.voices = voices * voices
        this.music?.loud = music * music
    }

    /** La musique à jouer, ou rien. Elle change d'elle-même à la bonne mesure. */
    fun play(tune: Tune?) {
        music?.tune = tune
    }

    /** Le jeu revient à l'écran, ou le quitte : la musique s'arrête avec lui. */
    fun wake() = music?.wake()

    fun sleep() = music?.sleep()

    /** La dernière version jouée de chaque son. */
    private val last = HashMap<String, Int>()

    fun play(sfx: Sfx) =
        ask(sfx.weight) {
            sfx.pulse?.let(::pulse)
            if (sfx == Sfx.Victory) music?.hush(2.2f)
            play(sfx.file, another(sfx.file, sfx.takes), effects)
        }

    /** Plus la carte est haute, plus la note est aiguë : on entend la fondation monter. */
    fun playFoundation(rank: Int) =
        ask(FOUNDATION) {
            pulse(Pulse.Light)
            play("fondation", (rank - 1).coerceIn(0, RANKS - 1), effects)
        }

    private fun pulse(pulse: Pulse) {
        if (vibrates) Hardware.vibrate(pulse)
    }

    /** La [count]e syllabe d'une réplique. Il en marmonne quelques-unes, de plus en plus bas ; la suite s'écrit en silence. */
    fun babble(
        voice: Voice,
        count: Int,
    ) {
        val strength = VOICE * ((MUMBLED - count) / (MUMBLED / 2f)).coerceAtMost(1f)
        if (strength <= 0f || voices == 0f) return
        music?.hush(.4f)
        play(voice.file, another(voice.file, SYLLABLES), voices * strength)
    }

    /** Le son le plus parlant que demande le geste en cours, tant que [together] les rassemble. */
    private var chosen: (() -> Unit)? = null
    private var weight = 0
    private var gathering = false

    /** Tout ce que [act] veut faire entendre tient en un seul son : plusieurs à la fois ne font que du bruit. */
    fun together(act: () -> Unit) {
        if (gathering) return act()
        gathering = true
        try {
            act()
        } finally {
            gathering = false
            val sound = chosen
            chosen = null
            weight = 0
            sound?.invoke()
        }
    }

    private fun ask(
        weight: Int,
        sound: () -> Unit,
    ) {
        if (!gathering) return sound()
        if (weight <= this.weight) return
        this.weight = weight
        chosen = sound
    }

    /** Une version au hasard, mais jamais deux fois la même de suite. */
    private fun another(
        file: String,
        takes: Int,
    ): Int {
        val before = last[file]
        val take = if (takes == 1 || before == null) Random.nextInt(takes) else (before + 1 + Random.nextInt(takes - 1)) % takes
        last[file] = take
        return take
    }

    private fun play(
        file: String,
        take: Int,
        volume: Float,
    ) {
        if (!enabled || volume == 0f) return
        // Pas de sortie audio : le jeu reste jouable en silence.
        speaker?.play("$file-$take", volume, { samples(file, take) }) { enabled = false }
    }

    companion object {
        /** Les treize cartes d'une fondation, de l'as au roi. */
        internal const val RANKS = 13
        internal const val SYLLABLES = 8

        /** Ce qu'une réplique fait entendre de syllabes, et leur force : les voix étaient bien plus fortes que les cartes. */
        private const val MUMBLED = 12
        private const val VOICE = .5f
        private const val FOUNDATION = 2

        /** L'en-tête d'un fichier WAV, avant ses échantillons. */
        private const val HEADER = 44

        internal fun samples(
            file: String,
            take: Int,
        ) = resource("/sons/$file-$take.wav").let { it.copyOfRange(HEADER, it.size) }
    }
}
