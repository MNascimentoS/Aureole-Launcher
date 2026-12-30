package dev.mnascimentos.aureole.core.data.db

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import dev.mnascimentos.aureole.core.data.backup.HomeBackupStore
import dev.mnascimentos.aureole.core.data.backup.model.DatabaseRecoveryState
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
}
