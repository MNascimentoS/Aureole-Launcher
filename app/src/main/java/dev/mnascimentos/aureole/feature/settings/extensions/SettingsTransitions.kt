package dev.mnascimentos.aureole.feature.settings.extensions

import android.app.Activity
import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.os.Build
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.designsystem.utils.AppMotion
import dev.mnascimentos.aureole.feature.settings.SettingsActivity

/**
 * Whether the settings can grow over the screen that opened them, seen through their window until they cover it (D-54).
 * Before Android 11 a window cannot stop being see-through, so they rise into place instead.
 */
val canRevealSettings: Boolean
    get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R

/** Opens the Aureole settings, growing out of the sheet under them as "Add widgets" does (D-54). */
fun Context.openAureoleSettings() {
    val rise = if (canRevealSettings || !AppMotion.areAnimationsEnabled) 0 else R.anim.settings_open
    val options = ActivityOptions.makeCustomAnimation(this, rise, 0)
    startActivity(Intent(this, SettingsActivity::class.java), options.toBundle())
}

/** From here on nothing shows through the settings: the home under them stops, as under any screen. */
internal fun Activity.stopShowingWhatIsUnder() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) setTranslucent(false)
}

/** Leaving, the settings go down the way they came. Called as they open and as they finish. */
internal fun Activity.applySettingsCloseTransition() {
    val close = if (AppMotion.areAnimationsEnabled) R.anim.settings_close else 0
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        overrideActivityTransition(Activity.OVERRIDE_TRANSITION_CLOSE, 0, close)
    } else if (isFinishing) {
        overridePendingTransition(0, close)
    }
}
