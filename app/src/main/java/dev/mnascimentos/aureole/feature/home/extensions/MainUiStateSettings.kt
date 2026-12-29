package dev.mnascimentos.aureole.feature.home.extensions

import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.repository.SettingsRepository
import dev.mnascimentos.aureole.core.data.repository.isAllAppsShownWhileScrubbing
import dev.mnascimentos.aureole.core.data.repository.isContainerTipsSeen
import dev.mnascimentos.aureole.core.designsystem.model.glassLevelOf
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupsUiState
import dev.mnascimentos.aureole.feature.home.model.AppearanceUiState
import dev.mnascimentos.aureole.feature.home.model.MainUiState

/** The main state with what the settings hold for it. */
internal fun MainUiState.withSettings(settingsRepository: SettingsRepository): MainUiState = copy(
    isLeftHandedMode = settingsRepository.isLeftHandedMode,
    homeButtonOpensAllApps = settingsRepository.homeButtonOpensAllApps,
    isCustomWallpaperSet = settingsRepository.isCustomWallpaperSet,
    customWallpaperPath = settingsRepository.customWallpaperPath,
    wallpaperScaleType = settingsRepository.wallpaperScaleType,
    wallpaperAdjustments = settingsRepository.wallpaperAdjustments,
    isInAppUpdateEnabled = settingsRepository.isInAppUpdateEnabled,
    isAlphabetScrubberDisabled = settingsRepository.isAlphabetScrubberDisabled,
    isAllAppsShownWhileScrubbing = settingsRepository.isAllAppsShownWhileScrubbing,
    isSwipeDownNotificationsEnabled = settingsRepository.isSwipeDownNotificationsEnabled,
    isSwipeUpAllAppsEnabled = settingsRepository.isSwipeUpAllAppsEnabled,
    showSettingsButtonInAllApps = settingsRepository.showSettingsButtonInAllApps,
    settingsButtonPosition = settingsRepository.settingsButtonPosition,
    showSearchBarInAllApps = settingsRepository.showSearchBarInAllApps,
    searchIconPosition = settingsRepository.searchIconPosition
)

/** The groups area with what the settings hold for it, plus the favorites and folders read at start. */
internal fun GroupsUiState.withGroupSettings(
    settingsRepository: SettingsRepository,
    containerFavsMap: Map<String, List<String>>,
    savedFolders: List<AppFolder>
): GroupsUiState = copy(
    isContainerEnabled = settingsRepository.isContainerEnabled,
    isContainerBackgroundEnabled = settingsRepository.isContainerBackgroundEnabled,
    isContainerExpandCell = settingsRepository.isContainerExpandCell,
    showContainerAddFolderButton = settingsRepository.showContainerAddFolderButton,
    containerPosition = settingsRepository.containerPosition,
    showFolderLabels = settingsRepository.showFolderLabels,
    favoriteAppPackages = settingsRepository.favoriteAppPackages,
    containerFavorites = containerFavsMap,
    folders = savedFolders,
    isContainerTipsSeen = settingsRepository.isContainerTipsSeen
)

/** The appearance area with what the settings hold for it. */
internal fun AppearanceUiState.withAppearanceSettings(settingsRepository: SettingsRepository): AppearanceUiState =
    copy(
        isDynamicWallpaperEnabled = settingsRepository.isDynamicWallpaperEnabled,
        manualSeedColor = settingsRepository.manualSeedColor,
        selectedThemeName = settingsRepository.selectedThemeName,
        selectedFontName = settingsRepository.selectedFontName,
        isHazeEnabled = settingsRepository.isHazeEnabled,
        isHazeSupported = settingsRepository.isHazeSupported,
        hazeOpacity = settingsRepository.hazeOpacity,
        glassLevel = glassLevelOf(settingsRepository.hazeBlurLevel),
        isThemedAppIconsEnabled = settingsRepository.isThemedAppIconsEnabled,
        isSheetHandleHidden = settingsRepository.isSheetHandleHidden,
        headerOffsetPercent = settingsRepository.headerOffsetPercent,
        cornerRadiusDp = settingsRepository.cornerRadiusDp
    )
