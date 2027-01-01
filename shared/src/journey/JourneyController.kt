package solitaire.app.journey

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.geometry.Offset
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.CancellationException
import solitaire.app.MenuItem
import solitaire.app.Sfx
import solitaire.app.Sound
import solitaire.app.families.FamilyController
import solitaire.app.families.FamilyStore
import solitaire.app.families.Gesture
import solitaire.app.families.Mood
import solitaire.app.families.Words
import solitaire.app.kit.Motion
import solitaire.app.music.Theme
import solitaire.app.music.Tune
import solitaire.engine.families.Act
import solitaire.engine.families.FamilyGame
import solitaire.engine.families.Journey
import solitaire.engine.families.Place
import solitaire.engine.families.Rival
import solitaire.engine.families.Stop
import solitaire.engine.families.Ware

/** Une ligne d'un panneau. */
class Option(
    val label: String,
    val note: String = "",
    val enabled: Boolean = true,
    val action: () -> Unit,
)

/** Un panneau posé sur la scène : une étape à jouer, son dénouement, ou la fin de l'acte. */
class Board(
    val title: String,
    val text: String,
    val options: List<Option>,
)

/** Ce que le rideau annonce. */
class Bill(
    val title: String,
    val subtitle: String,
)

/**
 * L'aventure : les règles sont dans [Journey], la mise en scène ici.
 *
 * Chaque geste change d'abord l'aventure, aussitôt sauvegardée, puis lance un numéro ([Cue]) que l'écran fait jouer.
 */
