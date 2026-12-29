package dev.mnascimentos.aureole.feature.home.components.containers.folder

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.OpenedFolderWidgetMetrics
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.opensWithWidgetScreenMargin

private val SIDE_PADDING_DP = 88.dp
private val GRID_FOLDER_HORIZONTAL_PADDING = 24.dp

internal object OpenedFolderOverlayUtils {

    /**
     * Side padding of the opened folder: the list keeps off the other half of the screen, the grid off the edges.
     * A grid folder with widgets ([hasWidgets]) keeps the same small margin on both sides so the widget gets the
     * width; a list folder with widgets keeps the list's own place.
     */
    fun Modifier.popupPadding(
        isGridFolderEnabled: Boolean,
        isLeftHandedMode: Boolean,
        hasWidgets: Boolean = false
    ): Modifier {
        return if (opensWithWidgetScreenMargin(isGridFolderEnabled, hasWidgets)) {
            this.padding(horizontal = OpenedFolderWidgetMetrics.ScreenMargin)
        } else if (isGridFolderEnabled) {
            this.padding(horizontal = GRID_FOLDER_HORIZONTAL_PADDING)
        } else {
            this.padding(
                start = if (isLeftHandedMode) SIDE_PADDING_DP else 0.dp,
                end = if (!isLeftHandedMode) SIDE_PADDING_DP else 0.dp
            )
        }
    }

    /**
     * Top the list folder asks for, before `folderPopupPlacement` fits it on screen: the folder's top in the window
     * less the status bar, or [fallbackPx] when the folder's position is unknown.
     */
    fun folderAnchorTopPx(topYPx: Float, statusInsetPx: Float, fallbackPx: Float): Float =
        if (topYPx > 0f) topYPx - statusInsetPx else fallbackPx

    /** A folder opens expanded (the big grid) or as a popup (the list) by its own choice, made in the folder sheet. */
    fun isGridFolderMode(folder: AppFolder): Boolean = folder.opensExpanded

    /**
     * The folder [folderId] as it opens: just as it is saved, so one that shows its icon opens as a list every
     * time, also inside a group that used to ask for the grid.
     */
    fun folderToOpen(folders: List<AppFolder>, folderId: String): AppFolder? = folders.find { it.id == folderId }
}
