package dev.mnascimentos.aureole.feature.home.extensions

import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.repository.SettingsRepository
import dev.mnascimentos.aureole.core.data.repository.isAllAppsShownWhileScrubbing
import dev.mnascimentos.aureole.core.data.repository.isContainerTipsSeen
import dev.mnascimentos.aureole.core.designsystem.model.glassLevelOf
import dev.mnascimentos.aureole.feature.home.model.MainUiState

/** The main state with what the settings hold for it, plus the favorites and folders read at start. */
internal fun MainUiState.withSettings(
    settingsRepository: SettingsRepository,
    containerFavsMap: Map<String, List<String>>,
    savedFolders: List<AppFolder>
): MainUiState = copy(
    isLeftHandedMode = settingsRepository.isLeftHandedMode,
    isContainerEnabled = settingsRepository.isContainerEnabled,
    isContainerBackgroundEnabled = settingsRepository.isContainerBackgroundEnabled,
    isContainerExpandCell = settingsRepository.isContainerExpandCell,
    showContainerAddFolderButton = settingsRepository.showContainerAddFolderButton,
    containerPosition = settingsRepository.containerPosition,
    showFolderLabels = settingsRepository.showFolderLabels,
    homeButtonOpensAllApps = settingsRepository.homeButtonOpensAllApps,
    favoriteAppPackages = settingsRepository.favoriteAppPackages,
    containerFavorites = containerFavsMap,
    folders = savedFolders,
    isCustomWallpaperSet = settingsRepository.isCustomWallpaperSet,
    customWallpaperPath = settingsRepository.customWallpaperPath,
    wallpaperScaleType = settingsRepository.wallpaperScaleType,
    wallpaperAdjustments = settingsRepository.wallpaperAdjustments,
    isDynamicWallpaperEnabled = settingsRepository.isDynamicWallpaperEnabled,
    manualSeedColor = settingsRepository.manualSeedColor,
    selectedThemeName = settingsRepository.selectedThemeName,
    selectedFontName = settingsRepository.selectedFontName,
    isHazeEnabled = settingsRepository.isHazeEnabled,
    isHazeSupported = settingsRepository.isHazeSupported,
    hazeOpacity = settingsRepository.hazeOpacity,
    glassLevel = glassLevelOf(settingsRepository.hazeBlurLevel),
    isInAppUpdateEnabled = settingsRepository.isInAppUpdateEnabled,
    isThemedAppIconsEnabled = settingsRepository.isThemedAppIconsEnabled,
    isSheetHandleHidden = settingsRepository.isSheetHandleHidden,
    isAlphabetScrubberDisabled = settingsRepository.isAlphabetScrubberDisabled,
    isAllAppsShownWhileScrubbing = settingsRepository.isAllAppsShownWhileScrubbing,
    isSwipeDownNotificationsEnabled = settingsRepository.isSwipeDownNotificationsEnabled,
    isSwipeUpAllAppsEnabled = settingsRepository.isSwipeUpAllAppsEnabled,
    showSettingsButtonInAllApps = settingsRepository.showSettingsButtonInAllApps,
    settingsButtonPosition = settingsRepository.settingsButtonPosition,
    showSearchBarInAllApps = settingsRepository.showSearchBarInAllApps,
    searchIconPosition = settingsRepository.searchIconPosition,
    headerOffsetPercent = settingsRepository.headerOffsetPercent,
    cornerRadiusDp = settingsRepository.cornerRadiusDp,
    isContainerTipsSeen = settingsRepository.isContainerTipsSeen
)
