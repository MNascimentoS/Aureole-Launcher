package dev.mnascimentos.aureole.feature.home.model

import dev.mnascimentos.aureole.feature.home.components.clock.model.ClockUiState
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.blocksHome
import dev.mnascimentos.aureole.feature.home.components.widgets.model.WidgetsUiState

/**
 * Every area of the home at one moment: [main] (grid, quick button, onboarding and what has no area yet), the
 * [clock] and the [widgets]. The view model publishes each area on its own flow; this is what the helpers that read
 * more than one of them take.
 */
data class HomeAreas(
    val main: MainUiState = MainUiState(),
    val clock: ClockUiState = ClockUiState(),
    val widgets: WidgetsUiState = WidgetsUiState()
)

val HomeAreas.isOverlayActive: Boolean
    get() = isHomeOverlayActive || main.onboarding.blocksHome

/** Home layers other than the onboarding, which must never cover them. */
val HomeAreas.isHomeOverlayActive: Boolean
    get() = main.isAllAppsDrawerOpen || hasOverlayBesidesDrawer

/**
 * The update prompts wait for the plain home: no drawer, sheet, dialog, folder, search or onboarding step in front.
 * The pending prompt is kept and shows once the person is back on the home.
 */
val HomeAreas.canShowUpdatePrompt: Boolean
    get() = !isHomeOverlayActive && !main.showSettingsDialog && !main.onboarding.blocksHome

/**
 * The all-apps drawer is open with nothing above it (sheet, folder, search, dialog or onboarding), so the
 * alphabet scrubber is the only thing that needs the system back gesture off its edge.
 */
val HomeAreas.isScrubberEdgeActive: Boolean
    get() = main.isAllAppsDrawerOpen && !hasOverlayBesidesDrawer && !main.onboarding.blocksHome

private val HomeAreas.hasOverlayBesidesDrawer: Boolean
    get() = main.hasOverlayBesidesDrawer || clock.showEditClockBottomSheet || widgets.isWidgetOverlayActive

/** A widget picker, popup, resize dialog or stack sheet is in front of the home. */
private val WidgetsUiState.isWidgetOverlayActive: Boolean
    get() = showWidgetPicker ||
        showWidgetPopup ||
        showWidgetResizeDialog ||
        activeWidgetStackBottomSheet != null

private val MainUiState.hasOverlayBesidesDrawer: Boolean
    get() {
        val isFolderActive = activeFolder != null ||
            isCreateFolderDialogVisible ||
            isAddAppToFolderDialogVisible ||
            isRenameFolderDialogVisible
        val isFolderOrSheetActive = showReleaseNotesBottomSheet ||
            (showCustomizeBottomSheet && !isCustomizeLeaving) ||
            showQuickButtonSettingsBottomSheet ||
            showQuickButtonAppearanceBottomSheet ||
            showShortcutSelectionBottomSheet ||
            searchQuery.isNotEmpty() ||
            isFolderActive
        val isContainerActive = showAddContainerDialog ||
            editingGridItem != null ||
            isEditContainerDialogVisible ||
            activeContainerAppBottomSheet != null ||
            activeContainerFolderBottomSheet != null ||
            activeFolderAppBottomSheet != null
        return isGridEditMode ||
            showFavoritePickerDialog ||
            isContainerActive ||
            isFolderOrSheetActive
    }
