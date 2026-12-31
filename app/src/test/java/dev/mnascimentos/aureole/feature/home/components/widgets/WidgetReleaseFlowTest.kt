package dev.mnascimentos.aureole.feature.home.components.widgets

import android.app.Application
import android.content.Context
import androidx.core.content.edit
import androidx.lifecycle.viewModelScope
import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.backup.BackupWidgetIds
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.data.model.OnboardingStage
import dev.mnascimentos.aureole.core.data.repository.AppRepository
import dev.mnascimentos.aureole.core.data.repository.ClockConfigRepository
import dev.mnascimentos.aureole.core.data.repository.ContainerRepository
import dev.mnascimentos.aureole.core.data.repository.FavoriteContainerRepository
import dev.mnascimentos.aureole.core.data.repository.FolderRepository
import dev.mnascimentos.aureole.core.data.repository.SettingsRepository
import dev.mnascimentos.aureole.core.data.repository.WidgetRepository
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.fakes.homeStateRepository
import dev.mnascimentos.aureole.fakes.loadedGridRepository
import dev.mnascimentos.aureole.feature.home.HomeViewModel
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingUiState
import dev.mnascimentos.aureole.feature.home.components.widgets.extensions.addWidgetId
import dev.mnascimentos.aureole.feature.home.components.widgets.extensions.removeWidgetWithUndo
import dev.mnascimentos.aureole.feature.home.components.widgets.extensions.startAddingWidgetGroup
import dev.mnascimentos.aureole.feature.home.components.widgets.extensions.widgetIdsSafeToRelease
import dev.mnascimentos.aureole.feature.home.components.widgets.model.widgetDotsKey
import dev.mnascimentos.aureole.feature.home.extensions.onUndo
import dev.mnascimentos.aureole.feature.home.extensions.showNotice
import dev.mnascimentos.aureole.feature.home.grid.GridEngineUtils
import dev.mnascimentos.aureole.feature.home.grid.extensions.cancelGridEditMode
import dev.mnascimentos.aureole.feature.home.grid.extensions.enterGridEditMode
import dev.mnascimentos.aureole.feature.home.grid.extensions.removeChildFromScrollView
import dev.mnascimentos.aureole.feature.home.grid.extensions.removeGridItemWithUndo
import dev.mnascimentos.aureole.feature.home.grid.extensions.saveGridEditMode
import dev.mnascimentos.aureole.feature.home.grid.model.GridLimits
import dev.mnascimentos.aureole.feature.home.model.HomeRepositories
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.job
import kotlinx.coroutines.runBlocking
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
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/**
 * A widget or a "Widgets" group taken off the home gives its host ids back once "Undo" is gone; undoing first brings
 * the same widgets back, a group still in the other orientation keeps them, and the grid edit only lets them go
 * when it is saved.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class WidgetReleaseFlowTest {

    private val context: Application = RuntimeEnvironment.getApplication()
    private val settingsRepository = SettingsRepository(context)
    private val widgetRepository = WidgetRepository(context)
    private val gridRepository = loadedGridRepository(context)
    private val viewModels = mutableListOf<HomeViewModel>()
    private val widgetPrefs get() = context.getSharedPreferences(WidgetRepository.PREFS_NAME, Context.MODE_PRIVATE)

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        settingsRepository.system.isLeftHandedMode = false
    }

    @After
    fun tearDown() {
        viewModels.forEach { runBlocking { it.viewModelScope.coroutineContext.job.cancelAndJoin() } }
        widgetPrefs.edit(commit = true) { clear() }
        gridRepository.saveGridItems(emptyList(), isLandscape = false)
        gridRepository.saveGridItems(emptyList(), isLandscape = true)
        Dispatchers.resetMain()
    }

    private fun createViewModel(backups: BackupWidgetIds = BackupWidgetIds.None): HomeViewModel = HomeViewModel(
        HomeRepositories(
            appRepository = AppRepository(context),
            widgetRepository = widgetRepository,
            settingsRepository = settingsRepository,
            folderRepository = FolderRepository(context),
            favoriteContainerRepository = FavoriteContainerRepository(context, settingsRepository),
            containerRepository = ContainerRepository(context),
            gridRepository = gridRepository,
            homeStateRepository = homeStateRepository(context, gridRepository, settingsRepository),
            clockConfigRepository = ClockConfigRepository(context, gridRepository, settingsRepository),
            backupWidgetIds = backups
        ),
        gridLoadDispatcher = UnconfinedTestDispatcher()
    ).also { viewModels += it }

    /** A home with [portrait] and [landscape] laid out and the group [GROUP] holding [WIDGETS], dots off. */
    private fun home(
        portrait: List<LauncherItemState> = listOf(group(GROUP)),
        landscape: List<LauncherItemState> = emptyList(),
        stacks: Map<String, List<Int>> = mapOf(GROUP to WIDGETS)
    ): HomeViewModel {
        stacks.forEach { (id, ids) -> widgetRepository.saveWidgetIdsForStack(id, ids) }
        widgetRepository.turnDotsOff(stacks.keys)
        return createViewModel().apply {
            updateAreas {
                it.copy(
                    main = it.main.copy(
                        isLandscape = false,
                        gridItems = portrait,
                        portraitGridItems = portrait,
                        landscapeGridItems = landscape,
                        gridLimits = GridLimits(GridEngineUtils.PORTRAIT_MAX_COLS, GridEngineUtils.PORTRAIT_MAX_ROWS),
                        onboarding = OnboardingUiState(stage = OnboardingStage.COMPLETED)
                    ),
                    widgets = it.widgets.copy(widgetStacks = stacks, widgetIdsToRelease = emptyList())
                )
            }
        }
    }

    private fun group(id: String) = LauncherItemState(id = id, type = LauncherItemType.WIDGET_LIST, colSpan = 4)

    private fun HomeViewModel.letUndoGo() = showNotice(TextResource.fromResId(R.string.home_grid_no_space_error))

    private val HomeViewModel.queued get() = widgetsState.value.widgetIdsToRelease

    private fun hasSavedStack(id: String) = widgetPrefs.contains("${WidgetRepository.KEY_WIDGET_IDS_PREFIX}_$id")

    private fun savedDotsOn(id: String) = widgetRepository.getWidgetDotsState(widgetDotsKey(id, isLandscape = false))

    @Test
    fun `undoing a widget removal brings it back and lets nothing go`() {
        val vm = home()

        vm.removeWidgetWithUndo(FIRST, targetStackId = GROUP)
        vm.onUndo()
        vm.letUndoGo()

        assertEquals(WIDGETS, vm.widgetsState.value.widgetStacks[GROUP])
        assertTrue(vm.queued.isEmpty())
    }

    @Test
    fun `a removed widget is let go once its undo is gone`() {
        val vm = home()

        vm.removeWidgetWithUndo(FIRST, targetStackId = GROUP)
        assertTrue(vm.queued.isEmpty())
        vm.letUndoGo()

        assertEquals(listOf(FIRST), vm.queued)
        assertEquals(listOf(SECOND), widgetRepository.getWidgetIdsForStack(GROUP))
    }

    @Test
    fun `undoing a group removal brings its widgets and dots back`() {
        val vm = home()

        vm.removeGridItemWithUndo(GROUP)
        assertNull(vm.widgetsState.value.widgetStacks[GROUP])
        assertFalse(hasSavedStack(GROUP))
        assertTrue(savedDotsOn(GROUP))
        vm.onUndo()
        vm.letUndoGo()

        assertEquals(WIDGETS, vm.widgetsState.value.widgetStacks[GROUP])
        assertEquals(WIDGETS, widgetRepository.getWidgetIdsForStack(GROUP))
        assertFalse(savedDotsOn(GROUP))
        assertEquals(listOf(GROUP), vm.uiState.value.gridItems.map { it.id })
        assertTrue(vm.queued.isEmpty())
    }

    @Test
    fun `a removed group lets its widgets go once its undo is gone`() {
        val vm = home()

        vm.removeGridItemWithUndo(GROUP)
        assertTrue(vm.queued.isEmpty())
        vm.letUndoGo()

        assertEquals(WIDGETS, vm.queued)
        assertFalse(hasSavedStack(GROUP))
    }

    @Test
    fun `a group still in the other orientation keeps its widgets`() {
        val vm = home(landscape = listOf(group(GROUP)))

        vm.removeGridItemWithUndo(GROUP)
        vm.letUndoGo()

        assertEquals(WIDGETS, vm.widgetsState.value.widgetStacks[GROUP])
        assertTrue(hasSavedStack(GROUP))
        assertTrue(vm.queued.isEmpty())
    }

    @Test
    fun `a group taken out of a scroll group lets its widgets go`() {
        val scroll = LauncherItemState(
            id = "scroll",
            type = LauncherItemType.SCROLL_VIEW,
            children = listOf(group(GROUP))
        )
        val vm = home(portrait = listOf(scroll))

        vm.removeChildFromScrollView("scroll", GROUP)

        assertEquals(WIDGETS, vm.queued)
        assertFalse(hasSavedStack(GROUP))
    }

    @Test
    fun `cancelling the grid edit brings the group back with the same widgets`() {
        val vm = home()

        vm.enterGridEditMode()
        vm.removeGridItemWithUndo(GROUP)
        vm.letUndoGo()
        vm.cancelGridEditMode()

        assertEquals(listOf(GROUP), vm.uiState.value.gridItems.map { it.id })
        assertEquals(WIDGETS, vm.widgetsState.value.widgetStacks[GROUP])
        assertTrue(hasSavedStack(GROUP))
        assertTrue(vm.queued.isEmpty())
    }

    @Test
    fun `saving the grid edit lets go of the groups it took from both orientations`() {
        val vm = home(
            portrait = listOf(group(GROUP), group(OTHER)),
            landscape = listOf(group(OTHER)),
            stacks = mapOf(GROUP to WIDGETS, OTHER to listOf(THIRD))
        )

        vm.enterGridEditMode()
        vm.removeGridItemWithUndo(GROUP)
        vm.removeGridItemWithUndo(OTHER)
        assertTrue(vm.queued.isEmpty())
        vm.saveGridEditMode()

        assertEquals(WIDGETS, vm.queued)
        assertFalse(hasSavedStack(GROUP))
        assertTrue(hasSavedStack(OTHER))
    }

    @Test
    fun `a new group with no room lets its widget go`() {
        val full = LauncherItemState(
            id = "full",
            type = LauncherItemType.CLOCK,
            colSpan = GridEngineUtils.PORTRAIT_MAX_COLS,
            rowSpan = GridEngineUtils.PORTRAIT_MAX_ROWS
        )
        val vm = home(portrait = listOf(full), stacks = emptyMap())

        vm.startAddingWidgetGroup()
        vm.addWidgetId(THIRD)

        assertEquals(listOf("full"), vm.uiState.value.gridItems.map { it.id })
        assertEquals(listOf(THIRD), vm.queued)
    }

    @Test
    fun `an id a copy holds is not deleted, and every id is kept when a copy cannot be read`() = runTest {
        val cited = createViewModel(backups = backups { setOf(FIRST) })
        val unreadable = createViewModel(backups = backups { null })
        val failing = createViewModel(backups = backups { error("broken") })

        assertEquals(listOf(SECOND), cited.widgetIdsSafeToRelease(WIDGETS))
        assertEquals(emptyList<Int>(), unreadable.widgetIdsSafeToRelease(WIDGETS))
        assertEquals(emptyList<Int>(), failing.widgetIdsSafeToRelease(WIDGETS))
    }

    private fun backups(read: () -> Set<Int>?) = object : BackupWidgetIds {
        override suspend fun widgetIdsInCopies(): Set<Int>? = read()
    }

    private companion object {
        const val GROUP = "g"
        const val OTHER = "o"
        const val FIRST = 81
        const val SECOND = 82
        const val THIRD = 83
        val WIDGETS = listOf(FIRST, SECOND)
    }
}
