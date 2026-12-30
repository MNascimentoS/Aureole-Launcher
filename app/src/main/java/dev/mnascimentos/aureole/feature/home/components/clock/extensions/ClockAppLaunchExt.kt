package dev.mnascimentos.aureole.feature.home.components.clock.extensions

import android.content.Context
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.core.launch.LaunchPlace
import dev.mnascimentos.aureole.core.launch.LaunchRequest
import dev.mnascimentos.aureole.core.launch.LaunchTarget
import dev.mnascimentos.aureole.feature.home.components.quickbutton.model.systemShortcutPackage

private const val CLOCK_SHORTCUT = "Clock"

/**
 * What a tap on the clock opens: the clock app of the device on its own start screen. With no single one (the system
 * asks which, or it has no start screen), the "show alarms" intent goes to the system instead.
 */
internal fun clockLaunchRequest(context: Context): LaunchRequest {
    val packageManager = context.packageManager
    val clockPackage = packageManager.systemShortcutPackage(CLOCK_SHORTCUT)
        ?.takeIf { packageManager.getLaunchIntentForPackage(it) != null }
    val target = if (clockPackage != null) LaunchTarget.App(clockPackage) else LaunchTarget.SystemIntent(CLOCK_SHORTCUT)
    return LaunchRequest(target, LaunchPlace.Clock, TextResource.fromResId(R.string.home_shortcut_name_clock))
}
