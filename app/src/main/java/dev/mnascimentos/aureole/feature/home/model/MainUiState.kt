package dev.mnascimentos.aureole.feature.home.model

import dev.mnascimentos.aureole.composable.undo.model.UndoSnackbarState
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.QuickButtonModel
import dev.mnascimentos.aureole.core.data.model.WallpaperAdjustments
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingUiState
import dev.mnascimentos.aureole.feature.home.grid.model.GridLimits

data class MainUiState(
    val apps: List<AppInfo> = emptyList(),
    val filteredApps: List<AppInfo> = emptyList(),
    val alphabet: List<Char> = emptyList(),
    val letterIndexMap: Map<Char, Int> = emptyMap(),
    val isLoading: Boolean = true,

    // Settings
    val isLeftHandedMode: Boolean = false,
    val undoSnackbar: UndoSnackbarState? = null,
    val homeButtonOpensAllApps: Boolean = true,
    val isCustomWallpaperSet: Boolean = false,
    val customWallpaperPath: String? = null,
    val wallpaperScaleType: String = "Crop",
    val wallpaperAdjustments: WallpaperAdjustments = WallpaperAdjustments.DEFAULT,
    val isInAppUpdateEnabled: Boolean = true,
    val isAlphabetScrubberDisabled: Boolean = false,
    /** With a finger on the alphabet the apps list keeps every app; off shows only the letter under it. */
    val isAllAppsShownWhileScrubbing: Boolean = false,
    val isSwipeDownNotificationsEnabled: Boolean = false,
    val isSwipeUpAllAppsEnabled: Boolean = false,
    val showSettingsButtonInAllApps: Boolean = true,
    val settingsButtonPosition: String = "Right",
    val showSearchBarInAllApps: Boolean = true,
    val searchIconPosition: String = "Left",
    val showUpdateAvailableDialog: Boolean = false,
    val showUpdateDownloadedDialog: Boolean = false,
    val showReleaseNotesBottomSheet: Boolean = false,
    val currentVersionName: String = "0.3.13",

    // UI State for Dialogs/Drawer & Folders
    val searchQuery: String = "",
    /** The query `filteredApps` was computed for: it trails `searchQuery` by the debounce. */
    val appliedSearchQuery: String = "",
    val showSettingsDialog: Boolean = false,
    val isAllAppsDrawerOpen: Boolean = false,
    /** The shortcut that opened the apps list; kept while it closes so it leaves the same way. */
    val allAppsOpenSource: AllAppsOpenSource = AllAppsOpenSource.BOTTOM,

    // Dynamic Grid Engine
    val gridItems: List<LauncherItemState> = emptyList(),
    val portraitGridItems: List<LauncherItemState> = emptyList(),
    val landscapeGridItems: List<LauncherItemState> = emptyList(),
    val cachedPortraitGridItems: List<LauncherItemState>? = null,
    val cachedLandscapeGridItems: List<LauncherItemState>? = null,
    val cachedGridItems: List<LauncherItemState>? = null,
    val gridLimits: GridLimits = GridLimits(),
    val isLandscape: Boolean = false,
    val isGridEditMode: Boolean = false,
    /** This state is drawn by the miniature of the home: widgets are a still picture there. */
    val isMiniature: Boolean = false,
    val editingGridItem: LauncherItemState? = null,
    val showAddContainerDialog: Boolean = false,
    val showCustomizeBottomSheet: Boolean = false,
    /** The Customize is sliding out, or only its Undo is left: nothing of it covers the home any more. */
    val isCustomizeLeaving: Boolean = false,
    val showQuickButtonSettingsBottomSheet: Boolean = false,
    val showQuickButtonAppearanceBottomSheet: Boolean = false,
    val showShortcutSelectionBottomSheet: Boolean = false,
    val activeQuickButtonId: String? = null,
    val activeQuickButtonModel: QuickButtonModel? = null,
    val editingShortcutType: String? = null,
    val targetParentContainerId: String? = null,
    val gridErrorMessage: TextResource? = null,

    // First user experience
    val onboarding: OnboardingUiState = OnboardingUiState()
)

data class ContainerAppBottomSheetState(
    val app: AppInfo,
    val panelId: String
)

data class ContainerFolderBottomSheetState(
    val folder: AppFolder,
    val panelId: String
)

data class FolderAppBottomSheetState(
    val app: AppInfo,
    val folder: AppFolder
)

data class WidgetStackBottomSheetState(
    val widgetId: Int?,
    val stackId: String
)

/** The first app sync has not delivered any app yet: app lists show their skeleton. */
val MainUiState.isAppsLoading: Boolean
    get() = isLoading && apps.isEmpty()
