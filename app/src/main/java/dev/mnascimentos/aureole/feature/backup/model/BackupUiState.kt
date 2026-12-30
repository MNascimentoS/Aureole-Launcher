package dev.mnascimentos.aureole.feature.backup.model

import androidx.annotation.StringRes
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackup
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupContents
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupOrigin
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupSource

/** The "Backup & restore" sheet: the last copy on this phone, the copy open in the detail and what is running. */
data class BackupUiState(
    /** True until the copy on this phone has been looked up. */
    val isLoading: Boolean = true,
    val latest: HomeBackup? = null,
    /** The copy whose detail is open (one on this phone or a file just imported); null shows the list. */
    val detail: BackupDetail? = null,
    val status: BackupStatus = BackupStatus.IDLE,
    val notice: BackupNotice? = null,
    /** A restore just worked: the settings close and the home shows the "restored" notice. */
    val isRestored: Boolean = false
) {
    /** Something is running; every action waits for it. */
    val isBusy: Boolean get() = status != BackupStatus.IDLE

    /** While restoring nothing can be touched, not even closing the sheet. */
    val isLocked: Boolean get() = status == BackupStatus.RESTORING
}

/** A copy shown in the detail, with what it holds ([contents] is null until read, or when it could not be). */
data class BackupDetail(
    val backup: HomeBackup,
    val contents: HomeBackupContents? = null
)

/** What the sheet is doing. */
enum class BackupStatus { IDLE, BACKING_UP, RESTORING, EXPORTING, IMPORTING }

/** The line shown at the top of the sheet after an action. */
enum class BackupNotice(@StringRes val textRes: Int, val isError: Boolean) {
    NOT_AUREOLE_BACKUP(R.string.settings_backup_error_not_backup, isError = true),
    NEWER_VERSION(R.string.settings_backup_error_newer_version, isError = true),
    BACKUP_FAILED(R.string.settings_backup_error_backup_failed, isError = true),
    RESTORE_FAILED(R.string.settings_backup_error_restore_failed, isError = true),
    EXPORT_FAILED(R.string.settings_backup_error_export_failed, isError = true),
    EXPORTED(R.string.settings_backup_exported, isError = false)
}

/** What the sheet can ask for. The two pickers are the system ones, opened by the screen that hosts the sheet. */
data class BackupActions(
    val onOpened: () -> Unit = {},
    val onClosed: () -> Unit = {},
    val onBackUpNow: () -> Unit = {},
    val onPickImportFile: () -> Unit = {},
    val onOpenDetail: (HomeBackup) -> Unit = {},
    val onCloseDetail: () -> Unit = {},
    val onRestore: () -> Unit = {},
    val onPickExportFile: () -> Unit = {}
)

/** How the sheet tells where a copy came from. */
@StringRes
fun backupOriginLabel(backup: HomeBackup): Int = when {
    backup.source == HomeBackupSource.IMPORTED -> R.string.settings_backup_origin_file
    backup.origin == HomeBackupOrigin.BEFORE_UPDATE -> R.string.settings_backup_origin_before_update
    backup.origin == HomeBackupOrigin.BEFORE_RESTORE -> R.string.settings_backup_origin_before_restore
    else -> R.string.settings_backup_origin_manual
}
