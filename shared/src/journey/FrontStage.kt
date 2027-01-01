package solitaire.app.journey

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.vector.PathBuilder
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import solitaire.app.Still

/** Ce qui est plus près de nous que la scène : le grand rideau, les draperies, et la rampe dont les bougies sont les vies. */
internal object FrontStage {
    private val rest = Camera.following(0f, 0f, 0f)
    private val edge = rest.project(Spot3(0f, 0f, -.5f)).y

    /** Où le rideau touche le plancher, et où l'on se tient quand il tombe. */
    private val hem = rest.project(Spot3(0f, 0f, -.46f)).y
    private val apron = rest.project(Spot3(0f, 0f, -.22f)).y

    /** Où l'on pousse le perdant : entre deux bougies. */
    private const val MARK = 576f
    private const val DROP = 780f

    /**
     * [frame] : 1 quand le théâtre encadre l'image, 0 quand la caméra l'a dépassé. [marginX] et [marginY] : ce que la
     * fenêtre montre au-delà des 1240 × 780 de la scène. [crest] : la hauteur du soleil doré cousu sur le rideau, s'il y en a un.
     * [peeker] dessine la tête de celui qui passe par le rideau fermé, le visage en (0, 0), à l'échelle de son portrait.
     */
    fun draw(
        pen: Pen,
        show: Show,
        frame: Float,
        marginX: Float,
        marginY: Float,
        crest: Float? = 500f,
        peeker: ((Pen) -> Unit)? = null,
    ) {
        pen.camera = rest
        if (show.blackout > 0f) pen.pushedForward(show)
        if (show.curtain > 0f) pen.curtain(show, marginX, marginY, crest)
        if (show.peek > 0f && show.curtain >= 1f && peeker != null) pen.peek(show.peek, peekFace.x, peekFace.y, peeker)
        if (frame <= 0f) return
        val out = 1 - frame
        pen.canvas.save()
        pen.canvas.translate(0f, out * (160 + marginY))
        pen.footlights(show, marginX, marginY)
        pen.canvas.restore()
        val away = out * (280 + marginX)
        pen.at(-away, 0f) { pen.hanging(marginX, marginY) }
        pen.canvas.save()
        pen.canvas.translate(1240 + away, 0f)
        pen.canvas.scale(-1f, 1f)
        pen.hanging(marginX, marginY)
        pen.canvas.restore()
        pen.at(0f, -out * (120 + marginY)) {
            pen.still(valance, marginY, -marginX, -marginY, 1240 + 2 * marginX, 62 + marginY) { it.valance(marginX, marginY) }
        }
    }

    /** Ce que le théâtre encadre encore, debout dans les jardins : la caméra le dépasse en plongeant ou en s'approchant. */
    fun frame(show: Show) = (1 - smooth(show.dive * 1.7f)) * (1 - show.close)

    /** Où passe la tête de celui qui regarde par le rideau : son visage. */
    val peekFace = Offset(905f, hem - 280)

    /**
     * Le rideau s'entrouvre, une tête en sort, et deux mains gantées le tiennent fermé sous le menton. [p] va de 0 à 1,
     * un peu au-delà quand elle surgit. Le visage est en ([x], [y]).
     */
    fun Pen.peek(
        p: Float,
        x: Float,
        y: Float,
        head: (Pen) -> Unit,
    ) {
        val open = smooth(p / .45f)
        val chin = y + 66
        val w = 150f * open
        val slit =
            PathBuilder()
                .moveTo(x, y - 190)
                .curveTo(x - w * .7f, y - 170, x - w, y - 40, x - w * .5f, chin + 14)
                .lineTo(x + w * .5f, chin + 14)
                .curveTo(x + w, y - 40, x + w * .7f, y - 170, x, y - 190)
                .close()
                .toPath()
        fill(slit, 0xFF12080C.toInt())
        // Les deux pans écartés : leur bord accroche la lumière.
        line(slit, 12f, 0xFFC8443A.toInt())
        line(slit, 4.5f)
        // La tête sort du noir : elle grandit en avançant vers nous, et penche un peu.
        val out = ((p - .15f) / .85f).coerceAtLeast(0f)
        if (out > 0f) {
            clip(polygonOf(x - 300 to y - 420, x + 300 to y - 420, x + 300 to chin, x - 300 to chin)) {
                at(x + 16 * (1 - out), y + 70 * (1 - out), .55f + .45f * out, turn = -9f * out) { head(this) }
            }
        }
        // L'étoffe froncée sous son menton, et ses mains qui la tiennent.
        at(x, chin + 16, .4f + .6f * open) {
            shape(svg("M-112,-14 Q-60,-36 0,-26 Q60,-36 112,-14 Q92,24 50,32 Q0,42 -50,32 Q-92,24 -112,-14Z"), 0xFFA92F29.toInt(), 5f)
            line(svg("M-70,-18 Q-62,6 -52,30 M-24,-26 Q-22,4 -18,38 M24,-26 Q22,4 18,38 M70,-18 Q62,6 52,30"), 3.5f, FOLD)
            for (side in listOf(-1f, 1f)) {
                at(side * 50f, -6f, turn = side * 12f) {
                    shape(svg("M-28,-18 Q0,-32 28,-18 Q36,0 26,18 Q0,30 -26,18 Q-36,0 -28,-18Z"), 0xFFF6EEDB.toInt(), 4.5f)
                    line(svg("M-13,-22 V4 M0,-24 V6 M13,-22 V4"), 3f)
                }
            }
        }
    }

