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
sealed class Setting(
    val label: String,
    val note: String,
    val press: () -> Unit,
    val nudge: (Int) -> Unit = {},
) {
    /** Oui ou non. */
    class Switch(
        label: String,
        note: String = "",
        private val read: () -> Boolean,
        toggle: () -> Unit,
    ) : Setting(label, note, toggle, { if ((it > 0) != read()) toggle() }) {
        val on get() = read()
    }

    /** Une quantité, de 0 à 100. [slide] suit le curseur, [settle] vient quand on le lâche. */
    class Slider(
        label: String,
        note: String,
        private val read: () -> Int,
        val slide: (Int) -> Unit,
        val settle: () -> Unit,
        press: () -> Unit,
    ) : Setting(label, note, press, {
            slide((read() + it * 5).coerceIn(0, 100))
            settle()
        }) {
        val value get() = read()
    }

    /** Deux ou trois possibilités, toutes visibles. */
    class Pick(
        label: String,
        val options: List<String>,
        private val read: () -> Int,
        val choose: (Int) -> Unit,
    ) : Setting(label, "", { choose((read() + 1) % options.size) }, { step -> (read() + step).takeIf { it in options.indices }?.let(choose) }) {
        val chosen get() = read()
    }

    /** Une valeur parmi beaucoup, qu'on parcourt dans un sens ou dans l'autre. */
    class Step(
        label: String,
        private val read: () -> String,
        val move: (Int) -> Unit,
    ) : Setting(label, "", { move(1) }, move) {
        val value get() = read()
    }

    /** Ouvre une [Page], ou agit d'un coup. */
    class Link(
        label: String,
        open: () -> Unit,
    ) : Setting(label, "", open)

    /** Une commande et sa touche. [waiting] : on attend la nouvelle. */
    class KeyCap(
        label: String,
        private val read: () -> String,
        private val waiting: () -> Boolean,
        press: () -> Unit,
    ) : Setting(label, "", press) {
        val key get() = read()
        val listening get() = waiting()
    }

    /** Un titre. */
    class Heading(
        label: String,
    ) : Setting(label, "", {})

    /** Quelque chose à lire. */
    class Text(
        label: String,
    ) : Setting(label, "", {})

    /** Ni la souris ni le clavier ne la désignent. */
    val idle get() = this is Heading || this is Text
}

/** Ce qu'une ligne ouvre à la place des réglages : du texte, et parfois un seul bouton, [action]. */
class Page(
    val title: String,
    val text: List<String>,
    val action: Setting.Link? = null,
)

/**
 * Le panneau des réglages : un onglet par catégorie, et [close] pour le refermer, s'il se referme. [rules] : les règles de la
 * table, qui prennent alors le premier onglet. Il garde la même taille d'un onglet à l'autre : rien ne bouge autour.
 */
@Composable
internal fun SettingsPane(
    settings: Settings,
    modifier: Modifier = Modifier,
    close: (() -> Unit)? = null,
    rules: (@Composable ColumnScope.() -> Unit)? = null,
) {
    // Avant la première image : elle montrerait sinon l'onglet de la fois précédente.
    remember(settings) { settings.enter(rules != null) }
    DisposableEffect(settings) { onDispose(settings::leave) }
    val handheld = LocalHandheld.current
    val page = settings.page
    Pane(
        if (handheld == null) modifier.width((WIDTH * grown()).dp).height((HEIGHT * grown()).dp) else modifier.width(PHONE_WIDTH.dp).fillMaxHeight(),
        PaddingValues(start = 36.dp, end = 36.dp, top = if (handheld == null) 28.dp else 20.dp, bottom = 22.dp),
        if (handheld == null || settings.reading || page != null) 14.dp else 2.dp,
        state = key(settings.place) { rememberScrollState() },
        head = {
            PaneHead(close) {
                if (page == null) {
                    Tabs(settings.labels, settings.chosen, Modifier.fillMaxWidth(), even = true, size = ButtonSize.Medium, onSelect = settings::select)
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Chevron(-1, "Revenir") { settings.back() }
                        Say(page.title, 24, color = Ink.Line)
                    }
                }
            }
        },
        // Ce qui ne se rattrape pas n'est jamais en jaune.
        foot = page?.action?.let { action -> { InkButton(action.label, Modifier.padding(top = 8.dp).width(220.dp * grown()), fill = Ink.Bad, ink = Ink.Paper, onClick = action.press) } },
    ) {
        if (settings.reading) rules?.invoke(this)
        page?.text?.forEach { Say(it, 17, color = Ink.Line) }
        if (settings.rows.isNotEmpty()) Rows(settings)
    }
}

/** Les lignes de l'onglet ouvert, en une ou deux colonnes. */
@Composable
private fun Rows(settings: Settings) {
    val all = settings.rows
    val fold = settings.fold ?: return Column { Lines(settings, all, all.indices) }
    Row(horizontalArrangement = Arrangement.spacedBy(44.dp)) {
        Column(Modifier.weight(1f)) { Lines(settings, all, 0 until fold) }
        Column(Modifier.weight(1f)) { Lines(settings, all, fold until all.size) }
    }
}

