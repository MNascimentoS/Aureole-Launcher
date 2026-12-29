package dev.mnascimentos.aureole.core.data.backup

import dev.mnascimentos.aureole.core.data.backup.model.HomeBackup
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupContents
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupImportResult
import dev.mnascimentos.aureole.core.data.backup.model.HomeRestoreResult

/**
 * What the "Backup & restore" sheet does with the copies of the home. Files picked in the system picker come as
 * their URI strings.
 */
interface HomeBackups {
    /** The copy the sheet lists, or null when there is none. */
    suspend fun latestBackup(): HomeBackup?

    /** What [backup] holds; null when it could not be read. */
    suspend fun contentsOf(backup: HomeBackup): HomeBackupContents?

    /** Copies the home as it is now; null when the copy could not be written. */
    suspend fun backUpNow(): HomeBackup?

    /** Puts [backup] back as the whole home. */
    suspend fun restore(backup: HomeBackup): HomeRestoreResult

    /** Writes [backup] to the file at [uri]; false when it could not be written. */
    suspend fun exportTo(backup: HomeBackup, uri: String): Boolean

    /** Reads the backup file at [uri]. */
    suspend fun importFrom(uri: String): HomeBackupImportResult
}
