package dev.mnascimentos.aureole.feature.settings.extensions

import dev.mnascimentos.aureole.core.data.model.WallpaperAdjustments
import dev.mnascimentos.aureole.core.designsystem.palette.resolveThemeSeedColor
import dev.mnascimentos.aureole.feature.settings.SettingsViewModel
import dev.mnascimentos.aureole.feature.settings.model.CardsGlassDraft
import dev.mnascimentos.aureole.feature.settings.model.SettingValue
import dev.mnascimentos.aureole.feature.settings.model.isHazeEnabled
import dev.mnascimentos.aureole.feature.settings.model.withCardsGlass

internal fun SettingsViewModel.applySettingValue(value: SettingValue) {
    when (value) {
        is SettingValue.ManualSeedColor -> handleManualSeedColor(value.color)
        is SettingValue.SelectedTheme -> handleSelectedTheme(value.themeName)
        is SettingValue.SelectedFont -> handleSelectedFont(value.fontName)
        is SettingValue.WallpaperScaleType -> handleWallpaperScaleType(value.scaleType)
        is SettingValue.CardsGlass -> handleCardsGlass(value.draft)
    }
}

private fun SettingsViewModel.handleManualSeedColor(color: Int) {
    appearanceSettings.manualSeedColor = color
    appearanceSettings.selectedThemeName = "Custom"
    wallpaperSettings.clearCustomWallpaper()
    updateUiState {
        it.copy(
            manualSeedColor = color,
            selectedThemeName = "Custom",
            isCustomWallpaperSet = false,
            customWallpaperPath = null,
            wallpaperAdjustments = WallpaperAdjustments.DEFAULT
        )
    }
}

private fun SettingsViewModel.handleSelectedTheme(themeName: String) {
    val surfaceVariantColorArgb = resolveThemeSeedColor(themeName)
    appearanceSettings.selectedThemeName = themeName
    appearanceSettings.manualSeedColor = surfaceVariantColorArgb
    updateUiState {
        it.copy(
            selectedThemeName = themeName,
            manualSeedColor = surfaceVariantColorArgb
        )
    }
}

private fun SettingsViewModel.handleSelectedFont(fontName: String) {
    appearanceSettings.selectedFontName = fontName
    updateUiState { it.copy(selectedFontName = fontName) }
}

private fun SettingsViewModel.handleWallpaperScaleType(scaleType: String) {
    wallpaperSettings.wallpaperScaleType = scaleType
    // The saved framing wins over "Image scale"; tapping the row drops it and keeps dim and blur.
    val adjustments = wallpaperSettings.wallpaperAdjustments.withoutFraming()
    wallpaperSettings.wallpaperAdjustments = adjustments
    updateUiState { it.copy(wallpaperScaleType = scaleType, wallpaperAdjustments = adjustments) }
}

private fun SettingsViewModel.handleCardsGlass(draft: CardsGlassDraft) {
    appearanceSettings.cornerRadiusDp = draft.radiusDp
    appearanceSettings.isHazeEnabled = draft.isHazeEnabled()
    appearanceSettings.hazeOpacity = draft.opacity
    if (draft.isHazeEnabled()) appearanceSettings.hazeBlurLevel = draft.glass.name
    updateUiState { it.withCardsGlass(draft) }
}
