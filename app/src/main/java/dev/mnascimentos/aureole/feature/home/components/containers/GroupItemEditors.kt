package dev.mnascimentos.aureole.feature.home.components.containers

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.LocalHomeUiState
import dev.mnascimentos.aureole.composable.dialogs.model.FolderFormDraft
import dev.mnascimentos.aureole.composable.dialogs.model.toDetails
import dev.mnascimentos.aureole.composable.preview.AureolePreviewFrame
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.core.data.model.QuickButtonModel
import dev.mnascimentos.aureole.core.data.model.ShortcutType
import dev.mnascimentos.aureole.feature.home.components.containers.folder.FolderAppPickerPanel
import dev.mnascimentos.aureole.feature.home.components.containers.folder.FolderSheetHead
import dev.mnascimentos.aureole.feature.home.components.containers.folder.FolderSheetLookTab
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderSheetTab
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupSheetNav
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupSheetPage
import dev.mnascimentos.aureole.feature.home.components.quickbutton.QuickButtonAppearanceSheetContent
import dev.mnascimentos.aureole.feature.home.components.quickbutton.QuickButtonSheetPreview

internal fun EditContainerState.quickButton(id: String): QuickButtonModel? = quickButtons.find { it.id == id }

private fun QuickButtonModel.appInfoIn(allApps: List<AppInfo>): AppInfo? =
    if (shortcuts.click.type == ShortcutType.OPEN_APP) {
        allApps.find { it.packageName == shortcuts.click.target }
    } else {
        null
    }

/**
 * True while a quick button is edited in place, so the preview above the sheet is the button's and not the group's.
 * A folder has its name line inside the sheet, so the group stays above it.
 */
internal fun GroupSheetNav.showsItemPreview(state: EditContainerState): Boolean = when (val current = page) {
    is GroupSheetPage.QuickButtonEditor -> state.quickButton(current.quickButtonId) != null
    else -> false
}

/** The preview above the sheet while a quick button is edited in place, with its name pill. */
@Composable
internal fun GroupItemEditorPreview(nav: GroupSheetNav, state: EditContainerState, allApps: List<AppInfo>) {
    when (val page = nav.page) {
        is GroupSheetPage.QuickButtonEditor -> state.quickButton(page.quickButtonId)?.let { model ->
            AureolePreviewFrame {
                QuickButtonSheetPreview(
                    model = model,
                    appInfo = model.appInfoIn(allApps),
                    onNameChange = { name ->
                        state.updateQuickButton(model.id) { it.copy(appearance = model.appearance.copy(label = name)) }
                    }
                )
            }
        }
        else -> Unit
    }
}

/**
 * The folder sheet in place of the tabs, for a new folder or one of the group: the folder's name line, the
 * "Apps | Look" tabs, and on Apps the picker (grid, pill of the chosen apps and search), on Look the form. Every
 * change goes to [onDraftChange]; the group's folders have no widget row (they are saved when the group closes).
 */
@Composable
internal fun ColumnScope.GroupFolderPage(
    nav: GroupSheetNav,
    allApps: List<AppInfo>,
    onDraftChange: (FolderFormDraft) -> Unit
) {
    val draft = nav.folderDraft
    val selected = remember(nav.page) { mutableStateListOf<String>().apply { addAll(draft.appPackageNames) } }
    val latestDraft by rememberUpdatedState(nav.folderDraft)
    LaunchedEffect(selected) {
        snapshotFlow { selected.toList() }.collect { apps ->
            if (apps != latestDraft.appPackageNames) onDraftChange(latestDraft.copy(appPackageNames = apps))
        }
    }
    FolderSheetHead(
        draft = draft,
        onNameChange = { onDraftChange(draft.copy(name = it)) },
        tab = nav.folderTab,
        onTabChange = nav::selectFolderTab
    )
    when (nav.folderTab) {
        FolderSheetTab.APPS -> FolderAppPickerPanel(
            allApps = allApps,
            selectedPackages = selected,
            isLeftHandedMode = LocalHomeUiState.current.isLeftHandedMode
        )
        FolderSheetTab.LOOK -> FolderSheetLookTab(
            draft = draft,
            mode = nav.folderMode,
            onDraftChange = onDraftChange,
            onModeChange = { nav.folderMode = it },
            onDelete = null
        )
    }
}

/** The folder [folderId] of the group edited in place: every change goes to the group at once. */
@Composable
internal fun ColumnScope.GroupFolderEditorPage(
    nav: GroupSheetNav,
    state: EditContainerState,
    folderId: String,
    allApps: List<AppInfo>
) {
    val placeholder = stringResource(R.string.home_folder_name_placeholder)
    GroupFolderPage(nav = nav, allApps = allApps) { draft ->
        nav.editFolderDraft(draft)
        state.updateFolder(folderId, draft.toDetails(placeholder), draft.appPackageNames)
    }
}

/** The look of the quick button being edited, in place of the tabs. */
@Composable
internal fun ColumnScope.GroupQuickButtonEditorPage(state: EditContainerState, quickButtonId: String) {
    state.quickButton(quickButtonId)?.let { model ->
        QuickButtonAppearanceSheetContent(
            activeModel = model,
            onUpdateAppearance = { appearance ->
                state.updateQuickButton(
                    model.id
                ) { it.copy(appearance = appearance) }
            },
            modifier = Modifier.weight(1f, fill = false)
        )
    }
}
