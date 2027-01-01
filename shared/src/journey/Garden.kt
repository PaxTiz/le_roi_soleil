package solitaire.app.journey

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import solitaire.app.Still
import solitaire.app.blurred
import solitaire.app.families.LadyLayers
import solitaire.app.families.LadyMotion
import solitaire.app.families.ValetLayers
import solitaire.app.families.ValetMotion
import solitaire.app.families.lady
import solitaire.app.families.valet
import solitaire.app.journey.FrontStage.peek
import solitaire.app.journey.Pen.Companion.INK
import solitaire.app.journey.Pen.Companion.NIGHT
import solitaire.app.journey.Pen.Companion.ring
import solitaire.engine.families.Act
import solitaire.engine.families.Place
import solitaire.engine.families.Stop

/** Une estrade : où elle est, sa hauteur et son rayon. */
internal class Site(
    val x: Float,
    val z: Float,
    val height: Float,
    val radius: Float,
)

internal val Place.site: Site
    get() =
        when (this) {
            Place.FrontLeft -> frontLeft
            Place.FrontRight -> frontRight
            Place.MiddleLeft -> middleLeft
            Place.Middle -> middle
            Place.MiddleRight -> middleRight
            Place.BackLeft -> backLeft
            Place.BackRight -> backRight
            Place.Throne -> throne
        }
private val frontLeft = Site(-2.68f, 3.5f, .60f, 1.38f)
private val frontRight = Site(3.29f, 3.7f, .85f, 1.25f)
private val middleLeft = Site(-4.64f, 6.8f, 1.25f, 1.22f)
private val middle = Site(-.43f, 6.3f, .95f, 1.29f)
private val middleRight = Site(4.76f, 6.7f, 1.35f, 1.20f)
private val backLeft = Site(-3.29f, 10f, 1.80f, 1.14f)
private val backRight = Site(1.16f, 9.2f, 1.60f, 1.14f)
private val throne = Site(4.03f, 11.3f, 2.75f, 1.48f)

/** Fond de la scène. */
internal const val BACK = 12.3f

/** Une passerelle. [from] est nul quand elle part de l'avant-scène. */
internal data class Bridge(
    val from: Place?,
    val to: Place,
) {
    val start = shore(from, to.site.x, to.site.z)
    val end = shore(to, from?.site?.x ?: 0f, from?.site?.z ?: .6f)
    private val length = flatDistance(start, end)
    val sideX = -(end.z - start.z) / length
    private val sideZ = (end.x - start.x) / length
    val steps = maxOf(5, (length / .24f).toInt())
    val along get() = length
    val depth = (start.z + end.z) / 2

    /** Le tablier est légèrement bombé. [side] : écart avec l'axe ; [up] : hauteur au-dessus des planches. */
    fun on(
        t: Float,
        side: Float = 0f,
        up: Float = 0f,
    ) = Spot3(
        start.x + (end.x - start.x) * t + sideX * side,
        start.y + (end.y - start.y) * t + .10f * length * sin(PI.toFloat() * t) + up,
        start.z + (end.z - start.z) * t + sideZ * side,
    )

    /** Position des lanternes, sauf celle qui cacherait la table de l'avant-scène. */
    val lanterns = listOf(.04f, .96f).flatMap { t -> listOf(-HALF, HALF).filterNot { from == null && t > .5f && it * sideX < 0 }.map { on(t, it, .46f) } }

    companion object {
        const val HALF = .36f
        val all = Place.first.map { Bridge(null, it) } + Place.entries.flatMap { a -> a.next.map { Bridge(a, it) } }

        private fun shore(
            place: Place?,
            x: Float,
            z: Float,
        ): Spot3 {
            if (place == null) return Spot3(x * .42f, 0f, 1.15f)
            val site = place.site
            val d = hypot(x - site.x, z - site.z)
            return Spot3(site.x + (x - site.x) / d * site.radius * .93f, site.height, site.z + (z - site.z) / d * site.radius * .93f)
        }
    }
}

/**
 * La scène des deux actes : les jardins du Valet, puis les salons de la Dame. Les estrades et les passerelles ne
 * bougent pas ; seuls les décors changent. Tout est dessiné à partir de l'état du [Show].
 */
internal object Garden {
    /** Où se tient le joueur à cette étape. */
    fun standAt(place: Place?): Spot3 =
        when (place) {
            null -> Spot3(0f, 0f, 1.05f)
            Place.FrontLeft -> Spot3(place.site.x + .30f, place.site.height, place.site.z - .45f)
            Place.Throne -> Spot3(place.site.x - .85f, place.site.height, place.site.z - .7f)
            else -> Spot3(place.site.x - .56f, place.site.height, place.site.z - .5f)
        }

    /** Le pied de l'objet posé sur l'estrade. */
    fun propAt(place: Place) = place.site.let { if (place == Place.FrontLeft) Spot3(it.x - .5f, it.height, it.z + .12f) else Spot3(it.x, it.height, it.z + .05f) }

    /** Position du joueur entre deux étapes, et longueur de passerelle déjà parcourue. */
    fun walker(
        from: Place?,
        to: Place,
        t: Float,
    ): Pair<Spot3, Float> {
        val bridge = Bridge(from, to)
        return when {
            t <= .2f -> standAt(from).toward(bridge.start, t / .2f) to 0f
            t <= .85f -> ((t - .2f) / .65f).let { bridge.on(it, up = .05f * sin(PI.toFloat() * it)) to it }
            else -> bridge.end.toward(standAt(to), (t - .85f) / .15f) to 1f
        }
    }

    private fun view(place: Place?): Spot3 {
        val row = place?.row ?: 0
        return Spot3((place?.site?.x ?: 0f) * .07f, .25f * maxOf(0, row - 1), floatArrayOf(0f, 0f, 1.1f, 1.9f, 2.4f)[row])
    }

    /** Ce que la caméra regarde pendant une plongée : le tapis de jeu, le trou de la trappe, ou le trône. */
    private fun target(show: Show): Pair<Spot3, Float> {
        val place = show.at ?: return standAt(null) to 1f
        return when {
            show.fall > 0f -> standAt(place) to HOLE
            show.stop(place) == Stop.Table -> propAt(place) + Spot3(0f, .08f + FELT_HEIGHT, 0f) to FELT_RADIUS
            else -> Spot3(place.site.x, place.site.height, place.site.z) to 1f
        }
    }

