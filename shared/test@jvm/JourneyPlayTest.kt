package solitaire.app

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.unit.Density
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.Color
import solitaire.app.families.FamilyStore
import solitaire.app.families.LocalLively
import solitaire.app.families.MIN_HEIGHT
import solitaire.app.families.MIN_WIDTH
import solitaire.app.families.SavedTable
import solitaire.app.journey.Garden
import solitaire.app.journey.JourneyStore
import solitaire.app.journey.JourneyWords
import solitaire.app.journey.SavedJourney
import solitaire.app.journey.Spot3
import solitaire.app.journey.site
import solitaire.app.ui.App
import solitaire.engine.families.Act
import solitaire.engine.families.Advisor
import solitaire.engine.families.Caprice
import solitaire.engine.families.FamilyGame
import solitaire.engine.families.FamilySession
import solitaire.engine.families.Journey
import solitaire.engine.families.Place
import solitaire.engine.families.Rival
import solitaire.engine.families.Stop

private val shots = System.getenv("SOLITAIRE_SHOTS")?.let(Path::of)
private val SCALE = if (shots != null) 1.6f else 0.6f

/** Parcourt l'aventure dans la vraie interface, rendue hors écran. */
class JourneyPlayTest {
    private val folder = Files.createTempDirectory("aventure")
    private val store = JourneyStore(PropertiesFile(folder.resolve("aventure.properties")))
    private val tables = FamilyStore(PropertiesFile(folder.resolve("aventure-table.properties")))

    /**
     * [notch] : ce que l'écran cache autour de la zone sûre, dans l'unité de l'interface. La fenêtre s'agrandit d'autant :
     * la zone sûre garde la taille [width] × [height].
     */
    private inner class Screenplay(
        saved: SavedJourney? = null,
        private val width: Float = MIN_WIDTH,
        private val height: Float = MIN_HEIGHT,
        private val notch: Rect = Rect.Zero,
    ) : AutoCloseable {
        val app =
            run {
                saved?.let(store::store)
                GameController(SaveStore(PropertiesFile(folder.resolve("save.properties"))), Sound(available = false))
            }
        val play get() = app.journey
        private val sides =
            WindowInsets(
                (notch.left * SCALE).roundToInt(),
                (notch.top * SCALE).roundToInt(),
                (notch.right * SCALE).roundToInt(),
                (notch.bottom * SCALE).roundToInt(),
            )
        private val scene =
            OffScreen(
                ((width + notch.left + notch.right) * SCALE).roundToInt(),
                ((height + notch.top + notch.bottom) * SCALE).roundToInt(),
                Density(1f),
            ) {
                // Les mimiques au repos tombent au hasard : coupées ici, où l'on vérifie que rien ne bouge au repos.
                CompositionLocalProvider(LocalLively provides false) { App(app, sides) }
            }

        init {
            wait(0.05f)
        }

        fun choose(label: String) {
            app.selectMenu(app.menu.indexOfFirst { it.label == label }.also { check(it >= 0) { "$label absent de ${app.menu.map { m -> m.label }}" } })
            app.activateMenu()
            wait(0.05f)
        }

        fun wait(seconds: Float) = scene.wait(seconds)

        /** Laisse le numéro en cours se terminer, en photographiant ce qu'on lui demande au passage. */
        fun perform(vararg moments: Pair<String, () -> Boolean>) {
            val left = moments.toMutableList()
            var frames = 0
            while (play.cue != null) {
                check(frames++ < 2400) { "le numéro ${play.cue} ne finit pas" }
                wait(0.017f)
                left.firstOrNull()?.takeIf { it.second() }?.let {
                    shot(it.first)
                    left.remove(it)
                }
            }
            wait(0.1f)
            assertTrue(left.isEmpty(), "jamais vu : ${left.map { it.first }}")
        }

        fun shot(name: String) {
            val folder = shots ?: return
            scene.save(folder.resolve("$name.png"))
        }

        private fun send(
            type: PointerEventType,
            at: Offset,
        ) {
            scene.send(type, at * SCALE)
            wait(0.04f)
        }

        fun hover(place: Place) = send(PointerEventType.Move, spot(place))

        fun click(place: Place) = click(spot(place))

        fun click(at: Offset) =
            at.let {
                send(PointerEventType.Move, it)
                send(PointerEventType.Press, it)
                send(PointerEventType.Release, it)
            }

        private fun spot(place: Place) =
            Garden
                .camera(play.show)
                .project(Spot3(place.site.x, place.site.height, place.site.z))
                .let { Offset(it.x + (width - MIN_WIDTH) / 2 + notch.left, it.y + (height - MIN_HEIGHT) / 2 + notch.top) }

        /** Les bords de la fenêtre, là où l'interface ne va pas : le décor doit les couvrir, sans un pixel vide. */
        fun bare(): List<String> {
            val bitmap = Bitmap.makeFromImage(scene.picture())
            val (w, h) = bitmap.width to bitmap.height
            val edges = (0 until h step 7).flatMap { listOf(0 to it, w - 1 to it) } + (0 until w step 7).flatMap { listOf(it to 0, it to h - 1) }
            return edges.filter { (x, y) -> Color.getA(bitmap.getColor(x, y)) < 255 }.map { "${it.first},${it.second}" }
        }

        /** Laisse passer [seconds], en vérifiant les bords de temps en temps. */
        fun watchEdges(
            seconds: Float,
            what: String,
        ) = repeat((seconds * 10).toInt()) {
            wait(.1f)
            val bare = bare()
            assertTrue(bare.isEmpty(), "$what : bords vides en ${bare.take(5)}")
        }

        val idle get() = scene.idle

        /** Termine la table en cours, en jouant bien ou en accusant toujours à tort. */
        fun finishTable(win: Boolean) {
            playTable(win)
            assertEquals(win, play.table.state.won)
        }

        /** Joue de son mieux, sans garantie : contre la Dame, certaines donnes se perdent. */
        fun finishTable() = playTable(win = true)

        private fun playTable(win: Boolean) {
            val table = play.table
            var guard = 0
            if (table.rulesOpen) table.closeRules()
            while (!table.state.over && guard++ < 400) {
                // À la Dame, on demande ce qu'elle a vraiment en main, ou ce qu'elle n'a pas.
                if (table.state.asking) {
                    val asks = table.game.questions(table.state)
                    table.ask(asks.firstOrNull { (it in table.state.hand) == win } ?: asks.first())
                    continue
                }
                val battle = table.state.battle
                if (battle == null) {
                    if (win) table.autoplay() else table.draw()
                    continue
                }
                table.state.fighters
                    .sortedBy { if (win) -it.age else it.age }
                    .take(3)
                    .forEach(table::toggleFighter)
                table.accuse(if (win) battle.lie else (battle.lie + 1) % 3)
                table.fight()
                repeat(4) { table.unveilNext() }
                table.closeVerdict()
            }
            assertTrue(table.state.over)
            wait(0.1f)
        }

        override fun close() = scene.close()
    }

