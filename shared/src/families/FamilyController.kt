package solitaire.app.families

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import kotlin.random.Random
import solitaire.app.Sfx
import solitaire.app.Sound
import solitaire.app.collection.CollectionController
import solitaire.app.music.Theme
import solitaire.app.music.Tune
import solitaire.engine.families.Action
import solitaire.engine.families.Advisor
import solitaire.engine.families.Battle
import solitaire.engine.families.ELDER
import solitaire.engine.families.Family
import solitaire.engine.families.FamilyGame
import solitaire.engine.families.FamilySession
import solitaire.engine.families.GRANDPARENT
import solitaire.engine.families.Happening
import solitaire.engine.families.Member
import solitaire.engine.families.Outcome
import solitaire.engine.families.Rival
import solitaire.engine.families.Spot
import solitaire.engine.families.TableRules
import solitaire.engine.families.TableState
import solitaire.engine.families.TableState.Companion.LANES

/** Cartes tenues à la souris. */
class Held(
    val cards: List<Member>,
    val offset: Offset,
    val targets: List<Spot>,
)

/** Ce qu'un indice montre : les cartes à jouer, et où. */
class Tip(
    val cards: Set<Member>,
    val spot: Spot?,
    val stock: Boolean = false,
)

/** Une bataille terminée, que l'écran dévoile manche par manche. */
class Verdict(
    val battle: Battle,
    val ended: Happening.BattleEnded,
)

/**
 * Relie la souris et le clavier au moteur des familles, et fait parler le Valet.
 *
 * [onOver] reçoit le résultat dès qu'il est acquis, avant même que l'écran ne le montre. Il n'existe que pendant l'aventure.
 */