    fun camera(show: Show): Camera {
        val from = view(show.path.dropLast(1).lastOrNull())
        val eye =
            if (show.change > 0f) {
                view(Place.Throne).toward(view(null), show.machinery.retreat)
            } else if (show.path.isEmpty()) {
                from
            } else {
                from.toward(view(show.at), smooth(show.walk))
            }
        val (target, radius) = target(show)
        return Camera.following(eye.x, eye.y, eye.z).dive(target, show.dive, radius)
    }

    /** Le gros plan sur le trône : la scène entière grandit de [zoom] fois, puis glisse de ([x], [y]). */
    private class Shot(
        val zoom: Float,
        val x: Float,
        val y: Float,
    )

    private fun shot(show: Show): Shot {
        if (show.close <= 0f) return Shot(1f, 0f, 0f)
        val site = Place.Throne.site
        val p = camera(show).project(Spot3(site.x, site.height + 1.35f, site.z))
        val zoom = 1 + 1.6f * show.close
        return Shot(zoom, p.x + (770 - p.x) * show.close - p.x * zoom, p.y + (415 - p.y) * show.close - p.y * zoom)
    }

    /** Un point du décor à l'écran, gros plan compris. */
    fun onScreen(
        show: Show,
        p: Spot3,
    ): Offset =
        shot(show).let {
            val at = camera(show).project(p)
            Offset(at.x * it.zoom + it.x, at.y * it.zoom + it.y)
        }

    /** Le contour d'une estrade et de son objet, pour savoir ce que la souris désigne. */
    fun outline(
        camera: Camera,
        place: Place,
    ): List<Offset> {
        val site = place.site
        val volume = deck(site).flatMap { listOf(it, it.copy(y = site.height)) } + ring(site.x, site.height + if (place == Place.Throne) 3f else 1.5f, site.z, .5f, 8)
        return hullOf(volume.map(camera::project))
    }

    private fun deck(
        site: Site,
        k: Float = 1f,
        y: Float = 0f,
    ) = List(8) {
        val a = PI.toFloat() * (2 * it + 1) / 8
        Spot3(site.x + site.radius * k * cos(a), y, site.z + site.radius * k * sin(a))
    }

    // --- La scène entière ---

    /** Le Valet et la Dame animés, le décor, et le trépignement du villageois : posés par l'écran le temps d'un dessin. */
    private var valet: ValetMotion? = null
    private var lady: LadyMotion? = null
    private var salons = false
    private var stamp = 0f
    private var works = Machinery(0f)

    /** [window] : ce que montre la fenêtre. Avec lui, le décor et la lumière sont gardés en images tant que rien ne change. */
    fun draw(
        pen: Pen,
        show: Show,
        valet: ValetMotion? = null,
        stamp: Float = 0f,
        lady: LadyMotion? = null,
        peeker: ((Pen) -> Unit)? = null,
        window: Rect? = null,
    ) {
        this.valet = valet
        this.lady = lady
        this.salons = show.act == Act.Salons
        this.stamp = stamp
        this.works = show.machinery
        pen.camera = camera(show)
        val shot = shot(show)
        pen.canvas.save()
        pen.canvas.translate(shot.x, shot.y)
        pen.canvas.scale(shot.zoom, shot.zoom)
        val calm = 1 - smooth(show.dive * 2.2f)
        val lanterns = Bridge.all.filter { show.travelled(it) > 0f || show.openness(it) > .5f }.flatMap { it.lanterns }
        val player = show.player
        val light = Light(show, lanterns, player, calm)
        if (window != null && settled(show)) {
            fun keep(
                still: Still,
                mode: BlendMode,
                draw: (Pen) -> Unit,
            ) = pen.still(still, show.pose, window.left, window.top, window.width, window.height, mode, draw)
            keep(scenery, BlendMode.SrcOver) { it.scenery(show, occupied = false) }
            pen.occupant(show)
            keep(received, SHADE) { it.received(light) }
        } else {
            pen.scenery(show, occupied = true)
            pen.layer(MULTIPLY) { pen.received(light) }
        }
        pen.beams(light)
        if (calm > 0f) {
            for (p in lanterns) pen.lantern(p)
            for (p in lanterns) pen.at(p).let { pen.glow(it.x, it.y, 46f, 46f, EMBER, calm) }
            pen.dust(player, calm)
        }
        if (show.sleeves > 0f) Place.Throne.site.let { pen.sleeves(Spot3(it.x, it.height + .22f, it.z), show.sleeves) }
        // Celle qui passe la tête par le rideau de sa loge.
        if (show.peek > 0f && show.curtain <= 0f && peeker != null) {
            Place.Throne.site.let { site ->
                pen.standing(Spot3(site.x, site.height + 1.42f, site.z + .1f), .7f) { pen.peek(show.peek, 0f, 0f, peeker) }
            }
        }
        if (works.running) pen.cloud(works.cloud, works.sway, front = false)
        if (works.running && !works.aboard) pen.cloud(works.cloud, works.sway, front = true)
        if (show.blackout < 1f) pen.villager(show, player)
        if (works.running && works.aboard) pen.cloud(works.cloud, works.sway, front = true)
        if (show.blackout > 0f) pen.flood(NIGHT, show.blackout * .93f)
        pen.canvas.restore()
    }

    private val scenery = Still()
    private val received = Still()
    private var last: List<Any?>? = null
    private var held = 0

    /**
     * La scène est-elle au repos : la même depuis deux images, ou derrière le rideau, sans numéro en cours ? Pendant une
     * animation, garder des images qui ne serviraient qu'une fois coûterait plus cher que de tout dessiner. Une seule image
     * ne suffit pas : un numéro change souvent la scène une image avant que son animation démarre.
     */
    private fun settled(show: Show): Boolean {
        val pose = show.pose
        held = if (pose == last) held + 1 else 0
        last = pose
        return (held >= 2 || show.curtain > 0f) && !works.running && show.close == 0f && show.unseat == 0f
    }

