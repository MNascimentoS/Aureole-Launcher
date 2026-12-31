package dev.mnascimentos.aureole.gestures

import android.content.Context
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.composable.menu.model.MENU_HOLD_MS
import dev.mnascimentos.aureole.core.data.backup.HomeBackupStore
import dev.mnascimentos.aureole.core.data.db.AppDatabase
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.repository.ContainerRepository
import dev.mnascimentos.aureole.core.data.repository.DrawerSettings
import dev.mnascimentos.aureole.core.data.repository.GridRepository
import dev.mnascimentos.aureole.core.data.repository.HomeBackupRepository
import dev.mnascimentos.aureole.feature.settings.SettingsActivity
import dev.mnascimentos.aureole.feature.settings.model.ENTRY_TAP_GUARD_MS
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import java.io.File

/**
 * Settings › Advanced › "Backup & restore": the copy "On this phone" holds the fixed home; the home was changed after
 * it (the group moved, the folder gone, a setting on). Holding "Restore" to the end puts the copy back; letting go
 * before the end changes nothing.
 *
 * Only on an emulator or phone: on the computer the settings ignore the tap that opens a section, and the database
 * stays open for the whole run in the folder of the first test, so neither the way in nor the copy are the real ones.
 */
@RunWith(AndroidJUnit4::class)
class RestoreBackupGestureTest {

    private val scenario = GestureScenarioRule(prepare = ::backUpThenChangeTheHome)
    private val compose = createAndroidComposeRule<SettingsActivity>()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(scenario).around(compose)

    @After
    fun eraseTheCopies() {
        backupsOf(scenario.context).deleteRecursively()
        AppDatabase.acknowledgeRestored()
    }

    @Test
    fun holdingRestoreToTheEndPutsTheHomeOfTheCopyBack() {
        val restore = openTheCopy()

        restore.performTouchInput { down(center) }
        compose.passOnTheScreenClock(MENU_HOLD_MS + HOLD_MARGIN_MS)
        // The restore leaves for the home: the screen closes under the finger, so there is no row to lift it from.
        compose.waitFor { compose.activity.isFinishing }

        assertEquals(GestureScenario.gridItems, GridRepository(scenario.context).getGridItems())
        assertEquals(listOf(GestureScenario.FOLDER_NAME), folderNames(scenario.context))
        assertFalse(DrawerSettings(scenario.context).isSwipeUpAllAppsEnabled)
    }

    @Test
    fun lettingGoOfRestoreBeforeTheEndChangesNothing() {
        val restore = openTheCopy()

        restore.performTouchInput { down(center) }
        compose.passOnTheScreenClock(MENU_HOLD_MS / 2)
        restore.performTouchInput { up() }
        compose.passOnTheScreenClock(MENU_HOLD_MS * 2)

        assertFalse(compose.activity.isFinishing)
        assertEquals(changedGrid(), GridRepository(scenario.context).getGridItems())
        assertEquals(emptyList<String>(), folderNames(scenario.context))
        assertEquals(true, DrawerSettings(scenario.context).isSwipeUpAllAppsEnabled)
    }

    /** Advanced › "Backup & restore" › the copy "On this phone": its "Restore" row, as a person gets to it. */
    private fun openTheCopy() = with(compose) {
        awaitText(activity.getString(R.string.settings_advanced_title)).performClick()
        tapAfterTheGuard(activity.getString(R.string.settings_advanced_backup_restore))
        tapAfterTheGuard(activity.getString(R.string.settings_backup_origin_manual))
        awaitText(activity.getString(R.string.settings_backup_restore))
    }

    /** A tap right after a page opens is taken for the finger that opened it, and dropped: wait past it first. */
    private fun tapAfterTheGuard(text: String) {
        val row = compose.awaitText(text)
        compose.passOnTheScreenClock(ENTRY_TAP_GUARD_MS * 2)
        row.performClick()
    }

    private companion object {
        const val ROWS_UP = 6

        /** Past the end of the hold, so a frame of rounding never decides the test. */
        const val HOLD_MARGIN_MS = 200L

        fun backupsOf(context: Context) = File(context.filesDir, HomeBackupStore.ROOT_DIR)

        fun changedGrid(): List<LauncherItemState> = GestureScenario.gridItems.map {
            if (it.id == GestureScenario.GROUP_ID) it.copy(row = it.row - ROWS_UP) else it
        }

        fun folderNames(context: Context): List<String> = runBlocking(Dispatchers.IO) {
            ContainerRepository(context).getContainer(GestureScenario.GROUP_ID)?.folders.orEmpty().map { it.name }
        }

        /** Copies the fixed home "On this phone", then moves the group, deletes the folder and turns a setting on. */
        fun backUpThenChangeTheHome(context: Context) {
            backupsOf(context).deleteRecursively()
            runBlocking(Dispatchers.IO) {
                assertNotNull(HomeBackupRepository(context, AppDatabase.getInstance(context)).backUpNow())
                ContainerRepository(context).deleteFolderFromPanel(GestureScenario.GROUP_ID, GestureScenario.FOLDER_ID)
            }
            GridRepository(context).saveGridItems(changedGrid())
            DrawerSettings(context).isSwipeUpAllAppsEnabled = true
        }
    }
}
