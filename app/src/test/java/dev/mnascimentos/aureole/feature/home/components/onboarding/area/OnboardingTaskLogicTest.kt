package dev.mnascimentos.aureole.feature.home.components.onboarding.area

import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.data.model.OnboardingStage
import dev.mnascimentos.aureole.core.data.model.OnboardingTask
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.fakes.HOME_PEEK_MILLIS
import dev.mnascimentos.aureole.fakes.OnboardingAreaFixture
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingUiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The item tasks of the checklist, the layout step and the skipped rows, on the plain JVM. */
@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingTaskLogicTest {

    private fun TestScope.fixture() = OnboardingAreaFixture(backgroundScope, StandardTestDispatcher(testScheduler))

    private val filler = LauncherItemState(id = "filler", type = LauncherItemType.APPS_LIST, colSpan = 20, rowSpan = 30)

    @Test
    fun `the clock task places a clock, saved at once with its own look, and remembers the task`() = runTest {
        val f = fixture()
        f.atChecklist()

        val id = f.area.tasks.startGridTask(OnboardingTask.ADD_CLOCK)

        assertNotNull(id)
        val clock = f.main.gridItems.single()
        assertEquals(id, clock.id)
        assertEquals(LauncherItemType.CLOCK, clock.safeType)
        assertFalse(f.main.isGridEditMode)
        assertEquals(listOf(clock), f.grid.lastSaved(isLandscape = false))
        assertEquals(listOf(id), f.newClocks)
        assertEquals(OnboardingTask.ADD_CLOCK, f.state.pendingTask)
        assertEquals(id, f.state.createdItemId)
        assertFalse(f.state.isChecklistExpanded)
    }

    @Test
    fun `a home that already has the item reuses it and creates nothing`() = runTest {
        val f = fixture()
        val clock = LauncherItemState(id = "c", type = LauncherItemType.CLOCK)
        f.withLayout(clock)
        f.atChecklist()

        assertEquals("c", f.area.tasks.startGridTask(OnboardingTask.ADD_CLOCK))

        assertNull(f.state.createdItemId)
        assertTrue(f.grid.saves.isEmpty())
        assertTrue(f.newClocks.isEmpty())
    }

    @Test
    fun `the group task saves its group with no background and the folders as a grid`() = runTest {
        val f = fixture()
        f.atChecklist()

        val id = f.area.tasks.startGridTask(OnboardingTask.FILL_CONTAINER)
        advanceTimeBy(SETTLE_MILLIS)
        runCurrent()

        val saved = f.containers.containers.getValue(checkNotNull(id))
        assertEquals("Painel Lateral", saved.title)
        assertFalse(saved.isBackgroundEnabled)
        assertTrue(saved.isGridFolderEnabled)
        assertEquals("Center", saved.position)
        assertEquals(1, f.links.containerLoads)
    }

    @Test
    fun `a full grid starts no task and keeps the list open`() = runTest {
        val f = fixture()
        f.withLayout(filler)
        f.atChecklist(OnboardingUiState(isChecklistExpanded = false))

        assertNull(f.area.tasks.startGridTask(OnboardingTask.ADD_CLOCK))

        assertNull(f.state.pendingTask)
        assertTrue(f.state.isChecklistExpanded)
        assertEquals(listOf(filler), f.main.gridItems)
    }

    @Test
    fun `a task with no home item starts nothing`() = runTest {
        val f = fixture()
        f.atChecklist()

        assertNull(f.area.tasks.startGridTask(OnboardingTask.EXPLORE_SETTINGS))
        assertNull(f.state.pendingTask)
    }

    @Test
    fun `the clock task is done when its screen closes, and the home peek ends after a moment`() = runTest {
        val f = fixture()
        f.atChecklist()
        val id = f.area.tasks.startGridTask(OnboardingTask.ADD_CLOCK)

        f.area.tasks.onOnboardingTaskScreenClosed(OnboardingTask.ADD_CLOCK)

        assertTrue(OnboardingTask.ADD_CLOCK in f.state.completedTasks)
        assertNull(f.state.pendingTask)
        assertEquals(id, f.state.peekItemId)
        advanceTimeBy(HOME_PEEK_MILLIS - 1)
        runCurrent()
        assertEquals(id, f.state.peekItemId)
        advanceTimeBy(SETTLE_MILLIS)
        runCurrent()
        assertNull(f.state.peekItemId)
    }

    @Test
    fun `a favorites task closed with no favorite stays pending and keeps a list that shows all apps`() = runTest {
        val f = fixture()
        f.atChecklist()
        val id = f.area.tasks.startGridTask(OnboardingTask.ADD_FAVORITE_APPS)
        val savesBefore = f.grid.saves.size

        f.area.tasks.onOnboardingTaskScreenClosed(OnboardingTask.ADD_FAVORITE_APPS)

        assertFalse(OnboardingTask.ADD_FAVORITE_APPS in f.state.completedTasks)
        assertNull(f.state.pendingTask)
        val list = f.main.gridItems.single { it.id == id }
        assertTrue(list.isShowingAllApps)
        assertEquals(savesBefore + 1, f.grid.saves.size)
    }

    @Test
    fun `the group task counts only when its editor saved items, and saves an open grid edit`() = runTest {
        val f = fixture()
        f.atChecklist()
        f.area.tasks.confirmContainerTaskOnSave(hasItems = true)
        assertFalse(f.state.isPendingTaskSaved)

        f.area.tasks.startGridTask(OnboardingTask.FILL_CONTAINER)
        f.gridArea.edit.enterGridEditMode()
        f.area.tasks.confirmContainerTaskOnSave(hasItems = true)

        // Leaving the edit mode closed the task's screen: it was judged at once, in the same action.
        assertFalse(f.main.isGridEditMode)
        assertTrue(OnboardingTask.FILL_CONTAINER in f.state.completedTasks)
    }

    @Test
    fun `the hold demo remembers its clock while the clock task waits for its editor`() = runTest {
        val f = fixture()
        f.atChecklist()
        val id = checkNotNull(f.area.tasks.startGridTask(OnboardingTask.ADD_CLOCK))

        f.area.tasks.startHoldDemo(id)
        assertEquals(id, f.state.holdDemoItemId)

        // The list coming back ends it.
        f.area.checklist.expandChecklist()
        assertNull(f.state.holdDemoItemId)
    }

    @Test
    fun `the home leaving and coming back follows the foreground`() = runTest {
        val f = fixture()
        f.atChecklist()

        f.area.tasks.onHomeHidden()
        assertFalse(f.state.isHomeInForeground)

        f.area.tasks.onReturnedToHome()
        advanceTimeBy(SETTLE_MILLIS)
        runCurrent()
        assertTrue(f.state.isHomeInForeground)
    }

    @Test
    fun `the layout step needs an item task done first, then opens the grid edit`() = runTest {
        val f = fixture()
        f.atChecklist(OnboardingUiState(isChecklistExpanded = false))

        f.area.items.startLayoutTask()
        assertEquals(TextResource.fromResId(R.string.home_onboarding_layout_needs_item), f.main.gridErrorMessage)
        assertTrue(f.state.isChecklistExpanded)
        assertFalse(f.main.isGridEditMode)

        f.withLayout(LauncherItemState(id = "c", type = LauncherItemType.CLOCK))
        f.atChecklist(OnboardingUiState(completedTasks = setOf(OnboardingTask.ADD_CLOCK)))
        f.area.items.startLayoutTask()
        assertTrue(f.main.isGridEditMode)
        assertEquals(OnboardingTask.ADJUST_LAYOUT, f.state.pendingTask)

        f.gridArea.edit.saveGridEditMode()
        assertTrue(OnboardingTask.ADJUST_LAYOUT in f.state.completedTasks)
    }

    @Test
    fun `saving the grid edit outside a task completes the layout step`() = runTest {
        val f = fixture()
        f.withLayout(LauncherItemState(id = "c", type = LauncherItemType.CLOCK))
        f.atChecklist(OnboardingUiState(completedTasks = setOf(OnboardingTask.ADD_CLOCK)))

        f.area.items.completeLayoutOnOwnSave()

        assertTrue(OnboardingTask.ADJUST_LAYOUT in f.state.completedTasks)
    }

    @Test
    fun `skip works on the checklist only`() = runTest {
        val f = fixture()
        f.at(OnboardingUiState(stage = OnboardingStage.GESTURES))
        f.area.items.skipTask(OnboardingTask.ADD_CLOCK)
        assertTrue(f.state.skippedTasks.isEmpty())

        f.atChecklist()
        f.area.items.skipTask(OnboardingTask.ADD_CLOCK)
        assertEquals(setOf(OnboardingTask.ADD_CLOCK), f.state.skippedTasks)

        f.area.checklist.onTaskClick(OnboardingTask.ADD_CLOCK)
        assertTrue(f.state.skippedTasks.isEmpty())
    }
}

/** Longer than any wait of the onboarding (the home peek, the return to the home). */
private const val SETTLE_MILLIS = 60_000L