    /** Le décor, sous la lumière. Le trône est vide s'il n'est pas [occupied] : on y dessine alors l'occupant à part. */
    private fun Pen.scenery(
        show: Show,
        occupied: Boolean,
    ) {
        flood(HALL)
        if (works.running) backstage(show.change * 1500, works.fly)
        if (works.fly < 1f) {
            raised(FLIES * works.fly) {
                backdrop()
                if (works.fly > 0f) batten()
            }
        }
        boards()
        painted()
        carpet(show)
        if (works.running) works.cloud.let { p -> at(Spot3(p.x, 0f, p.z)).let { oval(it.x, it.y, 96f - 6 * p.y, 40f - 3 * p.y, NIGHT, .38f - .03f * p.y) } }
        val parts =
            Place.entries.map { it.site.z - it.site.radius * .95f to { estrade(it, show, occupied) } } +
                Bridge.all.map { it.depth to { bridge(it, show) } }
        parts.sortedByDescending { it.first }.forEach { it.second() }
        if (show.fall > 0f) hole(show)
    }

    // --- Le théâtre ---

    private fun Pen.backdrop() {
        val sheet = listOf(Spot3(-6.6f, 0f, BACK), Spot3(6.6f, 0f, BACK), Spot3(6.6f, 9f, BACK), Spot3(-6.6f, 9f, BACK))
        if (sheet.any { camera.depth(it.y, it.z) < 2f }) return
        val path = outline(sheet)
        if (salons) return gallery(path, SUN_X)
        val top = at(sheet[3]).y
        val bottom = at(sheet[0]).y
        canvas.drawPath(path, Paint().apply { shader = linear(0f, top, 0f, bottom, 0f to 0xFFDD6A4E.toInt(), 1f to 0xFFFFDC92.toInt()) })
        line(path, 4f)
        clip(path) {
            val sun = at(Spot3(SUN_X, 4.9f, BACK))
            at(sun.x, sun.y) {
                for (i in 0 until 18) at(0f, 0f, turn = i * 20f) { fill(RAY, 0xFFFFF1C0.toInt(), .3f) }
                for (a in 0 until 360 step 15) at(0f, 0f, turn = a.toFloat()) { shape(if (a % 30 == 0) LONG_POINT else SHORT_POINT, Tint.GOLD, 3f) }
                coin(0f, 0f, 44f, 0xFFF2BD4A.toInt(), 5f)
            }
            val wall = 0xFFF0D6A0.toInt()
            val roof = 0xFF5B6A94.toInt()
            val pane = 0xFFA8743F.toInt()
            for (s in listOf(-1f, 1f)) {
                wall(s * -1f, s * 7f, 0f, .55f, BACK, 0xFF7F9A55.toInt(), 2f)
                wall(s * 1.2f, s * 5.4f, .4f, 1.75f, BACK, wall, 2.4f)
                roof(s * 1.2f, s * 5.4f, s * 1.2f, s * 5.1f, 1.75f, 2.3f, roof)
                repeat(7) { wall(s * (1.5f + it * .55f), s * (1.72f + it * .55f), .75f, 1.4f, BACK, pane, 1.4f) }
            }
            wall(-1.35f, 1.35f, .4f, 2.1f, BACK, wall, 2.4f)
            roof(-1.5f, 1.5f, -1.1f, 1.1f, 2.1f, 2.85f, roof)
            for (u in listOf(-.95f, -.48f, .48f, .95f)) wall(u - .13f, u + .13f, .8f, 1.65f, BACK, pane, 1.4f)
            wall(-.2f, .2f, .4f, 1.5f, BACK, pane, 1.4f)
            for ((x, y, k) in listOf(Triple(-4.6f, 3.9f, .8f), Triple(.2f, 4.6f, .9f))) at(Spot3(x, y, BACK)).let { p -> at(p.x, p.y, k) { fill(CLOUD, 0xFFFFF6DC.toInt(), .85f) } }
        }
    }

    private fun Pen.roof(
        x0: Float,
        x1: Float,
        t0: Float,
        t1: Float,
        low: Float,
        high: Float,
        color: Int,
    ) = face(listOf(Spot3(x0, low, BACK), Spot3(x1, low, BACK), Spot3(t1, high, BACK), Spot3(t0, high, BACK)), color, 2.4f)

    /** La perche qui leste la toile, visible quand elle quitte le plancher. */
    private fun Pen.batten() = rod(listOf(Spot3(-6.7f, .04f, BACK), Spot3(6.7f, .04f, BACK)), .12f, Tint.WOOD_LIGHT)

    private fun Pen.boards() {
        floor(-9.5f, 9.5f, -.5f, BACK, 0f, 0xFFA86F42.toInt(), 4f)
        for (i in -19 until 20) stroke(listOf(at(Spot3(i * .5f, 0f, -.5f)), at(Spot3(i * .5f, 0f, BACK))), 1.8f, 0xFF6F4526.toInt())
    }

    /** Le plancher peint de l'acte. Pendant le changement, un rouleau l'emporte vers le fond, puis ramène le suivant. */
    private fun Pen.painted() {
        if (works.running) for (place in Place.entries) face(deck(place.site), BOARD, 1.8f)
        if (works.bare <= 0f) return cloth()
        if (works.bare >= 1f) return
        val edge = 1.75f + 10.35f * works.bare
        val rest = outline(listOf(Spot3(-7.2f, 0f, edge), Spot3(7.2f, 0f, edge), Spot3(7.2f, 0f, 12.3f), Spot3(-7.2f, 0f, 12.3f)))
        clip(rest) { cloth() }
        roll(edge, works.bare)
    }