    /** Joue le coup conseillé, comme le ferait un joueur qui suit les indices. */
    private fun solitaire.app.families.FamilyController.autoplay() {
        when (val action = Advisor(game).suggest(state)) {
            null -> draw()
            else -> perform(action)
        }
    }

    private fun saved(
        vararg path: Place,
        seed: Long = 7,
        change: Journey.() -> Journey = { this },
    ) = SavedJourney(Journey(seed, path = path.toList(), sprung = true, drawn = false).change())

    /** SOLITAIRE_SHOTS=dossier : l'entrée du Valet, une image sur trois, pour en faire une animation. */
    @Test
    fun `le Valet passe la tête par le rideau (film)`() {
        val film = shots?.resolve("coucou")?.also { it.createDirectories() } ?: return
        Screenplay().use { on ->
            on.choose("L'aventure")
            var frame = 0
            while (on.play.show.curtain > 0f || on.play.cue != null) {
                check(frame < 400)
                on.shot("coucou/%03d".format(frame++))
                on.wait(.05f)
            }
        }
        assertTrue(film.toFile().list()!!.size > 50)
    }

    /** Comme sur un iPhone en paysage : l'îlot d'un côté, la place symétrique de l'autre, la barre d'accueil en bas. */
    @Test
    fun `with a notch, the scenery still reaches every edge`() {
        Screenplay(notch = Rect(60f, 0f, 60f, 20f)).use { on ->
            on.watchEdges(1.5f, "menu")
            on.shot("n0-menu")
            on.choose("L'aventure")
            on.play.start((1L..99L).first { Journey(it).stop(Place.FrontLeft) == Stop.Table })
            var guard = 0
            while (on.play.cue != null || on.play.show.curtain > 0f) {
                check(guard++ < 300)
                on.watchEdges(.1f, "lever du rideau")
            }
            on.wait(2.5f)
            on.shot("n1-jardins")
            on.click(Place.FrontLeft)
            assertEquals(Place.FrontLeft, store.load().journey?.at, "le clic tombe sur l'étape, malgré l'encoche")
            var dived = false
            while (on.play.cue != null) {
                check(guard++ < 600)
                on.watchEdges(.1f, "traversée et plongée")
                if (!dived && on.play.show.dive > .9f) {
                    on.shot("n2-plongee")
                    dived = true
                }
            }
            assertTrue(on.play.seated)
            on.watchEdges(1f, "table")
            on.shot("n3-table")
            if (on.play.table.rulesOpen) on.play.table.closeRules()
            on.watchEdges(.5f, "table sans règles")
            on.shot("n4-table")
        }
    }

