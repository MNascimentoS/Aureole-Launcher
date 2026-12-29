package dev.mnascimentos.aureole.feature.home.model

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import dev.mnascimentos.aureole.composable.undo.model.UndoSnackbarState
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.core.data.model.ClockConfig
import dev.mnascimentos.aureole.core.data.model.ContainerModel
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.QuickButtonModel
import dev.mnascimentos.aureole.core.data.model.WallpaperAdjustments
import dev.mnascimentos.aureole.core.data.repository.SettingsRepository
import dev.mnascimentos.aureole.core.designsystem.model.GlassLevel
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingUiState
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.blocksHome
import dev.mnascimentos.aureole.feature.home.grid.model.GridLimits

data class MainUiState(
    val apps: List<AppInfo> = emptyList(),
    val filteredApps: List<AppInfo> = emptyList(),
    val alphabet: List<Char> = emptyList(),
    val letterIndexMap: Map<Char, Int> = emptyMap(),
    val isLoading: Boolean = true,

    // Widgets
    val topWidgetIds: List<Int> = emptyList(),
    val widgetStacks: Map<String, List<Int>> = emptyMap(),
    val targetWidgetStackId: String? = null,
    val widgetRowHeight: Dp = 160.dp,
    val isWidgetRowEnabled: Boolean = true,
    val showWidgetPicker: Boolean = false,
    val pendingWidgetId: Int = -1,
    /** Folder the widget picker was opened for: the widget picked goes into it, not into a "Widgets" group. */
    val targetWidgetFolderId: String? = null,
    /** Host ids no folder uses anymore, waiting for the widget host to delete them. */
    val widgetIdsToRelease: List<Int> = emptyList(),
    /** Widgets picked for the folder still being created; they go into it when it is made, or are let go. */
    val newFolderWidgetIds: List<Int> = emptyList(),

    // Settings
    val isLeftHandedMode: Boolean = false,
    val undoSnackbar: UndoSnackbarState? = null,
    val isContainerEnabled: Boolean = true,
    val isContainerBackgroundEnabled: Boolean = true,
    val isContainerExpandCell: Boolean = false,
    val clockStyle: String = SettingsRepository.DEFAULT_CLOCK_STYLE,
    val clockCustomGreeting: String = "",
    val clockMessage: String = ClockConfig.DEFAULT_MESSAGE,
    val clockAlignment: String = SettingsRepository.DEFAULT_CLOCK_ALIGNMENT,
    val clockFontFamily: String = SettingsRepository.DEFAULT_CLOCK_FONT_FAMILY,
    val clockFontBold: Boolean = SettingsRepository.DEFAULT_CLOCK_FONT_BOLD,
    val clockTextSize: String = ClockConfig.DEFAULT_TEXT_SIZE,
    val clockTimeFormat: String = SettingsRepository.DEFAULT_CLOCK_TIME_FORMAT,
    val clockDateFormat: String = SettingsRepository.DEFAULT_CLOCK_DATE_FORMAT,
    val clockTextColor: Int = 0,
    val clockBackgroundColor: Int = 0,
    val clockTextColorRef: String? = null,
    val clockBackgroundColorRef: String? = null,
    /** A `ClockCardFill` key: glass, solid or as the launcher. */
    val clockCardFill: String = ClockConfig.DEFAULT_CARD_FILL,
    /** The look of each clock on the grid by item id; a clock missing here uses the clock fields above. */
    val clockConfigs: Map<String, ClockConfig> = emptyMap(),
    val showContainerAddFolderButton: Boolean = true,
    val containerPosition: String = "Center",
    val showFolderLabels: Boolean = false,
    val homeButtonOpensAllApps: Boolean = true,
    val isCustomWallpaperSet: Boolean = false,
    val customWallpaperPath: String? = null,
    val wallpaperScaleType: String = "Crop",
    val wallpaperAdjustments: WallpaperAdjustments = WallpaperAdjustments.DEFAULT,
    val isDynamicWallpaperEnabled: Boolean = false,
    val manualSeedColor: Int = SettingsRepository.DEFAULT_SEED_COLOR,
    val selectedThemeName: String = "Frostbite",
    val selectedFontName: String = "Istok Web",
    val isHazeEnabled: Boolean = true,
    val isHazeSupported: Boolean = true,
    val hazeOpacity: Float = 0.5f,
    val glassLevel: GlassLevel = GlassLevel.MEDIUM,
    val isInAppUpdateEnabled: Boolean = true,
    val isThemedAppIconsEnabled: Boolean = false,
    val isSheetHandleHidden: Boolean = false,
    val isAlphabetScrubberDisabled: Boolean = false,
    /** With a finger on the alphabet the apps list keeps every app; off shows only the letter under it. */
    val isAllAppsShownWhileScrubbing: Boolean = false,
    val isSwipeDownNotificationsEnabled: Boolean = false,
    val isSwipeUpAllAppsEnabled: Boolean = false,
    val showSettingsButtonInAllApps: Boolean = true,
    val settingsButtonPosition: String = "Right",
    val showSearchBarInAllApps: Boolean = true,
    val searchIconPosition: String = "Left",
    val headerOffsetPercent: Int = 10,
    val cornerRadiusDp: Int = SettingsRepository.DEFAULT_CORNER_RADIUS_DP,
    val showUpdateAvailableDialog: Boolean = false,
    val showUpdateDownloadedDialog: Boolean = false,
    val showReleaseNotesBottomSheet: Boolean = false,
    val currentVersionName: String = "0.3.13",

    // Favorites & Folders
    val favoriteAppPackages: List<String> = emptyList(),
    val containerFavorites: Map<String, List<String>> = emptyMap(),
    val activeFavoriteContainerId: String? = null,
    val folders: List<AppFolder> = emptyList(),
    val favoriteApps: List<AppInfo> = emptyList(),

    // UI State for Dialogs/Drawer & Folders
    val openedFolderId: String? = null,
    val activeFolder: AppFolder? = null,
    val activeFolderTopYPx: Float = 0f,
    val isCreateFolderDialogVisible: Boolean = false,
    val targetPanelIdForFolder: String? = null,
    val isAddAppToFolderDialogVisible: Boolean = false,
    val isRenameFolderDialogVisible: Boolean = false,
    val searchQuery: String = "",
    /** The query `filteredApps` was computed for: it trails `searchQuery` by the debounce. */
    val appliedSearchQuery: String = "",
    val showSettingsDialog: Boolean = false,
    val showFavoritePickerDialog: Boolean = false,
    val isAllAppsDrawerOpen: Boolean = false,
    /** The shortcut that opened the apps list; kept while it closes so it leaves the same way. */
    val allAppsOpenSource: AllAppsOpenSource = AllAppsOpenSource.BOTTOM,
    val activeWidgetId: Int? = null,
    val activeWidgetTopYPx: Float = 0f,
    val showWidgetPopup: Boolean = false,
    val showWidgetResizeDialog: Boolean = false,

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
    /** The scrolling group just added from the Widget hub: closing its sheet empty removes it. */
    val newScrollGroupId: String? = null,
    val showAddContainerDialog: Boolean = false,
    val showCustomizeBottomSheet: Boolean = false,
    /** The Customize is sliding out, or only its Undo is left: nothing of it covers the home any more. */
    val isCustomizeLeaving: Boolean = false,
    val showEditClockBottomSheet: Boolean = false,
    /** The grid item id of the clock the clock editor changes; null edits the clock fields above (the default). */
    val editingClockId: String? = null,
    /**
     * Size each clock has on the home, by `clockSizeKey` (grid item id, or the list header), measured and kept in
     * memory only: the editor preview draws the clock at that size.
     */
    val clockSizes: Map<String, DpSize> = emptyMap(),
    /** The look the edited clock had when the editor opened: closing with another look offers an undo. */
    val editingClockSnapshot: ClockConfig? = null,
    /** The user tapped "Got it" on the editor's onboarding notice; it never shows again. */
    val isClockSaveHintDismissed: Boolean = false,
    val showQuickButtonSettingsBottomSheet: Boolean = false,
    val showQuickButtonAppearanceBottomSheet: Boolean = false,
    val showShortcutSelectionBottomSheet: Boolean = false,
    val activeQuickButtonId: String? = null,
    val activeQuickButtonModel: QuickButtonModel? = null,
    val editingShortcutType: String? = null,
    val targetParentContainerId: String? = null,
    val gridErrorMessage: TextResource? = null,
    /**
     * The widget picker is open to start a new "Widgets" group: the widget picked becomes a
     * new group, in the scroll group of [targetParentContainerId] when set, and its editor opens.
     */
    val isAddingWidgetGroup: Boolean = false,

    // Side Panels
    val containers: Map<String, ContainerModel> = emptyMap(),
    val editingContainerId: String? = null,
    val isEditContainerDialogVisible: Boolean = false,
    val editContainerOpenCount: Int = 0,
    /** The group being edited was just added from "Add component": closing it empty removes it. */
    val editingContainerIsNew: Boolean = false,
    /** The tips of the first group were seen: no tips and no "Start here" any more. */
    val isContainerTipsSeen: Boolean = false,
    /** Size each group has on the home, by grid item id, in memory only: the editor preview draws it so. */
    val containerSizes: Map<String, DpSize> = emptyMap(),

    // Contextual Bottom Sheets
    val activeContainerAppBottomSheet: ContainerAppBottomSheetState? = null,
    val activeContainerFolderBottomSheet: ContainerFolderBottomSheetState? = null,
    val activeFolderAppBottomSheet: FolderAppBottomSheetState? = null,
    val activeWidgetStackBottomSheet: WidgetStackBottomSheetState? = null,
    val widgetStackDots: Map<String, Boolean> = emptyMap(),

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

fun MainUiState.getWidgetIdsForStack(stackId: String): List<Int> {
    return widgetStacks[stackId]
        ?: if (stackId == "top_widgets") topWidgetIds else emptyList()
}

val MainUiState.isOverlayActive: Boolean
    get() = isHomeOverlayActive || onboarding.blocksHome

/** Home layers other than the onboarding, which must never cover them. */
/** The first app sync has not delivered any app yet: app lists show their skeleton. */
val MainUiState.isAppsLoading: Boolean
    get() = isLoading && apps.isEmpty()

val MainUiState.isHomeOverlayActive: Boolean
    get() = isAllAppsDrawerOpen || hasOverlayBesidesDrawer

/**
 * The update prompts wait for the plain home: no drawer, sheet, dialog, folder, search or onboarding step in front.
 * The pending prompt is kept and shows once the person is back on the home.
 */
val MainUiState.canShowUpdatePrompt: Boolean
    get() = !isHomeOverlayActive && !showSettingsDialog && !onboarding.blocksHome

/**
 * The all-apps drawer is open with nothing above it (sheet, folder, search, dialog or onboarding), so the
 * alphabet scrubber is the only thing that needs the system back gesture off its edge.
 */
val MainUiState.isScrubberEdgeActive: Boolean
    get() = isAllAppsDrawerOpen && !hasOverlayBesidesDrawer && !onboarding.blocksHome

private val MainUiState.hasOverlayBesidesDrawer: Boolean
    get() {
        val isFolderActive = activeFolder != null ||
            isCreateFolderDialogVisible ||
            isAddAppToFolderDialogVisible ||
            isRenameFolderDialogVisible
        val isFolderOrSheetActive = showReleaseNotesBottomSheet ||
            (showCustomizeBottomSheet && !isCustomizeLeaving) ||
            showEditClockBottomSheet ||
            showQuickButtonSettingsBottomSheet ||
            showQuickButtonAppearanceBottomSheet ||
            showShortcutSelectionBottomSheet ||
            searchQuery.isNotEmpty() ||
            isFolderActive
        val isWidgetActive = showWidgetPicker ||
            showWidgetPopup ||
            showWidgetResizeDialog ||
            activeWidgetStackBottomSheet != null
        val isContainerActive = showAddContainerDialog ||
            editingGridItem != null ||
            isEditContainerDialogVisible ||
            activeContainerAppBottomSheet != null ||
            activeContainerFolderBottomSheet != null ||
            activeFolderAppBottomSheet != null
        return isGridEditMode ||
            showFavoritePickerDialog ||
            isWidgetActive ||
            isContainerActive ||
            isFolderOrSheetActive
    }
