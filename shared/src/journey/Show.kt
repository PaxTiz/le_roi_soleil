package solitaire.app.journey

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import solitaire.app.families.Gesture
import solitaire.app.families.Mood
import solitaire.engine.families.Act
import solitaire.engine.families.Journey
import solitaire.engine.families.Maps
import solitaire.engine.families.Place
import solitaire.engine.families.Stop

/**
 * Ce que la scène montre en ce moment. Le jeu est déjà en avance : l'aventure change d'un coup, le spectacle rattrape.
 * Toutes les progressions vont de 0 à 1.
 */
class Show {
    var path: List<Place> by mutableStateOf(emptyList())

    /** Le décor planté : les jardins du Valet, puis les salons de la Dame. */
    var act by mutableStateOf(Act.Gardens)

    /** Au bal masqué, le rang dont les étapes portent un domino. */
    var maskedRow: Int? by mutableStateOf(null)

    /** Ce que porte chaque estrade, tiré au hasard pour chaque acte. */
    private var map: Map<Place, Stop> by mutableStateOf(Maps.usual)

    internal fun stop(place: Place): Stop = map.getValue(place)

    internal fun masked(place: Place) = place.row == maskedRow && place !in path

    /** Avancée sur la dernière passerelle empruntée. */
    var walk by mutableFloatStateOf(1f)

    /** Les draps de la rangée suivante se lèvent. */
    var reveal by mutableFloatStateOf(1f)

    /** Les passerelles qu'on peut choisir s'allument. */
    var open by mutableFloatStateOf(0f)

    /** Le drapeau de l'étape où l'on est se plante. */
    var plant by mutableFloatStateOf(0f)

    /** La trappe s'ouvre, puis le joueur tombe. */
    var fall by mutableFloatStateOf(0f)

    /** La caméra plonge vers la table. */
    var dive by mutableFloatStateOf(0f)

    /** Le grand rideau : 0 ouvert, 1 fermé. */
    var curtain by mutableFloatStateOf(0f)

    /** Ce qui bouge quand le rideau touche le sol. */
    var shake by mutableFloatStateOf(0f)

    /** Le maître des lieux passe la tête par le rideau fermé : 0 caché, 1 sorti (un peu plus quand il surgit). */
    var peek by mutableFloatStateOf(0f)

    // --- L'entracte ---

    /** On joue l'entracte : ni bourse ni boutons par-dessus la scène. */
    var staging by mutableStateOf(false)

    /** Le changement à vue, de l'ancien décor au nouveau : voir [Machinery]. */
    var change by mutableFloatStateOf(0f)
    internal val machinery get() = Machinery(change)

    /** Le noir d'où l'on ressort quand on a passé une cinématique. */
    var fade by mutableFloatStateOf(0f)

    /** La caméra s'approche du trône. */
    var close by mutableFloatStateOf(0f)

    /** La trappe s'ouvre sous le Valet, puis il tombe ; et les cartes de ses manches remontent. */
    var unseat by mutableFloatStateOf(0f)
    var sleeves by mutableFloatStateOf(0f)

    /** Le petit rideau de la loge : 1 fermé, 0 ouvert. */
    var veil by mutableFloatStateOf(0f)

    /** L'enseigne de l'acte : 0 dans les cintres, 1 descendue ; et son balancement, en degrés. */
    var sign by mutableFloatStateOf(0f)
    var swing by mutableFloatStateOf(0f)

    /** La dernière mimique demandée par la mise en scène, numérotée : la même peut revenir. */
    var gesture: Pair<Int, Gesture>? by mutableStateOf(null)
        private set

    fun gesture(gesture: Gesture) {
        this.gesture = (this.gesture?.first ?: 0) + 1 to gesture
    }

    /** Le noir se fait autour du joueur poussé sur l'avant-scène. */
    var blackout by mutableFloatStateOf(0f)

    /** Bougies allumées, et fumée de celle qui vient de s'éteindre. */
    var candles by mutableIntStateOf(Journey.CANDLES)
    var smoke by mutableFloatStateOf(1f)
    var coins by mutableIntStateOf(0)
    var passes by mutableIntStateOf(0)
    var mood by mutableStateOf(Mood.Sly)

