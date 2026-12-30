package dev.mnascimentos.aureole.core.data.backup

import android.content.Context
import dev.mnascimentos.aureole.core.data.backup.model.DatabaseRecoveryState
import dev.mnascimentos.aureole.core.data.db.AppDatabase
import kotlinx.coroutines.flow.StateFlow

/** What the UI can see of and do about the home database after a launch that needed the backup copy. */
interface DatabaseRecovery {
    /** How the database came up: as it was, restored from the copy, or not even that. */
    val state: StateFlow<DatabaseRecoveryState>

    /** Tries the restore from the copy again. Does disk work: call off the main thread. */
    fun retry()

    /** Keeps the empty database and stops retrying; the copy stays on disk. Call off the main thread. */
    fun startFresh()

    /** Marks the "restored" notice as shown, so it is not shown again. */
    fun acknowledgeRestored()
}

/** [DatabaseRecovery] over the app database singleton. */
class AppDatabaseRecovery(private val context: Context) : DatabaseRecovery {
    override val state: StateFlow<DatabaseRecoveryState>
        get() {
            AppDatabase.getInstance(context)
            return AppDatabase.recovery
        }

    override fun retry() {
        AppDatabase.retryRestore(context)
    }

    override fun startFresh() {
        AppDatabase.startFresh(context)
    }

    override fun acknowledgeRestored() {
        AppDatabase.acknowledgeRestored()
    }
}