class FamilyController(
    private val store: FamilyStore,
    private val sound: Sound,
    private val onOver: ((won: Boolean) -> Unit)? = null,
    private val leave: () -> Unit,
) {
    private var save = store.load()
    private var session: FamilySession? = save.seed?.let { FamilySession.restore(save.rules.game(it), save.actions) }?.takeIf { !it.state.over }

    var state: TableState by mutableStateOf(session?.state ?: FamilyGame(0).deal())
        private set
    var canUndo by mutableStateOf(session?.canUndo ?: false)
        private set
    var mood by mutableStateOf(Mood.Sly)
        private set
    var speech by mutableStateOf(Words.welcome[0])
        private set

    /** Sa réplique compte pour la suite : sur téléphone, elle reste affichée jusqu'au prochain geste. */
    var insists by mutableStateOf(false)
        private set
    var rulesOpen by mutableStateOf(false)
        private set

    /** La première partie contre cet adversaire : ses règles s'ouvrent seules, pour les découvrir, sans rien d'autre autour. */
    val discovering: Boolean get() = rival !in save.rulesSeen
    var held: Held? by mutableStateOf(null)
        private set

    /** Le joueur a choisi de dépenser un passe-droit : son prochain coup peut être interdit. */
    var passArmed by mutableStateOf(false)
        private set

    /** Carte dont la compétence attend qu'on choisisse une destination. */
    var armed: Member? by mutableStateOf(null)
        private set
    var hovered: Member? by mutableStateOf(null)
        private set

    /** Carte visible sous la souris, même coincée : on dit où elle peut aller. */
    var pointed: Member? by mutableStateOf(null)
        private set
    var hoveredSkill: Member? by mutableStateOf(null)
        private set
    var tip: Tip? by mutableStateOf(null)
    var notice: String? by mutableStateOf(null)
        private set

    /** Change à chaque donne : les cartes repartent alors de la pioche. */
    var dealNumber by mutableIntStateOf(0)
        private set

    // La bataille telle que le joueur la prépare.
    var lanes: List<Member?> by mutableStateOf(List(LANES) { null })
        private set
    var accused: Int? by mutableStateOf(null)
        private set
    var fightingSkill: Member? by mutableStateOf(null)
        private set
    var peeker: Member? by mutableStateOf(null)
        private set
    var verdict: Verdict? by mutableStateOf(null)
        private set

    /** Nombre de manches déjà dévoilées. */
    var unveiled by mutableIntStateOf(0)
        private set

    val game: FamilyGame get() = checkNotNull(session).game
    val canResume: Boolean get() = session != null && !state.over
    val tablesWon: Int get() = save.won
    val inBattle: Boolean get() = state.battle != null || verdict != null

    /** La carte ouverte en grand par un appui long, avec tout ce qu'il y a à en savoir. */
    val album = CollectionController(sound) {}
    private val idle get() = album.opened == null && session != null && !state.over && !inBattle && !state.asking && !rulesOpen && held == null

    /** Qui est assis en face. */
    val rival: Rival get() = session?.game?.rival ?: save.rules.rival

    /** La musique de l'adversaire, pressée pendant une bataille ou les 7 familles, du début à la fin de la scène. */
    val tune: Tune get() = Tune(if (rival == Rival.Lady) Theme.Lady else Theme.Valet, fight = inBattle || (state.asking && !state.over))

    /** Aux 7 familles, la carte que l'indice conseille de demander. */
    var suggested: Member? by mutableStateOf(null)
        private set

    /** Quand la table est gagnée, l'affichage range toutes les cartes à leur place. */
    val shown: TableState
        get() = if (!state.won) state else TableState(List(state.columns.size) { emptyList() }, emptyList(), homes = Family.entries.associateWith { f -> Member.all.filter { it.family == f } })

    val inJourney: Boolean get() = onOver != null

    fun start(
        allSkills: Boolean,
        rival: Rival = Rival.Valet,
    ) = begin(Random.nextLong(), TableRules(if (allSkills) FamilyGame.ALL_SKILLS else FamilyGame.FIRST_SKILLS, rival = rival))

    fun startSame() = begin(Random.nextLong(), save.rules)

    fun again() = begin(game.seed, save.rules)

    /** S'assoit à cette table précise, ou la reprend si elle est déjà commencée. */
    fun sit(
        seed: Long,
        rules: TableRules,
    ) = if (canResume && game.seed == seed) enter() else begin(seed, rules)

    /** Une partie de cette table est-elle en cours ? */
    fun isStarted(seed: Long) = canResume && game.seed == seed

    /** Quitte la table pour de bon : elle compte comme perdue. */
    fun abandon() {
        session = null
        save = save.copy(seed = null, actions = "", lost = save.lost + 1)
        store.store(save)
    }

    /** Oublie tout : la table en cours, les comptes et les règles déjà lues. */
    fun forget() {
        session = null
        save = SavedTable()
        state = FamilyGame(0).deal()
        canUndo = false
        rulesOpen = false
        store.store(save)
    }

    private fun begin(
        seed: Long,
        rules: TableRules,
    ) {
        save = save.copy(rules = rules)
        session = FamilySession(rules.game(seed))
        rulesOpen = discovering
        enter()
        refresh()
    }

    fun enter() {
        verdict = null
        clearBattle()
        settleHands()
        album.enter()
        mood = Mood.Sly
        state = checkNotNull(session).state
        say(
            when {
                rival == Rival.Lady && state.spiedHidden.isNotEmpty() && state.turns == 0 -> listOf(LadyWords.SPIED)
                rival == Rival.Lady && game.hand > FamilyGame.HAND && state.turns == 0 -> listOf(LadyWords.FULL_HAND)
                rival == Rival.Lady -> if (state.asking) LadyWords.round else LadyWords.welcome
                state.battle != null -> Words.challenge
                game.captives > 0 && state.turns == 0 -> listOf(Words.CAPTIVE)
                game.picky && state.turns == 0 -> listOf(Words.PICKY)
                else -> Words.welcome
            },
        )
        dealNumber++
        sound.play(Sfx.Deal)
    }

    // --- Souris ---

    fun hover(
        layout: FamilyLayout,
        point: Offset,
    ) {
        if (!idle) return
        val card = layout.cardAt(point)
        pointed = card
        hovered = card?.takeIf { game.group(state, it) != null || passArmed }
        hoveredSkill = card?.takeIf { onBadge(layout, it, point) }
    }

    /** Un doigt reste posé : la carte s'ouvre en grand. Faux s'il n'en touche aucune. */
    fun consult(
        layout: FamilyLayout,
        point: Offset,
    ): Boolean {
        if (!idle) return false
        study(layout.cardAt(point) ?: return false)
        return true
    }

    fun study(who: Member) {
        leaveTable()
        album.open(who)
    }

    fun leaveTable() {
        hovered = null
        pointed = null
        hoveredSkill = null
    }

    private fun onBadge(
        layout: FamilyLayout,
        who: Member,
        point: Offset,
    ) = game.skillReady(state, who) &&
        (point - layout.places.getValue(who).at - FamilyLayout.BADGE).getDistance() <= FamilyLayout.BADGE_RADIUS + 5

    /** Bouton enfoncé. Renvoie la carte saisie, s'il y en a une à glisser. */
    fun press(
        layout: FamilyLayout,
        point: Offset,
    ): Member? {
        if (!idle) return null
        tip = null
        notice = null
        insists = false
        armed?.let { who ->
            armed = null
            val spot = layout.spotAt(point)
            if (spot != null && game.isLegal(state, Action.Skill(who, spot))) play(Action.Skill(who, spot)) else sound.play(Sfx.Refused)
            return null
        }
        if (layout.onStock(point)) {
            draw()
            return null
        }
        layout.cardAt(point)?.takeIf { onBadge(layout, it, point) }?.let {
            useSkill(it)
            return null
        }
        return grab(layout, point)
    }

    /** La carte à glisser depuis [point], même prise par son éclair. */
    fun grab(
        layout: FamilyLayout,
        point: Offset,
    ): Member? {
        if (!idle || armed != null) return null
        tip = null
        notice = null
        val who = layout.cardAt(point) ?: return null
        if (game.group(state, who) == null && !passArmed) {
            notice = Words.STUCK
            sound.play(Sfx.Refused)
            return null
        }
        return who
    }

    fun useSkill(who: Member) {
        val targets = game.skillTargets(state, who)
        when {
            game.isLegal(state, Action.Skill(who)) -> {
                play(Action.Skill(who))
            }

            targets.size == 1 -> {
                play(Action.Skill(who, targets.single()))
            }

            targets.isNotEmpty() -> {
                armed = who
                sound.play(Sfx.Click)
            }
        }
    }

    fun lift(who: Member) {
        val cards = game.group(state, who) ?: listOf(who)
        held = Held(cards, Offset.Zero, targets(who))
        leaveTable()
    }

    /** Où cette carte peut aller. Les coups interdits n'y sont que si le passe-droit est activé. */
    fun targets(who: Member): List<Spot> =
        (listOf(Spot.Home) + state.columns.indices.map { Spot.Column(it) }).filter {
            val move = Action.Move(who, it)
            game.isLegal(state, move) && (passArmed || !game.needsPass(state, move))
        }

    fun togglePass() {
        if (!idle || state.passes == 0) return
        val arm = !passArmed
        settleHands()
        passArmed = arm
        notice = if (arm) Words.PASS_READY else null
        sound.play(Sfx.Click)
    }

    fun drag(delta: Offset) {
        held = held?.let { Held(it.cards, it.offset + delta, it.targets) }
    }

    fun drop(layout: FamilyLayout) {
        val hand = held ?: return
        held = null
        val center = layout.places.getValue(hand.cards.first()).at + hand.offset + Offset(CARD_WIDTH / 2, 40f)
        val spot = layout.spotAt(center)
        val who = hand.cards.first()
        if (spot != null && spot in hand.targets) {
            play(Action.Move(who, spot))
        } else if (spot != null && (spot !is Spot.Column || state.columns[spot.index].none { it.who == who })) {
            refuse(who)
        }
    }

    private fun refuse(who: Member) {
        notice = Words.placement(who)
        sound.play(Sfx.Refused)
    }

    /** Clic simple : le meilleur coup ordinaire de cette carte. Un passe-droit ne se dépense jamais tout seul. */
    fun tap(who: Member) {
        val spots =
            listOf(Spot.Home) +
                state.columns.indices
                    .sortedBy { state.columns[it].isEmpty() }
                    .map { Spot.Column(it) }
        val alone = state.columns.any { it.firstOrNull()?.who == who }
        val move =
            spots
                .filterNot { alone && it is Spot.Column && state.columns[it.index].isEmpty() }
                .map { Action.Move(who, it) }
                .firstOrNull { game.isLegal(state, it) && !game.needsPass(state, it) }
        if (move != null) {
            play(move)
        } else {
            refuse(who)
            if (passArmed) notice = Words.PASS_READY
        }
    }

    // --- Commandes ---

    fun draw() {
        if (idle) {
            if (!play(Action.Draw)) {
                sound.play(Sfx.Refused)
            }
        }
    }

    fun undo() {
        if (!idle || session?.undo() != true) return
        settleHands()
        sound.play(Sfx.Undo)
        refresh()
    }

    fun hint() {
        if (state.asking && !state.over) {
            suggested = Advisor(game).ask(state).card
            sound.play(Sfx.Hint)
            return
        }
        if (!idle) return
        settleHands()
        when (val action = Advisor(game).suggest(state)) {
            Action.Draw -> {
                tip = Tip(emptySet(), null, stock = true)
            }

            is Action.Move -> {
                tip = Tip((game.group(state, action.who) ?: listOf(action.who)).toSet(), action.to)
                if (game.needsPass(state, action)) notice = "Active ton passe-droit, puis range cette carte en haut."
            }

            is Action.Skill -> {
                tip = Tip(setOf(action.who), action.to)
                notice = Words.skill(action.who.age)
            }

            else -> {
                notice = "Aucun coup utile."
            }
        }
        sound.play(if (tip == null) Sfx.Refused else Sfx.Hint)
    }

    fun openRules() {
        rulesOpen = true
        sound.play(Sfx.Click)
    }

    fun closeRules() {
        rulesOpen = false
        if (discovering) {
            save = save.copy(rulesSeen = save.rulesSeen + rival)
            store.store(save)
        }
    }

    /** Échap : ferme ce qui est ouvert, sinon quitte la table. La table est déjà sauvegardée. */
    fun back() {
        when {
            album.opened != null -> album.close()
            rulesOpen -> closeRules()
            armed != null -> armed = null
            passArmed -> togglePass()
            peeker != null -> peeker = null
            verdict != null -> if (unveiled > LANES) closeVerdict()
            else -> leave()
        }
    }

    /** Entrée ou Espace : l'action principale du moment. */
    fun confirm() {
        when {
            album.opened != null -> album.close()
            rulesOpen -> closeRules()
            verdict != null -> if (unveiled > LANES) closeVerdict()
            state.battle != null -> fight()
            state.over && inJourney -> leave()
            else -> draw()
        }
    }

    // --- 7 familles ---

    /** « Dans la famille…, je voudrais… » */
    fun ask(card: Member) {
        if (!state.asking || !game.canAsk(state, card)) return sound.play(Sfx.Refused)
        suggested = null
        play(Action.Ask(card))
    }

    // --- Bataille ---

    fun toggleFighter(who: Member) {
        if (state.battle == null || verdict != null) return
        lanes =
            when {
                who in lanes -> lanes.map { if (it == who) null else it }
                null in lanes -> lanes.toMutableList().also { it[it.indexOf(null)] = who }
                else -> return
            }
        if (fightingSkill !in lanes) fightingSkill = null
        sound.play(Sfx.Place)
    }

    fun accuse(lane: Int) {
        if (verdict != null) return
        accused = if (accused == lane) null else lane
        sound.play(Sfx.Click)
    }

    fun canUseInBattle(who: Member) = verdict == null && state.battle?.skillSpent == false && game.canFightWithSkill(state, who)

    fun toggleFightingSkill(who: Member) {
        if (!canUseInBattle(who)) return
        if (who.age == GRANDPARENT) {
            peeker = who.takeIf { peeker != who }
        } else {
            fightingSkill = who.takeIf { fightingSkill != who }
        }
        sound.play(Sfx.Click)
    }

    fun touchValetCard(lane: Int) {
        val who = peeker ?: return accuse(lane)
        peeker = null
        fightingSkill = null
        play(Action.Peek(who, lane))
        sound.play(Sfx.Hint)
    }

    val readyToFight: Boolean get() = state.battle != null && verdict == null && null !in lanes

    fun fight() {
        val battle = state.battle ?: return
        if (!readyToFight) return
        val happenings = session?.play(Action.Fight(lanes.filterNotNull(), accused, fightingSkill)) ?: return
        unveiled = 0
        verdict = Verdict(battle, happenings.filterIsInstance<Happening.BattleEnded>().single())
        // L'issue est enregistrée tout de suite : quitter l'écran n'efface pas une défaite.
        persist()
    }

    /** Appelé par l'écran, une fois par manche puis une fois pour le verdict. */
    fun unveilNext() {
        val ended = verdict?.ended ?: return
        unveiled++
        if (unveiled <= LANES) {
            sound.play(
                when (ended.lanes[unveiled - 1].outcome) {
                    Outcome.Win -> Sfx.Score
                    Outcome.Tie -> Sfx.Place
                    Outcome.Loss -> Sfx.Refused
                },
            )
        } else {
            when (ended.outcome) {
                Outcome.Win -> {
                    mood = Mood.Angry
                    say(if (ended.accused == true) Words.caught else Words.defeat)
                }

                Outcome.Tie -> {
                    mood = Mood.Sly
                    say(Words.tie)
                }

                Outcome.Loss -> {
                    mood = Mood.Laughing
                    say(Words.victory)
                }
            }
            sound.play(if (ended.outcome == Outcome.Win) Sfx.Victory else Sfx.Undo)
        }
    }

    fun closeVerdict() {
        val ended = verdict?.ended ?: return
        verdict = null
        clearBattle()
        refresh()
        if (state.won) {
            say(Words.unmasked)
        } else if (state.lost) {
            say(Words.lost)
        } else if (ended.outcome == Outcome.Win) {
            notice = Words.PASS_WON
        }
    }

    private fun clearBattle() {
        lanes = List(LANES) { null }
        accused = null
        fightingSkill = null
        peeker = null
        unveiled = 0
    }

    // --- Après chaque action ---

    /** Joue une action du moteur, si le moment s'y prête. */
    fun perform(action: Action): Boolean = idle && play(action)

    private fun play(action: Action): Boolean {
        val happenings = session?.play(action) ?: return false
        sound.together {
            settleHands()
            refresh()
            happenings.forEach(::react)
            if (rival == Rival.Lady) tell(happenings)
        }
        return true
    }

    /** La Dame commente en une seule phrase tout ce qui vient de se passer : réponse, puis sa propre demande. */
    private fun tell(happenings: List<Happening>) {
        val parts = mutableListOf<String>()
        for (happening in happenings) {
            when (happening) {
                Happening.RoundStarted -> {
                    mood = Mood.Sly
                    parts += pick(LadyWords.round)
                }

                is Happening.Answered -> {
                    if (happening.granted) {
                        mood = Mood.Angry
                        parts += pick(LadyWords.given)
                    } else {
                        mood = Mood.Laughing
                        parts += pick(LadyWords.refused)
                    }
                }

                is Happening.LadyAsked -> {
                    parts += LadyWords.ask(happening.card)
                    parts += pick(if (happening.granted) LadyWords.took else LadyWords.missed)
                    if (happening.granted) mood = Mood.Laughing
                }

                is Happening.LadyReached -> {
                    mood = Mood.Laughing
                    parts += pick(LadyWords.reached)
                }

                Happening.LadySilenced -> {
                    mood = Mood.Angry
                    parts += pick(LadyWords.silenced)
                }

                Happening.Emptied -> {
                    mood = Mood.Angry
                    parts.clear()
                    parts += LadyWords.EMPTIED
                }

                Happening.Lost -> {
                    mood = Mood.Laughing
                    parts.clear()
                    parts += LadyWords.LOST
                }

                else -> {
                    Unit
                }
            }
        }
        if (parts.isNotEmpty()) speech = parts.joinToString(" ")
        insists = happenings.any { it is Happening.LadyAsked }
        happenings.forEach { if (it is Happening.Answered || it is Happening.LadyAsked) sound.play(if ((it as? Happening.Answered)?.granted == true) Sfx.Score else Sfx.Place) }
    }

    private fun pick(lines: List<String>) = lines.random()

    private fun settleHands() {
        held = null
        armed = null
        passArmed = false
        tip = null
        notice = null
        insists = false
        leaveTable()
    }

    private fun refresh() {
        val current = checkNotNull(session)
        val finished = current.state.over && !state.over
        state = current.state
        canUndo = current.canUndo
        if (finished) sound.play(if (state.won) Sfx.Victory else Sfx.Refused)
        persist()
    }

    private fun persist() {
        val current = checkNotNull(session)
        val ended = current.state.over && save.seed != null
        if (ended) save = if (current.state.won) save.copy(won = save.won + 1) else save.copy(lost = save.lost + 1)
        save = save.copy(seed = current.game.seed.takeIf { !current.state.over }, actions = current.encode())
        store.store(save)
        if (ended) onOver?.invoke(current.state.won)
    }

    private fun react(happening: Happening) {
        when (happening) {
            is Happening.Drawn -> {
                sound.play(Sfx.Draw)
            }

            Happening.Recycled -> {
                sound.play(Sfx.Recycle)
            }

            is Happening.Moved -> {
                if (happening.to == Spot.Home) sound.playFoundation(happening.cards.last().age * 2) else sound.play(Sfx.Place)
            }

            is Happening.SkillUsed -> {
                sound.play(Sfx.Hint)
                if (happening.who.age == ELDER && rival == Rival.Valet) {
                    mood = Mood.Angry
                    say(Words.skipped)
                }
            }

            is Happening.BattleStarted -> {
                mood = Mood.Sly
                clearBattle()
                say(Words.challenge)
                sound.play(Sfx.Deal)
            }

            Happening.ValetSkipped -> {
                mood = Mood.Angry
                say(Words.skipped)
            }

            Happening.ValetIdle -> {
                mood = Mood.Angry
                say(Words.idle)
            }

            is Happening.HostageFreed -> {
                say(Words.freed)
            }

            Happening.Unmasked -> {
                mood = Mood.Angry
                speech = Words.unmasked
            }

            Happening.Lost -> {
                mood = Mood.Laughing
                speech = Words.lost
            }

            else -> {
                Unit
            }
        }
    }

    /** Évite de répéter la dernière réplique, sauf s'il n'y en a pas d'autre. */
    private fun say(lines: List<String>) {
        speech = (lines - speech).ifEmpty { lines }.random()
    }

    private fun say(line: String) {
        speech = line
    }
}
