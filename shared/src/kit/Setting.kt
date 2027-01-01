package solitaire.app.kit

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import solitaire.app.isFinger
import solitaire.app.onPointer
import solitaire.app.settings.Settings

/**
 * Une ligne des réglages. Toutes sont déclarées une seule fois, dans `Settings.rows`, et servent au menu comme en pleine
 * partie. [note] : seulement si elle apprend quelque chose que le nom ne dit pas. [press] : ce que fait Entrée quand le
 * clavier la désigne, et [nudge] ce que font les flèches, vers la gauche (−1) ou la droite (1).
 */
sealed class Setting(val label: String, val note: String, val press: () -> Unit, val nudge: (Int) -> Unit = {}) {
    /** Oui ou non. */
    class Switch(label: String, note: String = "", private val read: () -> Boolean, toggle: () -> Unit) : Setting(label, note, toggle, { if ((it > 0) != read()) toggle() }) {
        val on get() = read()
    }

    /** Une quantité, de 0 à 100. [slide] suit le curseur, [settle] vient quand on le lâche. */
    class Slider(label: String, note: String, private val read: () -> Int, val slide: (Int) -> Unit, val settle: () -> Unit, press: () -> Unit) :
        Setting(label, note, press, { slide((read() + it * 5).coerceIn(0, 100)); settle() }) {
        val value get() = read()
    }

    /** Deux ou trois possibilités, toutes visibles. */
    class Pick(label: String, val options: List<String>, private val read: () -> Int, val choose: (Int) -> Unit) :
        Setting(label, "", { choose((read() + 1) % options.size) }, { step -> (read() + step).takeIf { it in options.indices }?.let(choose) }) {
        val chosen get() = read()
    }

    /** Une valeur parmi beaucoup, qu'on parcourt dans un sens ou dans l'autre. */
    class Step(label: String, private val read: () -> String, val move: (Int) -> Unit) : Setting(label, "", { move(1) }, move) {
        val value get() = read()
    }

    /** Ouvre une [Page], ou agit d'un coup. */
    class Link(label: String, open: () -> Unit) : Setting(label, "", open)

    /** Une commande et sa touche. [waiting] : on attend la nouvelle. */
    class KeyCap(label: String, private val read: () -> String, private val waiting: () -> Boolean, press: () -> Unit) : Setting(label, "", press) {
        val key get() = read()
        val listening get() = waiting()
    }

    /** Un titre, qui ne se désigne pas. */
    class Heading(label: String) : Setting(label, "", {})
}

/** Ce qu'une ligne ouvre à la place des réglages : du texte, d'autres lignes, et parfois un seul bouton, [action]. */
class Page(val title: String, val text: List<String>, val links: List<Setting.Link> = emptyList(), val action: Setting.Link? = null)

/**
 * Le panneau des réglages : un onglet par catégorie, et [close] pour le refermer, s'il se referme. [rules] : les règles de la
 * table, qui prennent alors le premier onglet.
 */
@Composable
internal fun SettingsPane(settings: Settings, modifier: Modifier, close: (() -> Unit)? = null, rules: (@Composable ColumnScope.() -> Unit)? = null) {
    // Avant la première image : elle montrerait sinon l'onglet de la fois précédente.
    remember(settings) { settings.enter(rules != null) }
    DisposableEffect(settings) { onDispose(settings::leave) }
    val handheld = LocalHandheld.current
    val page = settings.page
    Pane(
        modifier,
        PaddingValues(start = 34.dp, end = 34.dp, top = if (handheld == null) 28.dp else 20.dp, bottom = if (handheld == null) 30.dp else 22.dp),
        if (handheld == null || settings.reading || page != null) 16.dp else 2.dp,
        state = key(settings.place) { rememberScrollState() },
        head = {
            PaneHead(close) {
                if (page == null) Tabs(settings.labels, settings.chosen, onSelect = settings::select)
                else Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Chevron(-1, "Revenir") { settings.back() }
                    Say(page.title, 28, color = Ink.Line)
                }
            }
        },
        // Ce qui ne se rattrape pas n'est jamais en jaune.
        foot = page?.action?.let { action -> { InkButton(action.label, Modifier.padding(top = 8.dp).width(220.dp * grown()), fill = Ink.Bad, ink = Ink.Paper, onClick = action.press) } },
    ) {
        if (settings.reading) rules?.invoke(this)
        page?.text?.forEach { Say(it, 17, color = Ink.Line) }
        if (settings.rows.isNotEmpty()) Column { Rows(settings) }
    }
}

