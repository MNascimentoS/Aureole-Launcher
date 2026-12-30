package dev.mnascimentos.aureole.feature.home.model

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.core.data.model.ContainerModel
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.data.model.QuickButtonAppearance
import dev.mnascimentos.aureole.core.data.model.QuickButtonShortcuts
import dev.mnascimentos.aureole.core.data.model.ScrollOrientation
import dev.mnascimentos.aureole.core.designsystem.palette.ThemeColorRef
import dev.mnascimentos.aureole.core.launch.LaunchRequest
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderViewIntent
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingActions
import dev.mnascimentos.aureole.feature.home.grid.model.GridGestureTracker

data class HomeScreenActions(
    val onWidgetRowHeightChanged: (Dp) -> Unit,
    val onAddWidgetClick: (String?) -> Unit = {},
    val onRemoveWidgetClick: (Int, String?) -> Unit = { _, _ -> },
    val onReorderWidgets: (List<Int>, String?) -> Unit = { _, _ -> },
    val onAppClick: (AppInfo) -> Unit,
    /** Opens an app, app shortcut, assistant or system shortcut through the one safe place, with its notice. */
    val onLaunch: (LaunchRequest) -> Unit = {},
    val onExpandNotificationShade: () -> Unit,
    val onFolderIntent: (FolderViewIntent) -> Unit,
    val onSetAddAppToFolderDialogVisible: (Boolean) -> Unit,
    val onSetRenameFolderDialogVisible: (Boolean) -> Unit,
    val onSearchQueryChanged: (String) -> Unit,
    val onSettingsClick: () -> Unit,
    val onAllAppsDrawerClose: () -> Unit,
    val onAllAppsDrawerOpen: () -> Unit,
    /** Opens the apps list from the alphabet edge, so it slides in from that side. */
    val onAllAppsDrawerOpenFromEdge: () -> Unit = onAllAppsDrawerOpen,
    val onToggleFavorite: (String) -> Unit = {},
    val onToggleFavoriteWithContainer: (String, String?) -> Unit = { _, _ -> },
    val onUpdateFavoritePackages: (String?, List<String>) -> Unit = { _, _ -> },
    val onAppInfoClick: (AppInfo) -> Unit = {},
    val onUninstallAppClick: (AppInfo) -> Unit = {},
    val onOpenFavoritePicker: (String?) -> Unit = {},
    /** Opens the favorites sheet of this apps list straight on "Choose favorites" (the onboarding task). */
    val onChooseFavorites: (String) -> Unit = {},
    val onDismissFavoritePicker: () -> Unit = {},
    val onAddAppsList: () -> Unit = {},
    /** Turns "Show all apps" on or off for the apps list with this id, in both orientations. */
    val onSetShowAllApps: (String, Boolean) -> Unit = { _, _ -> },
    /** Turns the "Favorites" and "All apps" labels on or off for the apps list with this id. */
    val onSetShowLabels: (String, Boolean) -> Unit = { _, _ -> },
    val onAddClock: () -> Unit = {},
    val onSelectPalette: (String) -> Unit = {},
    val onSelectFont: (String) -> Unit = {},
    /** Reads the settings again, after the Appearance opened by the Customize changed them. */
    val onReloadSettings: () -> Unit = {},
    /** The hold every component of the home shares; null outside the home. */
    val holdController: HomeHoldController? = null,
    /** The motion the Customize shares with the home; null outside the home. */
    val customizeMotion: HomeCustomizeMotion? = null,
    val onDismissWidgetPicker: () -> Unit = {},
    val onDismissReleaseNotes: () -> Unit = {},
    val onOpenWidgetPopup: (Int, Float) -> Unit = { _, _ -> },
    val onCloseWidgetPopup: () -> Unit = {},
    val onOpenWidgetResizeDialog: () -> Unit = {},
    val onCloseWidgetResizeDialog: () -> Unit = {},
    val onResizeWidgetHeight: (Dp) -> Unit = {},
    val onStartInAppUpdate: () -> Unit = {},
    val onCompleteInAppUpdate: () -> Unit = {},
    val onDismissUpdateDialog: () -> Unit = {},

    // Grid Actions
    val onEnterGridEditMode: () -> Unit = {},
    /** Opens the configuration screen of a widget again. */
    val onReconfigureWidget: (Int) -> Unit = {},
    val onCancelGridEditMode: () -> Unit = {},
    val onSaveGridEditMode: () -> Unit = {},
    val onUpdateGridOrientation: (Int, Int) -> Unit = { _, _ -> },
    val onMoveGridItem: (String, Int, Int) -> Unit = { _, _, _ -> },
    val onResizeGridItem: (String, Int, Int) -> Unit = { _, _, _ -> },
    val onResetGridItems: () -> Unit = {},
    val onOpenAddContainerDialog: () -> Unit = {},
    val onCloseAddContainerDialog: () -> Unit = {},
    val onAddGridItem: (LauncherItemType, Int?, ScrollOrientation?) -> Unit = { _, _, _ -> },
    /** Adds the item and opens its editor at once: the Widget hub's scrolling group and quick button. */
    val onAddGridItemAndEdit: (LauncherItemType, ScrollOrientation?) -> Unit = { _, _ -> },
    val onOpenEditGridItemDialog: (LauncherItemState) -> Unit = {},
    val onCloseEditGridItemDialog: () -> Unit = {},
    val onDeleteGridItem: (String) -> Unit = {},
    val onRemoveGridItem: (String) -> Unit = {},
    val onDismissGridError: () -> Unit = {},
    /** Opens the widget picker to start a new "Widgets" group with the widget picked. */
    val onAddWidgetGroup: () -> Unit = {},
    val onUpdateScrollViewOrientation: (String, ScrollOrientation) -> Unit = { _, _ -> },
    val onRemoveChildFromScrollView: (String, String) -> Unit = { _, _ -> },
    val onMoveChildInScrollView: (String, String, Boolean) -> Unit = { _, _, _ -> },
    val onResizeChildInScrollView: (String, String, Int, Int) -> Unit = { _, _, _, _ -> },
    val onOpenAddContainerForParent: (String) -> Unit = {},

    // Side Panel Actions
    val onOpenEditContainerDialog: (String) -> Unit = {},
    val onCloseEditContainerDialog: (String?) -> Unit = {},
    val onSaveContainerModel: (ContainerModel) -> Unit = {},
    val onDeleteContainerInstance: (String) -> Unit = {},
    /** The first group's tips were skipped or finished. */
    val onContainerTipsSeen: () -> Unit = {},
    /** Reports the size a group has on the home (grid item id), for the editor preview. */
    val onContainerMeasured: (String, DpSize) -> Unit = { _, _ -> },

    val onOpenCustomizeBottomSheet: () -> Unit = {},
    val onCloseCustomizeBottomSheet: () -> Unit = {},
    /** Whether the Customize is sliding out; [onCloseCustomizeBottomSheet] comes once it, and its Undo, are gone. */
    val onCustomizeLeaving: (Boolean) -> Unit = {},

    // Clock Customization Actions
    /** Opens the clock editor for the clock with this grid item id; null edits the default clock look. */
    val onOpenEditClockBottomSheet: (String?) -> Unit = {},
    val onCloseEditClockBottomSheet: () -> Unit = {},
    /** "Got it" on the clock editor's onboarding notice: hides it for good. */
    val onDismissClockSaveHint: () -> Unit = {},
    /** Reports the size a clock has on the home (grid item id; null for the list header), for the editor preview. */
    val onClockMeasured: (String?, DpSize) -> Unit = { _, _ -> },
    val onUpdateClockStyle: (String) -> Unit = {},
    val onUpdateClockCustomGreeting: (String) -> Unit = {},
    /** Picks what the message line shows: a `ClockMessage` key. */
    val onUpdateClockMessage: (String) -> Unit = {},
    val onUpdateClockAlignment: (String) -> Unit = {},
    val onUpdateClockFontFamily: (String) -> Unit = {},
    /** Turns the bold of the clock's time on or off. */
    val onUpdateClockFontBold: (Boolean) -> Unit = {},
    /** Picks the text size of the clock (a `ClockTextSize` key). */
    val onUpdateClockTextSize: (String) -> Unit = {},
    val onUpdateClockTimeFormat: (String) -> Unit = {},
    val onUpdateClockDateFormat: (String) -> Unit = {},
    val onUpdateClockTextColor: (ThemeColorRef?) -> Unit = {},
    val onUpdateClockBackgroundColor: (ThemeColorRef?) -> Unit = {},
    /** Picks what fills the card of the clock (a `ClockCardFill` key). */
    val onUpdateClockCardFill: (String) -> Unit = {},
    val onResetClockSettings: () -> Unit = {},

    // Quick Button Customization Actions
    val onOpenQuickButtonSettings: (String) -> Unit = {},
    val onCloseQuickButtonSettings: () -> Unit = {},
    val onOpenQuickButtonAppearance: () -> Unit = {},
    val onCloseQuickButtonAppearance: () -> Unit = {},
    val onOpenShortcutSelection: (String) -> Unit = {},
    val onCloseShortcutSelection: () -> Unit = {},
    val onUpdateQuickButtonAppearance: (QuickButtonAppearance) -> Unit = {},
    val onUpdateQuickButtonShortcuts: (QuickButtonShortcuts) -> Unit = {},
    val onUndo: () -> Unit = {},
    val onUndoExpired: (Long) -> Unit = {},

    val onOpenContainerAppBottomSheet: (AppInfo, String) -> Unit = { _, _ -> },
    val onCloseContainerAppBottomSheet: () -> Unit = {},
    val onOpenContainerFolderBottomSheet: (AppFolder, String) -> Unit = { _, _ -> },
    val onCloseContainerFolderBottomSheet: () -> Unit = {},
    val onOpenFolderAppBottomSheet: (AppInfo, AppFolder) -> Unit = { _, _ -> },
    val onCloseFolderAppBottomSheet: () -> Unit = {},
    val onOpenWidgetStackBottomSheet: (Int?, String) -> Unit = { _, _ -> },
    val onCloseWidgetStackBottomSheet: () -> Unit = {},
    val onToggleWidgetStackDots: (String) -> Unit = {},
    val onRemoveAppFromContainer: (String, String) -> Unit = { _, _ -> },
    val onRemoveAppFromFolder: (String, String) -> Unit = { _, _ -> },
    val onOpenEditFolderForFolder: (AppFolder) -> Unit = {},

    val onboarding: OnboardingActions = OnboardingActions(),

    /** Counts the grid cells being dragged or resized, for the layers above the grid that step aside meanwhile. */
    val gridGestureTracker: GridGestureTracker = GridGestureTracker(),
)
