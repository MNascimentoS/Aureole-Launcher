package dev.mnascimentos.aureole.feature.backup

import androidx.lifecycle.viewModelScope
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupImportResult
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupSource
import dev.mnascimentos.aureole.core.data.backup.model.HomeRestoreResult
import dev.mnascimentos.aureole.feature.backup.FakeHomeBackups.Companion.CONTENTS
import dev.mnascimentos.aureole.feature.backup.FakeHomeBackups.Companion.NEW_TIME
import dev.mnascimentos.aureole.feature.backup.FakeHomeBackups.Companion.OLD_TIME
import dev.mnascimentos.aureole.feature.backup.FakeHomeBackups.Companion.backupAt
import dev.mnascimentos.aureole.feature.backup.model.BackupNotice
import dev.mnascimentos.aureole.feature.backup.model.BackupStatus
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BackupViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val backups = FakeHomeBackups()
    private lateinit var viewModel: BackupViewModel
    private val state get() = viewModel.uiState.value

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        viewModel = BackupViewModel(backups)
    }

    @After
    fun tearDown() = runTest(dispatcher) {
        viewModel.viewModelScope.coroutineContext[kotlinx.coroutines.Job]?.cancelAndJoin()
        Dispatchers.resetMain()
    }

    @Test
    fun `when opened with no copy, should show the empty list`() {
        viewModel.onOpened()

        assertFalse(state.isLoading)
        assertNull(state.latest)
        assertNull(state.detail)
    }

    @Test
    fun `when opened, should list the last copy on this phone`() {
        backups.latest = backupAt(OLD_TIME)

        viewModel.onOpened()

        assertEquals(OLD_TIME, state.latest?.createdAt)
    }

    @Test
    fun `when backing up now, should list the new copy`() {
        backups.latest = backupAt(OLD_TIME)
        viewModel.onOpened()

        viewModel.onBackUpNow()

        assertEquals(NEW_TIME, state.latest?.createdAt)
        assertEquals(BackupStatus.IDLE, state.status)
        assertNull(state.notice)
    }

    @Test
    fun `when the copy cannot be written, should keep the old one and say so`() {
        backups.latest = backupAt(OLD_TIME)
        backups.backUpResult = null
        viewModel.onOpened()

        viewModel.onBackUpNow()

        assertEquals(OLD_TIME, state.latest?.createdAt)
        assertEquals(BackupNotice.BACKUP_FAILED, state.notice)
    }

    @Test
    fun `when a copy is tapped, should open its detail with what it holds`() {
        val backup = backupAt(OLD_TIME)

        viewModel.onOpenDetail(backup)

        assertEquals(backup, state.detail?.backup)
        assertEquals(CONTENTS, state.detail?.contents)
    }

    @Test
    fun `when back from the detail, should show the list again`() {
        viewModel.onOpenDetail(backupAt(OLD_TIME))

        viewModel.onCloseDetail()

        assertNull(state.detail)
    }

    @Test
    fun `when the restore works, should restore the copy open and leave for the home`() {
        val backup = backupAt(OLD_TIME)
        viewModel.onOpenDetail(backup)

        viewModel.onRestore()

        assertEquals(listOf(backup), backups.restored)
        assertTrue(state.isRestored)
        viewModel.onClosed()
        assertFalse(state.isRestored)
    }

    @Test
    fun `while restoring, should lock the sheet and ignore every other action`() {
        val gate = CompletableDeferred<Unit>()
        backups.restoreGate = gate
        viewModel.onOpenDetail(backupAt(OLD_TIME))

        viewModel.onRestore()
        viewModel.onBackUpNow()
        viewModel.onCloseDetail()
        viewModel.onClosed()

        assertEquals(BackupStatus.RESTORING, state.status)
        assertTrue(state.isLocked)
        assertEquals(0, backups.backUps)
        assertEquals(OLD_TIME, state.detail?.backup?.createdAt)
        gate.complete(Unit)
        assertTrue(state.isRestored)
    }

    @Test
    fun `when the restore fails, should keep the detail and say so`() {
        backups.restoreResult = HomeRestoreResult.Failed
        viewModel.onOpenDetail(backupAt(OLD_TIME))

        viewModel.onRestore()

        assertFalse(state.isRestored)
        assertEquals(BackupNotice.RESTORE_FAILED, state.notice)
        assertEquals(OLD_TIME, state.detail?.backup?.createdAt)
    }

    @Test
    fun `when restoring with no detail open, should do nothing`() {
        viewModel.onRestore()

        assertTrue(backups.restored.isEmpty())
    }

    @Test
    fun `when a file to export to is picked, should write the copy open to it`() {
        val backup = backupAt(OLD_TIME)
        viewModel.onOpenDetail(backup)

        viewModel.onExportPicked("content://file")

        assertEquals(listOf(backup to "content://file"), backups.exported)
        assertEquals(BackupNotice.EXPORTED, state.notice)
    }

    @Test
    fun `when the export cannot be written, should say so`() {
        backups.exportResult = false
        viewModel.onOpenDetail(backupAt(OLD_TIME))

        viewModel.onExportPicked("content://file")

        assertEquals(BackupNotice.EXPORT_FAILED, state.notice)
    }

    @Test
    fun `when a picker is closed without a file, should do nothing`() {
        viewModel.onOpenDetail(backupAt(OLD_TIME))

        viewModel.onExportPicked(null)
        viewModel.onImportPicked(null)

        assertTrue(backups.exported.isEmpty())
        assertTrue(backups.imported.isEmpty())
        assertEquals(BackupStatus.IDLE, state.status)
    }

    @Test
    fun `when a valid file is imported, should open it in the detail ready to restore`() {
        val file = backupAt(OLD_TIME, source = HomeBackupSource.IMPORTED)
        backups.importResult = HomeBackupImportResult.Ready(file)

        viewModel.onImportPicked("content://backup")

        assertEquals(file, state.detail?.backup)
        assertEquals(CONTENTS, state.detail?.contents)
    }

    @Test
    fun `when the file is not an Aureole backup, should say so on the list`() {
        backups.importResult = HomeBackupImportResult.NotAureoleBackup

        viewModel.onImportPicked("content://photo")

        assertNull(state.detail)
        assertEquals(BackupNotice.NOT_AUREOLE_BACKUP, state.notice)
    }

    @Test
    fun `when the file is from a newer version, should say so on the list`() {
        backups.importResult = HomeBackupImportResult.NewerVersion

        viewModel.onImportPicked("content://backup")

        assertNull(state.detail)
        assertEquals(BackupNotice.NEWER_VERSION, state.notice)
    }

    @Test
    fun `when closed and opened again, should start on the list with no notice`() {
        backups.importResult = HomeBackupImportResult.Ready(backupAt(OLD_TIME))
        viewModel.onImportPicked("content://backup")

        viewModel.onClosed()

        assertNull(state.detail)
        assertNull(state.notice)
    }
}