    /** Un parterre de broderie, peint sur une toile clouée au plancher. Dans les salons, un parquet de Versailles. */
    private fun Pen.cloth() {
        if (salons) return parquet()
        floor(-6.9f, 6.9f, 1.75f, 12.1f, .01f, 0xFF47743F.toInt(), 3f)

        fun stroke(
            points: List<Spot3>,
            width: Float,
            color: Int,
            alpha: Float = 1f,
        ) = trace(points).let { line(it, width, color, alpha) }
        for ((d, w) in listOf(.16f to 5f, .34f to 2f)) {
            stroke(
                listOf(-6.9f + d to 1.75f + d, 6.9f - d to 1.75f + d, 6.9f - d to 12.1f - d, -6.9f + d to 12.1f - d, -6.9f + d to 1.75f + d).map { Spot3(it.first, .015f, it.second) },
                w,
                0xFFE2CF9A.toInt(),
                .8f,
            )
        }
        for (scroll in SCROLLS) {
            stroke(scroll, 7f, 0xFF5F9150.toInt())
            stroke(scroll, 2.2f, 0xFFA9C77C.toInt(), .7f)
        }
        for (i in 0..20) at(Spot3(-6.85f + 13.7f * i / 20, .02f, 1.81f)).let { dot(it.x, it.y, 2.4f, Tint.GOLD) }
    }

    /** Le tapis rouge de l'avant-scène : il se déroule vers la première passerelle choisie. */
    private fun Pen.carpet(show: Show) {
        val first = show.path.firstOrNull()
        val part =
            if (first == null) {
                0f
            } else if (show.change > 0f) {
                works.carpet(0, show.path.size)
            } else if (show.path.size > 1) {
                1f
            } else {
                smooth(show.walk / .2f)
            }
        val reach = (first?.site?.x ?: 0f) * .42f
        val points =
            listOf(Spot3(0f, 0f, -.5f), Spot3(0f, 0f, .1f)) +
                if (first == null) listOf(Spot3(0f, 0f, 1.35f)) else listOf(Spot3(reach * .31f * part, 0f, .65f), Spot3(reach * .82f * part, 0f, 1.15f))

        fun edge(half: Float): List<Spot3> {
            val sides =
                points.indices.map { i ->
                    val a = points[maxOf(i - 1, 0)]
                    val b = points[minOf(i + 1, points.lastIndex)]
                    val d = flatDistance(a, b)
                    val nx = -(b.z - a.z) / d * half
                    val nz = (b.x - a.x) / d * half
                    points[i].let { Spot3(it.x + nx, 0f, it.z + nz) to Spot3(it.x - nx, 0f, it.z - nz) }
                }
            return sides.map { it.first } + sides.reversed().map { it.second }
        }
        face(edge(.30f), Tint.GOLD, 0f)
        face(edge(.24f), Tint.RED, 0f)
    }

    // --- Les estrades ---

    /** Une estrade et ce qu'elle porte. Pendant le changement, elle passe par sa trappe. */
    private fun Pen.estrade(
        place: Place,
        show: Show,
        occupied: Boolean,
    ) {
        val site = place.site
        val up = works.deck(place)
        val open = works.trap(place)
        val sunk = (1 - up) * Machinery.depth(place)
        if (works.running && (open > 0f || (up < 1f && !salons))) trapdoor(deck(site, 1.03f), site.x, site.radius * 1.03f, if (up < 1f && up > 0f) 1f else open, if (salons) PARQUET else BOARD)
        val h = (site.height - sunk).coerceAtLeast(0f)
        if (h > 0f) face(deck(site).map { Spot3(it.x + h * .6f, 0f, it.z + h * .25f) }, NIGHT, 0f, .3f)
        aboveFloor(place) {
            platform(place)
            onTop(place, show, occupied)
        }
    }

    /** Dessine une estrade à sa hauteur du moment : ce qui est passé sous le plancher ne se voit plus. */
    private inline fun Pen.aboveFloor(
        place: Place,
        draw: () -> Unit,
    ) {
        val up = works.deck(place)
        if (up <= 0f) return
        if (up >= 1f) return draw()
        val well = hull(deck(place.site, 1.03f).flatMap { listOf(it, it.copy(y = 9f)) })
        clip(well) { raised(-(1 - up) * Machinery.depth(place)) { draw() } }
    }

    private fun Pen.platform(place: Place) {
        val site = place.site
        val base = deck(site)
        val h = site.height
        val royal = place == Place.Throne
        // Les pans tournés vers la salle, du plus lointain au plus proche.
        for (i in listOf(7, 3, 4, 6, 5)) {
            val a = base[i]
            val b = base[(i + 1) % 8]
            val mx = (a.x + b.x) / 2
            val mz = (a.z + b.z) / 2
            if ((mx - site.x) * (mx - camera.eyeX) + (mz - site.z) * (mz - camera.eyeZ) > 0) continue
            val dark = i >= 6
            val wood = if (dark) 0xFFB07D45.toInt() else 0xFFD9A866.toInt()
            val cream = if (dark) 0xFFCBA873.toInt() else Tint.STONE

            fun on(
                k: Float,
                y: Float,
            ) = Spot3(a.x + (b.x - a.x) * k, y, a.z + (b.z - a.z) * k)

            fun panel(
                k0: Float,
                k1: Float,
                y0: Float,
                y1: Float,
                color: Int,
                width: Float,
            ) = face(listOf(on(k0, y0), on(k1, y0), on(k1, y1), on(k0, y1)), color, width)
            if (royal) {
                panel(0f, 1f, 0f, h, cream, 2.8f)
                for ((low, high) in listOf(.2f to 1.15f, 1.32f to 2.3f)) panel(.14f, .86f, low, high, if (dark) Tint.RED_DARK else Tint.RED, 2.4f)
            } else if (salons) {
                // Des boiseries : un panneau crème, un filet doré à coins rentrants.
                panel(0f, 1f, 0f, h, if (dark) 0xFFC9B48A.toInt() else 0xFFEBD9B4.toInt(), 2.4f)
                panel(.16f, .84f, .14f, h - .4f, if (dark) 0xFFB9A272.toInt() else 0xFFE0CBA0.toInt(), 1.6f)
                trace(listOf(on(.2f, .2f), on(.8f, .2f), on(.8f, h - .46f), on(.2f, h - .46f), on(.2f, .2f))).let { line(it, 1.8f, Tint.GOLD) }
            } else {
                fun beam(
                    p: Spot3,
                    q: Spot3,
                    size: Float,
                ) = rod(listOf(p, q), size, wood)
                panel(0f, 1f, 0f, h, 0xFF2A1A1C.toInt(), 2f)
                beam(on(.06f, .05f), on(.94f, h - .2f), .085f)
                beam(on(.94f, .05f), on(.06f, h - .2f), .085f)
                for (k in listOf(.03f, .97f)) beam(on(k, 0f), on(k, h - .1f), .11f)
                beam(on(0f, .06f), on(1f, .06f), .10f)
            }
            panel(-.02f, 1.02f, h - .26f, h, cream, 2.6f)
            trace(listOf(on(.04f, h - .13f), on(.96f, h - .13f))).let { line(it, 2.2f, Tint.GOLD) }
        }
        face(deck(site, 1f, h), Tint.STONE, 3f)
        face(
            deck(site, .9f, h + .01f),
            if (royal) {
                0xFF7D6AA8.toInt()
            } else if (salons) {
                VELVET
            } else {
                0xFF83AD55.toInt()
            },
            2f,
        )
        face(deck(site, .74f, h + .01f), -1, 0f, .12f)
    }

