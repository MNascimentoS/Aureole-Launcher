package dev.mnascimentos.aureole.feature.home.components.containers.folder.model

import android.appwidget.AppWidgetHost
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.feature.home.model.MainUiState

object FolderPopupMetrics {
    val HazeBlurRadius = 20.dp
    val WidthMin = 180.dp
    val WidthMax = 210.dp
    val HeightMax = 400.dp
}

data class FolderSectionParams(
    val filteredSelected: List<AppInfo>,
    val searchQuery: String,
    val totalSelectedCount: Int
)

data class RemainingFolderAppGridParams(
    val apps: List<AppInfo>,
    val searchQuery: String,
    val isSelecting: Boolean,
    val isMarked: (String) -> Boolean,
    val onToggleSelect: (String) -> Unit
)

data class FolderAppPickerBodyParams(
    val folderName: String,
    val searchQuery: String,
    /** Every app, in grid order (alphabetical); the marked ones show a check. */
    val gridApps: List<AppInfo>,
    val selectedPackages: MutableList<String>,
    val isSearching: Boolean = false,
    val searchResults: List<AppInfo> = emptyList(),
    val trayApps: List<AppInfo> = emptyList(),
    val isLeftHandedMode: Boolean = false,
    /** Packages the folder had when the picker opened; closing saves only when the selection differs. */
    val initialPackages: List<String> = emptyList(),
    /** The "Add widget" row above the grid; null hides it (a folder outside a group). */
    val widgetRow: FolderWidgetRowParams? = null,
    /** The tray of the chosen apps starts open (it is closed when the picker opens). */
    val isTrayInitiallyOpen: Boolean = false
)

data class FolderAppPickerFooterParams(
    val trayApps: List<AppInfo>,
    val searchQuery: String,
    val isTrayInitiallyOpen: Boolean = false
)

data class OpenedFolderOverlayParams(
    val uiState: MainUiState,
    val folderToDisplay: AppFolder,
    val hazeState: HazeState,
    /** Host of the folder's live widgets, the same as the widget groups'; null shows boxes in their place. */
    val appWidgetHost: AppWidgetHost? = null
)

data class OpenedFolderPopupConfig(
    val folder: AppFolder,
    val allApps: List<AppInfo>,
    val actions: FolderPopupActions,
    val isGridFolderEnabled: Boolean = false,
    val hazeState: HazeState? = null,
    /** Host of the folder's live widgets, the same as the widget groups'; null shows boxes in their place. */
    val appWidgetHost: AppWidgetHost? = null
)

data class GridFolderPopupParams(
    val folder: AppFolder,
    val appsInFolder: List<AppInfo>,
    val actions: FolderPopupActions,
    val hazeState: HazeState?,
    val isHazeEnabled: Boolean,
    /** The widgets on top of the apps; null when the folder has none. */
    val widgets: OpenedFolderWidgetsParams? = null
)

data class FolderAppPickerFooterActions(
    val onQueryChange: (String) -> Unit,
    val onSearch: () -> Unit,
    val onRemove: (String) -> Unit,
    /** A tray swap: the app at `from` of the tray now sits at `to`. */
    val onMove: (from: Int, to: Int) -> Unit
)

/** What the picker does when it closes: [onSave] gets the chosen packages in order. */
data class FolderAppPickerCallbacks(
    val onDismiss: () -> Unit,
    val onSave: (List<String>) -> Unit
)
