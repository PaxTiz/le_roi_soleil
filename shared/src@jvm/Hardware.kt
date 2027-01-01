package solitaire.app

import java.util.concurrent.TimeUnit

internal actual object Hardware {
    actual val vibrates get() = false
    actual val silentSwitch get() = false

    /** Java n'en dit rien : sur Mac, on le demande au système. */
    actual val calm: Boolean by lazy {
        try {
            if ("mac" !in System.getProperty("os.name").lowercase()) {
                false
            } else {
                val asked = ProcessBuilder("defaults", "read", "com.apple.universalaccess", "reduceMotion").redirectErrorStream(true).start()
                asked.waitFor(500, TimeUnit.MILLISECONDS) && asked.inputStream
                    .bufferedReader()
                    .readText()
                    .trim() == "1"
            }
        } catch (_: Exception) {
            false
        }
    }

    actual fun vibrate(pulse: Pulse) = Unit
}
