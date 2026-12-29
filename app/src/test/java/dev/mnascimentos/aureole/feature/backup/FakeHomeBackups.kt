package dev.mnascimentos.aureole.feature.backup

import dev.mnascimentos.aureole.core.data.backup.HomeBackups
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackup
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupContents
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupImportResult
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupManifest
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupOrigin
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupSource
import dev.mnascimentos.aureole.core.data.backup.model.HomeRestoreResult
import kotlinx.coroutines.CompletableDeferred
import java.io.File

/** Copies of the home kept in memory, answering as each test sets. */
internal class FakeHomeBackups : HomeBackups {
    var latest: HomeBackup? = null
    var contents: HomeBackupContents? = CONTENTS
    var backUpResult: HomeBackup? = backupAt(NEW_TIME)
    var restoreResult = HomeRestoreResult.Restored
    var exportResult = true
    var importResult: HomeBackupImportResult = HomeBackupImportResult.NotAureoleBackup

    /** When set, a restore waits for it, so a test can look at the state while it runs. */
    var restoreGate: CompletableDeferred<Unit>? = null

    val restored = mutableListOf<HomeBackup>()
    val exported = mutableListOf<Pair<HomeBackup, String>>()
    val imported = mutableListOf<String>()
    var backUps = 0

    override suspend fun latestBackup(): HomeBackup? = latest

    override suspend fun contentsOf(backup: HomeBackup): HomeBackupContents? = contents

    override suspend fun backUpNow(): HomeBackup? {
        backUps++
        return backUpResult
    }

    override suspend fun restore(backup: HomeBackup): HomeRestoreResult {
        restoreGate?.await()
        restored += backup
        return restoreResult
    }

    override suspend fun exportTo(backup: HomeBackup, uri: String): Boolean {
        exported += backup to uri
        return exportResult
    }

    override suspend fun importFrom(uri: String): HomeBackupImportResult {
        imported += uri
        return importResult
    }

    companion object {
        const val OLD_TIME = 1_000L
        const val NEW_TIME = 2_000L
        val CONTENTS = HomeBackupContents(groups = 2, folders = 3, favorites = 4, widgets = 1, hasWallpaper = true)

        fun backupAt(
            createdAt: Long,
            origin: HomeBackupOrigin = HomeBackupOrigin.MANUAL,
            source: HomeBackupSource = HomeBackupSource.ON_PHONE
        ) = HomeBackup(
            manifest = HomeBackupManifest(
                databaseVersion = 9,
                appVersionCode = 1,
                createdAt = createdAt,
                origin = origin,
                hasWallpaper = false
            ),
            source = source,
            directory = File("backup-$createdAt")
        )
    }
}
