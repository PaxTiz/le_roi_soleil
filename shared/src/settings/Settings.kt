package solitaire.app.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import kotlin.math.abs
import solitaire.app.GameWindow
import solitaire.app.Hardware
import solitaire.app.SaveFile
import solitaire.app.Sfx
import solitaire.app.Sound
import solitaire.app.kit.Handheld
import solitaire.app.kit.Motion
import solitaire.app.kit.Page
import solitaire.app.kit.Setting

/** Un volume, de 1 à 100, qu'on peut couper sans l'oublier. */
class Fader(
    volume: Int,
    on: Boolean,
) {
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

/** Les onglets des réglages. */
enum class SettingsTab(
    val label: String,
) {
    Display("Affichage"),
    Sound("Son"),
    Keys("Commandes"),
    Other("Autre"),
}

/**
 * Tous les réglages, au menu comme en pleine partie : leur valeur, leur sauvegarde, et ce que le panneau en montre.
 *
 * Une ligne n'existe que là où elle sert : [window] n'est là que sur ordinateur, [keyboard] dit s'il y a un clavier, et
 * [Hardware] ce que sait faire l'appareil. [erase] efface ce que le joueur a fait ; [atMenu], le seul endroit où c'est proposé.
 */
class Settings(
    file: SaveFile,
    old: SaveFile,
    private val sound: Sound,
    private val window: GameWindow?,
    private val keyboard: Boolean,
    private val atMenu: () -> Boolean,
    private val erase: () -> Unit,
) {
    private val store = SettingsStore(file, old)
    private val saved = store.load()

    // Le volume général, puis les autres, qui s'y ajoutent.
    val general = Fader(saved.volume, saved.sound)
    val music = Fader(saved.music, saved.musicOn)
    val effects = Fader(saved.effects, saved.effectsOn)
    val voices = Fader(saved.voices, saved.voicesOn)

    /** La musique se tait quand une autre fenêtre passe devant. */
    var quietBehind by mutableStateOf(saved.quietBehind)
        private set
    var scale by mutableStateOf(saved.scale)
        private set

    /** Rien ne bouge tant que rien ne se passe. */
    var thrifty by mutableStateOf(saved.thrifty)
        private set
    var speed by mutableStateOf(saved.speed)
        private set
    var vibrations by mutableStateOf(saved.vibrations)
        private set

    /** La marge des tables, son personnage et ses boutons, se tient à droite. */
    var rightSide by mutableStateOf(saved.rightSide)
        private set
    val keys = Keys(saved.keys)
    val motion = Motion()
    private var calm = saved.calm

    private var width = saved.width
    private var height = saved.height

    /** Les tailles de fenêtre qui tiennent sur cet écran. */
    private val sizes get() = SIZES.filter { (wide, high) -> window == null || (wide <= window.mostWidth && high <= window.mostHeight) }.ifEmpty { SIZES.take(1) }

    /** La fenêtre telle qu'on l'a laissée : sa taille, ou la plus proche de celles qu'on propose, et si elle couvrait l'écran. */
    val size: Pair<Int, Int> get() = nearest(width)

    /** À quelques pixels près : Windows, Linux et macOS ne comptent pas de même les bords d'une fenêtre. */
    private fun nearest(width: Int) = sizes.minBy { abs(it.first - width) }

    var full = saved.full
        private set

    init {
        motion.speed = speed.factor
        motion.calm = calm ?: Hardware.calm
        applySound()
        sound.vibrates = vibrations && Hardware.vibrates
        // Les volumes rangés ailleurs autrefois sont recopiés ici avant que leur ancien fichier ne soit réécrit.
        persist()
    }

    /** De combien grossissent les textes, en plus de ce que fait déjà un téléphone. */
    fun grown(handheld: Handheld?): Float = if (handheld == null) scale.desktop else scale.phone

    // --- Ce que montre le panneau ---

    /** Les règles de la table ont le premier onglet, quand les réglages s'ouvrent depuis une table. */
    private var withRules by mutableStateOf(false)
    private var tab by mutableIntStateOf(0)

    /** Le panneau est à l'écran : c'est lui qui reçoit le clavier. */
    var shown by mutableStateOf(false)
        private set

    /** La ligne que désignent la souris ou le clavier. */
    var index by mutableIntStateOf(0)
        private set

    /** Ce qui s'est ouvert depuis une ligne, l'un sur l'autre. */
    private var pages by mutableStateOf(emptyList<Page>())
    val page: Page? get() = pages.lastOrNull()

    /** La commande qui attend sa nouvelle touche. */
    var listening: Command? by mutableStateOf(null)
        private set

    private val tabs: List<SettingsTab> = SettingsTab.entries.filter { it != SettingsTab.Keys || keyboard }
    val labels: List<String> get() = listOf("Règles").filter { withRules } + tabs.map { it.label }
    val chosen: Int get() = tab
    val reading: Boolean get() = withRules && tab == 0
    private val open: SettingsTab get() = tabs[(tab - if (withRules) 1 else 0).coerceAtLeast(0)]

    /** L'onglet et la page ouverts, pour que chacun garde son propre défilement. */
    val place: Any get() = tab to pages.size

    fun enter(rules: Boolean) {
        withRules = rules
        tab = 0
        reset()
        shown = true
    }

    fun leave() {
        shown = false
        reset()
    }

    private fun reset() {
        index = 0
        pages = emptyList()
        listening = null
    }

    fun select(tab: Int) {
        val next = tab.mod(labels.size)
        if (next != this.tab) sound.play(Sfx.Click)
        this.tab = next
        reset()
    }

    fun point(row: Int) {
        index = row
    }

    /** Ouvre [page] par-dessus ce qui est affiché. */
    private fun open(page: Page) {
        pages = pages + page
        index = 0
        sound.play(Sfx.Click)
    }

    /** Referme la page ouverte, ou renonce à changer une touche. Faux s'il n'y avait rien à refermer. */
    fun back(): Boolean {
        if (listening != null) {
            listening = null
        } else if (pages.isNotEmpty()) {
            pages = pages.dropLast(1)
        } else {
            return false
        }
        index = 0
        sound.play(Sfx.Click)
        return true
    }

    val rows: List<Setting>
        get() =
            if (reading || page != null) {
                emptyList()
            } else {
                when (open) {
                    SettingsTab.Display -> {
                        listOfNotNull(
                            window?.let { Setting.Switch("Mode fenêtré", read = { !it.full }) { fill(!it.full) } },
                            window?.takeIf { !it.full }?.let { Setting.Step("Taille de la fenêtre", { nearest(it.width).let { (wide, high) -> "$wide\u00A0×\u00A0$high" } }, ::resize) },
                            Setting.Pick("Échelle de l'interface", Scale.entries.map { it.label }, { scale.ordinal }) {
                                scale = Scale.entries[it]
                                changed()
                            },
                            Setting
                                .Pick("Côté des commandes", listOf("À gauche", "À droite"), { if (rightSide) 1 else 0 }) {
                                    rightSide = it == 1
                                    changed()
                                }.takeIf { !keyboard },
                            Setting.Pick("Vitesse des animations", Speed.entries.map { it.label }, { speed.ordinal }) {
                                speed = Speed.entries[it]
                                motion.speed = speed.factor
                                changed()
                            },
                            Setting.Switch("Mouvements réduits", "Des fondus à la place des secousses, des plongées et du rideau.", { motion.calm }) {
                                motion.calm = !motion.calm
                                calm = motion.calm
                                changed()
                            },
                            Setting.Switch("Économie d'énergie", "Les personnages restent immobiles quand rien ne se passe.", { thrifty }) {
                                thrifty = !thrifty
                                changed()
                            },
                        )
                    }

                    SettingsTab.Sound -> {
                        listOfNotNull(
                            slider("Volume général", general, if (Hardware.silentSwitch) "Le bouton silence du téléphone coupe aussi le jeu." else ""),
                            slider("Musique", music),
                            slider("Bruitages", effects),
                            slider("Voix", voices),
                            window?.let {
                                Setting.Switch("Couper la musique en arrière-plan", read = { quietBehind }) {
                                    quietBehind = !quietBehind
                                    changed()
                                }
                            },
                            Setting
                                .Switch("Vibrations", read = { vibrations }) {
                                    vibrations = !vibrations
                                    sound.vibrates = vibrations
                                    changed()
                                }.takeIf { Hardware.vibrates },
                        )
                    }

                    SettingsTab.Keys -> {
                        keyRows(Scope.Everywhere) +
                            listOfNotNull(
                                Setting
                                    .Link("Touches d'origine") {
                                        keys.reset()
                                        index = 0
                                        changed()
                                    }.takeIf { keys.changed.isNotEmpty() },
                            ) +
                            keyRows(Scope.Table) + keyRows(Scope.Collection)
                    }

                    SettingsTab.Other -> {
                        listOfNotNull(Setting.Link("Remettre à zéro") { open(farewell()) }.takeIf { atMenu() }) + About.rows(::open)
                    }
                }
            }

    /** Où commence la seconde colonne : les touches en ont deux, pour se voir toutes ensemble. */
    val fold: Int? get() = if (reading || page != null || open != SettingsTab.Keys) null else rows.indexOfLast { it.label == Scope.Table.label }

    private fun keyRows(scope: Scope) =
        listOf(Setting.Heading(scope.label)) +
            Command.entries.filter { it.scope == scope }.map { Setting.KeyCap(it.label, { keys.label(it) }, { listening == it }) { listen(it) } }

    private fun slider(
        label: String,
        fader: Fader,
        note: String = "",
    ) = Setting.Slider(label, note, { fader.level }, {
        fader.slide(it)
        applySound()
    }, { if (fader.settle()) changed() }, {
        fader.toggle()
        changed()
    })

    /** Ce qui sera perdu, mot pour mot, avant de l'effacer. */
    private fun farewell() =
        Page(
            "Tout effacer ?",
            listOf(
                "L'aventure en cours, et les compétences que le peintre a réveillées.",
                "Les tables commencées, et le compte de celles que tu as gagnées.",
                "La partie de classique en cours, et ton record.",
                "Tes réglages restent, mais le reste ne se rattrape pas.",
            ),
            action =
                Setting.Link("Tout effacer") {
                    erase()
                    back()
                },
        )

    // --- Clavier ---

    private fun listen(command: Command) {
        listening = command.takeIf { listening != command }
        sound.play(Sfx.Click)
    }

    /** La touche frappée pendant que [listening] attend. Échap y renonce, sauf pour la commande qui revient en arrière. */
    fun hear(key: String) {
        val command = listening ?: return
        listening = null
        if (key == Command.Back.usual && command != Command.Back) return sound.play(Sfx.Click)
        keys.bind(command, key)
        changed()
    }

    /** Une commande, quand le panneau est ouvert. Faux si elle ne le concerne pas. */
    fun press(
        command: Command,
        back: Boolean,
    ): Boolean {
        if (command == Command.NextTab) {
            select(tab + if (back) -1 else 1)
            return true
        }
        if (command == Command.Back) return back()
        if (reading || rows.isEmpty()) return false
        when (command) {
            Command.Up -> move(-1)
            Command.Down -> move(1)
            Command.Left -> if (!cross(-1)) rows.getOrNull(index)?.nudge(-1)
            Command.Right -> if (!cross(1)) rows.getOrNull(index)?.nudge(1)
            Command.Confirm, Command.Draw -> rows.getOrNull(index)?.press?.invoke()
            else -> return false
        }
        return true
    }

    private fun move(step: Int) {
        val all = rows
        index = generateSequence(index) { (it + step).mod(all.size) }.drop(1).take(all.size).firstOrNull { !all[it].idle } ?: index
        sound.play(Sfx.Click)
    }

    /** Passe d'une colonne à l'autre, à la même hauteur. Faux s'il n'y en a qu'une. */
    private fun cross(way: Int): Boolean {
        val fold = fold ?: return false
        val all = rows
        val there = if (way > 0) fold until all.size else 0 until fold
        if (index !in there) {
            val to = (index + way * fold).coerceIn(there)
            index = there.filter { !all[it].idle }.minBy { abs(it - to) }
            sound.play(Sfx.Click)
        }
        return true
    }

    // --- Ce qui change ---

    fun toggleSound() {
        general.toggle()
        changed()
    }

    /** Tout s'applique et s'enregistre aussitôt ; le clic fait entendre le volume choisi. */
    private fun changed() {
        applySound()
        sound.play(Sfx.Click)
        persist()
    }

    /** La musique suit le curseur pendant qu'il glisse. */
    private fun applySound() {
        fun share(fader: Fader) = general.level * fader.level / 10_000f
        sound.level(effects = share(effects), music = share(music), voices = share(voices))
    }

    private fun fill(on: Boolean) {
        window?.fill(on)
        sound.play(Sfx.Click)
    }

    /** La taille suivante ou précédente, parmi celles qui tiennent sur l'écran. */
    private fun resize(step: Int) {
        val window = window ?: return
        val (wide, high) = sizes.getOrNull(sizes.indexOf(nearest(window.width)) + step) ?: return sound.play(Sfx.Refused)
        window.resize(wide, high)
        sound.play(Sfx.Click)
    }

    /** La fenêtre a changé, d'ici ou par le système : le jeu la retrouvera la prochaine fois. */
    fun remember(window: GameWindow) {
        full = window.full
        if (!full) {
            width = window.width
            height = window.height
        }
        persist()
    }

    private fun persist() =
        store.store(
            SavedSettings(
                general.on,
                general.volume,
                music.on,
                music.volume,
                effects.on,
                effects.volume,
                voices.on,
                voices.volume,
                quietBehind,
                full,
                width,
                height,
                scale,
                calm,
                thrifty,
                speed,
                vibrations,
                rightSide,
                keys.changed,
            ),
        )

    private companion object {
        /** La fenêtre d'origine, plus petite et plus grande, à la même forme. */
        val SIZES = listOf(880 to 554, 1060 to 667, 1240 to 780, 1440 to 906, 1680 to 1057, 1920 to 1208, 2240 to 1409)
    }
}

/** Les réglages, pour les écrans qui les montrent. Absents dans les aperçus. */
val LocalSettings = staticCompositionLocalOf<Settings?> { null }