    /** Le choix désigné par la souris ou le clavier. */
    var focus: Place? by mutableStateOf(null)

    /** Une étape plus lointaine, qu'on regarde sans pouvoir y aller encore. */
    var glimpse: Place? by mutableStateOf(null)

    val at: Place? get() = path.lastOrNull()
    val row: Int get() = at?.row ?: 0
    val walking: Boolean get() = walk < 1f && path.isNotEmpty()
    val candleLight: Float get() = candles + if (smoke < 1f) (1 - smoke * 4).coerceAtLeast(0f) else 0f

    /** Recale tout sur l'aventure, sans animation. */
    fun settle(journey: Journey) {
        dress(journey)
        open = if (journey.choices.isEmpty()) 0f else 1f
        plant = if (journey.settled) 1f else 0f
        dive = 0f
        curtain = 0f
        staging = false
        change = 0f
        close = 0f
        fade = 0f
        veil = 0f
        sign = 0f
        swing = 0f
        shake = 0f
        blackout = 0f
        peek = 0f
        smoke = 1f
        count(journey)
    }

    /** Plante le décor de l'acte en cours, sans toucher à ce qui se passe devant. */
    fun dress(journey: Journey) {
        path = journey.path
        act = journey.act
        maskedRow = journey.maskedRow
        map = journey.map
        walk = 1f
        reveal = 1f
        fall = 0f
        unseat = 0f
        sleeves = 0f
        mood = Mood.Sly
    }

    fun count(journey: Journey) {
        candles = journey.candles.coerceAtLeast(0)
        coins = journey.coins
        passes = journey.passes
    }

    /** Tout ce qui change le décor et sa lumière. Les personnages et le noir final se dessinent par-dessus. */
    internal val pose: List<Any?>
        get() =
            listOf(
                path,
                act,
                maskedRow,
                map,
                walk,
                reveal,
                open,
                plant,
                fall,
                dive,
                change,
                close,
                unseat,
                sleeves,
                veil,
                candleLight,
                mood,
                focus,
                glimpse,
            )

    val player: Spot3 get() =
        if (change > 0f) {
            machinery.rider.aside()
        } else if (close > 0f) {
            Garden.standAt(at).aside()
        } else {
            at?.takeIf { walking }?.let { Garden.walker(path.dropLast(1).lastOrNull(), it, walk).first } ?: Garden.standAt(at)
        }

    /** Pendant le gros plan sur le trône, il se pousse pour qu'on voie celui qui y est assis. */
    private fun Spot3.aside() = if (at == Place.Throne) copy(x = x - .42f * close, z = z - .12f * close) else this

    /** On voit deux rangs devant soi, pour choisir son chemin ; le fond de la scène reste sous un drap. */
    internal fun lifted(place: Place) =
        when {
            place.row <= row + 1 || place.row == 2 || place == Place.Throne -> 1f
            place.row == row + 2 -> reveal
            else -> 0f
        }

    internal fun flagged(place: Place) =
        if (stop(place) != Stop.Table || place !in path) {
            0f
        } else if (place == at) {
            plant
        } else {
            1f
        }

    /** Longueur de tapis déroulée sur cette passerelle. */
    internal fun travelled(bridge: Bridge): Float {
        val index = path.indexOf(bridge.to)
        if (index < 0 || path.getOrNull(index - 1) != bridge.from) return 0f
        if (change > 0f) return machinery.carpet(index, path.size)
        return if (index == path.lastIndex && walking) Garden.walker(bridge.from, bridge.to, walk).second.coerceAtLeast(.01f) else 1f
    }

    internal fun openness(bridge: Bridge) = if (bridge.from == at && !walking) open else 0f

    /** Force du projecteur braqué sur cette estrade. */
    internal fun beam(place: Place): Float =
        when {
            walking && place == at -> 1 - .5f * smooth(walk)
            walking && place.row == row -> if (place in (path.dropLast(1).lastOrNull()?.next ?: Place.first)) 1 - smooth(walk * 2) else 0f
            place == at -> .5f
            !walking && place in (at?.next ?: Place.first) -> open
            else -> 0f
        }
}