@Composable
private fun Lines(
    settings: Settings,
    all: List<Setting>,
    range: IntRange,
) = range.forEach { index ->
    val setting = all[index]
    val small = LocalHandheld.current == null
    key(setting.label) {
        when (setting) {
            is Setting.Heading -> Say(setting.label, if (small) 15 else 17, Modifier.padding(top = if (index == range.first) 2.dp else 16.dp, bottom = 6.dp), Ink.Line.copy(alpha = .65f))
            is Setting.Text -> Say(setting.label, if (small) 15 else 17, Modifier.padding(bottom = 7.dp), Ink.Line)
            else -> Line(settings, index, setting, ruled = index > range.first && !all[index - 1].idle)
        }
    }
}

@Composable
private fun Line(
    settings: Settings,
    index: Int,
    setting: Setting,
    ruled: Boolean,
) {
    val handheld = LocalHandheld.current
    val small = handheld == null
    val cap = setting is Setting.KeyCap
    // Sans clavier, il n'y a rien à désigner : le doigt touche directement la ligne.
    val pointed = LocalKeyboard.current && index == settings.index
    val view = remember { BringIntoViewRequester() }
    LaunchedEffect(pointed) { if (pointed && index > 0) view.bringIntoView() }
    val whole = setting is Setting.Switch || setting is Setting.Link || cap
    Row(
        // Pas d'appui long ici : un doigt posé sur le curseur avant de glisser ne doit pas le bloquer.
        Modifier
            .bringIntoViewRequester(view)
            .fillMaxWidth()
            .onPointer(PointerEventType.Enter) { settings.point(index) }
            // Toucher la ligne d'un curseur ne règle rien : c'est lui qu'il faut toucher.
            .then(if (whole) Modifier.clickable(interactionSource = null, indication = null, onClick = setting.press) else Modifier)
            .drawBehind {
                if (pointed) drawRoundRect(Ink.PaperSoft, Offset(-10.dp.toPx(), 3.dp.toPx()), Size(size.width + 20.dp.toPx(), size.height - 6.dp.toPx()), CornerRadius(11.dp.toPx()))
                if (ruled) drawLine(Ink.Line.copy(alpha = .15f), Offset.Zero, Offset(size.width, 0f), 2.dp.toPx())
            }.heightIn(min = (handheld?.button ?: if (cap) 39f else 52f).dp)
            .padding(vertical = if (cap) 4.dp else 8.dp),
        Arrangement.spacedBy(20.dp),
        Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), Arrangement.spacedBy(2.dp)) {
            Say(
                setting.label,
                if (cap) {
                    16
                } else if (small) {
                    17
                } else {
                    18
                },
                color = Ink.Line,
            )
            if (setting.note.isNotEmpty()) Say(setting.note, if (small) 14 else 16, color = Ink.Line.copy(alpha = .75f))
        }
        when (setting) {
            is Setting.Switch -> {
                Toggle(setting.on)
            }

            is Setting.Slider -> {
                Rail(setting)
            }

            is Setting.Pick -> {
                Segments(setting)
            }

            is Setting.Step -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Chevron(-1, "Plus petite") { setting.move(-1) }
                    Say(setting.value, if (small) 16 else 18, Modifier.width(120.dp * grown()), Ink.Line, TextAlign.Center)
                    Chevron(1, "Plus grande") { setting.move(1) }
                }
            }

            is Setting.KeyCap -> {
                Cap(setting)
            }

            is Setting.Link -> {
                Canvas(Modifier.size(10.dp, 18.dp)) { chevron(1) }
            }

            is Setting.Heading, is Setting.Text -> {
                Unit
            }
        }
    }
}

private fun DrawScope.chevron(way: Int) {
    val tip = Offset(if (way > 0) size.width else 0f, size.height / 2)
    for (y in listOf(0f, size.height)) drawLine(Ink.Line, Offset(size.width - tip.x, y), tip, 3.5f.dp.toPx(), StrokeCap.Round)
}

/** La touche d'une commande, en jaune tant qu'elle attend la nouvelle. */
@Composable
private fun Cap(setting: Setting.KeyCap) =
    Box(
        Modifier
            .width(84.dp * grown())
            .height(28.dp * grown())
            .drawBehind {
                val round = CornerRadius(8.dp.toPx())
                drawRoundRect(if (setting.listening) Ink.Gold else Color.White, cornerRadius = round)
                drawRoundRect(Ink.Line, cornerRadius = round, style = Stroke(2.5f.dp.toPx()))
            }.padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center,
    ) { Say(if (setting.listening) "Appuie…" else setting.key, 15, color = Ink.Line, fit = true) }

