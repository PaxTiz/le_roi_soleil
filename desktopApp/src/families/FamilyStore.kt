package solitaire.app.families

import solitaire.app.journey.toAges
import solitaire.engine.families.FamilyGame
import solitaire.engine.families.Rival
import solitaire.engine.families.TableRules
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
    val rules: TableRules = TableRules(),
    val actions: String = "",
    val won: Int = 0,
    val lost: Int = 0,
    val rulesSeen: Boolean = false,
)

/** Une table contre le Valet ou la Dame, dans son propre fichier : elle ne peut pas abîmer le solitaire classique. */
class FamilyStore(private val file: Path) {
    fun load(): SavedTable {
        val values = readProperties(file)
        // Avant l'aventure, le fichier ne retenait que le choix entre deux tables.
        val skills = values.getProperty("skills")?.toAges() ?: if (values.getProperty("allSkills") == "false") FamilyGame.FIRST_SKILLS else FamilyGame.ALL_SKILLS
        return SavedTable(
            values.getProperty("seed")?.toLongOrNull(),
            TableRules(
                skills, values.getProperty("patience")?.toIntOrNull() ?: FamilyGame.PATIENCE, values.getProperty("passes")?.toIntOrNull() ?: 0,
                Rival.entries.firstOrNull { it.name == values.getProperty("rival") } ?: Rival.Valet,
                values.getProperty("spied")?.toIntOrNull() ?: 0,
                values.getProperty("hand")?.toIntOrNull() ?: FamilyGame.HAND,
                values.getProperty("captives")?.toIntOrNull() ?: 0,
                values.getProperty("picky") == "true",
            ),
            values.getProperty("actions").orEmpty(),
            values.getProperty("won")?.toIntOrNull() ?: 0,
            values.getProperty("lost")?.toIntOrNull() ?: 0,
            values.getProperty("rulesSeen") == "true",
        )
    }

    fun store(table: SavedTable) = writeProperties(
        file,
        buildMap {
            table.seed?.let { put("seed", it.toString()) }
            put("skills", table.rules.skills.sorted().joinToString(","))
            put("patience", table.rules.patience.toString())
            put("passes", table.rules.passes.toString())
            put("rival", table.rules.rival.name)
            put("spied", table.rules.spied.toString())
            put("hand", table.rules.hand.toString())
            put("captives", table.rules.captives.toString())
            put("picky", table.rules.picky.toString())
            put("actions", table.actions)
            put("won", table.won.toString())
            put("lost", table.lost.toString())
            put("rulesSeen", table.rulesSeen.toString())
        },
    )
}

/** Vide si le fichier est absent ou illisible. */
internal fun readProperties(file: Path): Properties = try {
    Properties().apply { if (file.exists()) file.reader().use(::load) }
} catch (_: IOException) {
    Properties()
} catch (_: IllegalArgumentException) {
    Properties()
}

/** Écrit d'abord à côté, pour ne jamais laisser une sauvegarde à moitié écrite. */
internal fun writeProperties(file: Path, entries: Map<String, String>) {
    try {
        file.parent.createDirectories()
        val temporary = file.resolveSibling("${file.fileName}.tmp")
        temporary.writer().use { Properties().apply { putAll(entries) }.store(it, null) }
        Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING)
    } catch (error: IOException) {
        System.err.println("Sauvegarde impossible : ${error.message}")
    }
}