    private fun Pen.onTop(
        place: Place,
        show: Show,
        occupied: Boolean,
    ) {
        val site = place.site
        val h = site.height
        if (place == Place.Throne) return throne(site.x, h, site.z + .1f, show, occupied)
        val lift = show.lifted(place)
        val prop = propAt(place)
        BUSHES[place]?.let { (x, z) -> if (salons) candelabra(site.x + x, h, site.z + z) else bush(site.x + x, h, site.z + z) }
        val masked = show.masked(place)
        if (masked && lift > 0f) {
            pedestal(prop, .8f, DOMINO)
            sheet(prop.x, h + .08f, prop.z, 1f, masked = true)
        } else if (lift > 0f) {
            pedestal(prop, .8f, Tint.of(show.stop(place)))
            shadow(prop.x, h + .08f, prop.z, .45f)
            prop(show.stop(place), prop.x, h + .08f, prop.z)
        }
        if (lift < 1f) sheet(site.x, h + 2.6f * lift, site.z + .05f, 1 - lift * lift * lift)
        val flag = show.flagged(place)
        if (flag > 0f) flag(prop.x - .74f, h, prop.z + .2f, flag)
    }

    private fun Pen.pedestal(
        p: Spot3,
        r: Float,
        color: Int,
    ) {
        val y = p.y + .08f
        val half =
            List(55) {
                val a = PI.toFloat() * (54 + it) / 54
                Spot3(p.x + r * cos(a), p.y, p.z + r * sin(a))
            }
        face(half + half.reversed().map { it.copy(y = y) }, 0xFF3A2A3A.toInt(), 2.8f)
        disc(p.x, y, p.z, r, color, 2.8f)
        disc(p.x, y, p.z, .64f, 0xFFF7E6BF.toInt(), 2f)
    }

    /** Ce qu'on ne connaît pas encore reste sous un drap ; au bal masqué, sous un domino noir et son loup doré. */
    private fun Pen.sheet(
        x: Float,
        y: Float,
        z: Float,
        alpha: Float,
        masked: Boolean = false,
    ) {
        val low =
            List(56) {
                val a = 2 * PI.toFloat() * it / 56
                val r = .56f + .05f * cos(7 * a)
                Spot3(x + r * cos(a), y, z + r * sin(a))
            }
        val dome = listOf(0f, .4f, .8f, 1.2f).flatMap { p -> ring(x, y + .72f + .3f * sin(p), z, .36f * cos(p), 20) }
        layer(alpha) {
            shadow(x, y, z, .6f)
            val a = at(Spot3(x + .16f, y + 1.1f, z))
            val b = at(Spot3(x + .3f, y, z - .5f))
            val (cloth, fold) = if (masked) 0xFF3E2F58.toInt() to 0xFF261B3A.toInt() else 0xFFEFE6D6.toInt() to 0xFFB9A9BD.toInt()
            shaded(hull(low + dome), cloth, fold, polygonOf(a.x to a.y - 20, b.x to b.y + 30, b.x + 200 to b.y + 30, b.x + 200 to a.y - 20), 3f)
            for (u in listOf(-.36f, -.12f, .14f, .36f)) trace(listOf(Spot3(x + u * .8f, y + .5f, z - .42f), Spot3(x + u * 1.15f, y + .02f, z - .52f))).let { line(it, 2.2f, if (masked) 0xFF5E4A80.toInt() else 0xFF9D8CA6.toInt()) }
            val mark = at(Spot3(x, y + .72f, z - .34f))
            if (masked) {
                at(mark.x, mark.y) {
                    shape(LOUP, Tint.GOLD, 3f)
                    for (s in listOf(-1, 1)) oval(s * 10f, -1f, 4.5f, 3f, 0xFF261B3A.toInt())
                    line(svg("M20,-6 Q30,-12 34,-24"), 3f, Tint.GOLD)
                }
            } else {
                at(mark.x, mark.y) {
                    line(QUESTION, 5.5f, 0xFF5A3F78.toInt())
                    dot(0f, 12f, 3.4f, 0xFF5A3F78.toInt())
                }
            }
        }
    }

    private fun Pen.flag(
        x: Float,
        y: Float,
        z: Float,
        up: Float,
    ) {
        // Planté d'un coup : il descend du ciel, puis vibre.
        val drop = if (up < .5f) (1 - up * 2) * 1.6f else 0f
        val sway = if (up in .5f..<1f) sin((up - .5f) * 50) * (1 - up) * .5f else 0f
        rod(listOf(Spot3(x, y + drop, z), Spot3(x + sway, y + 1.85f + drop, z)), .07f, Tint.WOOD)
        face(listOf(Spot3(x + sway, y + 1.8f + drop, z), Spot3(x + .8f + sway, y + 1.5f + drop, z), Spot3(x + sway * .8f, y + 1.2f + drop, z)), Tint.BRIGHT, 3f)
    }

    private fun Pen.throne(
        x: Float,
        y: Float,
        z: Float,
        show: Show,
        occupied: Boolean,
    ) {
        box(x - 1.02f, x + 1.02f, y, .22f, z - .55f, z + .5f, Tint.RED, Tint.RED_DARK, 0xFF6D1C18.toInt(), 3f)
        slab(arch(x, y + .22f, .98f, 2.9f), z, .34f, Tint.GOLD, Tint.GOLD_DARK, 3.4f)
        val inside = arch(x, y + .22f, .8f, 2.7f).map { (a, b) -> Spot3(a, b, z) }
        face(inside, 0xFF7D1F22.toInt(), 3f)
        if (occupied) occupant(show)
    }

