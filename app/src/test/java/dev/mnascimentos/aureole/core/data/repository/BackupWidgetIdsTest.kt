package dev.mnascimentos.aureole.core.data.repository

import android.content.Context
import androidx.core.content.edit
import androidx.test.core.app.ApplicationProvider
import dev.mnascimentos.aureole.core.data.backup.HomeBackupStore
import dev.mnascimentos.aureole.core.data.backup.StoredBackupWidgetIds
import dev.mnascimentos.aureole.core.data.backup.model.HomeBackupOrigin
import dev.mnascimentos.aureole.core.data.repository.HomeBackupFixture.Companion.GONE_WIDGET
import dev.mnascimentos.aureole.core.data.repository.HomeBackupFixture.Companion.KEPT_WIDGET
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** The widget ids the copies kept on the phone hold: those are not let go while a restore can bring them back. */
@RunWith(RobolectricTestRunner::class)
class BackupWidgetIdsTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val home = HomeBackupFixture(context)
    private val repository get() = home.repository
    private val copies = StoredBackupWidgetIds(context, HomeBackupFixture.DB_NAME)
    private val latestDir get() = File(home.root, HomeBackupStore.LATEST_DIR)

    @After
    fun tearDown() {
        home.close()
    }

    private fun seedWidgets() {
        home.seedHome()
        home.widgetPrefs.edit(commit = true) {
            putString("${WidgetRepository.KEY_WIDGET_IDS_PREFIX}_g", "$GROUP_WIDGET")
        }
        home.db.execSQL("UPDATE folders SET widget_ids = '$FOLDER_WIDGET'")
    }

    @Test
    fun `without copies, no widget is held`() = runTest {
        assertEquals(emptySet<Int>(), copies.widgetIdsInCopies())
    }

    @Test
    fun `a restore left to retry is seen, and settling it clears it`() = runTest {
        val store = HomeBackupStore(context, HomeBackupFixture.DB_NAME)
        assertEquals(false, copies.isRestorePending())

        store.markRestorePending()
        assertEquals(true, copies.isRestorePending())

        store.clearRestorePending()
        assertEquals(false, copies.isRestorePending())

        File(home.root, HomeBackupStore.RESTORE_RUNNING_FILE).writeText("restoring")
        assertEquals(true, copies.isRestorePending())
    }

    @Test
    fun `a copy holds the widgets of its groups, of the old widget row and of its folders`() = runTest {
        seedWidgets()
        repository.backUpNow()

        assertEquals(setOf(KEPT_WIDGET, GONE_WIDGET, GROUP_WIDGET, FOLDER_WIDGET), copies.widgetIdsInCopies())
    }

    @Test
    fun `the copy before an update and an imported copy count too`() = runTest {
        seedWidgets()
        HomeBackupStore(context, HomeBackupFixture.DB_NAME, HomeBackupStore.BEFORE_UPDATE_DIR).capture(1, ORIGIN)
        home.messUpHome()
        home.widgetPrefs.edit(commit = true) { putString(WidgetRepository.KEY_TOP_WIDGET_IDS, "$IMPORTED_WIDGET") }
        HomeBackupStore(context, HomeBackupFixture.DB_NAME, HomeBackupStore.IMPORTED_DIR).capture(1, ORIGIN)

        assertEquals(
            setOf(KEPT_WIDGET, GONE_WIDGET, GROUP_WIDGET, FOLDER_WIDGET, IMPORTED_WIDGET),
            copies.widgetIdsInCopies()
        )
    }

    @Test
    fun `once the copy is replaced, its widgets are no longer held`() = runTest {
        seedWidgets()
        repository.backUpNow()
        home.messUpHome()

        repository.backUpNow()

        assertEquals(emptySet<Int>(), copies.widgetIdsInCopies())
    }

    @Test
    fun `a copy that cannot be read holds every widget back`() = runTest {
        seedWidgets()
        repository.backUpNow()
        File(latestDir, HomeBackupStore.PREFERENCES_FILE).writeText("not json")

        assertNull(copies.widgetIdsInCopies())
    }

    @Test
    fun `a copy without its database holds every widget back`() = runTest {
        seedWidgets()
        repository.backUpNow()
        File(latestDir, HomeBackupFixture.DB_NAME).delete()

        assertNull(copies.widgetIdsInCopies())
    }

    private companion object {
        const val GROUP_WIDGET = 31
        const val FOLDER_WIDGET = 41
        const val IMPORTED_WIDGET = 51
        val ORIGIN = HomeBackupOrigin.MANUAL
    }
}
