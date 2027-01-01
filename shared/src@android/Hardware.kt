package solitaire.app

import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator
import android.provider.Settings

internal actual object Hardware {
    @Suppress("DEPRECATION") // Son remplaçant n'existe qu'à partir d'Android 12.
    private val vibrator by lazy { AndroidApp.context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator }

    actual val vibrates get() = vibrator.hasVibrator()
    actual val silentSwitch get() = false

    /** « Supprimer les animations » met leur durée à zéro. */
    actual val calm get() = Settings.Global.getFloat(AndroidApp.context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f

    actual fun vibrate(pulse: Pulse) =
        vibrator.vibrate(
            VibrationEffect.createPredefined(
                when (pulse) {
                    Pulse.Light -> VibrationEffect.EFFECT_TICK
                    Pulse.Firm -> VibrationEffect.EFFECT_CLICK
                    Pulse.Heavy -> VibrationEffect.EFFECT_HEAVY_CLICK
                },
            ),
        )
}
