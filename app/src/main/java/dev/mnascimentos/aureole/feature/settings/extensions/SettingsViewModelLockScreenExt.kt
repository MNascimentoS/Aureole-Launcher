package dev.mnascimentos.aureole.feature.settings.extensions

import androidx.lifecycle.viewModelScope
import dev.mnascimentos.aureole.feature.settings.SettingsViewModel
import dev.mnascimentos.aureole.feature.settings.model.lockScreenErrorOf
import kotlinx.coroutines.launch

/**
 * Puts the background just saved on the lock screen, when the option is on. With [undo] it brings back the
 * image applied before instead. Runs in the background; a failure shows "Couldn't change the lock screen"
 * and the home carries on as it is.
 */
internal fun SettingsViewModel.applyLockScreen(undo: Boolean = false) {
    if (!wallpaperSettings.applyToLockScreen) return
    viewModelScope.launch {
        val lockScreen = wallpaperSettings.lockScreen
        val applied = if (undo) lockScreen.applyPrevious() else lockScreen.applyCurrent()
        reportLockScreenResult(applied)
    }
}

/** "Also use on lock screen" turned on: remembers the warning was seen and applies the background now. */
fun SettingsViewModel.turnLockScreenOn() {
    if (!wallpaperSettings.lockScreen.canSet()) return
    wallpaperSettings.applyToLockScreen = true
    wallpaperSettings.isLockScreenNoticeSeen = true
    updateUiState { it.copy(applyToLockScreen = true, isLockScreenNoticeSeen = true) }
    applyLockScreen()
}

/**
 * Turned off: the lock screen stays as it is, or goes back to the system wallpaper when [restoreSystem].
 */
fun SettingsViewModel.turnLockScreenOff(restoreSystem: Boolean) {
    wallpaperSettings.applyToLockScreen = false
    updateUiState { it.copy(applyToLockScreen = false) }
    if (!restoreSystem) return
    viewModelScope.launch { reportLockScreenResult(wallpaperSettings.lockScreen.clear()) }
}

private fun SettingsViewModel.reportLockScreenResult(applied: Boolean) {
    val error = lockScreenErrorOf(applied) ?: return
    updateUiState { it.copy(errorMessage = error) }
}
