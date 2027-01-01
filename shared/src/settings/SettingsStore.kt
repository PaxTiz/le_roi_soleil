package solitaire.app.settings

import solitaire.app.SaveFile

/** La vitesse des animations du jeu. */
enum class Speed(
    val label: String,
    val factor: Float,
) {
    Slow("Posée", .7f),
    Normal("Normale", 1f),
    Fast("Vive", 1.6f),
}

/**
 * De combien grossissent les textes, et ce qui les porte. Un téléphone les a déjà grossis : il lui reste moins de place. Petite,
 * elle y passe sous les 11 points conseillés ; c'est le choix du joueur, et ce qui se touche garde sa taille.
 */
enum class Scale(
    val label: String,
    val desktop: Float,
    val phone: Float,
) {
    Small("Petite", .88f, .88f),
    Normal("Normale", 1f, 1f),
    Large("Grande", 1.2f, 1.12f),
}

/** [calm] : rien tant que le joueur n'a pas choisi, et le jeu suit alors le système. */
data class SavedSettings(
    val sound: Boolean = true,
    val volume: Int = 80,
    val musicOn: Boolean = true,
    val music: Int = 70,
    val effectsOn: Boolean = true,
    val effects: Int = 100,
    val voicesOn: Boolean = true,
    val voices: Int = 100,
    val quietBehind: Boolean = true,
    val full: Boolean = false,
    val width: Int = 1240,
    val height: Int = 780,
    val scale: Scale = Scale.Normal,
    val calm: Boolean? = null,
    val thrifty: Boolean = false,
    val speed: Speed = Speed.Normal,
    val vibrations: Boolean = true,
    val rightSide: Boolean = false,
    val keys: Map<Command, String> = emptyMap(),
)

/** Les réglages, dans leur propre fichier : remettre le jeu à zéro ne les touche pas. Une valeur illisible rend celle d'origine. */
class SettingsStore(
    private val file: SaveFile,
    private val old: SaveFile,
) {
    fun load(): SavedSettings {
        // Les volumes ont d'abord été rangés avec le solitaire classique.
        val values = file.read().ifEmpty { old.read() }
        val usual = SavedSettings()

        fun volume(
            key: String,
            usual: Int,
        ) = values[key]?.toIntOrNull()?.takeIf { it in 1..100 } ?: usual

        fun flag(
            key: String,
            usual: Boolean,
        ) = values[key]?.toBooleanStrictOrNull() ?: usual

        fun length(
            key: String,
            usual: Int,
        ) = values[key]?.toIntOrNull()?.takeIf { it in 300..10_000 } ?: usual
        return SavedSettings(
            flag("sound", usual.sound),
            volume("volume", usual.volume),
            flag("musicOn", usual.musicOn),
            volume("music", usual.music),
            flag("effectsOn", usual.effectsOn),
            volume("effects", usual.effects),
            flag("voicesOn", usual.voicesOn),
            volume("voices", usual.voices),
            flag("quietBehind", usual.quietBehind),
            flag("full", usual.full),
            length("width", usual.width),
            length("height", usual.height),
            Scale.entries.find { it.name == values["scale"] } ?: usual.scale,
            values["calm"]?.toBooleanStrictOrNull(),
            flag("thrifty", usual.thrifty),
            Speed.entries.find { it.name == values["speed"] } ?: usual.speed,
            flag("vibrations", usual.vibrations),
            flag("rightSide", usual.rightSide),
            Command.entries.mapNotNull { command -> values["key.${command.name}"]?.takeIf { it.isNotEmpty() }?.let { command to it } }.toMap(),
        )
    }

    fun store(settings: SavedSettings) =
        file.write(
            buildMap {
                put("sound", settings.sound.toString())
                put("volume", settings.volume.toString())
                put("musicOn", settings.musicOn.toString())
                put("music", settings.music.toString())
                put("effectsOn", settings.effectsOn.toString())
                put("effects", settings.effects.toString())
                put("voicesOn", settings.voicesOn.toString())
                put("voices", settings.voices.toString())
                put("quietBehind", settings.quietBehind.toString())
                put("full", settings.full.toString())
                put("width", settings.width.toString())
                put("height", settings.height.toString())
                put("scale", settings.scale.name)
                settings.calm?.let { put("calm", it.toString()) }
                put("thrifty", settings.thrifty.toString())
                put("speed", settings.speed.name)
                put("vibrations", settings.vibrations.toString())
                put("rightSide", settings.rightSide.toString())
                for ((command, key) in settings.keys) put("key.${command.name}", key)
            },
        )
}