/** Les lignes de l'onglet ouvert. */
@Composable
private fun Rows(settings: Settings) = settings.rows.forEachIndexed { index, setting ->
    key(setting.label) {
        if (setting is Setting.Heading) Say(setting.label, 17, Modifier.padding(top = if (index == 0) 0.dp else 22.dp, bottom = 8.dp), Ink.Line.copy(alpha = .65f))
        else Line(settings, index, setting)
    }
}

@Composable
private fun Line(settings: Settings, index: Int, setting: Setting) {
    val handheld = LocalHandheld.current
    // Sans clavier, il n'y a rien à désigner : le doigt touche directement la ligne.
    val pointed = LocalKeyboard.current && index == settings.index
    val view = remember { BringIntoViewRequester() }
    LaunchedEffect(pointed) { if (pointed && index > 0) view.bringIntoView() }
    val whole = setting is Setting.Switch || setting is Setting.Link
    Row(
        // Pas d'appui long ici : un doigt posé sur le curseur avant de glisser ne doit pas le bloquer.
        Modifier.bringIntoViewRequester(view).fillMaxWidth().onPointer(PointerEventType.Enter) { settings.point(index) }
            // Toucher la ligne d'un curseur ne règle rien : c'est lui qu'il faut toucher.
            .then(if (whole) Modifier.clickable(interactionSource = null, indication = null, onClick = setting.press) else Modifier)
            .drawBehind {
                if (pointed) drawRoundRect(Ink.PaperSoft, Offset(-10.dp.toPx(), 4.dp.toPx()), Size(size.width + 20.dp.toPx(), size.height - 8.dp.toPx()), CornerRadius(11.dp.toPx()))
                if (index > 0) drawLine(Ink.Line.copy(alpha = .15f), Offset.Zero, Offset(size.width, 0f), 2.dp.toPx())
            }.heightIn(min = (handheld?.button ?: 64f).dp).padding(vertical = 10.dp),
        Arrangement.spacedBy(20.dp), Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), Arrangement.spacedBy(2.dp)) {
            Say(setting.label, 20, color = Ink.Line)
            if (setting.note.isNotEmpty()) Say(setting.note, 16, color = Ink.Line.copy(alpha = .75f))
        }
        when (setting) {
            is Setting.Switch -> Toggle(setting.on)
            is Setting.Slider -> Rail(setting)
            is Setting.Pick -> Segments(setting)
            is Setting.Step -> Row(verticalAlignment = Alignment.CenterVertically) {
                Chevron(-1, "Plus petite") { setting.move(-1) }
                Say(setting.value, 18, Modifier.width(140.dp * grown()), Ink.Line, TextAlign.Center)
                Chevron(1, "Plus grande") { setting.move(1) }
            }
            is Setting.KeyCap -> InkButton(if (setting.listening) "Appuie…" else setting.key, Modifier.width(120.dp * grown()), primary = setting.listening, onClick = setting.press)
            is Setting.Link -> Canvas(Modifier.size(10.dp, 18.dp)) { chevron(1) }
            is Setting.Heading -> Unit
        }
    }
}

private fun DrawScope.chevron(way: Int) {
    val tip = Offset(if (way > 0) size.width else 0f, size.height / 2)
    for (y in listOf(0f, size.height)) drawLine(Ink.Line, Offset(size.width - tip.x, y), tip, 3.5f.dp.toPx(), StrokeCap.Round)
}

/** Une flèche ronde, vers la gauche ou la droite. */
@Composable
private fun Chevron(way: Int, label: String, onClick: () -> Unit) {
    val side = (LocalHandheld.current?.button ?: 42f).dp
    Box(Modifier.size(side).semantics { contentDescription = label }.clickable(interactionSource = null, indication = null, onClick = onClick), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(38.dp)) {
            drawCircle(Ink.PaperSoft)
            drawCircle(Ink.Line, size.minDimension / 2 - 1.5f.dp.toPx(), style = Stroke(3.dp.toPx()))
            inset(size.width * .4f, size.height * .3f, size.width * .4f, size.height * .3f) { chevron(way) }
        }
    }
}

