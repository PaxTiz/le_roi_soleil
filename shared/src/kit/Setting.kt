package solitaire.app.kit

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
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
import solitaire.app.isFinger
import solitaire.app.onPointer
import kotlin.math.roundToInt

/**
 * Un réglage. Déclaré une seule fois, dans `GameController.settings`, il apparaît au menu et en pleine partie. [press] : ce
 * que fait Entrée quand le clavier le désigne. Les autres genres de réglage, et tous ceux qui manquent : docs/REGLAGES.md.
 */
sealed class Setting(val label: String, val note: String, val press: () -> Unit) {
    /** Oui ou non. */
    class Switch(label: String, note: String, private val read: () -> Boolean, toggle: () -> Unit) : Setting(label, note, toggle) {
        val on get() = read()
    }

    /** Une quantité, de 0 à 100. [slide] suit le curseur, [settle] vient quand on le lâche. */
    class Slider(label: String, note: String, private val read: () -> Int, val slide: (Int) -> Unit, val settle: () -> Unit, press: () -> Unit) : Setting(label, note, press) {
        val value get() = read()
    }
}

val LocalSettings = staticCompositionLocalOf { emptyList<Setting>() }

/** Tous les réglages, un par ligne. [pointed] : celui que le clavier désigne, s'il y en a un. */
@Composable
fun SettingRows(pointed: Int = -1, onHover: (Int) -> Unit = {}) = Column {
    LocalSettings.current.forEachIndexed { index, setting ->
        Row(
            // Pas d'appui long ici : un doigt posé sur le curseur avant de glisser ne doit pas le bloquer.
            Modifier.fillMaxWidth().onPointer(PointerEventType.Enter) { onHover(index) }
                // Toucher la ligne d'un curseur ne règle rien : c'est lui qu'il faut toucher.
                .then(if (setting is Setting.Switch) Modifier.clickable(interactionSource = null, indication = null, onClick = setting.press) else Modifier)
                .drawBehind {
                    if (index == pointed) drawRoundRect(Ink.PaperSoft, Offset(-10.dp.toPx(), 5.dp.toPx()), Size(size.width + 20.dp.toPx(), size.height - 10.dp.toPx()), CornerRadius(11.dp.toPx()))
                    drawLine(Ink.Line.copy(alpha = .15f), Offset.Zero, Offset(size.width, 0f), 2.dp.toPx())
                }.padding(vertical = 16.dp),
            Arrangement.spacedBy(20.dp), Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f), Arrangement.spacedBy(2.dp)) {
                Say(setting.label, 20, color = Ink.Line)
                Say(setting.note, 17, color = Ink.Line.copy(alpha = .75f))
            }
            when (setting) {
                is Setting.Switch -> Toggle(setting.on)
                is Setting.Slider -> Rail(setting)
            }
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
        Modifier.size(if (LocalHandheld.current == null) 200.dp else 340.dp, LocalHandheld.current?.button?.dp ?: 42.dp)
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
    Say("${setting.value}\u00A0%", 17, Modifier.width(((LocalHandheld.current?.text ?: 1f) * 62).coerceAtLeast(64f).dp), Ink.Line, TextAlign.End)
}

/** Le rayon du bouton du curseur. */
private const val KNOB = 15
