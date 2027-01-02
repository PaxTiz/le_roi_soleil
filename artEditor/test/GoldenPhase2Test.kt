package solitaire.arteditor

import java.nio.file.Files
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertTrue
import org.jetbrains.skia.Image

/**
 * Les sorties de la phase 2 (familles, collection, journey, menu, Dame) rendues par Kotlin,
 * comparées aux références de artEditor/references/, régénérées par regenerer.sh avec la chaîne
 * Python actuelle. Mêmes tolérances que le test du Valet : les rastériseurs diffèrent (Skia contre
 * CoreGraphics) et la chaîne de filtres de WebKit travaille en linearRGB, donc les contours
 * diffèrent d'un cheveu. Des échantillons représentatifs gardent les tests rapides ; chaque case
 * est rendue seule avec le même translate entier (16,16) que dans la page, ce qui donne les mêmes
 * points d'échantillonage de bruit qu'une case de la page entière.
 */
class GoldenPhase2Test {
    companion object {
        private const val TOLÉRANCE_TAILLE = 2
        private const val TOLÉRANCE_PIXELS_32 = 12.0
        private const val TOLÉRANCE_PIXELS_128 = 3.0
    }

    private val racine = racineProjet()
    private val render by lazy { Render(racine.resolve("shared/composeResources/files/fonts/Lexend.ttf").toString()) }
    private val rapport = StringBuilder()

    /** Rend une case seule (translate 16,16 comme dans la page) à l'échelle donnée. */
    private fun caseSeule(
        node: Node,
        échelle: Float,
    ): Image =
        render.render(
            Group(listOf(node), tx = 16f, ty = 16f),
            (LW * échelle).toInt(),
            (LH * échelle).toInt(),
            scale = échelle,
        )

    private fun reference(
        dossier: String,
        nom: String,
    ): Image = decode(Files.readAllBytes(racine.resolve("artEditor/references/$dossier/$nom.webp")))

    /** Le rendu passe par le même encodage WebP lossy que les références, comme dans le pipeline réel. */
    private fun webp(
        image: Image,
        qualite: Int,
    ): Image = decode(checkNotNull(image.encodeToData(org.jetbrains.skia.EncodedImageFormat.WEBP, qualite)).bytes)

    private fun comparer(
        nom: String,
        image: Image,
        ref: Image,
    ) {
        assertTrue(
            abs(image.width - ref.width) <= TOLÉRANCE_TAILLE && abs(image.height - ref.height) <= TOLÉRANCE_TAILLE,
            "$nom : taille ${image.width}x${image.height} contre ${ref.width}x${ref.height} dans les références",
        )
        val (sur32, sur128, total) = Écarts.comparaison(image, ref)
        val ratio32 = 100.0 * sur32 / total
        val ratio128 = 100.0 * sur128 / total
        rapport.append("$nom : ${"%.2f".format(ratio32)} % > 32, ${"%.3f".format(ratio128)} % > 128\n")
        assertTrue(ratio32 <= TOLÉRANCE_PIXELS_32, "$nom : $ratio32 % de pixels à plus de 32/255 d'écart")
        assertTrue(ratio128 <= TOLÉRANCE_PIXELS_128, "$nom : $ratio128 % de pixels à plus de 128/255 d'écart")
    }

    @Test
    fun famillesProchesDesReferences() {
        for ((f, age) in listOf(0 to 1, 2 to 3, 3 to 6)) {
            val nom = "$f-$age"
            comparer(nom, webp(scaleTo(caseSeule(carte(FAMILLES[f], age), 2f), 464, 632), 90), reference("families", nom))
        }
        comparer("dos", webp(scaleTo(caseSeule(dos(), 2f), 464, 632), 90), reference("families", "dos"))
        println("Familles :\n$rapport")
    }

    @Test
    fun collectionProcheDesReferences() {
        comparer("0-1", webp(caseSeule(carte(FAMILLES[0], 1), 3f), 88), reference("collection", "0-1"))
        println("Collection :\n$rapport")
    }

    @Test
    fun journeyProcheDesReferences() {
        val page = render.render(Journey.pagePersonnages(), 2880, 540, scale = 2f)
        for ((i, nom) in listOf(0 to "face", 1 to "pas-0", 5 to "pas-4")) {
            comparer(nom, webp(crop(page, i * 480, 0, 480, 540), 90), reference("journey", nom))
        }
        println("Journey :\n$rapport")
    }

    @Test
    fun menuProcheDesReferences() {
        // Comme menu.py, on part du face.webp de la chaîne de référence pour isoler le rendu du menu.
        val face = reference("journey", "face")
        comparer("aventure", webp(caseSeule(Menu.arcane("I", Menu.aventure(face), color("#c8402f")), 2f), 90), reference("menu", "aventure"))
        comparer("classique", webp(caseSeule(Menu.arcane("III", Menu.classique(), color("#2a5b57")), 2f), 90), reference("menu", "classique"))
        println("Menu :\n$rapport")
    }

    @Test
    fun dameProcheDesReferences() {
        val refs = racine.resolve("artEditor/references/dame")
        val offsetsRef =
            Files.readAllLines(refs.resolve("calques.txt")).associate {
                val parts = it.split(" ")
                parts[0] to (parts[1].toInt() to parts[2].toInt())
            }
        for (nom in listOf("corps", "coiffe", "malin-yeux", "furieux-bouche", "main", "carte-0")) {
            val calque = if (nom in Dame.COMMUNS) Dame.commun(nom) else Dame.calques(nom.substringBefore("-")).getValue(nom.substringAfter("-"))
            val image =
                render.render(
                    Group(calque, tx = 234f, ty = 262f, sx = 1.06f, sy = 1.06f, effect = Effect.WobbleDame),
                    920,
                    1120,
                    scale = 2f,
                )
            val t = trim(image)
            val (ox, oy) = offsetsRef.getValue(nom)
            assertTrue(
                abs(t.x - ox) <= 2 && abs(t.y - oy) <= 2,
                "$nom : offset ${t.x},${t.y} contre $ox,$oy dans les références",
            )
            comparer(nom, webp(t.image, 90), reference("dame", nom))
        }
        println("Dame :\n$rapport")
    }
}