    @Test
    fun `an adventure opens with the curtain, then a table is won and a flag planted`() {
        Screenplay().use { on ->
            on.wait(1.5f)
            on.shot("j00-menu")
            // Rien à reprendre : la carte lance l'aventure tout de suite.
            on.choose("L'aventure")
            assertEquals(Screen.Journey, on.app.screen)
            // La carte est tirée au hasard : on en prend une qui commence par une table, à gauche.
            on.play.start((1L..99L).first { Journey(it).stop(Place.FrontLeft) == Stop.Table })
            on.wait(.4f)
            on.shot("j01-rideau")
            // Avant le lever, le Valet passe la tête par le rideau, regarde autour de lui, puis parle.
            var speaking = 0
            on.perform(
                "j01-coucou" to { on.play.show.peek > .99f && on.play.says == null },
                "j01-coucou-dit" to { on.play.says != null && on.play.show.peek > .99f && ++speaking > 100 },
                "j02-lever" to { on.play.show.curtain < .5f },
            )
            on.shot("j03-depart")
            assertEquals(Place.first, on.play.reachable)
            // Le Valet finit d'abord d'écrire sa bienvenue.
            on.wait(2.5f)
            assertTrue(on.idle, "au repos, la carte ne doit rien redessiner")
            on.hover(Place.FrontLeft)
            on.shot("j04-survol")
            assertEquals(Place.FrontLeft, on.play.show.focus)
            on.click(Place.FrontLeft)
            assertEquals(Place.FrontLeft, store.load().journey?.at, "le choix est sauvegardé tout de suite")
            on.perform(
                "j05-traversee" to { on.play.show.walk > .5f },
                "j06-arrivee" to { on.play.show.walk == 1f && on.play.show.reveal > .4f },
                "j07-plongee-1" to { on.play.show.dive > .25f },
                "j08-plongee-2" to { on.play.show.dive > .5f },
                "j09-plongee-3" to { on.play.show.dive > .72f },
                "j10-plongee-4" to { on.play.show.dive > .85f },
            )
            assertTrue(on.play.seated)
            on.wait(1f)
            on.shot("j11-table")
            assertEquals(FamilyGame.FIRST_SKILLS, on.play.table.game.skills)
            on.finishTable(win = true)
            assertEquals(Journey.REWARD, store.load().journey?.coins)
            on.wait(3.1f)
            on.shot("j12-gagnee")
            on.play.table.confirm()
            on.perform("j13-remontee" to { on.play.show.dive < .5f }, "j14-drapeau" to { on.play.show.plant > .3f })
            on.shot("j15-retour")
            assertEquals(listOf(Place.MiddleLeft, Place.Middle), on.play.reachable)
            on.play.step(1)
            on.wait(.1f)
            on.shot("j16-clavier")
            assertNotNull(on.play.show.focus)
        }
    }