    /** Celui qui siège sur le trône, et le petit rideau de sa loge. */
    private fun Pen.occupant(show: Show) {
        val site = Place.Throne.site
        val x = site.x
        val y = site.height
        val z = site.z + .1f
        val inside = arch(x, y + .22f, .8f, 2.7f).map { (a, b) -> Spot3(a, b, z) }
        val foot = at(Spot3(x, y + .22f, z))
        val opening = outline(inside)
        clip(opening) {
            at(foot.x, foot.y, camera.scale(y + 1.5f, z) / 100) {
                if (show.unseat > 0f) {
                    smooth(show.unseat / .1f).let { k ->
                        oval(0f, -10f, 66f * k, 15f * k, INK)
                        oval(0f, -9f, 60f * k, 11f * k, 0xFF0B0612.toInt())
                    }
                }
                // Comme le villageois : il flotte le temps de comprendre, puis il tombe.
                val drop = during(show.unseat, .62f, .92f)
                val float = if (show.unseat > .1f) -8 + 2 * sin(show.unseat * 70) else 0f
                if (drop < 1f) at(0f, float + 330 * drop * drop) { bust(show) }
            }
            veil(x, y + .22f, z, .8f, 2.7f, show.veil)
        }
    }

    // --- Les passerelles ---

    private fun Pen.bridge(
        bridge: Bridge,
        show: Show,
    ) {
        val half = Bridge.HALF
        val n = bridge.steps
        // Pendant le changement, les planches se posent ou s'enlèvent une à une.
        val laid = works.bridge(bridge)
        if (laid <= 0f) return

        fun strip(
            points: Int,
            t: Float,
            side: Float,
        ) = List(points + 1) { bridge.on(t * it / points, side) }
        face((strip(8, laid, -half) + strip(8, laid, half).reversed()).map { Spot3(it.x + .25f, .02f, it.z) }, 0xFF0D2F3A.toInt(), 0f, .3f)
        for (i in 0 until n) {
            val a = i / n.toFloat()
            val b = (i + .84f) / n
            val placed = (laid * (n + 2) - i).let { if (laid >= 1f) 1f else it / 3 }.coerceIn(0f, 1f)
            if (placed <= 0f) break
            val up = .7f * (1 - placed) * (1 - placed)
            face(listOf(bridge.on(a, -half, up), bridge.on(b, -half, up), bridge.on(b, half, up), bridge.on(a, half, up)), if (i % 2 == 1) 0xFFD9A866.toInt() else 0xFFC9975A.toInt(), 2f)
        }
        val part = show.travelled(bridge)
        if (part > 0f) {
            face(strip(12, part, -half * .62f) + strip(12, part, half * .62f).reversed(), Tint.RED, 0f)
            for (s in listOf(-1, 1)) trace(strip(12, part, s * half * .62f)).let { line(it, 2.6f, Tint.GOLD) }
        }
        for (s in listOf(half, -half)) {
            for (t in listOf(.04f, .5f, .96f)) if (t <= laid) rod(listOf(bridge.on(t, s), bridge.on(t, s, .34f)), .07f, Tint.WOOD)
            trace(
                List(13) {
                    val t = laid * it / 12f
                    bridge.on(t, s, .34f - .10f * sin(2 * PI.toFloat() * t).let { v -> v * v })
                },
            ).let {
                line(it, 4.4f)
                line(it, 2f, 0xFFF0D9A8.toInt())
            }
        }
        val open = show.openness(bridge)
        if (open > 0f) {
            for (t in listOf(.22f, .5f, .78f)) {
                fun on(
                    u: Float,
                    k: Float,
                ) = bridge.on(t + u * open / bridge.along, k * open, .03f)
                face(listOf(on(.17f, 0f), on(-.10f, .2f), on(-.03f, 0f), on(-.10f, -.2f)), if (show.focus == bridge.to) -1 else Tint.BRIGHT, 2.4f)
            }
        }
    }

    // --- Le joueur ---

    const val HOLE = .36f
    private const val FAR = 9000f

    private fun holeAt(show: Show): List<Spot3> {
        val p = standAt(show.at)
        val r = HOLE * smooth(show.fall / .1f)
        return ring(p.x, p.y + .02f, p.z, r, 72)
    }

    private fun Pen.hole(show: Show) {
        val hole = holeAt(show)
        face(hole, Tint.WOOD_LIGHT, 8f)
        face(hole, 0xFF0B0612.toInt(), 3f)
    }

    /** Le maître des lieux en buste, dans la case de 240 × 270 unités d'un personnage de la carte, les pieds en (0, 0). */
    private fun Pen.bust(show: Show) {
        if (salons) {
            val motion = lady ?: return
            canvas.save()
            canvas.translate(-3f, -112f)
            canvas.scale(.58f / 2.12f, .58f / 2.12f)
            canvas.translate(-LadyLayers.spot(0f, 0f).x, -LadyLayers.spot(0f, 0f).y)
            canvas.lady(show.mood, motion)
            canvas.restore()
            return
        }
        val motion = valet ?: return
        canvas.save()
        canvas.translate(-3f, -124f)
        canvas.scale(.62f / 2.24f, .62f / 2.24f)
        canvas.translate(-ValetLayers.spot(0f, 0f).x, -ValetLayers.spot(0f, 0f).y)
        canvas.valet(show.mood, motion)
        canvas.restore()
    }

