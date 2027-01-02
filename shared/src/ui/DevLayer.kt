package solitaire.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import solitaire.app.GameController
import solitaire.app.kit.Ink
import solitaire.app.kit.Say
import solitaire.app.kit.panel

/**
 * Le menu développeur, par-dessus le jeu : un bouton en haut de l'écran l'ouvre, d'où qu'on soit. Il se mesure en points de
 * l'appareil et non en unités de la scène, pour rester lisible sur un téléphone. Il ne s'affiche qu'avec l'option `dev` du lancement ([solitaire.app.devAsked]).
 */
@Composable
internal fun DevLayer(controller: GameController) {
    if (controller.devOpen) {
        Box(
            Modifier.fillMaxSize().background(Color(0xB3000000)).clickable(interactionSource = null, indication = null) { controller.toggleDev() },
        ) {
            Box(Modifier.fillMaxSize().safeDrawingPadding(), contentAlignment = Alignment.Center) {
                // Le panneau garde ses clics : seul le fond referme le menu.
                Row(
                    Modifier
                        .clickable(interactionSource = null, indication = null) {}
                        .panel(12)
                        .padding(14.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    for ((title, items) in controller.devShortcuts) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Say(title, 16, color = Ink.Line)
                            for (item in items) {
                                Box(
                                    Modifier
                                        .width(150.dp)
                                        .height(30.dp)
                                        .clip(Shape)
                                        .background(Color.White)
                                        .border(2.dp, Ink.Line, Shape)
                                        .clickable(onClick = item.action)
                                        .padding(horizontal = 10.dp),
                                    contentAlignment = Alignment.CenterStart,
                                ) { Say(item.label, 13, color = Ink.Line) }
                            }
                        }
                    }
                }
            }
        }
    }
    Box(Modifier.fillMaxSize().safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
        BasicText(
            if (controller.devOpen) "Fermer" else "DEV",
            Modifier
                .padding(6.dp)
                .clip(Shape)
                .background(Color(0x99000000))
                .clickable { controller.toggleDev() }
                .padding(horizontal = 10.dp, vertical = 5.dp),
            style = TextStyle(color = Color.White, fontFamily = FontFamily.Monospace, fontSize = 12.sp),
        )
    }
}

private val Shape = RoundedCornerShape(7.dp)