    @Test
    fun `a lost table blows a candle out, and can be played again`() {
        Screenplay(saved(Place.FrontLeft) { copy(settled = false) }).use { on ->
            on.choose("L'aventure")
            on.choose("Reprendre l'aventure")
            assertEquals(listOf(Place.FrontLeft), on.play.reachable)
            on.shot("k01-rejouer")
            on.play.confirm()
            on.perform()
            on.finishTable(win = false)
            assertEquals(2, store.load().journey?.candles)
            on.play.table.confirm()
            on.perform("k02-fumee" to { on.play.show.smoke in .3f..<1f })
            on.shot("k03-eteinte")
            assertEquals(2, on.play.show.candles)
            assertEquals("Jouer", on.play.label(Place.FrontLeft))
            val before = on.play.table.game.seed
            on.click(Place.FrontLeft)
            on.perform()
            assertTrue(before != on.play.table.game.seed)
            // Quitter la table la laisse en plan, sans rien perdre.
            on.play.table.closeRules()
            on.play.table.draw()
            on.play.table.back()
            on.perform()
            assertEquals("Reprendre", on.play.label(Place.FrontLeft))
            on.play.confirm()
            on.perform()
            assertEquals(1, on.play.table.state.waste.size)
            // Une donne qui tourne en rond s'abandonne, en deux clics.
            on.play.table.back()
            on.perform()
            on.shot("k04-abandon")
            on.play.giveUp()
            assertEquals(2, on.play.journey.candles, "le premier clic ne fait que demander")
            on.play.giveUp()
            on.perform()
            assertEquals(1, store.load().journey?.candles)
            assertEquals(1, on.play.show.candles)
            assertEquals("Jouer", on.play.label(Place.FrontLeft))
            assertFalse(on.play.canGiveUp)
        }
    }

    @Test
    fun `the last candle brings the curtain down on the villager`() {
        Screenplay(saved(Place.FrontLeft) { copy(settled = false, candles = 1) }).use { on ->
            on.choose("L'aventure")
            on.choose("Reprendre l'aventure")
            on.play.confirm()
            on.perform()
            on.finishTable(win = false)
            assertNull(store.load().journey, "une aventure perdue ne se reprend pas")
            on.play.table.confirm()
            on.perform("l01-noir" to { on.play.show.blackout == 1f }, "l02-chute" to { on.play.show.curtain in .5f..<1f }, "l03-choc" to { on.play.show.shake in .01f..<.85f })
            on.shot("l04-fin")
            assertNotNull(on.play.board)
            on.play.confirm()
            on.perform()
            assertEquals(Journey.CANDLES, on.play.show.candles)
            assertTrue(
                on.play.journey.path
                    .isEmpty(),
            )
        }
    }

    @Test
    fun `the trapdoor drops the villager to a table, then the stop still happens`() {
        val start = SavedJourney(Journey(8, path = listOf(Place.FrontLeft), drawn = false))
        Screenplay(start).use { on ->
            on.choose("L'aventure")
            on.choose("Reprendre l'aventure")
            on.click(Place.MiddleLeft)
            on.perform("t01-suspendu" to { on.play.show.fall > .4f }, "t02-chute" to { on.play.show.fall > .8f }, "t03-trou" to { on.play.show.dive > .5f }, "t04-trou" to { on.play.show.dive > .8f })
            assertTrue(on.play.seated)
            on.finishTable(win = true)
            on.play.table.confirm()
            on.perform()
            on.shot("t05-peintre")
            assertEquals(Stop.Painter, on.play.journey.pending)
            val lesson = on.play.journey.lessons[0]
            on.play.confirm()
            on.wait(.1f)
            on.shot("t06-appris")
            assertTrue(lesson in store.load().skills)
            on.play.confirm()
            on.perform()
            on.shot("t07-suite")
            assertEquals(listOf(Place.BackLeft), on.play.reachable)
        }
    }

    @Test
    fun `every other stop has something to do`() {
        for ((name, path, change) in listOf<Triple<String, List<Place>, Journey.() -> Journey>>(
            Triple("souper", listOf(Place.FrontRight, Place.MiddleRight)) { copy(candles = 2) },
            Triple("marchand", listOf(Place.FrontLeft, Place.MiddleLeft, Place.BackLeft)) { copy(coins = 16, candles = 2, passes = 1) },
            Triple("rencontre", listOf(Place.FrontRight)) { copy(coins = 5) },
            Triple("rencontre2", listOf(Place.FrontRight, Place.Middle, Place.BackRight)) { copy(coins = 5) },
        )) {
            Screenplay(saved(*path.toTypedArray()) { copy(settled = false).change() }).use { on ->
                on.choose("L'aventure")
                on.choose("Reprendre l'aventure")
                on.wait(.1f)
                on.shot("e-$name")
                val before = on.play.journey
                on.play.confirm()
                on.wait(.1f)
                on.shot("e-$name-2")
                assertTrue(before != on.play.journey)
                if (name == "marchand") on.play.pick(2) else on.play.confirm()
                on.perform()
                assertTrue(on.play.journey.settled && on.play.reachable.isNotEmpty())
            }
        }
    }

