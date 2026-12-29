package dev.mnascimentos.aureole.feature.home.extensions

import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.repository.AppearanceSettings
import dev.mnascimentos.aureole.core.data.repository.DrawerSettings
import dev.mnascimentos.aureole.core.data.repository.GroupSettings
import dev.mnascimentos.aureole.core.data.repository.SystemSettings
import dev.mnascimentos.aureole.core.data.repository.WallpaperSettings
import dev.mnascimentos.aureole.core.data.repository.isContainerTipsSeen
import dev.mnascimentos.aureole.core.designsystem.model.glassLevelOf
import dev.mnascimentos.aureole.feature.home.components.appsdrawer.model.DrawerUiState
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupsUiState
import dev.mnascimentos.aureole.feature.home.model.AppearanceUiState
import dev.mnascimentos.aureole.feature.home.model.SystemUiState
import dev.mnascimentos.aureole.feature.home.model.WallpaperUiState

/** The wallpaper area with what the settings hold for it. */
internal fun WallpaperUiState.withWallpaperSettings(wallpaperSettings: WallpaperSettings): WallpaperUiState = copy(
    isCustomWallpaperSet = wallpaperSettings.isCustomWallpaperSet,
    customWallpaperPath = wallpaperSettings.customWallpaperPath,
    wallpaperScaleType = wallpaperSettings.wallpaperScaleType,
    wallpaperAdjustments = wallpaperSettings.wallpaperAdjustments
)

/** The apps drawer area with what the settings hold for it. */
internal fun DrawerUiState.withDrawerSettings(drawerSettings: DrawerSettings): DrawerUiState = copy(
    homeButtonOpensAllApps = drawerSettings.homeButtonOpensAllApps,
    isAlphabetScrubberDisabled = drawerSettings.isAlphabetScrubberDisabled,
    isAllAppsShownWhileScrubbing = drawerSettings.isAllAppsShownWhileScrubbing,
    isSwipeDownNotificationsEnabled = drawerSettings.isSwipeDownNotificationsEnabled,
    isSwipeUpAllAppsEnabled = drawerSettings.isSwipeUpAllAppsEnabled,
    showSettingsButtonInAllApps = drawerSettings.showSettingsButtonInAllApps,
    settingsButtonPosition = drawerSettings.settingsButtonPosition,
    showSearchBarInAllApps = drawerSettings.showSearchBarInAllApps,
    searchIconPosition = drawerSettings.searchIconPosition
)

/** The system area with what the settings hold for it. */
internal fun SystemUiState.withSystemSettings(systemSettings: SystemSettings): SystemUiState = copy(
    isLeftHandedMode = systemSettings.isLeftHandedMode,
    isInAppUpdateEnabled = systemSettings.isInAppUpdateEnabled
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
internal fun AppearanceUiState.withAppearanceSettings(appearanceSettings: AppearanceSettings): AppearanceUiState =
    copy(
        isDynamicWallpaperEnabled = appearanceSettings.isDynamicWallpaperEnabled,
        manualSeedColor = appearanceSettings.manualSeedColor,
        selectedThemeName = appearanceSettings.selectedThemeName,
        selectedFontName = appearanceSettings.selectedFontName,
        isHazeEnabled = appearanceSettings.isHazeEnabled,
        isHazeSupported = appearanceSettings.isHazeSupported,
        hazeOpacity = appearanceSettings.hazeOpacity,
        glassLevel = glassLevelOf(appearanceSettings.hazeBlurLevel),
        isThemedAppIconsEnabled = appearanceSettings.isThemedAppIconsEnabled,
        isSheetHandleHidden = appearanceSettings.isSheetHandleHidden,
        headerOffsetPercent = appearanceSettings.headerOffsetPercent,
        cornerRadiusDp = appearanceSettings.cornerRadiusDp
    )
