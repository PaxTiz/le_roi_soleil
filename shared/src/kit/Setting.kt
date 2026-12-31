package solitaire.app.kit

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.unit.dp
import solitaire.app.onPoint

/**
 * Un réglage à deux positions. Déclaré une seule fois, dans `GameController.settings`, il apparaît au menu et en pleine
 * partie. Les autres genres de réglage, et tous ceux qui manquent : docs/REGLAGES.md.
 */
class Setting(val label: String, val note: String, private val read: () -> Boolean, val toggle: () -> Unit) {
    val on get() = read()
}

val LocalSettings = staticCompositionLocalOf { emptyList<Setting>() }

/** Tous les réglages, un par ligne. [pointed] : celui que le clavier désigne, s'il y en a un. */
@Composable
fun SettingRows(pointed: Int = -1, onHover: (Int) -> Unit = {}) = Column {
    LocalSettings.current.forEachIndexed { index, setting ->
        Row(
            Modifier.fillMaxWidth().onPoint(show = { onHover(index) })
                .clickable(interactionSource = null, indication = null, onClick = setting.toggle)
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
            Toggle(setting.on)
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