    @Test
    fun `the valet's duel ends the first act, and the scenery changes in full view`() {
        Screenplay(saved(Place.FrontLeft, Place.Middle, Place.BackRight)).use { on ->
            on.choose("L'aventure")
            on.choose("Reprendre l'aventure")
            on.shot("d01-avant")
            on.click(Place.Throne)
            on.perform("d02-trone" to { on.play.show.walk == 1f }, "d03-annonce" to { on.play.bill != null && on.play.show.curtain == 1f && on.play.show.shake == 0f }, "d04-lever" to { on.play.seated && on.play.show.curtain < .5f })
            assertEquals(Journey.DUEL_PATIENCE, on.play.table.state.patience)
            on.finishTable(win = true)
            assertEquals(1, store.load().acts)
            on.play.table.confirm()
            on.perform(
                "d05-trappe" to { on.play.show.unseat > .5f },
                "d05-manches" to { on.play.show.sleeves > .3f },
                "d06-demontage" to { on.play.show.change > .3f },
                "d06-scene-nue" to { on.play.show.change > .49f },
                "d06-montage" to { on.play.show.change > .72f },
                "d07-enseigne" to { on.play.show.sign > .99f && on.play.show.change == 0f },
                "d08-la-dame" to { on.play.show.peek > .9f && on.play.says != null },
            )
            assertEquals(0f, on.play.show.curtain, "les décors changent à vue, sans rideau")
            on.wait(3f)
            on.shot("d09-salons")
            assertEquals(Act.Salons, on.play.journey.act)
            assertEquals(Act.Salons, store.load().journey?.act)
            assertFalse(on.play.journey.over)
            assertEquals(Place.first.toSet(), on.play.reachable.toSet())
        }
    }

    @Test
    fun `a stray click never spoils the change of scenery, only its button skips it`() {
        Screenplay(saved(Place.FrontLeft, Place.Middle, Place.BackRight, Place.Throne) { copy(settled = false) }).use { on ->
            on.choose("L'aventure")
            on.choose("Reprendre l'aventure")
            on.play.confirm()
            on.perform()
            on.finishTable(win = true)
            // Le double-clic sur « Continuer », puis des clics et des touches un peu partout.
            on.play.table.confirm()
            on.play.hurry()
            repeat(10) {
                on.click(Offset(620f, 400f))
                on.play.confirm()
                on.play.back()
                on.wait(.3f)
            }
            assertEquals(Act.Gardens, on.play.show.act, "à quatre secondes, le Valet est encore dans son fauteuil")
            assertEquals(0f, on.play.show.change)
            on.shot("d11-passer")
            on.click(Offset(1160f, 748f))
            on.wait(.7f)
            assertNull(on.play.cue, "« Passer » saute à la fin")
            assertFalse(on.play.cinematic)
            assertEquals(Act.Salons, store.load().journey?.act)
            val show = on.play.show
            assertEquals(listOf(0f, 0f, 0f, 0f, 0f, 0f), listOf(show.change, show.close, show.veil, show.sign, show.peek, show.fade))
            assertNotNull(on.play.says, "la Dame annonce quand même son caprice")
            assertEquals(Place.first.toSet(), on.play.reachable.toSet())
            on.shot("d12-passee")
        }
    }

    @Test
    fun `the opening can be skipped too`() {
        Screenplay().use { on ->
            on.choose("L'aventure")
            on.click(Offset(620f, 400f))
            on.wait(.5f)
            assertEquals(1f, on.play.show.curtain)
            on.click(Offset(1160f, 748f))
            on.wait(.7f)
            assertNull(on.play.cue)
            assertEquals(0f, on.play.show.curtain)
            assertNull(on.play.bill)
            assertEquals(Place.first, on.play.reachable)
        }
    }

