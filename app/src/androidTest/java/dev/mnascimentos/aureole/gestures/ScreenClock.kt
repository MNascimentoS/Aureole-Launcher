package dev.mnascimentos.aureole.gestures

import android.os.SystemClock
import androidx.compose.ui.test.junit4.ComposeTestRule

/**
 * Lets [millis] go by on the clock a screen made with the motion composition animates by: on a phone, the real one.
 * Waits on a condition with a deadline, never a sleep.
 */
fun ComposeTestRule.passOnTheScreenClock(millis: Long) {
    val start = SystemClock.uptimeMillis()
    waitFor(millis + GESTURE_WAIT_MS) { SystemClock.uptimeMillis() - start >= millis }
}
