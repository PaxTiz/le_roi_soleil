package solitaire.app.art

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.lerp
import kotlin.math.abs
import solitaire.engine.ACE
import solitaire.engine.Card
import solitaire.engine.JACK
import solitaire.engine.KING
import solitaire.engine.QUEEN
import solitaire.engine.Suit

const val CARD_W = 44
const val CARD_H = 62

/** Petite image éditée pixel par pixel, puis agrandie sans lissage à l'affichage. */
private class PixelGrid(
    val width: Int,
    val height: Int,
) {
    private val pixels = arrayOfNulls<Color>(width * height)

    operator fun get(
        x: Int,
        y: Int,
    ): Color? = if (x in 0 until width && y in 0 until height) pixels[y * width + x] else null

    operator fun set(
        x: Int,
        y: Int,
        color: Color?,
    ) {
        if (x in 0 until width && y in 0 until height) pixels[y * width + x] = color
    }

    fun fill(
        xs: IntRange,
        ys: IntRange,
        color: Color?,
    ) {
        for (y in ys) for (x in xs) this[x, y] = color
    }

    fun stamp(
        glyph: List<String>,
        left: Int,
        top: Int,
        color: Color,
    ) {
        glyph.forEachIndexed { y, row -> row.forEachIndexed { x, c -> if (c == '#') this[left + x, top + y] = color } }
    }

    /** Comme [stamp], avec une ombre sur le bord inférieur et un reflet en haut à gauche. */
    fun stampShaded(
        glyph: List<String>,
        left: Int,
        top: Int,
        color: Color,
        shade: Color,
        light: Color,
    ) {
        fun on(
            x: Int,
            y: Int,
        ) = glyph.getOrNull(y)?.getOrNull(x) == '#'
        stamp(glyph, left, top, color)
        glyph.forEachIndexed { y, row ->
            row.indices.filter { on(it, y) }.forEach { x ->
                when {
                    !on(x, y + 1) || !on(x + 1, y + 1) -> this[left + x, top + y] = shade
                    y in 2..6 && x < row.length / 2 && !on(x - 2, y) && on(x - 1, y) && on(x, y - 1) -> this[left + x, top + y] = light
                }
            }
        }
    }

    fun toBitmap(): ImageBitmap {
        val bitmap = ImageBitmap(width, height)
        val canvas = Canvas(bitmap)
        val paint = Paint().apply { isAntiAlias = false }
        for (y in 0 until height) {
            for (x in 0 until width) {
                paint.color = this[x, y] ?: continue
                canvas.drawRect(x.toFloat(), y.toFloat(), x + 1f, y + 1f, paint)
            }
        }
        return bitmap
    }
}

object Sprites {
    private val faces = HashMap<Pair<Suit, Int>, ImageBitmap>()

    fun face(card: Card): ImageBitmap = faces.getOrPut(card.suit to card.rank) { drawFace(card.suit, card.rank) }

    val back: ImageBitmap by lazy { drawBack() }
    val slot: ImageBitmap by lazy { drawSlot(null) }
    val foundationSlot: ImageBitmap by lazy { drawSlot(Glyphs.characters.getValue('A')) }
    val redealSlot: ImageBitmap by lazy { drawSlot(Glyphs.redeal) }
    val exhaustedSlot: ImageBitmap by lazy { drawSlot(Glyphs.cross) }

    /** Silhouette pleine d'une carte, à teinter : ombre portée et halo d'indice. */
    val silhouette: ImageBitmap by lazy {
        PixelGrid(CARD_W, CARD_H).apply { cardShape(Color.White, Color.White, Color.White) }.toBitmap()
    }

    /** Glyphes blancs, à teinter. */
    val characters: Map<Char, ImageBitmap> by lazy {
        Glyphs.characters.mapValues { (_, glyph) ->
            PixelGrid(glyph[0].length, glyph.size).apply { stamp(glyph, 0, 0, Color.White) }.toBitmap()
        }
    }

    private fun PixelGrid.cardShape(
        outline: Color,
        body: Color,
        shade: Color,
    ) {
        fill(0 until width, 0 until height, outline)
        fill(1..width - 2, 1..height - 2, body)
        fill(1..width - 2, height - 3..height - 2, shade)
        for ((x, y) in listOf(0 to 0, 1 to 0, 0 to 1)) {
            for (cx in listOf(x, width - 1 - x)) for (cy in listOf(y, height - 1 - y)) this[cx, cy] = null
        }
        for (cx in listOf(1, width - 2)) for (cy in listOf(1, height - 2)) this[cx, cy] = outline
    }

