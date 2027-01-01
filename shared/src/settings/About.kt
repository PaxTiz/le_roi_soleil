package solitaire.app.settings

import solitaire.app.kit.Page
import solitaire.app.kit.Setting
import solitaire.app.resource
import solitaire.app.ui.GAME_NAME

/** La version du jeu. La même que dans packaging/macos.sh. */
const val VERSION = "1.0.0"

/** La page « À propos » : la version, à qui l'on doit ce que le jeu emprunte, et les licences en entier. */
internal object About {
    fun page(open: (Page) -> Unit) = Page(
        "À propos",
        listOf(
            "$GAME_NAME, version $VERSION.",
            "Les instruments : VCSL et VSCO 2 Community Edition, de Versilian Studios.",
            "Les bruits de cartes, de bois, et les voix : Kenney, avec Jeffrey M. Smith et Giselle.",
            "La police : Lexend, de The Lexend Project Authors.",
            "Le code s'appuie sur Kotlin et Compose Multiplatform, de JetBrains, sur AndroidX et Skia, de Google.",
        ),
        listOf(
            licence("Licence de Lexend", "/fonts/OFL.txt", open),
            licence("Licence de Kotlin, Compose et AndroidX", "/licences/apache.txt", open),
            licence("Licence de Skia", "/licences/skia.txt", open),
        ),
    )

    private fun licence(title: String, path: String, open: (Page) -> Unit) = Setting.Link(title) { open(Page(title, paragraphs(resource(path).decodeToString()))) }

    /** Les lignes coupées à la main sont recollées : le panneau les coupe à sa largeur. */
    private fun paragraphs(text: String) = text.replace("\r", "").replace(Regex("(?m)^-{3,}$"), "\n").replace(Regex("(?m)^([A-Z &]{4,40})$"), "$1\n").split(Regex("\n\\s*\n")).map { block -> block.trim().replace(Regex("\\s*\n\\s*"), " ") }.filter { it.any(Char::isLetterOrDigit) }
}
