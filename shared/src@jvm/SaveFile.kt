package solitaire.app

import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.util.Properties
import kotlin.io.path.createDirectories
import kotlin.io.path.exists
import kotlin.io.path.reader
import kotlin.io.path.writer

/** Un fichier texte au format des Properties de Java. */
class PropertiesFile(
    private val path: Path,
) : SaveFile {
    override fun read(): Map<String, String> =
        try {
            Properties().apply { if (path.exists()) path.reader().use(::load) }.let { values -> values.stringPropertyNames().associateWith { values.getProperty(it) } }
        } catch (_: IOException) {
            emptyMap()
        } catch (_: IllegalArgumentException) {
            emptyMap()
        }

    override fun write(entries: Map<String, String>) {
        try {
            path.parent.createDirectories()
            // Écriture à côté puis remplacement : une coupure ne peut pas abîmer la sauvegarde.
            val temporary = path.resolveSibling("${path.fileName}.tmp")
            temporary.writer().use { Properties().apply { putAll(entries) }.store(it, null) }
            Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING)
        } catch (error: IOException) {
            System.err.println("Sauvegarde impossible : ${error.message}")
        }
    }

    override fun sibling(name: String): SaveFile = PropertiesFile(path.resolveSibling(name))
}

actual fun defaultSaveFile(): SaveFile {
    val home = Path.of(System.getProperty("user.home"))
    val os = System.getProperty("os.name").lowercase()
    val base =
        when {
            "mac" in os -> home.resolve("Library/Application Support")
            "win" in os -> System.getenv("APPDATA")?.let(Path::of) ?: home
            else -> System.getenv("XDG_DATA_HOME")?.let(Path::of) ?: home.resolve(".local/share")
        }
    return PropertiesFile(base.resolve("SolitaireIsh/save.properties"))
}
