package dev.mnascimentos.aureole.feature.home.grid.area

import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.data.model.OnboardingStage
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.fakes.GridAreaFixture
import dev.mnascimentos.aureole.fakes.OnboardingAreaFixture
import dev.mnascimentos.aureole.feature.home.grid.GridEngineUtils
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The home opening while the saved layouts are still being read: it waits, saves nothing and then shows them. */
@OptIn(ExperimentalCoroutinesApi::class)
class HomeOpeningTest {

    private val loading = CompletableDeferred<Unit>()

    private fun TestScope.gridFixture() =
        GridAreaFixture(backgroundScope, StandardTestDispatcher(testScheduler), GridGate()).apply {
            grid.loading = loading
            grid.portrait = listOf(item("portrait"))
            grid.landscape = listOf(item("landscape"))
        }

    private fun TestScope.onboardingFixture() =
        OnboardingAreaFixture(backgroundScope, StandardTestDispatcher(testScheduler), GridGate()).apply {
            grid.loading = loading
        }

    private fun item(id: String) =
        LauncherItemState(id = id, type = LauncherItemType.CLOCK, colSpan = 2, rowSpan = 2)

    @Test
    fun `until the layouts are read, should show nothing and save nothing`() = runTest {
        val f = gridFixture()

        f.area.load.openHome()
        f.area.load.loadGridItems(isLandscape = true)
        f.area.load.loadGridItemsNow()
        f.area.load.updateGridItemsOrientation(GridEngineUtils.PORTRAIT_MAX_COLS, GridEngineUtils.PORTRAIT_MAX_ROWS)
        runCurrent()

        assertTrue(f.main.gridItems.isEmpty())
        assertTrue(f.grid.reads.isEmpty())
        assertTrue(f.grid.saves.isEmpty())
        assertEquals(0, f.opens)
    }

    @Test
    fun `once the layouts are read, should show them and run what was waiting`() = runTest {
        val f = gridFixture()
        f.area.load.openHome()
        f.area.load.loadGridItems(isLandscape = true)
        runCurrent()

        loading.complete(Unit)
        runCurrent()

        assertTrue(f.main.isLandscape)
        assertEquals(listOf("portrait"), f.main.portraitGridItems.map { it.id })
        assertEquals(listOf("landscape"), f.main.gridItems.map { it.id })
        assertEquals(1, f.opens)
    }

    @Test
    fun `an edit started before the layouts are read, should not hide them`() = runTest {
        val f = gridFixture()
        f.area.load.openHome()
        f.area.edit.enterGridEditMode()

        loading.complete(Unit)
        runCurrent()

        assertFalse(f.main.isGridEditMode)
        assertEquals(listOf("portrait"), f.main.gridItems.map { it.id })
    }

    @Test
    fun `when the layouts cannot be read, should offer to try again and open then`() = runTest {
        val f = gridFixture()
        loading.completeExceptionally(IllegalStateException("disk full"))
        f.area.load.openHome()
        runCurrent()

        assertFalse(f.gate.isOpen)
        assertEquals(TextResource.fromResId(R.string.home_save_retry), f.snackbar?.actionLabel)

        f.grid.loading = null
        f.feedback.onUndo()
        runCurrent()

        assertEquals(listOf("portrait"), f.main.gridItems.map { it.id })
        assertEquals(1, f.opens)
    }

    @Test
    fun `when the layouts could not be read, coming back to the home should try again`() = runTest {
        val f = gridFixture()
        loading.completeExceptionally(IllegalStateException("disk full"))
        f.area.load.openHome()
        runCurrent()

        f.grid.loading = null
        f.area.load.loadGridItems()
        runCurrent()

        assertEquals(listOf("portrait"), f.main.gridItems.map { it.id })
    }

    @Test
    fun `the onboarding should not start before the layouts are read`() = runTest {
        val f = onboardingFixture()

        f.gridArea.load.openHome()
        f.area.progress.syncOnboarding()
        runCurrent()

        assertEquals(OnboardingStage.COMPLETED, f.state.stage)
        assertTrue(f.storage.written.isEmpty())
        assertTrue(f.grid.saves.isEmpty())

        loading.complete(Unit)
        runCurrent()

        assertEquals(OnboardingStage.WELCOME, f.state.stage)
        assertEquals(emptyList<LauncherItemState>(), f.grid.lastSaved(isLandscape = false))
    }

    @Test
    fun `a home already built should not be emptied by an onboarding that waited`() = runTest {
        val f = onboardingFixture()
        f.grid.portrait = listOf(item("kept"))

        f.gridArea.load.openHome()
        f.area.progress.syncOnboarding()
        // Known only once the read ends.
        f.grid.hasLayout = true
        loading.complete(Unit)
        runCurrent()

        assertNull(f.grid.lastSaved(isLandscape = false))
        assertEquals(listOf("kept"), f.main.gridItems.map { it.id })
    }
}
