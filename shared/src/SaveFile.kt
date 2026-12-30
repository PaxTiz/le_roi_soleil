package solitaire.app

/** Un fichier de sauvegarde : des paires clé = valeur, lues et écrites d'un coup. Absent ou illisible, il est vide. */
interface SaveFile {
    fun read(): Map<String, String>

    /** Remplace tout le contenu. Une coupure pendant l'écriture ne doit pas abîmer l'ancien. */
    fun write(entries: Map<String, String>)

    /** Un autre fichier, rangé au même endroit. */
    fun sibling(name: String): SaveFile
}

/** Le fichier principal, là où la plateforme range les données des applications. */
expect fun defaultSaveFile(): SaveFile
