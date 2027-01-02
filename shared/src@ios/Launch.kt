package solitaire.app

import platform.Foundation.NSProcessInfo

// Les arguments du lancement, dans le schéma d'Xcode (Product > Scheme > Edit Scheme > Run > Arguments), ou après
// `xcrun simctl launch --console-pty <simulateur> local.solitaire`.

private val arguments get() = NSProcessInfo.processInfo.arguments

/** `-dev` : le menu développeur. */
internal actual val devAsked: Boolean get() = "-dev" in arguments

/**
 * L'argument `-chrono-direct` : comme `-chrono`, mais le rendu se fait sur le fil principal. Sur son propre fil, un rendu en
 * retard saute des images sans que la boucle d'images, donc le chronomètre, s'en aperçoive.
 */
val directRendering: Boolean get() = "-chrono-direct" in arguments

internal actual val chronoAsked: Boolean get() = directRendering || tourAsked || "-chrono" in arguments

/** `-chrono-tour` suffit : la tournée allume le chronomètre. */
internal actual val tourAsked: Boolean get() = "-chrono-tour" in arguments
