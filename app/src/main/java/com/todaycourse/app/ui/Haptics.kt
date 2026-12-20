package com.todaycourse.app.ui

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * App-wide motor feedback. Disabled by default; every entry point checks the user setting first.
 * Uses Android's built-in haptic constants so the phone's own motor tuning and system haptic
 * preferences stay in control.
 */
class AppHaptics(
    private val view: View?,
    val enabled: Boolean,
) {
    private fun perform(constant: Int) {
        if (!enabled) return
        val target = view ?: return
        try {
            target.performHapticFeedback(constant)
        } catch (_: Throwable) {
            // Haptic capability is best-effort; a missing motor or detached view must never crash.
        }
    }

    /** Light touch for taps, chips and navigation. */
    fun tap() = perform(HapticFeedbackConstants.VIRTUAL_KEY)

    /** Crisp tick for switches, week changes and steppers. */
    fun tick() = perform(HapticFeedbackConstants.CLOCK_TICK)

    /** Positive confirmation: save, sync started, switch turned on. */
    fun confirm() = perform(HapticFeedbackConstants.CONFIRM)

    /** Destructive confirmation or validation failure. */
    fun reject() = perform(HapticFeedbackConstants.REJECT)

    /** Swipe crossed the week-switch threshold. */
    fun threshold() {
        val constant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            HapticFeedbackConstants.GESTURE_THRESHOLD_ACTIVATE
        } else {
            HapticFeedbackConstants.CLOCK_TICK
        }
        perform(constant)
    }

    /** A gesture or drag settled. */
    fun gestureEnd() = perform(HapticFeedbackConstants.GESTURE_END)
}

val LocalAppHaptics = staticCompositionLocalOf { AppHaptics(null, false) }