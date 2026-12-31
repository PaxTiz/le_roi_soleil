package solitaire.app.families

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import solitaire.app.collection.CollectionWords
import solitaire.app.collection.CardPanel
import solitaire.app.collection.Viewer
import solitaire.engine.families.Member
import solitaire.engine.families.Rival

/** Une carte de la table, ouverte en grand comme dans la collection : où elle va, ce qu'elle sait faire, et si elle le peut. */
@Composable
internal fun StudyScene(controller: FamilyController, who: Member, layout: FamilyLayout) {
    val handheld = layout.margin.handheld
    val margin = Offset((layout.width - MIN_WIDTH) / 2, (layout.height - MIN_HEIGHT) / 2)
    Viewer(controller.album, who, margin) {
        CardPanel(who, margin, handheld, foot = {
            InkButton(CollectionWords.CLOSE, Modifier.fillMaxWidth().padding(top = if (handheld == null) 8.dp else 0.dp).height((handheld?.button ?: 46f).dp), "Échap", primary = true) { controller.album.close() }
        }) {
            Fact("Où elle va", who, listOfNotNull(Words.destination(who), Words.SEALED.takeIf { who in layout.sealed }))
            Fact(CollectionWords.SOLITAIRE, who, listOfNotNull(Words.skill(who.age), readiness(controller, who)))
            if (controller.rival == Rival.Valet) Fact(CollectionWords.BATTLE, who, listOf(Words.fightingSkill(who.age)))
        }
    }
}

@Composable
internal fun Fact(title: String, who: Member, lines: List<String>) = Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Say(title, 17, color = who.family.color)
    for (line in lines) Say(line, 18, color = Ink.Line)
}

/** Sa compétence peut-elle servir maintenant ? Rien pour une carte qu'on ne voit pas : ce serait la trahir. */
private fun readiness(controller: FamilyController, who: Member): String? {
    val state = controller.state
    return when {
        who !in state.visible || state.battle != null -> null
        who.age !in controller.game.skills -> if (controller.inJourney) Words.UNLEARNED else Words.UNUSED
        who in state.exhausted -> Words.EXHAUSTED
        who in state.asleep -> Words.ASLEEP
        controller.game.skillReady(state, who) -> Words.READY
        else -> Words.IDLE
    }
}
