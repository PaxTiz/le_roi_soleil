package solitaire.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import kotlinx.coroutines.delay
import solitaire.app.art.Palette
import solitaire.app.board.BoardLayout
import solitaire.app.board.HintMark
import solitaire.app.board.Stage
import solitaire.app.collection.CollectionController
import solitaire.app.families.FamilyController
import solitaire.app.families.FamilyStore
import solitaire.app.journey.JourneyController
import solitaire.app.journey.JourneyStore
import solitaire.app.journey.JourneyWords
import solitaire.app.kit.PaneScroll
import solitaire.app.kit.Setting
import solitaire.app.music.Theme
import solitaire.app.music.Tune
import solitaire.engine.Card
import solitaire.engine.Event
import solitaire.engine.Game
import solitaire.engine.GameState
import solitaire.engine.Klondike
import solitaire.engine.Move
import solitaire.engine.Pile
import solitaire.engine.ScoredEvent
import solitaire.engine.Session
import solitaire.engine.families.Act
import solitaire.engine.families.Rival
import kotlin.random.Random

/** [Menu] montre les six cartes ; les quatre écrans suivants, ce que propose l'une d'elles. */
enum class Screen { Intro, Menu, Rival, Adventure, Table, Classic, Settings, Game, Families, Journey, Collection }

enum class Dialog { NewGame, Settings, Victory }

/** Une ligne de menu. La même liste sert à l'affichage, à la souris et au clavier. [cards] : les cartes qui l'illustrent, si elle en a. */
class MenuItem(val label: String, val note: String = "", val cards: Int = 0, val action: () -> Unit)

/** Un volume, de 1 à 100, qu'on peut couper sans l'oublier. */
private class Fader(volume: Int, on: Boolean) {
    var volume by mutableStateOf(volume)
        private set
    var on by mutableStateOf(on)
        private set

    /** Là où en est le curseur, tant qu'on ne l'a pas lâché. */
    private var sliding: Int? by mutableStateOf(null)

    /** Ce que montre le curseur : zéro quand c'est coupé. */
    val level: Int get() = sliding ?: if (on) volume else 0

    fun slide(to: Int) {
        sliding = to
    }

    /** Le curseur est lâché. À zéro, c'est coupé, et l'ancien volume reste gardé. Faux s'il n'avait pas bougé. */
    fun settle(): Boolean {
        val chosen = sliding ?: return false
        sliding = null
        on = chosen > 0
        if (on) volume = chosen
        return true
    }

    fun toggle() {
        on = !on
    }
}

/** Cartes saisies par le joueur. */
class Grab(val pile: Pile, val cards: List<Card>)

/** Relie les gestes du joueur au moteur, puis le résultat à la scène, aux sons et à la sauvegarde. */
/**
 * [quit] : quitter le jeu, là où une application se quitte d'elle-même ; ailleurs, le menu n'a pas de carte « Quitter ».
 * [keyboard] : l'appareil a un clavier ; sans lui, aucun raccourci n'est affiché. [intro] : commencer par l'écran de lancement.
 */
