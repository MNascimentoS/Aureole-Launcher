package dev.mnascimentos.aureole.core.data.db

import android.content.Context
import androidx.core.content.edit
import androidx.test.core.app.ApplicationProvider
import dev.mnascimentos.aureole.core.data.backup.HomeBackupStore
import dev.mnascimentos.aureole.core.data.backup.HomeRestoreMarker
import dev.mnascimentos.aureole.core.data.backup.finishInterruptedRestore
import dev.mnascimentos.aureole.core.data.backup.model.DatabaseRecoveryState
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupOrigin
import dev.mnascimentos.aureole.core.data.repository.GridRepository
import dev.mnascimentos.aureole.core.data.repository.HomeBackupFixture.Companion.assertHomeKept
import dev.mnascimentos.aureole.core.data.repository.HomeBackupFixture.Companion.column
import dev.mnascimentos.aureole.core.data.repository.HomeBackupFixture.Companion.seedHome
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

@RunWith(RobolectricTestRunner::class)
class AppDatabaseRecoveryTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    @After
    fun tearDown() {
        File(context.filesDir, HomeBackupStore.ROOT_DIR).deleteRecursively()
    }

    @Test
    fun `when retrying without a copy, should fail and starting fresh should settle it`() {
        assertEquals(DatabaseRecoveryState.Failed, AppDatabase.retryRestore(context))
        assertEquals(DatabaseRecoveryState.Failed, AppDatabase.recovery.value)

        AppDatabase.startFresh(context)

        assertEquals(DatabaseRecoveryState.Unchanged, AppDatabase.recovery.value)
        assertFalse(HomeBackupStore(context, "aureole_app_database.db").isRestorePending)
    }

    @Test
    fun `starting fresh leaves no grid, group, folder or favorite, nor the grid of an older version`() {
        val db = AppDatabase.getInstance(context).openHelper.writableDatabase
        db.seedHome()
        db.execSQL("INSERT INTO home_layouts (orientation, items_json) VALUES ('PORTRAIT', '[]')")
        val grid = context.getSharedPreferences(GridRepository.PREFS_NAME, Context.MODE_PRIVATE)
        grid.edit(commit = true) { putString(GridRepository.KEY_LANDSCAPE_GRID_ITEMS, "[]") }

        AppDatabase.startFresh(context)

        listOf("home_layouts", "containers", "container_items", "folders", "folder_items", "favorite_containers")
            .forEach { assertEquals(it, listOf("0"), db.column("SELECT COUNT(*) FROM $it")) }
        assertEquals(emptyMap<String, Any>(), grid.all)
    }

    @Test
    fun `a restore cut short ends before the home opens and shows the notice`() {
        val db = AppDatabase.getInstance(context).openHelper.writableDatabase
        db.seedHome()
        // The database is one for every test, so its file may be in the folder of an earlier one.
        db.query("PRAGMA wal_checkpoint(TRUNCATE)").use { it.moveToFirst() }
        val expected = context.getDatabasePath(AppDatabase.DATABASE_NAME)
        val actual = File(requireNotNull(db.path))
        if (actual != expected) actual.copyTo(expected, overwrite = true)
        val copy = HomeBackupStore(context, AppDatabase.DATABASE_NAME, HomeBackupStore.IMPORTED_DIR)
        copy.capture(DATABASE_VERSION, HomeBackupOrigin.MANUAL)
        AppDatabase.startFresh(context)
        val safety = HomeBackupStore(context, AppDatabase.DATABASE_NAME, HomeBackupStore.LATEST_DIR)
            .stage(DATABASE_VERSION, HomeBackupOrigin.BEFORE_RESTORE)
        HomeRestoreMarker(context).begin(copy.directory, safety)

        finishInterruptedRestore(context)

        db.assertHomeKept()
        assertEquals(DatabaseRecoveryState.Restored, AppDatabase.recovery.value)
        assertFalse(HomeRestoreMarker(context).isPresent)
        AppDatabase.acknowledgeRestored()
        AppDatabase.startFresh(context)
    }
}
