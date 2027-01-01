package solitaire.app

import android.content.Context

/** Dans les préférences de l'application, comme sur iOS : un fichier par nom, écrit d'un coup. */
private class PreferencesFile(
    private val name: String,
) : SaveFile {
    private val preferences get() = AndroidApp.context.getSharedPreferences(name, Context.MODE_PRIVATE)

    override fun read(): Map<String, String> = preferences.all.mapNotNull { (key, value) -> (value as? String)?.let { key to it } }.toMap()

    override fun write(entries: Map<String, String>) {
        preferences
            .edit()
            .clear()
            .apply { for ((key, value) in entries) putString(key, value) }
            .apply()
    }

    override fun sibling(name: String): SaveFile = PreferencesFile(name)
}

actual fun defaultSaveFile(): SaveFile = PreferencesFile("save.properties")
