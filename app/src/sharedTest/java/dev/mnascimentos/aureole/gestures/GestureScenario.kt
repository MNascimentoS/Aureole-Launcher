package dev.mnascimentos.aureole.gestures

import android.content.Context
import androidx.core.content.edit
import dev.mnascimentos.aureole.core.data.LocalDataWiper
import dev.mnascimentos.aureole.core.data.db.AppDatabase
import dev.mnascimentos.aureole.core.data.db.AppInfoEntity
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.data.model.OnboardingProgress
import dev.mnascimentos.aureole.core.data.model.OnboardingStage
import dev.mnascimentos.aureole.core.data.repository.ContainerRepository
import dev.mnascimentos.aureole.core.data.repository.GridRepository
import dev.mnascimentos.aureole.core.data.repository.SettingsRepository
import dev.mnascimentos.aureole.core.data.repository.isContainerTipsSeen
import dev.mnascimentos.aureole.feature.home.grid.GridDefaults
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking

/**
 * The fixed home every gesture test starts from, the same on the computer and on a phone: an apps list with four
 * made-up apps, each on its own letter of the alphabet, and, beside it, a group holding one app and one folder. No clock, so nothing depends on the time, and
 * the onboarding is already done, so no welcome covers the home.
 */
object GestureScenario {

    const val APP_ALPHA = "Alpha"
    const val APP_BRAVO = "Bravo"
    const val APP_CHARLIE = "Charlie"
    const val APP_DELTA = "Delta"
    const val FOLDER_NAME = "Gesture Folder"
    const val FOLDER_ID = "gesture_folder"
    const val GROUP_ID = GridDefaults.CONTAINER_ITEM_ID
    const val APPS_LIST_ID = GridDefaults.APPS_LIST_ITEM_ID

    private const val PACKAGE_PREFIX = "dev.mnascimentos.gesture."
    private const val ACTIVITY_NAME = "MainActivity"
    private const val FIXED_UPDATE_TIME = 1L

    /** Read as "already seen", so the release notes never open on top of the home. */
    private const val SEEN_EVERY_VERSION = Int.MAX_VALUE

    private const val APPS_COL_SPAN = 14
    private const val GROUP_COL = 16
    private const val GROUP_COL_SPAN = 4
    private const val ITEMS_ROW = 6
    private const val ITEMS_ROW_SPAN = 18

    /** The made-up apps: the only ones the home sees, whatever is installed. */
    val apps: List<AppInfoEntity> = listOf(APP_ALPHA, APP_BRAVO, APP_CHARLIE, APP_DELTA).map { label ->
        AppInfoEntity(
            packageName = packageOf(label),
            label = label,
            activityName = ACTIVITY_NAME,
            lastUpdated = FIXED_UPDATE_TIME
        )
    }

    /** The grid: the apps list on the left and the group on the right, both from the middle of the screen down. */
    val gridItems: List<LauncherItemState> = listOf(
        LauncherItemState(
            id = APPS_LIST_ID,
            type = LauncherItemType.APPS_LIST,
            col = 0,
            row = ITEMS_ROW,
            colSpan = APPS_COL_SPAN,
            rowSpan = ITEMS_ROW_SPAN,
            showAllApps = true
        ),
        LauncherItemState(
            id = GROUP_ID,
            type = LauncherItemType.SHORTCUTS_CONTAINER,
            col = GROUP_COL,
            row = ITEMS_ROW,
            colSpan = GROUP_COL_SPAN,
            rowSpan = ITEMS_ROW_SPAN
        )
    )

    fun packageOf(label: String): String = PACKAGE_PREFIX + label.lowercase()

    /** Erases everything the home keeps, then writes the fixed home. */
    fun seed(context: Context, prepare: (Context) -> Unit = {}) {
        clear(context)
        val settings = SettingsRepository(context)
        settings.onboarding.write(OnboardingProgress(stage = OnboardingStage.COMPLETED))
        settings.system.lastSeenVersionCode = SEEN_EVERY_VERSION
        settings.groups.isContainerTipsSeen = true
        GridRepository(context).saveGridItems(gridItems)
        runBlocking(Dispatchers.IO) {
            val groups = ContainerRepository(context)
            groups.addAppToPanel(GROUP_ID, packageOf(APP_ALPHA))
            groups.addFolderToPanel(
                GROUP_ID,
                AppFolder(
                    id = FOLDER_ID,
                    name = FOLDER_NAME,
                    appPackageNames = listOf(packageOf(APP_BRAVO), packageOf(APP_CHARLIE))
                )
            )
        }
        prepare(context)
    }

    /** Erases the database and every preference file of the launcher, so the next test starts clean. */
    fun clear(context: Context) {
        runBlocking(Dispatchers.IO) { AppDatabase.getInstance(context).clearAllTables() }
        LocalDataWiper(context, deleteHost = {}).prefsFileNames.forEach { name ->
            context.getSharedPreferences(name, Context.MODE_PRIVATE).edit(commit = true) { clear() }
        }
    }
}
