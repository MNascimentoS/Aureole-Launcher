package dev.mnascimentos.aureole.feature.home.model

import dev.mnascimentos.aureole.composable.undo.model.UndoSnackbarState
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.QuickButtonModel
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingUiState
import dev.mnascimentos.aureole.feature.home.grid.model.GridLimits

/**
 * The main state of the home: the apps, the grid, the quick button and the onboarding, with the undo offer and
 * the settings dialog. Every other area has a flow of its own (see [HomeAreas]).
 */
data class MainUiState(
    val apps: List<AppInfo> = emptyList(),
    val isLoading: Boolean = true,
    val undoSnackbar: UndoSnackbarState? = null,
    val showSettingsDialog: Boolean = false,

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