    /** SOLITAIRE_SHOTS=dossier : l'entracte, une image tous les dixièmes de seconde. */
    @Test
    fun `les décors changent à vue, en film`() {
        shots?.resolve("entracte")?.createDirectories() ?: return
        Screenplay(saved(Place.FrontLeft, Place.Middle, Place.BackRight, Place.Throne) { copy(settled = false) }).use { on ->
            on.choose("L'aventure")
            on.choose("Reprendre l'aventure")
            on.play.confirm()
            on.perform()
            on.finishTable(win = true)
            on.play.table.confirm()
            var frame = 0
            while (on.play.cue != null) {
                check(frame < 500)
                on.shot("entracte/%03d".format(frame++))
                on.wait(.1f)
            }
        }
    }

    @Test
    fun `a drawn map can be played from the curtain to the duel`() {
        for (seed in 1L..6L) {
            for (act in Act.entries) {
                Screenplay(SavedJourney(Journey(seed, act = act, sprung = true))).use { on ->
                    on.choose("L'aventure")
                    on.choose("Reprendre l'aventure")
                    on.wait(.1f)
                    on.shot("m-$act-$seed")
                    // On voit deux rangs devant soi, et l'on peut se renseigner sur ce qu'on n'atteint pas encore.
                    on.hover(Place.Middle)
                    on.wait(.1f)
                    assertEquals(null to Place.Middle, on.play.show.focus to on.play.show.glimpse)
                    if (seed == 1L) {
                        on.shot("m-$act-apercu")
                        on.hover(Place.Throne)
                        on.wait(.1f)
                        on.shot("m-$act-caprice")
                    }
                    while (on.play.journey.choices
                            .isNotEmpty() && on.play.journey.row < 3
                    ) {
                        val place = on.play.journey.choices[(seed % 2).toInt().coerceAtMost(on.play.journey.choices.lastIndex)]
                        val name = JourneyWords.name(on.play.journey.stop(place))
                        if (!on.play.journey.masked(place)) assertEquals(name, on.play.label(place))
                        on.click(place)
                        on.perform()
                        if (on.play.journey.row == 1) on.shot("m-$act-$seed-rang1")
                        if (on.play.seated) {
                            // La Dame gagne parfois, même en trichant : on lui laisse alors sa bougie et l'on rejoue.
                            on.finishTable()
                            on.play.table.confirm()
                            on.perform()
                            if (!on.play.journey.settled) break
                        } else {
                            on.play.pick(
                                on.play.board!!
                                    .options.indices
                                    .last {
                                        on.play.board!!
                                            .options[it]
                                            .enabled
                                    },
                            )
                            on.play.board?.let { on.play.confirm() }
                            on.perform()
                        }
                        assertTrue(on.play.journey.settled, "$seed $act $name")
                        assertEquals(on.play.journey, store.load().journey)
                    }
                }
            }
        }
    }

    @Test
    fun `the valet announces his whim, and his hostage is in the cage`() {
        val seed = (1L..40L).first { Journey(it).caprice == Caprice.Hostage }
        Screenplay(saved(Place.FrontLeft, Place.Middle, Place.BackRight, Place.Throne, seed = seed) { copy(settled = false) }).use { on ->
            on.choose("L'aventure")
            on.choose("Reprendre l'aventure")
            on.play.confirm()
            on.perform()
            on.wait(.3f)
            on.shot("c01-regles")
            on.play.table.closeRules()
            on.wait(2.5f)
            on.shot("c02-otage")
            assertEquals(1, on.play.table.state.hostages.size)
            on.play.table.draw()
            on.play.table.back()
            on.perform()
            on.play.confirm()
            on.perform()
            assertEquals(1 to 1, on.play.table.state.hostages.size to on.play.table.state.moves, "une table reprise garde son caprice")
        }
        Screenplay(SavedJourney()).use { on ->
            on.choose("L'aventure")
            on.perform()
            assertEquals(JourneyWords.warning(on.play.journey.caprice), on.play.says)
            on.wait(4f)
            on.shot("c03-annonce")
        }
    }

