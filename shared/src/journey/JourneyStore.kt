package solitaire.app.journey

import solitaire.app.SaveFile
import solitaire.engine.families.Act
import solitaire.engine.families.FamilyGame
import solitaire.engine.families.Journey
import solitaire.engine.families.Place

/** L'aventure en cours, et ce qui reste acquis d'une aventure à l'autre. */
data class SavedJourney(
    val journey: Journey? = null,
    /** Compétences réveillées par le peintre : elles le restent pour toujours. */
    val skills: Set<Int> = FamilyGame.FIRST_SKILLS,
    /** Nombre d'actes terminés. */
    val acts: Int = 0,
)

class JourneyStore(
    private val file: SaveFile,
) {
    fun load(): SavedJourney {
        val values = file.read()
        val skills = values["skills"]?.toAges() ?: FamilyGame.FIRST_SKILLS
        return SavedJourney(values["seed"]?.toLongOrNull()?.let { restore(it, skills, values::get) }, skills, values["acts"]?.toIntOrNull() ?: 0)
    }

    /** `null` si la sauvegarde ne correspond plus à la carte. Un acte entamé avant les cartes tirées au hasard garde l'ancienne. */
    private fun restore(
        seed: Long,
        skills: Set<Int>,
        value: (String) -> String?,
    ): Journey? {
        val path =
            value("path")
                .orEmpty()
                .split(' ')
                .filter { it.isNotEmpty() }
                .map { name -> Place.entries.find { it.name == name } ?: return null }
        if ((path.isNotEmpty() && path.first() !in Place.first) || path.zipWithNext().any { (a, b) -> b !in a.next }) return null

        fun number(name: String) = value(name)?.toIntOrNull()?.coerceAtLeast(0) ?: 0
        val act = Act.entries.find { it.name == value("act") } ?: Act.Gardens
        return Journey(seed, skills, path, value("settled") != "false", number("candles").coerceAtMost(Journey.CANDLES), number("coins"), number("passes"), value("sprung") == "true", act, value("drawn")?.toBoolean() ?: path.isEmpty()).takeIf { !it.over }
    }

    fun store(saved: SavedJourney) =
        file.write(
            buildMap {
                put("skills", saved.skills.sorted().joinToString(","))
                put("acts", saved.acts.toString())
                saved.journey?.let {
                    put("seed", it.seed.toString())
                    put("path", it.path.joinToString(" ") { place -> place.name })
                    put("settled", it.settled.toString())
                    put("candles", it.candles.toString())
                    put("coins", it.coins.toString())
                    put("passes", it.passes.toString())
                    put("sprung", it.sprung.toString())
                    put("act", it.act.name)
                    put("drawn", it.drawn.toString())
                }
            },
        )
}

fun String.toAges(): Set<Int> = split(',').mapNotNull { it.trim().toIntOrNull() }.filter { it in FamilyGame.ALL_SKILLS }.toSet()
