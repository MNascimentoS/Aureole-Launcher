package dev.mnascimentos.aureole.core.data.backup.model

/** How the home database came up on this launch. */
enum class DatabaseRecoveryState {
    /** Opened as it was, or migrated without trouble. */
    Unchanged,

    /** The migration failed and the groups, folders and favorites came back from the copy taken before it. */
    Restored,

    /** Neither the migration nor the copy worked; the database is empty and the copy is still on disk. */
    Failed
}

/** The steps of a database recovery sent to the crash reports. */
enum class DatabaseRecoveryEvent(val key: String) {
    BACKUP_FAILED("db_backup_failed"),
    MIGRATION_FAILED("db_migration_failed"),
    RESTORE_SUCCEEDED("db_restore_succeeded"),
    RESTORE_FAILED("db_restore_failed")
}
