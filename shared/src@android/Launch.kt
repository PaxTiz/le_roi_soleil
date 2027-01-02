package solitaire.app

/**
 * Les options du lancement, données par `adb shell am start -n local.solitaire/solitaire.android.MainActivity --ez dev
 * true` : `dev` ouvre le menu développeur, `chrono` allume le chronomètre, `tour` aussi, et joue la tournée.
 */
internal actual val devAsked: Boolean get() = "dev" in AndroidApp.options

internal actual val chronoAsked: Boolean get() = tourAsked || "chrono" in AndroidApp.options

internal actual val tourAsked: Boolean get() = "tour" in AndroidApp.options