/** Une flèche ronde, vers la gauche ou la droite. */
@Composable
private fun Chevron(
    way: Int,
    label: String,
    onClick: () -> Unit,
) {
    val side = (LocalHandheld.current?.button ?: 36f).dp
    val round = if (LocalHandheld.current == null) 30.dp else 38.dp
    Box(Modifier.size(side).semantics { contentDescription = label }.clickable(interactionSource = null, indication = null, onClick = onClick), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(round)) {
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
        Modifier
            .height((handheld?.button ?: (36 * grown())).dp)
            .drawBehind {
                val top = Offset(0f, slack.toPx())
                val body = Size(size.width, size.height - 2 * slack.toPx())
                drawRoundRect(Ink.PaperSoft, top, body, CornerRadius(11.dp.toPx()))
                drawRoundRect(Ink.Line, top, body, CornerRadius(11.dp.toPx()), style = Stroke(3.dp.toPx()))
            }.padding(horizontal = 5.dp),
    ) {
        setting.options.forEachIndexed { index, option ->
            val chosen = index == setting.chosen
            Box(
                Modifier
                    .fillMaxHeight()
                    .clickable(interactionSource = null, indication = null) { if (index != setting.chosen) setting.choose(index) }
                    .padding(vertical = slack + 5.dp)
                    .drawBehind {
                        if (chosen) {
                            drawRoundRect(Ink.Gold, cornerRadius = CornerRadius(7.dp.toPx()))
                            drawRoundRect(Ink.Line, cornerRadius = CornerRadius(7.dp.toPx()), style = Stroke(2.dp.toPx()))
                        }
                    }.padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center,
            ) { Say(option, if (handheld == null) 15 else 17, color = Ink.Line) }
        }
    }
}

/** L'interrupteur : jaune quand c'est allumé, comme tout ce qui est actif. */
@Composable
private fun Toggle(on: Boolean) =
    Canvas(if (LocalHandheld.current == null) Modifier.size(56.dp, 30.dp) else Modifier.size(70.dp, 38.dp)) {
        val line = 3.dp.toPx()
        val round = CornerRadius(size.height / 2)
        drawRoundRect(if (on) Ink.Gold else Ink.Line.copy(alpha = .3f), cornerRadius = round)
        drawRoundRect(Ink.Line, cornerRadius = round, style = Stroke(line))
        val radius = size.height / 2 - size.height * .13f
        val center = Offset(if (on) size.width - size.height / 2 else size.height / 2, size.height / 2)
        drawCircle(Color.White, radius, center)
        drawCircle(Ink.Line, radius, center, style = Stroke(line))
    }

/**
 * Le curseur, et sa valeur. La souris règle dès qu'elle appuie. Le doigt, lui, attend de glisser de côté ou de se lever :
 * s'il part vers le haut ou le bas, c'est le panneau qui défile.
 */
@Composable
private fun Rail(
    setting: Setting.Slider,
    knob: Float = if (LocalHandheld.current == null) 12f else 15f,
) = Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
    Canvas(
        Modifier
            .size(if (LocalHandheld.current == null) 250.dp else 360.dp, LocalHandheld.current?.button?.dp ?: 36.dp)
            // Un élément à lui seul : sinon le voile, derrière le panneau, parlerait à sa place aux lecteurs d'écran.
            .semantics(mergeDescendants = true) {
                contentDescription = setting.label
                progressBarRangeInfo = ProgressBarRangeInfo(setting.value / 100f, 0f..1f)
                setProgress {
                    setting.slide((it * 100).roundToInt().coerceIn(0, 100))
                    setting.settle()
                    true
                }
            }.pointerInput(setting, knob) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    val end = knob.dp.toPx()

                    fun follow(change: PointerInputChange) {
                        setting.slide(((change.position.x - end) / (size.width - 2 * end) * 100).roundToInt().coerceIn(0, 100))
                        change.consume()
                    }
                    if (!down.isFinger) {
                        follow(down)
                    } else {
                        val drag = awaitHorizontalTouchSlopOrCancellation(down.id) { change, _ -> change.consume() }
                        val lifted = currentEvent.changes.firstOrNull { it.id == down.id && !it.pressed && !it.isConsumed }
                        follow(drag ?: lifted ?: return@awaitEachGesture)
                    }
                    horizontalDrag(down.id, ::follow)
                    setting.settle()
                }
            },
    ) {
        val end = knob.dp.toPx()
        val line = 3.dp.toPx()
        val tall = knob.dp.toPx() * .93f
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
    Say("${setting.value}\u00A0%", if (LocalHandheld.current == null) 15 else 17, Modifier.width((grown() * 62).dp), Ink.Line, TextAlign.End)
}

/** La taille du panneau, partout la même, et sa largeur au téléphone, où il prend toute la hauteur. */
private const val WIDTH = 800
private const val HEIGHT = 580
private const val PHONE_WIDTH = 1040
