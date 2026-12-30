package dev.mnascimentos.aureole.core.data.backup.model

import java.io.File
import java.time.Instant
import java.time.ZoneId

/** Where a copy of the home lives: a copy on this phone or a file just imported, waiting to be restored. */
enum class HomeBackupSource {
    ON_PHONE,
    IMPORTED
}

/** A copy of the home that can be restored or exported: what its manifest says and the folder holding it. */
data class HomeBackup(
    val manifest: HomeBackupManifest,
    val source: HomeBackupSource,
    internal val directory: File
) {
    val createdAt: Long get() = manifest.createdAt
    val origin: HomeBackupOrigin get() = manifest.origin
}

/** How reading a backup file went. */
sealed interface HomeBackupImportResult {
    /** The file is an Aureole backup this app can restore. */
    data class Ready(val backup: HomeBackup) : HomeBackupImportResult

    /** The file is not an Aureole backup (another file, a broken one or one that could not be read). */
    data object NotAureoleBackup : HomeBackupImportResult

    /** The file holds a database from a newer version of the app than this one. */
    data object NewerVersion : HomeBackupImportResult
}

/** How a restore went. */
enum class HomeRestoreResult {
    /** The whole home now is the one of the copy. */
    Restored,

    /** The copy could not be put back; the home is as it was before. */
    Failed
}

/** The name the system file picker suggests for an exported copy: `aureole-backup-YYYY-MM-DD.aureole`. */
fun exportFileName(createdAt: Long, zone: ZoneId = ZoneId.systemDefault()): String =
    "aureole-backup-${Instant.ofEpochMilli(createdAt).atZone(zone).toLocalDate()}.aureole"

/**
 * The MIME type the exported file is created with. The file is a zip, but with `application/zip` the system file
 * picker appends `.zip` to the name; a generic type keeps `aureole-backup-YYYY-MM-DD.aureole` as it is.
 */
const val HOME_BACKUP_MIME_TYPE = "application/octet-stream"
