package dev.mnascimentos.aureole.feature.backup.model

import dev.mnascimentos.aureole.core.data.backup.model.HomeBackup
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupContents
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupImportResult
import dev.mnascimentos.aureole.core.data.backup.model.HomeRestoreResult

/**
 * The copy on this phone was looked up as the sheet opened. A detail already open (the screen was recreated) stays;
 * closing the sheet is what brings it back to the list (`BackupViewModel.onClosed`).
 */
fun BackupUiState.opened(latest: HomeBackup?): BackupUiState = copy(isLoading = false, latest = latest)

/** [status] starts: the old notice goes away. */
fun BackupUiState.starting(status: BackupStatus): BackupUiState = copy(status = status, notice = null)

/** "Back up now" ended: the new copy is the one listed, or the old one stays with an error. */
fun BackupUiState.backedUp(backup: HomeBackup?): BackupUiState = if (backup == null) {
    copy(status = BackupStatus.IDLE, notice = BackupNotice.BACKUP_FAILED)
} else {
    copy(status = BackupStatus.IDLE, latest = backup)
}

/** A file was read: a valid one opens in the detail, ready to restore; any other shows its error on the list. */
fun BackupUiState.imported(result: HomeBackupImportResult): BackupUiState = when (result) {
    is HomeBackupImportResult.Ready -> copy(status = BackupStatus.IDLE, detail = BackupDetail(result.backup))
    HomeBackupImportResult.NotAureoleBackup ->
        copy(status = BackupStatus.IDLE, notice = BackupNotice.NOT_AUREOLE_BACKUP)
    HomeBackupImportResult.NewerVersion -> copy(status = BackupStatus.IDLE, notice = BackupNotice.NEWER_VERSION)
}

/** The detail of [backup] opens; its contents come later ([withContents]). */
fun BackupUiState.withDetail(backup: HomeBackup): BackupUiState = copy(detail = BackupDetail(backup), notice = null)

/** The contents of the copy open in the detail were read; a late answer for another copy changes nothing. */
fun BackupUiState.withContents(backup: HomeBackup, contents: HomeBackupContents?): BackupUiState {
    val open = detail ?: return this
    return if (open.backup == backup) copy(detail = open.copy(contents = contents)) else this
}

/** Back from the detail to the list. Not while restoring. */
fun BackupUiState.detailClosed(): BackupUiState = if (isLocked) this else copy(detail = null, notice = null)

/** The restore ended: on success the settings leave for the home; on failure the detail stays, with the error. */
fun BackupUiState.restored(result: HomeRestoreResult): BackupUiState = when (result) {
    HomeRestoreResult.Restored -> copy(status = BackupStatus.IDLE, isRestored = true)
    HomeRestoreResult.Failed -> copy(status = BackupStatus.IDLE, notice = BackupNotice.RESTORE_FAILED)
}

/** The export ended, written or not. */
fun BackupUiState.exported(isWritten: Boolean): BackupUiState = copy(
    status = BackupStatus.IDLE,
    notice = if (isWritten) BackupNotice.EXPORTED else BackupNotice.EXPORT_FAILED
)
