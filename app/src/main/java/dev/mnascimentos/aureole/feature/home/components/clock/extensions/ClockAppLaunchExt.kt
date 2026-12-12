package dev.mnascimentos.aureole.feature.home.components.clock.extensions

import android.content.Context
import dev.mnascimentos.aureole.feature.home.components.quickbutton.launchAppPackage
import dev.mnascimentos.aureole.feature.home.components.quickbutton.launchSystemIntent
import dev.mnascimentos.aureole.feature.home.components.quickbutton.model.systemShortcutPackage

private const val CLOCK_SHORTCUT = "Clock"

/**
 * Opens the clock app of the device on its own start screen. With no single one (the system asks which, or it has no
 * start screen), the "show alarms" intent goes to the system instead.
 */
internal fun launchClockApp(context: Context) {
    val packageManager = context.packageManager
    val clockPackage = packageManager.systemShortcutPackage(CLOCK_SHORTCUT)
        ?.takeIf { packageManager.getLaunchIntentForPackage(it) != null }
    if (clockPackage != null) launchAppPackage(context, clockPackage) else launchSystemIntent(context, CLOCK_SHORTCUT)
}
