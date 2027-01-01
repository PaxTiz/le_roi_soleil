package solitaire.engine.families

/** Une table en cours. On peut revenir en arrière, mais jamais au-delà d'une information obtenue. */
class FamilySession(
    val game: FamilyGame,
) {
    private val history = ArrayDeque(listOf(game.deal()))
    private val played = mutableListOf<Action>()

    val state: TableState get() = history.last()
    val actions: List<Action> get() = played
    val canUndo: Boolean get() = history.size > 1

    /** Joue [action] et renvoie ce qui s'est passé, ou `null` si elle est illégale. */
    fun play(action: Action): List<Happening>? {
        if (!game.isLegal(state, action)) return null
        val result = game.play(state, action)
        // Annuler après avoir vu une carte ou l'issue d'une bataille permettrait de tricher.
        if ((action !is Action.Move && action != Action.Draw && action !is Action.Skill) || result.happenings.any(::informs)) history.clear()
        history += result.state
        played += action
        return result.happenings
    }

    private fun informs(happening: Happening) =
        when (happening) {
            is Happening.Revealed, is Happening.Raised, is Happening.Guessed, is Happening.BattleStarted, Happening.ValetSkipped,
            Happening.RoundStarted, is Happening.LadyAsked, is Happening.LadyReached, Happening.LadySilenced,
            -> true

            else -> false
        }

    fun undo(): Boolean {
        if (!canUndo) return false
        history.removeLast()
        played.removeLast()
        return true
    }

    fun encode(): String = played.joinToString(" ") { it.encode() }

    companion object {
        /** `null` si la sauvegarde est illisible ou ne correspond plus aux règles. */
        fun restore(
            game: FamilyGame,
            encoded: String,
        ): FamilySession? {
            val session = FamilySession(game)
            for (token in encoded.split(' ').filter { it.isNotEmpty() }) session.play(decode(token) ?: return null) ?: return null
            return session
        }
    }
}

private fun Spot.encode() =
    when (this) {
        Spot.Home -> "H"
        is Spot.Column -> "C$index"
    }

private fun Action.encode() =
    when (this) {
        Action.Draw -> "D"
        is Action.Move -> "M${who.id}>${to.encode()}"
        is Action.Skill -> "S${who.id}" + to?.let { ">${it.encode()}" }.orEmpty()
        is Action.Peek -> "P${who.id}:$lane"
        is Action.Ask -> "A${card.id}"
        is Action.Fight -> "F${mine.joinToString(",") { it.id.toString() }}:${accuse ?: ""}:${skill?.id ?: ""}"
    }

private val cardPattern = Regex("""([MS])(\d+)(?:>(H|C\d+))?""")
private val peekPattern = Regex("""P(\d+):(\d)""")
private val fightPattern = Regex("""F(\d+),(\d+),(\d+):(\d?):(\d*)""")

private fun decode(text: String): Action? {
    fun member(id: String) = id.toIntOrNull()?.let(Member::of)
    if (text == "D") return Action.Draw
    if (text.startsWith("A")) return Action.Ask(member(text.drop(1)) ?: return null)
    cardPattern.matchEntire(text)?.destructured?.let { (kind, id, spot) ->
        val who = member(id) ?: return null
        val to =
            when {
                spot.isEmpty() -> null
                spot == "H" -> Spot.Home
                else -> Spot.Column(spot.drop(1).toIntOrNull() ?: return null)
            }
        return if (kind == "S") Action.Skill(who, to) else Action.Move(who, to ?: return null)
    }
    peekPattern.matchEntire(text)?.destructured?.let { (id, lane) -> return Action.Peek(member(id) ?: return null, lane.toInt()) }
    fightPattern.matchEntire(text)?.destructured?.let { (a, b, c, accuse, skill) ->
        val mine = listOf(a, b, c).map { member(it) ?: return null }
        return Action.Fight(mine, accuse.toIntOrNull(), if (skill.isEmpty()) null else member(skill) ?: return null)
    }
    return null
}
