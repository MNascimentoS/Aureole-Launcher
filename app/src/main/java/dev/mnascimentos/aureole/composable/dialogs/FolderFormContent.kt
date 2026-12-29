package dev.mnascimentos.aureole.composable.dialogs

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import dev.mnascimentos.aureole.composable.dialogs.model.FolderFormBodyActions
import dev.mnascimentos.aureole.composable.dialogs.model.FolderFormBodyState
import dev.mnascimentos.aureole.composable.dialogs.model.FolderFormContentActions
import dev.mnascimentos.aureole.composable.dialogs.model.FolderFormDraft
import dev.mnascimentos.aureole.composable.dialogs.model.FolderFormMode
import dev.mnascimentos.aureole.composable.dialogs.model.effectiveIcon
import dev.mnascimentos.aureole.core.data.model.FolderIconType
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview

/**
 * How the folder looks (the Look tab of the folder sheet): the form itself or, in [mode] ALL_ICONS, the grid of every
 * icon, whose back and pick return to the form.
 */
@Composable
internal fun ColumnScope.FolderFormContent(
    draft: FolderFormDraft,
    mode: FolderFormMode,
    showDelete: Boolean,
    actions: FolderFormContentActions
) {
    if (mode == FolderFormMode.ALL_ICONS) {
        // Inside the sheet, so it is registered after the overlay's own back handler and wins over it.
        BackHandler { actions.onModeChange(FolderFormMode.FORM) }
        FolderAllIconsBody(
            selectedKey = draft.effectiveIcon(),
            onSelect = {
                actions.onDraftChange(draft.copy(icon = it, iconType = FolderIconType.ICON))
                actions.onModeChange(FolderFormMode.FORM)
            },
            onBack = { actions.onModeChange(FolderFormMode.FORM) }
        )
    } else {
        FolderFormBody(
            state = FolderFormBodyState(draft = draft, showDelete = showDelete),
            actions = FolderFormBodyActions(
                onDraftChange = actions.onDraftChange,
                onOpenAllIcons = { actions.onModeChange(FolderFormMode.ALL_ICONS) },
                onDelete = actions.onDelete
            )
        )
    }
}

@AureolePreview
@Composable
private fun FolderFormContentPreview() {
    AureoleLauncherTheme {
        Column {
            FolderFormContent(
                draft = FolderFormDraft(name = "Tools", icon = "build"),
                mode = FolderFormMode.FORM,
                showDelete = true,
                actions = FolderFormContentActions(onDraftChange = {}, onModeChange = {}, onDelete = {})
            )
        }
    }
}