    /** Un point des planches, à l'écran. */
    fun floor(
        x: Float,
        z: Float,
    ) = rest.project(Spot3(x, 0f, z))

    /** La rampe : le bord de la scène, ses coquilles et ses trois bougies. */
    private fun Pen.footlights(
        show: Show,
        marginX: Float,
        marginY: Float,
    ) {
        canvas.drawRect(-marginX, edge, 1240 + marginX, 780 + marginY + 200, Paint().apply { color = Color(0xFF1D1226) })
        val side = 9.5f + marginX / 50
        wall(-side, side, -.9f, 0f, -.5f, Tint.WOOD_DARK, 4f)
        box(-side, side, -.12f, .14f, -.62f, -.46f, Tint.GOLD, Tint.GOLD_DARK, 0xFF8A5A14.toInt(), 3f)
        val scale = rest.scale(0f, -.45f) / 100
        for (i in -4..4) {
            val p = at(Spot3(i * 1.35f, .02f, -.45f))
            val life = if (i % 2 == 0 && abs(i) < 4) (i + 2) / 2 else null
            if (life != null && life < show.candles) glow(p.x, p.y - 50, 105f, 105f, Garden.EMBER)
            val sway = if (show.shake > 0f) sin(show.shake * 40 + i) * 9 * show.shake else 0f
            at(p.x, p.y, scale * if (life != null) .95f else .8f) {
                if (life != null) {
                    // Une bougie entamée est plus courte.
                    shape(svg("M-10,-14 V-62 H10 V-14Z"), Tint.CREAM, 4f)
                    line(svg("M0,-62 V-68"), 3.5f)
                    if (life < show.candles) {
                        at(0f, -62f, turn = sway) {
                            shape(svg("M0,-42 Q17,-18 0,-1 Q-17,-18 0,-42Z"), Tint.BRIGHT, 4f)
                            fill(svg("M0,-26 Q7,-14 0,-5 Q-7,-14 0,-26Z"), 0xFFFFF6DC.toInt())
                        }
                    } else if (life == show.candles && show.smoke < 1f) {
                        smoke(show.smoke)
                    }
                }
                shape(svg("M-26,6 Q-28,-22 0,-26 Q28,-22 26,6Z"), Tint.GOLD, 4f)
                line(svg("M-12,2 L-8,-18 M0,3 V-22 M12,2 L8,-18"), 3f)
            }
        }
    }

    private fun Pen.smoke(t: Float) =
        repeat(5) {
            val u = t * 1.4f - it * .1f
            if (u > 0f && u < 1f) dot(12 * sin(u * 7 + it), -72 - u * 150, 7 + 16 * u, 0xFFD9D3E6.toInt(), .55f * (1 - u))
        }

    // Les étoffes ne changent jamais : on les peint une fois. Leurs coins sont ceux de la fenêtre, pour tomber sur des pixels.
    private val drape = Still()
    private val valance = Still()
    private val cloth = Still()

    private fun Pen.hanging(
        marginX: Float,
        marginY: Float,
    ) = still(drape, marginY, -marginX, -marginY, 190 + marginX, 780 + 2 * marginY) { it.drape(marginX, marginY) }

    private fun Pen.drape(
        marginX: Float,
        marginY: Float,
    ) {
        canvas.save()
        // L'étoffe s'élargit avec la fenêtre, sans que son bord bouge.
        canvas.translate(176f, 0f)
        canvas.scale((196 + marginX) / 196, 1 + marginY / 400)
        canvas.translate(-176f, 0f)
        shaded(DRAPE, 0xFFB3352D.toInt(), 0xFF8A2424.toInt(), DRAPE_SHADE, 6f)
        clip(DRAPE) { for (fold in DRAPE_FOLDS) line(fold, 5f, FOLD) }
        shape(svg("M-20,416 Q30,450 72,414 L76,438 Q30,478 -20,444Z"), Tint.GOLD, 5f)
        at(68f, 450f) {
            shape(svg("M-9,0 H9 L16,54 H-16Z"), Tint.GOLD, 4.5f)
            line(svg("M-8,16 V50 M0,16 V50 M8,16 V50"), 2.5f)
            coin(0f, -4f, 11f, Tint.GOLD, 4.5f)
        }
        canvas.drawPath(DRAPE, FOOTLIT)
        canvas.restore()
    }

