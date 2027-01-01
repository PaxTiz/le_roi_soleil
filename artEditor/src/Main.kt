package solitaire.arteditor

import org.jetbrains.skia.Surface

fun main(args: Array<String>) {
    val surface = Surface.makeRasterN32Premul(8, 8)
    check(surface != null) { "Skiko ne s'est pas chargé" }
    println("artEditor ok (${args.joinToString(" ")})")
}
