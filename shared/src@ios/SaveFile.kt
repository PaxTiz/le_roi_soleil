package solitaire.app

import platform.Foundation.NSUserDefaults

/** Dans les réglages de l'application : un dictionnaire par fichier, écrit d'un coup. */
private class DefaultsFile(
    private val name: String,
) : SaveFile {
    override fun read(): Map<String, String> =
        NSUserDefaults.standardUserDefaults
            .dictionaryForKey(name)
            .orEmpty()
            .entries
            .mapNotNull { (key, value) -> if (key is String && value is String) key to value else null }
            .toMap()

    override fun write(entries: Map<String, String>) = NSUserDefaults.standardUserDefaults.setObject(entries, forKey = name)

    override fun sibling(name: String): SaveFile = DefaultsFile(name)
}

actual fun defaultSaveFile(): SaveFile = DefaultsFile("save.properties")
