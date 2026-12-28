package solitaire.app

import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.util.Properties
import kotlin.io.path.createDirectories
import kotlin.io.path.exists
import kotlin.io.path.reader
import kotlin.io.path.writer

data class SavedGame(
    val seed: Long? = null,
    val drawCount: Int = 1,
    val moves: String = "",
    val record: Int = 0,
    val sound: Boolean = true,
)

/** Partie en cours et réglages, dans un fichier texte. Un fichier illisible est ignoré. */
class SaveStore(private val file: Path = defaultFile()) {

    fun load(): SavedGame {
        val values = Properties()
        try {
            if (file.exists()) file.reader().use(values::load)
        } catch (_: IOException) {
            return SavedGame()
        } catch (_: IllegalArgumentException) {
            return SavedGame()
        }
        return SavedGame(
            seed = values.getProperty("seed")?.toLongOrNull(),
            drawCount = values.getProperty("drawCount")?.toIntOrNull()?.takeIf { it in 1..3 } ?: 1,
            moves = values.getProperty("moves").orEmpty(),
            record = values.getProperty("record")?.toIntOrNull() ?: 0,
            sound = values.getProperty("sound") != "false",
        )
    }

    fun store(game: SavedGame) {
        val values = Properties()
        game.seed?.let { values["seed"] = it.toString() }
        values["drawCount"] = game.drawCount.toString()
        values["moves"] = game.moves
        values["record"] = game.record.toString()
        values["sound"] = game.sound.toString()
        try {
            file.parent.createDirectories()
            // Écriture à côté puis remplacement : une coupure ne peut pas abîmer la sauvegarde.
            val temporary = file.resolveSibling("${file.fileName}.tmp")
            temporary.writer().use { values.store(it, null) }
            Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING)
        } catch (error: IOException) {
            System.err.println("Sauvegarde impossible : ${error.message}")
        }
    }

    /** Un autre fichier de sauvegarde, dans le même dossier. */
    fun sibling(name: String): Path = file.resolveSibling(name)

    companion object {
        private fun defaultFile(): Path {
            val home = Path.of(System.getProperty("user.home"))
            val os = System.getProperty("os.name").lowercase()
            val base = when {
                "mac" in os -> home.resolve("Library/Application Support")
                "win" in os -> System.getenv("APPDATA")?.let(Path::of) ?: home
                else -> System.getenv("XDG_DATA_HOME")?.let(Path::of) ?: home.resolve(".local/share")
            }
            return base.resolve("SolitaireIsh/save.properties")
        }
    }
}
