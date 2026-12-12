package dev.mnascimentos.aureole.feature.settings.model

/**
 * What the Appearance changes on the home: theme, font, icons, sheet handle, background, cards and glass. A screen
 * drawn over the home (the Customize, customize-screen-refactor D-25) reloads the home whenever this changes, and
 * only then (the apps list or an undo offer do not count).
 */
fun SettingsUiState.appearanceKey(): List<Any?> = listOf(
    selectedThemeName,
    selectedFontName,
    isThemedAppIconsEnabled,
    isSheetHandleHidden,
    isCustomWallpaperSet,
    customWallpaperPath,
    wallpaperScaleType,
    wallpaperAdjustments,
    manualSeedColor,
    cornerRadiusDp,
    isHazeEnabled,
    hazeOpacity,
    hazeBlurLevel
)
