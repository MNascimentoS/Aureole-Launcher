package dev.mnascimentos.aureole.core.data.repository

import androidx.core.content.edit
import dev.mnascimentos.aureole.core.designsystem.palette.resolveThemeSeedColor
import dev.mnascimentos.aureole.core.designsystem.palette.vividBackgroundReplacement

private const val KEY_VIVID_BACKGROUND_MIGRATED = "vivid_background_migrated"

/**
 * One-time migration of the removed "Vivid" background swatches: a background saved from
 * one of [vividColors] becomes the default palette (see [vividBackgroundReplacement]). Runs once; later calls do
 * nothing.
 */
fun SettingsRepository.migrateVividBackground(vividColors: Collection<Int>) {
    if (prefs.getBoolean(KEY_VIVID_BACKGROUND_MIGRATED, false)) return
    vividBackgroundReplacement(selectedThemeName, manualSeedColor, vividColors)?.let { themeName ->
        selectedThemeName = themeName
        manualSeedColor = resolveThemeSeedColor(themeName)
    }
    prefs.edit { putBoolean(KEY_VIVID_BACKGROUND_MIGRATED, true) }
}
