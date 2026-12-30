package dev.mnascimentos.aureole.feature.home.components.widgets.model

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.mnascimentos.aureole.feature.home.model.WidgetStackBottomSheetState

/** The widget area of the home: the widget stacks, the widget row, the picker, popup and resize, and the dots. */
data class WidgetsUiState(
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
    /** Host ids taken off the home while an "Undo" can still bring them back: nothing deletes them meanwhile. */
    val widgetIdsAwaitingUndo: List<Int> = emptyList(),
    /** Widgets picked for the folder still being created; they go into it when it is made, or are let go. */
    val newFolderWidgetIds: List<Int> = emptyList(),
    val activeWidgetId: Int? = null,
    val activeWidgetTopYPx: Float = 0f,
    val showWidgetPopup: Boolean = false,
    val showWidgetResizeDialog: Boolean = false,
    /**
     * The widget picker is open to start a new "Widgets" group: the widget picked becomes a
     * new group, in the scroll group of `MainUiState.targetParentContainerId` when set, and its editor opens.
     */
    val isAddingWidgetGroup: Boolean = false,
    /** The scrolling group just added from the Widget hub: closing its sheet empty removes it. */
    val newScrollGroupId: String? = null,
    val activeWidgetStackBottomSheet: WidgetStackBottomSheetState? = null,
    val widgetStackDots: Map<String, Boolean> = emptyMap()
)

fun WidgetsUiState.getWidgetIdsForStack(stackId: String): List<Int> {
    return widgetStacks[stackId]
        ?: if (stackId == "top_widgets") topWidgetIds else emptyList()
}
