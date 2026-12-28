package solitaire.app.families

import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.util.Properties
import kotlin.io.path.createDirectories
import kotlin.io.path.exists
import kotlin.io.path.reader
import kotlin.io.path.writer

data class SavedTable(
    val seed: Long? = null,
    val allSkills: Boolean = true,
    val actions: String = "",
    val won: Int = 0,
    val lost: Int = 0,
    val rulesSeen: Boolean = false,
)

/** La table contre le Valet, dans son propre fichier : elle ne peut pas abîmer le solitaire classique. */
class FamilyStore(private val file: Path) {
    fun load(): SavedTable {
        val values = Properties()
        try {
            if (file.exists()) file.reader().use(values::load)
        } catch (_: IOException) {
            return SavedTable()
        } catch (_: IllegalArgumentException) {
            return SavedTable()
        }
        return SavedTable(
            values.getProperty("seed")?.toLongOrNull(),
            values.getProperty("allSkills") != "false",
            values.getProperty("actions").orEmpty(),
            values.getProperty("won")?.toIntOrNull() ?: 0,
            values.getProperty("lost")?.toIntOrNull() ?: 0,
            values.getProperty("rulesSeen") == "true",
        )
    }

    fun store(table: SavedTable) {
        val values = Properties()
        table.seed?.let { values["seed"] = it.toString() }
        values["allSkills"] = table.allSkills.toString()
        values["actions"] = table.actions
        values["won"] = table.won.toString()
        values["lost"] = table.lost.toString()
        values["rulesSeen"] = table.rulesSeen.toString()
        try {
            file.parent.createDirectories()
            val temporary = file.resolveSibling("${file.fileName}.tmp")
            temporary.writer().use { values.store(it, null) }
            Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING)
        } catch (error: IOException) {
            System.err.println("Sauvegarde impossible : ${error.message}")
        }
    }
}
