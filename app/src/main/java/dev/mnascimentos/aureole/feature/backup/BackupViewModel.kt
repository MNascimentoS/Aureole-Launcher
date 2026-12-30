package dev.mnascimentos.aureole.feature.backup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.mnascimentos.aureole.core.data.backup.HomeBackups
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackup
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupImportResult
import dev.mnascimentos.aureole.feature.backup.model.BackupStatus
import dev.mnascimentos.aureole.feature.backup.model.BackupUiState
import dev.mnascimentos.aureole.feature.backup.model.backedUp
import dev.mnascimentos.aureole.feature.backup.model.detailClosed
import dev.mnascimentos.aureole.feature.backup.model.exported
import dev.mnascimentos.aureole.feature.backup.model.imported
import dev.mnascimentos.aureole.feature.backup.model.opened
import dev.mnascimentos.aureole.feature.backup.model.restored
import dev.mnascimentos.aureole.feature.backup.model.starting
import dev.mnascimentos.aureole.feature.backup.model.withContents
import dev.mnascimentos.aureole.feature.backup.model.withDetail
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** The "Backup & restore" sheet: wiring between its actions and [backups]; the state rules live in `model/`. */
class BackupViewModel(private val backups: HomeBackups) : ViewModel() {

    private val _uiState = MutableStateFlow(BackupUiState())
    val uiState: StateFlow<BackupUiState> = _uiState.asStateFlow()

    /** The sheet opened: look up the copy on this phone. */
    fun onOpened() {
        if (_uiState.value.isBusy) return
        viewModelScope.launch {
            val latest = backups.latestBackup()
            _uiState.update { it.opened(latest) }
        }
    }

    /** The sheet closed, or the settings left for the home after a restore: the next opening starts on the list. */
    fun onClosed() {
        _uiState.update { if (it.isLocked) it else it.copy(detail = null, notice = null, isRestored = false) }
    }

    fun onBackUpNow() = run(BackupStatus.BACKING_UP) {
        val backup = backups.backUpNow()
        _uiState.update { it.backedUp(backup) }
    }

    /** A file was picked in the system picker ([uri]); null when the picker was closed. */
    fun onImportPicked(uri: String?) {
        if (uri == null) return
        run(BackupStatus.IMPORTING) {
            val result = backups.importFrom(uri)
            _uiState.update { it.imported(result) }
            (result as? HomeBackupImportResult.Ready)?.let { loadContents(it.backup) }
        }
    }

    fun onOpenDetail(backup: HomeBackup) {
        if (_uiState.value.isBusy) return
        _uiState.update { it.withDetail(backup) }
        viewModelScope.launch { loadContents(backup) }
    }

    fun onCloseDetail() = _uiState.update { it.detailClosed() }

    fun onRestore() {
        val backup = _uiState.value.detail?.backup ?: return
        run(BackupStatus.RESTORING) {
            val result = backups.restore(backup)
            _uiState.update { it.restored(result) }
        }
    }

    /** The file to export to was picked ([uri]); null when the picker was closed. */
    fun onExportPicked(uri: String?) {
        val backup = _uiState.value.detail?.backup ?: return
        if (uri == null) return
        run(BackupStatus.EXPORTING) {
            val isWritten = backups.exportTo(backup, uri)
            _uiState.update { it.exported(isWritten) }
        }
    }

    private suspend fun loadContents(backup: HomeBackup) {
        val contents = backups.contentsOf(backup)
        _uiState.update { it.withContents(backup, contents) }
    }

    private fun run(status: BackupStatus, work: suspend () -> Unit) {
        if (_uiState.value.isBusy) return
        _uiState.update { it.starting(status) }
        viewModelScope.launch {
            try {
                work()
            } finally {
                _uiState.update { if (it.status == status) it.copy(status = BackupStatus.IDLE) else it }
            }
        }
    }
}