    private fun Pen.valance(
        marginX: Float,
        marginY: Float,
    ) {
        val first = -(marginX / 160).toInt() - 1
        val last = 8 + (marginX / 160).toInt()

        fun swags(
            y: Float,
            close: Boolean,
        ) = PathBuilder()
            .apply {
                moveTo(first * 160f - 20, if (close) -40 - marginY else y)
                if (close) lineTo(first * 160f - 20, y)
                for (i in first..last) quadTo(i * 160f + 60, y + 50, i * 160f + 140, y)
                if (close) {
                    lineTo(last * 160f + 140, -40 - marginY)
                    close()
                }
            }.toPath()
        val body = swags(24f, close = true)
        shape(body, 0xFFB3352D.toInt(), 6f)
        clip(body) {
            for (i in first..last) {
                for (d in listOf(-44, -16, 16, 44)) {
                    val x = i * 160f + 60
                    line(
                        PathBuilder()
                            .moveTo(x + d, -40 - marginY)
                            .lineTo(x + d, -20f)
                            .quadTo(x + d * .8f, 16f, x + d * .4f, 54f)
                            .toPath(),
                        4.5f,
                        FOLD,
                    )
                }
            }
        }
        val braid = swags(18f, close = false)
        line(braid, 13f)
        line(braid, 7f, Tint.GOLD)
        canvas.drawPath(body, FOOTLIT)
    }

    /** Le grand rideau tombe d'un bloc, comme une guillotine en velours. */
    private fun Pen.curtain(
        show: Show,
        marginX: Float,
        marginY: Float,
        crest: Float?,
    ) {
        val caught = show.blackout > 0f
        val low = (if (caught) apron else hem) - (1 - show.curtain) * (DROP + marginY)
        // Il glisse d'un nombre entier de pixels, pour rester net.
        val tall = DROP + marginY + 40
        val top = ((low - tall + marginY) * scale).roundToInt() / scale - marginY
        still(cloth, crest to caught, -marginX, top, 1240 + 2 * marginX, tall + 4) { it.velvet(top + tall, caught, marginX, marginY, crest) }
        if (caught && show.curtain >= .98f) lostHat(show)
        if (show.shake > 0f) dust(show.shake, low, marginX)
    }

    /** L'étoffe du rideau et son soleil. Son bord est à la hauteur [low], et fait une bosse s'il est tombé sur quelqu'un. */
    private fun Pen.velvet(
        low: Float,
        caught: Boolean,
        marginX: Float,
        marginY: Float,
        crest: Float?,
    ) {
        val left = -marginX - 20
        val right = 1260 + marginX
        val high = low - DROP - marginY - 40

        fun edge(y: Float) =
            PathBuilder()
                .apply {
                    moveTo(left, high).lineTo(left, y)
                    // S'il est tombé sur quelqu'un, l'étoffe fait une bosse.
                    if (caught) lineTo(MARK - 100, y).quadTo(MARK - 60, y, MARK - 44, y - 14).quadTo(MARK, y - 30, MARK + 44, y - 14).quadTo(MARK + 60, y, MARK + 100, y)
                    lineTo(right, y).lineTo(right, high).close()
                }.toPath()
        val cloth = edge(low)
        fill(cloth, 0xFFA92F29.toInt())
        clip(cloth) {
            val folds = ((right - left) / FOLD_WIDTH).toInt() + 1
            for (i in 0..folds) {
                val x = left + i * FOLD_WIDTH
                fill(polygonOf(x + 34 to high, x + 62 to high, x + 70 to low + 10, x + 26 to low + 10), 0xFF7D1F22.toInt())
                line(polygonOf(x + 62 to high, x + 70 to low + 10), 4.5f, FOLD)
                fill(polygonOf(x + 8 to high, x + 16 to high, x + 13 to low + 10, x + 1 to low + 10), 0xFFC8443A.toInt(), .7f)
            }
        }
        // Le galon et ses franges, en bas.
        clip(cloth) {
            fill(polygonOf(left to low - 40, right to low - 40, right to low - 20, left to low - 20), Tint.GOLD)
            line(polygonOf(left to low - 40, right to low - 40), 4f)
            line(polygonOf(left to low - 20, right to low - 20), 4f)
            var x = left
            while (x < right) {
                line(polygonOf(x to low - 18, x to low), 4f, Tint.GOLD_DARK)
                x += 11
            }
        }
        canvas.drawPath(
            cloth,
            Paint().apply {
                blendMode = SHADE
                shader = linear(0f, low - DROP, 0f, low, 0f to 0xFF8A7BB4.toInt(), .5f to 0xFFB79FAE.toInt(), 1f to 0xFFFFF0D8.toInt())
            },
        )
        line(cloth, 5f)
        if (crest != null) emblem(620f, low - crest)
    }

