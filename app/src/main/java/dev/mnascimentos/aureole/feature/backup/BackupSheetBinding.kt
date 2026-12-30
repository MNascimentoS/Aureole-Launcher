package dev.mnascimentos.aureole.feature.backup

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import dev.mnascimentos.aureole.core.data.backup.model.HOME_BACKUP_MIME_TYPE
import dev.mnascimentos.aureole.core.data.backup.model.exportFileName
import dev.mnascimentos.aureole.feature.backup.model.BackupActions
import dev.mnascimentos.aureole.feature.backup.model.BackupSheetParams
import timber.log.Timber

/**
 * The "Backup & restore" sheet bound to [viewModel] and to the system file pickers: "Export to file" opens the
 * `CreateDocument` picker on `aureole-backup-YYYY-MM-DD.aureole` and "Import from file" the `OpenDocument` one, on
 * any file, since a `.aureole` has no type of its own and the file is checked by its manifest. After a restore that
 * worked, [onRestored] leaves for the home, which shows the "restored" notice.
 */
@Composable
fun rememberBackupSheetParams(viewModel: BackupViewModel, onRestored: () -> Unit): BackupSheetParams {
    val state by viewModel.uiState.collectAsState()
    val exportPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument(HOME_BACKUP_MIME_TYPE)
    ) { uri -> viewModel.onExportPicked(uri?.toString()) }
    val importPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        viewModel.onImportPicked(uri?.toString())
    }
    val currentOnRestored by rememberUpdatedState(onRestored)
    LaunchedEffect(state.isRestored) {
        if (state.isRestored) {
            viewModel.onClosed()
            currentOnRestored()
        }
    }
    val actions = remember(viewModel, exportPicker, importPicker) {
        BackupActions(
            onOpened = viewModel::onOpened,
            onClosed = viewModel::onClosed,
            onBackUpNow = viewModel::onBackUpNow,
            onPickImportFile = { launchSafely { importPicker.launch(arrayOf(ANY_FILE)) } },
            onOpenDetail = viewModel::onOpenDetail,
            onCloseDetail = viewModel::onCloseDetail,
            onRestore = viewModel::onRestore,
            onPickExportFile = {
                val detail = viewModel.uiState.value.detail
                if (detail != null) launchSafely { exportPicker.launch(exportFileName(detail.backup.createdAt)) }
            }
        )
    }
    return BackupSheetParams(state = state, actions = actions)
}

/** A phone with no file picker cannot export or import; the tap does nothing instead of crashing. */
private fun launchSafely(launch: () -> Unit) {
    try {
        launch()
    } catch (error: ActivityNotFoundException) {
        Timber.w(error, "No file picker")
    }
}

private const val ANY_FILE = "*/*"
