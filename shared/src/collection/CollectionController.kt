package solitaire.app.collection

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import solitaire.app.Sfx
import solitaire.app.Sound
import solitaire.engine.families.Family
import solitaire.engine.families.Member

/** Les cartes par rangée, dans tous les onglets : du bébé à l'ancêtre. */
const val COLUMNS = 6

/** La carte ouverte, à taille normale, dans l'unité de l'écran ; et jusqu'où on peut la grossir. */
const val VIEW_HEIGHT = 600f
const val VIEW_WIDTH = VIEW_HEIGHT * 996 / 1356
const val MIN_ZOOM = 0.6f
const val MAX_ZOOM = 3f

/** La collection : cinq onglets (toutes les cartes, puis une famille chacun) et une carte ouverte en grand. */
class CollectionController(
    private val sound: Sound,
    private val exit: () -> Unit,
) {
    /** 0 pour toutes les cartes, puis une famille par onglet, dans l'ordre de [Family]. */
    var tab by mutableIntStateOf(0)
        private set

    /** La carte désignée par la souris ou le clavier, dans [shown]. */
    var focus by mutableIntStateOf(0)
        private set

    /** Une carte est montrée du doigt ou de la souris, à l'instant. */
    var pointing by mutableStateOf(false)
        private set

    var opened: Member? by mutableStateOf(null)
        private set

    /** Augmente quand le joueur demande de remettre la carte ouverte droite. */
    var straighten by mutableIntStateOf(0)
        private set

    /** Comment la carte ouverte est tournée, grossie et décalée (en unités de l'écran, depuis le centre de la vue). */
    var spin by mutableStateOf(Spin.Straight)
    var zoom by mutableFloatStateOf(1f)
        private set
    var pan by mutableStateOf(Offset.Zero)
        private set

    val family: Family? get() = Family.entries.getOrNull(tab - 1)
    val shown: List<Member> get() = family?.let { f -> Member.all.filter { it.family == f } } ?: Member.all
    val focused: Member get() = shown[focus.coerceIn(shown.indices)]

    fun enter() {
        tab = 0
        focus = 0
        opened = null
    }

    fun selectTab(index: Int) {
        val next = index.mod(TABS)
        if (next == tab) return
        val kept = focused
        tab = next
        focus = shown.indexOf(kept).takeIf { it >= 0 } ?: (kept.age - 1)
        sound.play(Sfx.Click)
    }

    fun nextTab(step: Int) = selectTab(tab + step)

    fun hover(index: Int) {
        focus = index
        pointing = true
    }

    fun unhover() {
        pointing = false
    }

    /** Les flèches : d'une carte à l'autre dans la grille, ou à la suivante quand une carte est ouverte. */
    fun move(
        dx: Int,
        dy: Int,
    ) {
        val count = shown.size
        if (opened != null) {
            if (dx == 0) return
            focus = (shown.indexOf(opened) + dx).mod(count)
            show(shown[focus])
        } else {
            val column = (focus % COLUMNS + dx).mod(COLUMNS)
            val row = (focus / COLUMNS + dy).mod(count / COLUMNS)
            focus = row * COLUMNS + column
        }
        sound.play(Sfx.Click)
    }

    fun open(member: Member = focused) {
        focus = shown.indexOf(member).coerceAtLeast(0)
        show(member)
        sound.play(Sfx.Draw)
    }

    /** La carte arrive face cachée, puis se retourne. */
    private fun show(member: Member) {
        opened = member
        spin = Spin.Flipped
        zoom = 1f
        pan = Offset.Zero
        straighten++
    }

    /** Grossit de [factor], en gardant immobile le point [around] de la vue. */
    fun zoomBy(
        factor: Float,
        around: Offset = Offset.Zero,
    ) {
        val next = (zoom * factor).coerceIn(MIN_ZOOM, MAX_ZOOM)
        moveTo(next, around - (around - pan) * (next / zoom))
    }

    /** Place la carte, sans jamais la laisser filer hors de la vue. */
    fun moveTo(
        zoom: Float,
        pan: Offset,
    ) {
        this.zoom = zoom
        val reach = Offset(VIEW_WIDTH, VIEW_HEIGHT) * ((zoom - 1) / 2).coerceAtLeast(0f)
        this.pan = Offset(pan.x.coerceIn(-reach.x, reach.x), pan.y.coerceIn(-reach.y, reach.y))
    }

    fun close() {
        if (opened == null) return
        opened = null
        sound.play(Sfx.Place)
    }

    fun straighten() {
        straighten++
    }

    /** Échap : referme la carte, sinon revient au menu. */
    fun back() = if (opened != null) close() else exit()

    companion object {
        val TABS = Family.entries.size + 1
    }
}
