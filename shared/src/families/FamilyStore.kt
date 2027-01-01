package solitaire.app.families

import solitaire.app.SaveFile
import solitaire.app.journey.toAges
import solitaire.engine.families.FamilyGame
import solitaire.engine.families.Rival
import solitaire.engine.families.TableRules

/** [rulesSeen] : les adversaires dont on a déjà lu les règles. Chacun a les siennes. */
data class SavedTable(
    val seed: Long? = null,
    val rules: TableRules = TableRules(),
    val actions: String = "",
    val won: Int = 0,
    val lost: Int = 0,
    val rulesSeen: Set<Rival> = emptySet(),
)

/** Une table contre le Valet ou la Dame, dans son propre fichier : elle ne peut pas abîmer le solitaire classique. */
class FamilyStore(
    private val file: SaveFile,
) {
    fun load(): SavedTable {
        val values = file.read()
        // Avant l'aventure, le fichier ne retenait que le choix entre deux tables.
        val skills = values["skills"]?.toAges() ?: if (values["allSkills"] == "false") FamilyGame.FIRST_SKILLS else FamilyGame.ALL_SKILLS
        val rival = Rival.entries.firstOrNull { it.name == values["rival"] } ?: Rival.Valet
        return SavedTable(
            values["seed"]?.toLongOrNull(),
            TableRules(
                skills,
                values["patience"]?.toIntOrNull() ?: FamilyGame.PATIENCE,
                values["passes"]?.toIntOrNull() ?: 0,
                rival,
                values["spied"]?.toIntOrNull() ?: 0,
                values["hand"]?.toIntOrNull() ?: FamilyGame.HAND,
                values["captives"]?.toIntOrNull() ?: 0,
                values["picky"] == "true",
            ),
            values["actions"].orEmpty(),
            values["won"]?.toIntOrNull() ?: 0,
            values["lost"]?.toIntOrNull() ?: 0,
            // Avant, le fichier disait « vues » sans dire lesquelles : celles du dernier adversaire, au moins.
            if (values["rulesSeen"] == "true") {
                setOf(rival)
            } else {
                values["rulesSeen"]
                    .orEmpty()
                    .split(",")
                    .mapNotNull { name -> Rival.entries.firstOrNull { it.name == name } }
                    .toSet()
            },
        )
    }

    fun store(table: SavedTable) =
        file.write(
            buildMap {
                table.seed?.let { put("seed", it.toString()) }
                put(
                    "skills",
                    table.rules.skills
                        .sorted()
                        .joinToString(","),
                )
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
                put("rulesSeen", table.rulesSeen.joinToString(",") { it.name })
            },
        )
}
