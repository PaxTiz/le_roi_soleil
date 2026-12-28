package solitaire.app.art

import androidx.compose.ui.graphics.Color

object Palette {
    val Outline = Color(0xFF140B2E)

    // Interface : du verre sombre posé sur la lumière de la table, et une seule couleur d'accent.
    val Text = Color(0xFFFFF9E8)
    val TextSoft = Color(0xFFFFF9E8).copy(alpha = 0.85f)
    val Panel = Color(0xFF04101A).copy(alpha = 0.55f)
    val PanelSolid = Color(0xFF0B1E2A)
    val Scrim = Color(0xFF020A10)
    val Shadow = Color(0xFF01070B)
    val Accent = Color(0xFFFFD23F)
    val AccentLight = Color(0xFFFFE68A)
    val AccentShade = Color(0xFFC77B12)
    val OnAccent = Color(0xFF2A1602)

    val Paper = Color(0xFFFFF6DC)
    val PaperShade = Color(0xFFD9C6A5)
    val Red = Color(0xFFF0324F)
    val RedShade = Color(0xFFA81545)
    val Ink = Color(0xFF2C2358)
    val InkShade = Color(0xFF140B2E)

    val Yellow = Color(0xFFFFD23F)
    val YellowShade = Color(0xFFC77B12)
    val Orange = Color(0xFFFF7A2F)
    val OrangeShade = Color(0xFFB53A1C)
    val Cyan = Color(0xFF3DE0E0)

    // Une couleur par figure, très différentes en teinte ET en clarté : on les reconnaît sans lire la lettre.
    val King = Color(0xFFFFBE1A)
    val Queen = Color(0xFF7A2FC4)
    val Jack = Color(0xFF17A67E)

    val Skin = Color(0xFFFFC79A)
    val SkinShade = Color(0xFFE08F6B)
}