    private fun Pen.villager(
        show: Show,
        p: Spot3,
    ) {
        val walking = show.walking
        val step = if (walking) sin(show.walk * 52) else 0f
        val image = if (walking) Cast.back[((step + 1) * 2 + .5f).toInt()] else Cast.front
        if (show.fall <= 0f) {
            // Pendant la plongée, il s'efface : c'est nous qui prenons sa place.
            val alpha = 1 - smooth((show.dive - .08f) / .3f)
            if (alpha <= 0f) return
            if (alpha == 1f && !works.running) shadow(p.x, p.y, p.z)
            // Quand il attend, il trépigne : un petit saut, tassé à l'atterrissage.
            val jump = sin(PI.toFloat() * stamp)
            return standing(p.copy(y = p.y + .07f * abs(step) + .16f * jump), .92f) {
                canvas.rotate(3 * step)
                if (stamp > 0f) canvas.scale(1 - .05f * jump, 1 + .06f * jump)
                picture(image, -120f, -250f, 240f, 270f, alpha)
            }
        }
        // Le sol s'ouvre. Il reste en l'air le temps de comprendre, ravi, puis il tombe.
        val drop = ((show.fall - .62f) / .3f).coerceAtLeast(0f)
        if (drop >= 1f) return
        val float = if (show.fall > .1f) .10f + .02f * sin(show.fall * 60) else 0f
        if (drop == 0f) return standing(p.copy(y = p.y + float), .92f) { picture(image, -120f, -250f, 240f, 270f) }
        val deep = p.copy(y = p.y + float - 3.4f * drop * drop)
        clip(aboveHole(show)) {
            // La perspective l'écarterait du trou à mesure qu'il s'enfonce.
            canvas.translate(at(p).x - at(deep).x, 0f)
            standing(deep, .92f) {
                // Plus large que le trou, il s'y étire.
                canvas.scale(1 - .5f * smooth(drop / .45f), 1 + .12f * smooth(drop / .45f))
                picture(image, -120f, -250f, 240f, 270f)
            }
        }
    }

    /** Tout ce qui est au-dessus du sol, et l'intérieur du trou jusqu'à son bord avant : le sol cache le reste. */
    private fun Pen.aboveHole(show: Show): Path {
        val edge = holeAt(show).map(::at)
        val middle = (edge.minOf { it.y } + edge.maxOf { it.y }) / 2
        val front = edge.filter { it.y >= middle }.sortedBy { it.x }
        return Path().apply {
            moveTo(-FAR, -FAR)
            lineTo(-FAR, middle)
            for (point in front) lineTo(point.x, point.y)
            lineTo(FAR, middle)
            lineTo(FAR, -FAR)
            close()
        }
    }

    // --- La lumière ---

    /**
     * On peint à part la lumière reçue, froide partout et chaude autour des sources, puis on la multiplie avec la scène.
     * Chaque lumière a un sens : la poursuite suit le joueur, les faisceaux désignent les choix, les lanternes le chemin.
     */
    private class Light(
        val show: Show,
        val lanterns: List<Spot3>,
        player: Spot3,
        val calm: Float,
    ) {
        val beams = Place.entries.map { it to show.beam(it) * calm * (1 - works.dark) }.filter { it.second > .01f }
        val focus = if (show.dive > 0f) player.toward(target(show).first, smooth(show.dive * 2.5f)) else player
    }

    private fun Pen.received(light: Light) =
        with(light) {
            // Pendant le changement, il ne reste que les lumières de service.
            val cold = mix(0xFF9591CC.toInt(), 0xFF7774B8.toInt(), works.dark)
            flood(mix(cold, 0xFF4A4678.toInt(), 1 - calm))
            if (works.fly > 0f) for (x in listOf(-3.1f, 3.1f)) at(Spot3(x, 2.4f, BACK)).let { glow(it.x, it.y, 250f, 230f, CANDLE, works.fly.coerceAtMost(1f)) }
            val sheet = outline(listOf(Spot3(-6.6f, 0f, BACK), Spot3(6.6f, 0f, BACK), Spot3(6.6f, 9f, BACK), Spot3(-6.6f, 9f, BACK)))
            if (show.dive < .3f) clip(sheet) { at(Spot3(SUN_X, 4.9f, BACK)).let { glow(it.x, it.y, 640f, 640f, SKY, calm * (1 - works.fly).coerceIn(0f, 1f)) } }
            // Les estrades encore voilées, et celle du Valet, se découpent sur la toile éclairée.
            if (show.dive < .3f) {
                fun mask(
                    points: List<Spot3>,
                    color: Int,
                    alpha: Float = 1f,
                ) {
                    SOFT_EDGE.color = Color(color)
                    SOFT_EDGE.alpha = alpha
                    canvas.drawPath(hull(points), SOFT_EDGE)
                }
                val ambient = mix(cold, 0xFF4A4678.toInt(), 1 - calm)
                for (place in listOf(Place.BackLeft, Place.BackRight)) {
                    aboveFloor(place) {
                        val site = place.site
                        mask(deck(site).flatMap { listOf(it, it.copy(y = site.height)) }, ambient)
                        val lift = show.lifted(place)
                        val y = site.height + 2.6f * lift
                        if (lift < 1f) mask(ring(site.x, y, site.z + .05f, .58f, 7) + ring(site.x, y + 1f, site.z + .05f, .33f, 7), ambient, 1 - lift)
                    }
                }
                val site = Place.Throne.site
                aboveFloor(Place.Throne) {
                    mask(deck(site).flatMap { listOf(it, it.copy(y = site.height)) }, mix(0xFFB9A3C4.toInt(), 0xFF4A4678.toInt(), 1 - calm))
                    mask(deck(site, .88f, site.height + .1f) + arch(site.x, site.height + .2f, 1f, 2.9f).map { (x, y) -> Spot3(x, y, site.z) }, mix(0xFFFFF1D6.toInt(), 0xFF4A4678.toInt(), 1 - calm))
                }
            }
            glow(620f, 718f, 640f, 215f, CANDLE, (.3f + .65f * show.candleLight / 3) * calm)
            for ((place, k) in beams) {
                val p = at(Spot3(place.site.x, place.site.height + .3f, place.site.z))
                val size = camera.scale(place.site.height, place.site.z)
                glow(p.x, p.y, size * 2.05f, size * 1.85f, WARM, k * if (show.focus == place) 1f else .82f)
                if (show.focus == place) glow(p.x, p.y, size * 1.5f, size * 1.4f, WARM, .6f * k)
            }
            for (p in lanterns) at(p.copy(y = p.y - .35f)).let { glow(it.x, it.y, 62f, 50f, CANDLE, .8f * calm) }
            val p = at(focus)
            val size = camera.scale(focus.y, focus.z)
            glow(p.x, p.y, size * 1.02f, size * .72f, SHARP)
            glow(p.x, p.y - size * .75f * calm, size * 1.15f, size * 1.5f, SPOT, .9f)
        }