class JourneyController(
    private val store: JourneyStore,
    tables: FamilyStore,
    private val sound: Sound,
    private val motion: Motion = Motion(),
    private val leave: () -> Unit,
) {
    enum class Cue { Overture, Travel, Reopen, Sit, Duel, StandUp, GiveUp }

    private var saved = store.load()
    var journey: Journey by mutableStateOf(saved.journey ?: Journey(0))
        private set
    val show = Show()
    val table = FamilyController(tables, sound, onOver = ::tableOver) { if (cue == null) cue = Cue.StandUp }

    /** Le numéro en cours. Pendant ce temps, un clic ou une touche ne fait que l'accélérer, sauf dans une [cinematic]. */
    var cue: Cue? by mutableStateOf(null)
        private set
    private var hurried = false

    /** Une scène qui se regarde : ni clic ni touche ne la presse, seul le bouton « Passer » y met fin. */
    var cinematic by mutableStateOf(false)
        private set
    private var skipped = false
    private var pointer = Offset.Unspecified

    /** Assis à la table, ou debout dans les jardins. */
    var seated by mutableStateOf(false)
        private set
    var bill: Bill? by mutableStateOf(null)
        private set
    var says: String? by mutableStateOf(null)
        private set
    private var panelOpen by mutableStateOf(false)
    private var told: Pair<String, String>? by mutableStateOf(null)
    private var ended by mutableStateOf(false)
    var selected by mutableIntStateOf(0)
        private set

    val canResume: Boolean get() = saved.journey != null
    val waiting: Boolean get() = cue == null && !seated && !panelOpen && !ended

    /** Les réglages, ouverts par-dessus la scène. À table, ils sont avec les règles. */
    var settingsOpen by mutableStateOf(false)
        private set

    fun toggleSettings() {
        if (seated || cue != null) return
        settingsOpen = !settingsOpen
        sound.play(Sfx.Click)
    }

    /** Oublie l'aventure en cours et les compétences acquises. */
    fun forget() {
        saved = SavedJourney()
        journey = Journey(0)
        store.store(saved)
        table.forget()
    }

    /** La musique du moment. Celle de l'adversaire commence dès qu'on marche vers sa table. */
    val tune: Tune
        get() =
            when {
                seated -> table.tune
                (cue == Cue.Travel || cue == Cue.Sit || cue == Cue.Duel) && atTable -> Tune(if (journey.act.rival == Rival.Lady) Theme.Lady else Theme.Valet)
                else -> Tune(Theme.Court)
            }

    fun start(
        seed: Long = Random.nextLong(),
        act: Act = Act.Gardens,
    ) {
        journey = Journey(seed, saved.skills, act = act)
        persist()
        enter()
        show.curtain = 1f
        bill = Bill(JourneyWords.act(journey.act), JourneyWords.place(journey.act))
        cue = Cue.Overture
    }

    /** Revient là où l'on s'était arrêté. */
    fun enter() {
        // Parti pendant l'entracte : les décors ont eu le temps de changer.
        if (journey.intermission) {
            journey = journey.nextAct()
            persist()
        }
        arrive()
    }

    /** La scène plantée telle qu'est l'aventure, sans numéro en cours. */
    private fun arrive() {
        show.settle(journey)
        seated = false
        ended = false
        told = null
        bill = null
        says = null
        hurried = false
        cinematic = false
        skipped = false
        givingUp = false
        settingsOpen = false
        openPanel(journey.pending?.let { it != Stop.Table && it != Stop.Duel } == true)
    }

    // --- Le menu développeur ---

    /**
     * Change à chaque saut du menu développeur : l'écran relance alors le numéro, même si c'est le même qu'avant, et
     * abandonne celui qui se jouait.
     */
    var take by mutableIntStateOf(0)
        private set
    private var playing = 0

    /** Les endroits de l'acte [act] où le menu développeur peut poser le joueur. Chacun remplace l'aventure en cours. */
    internal fun shortcuts(act: Act): List<MenuItem> =
        buildList {
            fun add(
                label: String,
                go: () -> Unit,
            ) = add(
                MenuItem(label) {
                    interrupt()
                    show.focus = null
                    show.glimpse = null
                    go()
                    take++
                },
            )
            add("Lever du rideau") { start(act = act) }
            add("À une table") {
                jump(act, Stop.Table)
                journey.at?.let(::choose)
            }
            for (stop in listOf(Stop.Supper, Stop.Painter, Stop.Merchant, Stop.Encounter)) add(JourneyWords.name(stop)) { jump(act, stop) }
            // Sur la dernière estrade : le trône lance le duel.
            add("Devant le trône") {
                journey = Journey(Random.nextLong(), saved.skills, path = pathTo(Place.BackLeft), sprung = true, act = act)
                persist()
                enter()
            }
            // Le Valet vient de perdre son duel : on change les décors.
            if (act == Act.Gardens) {
                add("L'entracte") {
                    journey = Journey(Random.nextLong(), saved.skills, path = pathTo(Place.Throne), sprung = true)
                    persist()
                    arrive()
                    cue = Cue.StandUp
                }
            }
        }

    /** Pour la tournée du chronomètre : la table en cours se termine sur [won], sans être jouée, et l'on se lève. */
    internal fun leaveTable(won: Boolean) {
        if (!seated || cue != null) return
        tableOver(won)
        cue = Cue.StandUp
    }

    /** Coupe le numéro en cours, pour le menu développeur. Revenu plus tard, on retrouve l'aventure au repos. */
    internal fun interrupt() {
        cue = null
        hurried = false
        cinematic = false
        skipped = false
    }

    /** Arrive sur la première estrade qui porte [stop], sur une carte qui en a une. La trappe a déjà servi. */
    private fun jump(
        act: Act,
        stop: Stop,
    ) {
        val seed = generateSequence { Random.nextLong() }.take(1000).firstOrNull { Journey(it, act = act).map.containsValue(stop) } ?: return
        val fresh = Journey(seed, saved.skills, act = act)
        journey = fresh.copy(path = pathTo(Place.entries.first { fresh.stop(it) == stop }), settled = false, sprung = true)
        persist()
        enter()
    }

    /** Le chemin de l'avant-scène à [to], le long des passerelles. */
    private fun pathTo(to: Place): List<Place> {
        fun from(place: Place): List<Place>? = if (place == to) listOf(place) else place.next.firstNotNullOfOrNull { from(it) }?.let { listOf(place) + it }
        return Place.first.firstNotNullOf(::from)
    }

    private fun persist() {
        saved = saved.copy(journey = journey.takeIf { !it.over }, skills = saved.skills + journey.skills)
        store.store(saved)
    }

    private fun openPanel(open: Boolean) {
        panelOpen = open
        selected = 0
    }

    // --- Sur la carte ---

    /** Les estrades sur lesquelles on peut cliquer : les prochaines, ou la table qui attend encore. */
    val reachable: List<Place> get() =
        if (!waiting) {
            emptyList()
        } else if (atTable) {
            listOfNotNull(journey.at)
        } else {
            journey.choices
        }
    private val atTable get() = journey.pending == Stop.Table || journey.pending == Stop.Duel
    val label: (Place) -> String = { place ->
        if (place != journey.at) {
            if (journey.masked(place)) {
                JourneyWords.MASKED
            } else {
                JourneyWords.name(journey.stop(place))
            }
        } else if (table.isStarted(journey.tableSeed)) {
            JourneyWords.RESUME
        } else {
            JourneyWords.PLAY
        }
    }

    /** Les étapes dont on sait déjà quelque chose, même si l'on ne peut pas encore y aller. */
    val visible: List<Place> get() = if (!waiting) emptyList() else Place.entries.filter { it.row >= journey.row && it !in journey.path.dropLast(1) && show.lifted(it) == 1f }

    /** L'aide au bord de la scène. */
    fun about(place: Place) = if (journey.masked(place)) JourneyWords.MASKED_ABOUT else JourneyWords.about(journey.stop(place), journey.act, journey.caprice)

    /** La souris a bougé. Immobile, elle ne défait pas un choix fait au clavier. */
    fun point(
        at: Offset,
        place: Place?,
        seen: Place? = place,
    ) {
        if (at == pointer) return
        pointer = at
        show.glimpse = seen.takeIf { waiting }
        if (waiting && place != null && place in reachable) {
            show.focus = place
        } else if (show.focus != null) {
            show.focus = null
        }
    }

    /** Le doigt s'est levé : plus rien n'est désigné. */
    fun unpoint() {
        pointer = Offset.Unspecified
        show.focus = null
        show.glimpse = null
    }

    fun choose(place: Place) {
        if (place !in reachable) return
        says = null
        givingUp = false
        cue =
            if (place == journey.at) {
                if (journey.pending == Stop.Duel) Cue.Duel else Cue.Sit
            } else {
                journey = journey.go(place)
                persist()
                Cue.Travel
            }
        sound.play(Sfx.Click)
    }

    /** Une table commencée peut s'abandonner, au prix d'une bougie : certaines donnes tournent en rond. */
    val canGiveUp: Boolean get() = waiting && atTable && table.isStarted(journey.tableSeed)

    /** Le premier clic demande confirmation. */
    var givingUp by mutableStateOf(false)
        private set

    fun giveUp() {
        if (!canGiveUp) return
        sound.play(Sfx.Click)
        givingUp = !givingUp
        if (givingUp) return
        table.abandon()
        tableOver(won = false)
        cue = Cue.GiveUp
    }

    // --- Clavier et panneaux ---

    /** Gauche et droite sur la carte, haut et bas dans un panneau. */
    fun step(by: Int) {
        val options = board?.options
        if (options != null) {
            selected = generateSequence(selected) { (it + by).mod(options.size) }.drop(1).take(options.size).firstOrNull { options[it].enabled } ?: selected
        } else if (reachable.isNotEmpty()) {
            val places = reachable.sortedBy { it.site.x }
            show.focus = places[(places.indexOf(show.focus).let { if (it < 0 && by < 0) 0 else it } + by).mod(places.size)]
        } else {
            return
        }
        sound.play(Sfx.Click)
    }

    fun select(index: Int) {
        selected = index
    }

    fun confirm() {
        val options = board?.options
        when {
            cue != null -> hurry()
            options != null -> pick(selected)
            show.focus == null && reachable.size > 1 -> step(1)
            else -> (show.focus ?: reachable.singleOrNull())?.let(::choose)
        }
    }

    fun pick(index: Int) {
        val option = board?.options?.getOrNull(index) ?: return
        if (option.enabled) option.action() else sound.play(Sfx.Refused)
    }

    fun back() =
        if (settingsOpen) {
            toggleSettings()
        } else if (cue != null) {
            hurry()
        } else {
            leave()
        }

    fun hurry() {
        if (!cinematic) hurried = true
    }

    /** Saute à la fin de la cinématique. */
    fun skip() {
        if (cinematic) skipped = true
    }

    val board: Board?
        get() =
            when {
                cue != null || seated -> null
                ended -> theEnd()
                told != null -> told?.let { (title, text) -> Board(title, text, listOf(Option("Continuer", action = ::moveOn))) }
                panelOpen -> stage()
                else -> null
            }

    private fun stage(): Board? =
        when (val stop = journey.pending) {
            Stop.Supper -> {
                val full = journey.candles == Journey.CANDLES
                Board(
                    JourneyWords.name(stop),
                    if (full) JourneyWords.SUPPER_FULL else JourneyWords.SUPPER,
                    listOf(
                        Option(if (full) "Prendre l'argenterie" else "Passer à table", JourneyWords.gift(journey.supper)) {
                            conclude(journey.dine(), JourneyWords.name(stop), if (full) JourneyWords.PILFERED else JourneyWords.DINED)
                        },
                    ),
                )
            }

            Stop.Painter -> {
                Board(
                    JourneyWords.name(stop),
                    if (journey.lessons.isEmpty()) JourneyWords.PAINTER_DONE else JourneyWords.PAINTER,
                    journey.lessons
                        .map { age ->
                            Option(JourneyWords.lesson(age), Words.skill(age).substringAfter(": ").replaceFirstChar(Char::uppercase)) { conclude(journey.learn(age), JourneyWords.name(stop), JourneyWords.learned(age)) }
                        }.ifEmpty { listOf(Option("Prendre la pose", "+1 passe-droit") { conclude(journey.pose(), JourneyWords.name(stop), JourneyWords.POSED) }) },
                )
            }

            Stop.Merchant -> {
                Board(
                    JourneyWords.name(stop),
                    JourneyWords.MERCHANT,
                    Ware.entries.map { ware ->
                        val note = if (ware == Ware.Candle && journey.candles == Journey.CANDLES) "Elles brûlent déjà toutes" else "${ware.price} pièces"
                        Option(JourneyWords.ware(ware), note, journey.canBuy(ware)) {
                            journey = journey.buy(ware)
                            persist()
                            show.count(journey)
                            sound.play(Sfx.Score)
                            if (!journey.canBuy(ware)) selected = Ware.entries.size
                        }
                    } +
                        Option("Repartir") {
                            journey = journey.settle()
                            persist()
                            moveOn()
                        },
                )
            }

            Stop.Encounter -> {
                val tale = journey.tale
                Board(
                    JourneyWords.title(tale),
                    JourneyWords.story(tale),
                    tale.answers.mapIndexed { index, answer ->
                        Option(JourneyWords.answer(tale, index), JourneyWords.note(answer), journey.canAnswer(answer)) {
                            val lucky = journey.outcome(answer) == answer.good
                            conclude(journey.reply(answer), JourneyWords.title(tale), JourneyWords.ending(tale, index, lucky), lucky)
                        }
                    },
                )
            }

            else -> {
                null
            }
        }

    private fun conclude(
        next: Journey,
        title: String,
        text: String,
        happy: Boolean = true,
    ) {
        journey = next
        persist()
        show.count(journey)
        told = title to text
        selected = 0
        sound.play(if (happy) Sfx.Score else Sfx.Blow)
    }

    private fun moveOn() {
        told = null
        openPanel(false)
        cue = Cue.Reopen
        sound.play(Sfx.Click)
    }

    private fun theEnd() =
        Board(
            if (journey.won) JourneyWords.WON else JourneyWords.LOST,
            (if (journey.won) JourneyWords.WON_TEXT else JourneyWords.LOST_TEXT) + "\n\n" + JourneyWords.kept((saved.skills - FamilyGame.FIRST_SKILLS).size),
            listOf(Option("Nouvelle aventure") { start() }, Option("Menu", action = leave)),
        )

    /** Le résultat d'une table compte dès qu'il est acquis : quitter le jeu ne l'efface pas. */
    private fun tableOver(won: Boolean) {
        journey = journey.endTable(won)
        if (journey.won || journey.intermission) saved = saved.copy(acts = saved.acts + 1)
        persist()
    }

    // --- La mise en scène ---

    /** Ce que la scène joue en ce moment, pour le chronomètre d'images. */
    internal val phase: String
        get() =
            when {
                seated -> "table"
                show.change > 0f -> "changement de décor"
                show.sleeves > 0f -> "manches"
                show.unseat > 0f -> "trappe du Valet"
                show.sign > 0f -> "enseigne"
                show.peek > 0f -> "tête au rideau"
                show.dive > 0f -> "plongée"
                show.fall > 0f && show.fall < 1f -> "trappe"
                show.walking -> "marche"
                show.curtain > 0f -> "rideau"
                show.close > 0f -> "gros plan"
                else -> "scène"
            }

    /** Joue le numéro demandé. Appelé par l'écran, dont l'horloge rythme les animations. */
    suspend fun perform() {
        playing = take
        when (cue) {
            null -> return
            Cue.Overture -> overture()
            Cue.Travel -> travel()
            Cue.Reopen -> run(.45f) { show.open = it }
            Cue.Sit -> sit()
            Cue.Duel -> duel()
            Cue.StandUp -> standUp()
            Cue.GiveUp -> aftermath()
        }
        if (skipped) {
            // Une coupe franche surprendrait : on rouvre sur un fondu.
            skipped = false
            run(.5f) { show.fade = 1 - it }
        }
        hurried = false
        cinematic = false
        cue = null
    }

    /** Un clic de trop, celui qui a fermé la table par exemple, ne doit pas presser la scène. */
    private fun startCinematic() {
        cinematic = true
        hurried = false
    }

    /** Une scène qu'on passe se tait : tous ses bruits tomberaient en même temps. */
    private fun play(sfx: Sfx) {
        if (!skipped) sound.play(sfx)
    }

    /** Fait passer [set] de 0 à 1 en [seconds]. Accéléré si le joueur s'impatiente, terminé aussitôt s'il passe la scène. */
    private suspend fun run(
        seconds: Float,
        set: (Float) -> Unit,
    ) {
        var time = 0f
        var last = -1L
        while (time < seconds && !skipped) {
            withFrameNanos { now ->
                // Coupé par le menu développeur : l'écran arrête ce numéro, mais seulement après cette image.
                if (playing != take) throw CancellationException()
                // Une image en retard ne fait pas sauter l'animation.
                if (last >= 0) time += ((now - last) / 1e9f).coerceAtMost(.05f) * motion.speed * if (hurried) 7 else 1
                last = now
                // Posé avant le dessin de cette image, pas de la suivante : sans image morte au début d'un numéro, où la scène
                // se croirait au repos et garderait en images un décor qui ne servirait qu'une fois.
                set((time / seconds).coerceAtMost(1f))
            }
        }
        set(1f)
    }

    private suspend fun pause(seconds: Float) = run(seconds) {}

    /** Pour qui veut du calme : le noir se fait, [change] modifie la scène, et la lumière revient. Rien ne traverse l'écran. */
    private suspend fun fadeThrough(change: () -> Unit) {
        run(.3f) { show.fade = it }
        change()
        // La première image d'un nouveau décor est longue à dessiner : elle se fait dans le noir.
        pause(.1f)
        run(.4f) { show.fade = 1 - it }
    }

    private suspend fun overture() {
        startCinematic()
        play(Sfx.Knocks)
        pause(1.5f)
        peekThrough()
        says = host.welcome.random()
        lift()
        pause(1.4f)
        warn()
    }

    private val host get() = JourneyWords.host(journey.act)

    /** Avant le lever du rideau, le Valet passe la tête pour voir à qui il a affaire. */
    private suspend fun peekThrough() {
        play(Sfx.Recycle)
        run(.5f) { show.peek = backOut(it) }
        show.gesture(Gesture.LookAround)
        pause(1.35f)
        show.gesture(Gesture.Sly)
        says = host.peek.random()
        pause(2.6f)
        says = null
        play(Sfx.Undo)
        run(.28f) { show.peek = 1 - it * it }
        show.peek = 0f
        pause(.35f)
    }

    private suspend fun travel() {
        show.focus = null
        show.glimpse = null
        show.path = journey.path
        show.walk = 0f
        show.reveal = 0f
        show.open = 0f
        show.plant = 0f
        show.mood = Mood.Sly
        var foot = 0
        run(1.9f) {
            show.walk = it
            val next = (it * 52 / PI).toInt()
            if (next != foot && next % 2 == 0) play(Sfx.Step)
            foot = next
        }
        if (show.row == 1) {
            play(Sfx.Recycle)
            run(.6f) { show.reveal = smooth(it) }
        } else {
            show.reveal = 1f
        }
        when {
            journey.trapped -> {
                trap()
            }

            journey.pending == Stop.Table -> {
                pause(.2f)
                sit()
            }

            journey.pending == Stop.Duel -> {
                duel()
            }

            else -> {
                openPanel(true)
            }
        }
    }

    /** Première surprise : le sol s'ouvre, et le villageois a le temps de nous regarder avant de tomber. */
    private suspend fun trap() {
        show.mood = Mood.Laughing
        play(Sfx.Refused)
        run(2.2f) {
            if (it > .12f && says == null) says = JourneyWords.TRAP
            if (it > .62f && show.fall <= .62f) play(Sfx.Fall)
            show.fall = it
        }
        sit()
    }

    /** On ne change pas d'écran, on s'approche : le tapis de la table devient le plateau de jeu. */
    private suspend fun sit() {
        show.focus = null
        if (motion.calm) {
            return fadeThrough {
                show.dive = 1f
                says = null
                takeSeat()
            }
        }
        run(1.15f) { show.dive = it }
        says = null
        takeSeat()
    }

    private fun takeSeat() {
        seated = true
        table.sit(journey.tableSeed, journey.table)
    }

    private suspend fun duel() {
        show.focus = null
        says = host.duelCall
        pause(1.2f)
        bill = Bill(JourneyWords.DUEL, host.duelName)
        drop()
        says = null
        pause(1.5f)
        show.dive = 1f
        takeSeat()
        // La première image de la table est longue à dessiner : qu'elle passe avant que le rideau bouge.
        pause(.15f)
        lift()
    }

    private suspend fun standUp() {
        if (journey.won) return finish()
        if (journey.intermission) return intermission()
        show.fall = 0f
        show.plant = 0f
        show.path = journey.path
        show.mood =
            if (show.candles > journey.candles) {
                Mood.Laughing
            } else if (journey.coins > show.coins) {
                Mood.Angry
            } else {
                Mood.Sly
            }
        rise()
        aftermath()
    }

    /** De la table à la scène : la caméra remonte. */
    private suspend fun rise() {
        if (motion.calm) {
            return fadeThrough {
                show.dive = 0f
                seated = false
            }
        }
        show.dive = 1f
        seated = false
        run(.95f) { show.dive = 1 - it }
    }

    /** Les conséquences d'une table, vues depuis les jardins : une bougie s'éteint, ou un drapeau se plante. */
    private suspend fun aftermath() {
        val lost = show.candles > journey.candles
        val won = journey.coins > show.coins
        if (lost) {
            show.mood = Mood.Laughing
            says = host.taken.random()
            show.smoke = 0f
            show.candles--
            play(Sfx.Blow)
            run(1.2f) { show.smoke = it }
        } else if (won) {
            says = host.conceded
            if (journey.at?.let(journey::stop) == Stop.Table) {
                says = host.beaten.random()
                play(Sfx.Place)
                run(.7f) { show.plant = it }
            }
        }
        show.count(journey)
        when {
            journey.lost -> {
                finish()
            }

            journey.pending != null && !atTable -> {
                // Remonté de la trappe : le temps de lire la réplique, puis l'étape prévue.
                pause(1.6f)
                says = null
                openPanel(true)
            }

            journey.choices.isNotEmpty() -> {
                run(.4f) { show.open = it }
            }
        }
    }

    /**
     * L'entracte, en un seul plan et sans rideau : la trappe du Valet se retourne contre lui, on change les décors à
     * vue pendant que le villageois traverse la scène sur un nuage, et la Dame ouvre le rideau de sa loge.
     */
    private suspend fun intermission() {
        startCinematic()
        show.staging = true
        show.path = journey.path
        show.fall = 0f
        show.open = 0f
        show.mood = Mood.Angry
        show.count(journey)
        rise()
        dethrone()
        changeScenery()
        raiseSign()
        receive()
        show.staging = false
        warn()
    }

    /** Le gros plan sur le trône, de 0 à 1. */
    private fun approach(close: Float) {
        if (!motion.calm) show.close = close
    }

    /** Le Valet s'accroche à son fauteuil. Il oublie qui a fait installer la trappe. */
    private suspend fun dethrone() {
        says = JourneyWords.DETHRONED.random()
        run(1f) { approach(smooth(it)) }
        pause(1.9f)
        says = null
        show.mood = Mood.Sly
        play(Sfx.Refused)
        run(2.5f) {
            if (it > .14f && says == null) says = JourneyWords.OWN_TRAP
            if (it > .62f && show.unseat <= .62f) play(Sfx.Fall)
            show.unseat = it
        }
        says = null
        play(Sfx.Thud)
        run(1.7f) {
            show.sleeves = it
            if (it > .55f) says = JourneyWords.BELOW
        }
        show.sleeves = 0f
        pause(1.5f)
        says = null
    }

    /** Un coup de sifflet, et tout bouge. Quand la scène est nue, l'aventure passe à l'acte suivant. */
    private suspend fun changeScenery() {
        if (motion.calm) {
            play(Sfx.Whistle)
            return fadeThrough {
                if (journey.intermission) stageNextAct()
            }
        }
        val cues = ArrayDeque(MACHINES)
        run(9f) {
            show.close = 1 - smooth(it / .07f)
            show.change = it
            if (it >= Machinery.EMPTY && journey.intermission) stageNextAct()
            while (cues.isNotEmpty() && cues.first().first <= it) play(cues.removeFirst().second)
        }
        show.change = 0f
    }

    private fun stageNextAct() {
        journey = journey.nextAct()
        persist()
        show.dress(journey)
        show.plant = 0f
        show.veil = 1f
    }

    /** L'enseigne de l'acte descend d'un cran à chacun des trois coups, se balance, puis repart d'un trait. */
    private suspend fun raiseSign() {
        play(Sfx.Knocks)
        val beats = listOf(0f, .42f, .84f)
        run(2.6f) {
            val time = it * 2.6f
            show.sign = beats.sumOf { beat -> backOut(during(time, beat, beat + .3f)).toDouble() }.toFloat() / 3
            val since = time - (beats.lastOrNull { beat -> beat <= time } ?: 0f)
            show.swing = if (motion.calm) 0f else 2.6f * sin(since * 7) * (1 - during(since, 0f, 2f))
        }
        play(Sfx.Undo)
        run(.6f) { show.sign = 1 - it * it * (2.7f * it - 1.7f) }
        show.sign = 0f
        show.swing = 0f
    }

    /** La Dame passe la tête par le rideau de sa loge, nous jauge, puis l'ouvre en grand. */
    private suspend fun receive() {
        run(1f) { approach(smooth(it)) }
        peekThrough()
        play(Sfx.Deal)
        run(.8f) { show.veil = 1 - smooth(it) }
        says = host.welcome.random()
        show.gesture(Gesture.Nod)
        pause(1.6f)
        run(1.1f) { approach(1 - smooth(it)) }
        run(.4f) { show.open = it }
    }

    /** Le maître des lieux annonce son caprice, pour qu'on ait tout l'acte pour s'y préparer. */
    private suspend fun warn() {
        pause(1.2f)
        if (journey.maskedRow != null) {
            says = JourneyWords.MASKS_WARNING
            pause(3.4f)
        }
        says = JourneyWords.warning(journey.caprice)
        show.gesture(Gesture.Sly)
    }

    /** Fin de l'aventure. Si elle est perdue, le rideau tombe sur le villageois. */
    private suspend fun finish() {
        bill = null
        if (journey.lost) {
            says = null
            run(.7f) { show.blackout = it }
            pause(1f)
        }
        drop()
        show.dive = 0f
        show.fall = 0f
        pause(.4f)
        if (journey.won) play(Sfx.Victory)
        seated = false
        ended = true
        selected = 0
    }

    /** Le rideau tombe de tout son poids, rebondit deux fois et soulève la poussière. */
    private suspend fun drop() {
        if (motion.calm) {
            play(Sfx.Thud)
            return fadeThrough { show.curtain = 1f }
        }
        run(.5f) { show.curtain = it * it }
        play(Sfx.Thud)
        run(1f) {
            show.curtain = 1 - .075f * abs(sin(3 * PI.toFloat() * it)) * (1 - it) * (1 - it)
            show.shake = if (motion.calm) 0f else 1 - it
        }
    }

    private suspend fun lift() {
        play(Sfx.Deal)
        if (motion.calm) {
            return fadeThrough {
                show.curtain = 0f
                bill = null
            }
        }
        run(1.15f) {
            show.curtain = 1 - smooth(it)
            if (it > .3f) bill = null
        }
    }
}

/** Ce qu'on entend pendant le changement de décor, et quand. */
private val MACHINES =
    listOf(
        0f to Sfx.Whistle,
        .04f to Sfx.Recycle,
        .08f to Sfx.Winch,
        .17f to Sfx.Winch,
        .25f to Sfx.Winch,
        .33f to Sfx.Winch,
        .41f to Sfx.Winch,
        .46f to Sfx.Thud,
        .5f to Sfx.Whistle,
        .54f to Sfx.Winch,
        .61f to Sfx.Winch,
        .67f to Sfx.Thud,
        .71f to Sfx.Place,
        .75f to Sfx.Place,
        .79f to Sfx.Place,
        .83f to Sfx.Place,
        .87f to Sfx.Winch,
        .96f to Sfx.Score,
    )

/** Dépasse un peu son but avant d'y revenir, comme un diable qui sort de sa boîte. */
internal fun backOut(t: Float): Float {
    val u = t - 1
    return 1 + 2.7f * u * u * u + 1.7f * u * u
}