    @Test
    fun `the Lady's duel ends the adventure`() {
        Screenplay(saved(Place.FrontRight, Place.MiddleRight, Place.BackRight) { copy(act = Act.Salons) }).use { on ->
            on.choose("L'aventure")
            on.choose("Reprendre l'aventure")
            on.click(Place.Throne)
            on.perform()
            assertEquals(Rival.Lady, on.play.table.rival)
            assertEquals(Journey.DUEL_PATIENCE, on.play.table.state.patience)
            val table = on.play.table
            if (table.rulesOpen) table.closeRules()
            // Elle ne garde que les cartes qu'on lui demande : on gagne en devinant juste à chaque manche.
            var guard = 0
            while (!table.state.over && guard++ < 400) {
                if (table.state.asking) {
                    table.ask(table.state.hand.firstOrNull { table.game.canAsk(table.state, it) } ?: table.game.questions(table.state).first())
                } else {
                    table.draw()
                }
            }
            if (!table.state.won) return@use
            on.wait(.2f)
            assertEquals(1, store.load().acts, "un acte de plus de terminé")
            on.play.table.confirm()
            on.perform()
            on.shot("d10-victoire")
            assertTrue(on.play.journey.won)
            on.play.pick(1)
            on.wait(.1f)
            assertEquals(Screen.Menu, on.app.screen)
        }
    }

    @Test
    fun `at the masked ball, the next stops wear a domino`() {
        // La graine 7 tire le bal masqué, au deuxième rang.
        Screenplay(saved(Place.FrontLeft, seed = 7) { copy(act = Act.Salons) }).use { on ->
            assertEquals(2, on.play.journey.maskedRow)
            on.choose("L'aventure")
            on.choose("Reprendre l'aventure")
            on.perform()
            on.hover(Place.Middle)
            on.wait(.3f)
            on.shot("s02-bal-masque")
            assertTrue(on.play.reachable.all { on.play.journey.masked(it) })
            assertEquals(JourneyWords.MASKED, on.play.label(Place.Middle))
            on.click(Place.Middle)
            on.perform()
            assertFalse(on.play.journey.masked(Place.Middle))
        }
    }

    @Test
    fun `her notebook marks two of our hidden cards`() {
        // La graine 8 tire le carnet : à la première table des salons, elle a lu deux de nos cartes.
        Screenplay(saved(seed = 8) { copy(act = Act.Salons) }).use { on ->
            assertEquals(Caprice.Notebook, on.play.journey.caprice)
            on.choose("L'aventure")
            on.choose("Reprendre l'aventure")
            on.click(Place.FrontLeft)
            on.perform()
            val table = on.play.table
            if (table.rulesOpen) {
                on.shot("s03-regles-carnet")
                table.closeRules()
            }
            on.wait(1.5f)
            on.shot("s04-carnet")
            assertEquals(Journey.SPIED, table.state.spied.size)
            assertEquals(FamilyGame.HAND - 1, table.state.hand.size)
            while (!table.state.asking && !table.state.over) table.draw()
            while (table.state.asking) table.ask(table.game.questions(table.state).first())
            on.wait(1f)
            on.shot("s05-elle-se-sert")
        }
    }

    @Test
    fun `the salons of the Lady`() {
        Screenplay(saved(Place.FrontLeft) { copy(act = Act.Salons) }).use { on ->
            on.choose("L'aventure")
            on.choose("Reprendre l'aventure")
            on.perform()
            on.wait(.5f)
            on.shot("s01-salons")
            assertEquals(Act.Salons, on.play.show.act)
        }
    }

    @Test
    fun `the stage fits any window`() {
        for ((name, width, height) in listOf(Triple("large", 1700f, 780f), Triple("haute", 1240f, 1000f))) {
            Screenplay(saved(Place.FrontLeft), width, height).use { on ->
                on.wait(1.5f)
                on.shot("w-$name-menu")
                on.choose("L'aventure")
                on.choose("Reprendre l'aventure")
                on.wait(.1f)
                on.shot("w-$name")
                on.click(Place.Middle)
                assertEquals(Place.Middle, on.play.journey.at)
                on.perform()
                on.play.table.closeRules()
                on.wait(1.5f)
                on.shot("w-$name-table")
            }
        }
    }

    @Test
    fun `an old or broken save never blocks the game`() {
        val file = folder.resolve("aventure.properties")
        Files.writeString(file, "seed=4\npath=FrontLeft Throne\nskills=2,4,6,99\nacts=2")
        assertNull(store.load().journey)
        assertEquals(setOf(2, 4, 6) to 2, store.load().let { it.skills to it.acts })
        Files.writeString(folder.resolve("aventure-table.properties"), "seed=5\nallSkills=false\nactions=")
        assertEquals(SavedTable(5, solitaire.engine.families.TableRules(FamilyGame.FIRST_SKILLS)), tables.load())
        assertTrue(FamilySession(tables.load().rules.game(5)).state.stock.isNotEmpty())
    }
}
