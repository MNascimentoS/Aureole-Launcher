package dev.mnascimentos.aureole.feature.backup.model

import java.time.ZoneId

/**
 * What the "Backup & restore" sheet shows and can do, handed down from the screen that owns its view model and the
 * system file pickers. [zone] is the time zone the dates are shown in.
 */
data class BackupSheetParams(
    val state: BackupUiState = BackupUiState(isLoading = false),
    val actions: BackupActions = BackupActions(),
    val zone: ZoneId = ZoneId.systemDefault()
)

/** Most of the screen the sheet takes, at rest and expanded. */
const val BACKUP_SHEET_HEIGHT_FRACTION = 0.9f
