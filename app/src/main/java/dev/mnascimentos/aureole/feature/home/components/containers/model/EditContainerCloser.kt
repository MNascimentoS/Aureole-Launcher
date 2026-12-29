package dev.mnascimentos.aureole.feature.home.components.containers.model

import androidx.compose.ui.unit.DpSize

/**
 * Saves and closes the container editor exactly once, however many dismiss paths fire (drag, scrim tap, back
 * from the tabs, the overlay exit effect). The close step runs even when the save fails.
 *
 * @property save Persists the draft.
 * @property close Starts hiding the editor.
 */
class EditContainerCloser(
    private val save: () -> Unit,
    private val close: () -> Unit
) {
    var isClosing: Boolean = false
        private set

    fun closeOnce() {
        if (isClosing) return
        isClosing = true
        try {
            save()
        } finally {
            close()
        }
    }
}

/**
 * Opens the editor for [panelId]; the counter changes on every open so a stale editor is always recreated. [isNew]
 * for a group just added from "Add component".
 */
fun GroupsUiState.withEditContainerOpened(panelId: String, isNew: Boolean = false): GroupsUiState = copy(
    editingContainerId = panelId,
    isEditContainerDialogVisible = true,
    editContainerOpenCount = editContainerOpenCount + 1,
    editingContainerIsNew = isNew
)

/** Closes the editor; a late close for [panelId] must not close an editor reopened for another container. */
fun GroupsUiState.withEditContainerClosed(panelId: String?): GroupsUiState =
    if (panelId != null && editingContainerId != panelId) {
        this
    } else {
        copy(isEditContainerDialogVisible = false, editingContainerId = null, editingContainerIsNew = false)
    }

/** [this] state with the group [panelId] measured on the home at [size]. */
fun GroupsUiState.withContainerSize(panelId: String, size: DpSize): GroupsUiState =
    copy(containerSizes = containerSizes + (panelId to size))