    /** Les faisceaux des projecteurs, dans l'air. */
    private fun Pen.beams(light: Light) =
        with(light) {
            for ((place, k) in beams) beam(Spot3(place.site.x, place.site.height, place.site.z), .85f, .42f * k)
            beam(focus, .8f, calm)
        }

    /** Le cône d'un projecteur accroché en haut à gauche. */
    private fun Pen.beam(
        target: Spot3,
        radius: Float,
        alpha: Float,
    ) {
        if (alpha <= .01f) return
        val p = at(target)
        val r = camera.scale(target.y, target.z) * radius
        val top = p.x - .42f * p.y - 60
        val cone =
            Path().apply {
                moveTo(top - 9, -20f)
                lineTo(top + 9, -20f)
                lineTo(p.x + r, p.y)
                quadraticTo(p.x, p.y + r * .95f, p.x - r, p.y)
                close()
            }
        HAZE.shader = linear(0f, -20f, 0f, p.y + r * .5f, 0f to 0x00FFF0C7, .25f to 0x4DFFF0C7, 1f to 0x12FFF0C7)
        HAZE.alpha = alpha.coerceAtMost(1f)
        canvas.drawPath(cone, HAZE)
    }

    private fun Pen.lantern(p: Spot3) =
        at(p).let {
            at(it.x, it.y) {
                line(svg("M0,14 V4"), 4f)
                shape(svg("M-7,-8 H7 L9,3 L5,8 H-5 L-9,3Z"), 0xFFFFB93A.toInt(), 3f)
                fill(svg("M-3,-5 H3 L4,2 L2,5 H-2 L-4,2Z"), 0xFFFFF6D8.toInt())
                shape(svg("M-9,-8 L0,-16 L9,-8Z"), Tint.WOOD_DARK, 2.6f)
            }
        }

    private fun Pen.dust(
        player: Spot3,
        alpha: Float,
    ) {
        val p = at(player)
        repeat(9) {
            val u = (it + .5f) / 9
            dot(p.x - .42f * u * 300 - 20 + 34 * sin(it * 2.4f) * (1 - u * .6f), p.y - 60 - u * 300, 1.3f + .7f * sin(it * 5f), 0xFFFFF3CF.toInt(), (.75f - .45f * u) * alpha)
        }
    }

    // --- Constantes de dessin ---

    private const val SUN_X = 4f

    /** Jusqu'où montent les toiles, dans les cintres. */
    private const val FLIES = 9f
    private const val BOARD = 0xFFA86F42.toInt()
    private const val PARQUET = 0xFFC89257.toInt()

    /** Le velours qui couvre les estrades des salons. */
    private const val VELVET = 0xFFA24C7C.toInt()

    /** Le noir de la salle, tout autour. */
    private const val HALL = 0xFF1D1226.toInt()

    private val BUSHES =
        mapOf(
            Place.FrontLeft to (.62f to .85f),
            Place.FrontRight to (.86f to .55f),
            Place.MiddleLeft to (-.82f to .6f),
            Place.Middle to (.8f to .62f),
            Place.MiddleRight to (.8f to .6f),
        )
    private val SCROLLS =
        listOf(2.9f, 5.2f, 7.5f, 9.8f).flatMap { z ->
            listOf(-1, 1).flatMap { s ->
                listOf(Triple(5.8f, .75f, 1.2f), Triple(4.2f, .75f, 0f), Triple(2.9f, .62f, 2.4f), Triple(1.35f, .75f, .6f)).map { (x, k, turn) ->
                    List(20) {
                        val r = k * .95f * (1 - it / 22f)
                        Spot3(s * x + s * r * cos(it * .42f + turn), .015f, z + r * sin(it * .42f + turn))
                    }
                }
            }
        }
    private val RAY = svg("M0,0 L600,0 L590.9,104.2Z")
    private val LONG_POINT = svg("M-9,-40 L0,-74 L9,-40Z")
    private val SHORT_POINT = svg("M-9,-40 L0,-60 L9,-40Z")
    private val CLOUD = svg("M-90,0 Q-86,-26 -52,-24 Q-40,-52 -4,-42 Q30,-62 50,-28 Q88,-28 90,0Z")
    private val LOUP = svg("M-20,-8 Q-10,-14 0,-7 Q10,-14 20,-8 Q20,10 9,10 Q3,10 0,3 Q-3,10 -9,10 Q-20,10 -20,-8Z")
    private const val DOMINO = 0xFF3E2F58.toInt()
    private val QUESTION = svg("M-8,-10 Q-8,-19 0,-19 Q9,-19 9,-10 Q9,-4 3,-1 Q0,1 0,4")

    private val SOFT = arrayOf(0f to 1f, .3f to .93f, .5f to .72f, .68f to .42f, .84f to .16f, 1f to 0f)
    private val WARM = Glow(0xFFFFE2AD.toInt(), *SOFT)
    private val SPOT = Glow(0xFFFFF6E0.toInt(), *SOFT)
    private val SHARP = Glow(0xFFFFF6E0.toInt(), 0f to 1f, .82f to 1f, .93f to .55f, 1f to 0f)
    private val CANDLE = Glow(0xFFFFB866.toInt(), *SOFT)
    private val SKY = Glow(-1, 0f to 1f, .45f to .95f, 1f to .55f)
    val EMBER = Glow(0xFFFFB04A.toInt(), 0f to .85f, .12f to .55f, .3f to .24f, .6f to .07f, 1f to 0f)
    private val HAZE = Paint().apply { blendMode = BlendMode.Screen }.blurred(7f)
    private val SOFT_EDGE = Paint().blurred(1.2f)
    private val MULTIPLY = Paint().apply { blendMode = SHADE }
}

internal fun polygonOf(vararg points: Pair<Float, Float>) = Pen.polygon(points.map { Offset(it.first, it.second) }, closed = true)

internal fun mix(
    a: Int,
    b: Int,
    t: Float,
): Int {
    fun part(shift: Int) = ((a ushr shift and 255) + ((b ushr shift and 255) - (a ushr shift and 255)) * t.coerceIn(0f, 1f)).toInt() shl shift
    return part(24) or part(16) or part(8) or part(0)
}