    private fun drawFace(
        suit: Suit,
        rank: Int,
    ): ImageBitmap =
        PixelGrid(CARD_W, CARD_H)
            .apply {
                val color = if (suit.isRed) Palette.Red else Palette.Ink
                val shade = if (suit.isRed) Palette.RedShade else Palette.InkShade
                val light = if (suit.isRed) Color(0xFFFF8E9A) else Color(0xFF6B5FB0)
                cardShape(Palette.Outline, Palette.Paper, Palette.PaperShade)
                val badge = badgeOf(rank)
                if (badge != null) {
                    // La lettre dans un onglet coloré : la couleur suffit, même dans une colonne serrée.
                    fill(1..21, 1..15, badge)
                    this[1, 1] = Palette.Outline
                    stamp(Glyphs.rank(rank), 7, 3, if (rank == KING) Palette.Outline else Color.White)
                } else {
                    stamp(Glyphs.rank(rank), 4, 3, color)
                }
                stamp(Glyphs.small(suit), CARD_W - 15, 3, color)

                when (rank) {
                    JACK, QUEEN, KING -> {
                        // Un écran teinté derrière le personnage, comme une sélection de joueur.
                        fill(5..CARD_W - 6, 18..CARD_H - 7, lerp(badge!!, Color.White, 0.30f))
                        for (y in 18..CARD_H - 7 step 2) fill(5..CARD_W - 6, y..y, lerp(badge, Color.White, 0.18f))
                        val art = Portraits.of(rank)
                        val left = (CARD_W - art[0].length) / 2
                        val top = CARD_H - 6 - art.size
                        art.forEachIndexed { y, row -> row.forEachIndexed { x, c -> portraitColor(c, color, shade, rank)?.let { this[left + x, top + y] = it } } }
                    }

                    else -> {
                        val glyph = Glyphs.large(suit)
                        val left = (CARD_W - glyph[0].length) / 2
                        val top = 18 + (CARD_H - 6 - 18 - glyph.size) / 2
                        if (rank == ACE) starburst(left + glyph[0].length / 2, top + glyph.size / 2)
                        stampShaded(glyph, left, top, color, shade, light)
                    }
                }
            }.toBitmap()

    private fun badgeOf(rank: Int): Color? =
        when (rank) {
            KING -> Palette.King
            QUEEN -> Palette.Queen
            JACK -> Palette.Jack
            else -> null
        }

    /** Rayons dorés derrière les as. */
    private fun PixelGrid.starburst(
        cx: Int,
        cy: Int,
    ) {
        for (y in 18..CARD_H - 7) {
            for (x in 5..CARD_W - 6) {
                val dx = abs(x - cx)
                val dy = abs(y - cy)
                val distance = dx + dy
                if ((dx == dy || dx == 0 || dy == 0) && distance in 11..24 && distance % 4 < 2) this[x, y] = Palette.Yellow
            }
        }
    }

    private fun portraitColor(
        c: Char,
        suit: Color,
        shade: Color,
        rank: Int,
    ): Color? =
        when (c) {
            'O' -> {
                Palette.Outline
            }

            'G' -> {
                Palette.Yellow
            }

            'g' -> {
                Palette.YellowShade
            }

            'S' -> {
                Palette.Skin
            }

            's' -> {
                Palette.SkinShade
            }

            'H' -> {
                if (rank == KING) {
                    Color(0xFFF2EEF8)
                } else if (rank == QUEEN) {
                    Color(0xFFB4532A)
                } else {
                    Color(0xFF7A4326)
                }
            }

            'h' -> {
                if (rank == KING) {
                    Color(0xFFB7AFD0)
                } else if (rank == QUEEN) {
                    Color(0xFF7D3020)
                } else {
                    Color(0xFF4E2A20)
                }
            }

            'C' -> {
                suit
            }

            'c' -> {
                shade
            }

            'W' -> {
                Color.White
            }

            'E' -> {
                Palette.Outline
            }

            'M' -> {
                Color(0xFFB8283F)
            }

            else -> {
                null
            }
        }

    private fun drawBack(): ImageBitmap =
        PixelGrid(CARD_W, CARD_H)
            .apply {
                cardShape(Palette.Outline, Palette.Paper, Palette.PaperShade)
                fill(4..CARD_W - 5, 4..CARD_H - 6, Palette.OrangeShade)
                for (y in 5..CARD_H - 7) {
                    for (x in 5..CARD_W - 6) {
                        val dx = abs(2 * x - (CARD_W - 1)) / 2
                        val dy = abs(2 * y - (CARD_H - 2)) / 2
                        this[x, y] =
                            when ((dx + dy) % 8) {
                                0, 1 -> Palette.Yellow
                                2, 3, 6, 7 -> Palette.Orange
                                else -> Palette.Red
                            }
                    }
                }
            }.toBitmap()

    private fun drawSlot(icon: List<String>?): ImageBitmap =
        PixelGrid(CARD_W, CARD_H)
            .apply {
                // Un creux translucide, pour laisser passer la lumière de la table.
                val hollow = Palette.Shadow.copy(alpha = 0.34f)
                cardShape(Palette.Text.copy(alpha = 0.22f), hollow, hollow)
                if (icon != null) stamp(icon, (CARD_W - icon[0].length) / 2, (CARD_H - icon.size) / 2, Palette.Text.copy(alpha = 0.32f))
            }.toBitmap()
}