/** Le choix court : une réglette, l'option choisie en jaune comme tout ce qui est actif. Le sombre reste aux onglets. */
@Composable
private fun Segments(setting: Setting.Pick) {
    val handheld = LocalHandheld.current
    val slack = (handheld?.slack ?: 0f).dp
    Row(
        Modifier.height((handheld?.button ?: 42f).dp).drawBehind {
            val top = Offset(0f, slack.toPx())
            val body = Size(size.width, size.height - 2 * slack.toPx())
            drawRoundRect(Ink.PaperSoft, top, body, CornerRadius(11.dp.toPx()))
            drawRoundRect(Ink.Line, top, body, CornerRadius(11.dp.toPx()), style = Stroke(3.dp.toPx()))
        }.padding(horizontal = 5.dp),
    ) {
        setting.options.forEachIndexed { index, option ->
            val chosen = index == setting.chosen
            Box(
                Modifier.fillMaxHeight().clickable(interactionSource = null, indication = null) { if (index != setting.chosen) setting.choose(index) }
                    .padding(vertical = slack + 5.dp).drawBehind {
                        if (chosen) {
                            drawRoundRect(Ink.Gold, cornerRadius = CornerRadius(7.dp.toPx()))
                            drawRoundRect(Ink.Line, cornerRadius = CornerRadius(7.dp.toPx()), style = Stroke(2.dp.toPx()))
                        }
                    }.padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center,
            ) { Say(option, 17, color = Ink.Line) }
        }
    }
}

/** L'interrupteur : jaune quand c'est allumé, comme tout ce qui est actif. */
@Composable
private fun Toggle(on: Boolean) = Canvas(Modifier.size(70.dp, 38.dp)) {
    val line = 3.dp.toPx()
    val round = CornerRadius(size.height / 2)
    drawRoundRect(if (on) Ink.Gold else Ink.Line.copy(alpha = .3f), cornerRadius = round)
    drawRoundRect(Ink.Line, cornerRadius = round, style = Stroke(line))
    val radius = size.height / 2 - 5.dp.toPx()
    val center = Offset(if (on) size.width - size.height / 2 else size.height / 2, size.height / 2)
    drawCircle(Color.White, radius, center)
    drawCircle(Ink.Line, radius, center, style = Stroke(line))
}

/**
 * Le curseur, et sa valeur. La souris règle dès qu'elle appuie. Le doigt, lui, attend de glisser de côté ou de se lever :
 * s'il part vers le haut ou le bas, c'est le panneau qui défile.
 */
@Composable
private fun Rail(setting: Setting.Slider) = Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
    Canvas(
        Modifier.size(if (LocalHandheld.current == null) 200.dp else 290.dp, LocalHandheld.current?.button?.dp ?: 42.dp)
            // Un élément à lui seul : sinon le voile, derrière le panneau, parlerait à sa place aux lecteurs d'écran.
            .semantics(mergeDescendants = true) {
                contentDescription = setting.label
                progressBarRangeInfo = ProgressBarRangeInfo(setting.value / 100f, 0f..1f)
                setProgress { setting.slide((it * 100).roundToInt().coerceIn(0, 100)); setting.settle(); true }
            }
            .pointerInput(setting) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    val end = KNOB.dp.toPx()
                    fun follow(change: PointerInputChange) {
                        setting.slide(((change.position.x - end) / (size.width - 2 * end) * 100).roundToInt().coerceIn(0, 100))
                        change.consume()
                    }
                    if (!down.isFinger) follow(down)
                    else {
                        val drag = awaitHorizontalTouchSlopOrCancellation(down.id) { change, _ -> change.consume() }
                        val lifted = currentEvent.changes.firstOrNull { it.id == down.id && !it.pressed && !it.isConsumed }
                        follow(drag ?: lifted ?: return@awaitEachGesture)
                    }
                    horizontalDrag(down.id, ::follow)
                    setting.settle()
                }
            },
    ) {
        val end = KNOB.dp.toPx()
        val line = 3.dp.toPx()
        val tall = 14.dp.toPx()
        val top = (size.height - tall) / 2
        val round = CornerRadius(tall / 2)
        val x = end + (size.width - 2 * end) * setting.value / 100
        drawRoundRect(Ink.Line.copy(alpha = .3f), Offset(0f, top), Size(size.width, tall), round)
        if (setting.value > 0) drawRoundRect(Ink.Gold, Offset(0f, top), Size(x, tall), round)
        drawRoundRect(Ink.Line, Offset(0f, top), Size(size.width, tall), round, style = Stroke(line))
        drawCircle(Color.White, end - line / 2, Offset(x, size.height / 2))
        drawCircle(Ink.Line, end - line / 2, Offset(x, size.height / 2), style = Stroke(line))
    }
    // Toujours la même place, pour que rien ne bouge pendant qu'on règle.
    Say("${setting.value}\u00A0%", 17, Modifier.width((grown() * 62).coerceAtLeast(64f).dp), Ink.Line, TextAlign.End)
}

/** Le rayon du bouton du curseur. */
private const val KNOB = 15
