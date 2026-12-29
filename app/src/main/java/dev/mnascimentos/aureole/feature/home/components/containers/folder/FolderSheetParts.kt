package dev.mnascimentos.aureole.feature.home.components.containers.folder

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.actions.AureolePrimaryActionButton
import dev.mnascimentos.aureole.composable.controls.AureoleSheetTabBar
import dev.mnascimentos.aureole.composable.dialogs.FolderFormContent
import dev.mnascimentos.aureole.composable.dialogs.FolderNameRow
import dev.mnascimentos.aureole.composable.dialogs.model.FolderFormContentActions
import dev.mnascimentos.aureole.composable.dialogs.model.FolderFormDraft
import dev.mnascimentos.aureole.composable.dialogs.model.FolderFormMode
import dev.mnascimentos.aureole.composable.dialogs.model.resolveFolderName
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleDS
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderAppPickerFooterActions
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderAppPickerFooterParams
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderSheetPicker
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderSheetTab
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderWidgetRowParams
import kotlinx.coroutines.delay

private const val SEARCH_DEBOUNCE_MS = 300L

/** The apps of the folder sheet over [selected] (the choice, in order), with the search debounced as it is typed. */
@Composable
internal fun rememberFolderSheetPicker(
    allApps: List<AppInfo>,
    selected: SnapshotStateList<String>,
    initialQuery: String = ""
): FolderSheetPicker {
    val picker = remember(allApps, selected) { FolderSheetPicker(allApps, selected, initialQuery) }
    LaunchedEffect(picker, picker.query) {
        delay(SEARCH_DEBOUNCE_MS)
        picker.debouncedQuery = picker.query
    }
    return picker
}

/**
 * The top of the folder sheet: the folder's tile and name in one 48 dp line, then the "Apps | Look" tabs (the same
 * segmented bar as the other sheets with tabs).
 */
@Composable
internal fun FolderSheetHead(
    draft: FolderFormDraft,
    onNameChange: (String) -> Unit,
    tab: FolderSheetTab,
    onTabChange: (FolderSheetTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val label = resolveFolderName(draft.name, stringResource(R.string.home_folder_name_placeholder))
    Column(modifier = modifier.fillMaxWidth()) {
        FolderNameRow(draft = draft, label = label, onNameChange = onNameChange)
        Spacer(modifier = Modifier.height(AureoleDS.dimens.medium))
        AureoleSheetTabBar(
            labels = FolderSheetTab.entries.map { stringResource(it.labelRes) },
            selectedIndex = FolderSheetTab.entries.indexOf(tab),
            description = stringResource(R.string.home_folder_tab_bar_description),
            onSelect = { onTabChange(FolderSheetTab.entries[it]) }
        )
        Spacer(modifier = Modifier.height(AureoleDS.dimens.medium))
    }
}

/**
 * The Apps tab: the "Add widget" row ([widgetRow]; null for a folder outside a group) above the grid of every app
 * with drag-to-mark and the A-Z strip, or, while searching, the results.
 */
@Composable
internal fun ColumnScope.FolderSheetAppsTab(
    picker: FolderSheetPicker,
    widgetRow: FolderWidgetRowParams?,
    isLeftHanded: Boolean
) {
    if (picker.isSearching) {
        FolderAppPickerSearchList(
            query = picker.query.trim(),
            results = picker.searchResults,
            selectedPackages = picker.selected,
            onToggleSelect = picker::toggle,
            modifier = Modifier.weight(1f)
        )
    } else {
        widgetRow?.let { row ->
            FolderAppPickerWidgetRow(params = row, modifier = Modifier.padding(bottom = AureoleDS.dimens.small))
        }
        FolderAppPickerBrowseGrid(
            params = picker.bodyParams(isLeftHanded),
            onToggleSelect = picker::toggle,
            modifier = Modifier.weight(1f)
        )
    }
}

/**
 * Below the Apps tab, next to the keyboard: the pill of the chosen apps (it opens the tray) and, unless
 * [showsSearch] is false (a folder being created), the search.
 */
@Composable
internal fun FolderSheetAppsFooter(
    picker: FolderSheetPicker,
    isTrayInitiallyOpen: Boolean = false,
    showsSearch: Boolean = true
) {
    FolderAppPickerFooter(
        params = FolderAppPickerFooterParams(
            trayApps = picker.trayApps,
            searchQuery = picker.query,
            isTrayInitiallyOpen = isTrayInitiallyOpen,
            showsSearch = showsSearch
        ),
        actions = FolderAppPickerFooterActions(
            onQueryChange = { picker.query = it },
            onSearch = picker::toggleBestMatch,
            onRemove = picker::toggle,
            onMove = picker::move
        )
    )
}

/**
 * Under the folder sheet: on the Apps tab ([picker] not null) the pill of the chosen apps and, when editing, the
 * search; for a new folder ([onCreate] not null) "Create", fixed at the foot on both tabs, and no search.
 */
@Composable
internal fun FolderSheetFoot(picker: FolderSheetPicker?, isTrayInitiallyOpen: Boolean, onCreate: (() -> Unit)?) {
    picker?.let {
        FolderSheetAppsFooter(picker = it, isTrayInitiallyOpen = isTrayInitiallyOpen, showsSearch = onCreate == null)
    }
    onCreate?.let { create ->
        AureolePrimaryActionButton(
            label = stringResource(R.string.core_common_create),
            onClick = create,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/** The Look tab: what the folder shows, how it looks closed, its color and, when editing, "Delete folder". */
@Composable
internal fun ColumnScope.FolderSheetLookTab(
    draft: FolderFormDraft,
    mode: FolderFormMode,
    onDraftChange: (FolderFormDraft) -> Unit,
    onModeChange: (FolderFormMode) -> Unit,
    onDelete: (() -> Unit)?
) {
    FolderFormContent(
        draft = draft,
        mode = mode,
        showDelete = onDelete != null,
        actions = FolderFormContentActions(
            onDraftChange = onDraftChange,
            onModeChange = onModeChange,
            onDelete = onDelete
        )
    )
}

@AureolePreview
@Composable
private fun FolderSheetHeadPreview() {
    AureoleLauncherTheme {
        Column {
            FolderSheetHead(
                draft = FolderFormDraft(name = "Tools"),
                onNameChange = {},
                tab = FolderSheetTab.APPS,
                onTabChange = {}
            )
        }
    }
}