    /** Le même soleil, sur l'enseigne de l'acte. */
    fun sun(pen: Pen) = pen.emblem(0f, 0f)

    private fun Pen.emblem(
        x: Float,
        y: Float,
    ) = at(x, y) {
        for (a in 0 until 360 step 15) at(0f, 0f, turn = a.toFloat()) { shape(if (a % 30 == 0) svg("M-10,-50 L0,-88 L10,-50Z") else svg("M-9,-50 L0,-72 L9,-50Z"), Tint.GOLD_DARK, 3f) }
        coin(0f, 0f, 54f, Tint.GOLD_DARK, 5f)
        coin(0f, 0f, 42f, Tint.GOLD, 3f)
    }

    private fun Pen.dust(
        energy: Float,
        low: Float,
        marginX: Float,
    ) {
        val u = 1 - energy
        for (i in 0..22) {
            val x = -marginX + (1240 + 2 * marginX) * (i + .5f) / 23
            val push = (x - 620) * .06f * u
            val r = 26 + 46 * u + 12 * cos(i * 5f)
            glow(x + push + 9 * sin(i * 7f), low - 4 - u * (26 + 18 * abs(sin(i * 3.3f))), r * 1.4f, r * .8f, DUST, .6f * energy)
        }
    }

    /** Fin malheureuse : on pousse le villageois sur l'avant-scène, sous une dernière poursuite. Il salue, enchanté. */
    private fun Pen.pushedForward(show: Show) {
        val t = smooth(show.blackout)
        val y = apron + 3
        glow(MARK, y - 4, 150f * t, 34f * t, SPOT)
        glow(MARK, y - 70, 130f * t, 160f * t, SPOT, .35f)
        at(MARK, y, .72f * t.coerceAtLeast(.01f)) {
            oval(8f, 2f, 52f, 15f, Pen.NIGHT, .35f)
            canvas.rotate(3 * sin(show.blackout * 2 * PI.toFloat()))
            picture(Cast.front, -120f, -250f, 240f, 270f)
        }
    }

    /** Son chapeau, lui, s'en sort. */
    private fun Pen.lostHat(show: Show) {
        val hop = 1 - show.shake
        at(MARK + 98, apron + 1 - 60 * sin(PI.toFloat() * hop.coerceIn(0f, 1f)), .72f, 14f - 60 * show.shake) {
            at(0f, 172f) {
                shape(svg("M-74,-160 Q-40,-184 0,-182 Q42,-184 76,-160 Q40,-146 0,-146 Q-40,-146 -74,-160Z"), 0xFFE2BC62.toInt(), 5f)
                shaded(svg("M-38,-166 Q-38,-222 0,-224 Q40,-222 40,-166 Q0,-156 -38,-166Z"), 0xFFF0CF7A.toInt(), 0xFFC99A45.toInt(), svg("M10,-230 Q20,-190 16,-150 H50 V-230Z"), 5f)
                shape(svg("M-38,-176 Q0,-166 40,-176 L40,-164 Q0,-154 -38,-164Z"), Tint.RED, 4f)
            }
        }
    }

    private const val FOLD_WIDTH = 78f
    private val DUST = Glow(0xFFE9D9C6.toInt(), 0f to .8f, .4f to .5f, .75f to .15f, 1f to 0f)
    private const val FOLD = 0xFF5D1519.toInt()
    private val DRAPE = svg("M-20,-20 H176 Q150,160 92,300 Q58,400 66,450 Q96,640 76,800 H-20Z")
    private val DRAPE_SHADE = svg("M100,-20 Q80,200 40,430 Q56,640 44,800 H220 V-20Z")
    private val DRAPE_FOLDS = listOf("M34,-20 Q32,220 10,440 Q18,640 8,800", "M84,-20 Q80,200 32,420 Q44,640 34,800", "M136,-20 Q116,180 54,390 Q74,620 60,800").map(::svg)
    private val SPOT = Glow(0xFFFFF6E0.toInt(), 0f to .95f, .6f to .8f, .85f to .3f, 1f to 0f)

    /** La rampe éclaire les étoffes par en dessous. */
    private val FOOTLIT =
        Paint().apply {
            blendMode = SHADE
            shader = linear(0f, -20f, 0f, 800f, 0f to 0xFF8A7BB4.toInt(), .45f to 0xFFB79FAE.toInt(), 1f to 0xFFFFF0D8.toInt())
        }
}
