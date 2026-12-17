package dev.mnascimentos.aureole.feature.settings.model

/**
 * What the Appearance and the Behavior change on the home: theme, font, icons, sheet handle, background, cards and
 * glass; the Home button, the side of the apps, the alphabet, the swipes and the header offset (D-43). A screen
 * drawn over the home (the Customize, customize-screen-refactor D-25) reloads the home whenever this changes, and
 * only then (the apps list or an undo offer do not count).
 */
fun SettingsUiState.homeSettingsKey(): List<Any?> = listOf(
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
    hazeBlurLevel,
    homeButtonOpensAllApps,
    isLeftHandedMode,
    isAlphabetScrubberDisabled,
    isAllAppsShownWhileScrubbing,
    isSwipeUpAllAppsEnabled,
    isSwipeDownNotificationsEnabled,
    headerOffsetPercent
)
