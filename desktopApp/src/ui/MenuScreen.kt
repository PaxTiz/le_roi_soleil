package solitaire.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import solitaire.app.GameController
import solitaire.app.Screen
import solitaire.app.art.CARD_H
import solitaire.app.families.FamilyArt
import solitaire.app.families.Mood
import androidx.compose.ui.graphics.drawscope.translate
import solitaire.app.art.CARD_W
import solitaire.app.art.Palette
import solitaire.app.art.Sprites
import solitaire.engine.Card
import solitaire.engine.JACK
import solitaire.engine.KING
import solitaire.engine.QUEEN
import solitaire.engine.Suit

/** Menu principal et paramètres : la même mise en page, avec une autre liste. */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun MenuScreen(controller: GameController) {
    Row(Modifier.fillMaxSize().padding(start = px(40)), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.width(px(210)), verticalArrangement = Arrangement.spacedBy(px(7))) {
            when (controller.screen) {
                Screen.Settings -> Label("Paramètres", Palette.Text, size = TextSize.Title)
                Screen.Valet -> {
                    Label("Contre le Valet", Palette.Text, size = TextSize.Title)
                    Label("Une aventure, ou une table seule :", Palette.TextSoft)
                    Label("deux compétences, ou les six.", Palette.TextSoft)
                }
                else -> Label("Solitaire", Palette.Text, size = TextSize.Logo)
            }
            Spacer(Modifier.height(px(8)))
            controller.menu.forEachIndexed { index, item ->
                ArcadeButton(
                    item.label,
                    // Souris et clavier partagent la même sélection, en jaune.
                    Modifier.width(px(170)).onPointerEvent(PointerEventType.Enter) { controller.selectMenu(index) },
                    primary = index == controller.menuIndex,
                    size = TextSize.Menu,
                    onClick = item.action,
                )
            }
        }
        Box(Modifier.weight(1f).fillMaxHeight()) {
            if (controller.screen == Screen.Valet) ValetPortrait(Modifier.fillMaxSize()) else CourtFan(Modifier.fillMaxSize())
        }
    }
}

@Composable
private fun ValetPortrait(modifier: Modifier) {
    Canvas(modifier) {
        val image = FamilyArt.valet(Mood.Sly)
        val height = size.height * 0.8f
        val width = height * image.width / image.height
        translate((size.width - width) / 2, size.height - height) {
            drawImage(image, dstSize = IntSize(width.toInt(), height.toInt()), filterQuality = FilterQuality.Medium)
        }
    }
}

/** Le valet, la dame et le roi en éventail, dessinés deux fois plus grands que sur la table. */
@Composable
private fun CourtFan(modifier: Modifier) {
    val pixel = LocalPixel.current * 2
    val cards = listOf(
        Card(0, Suit.Clubs, JACK) to -16f,
        Card(1, Suit.Hearts, QUEEN) to 0f,
        Card(2, Suit.Spades, KING) to 16f,
    )
    Canvas(modifier) {
        val size = IntSize(CARD_W * pixel, CARD_H * pixel)
        val left = (this.size.width - size.width) / 2
        val top = (this.size.height - size.height) / 2
        for ((card, angle) in cards) {
            // Toutes les cartes tournent autour d'un point sous la main du joueur.
            rotate(angle, Offset(left + size.width / 2f, top + size.height * 2.2f)) {
                val at = IntOffset(left.toInt(), top.toInt())
                drawImage(
                    Sprites.silhouette, dstOffset = at + IntOffset(pixel, 3 * pixel), dstSize = size, alpha = 0.35f,
                    colorFilter = ColorFilter.tint(Palette.Shadow), filterQuality = FilterQuality.None,
                )
                drawImage(Sprites.face(card), dstOffset = at, dstSize = size, filterQuality = FilterQuality.None)
            }
        }
    }
}