class GameController(
    private val saves: SaveStore,
    val sound: Sound,
    private val quit: (() -> Unit)? = null,
    val keyboard: Boolean = false,
    intro: Boolean = false,
) {
    private var save = saves.load()
    private val restored = save.restore()
    private var session = restored ?: Session(gameFor(save.drawCount), Random.nextLong())

    /** Faux tant que [session] n'est qu'une donne d'attente que le joueur n'a jamais demandée. */
    private var started by mutableStateOf(restored != null)

    /** Une table seule contre le Valet, hors de l'aventure. */
    val families = FamilyController(FamilyStore(saves.sibling("valet.properties")), sound) { open(Screen.Menu, Screen.Table) }

    /** L'aventure : la carte et ses étapes. */
    val journey = JourneyController(JourneyStore(saves.sibling("aventure.properties")), FamilyStore(saves.sibling("aventure-table.properties")), sound) { open(Screen.Menu, Screen.Adventure) }

    /** Toutes les cartes du jeu, à regarder de près. */
    val collection = CollectionController(sound) { open(Screen.Menu, Screen.Collection) }

    val stage = Stage()
    var layout: BoardLayout? = null
        private set

    var state: GameState by mutableStateOf(session.state)
        private set
    var canUndo by mutableStateOf(session.canUndo)
        private set
    var record by mutableStateOf(save.record)
        private set
    var newRecord by mutableStateOf(false)
        private set
    var screen by mutableStateOf(if (intro) Screen.Intro else Screen.Menu)
        private set
    var dialog: Dialog? by mutableStateOf(null)
        private set

    /** Les panneaux ouverts, à faire défiler au clavier. */
    val panes = PaneScroll()

    /** Le volume général, puis celui de la musique et celui des bruitages, qui s'y ajoutent. */
    private val general = Fader(save.volume, save.sound)
    private val music = Fader(save.music, save.musicOn)
    private val effects = Fader(save.effects, save.effectsOn)
    val soundOn: Boolean get() = general.on

    /** Ce que montre le curseur du volume général : zéro quand le son est coupé. */
    val level: Int get() = general.level

    /** La musique du moment : celle de l'adversaire quand on est à sa table, celle de la cour partout ailleurs. */
    val tune: Tune?
        get() = when {
            screen == Screen.Intro -> null
            screen == Screen.Families -> families.tune
            screen == Screen.Journey -> journey.tune
            else -> Tune(Theme.Court)
        }

    /** Les coups qui finiraient la partie tout seuls, quand c'est possible. */
    var finishPlan: List<Move>? by mutableStateOf(session.game.autoFinish(session.state))
        private set
    var finishing by mutableStateOf(false)
        private set

    val drawCount: Int get() = session.game.rules.drawCount
    val canDraw: Boolean get() = session.game.isLegal(state, Move.Draw)
    val canResume: Boolean get() = started && !game.rules.isWon(state)
    private val game: Game get() = session.game
    private val interactive get() = screen == Screen.Game && dialog == null && !finishing && !session.isWon && stage.dragged.isEmpty()

    init {
        applySound()
    }

    /** Tous les réglages, au menu comme en pleine partie. */
    val settings: List<Setting> = listOf(
        slider("Volume", "Tout le théâtre d'un coup." + if (keyboard) " S\u00A0:\u00A0couper le son." else "", general),
        slider("Musique", "L'orchestre, caché sous la scène. Il entend tout.", music),
        slider("Bruitages", "Les cartes, les voix et le cor de chasse.", effects),
    )

    private fun slider(label: String, note: String, fader: Fader) =
        Setting.Slider(label, note, { fader.level }, { fader.slide(it); applySound() }, { if (fader.settle()) soundChanged() }, { fader.toggle(); soundChanged() })

    // --- Menus ---

    /** Les cartes du menu principal : six, ou cinq sans « Quitter ». */
    val cards: List<MenuItem>
        get() = listOfNotNull(
            MenuItem("L'aventure", if (!journey.canResume) "Bats le Valet, puis la Dame. Ils ont promis de ne pas tricher."
            else if (journey.journey.act == Act.Salons) "La Dame t'attend. Elle a eu le temps de relire son carnet." else "Le Valet t'attend. Il a eu le temps de préparer ses manches.") {
                if (journey.canResume) open(Screen.Adventure) else startJourney()
            },
            MenuItem("Une table", "Une seule partie, contre le Valet ou la Dame, sans aventure.") { open(Screen.Table) },
            MenuItem("Le classique", "Le solitaire que tout le monde connaît. Personne n'y triche, c'est triste.") { open(Screen.Classic) },
            MenuItem("La collection", "Les vingt-quatre cartes, à regarder de près. Le Valet n'y a pas accès.") { collection.enter(); open(Screen.Collection) },
            MenuItem("Réglages", "Le cor de chasse joue très fort, et il en est fier.") { open(Screen.Settings) },
            quit?.let { MenuItem("Quitter", "La sortie des artistes. Ta partie est gardée.", action = it) },
        )

    /** Les façons de jouer au classique, au menu comme en cours de partie. */
    val deals = listOf(
        MenuItem("Pioche 1", "Une carte à la fois, tranquille.", 1) { startNewGame(1) },
        MenuItem("Pioche 3", "Trois cartes à la fois, corsé.", 3) { startNewGame(3) },
    )

    val menu: List<MenuItem>
        get() = when (screen) {
            Screen.Menu -> cards
            Screen.Adventure -> listOf(
                MenuItem("Reprendre l'aventure", journey.journey.let { "Bougies : ${it.candles}. Pièces : ${it.coins}." }) { journey.enter(); screen = Screen.Journey },
                MenuItem("Nouvelle aventure", "Celle en cours sera perdue, mais pas tes compétences.", action = ::startJourney),
            )
            Screen.Table -> rivals
            Screen.Rival -> listOfNotNull(
                MenuItem("Reprendre la table", if (tableRival == Rival.Lady) "Les cartes n'ont pas bougé. Sa mémoire non plus." else "Les cartes n'ont pas bougé. Le Valet, on ne sait pas.") {
                    families.enter(); screen = Screen.Families
                }.takeIf { families.canResume && families.rival == tableRival },
                MenuItem("Table découverte", "Deux compétences : l'enfant et le parent.") { families.start(allSkills = false, rival = tableRival); screen = Screen.Families },
                MenuItem("Table complète", "Les six compétences.") { families.start(allSkills = true, rival = tableRival); screen = Screen.Families },
            )
            Screen.Classic -> listOfNotNull(
                MenuItem("Reprendre", "Score : ${state.score}.", action = ::resume).takeIf { canResume },
            ) + deals
            Screen.Settings -> settings.map { MenuItem(it.label, it.note, action = it.press) }
            Screen.Intro, Screen.Game, Screen.Families, Screen.Journey, Screen.Collection -> emptyList()
        }
    var menuIndex by mutableStateOf(0)
        private set

    /** Les adversaires d'« Une table », une carte chacun. */
    val rivals: List<MenuItem>
        get() = listOf(
            MenuItem("Le Valet", "Il joue à la bataille, et il triche. Pas beaucoup, mais tout le temps.") { chooseRival(Rival.Valet) },
            MenuItem("La Dame", "Elle joue aux 7 familles, cache cinq cartes et retient tout.") { chooseRival(Rival.Lady) },
        )

    /** L'adversaire choisi dans « Une table ». */
    var tableRival by mutableStateOf(Rival.Valet)
        private set

    private fun chooseRival(rival: Rival) {
        tableRival = rival
        screen = Screen.Rival
        menuIndex = 0
        sound.play(Sfx.Click)
    }

    // --- Le menu développeur ---

    /** Le menu développeur est ouvert, par-dessus le jeu. Jamais sans [DEV]. */
    var devOpen by mutableStateOf(false)
        private set

    /** Ouvre ou ferme le menu développeur. Faux sans [DEV] : la touche n'a rien fait. */
    fun toggleDev(): Boolean {
        if (!DEV) return false
        devOpen = !devOpen
        return true
    }

    /** Les colonnes du menu développeur : où l'on peut aller, de n'importe où, en coupant ce qui se joue. */
    val devShortcuts: List<Pair<String, List<MenuItem>>> get() = if (DEV) shortcuts else emptyList()

    /** Ce que propose le menu développeur, et ce dont se sert la tournée du chronomètre. */
    internal val shortcuts: List<Pair<String, List<MenuItem>>>
        get() = Act.entries.map { act ->
            JourneyWords.act(act) to journey.shortcuts(act).map { go(it) { screen = Screen.Journey } }
        } + ("Ailleurs" to listOf(
            go("Le menu") { open(Screen.Menu) },
            go("Contre le Valet") { families.start(allSkills = true, rival = Rival.Valet); screen = Screen.Families },
            go("Contre la Dame") { families.start(allSkills = true, rival = Rival.Lady); screen = Screen.Families },
            go("Le classique") { startNewGame(drawCount) },
            go("La collection") { collection.enter(); screen = Screen.Collection },
            go("Le lancement") { screen = Screen.Intro },
        ))

    private fun go(label: String, then: () -> Unit) = go(MenuItem(label) {}, then)

    /** [item], puis [then], le menu développeur refermé et la boîte de dialogue en cours oubliée. */
    private fun go(item: MenuItem, then: () -> Unit) = MenuItem(item.label, item.note) {
        devOpen = false
        dialog = null
        journey.interrupt()
        item.action()
        then()
        menuIndex = 0
    }

    private fun startJourney() {
        journey.start()
        screen = Screen.Journey
    }

    fun selectMenu(index: Int) {
        menuIndex = index
    }

    fun moveMenu(step: Int) {
        if (dialog != null || menu.isEmpty()) return
        menuIndex = (menuIndex + step).mod(menu.size)
        sound.play(Sfx.Click)
    }

    fun activateMenu() {
        if (dialog == null) menu.getOrNull(menuIndex)?.action?.invoke()
    }

    /** [from] : l'écran d'où l'on revient, dont la carte reste choisie. */
    private fun open(next: Screen, from: Screen? = null) {
        screen = next
        menuIndex = if (from == null) 0 else CARDS.indexOf(from).coerceAtLeast(0)
        sound.play(Sfx.Click)
    }

    fun resume() {
        if (!canResume) return
        screen = Screen.Game
        layout?.let(stage::dealIn)
        sound.play(Sfx.Deal)
    }

    /** Quitte la table sans rien perdre : la partie se reprend depuis le menu. */
    fun openMenu() {
        if (finishing || stage.dragged.isNotEmpty()) return
        dialog = null
        open(Screen.Menu, if (screen == Screen.Game) Screen.Classic else screen)
    }

    /** L'écran de lancement est fini, ou passé : place au menu. */
    fun endIntro() {
        if (screen == Screen.Intro) screen = Screen.Menu
    }

    /** Échap : ferme ce qui est ouvert, sinon remonte d'un cran. */
    fun back() = when {
        dialog == Dialog.NewGame || dialog == Dialog.Settings -> closeDialog()
        screen == Screen.Rival -> {
            screen = Screen.Table
            menuIndex = tableRival.ordinal
            sound.play(Sfx.Click)
        }
        dialog == null && screen != Screen.Menu -> openMenu()
        else -> Unit
    }

    fun resize(width: Int, height: Int) {
        val current = layout
        if (current?.width == width && current.height == height) return
        val next = layoutFor(width, height)
        layout = next
        if (current == null && screen == Screen.Game) stage.dealIn(next) else stage.sync(next, animate = false)
    }

    private fun layoutFor(width: Int, height: Int) = BoardLayout(state, width, height, fanWaste = drawCount > 1)

    // --- Gestes sur la table ---

    /** Bouton enfoncé : agit tout de suite sur la pioche, sinon renvoie les cartes saisies. */
    fun press(point: Offset): Grab? {
        if (!interactive) return null
        val (pile, index) = layout?.hit(point) ?: return null
        if (pile == Pile.Stock) {
            draw()
            return null
        }
        val cards = state[pile].drop(index ?: return null)
        if (session.game.canPickUp(state, pile, cards.size)) return Grab(pile, cards)
        refuse(cards.take(1))
        return null
    }

    fun tap(grab: Grab) {
        val move = session.game.bestTransfer(state, grab.pile, grab.cards.size)
        if (move == null) refuse(grab.cards) else play(move)
    }

    fun dropTargets(grab: Grab): List<Pile> =
        state.piles.keys.filter { session.game.isLegal(state, Move.Transfer(grab.pile, it, grab.cards.size)) }

    fun drop(grab: Grab) {
        val layout = layout ?: return
        val held = Rect(stage.dragged.firstOrNull()?.position ?: return, BoardLayout.CARD_SIZE)
        val move = layout.piles
            .map { it to layout.dropArea(it).intersect(held) }
            .filter { (_, overlap) -> overlap.width > 0 && overlap.height > 0 }
            .sortedByDescending { (_, overlap) -> overlap.width * overlap.height }
            .map { (pile, _) -> Move.Transfer(grab.pile, pile, grab.cards.size) }
            .firstOrNull { session.game.isLegal(state, it) }
        if (move != null) play(move)
    }

    fun hover(point: Offset) {
        val (pile, index) = layout?.takeIf { interactive }?.hit(point) ?: return stage.hover(emptyList())
        val cards = if (index == null) emptyList() else state[pile].drop(index)
        val grabbable = pile == Pile.Stock || session.game.canPickUp(state, pile, cards.size)
        stage.hover(if (grabbable) cards else emptyList())
    }

    /** Un doigt reste posé : les cartes qu'il prendrait se soulèvent, et les piles où elles vont s'éclairent. Faux s'il n'en prendrait pas. */
    fun consult(point: Offset): Boolean {
        val (pile, index) = layout?.takeIf { interactive }?.hit(point) ?: return false
        if (pile == Pile.Stock || index == null) return false
        val cards = state[pile].drop(index)
        if (!session.game.canPickUp(state, pile, cards.size)) return false
        stage.hover(cards, dropTargets(Grab(pile, cards)))
        return true
    }

    private fun refuse(cards: List<Card>) {
        stage.refuse(cards)
        sound.play(Sfx.Refused)
    }

    // --- Commandes ---

    fun draw() {
        if (interactive) play(Move.Draw)
    }

    fun undo() {
        if (!interactive || !session.undo()) return
        sound.play(Sfx.Undo)
        refresh()
    }

    fun hint() {
        if (!interactive) return
        val move = session.game.hint(state)
        if (move == null) sound.play(Sfx.Refused) else {
            stage.hint = HintMark(move)
            stage.wake()
            sound.play(Sfx.Hint)
        }
        noHint = move == null
    }

    /** Vrai quand le dernier indice demandé n'a rien trouvé, jusqu'au coup suivant. */
    var noHint by mutableStateOf(false)
        private set

    suspend fun finish() {
        val plan = finishPlan ?: return
        if (!interactive) return
        finishing = true
        try {
            for (move in plan) {
                play(move)
                delay(if (move == Move.Draw) 30 else 85)
            }
        } finally {
            finishing = false
        }
    }

    fun startNewGame(drawCount: Int) = start(Session(gameFor(drawCount), Random.nextLong()))
    fun replayDeal() = start(Session(session.game, session.seed))

    private fun start(next: Session) {
        session = next
        started = true
        screen = Screen.Game
        dialog = null
        newRecord = false
        refresh(deal = true)
        sound.play(Sfx.Deal)
    }

    fun openNewGame() = openDialog(Dialog.NewGame)

    /** Les réglages, sans quitter la partie. */
    fun openSettings() = openDialog(Dialog.Settings)

    private fun openDialog(next: Dialog) {
        if (screen != Screen.Game || dialog != null || finishing || stage.dragged.isNotEmpty()) return
        dialog = next
        sound.play(Sfx.Click)
    }

    fun closeDialog() {
        if (dialog != Dialog.Victory) dialog = null
    }

    fun toggleSound() {
        general.toggle()
        soundChanged()
    }

    /** Le curseur est lâché : on entend aussitôt le volume choisi. */
    private fun soundChanged() {
        applySound()
        sound.play(Sfx.Click)
        persist()
    }

    /** La musique suit le curseur pendant qu'il glisse. */
    private fun applySound() = sound.level(effects = general.level * effects.level / 10_000f, music = general.level * music.level / 10_000f)

    /** Au clavier, règle d'un cran le curseur désigné dans les réglages. Faux s'il n'y a rien à régler. */
    fun nudge(step: Int): Boolean {
        val slider = settings.getOrNull(menuIndex) as? Setting.Slider
        if (screen != Screen.Settings || slider == null) return false
        slider.slide((slider.value + step * 5).coerceIn(0, 100))
        slider.settle()
        return true
    }

    // --- Après chaque coup ---

    private fun play(move: Move) {
        val events = session.play(move) ?: return
        refresh()
        sound.together { events.forEach(::react) }
    }

    private fun refresh(deal: Boolean = false) {
        state = session.state
        canUndo = session.canUndo
        finishPlan = session.game.autoFinish(state)
        noHint = false
        stage.hint = null
        layout?.let { old ->
            val next = layoutFor(old.width, old.height)
            layout = next
            if (deal) stage.dealIn(next) else stage.sync(next)
        }
        persist()
    }

    private fun react(scored: ScoredEvent) {
        val layout = layout ?: return
        when (val event = scored.event) {
            is Event.Drawn -> sound.play(Sfx.Draw)
            Event.Recycled -> sound.play(Sfx.Recycle)
            is Event.Moved -> {
                val at = layout.dropArea(event.to).topLeft
                if (event.to is Pile.Foundation) {
                    stage.burst(at, if (event.cards.last().suit.isRed) Palette.Red else Palette.Cyan)
                    sound.playFoundation(event.cards.last().rank)
                } else sound.play(Sfx.Place)
                if (scored.points != 0) stage.popup(scored.points, at)
            }
            is Event.Revealed -> if (scored.points != 0) stage.popup(scored.points, layout.dropArea(event.pile).topLeft)
            Event.Won -> win()
        }
    }

    private fun win() {
        newRecord = state.score > record
        if (newRecord) record = state.score
        persist()
        stage.celebrate()
        sound.play(Sfx.Victory)
        dialog = Dialog.Victory
    }

    private fun persist() {
        save = SavedGame(session.seed.takeIf { started }, drawCount, session.encodeMoves(), record, general.on, general.volume, music.on, music.volume, effects.on, effects.volume)
        saves.store(save)
    }
}

/** Les écrans qu'ouvrent les cartes du menu, à la place de chaque carte. */
val CARDS = listOf(Screen.Adventure, Screen.Table, Screen.Classic, Screen.Collection, Screen.Settings)

fun gameFor(drawCount: Int) = Game(Klondike(drawCount))

private fun SavedGame.restore(): Session? = seed?.let { Session.restore(gameFor(drawCount), it, moves) }
