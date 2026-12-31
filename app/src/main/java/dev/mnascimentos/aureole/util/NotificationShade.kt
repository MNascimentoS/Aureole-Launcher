package dev.mnascimentos.aureole.util

import android.content.Context

/**
 * Opens the system notification shade for the swipe down on the home. Comes from Koin, so a test of the gesture can
 * record the call instead of pulling the real shade over the screen.
 */
fun interface NotificationShade {
    fun expand(context: Context)
}

/** The real shade, through [IntentUtils.expandNotificationShade]. */
val SystemNotificationShade = NotificationShade { context -> IntentUtils.expandNotificationShade(context) }
