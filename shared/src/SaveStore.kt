package solitaire.app

data class SavedGame(
    val seed: Long? = null,
    val drawCount: Int = 1,
    val moves: String = "",
    val record: Int = 0,
    val sound: Boolean = true,
)

/** Partie en cours et réglages. Un fichier illisible est ignoré. */
class SaveStore(private val file: SaveFile = defaultSaveFile()) {

    fun load(): SavedGame {
        val values = file.read()
        return SavedGame(
            seed = values["seed"]?.toLongOrNull(),
            drawCount = values["drawCount"]?.toIntOrNull()?.takeIf { it in 1..3 } ?: 1,
            moves = values["moves"].orEmpty(),
            record = values["record"]?.toIntOrNull() ?: 0,
            sound = values["sound"] != "false",
        )
    }

    fun store(game: SavedGame) = file.write(
        buildMap {
            game.seed?.let { put("seed", it.toString()) }
            put("drawCount", game.drawCount.toString())
            put("moves", game.moves)
            put("record", game.record.toString())
            put("sound", game.sound.toString())
        },
    )

    /** Un autre fichier de sauvegarde, au même endroit. */
    fun sibling(name: String): SaveFile = file.sibling(name)
}
