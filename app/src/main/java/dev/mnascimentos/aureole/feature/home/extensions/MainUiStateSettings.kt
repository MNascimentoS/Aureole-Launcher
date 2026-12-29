package dev.mnascimentos.aureole.feature.home.extensions

import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.repository.GroupSettings
import dev.mnascimentos.aureole.core.data.repository.SettingsRepository
import dev.mnascimentos.aureole.core.data.repository.isAllAppsShownWhileScrubbing
import dev.mnascimentos.aureole.core.data.repository.isContainerTipsSeen
import dev.mnascimentos.aureole.core.designsystem.model.glassLevelOf
import dev.mnascimentos.aureole.feature.home.components.appsdrawer.model.DrawerUiState
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupsUiState
import dev.mnascimentos.aureole.feature.home.model.AppearanceUiState
import dev.mnascimentos.aureole.feature.home.model.SystemUiState
import dev.mnascimentos.aureole.feature.home.model.WallpaperUiState

/** The wallpaper area with what the settings hold for it. */
internal fun WallpaperUiState.withWallpaperSettings(settingsRepository: SettingsRepository): WallpaperUiState = copy(
    isCustomWallpaperSet = settingsRepository.isCustomWallpaperSet,
    customWallpaperPath = settingsRepository.customWallpaperPath,
    wallpaperScaleType = settingsRepository.wallpaperScaleType,
    wallpaperAdjustments = settingsRepository.wallpaperAdjustments
)

/** The apps drawer area with what the settings hold for it. */
internal fun DrawerUiState.withDrawerSettings(settingsRepository: SettingsRepository): DrawerUiState = copy(
    homeButtonOpensAllApps = settingsRepository.homeButtonOpensAllApps,
    isAlphabetScrubberDisabled = settingsRepository.isAlphabetScrubberDisabled,
    isAllAppsShownWhileScrubbing = settingsRepository.isAllAppsShownWhileScrubbing,
    isSwipeDownNotificationsEnabled = settingsRepository.isSwipeDownNotificationsEnabled,
    isSwipeUpAllAppsEnabled = settingsRepository.isSwipeUpAllAppsEnabled,
    showSettingsButtonInAllApps = settingsRepository.showSettingsButtonInAllApps,
    settingsButtonPosition = settingsRepository.settingsButtonPosition,
    showSearchBarInAllApps = settingsRepository.showSearchBarInAllApps,
    searchIconPosition = settingsRepository.searchIconPosition
)

/** The system area with what the settings hold for it. */
internal fun SystemUiState.withSystemSettings(settingsRepository: SettingsRepository): SystemUiState = copy(
    isLeftHandedMode = settingsRepository.isLeftHandedMode,
    isInAppUpdateEnabled = settingsRepository.isInAppUpdateEnabled
)

/** The groups area with what the settings hold for it, plus the favorites and folders read at start. */
internal fun GroupsUiState.withGroupSettings(
    groupSettings: GroupSettings,
    containerFavsMap: Map<String, List<String>>,
    savedFolders: List<AppFolder>
): GroupsUiState = copy(
    isContainerEnabled = groupSettings.isContainerEnabled,
    isContainerBackgroundEnabled = groupSettings.isContainerBackgroundEnabled,
    isContainerExpandCell = groupSettings.isContainerExpandCell,
    showContainerAddFolderButton = groupSettings.showContainerAddFolderButton,
    containerPosition = groupSettings.containerPosition,
    showFolderLabels = groupSettings.showFolderLabels,
    favoriteAppPackages = groupSettings.favoriteAppPackages,
    containerFavorites = containerFavsMap,
    folders = savedFolders,
    isContainerTipsSeen = groupSettings.isContainerTipsSeen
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
