package dev.mnascimentos.aureole.feature.home.components.containers.folder

import android.content.ComponentName
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.core.graphics.drawable.toDrawable
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.dialogs.model.FolderFormMode
import dev.mnascimentos.aureole.composable.dialogs.model.folderFormTitleRes
import dev.mnascimentos.aureole.composable.dialogs.model.initialFolderDraft
import dev.mnascimentos.aureole.composable.dialogs.model.isChangedFrom
import dev.mnascimentos.aureole.composable.dialogs.model.toDetails
import dev.mnascimentos.aureole.composable.sheets.AureoleAutoSaveOverlay
import dev.mnascimentos.aureole.composable.sheets.model.AutoSaveOverlayParams
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.core.designsystem.model.rememberAureoleEditOverlayState
import dev.mnascimentos.aureole.core.designsystem.theme.AureoleLauncherTheme
import dev.mnascimentos.aureole.core.designsystem.utils.AureolePreview
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderSheetActions
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderSheetParams
import dev.mnascimentos.aureole.feature.home.components.containers.folder.model.FolderSheetTab

/**
 * The folder sheet: creating and editing a folder happen here, opened already expanded. On top, the folder's tile
 * and name in one 48 dp line and the "Apps | Look" tabs; Apps holds the "Add widget" row, the grid of every app
 * with the A-Z strip, and below the sheet the pill of the chosen apps and the search; Look holds what the folder
 * shows, how it looks closed, its color and, when editing, "Delete folder".
 *
 * Creating has a single "Create" button fixed at the foot, on both tabs; closing without it creates nothing.
 * Editing has no button: closing saves what changed (name, look and apps, in order).
 */
@Composable
fun FolderSheet(
    params: FolderSheetParams,
    actions: FolderSheetActions,
    modifier: Modifier = Modifier
) {
    val isEditing = params.folder != null
    val placeholder = stringResource(R.string.home_folder_name_placeholder)
    val initial = remember { initialFolderDraft(params.folder, params.newFolderOpensExpanded) }
    var draft by remember { mutableStateOf(initial) }
    var tab by remember { mutableStateOf(params.initialTab) }
    var mode by remember { mutableStateOf(params.initialMode) }
    val selected = remember { mutableStateListOf<String>().apply { addAll(initial.appPackageNames) } }
    val picker = rememberFolderSheetPicker(params.allApps, selected, params.initialSearch)
    val overlayState = rememberAureoleEditOverlayState(initialExpanded = true)
    val current = { draft.copy(appPackageNames = selected.toList()) }
    val save = {
        val result = current()
        actions.onSave(result.toDetails(placeholder), result.appPackageNames)
    }

    AureoleAutoSaveOverlay(
        params = AutoSaveOverlayParams(
            title = stringResource(folderFormTitleRes(mode, isEditing)),
            // Only a saved folder saves on closing; a new one is made by "Create".
            isChanged = { isEditing && current().isChangedFrom(initial, placeholder) },
            onCommit = save,
            onDismissRequest = actions.onDismiss,
            isLeftHanded = params.isLeftHanded,
            overlayState = overlayState
        ),
        modifier = modifier,
        bottomExtra = {
            FolderSheetFoot(
                picker = picker.takeIf { tab == FolderSheetTab.APPS },
                isTrayInitiallyOpen = params.isTrayInitiallyOpen,
                // "Create" saves, then the sheet leaves like any other way of closing.
                onCreate = if (isEditing) null else ({ save().also { overlayState.internalVisible = false } })
            )
        }
    ) {
        FolderSheetHead(
            draft = draft,
            onNameChange = { draft = draft.copy(name = it) },
            tab = tab,
            onTabChange = {
                tab = it
                mode = FolderFormMode.FORM
            }
        )
        when (tab) {
            FolderSheetTab.APPS -> FolderSheetAppsTab(
                picker = picker,
                widgetRow = params.widgetRow,
                isLeftHanded = params.isLeftHanded
            )
            FolderSheetTab.LOOK -> FolderSheetLookTab(
                draft = draft,
                mode = mode,
                onDraftChange = { draft = it },
                onModeChange = { mode = it },
                onDelete = actions.onDelete?.takeIf { isEditing }
            )
        }
    }
}

@AureolePreview
@Composable
private fun FolderSheetEditPreview() {
    val sampleFolder = AppFolder(id = "f1", name = "Tools", appPackageNames = listOf("com.example.camera"))
    val sampleApps = listOf(
        AppInfo(
            label = "Camera",
            packageName = "com.example.camera",
            componentName = ComponentName("com.example.camera", "MainActivity"),
            icon = 0xFF2E7D32.toInt().toDrawable()
        )
    )
    AureoleLauncherTheme {
        FolderSheet(
            params = FolderSheetParams(allApps = sampleApps, folder = sampleFolder),
            actions = FolderSheetActions(onDismiss = {}, onSave = { _, _ -> })
        )
    }
}

@AureolePreview
@Composable
private fun FolderSheetCreatePreview() {
    AureoleLauncherTheme {
        FolderSheet(
            params = FolderSheetParams(allApps = emptyList(), initialTab = FolderSheetTab.LOOK),
            actions = FolderSheetActions(onDismiss = {}, onSave = { _, _ -> })
        )
    }
}
