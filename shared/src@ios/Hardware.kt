package solitaire.app

import platform.UIKit.UIAccessibilityIsReduceMotionEnabled
import platform.UIKit.UIDevice
import platform.UIKit.UIImpactFeedbackGenerator
import platform.UIKit.UIImpactFeedbackStyle
import platform.UIKit.UIUserInterfaceIdiomPhone

internal actual object Hardware {
    private val phone get() = UIDevice.currentDevice.userInterfaceIdiom == UIUserInterfaceIdiomPhone

    // Un iPad ne vibre pas, et n'a plus de bouton silence.
    actual val vibrates get() = phone
    actual val silentSwitch get() = phone
    actual val calm get() = UIAccessibilityIsReduceMotionEnabled()

    private val generators = HashMap<Pulse, UIImpactFeedbackGenerator>()

    actual fun vibrate(pulse: Pulse) {
        generators
            .getOrPut(pulse) {
                UIImpactFeedbackGenerator(
                    when (pulse) {
                        Pulse.Light -> UIImpactFeedbackStyle.UIImpactFeedbackStyleLight
                        Pulse.Firm -> UIImpactFeedbackStyle.UIImpactFeedbackStyleMedium
                        Pulse.Heavy -> UIImpactFeedbackStyle.UIImpactFeedbackStyleHeavy
                    },
                )
            }.impactOccurred()
    }
}
