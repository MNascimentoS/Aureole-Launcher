package dev.mnascimentos.aureole.feature.home.grid.area

import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.data.model.OnboardingStage
import dev.mnascimentos.aureole.core.data.repository.GridSource
import dev.mnascimentos.aureole.core.data.repository.HomeChange
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.fakes.GridAreaFixture
import dev.mnascimentos.aureole.feature.home.grid.GridEngineUtils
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

/**
 * The layouts of the home on the plain JVM: which load wins, the notice of an unreadable layout, the first landscape
 * built from the portrait, the measured grid and the reset, with fakes in place of the saved layouts.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class GridLoadLogicTest {

    private fun TestScope.fixture() = GridAreaFixture(backgroundScope, StandardTestDispatcher(testScheduler))

    private fun item(id: String, type: LauncherItemType = LauncherItemType.CLOCK) =
        LauncherItemState(id = id, type = type, colSpan = 2, rowSpan = 2)

    @Test
    fun `the newest load wins and the older one never reads nor applies`() = runTest {
        val f = fixture()
        f.grid.portrait = listOf(item("portrait"))
        f.grid.landscape = listOf(item("landscape"))

        f.area.load.loadGridItems(isLandscape = false)
        f.area.load.loadGridItems(isLandscape = true)
        runCurrent()

        assertTrue(f.main.isLandscape)
        assertEquals(listOf("landscape"), f.main.gridItems.map { it.id })
        assertEquals(listOf(false, true), f.grid.reads)
    }

    @Test
    fun `a load done at once drops the one still in flight`() = runTest {
        val f = fixture()
        f.grid.portrait = listOf(item("portrait"))
        f.grid.landscape = listOf(item("landscape"))

        f.area.load.loadGridItems(isLandscape = true)
        f.area.load.loadGridItemsNow(isLandscape = false)
        assertEquals(listOf("portrait"), f.main.gridItems.map { it.id })
        runCurrent()

        assertFalse(f.main.isLandscape)
        assertEquals(listOf("portrait"), f.main.gridItems.map { it.id })
    }

    @Test
    fun `an unreadable layout is said once per launch`() = runTest {
        val f = fixture()
        f.grid.source = GridSource.Default

        f.area.load.loadGridItemsNow()
        assertEquals(TextResource.fromResId(R.string.home_layout_unreadable), f.snackbar?.message)
        assertTrue(f.area.load.isLayoutNoticeShown)
        f.feedback.onUndoExpired(checkNotNull(f.snackbar).id)

        f.area.load.loadGridItemsNow()
        assertNull(f.snackbar)
    }

    @Test
    fun `a layout read well says nothing`() = runTest {
        val f = fixture()

        f.area.load.loadGridItemsNow()

        assertNull(f.snackbar)
        assertFalse(f.area.load.isLayoutNoticeShown)
    }

    @Test
    fun `no load applies during the grid edit`() = runTest {
        val f = fixture()
        f.grid.portrait = listOf(item("saved"))
        f.area.edit.enterGridEditMode()

        f.area.load.loadGridItemsNow()
        f.area.load.loadGridItems()
        runCurrent()

        assertTrue(f.grid.reads.isEmpty())
        assertTrue(f.main.gridItems.isEmpty())
    }

    @Test
    fun `a group on the layout with no entity yet reads the groups again`() = runTest {
        val f = fixture()
        f.grid.portrait = listOf(item("group", LauncherItemType.SHORTCUTS_CONTAINER))

        f.area.load.loadGridItemsNow()

        assertEquals(1, f.links.containerLoads)
    }

    @Test
    fun `the first landscape after the onboarding is built from the portrait and saved`() = runTest {
        val f = fixture()
        f.grid.portrait = listOf(item("clock"))
        f.grid.hasLandscape = false

        f.area.load.loadGridItemsNow(isLandscape = true)

        assertEquals(listOf("clock"), f.grid.lastSaved(isLandscape = true)?.map { it.id })
        assertEquals(listOf("clock"), f.main.gridItems.map { it.id })
    }

    @Test
    fun `during the onboarding the landscape stays as saved`() = runTest {
        val f = fixture()
        f.holder.updateRaw {
            it.copy(main = it.main.copy(onboarding = it.main.onboarding.copy(stage = OnboardingStage.CHECKLIST)))
        }
        f.grid.portrait = listOf(item("clock"))
        f.grid.hasLandscape = false

        f.area.load.loadGridItemsNow(isLandscape = true)

        assertTrue(f.grid.saves.isEmpty())
        assertTrue(f.main.gridItems.isEmpty())
    }

    @Test
    fun `a measure in the edit moves it to the measured orientation, reading only the layout not in memory`() =
        runTest {
            val f = fixture()
            f.withLayout(item("portrait"))
            f.grid.landscape = listOf(item("landscape"))
            f.area.edit.enterGridEditMode()

            f.area.load.updateGridItemsOrientation(
                GridEngineUtils.LANDSCAPE_MAX_COLS,
                GridEngineUtils.LANDSCAPE_MAX_ROWS
            )

            assertEquals(listOf(true), f.grid.reads)
            assertTrue(f.main.isLandscape)
            assertEquals(listOf("landscape"), f.main.gridItems.map { it.id })
            assertTrue(f.grid.saves.isEmpty())
        }

    @Test
    fun `a measure of the limits the grid already has changes nothing`() = runTest {
        val f = fixture()
        f.withLayout(item("portrait"))
        val before = f.main

        f.area.load.updateGridItemsOrientation(before.gridLimits.maxCols, before.gridLimits.maxRows)

        assertTrue(f.grid.reads.isEmpty())
        assertEquals(before, f.main)
    }

    @Test
    fun `the reset erases the whole home at once, leaves the edit and loads the layouts`() = runTest {
        val f = fixture()
        f.area.edit.enterGridEditMode()

        f.area.load.resetGridItems()
        runCurrent()

        assertEquals(listOf(HomeChange(erasesHome = true)), f.home.changes)
        assertFalse(f.main.isGridEditMode)
        assertNull(f.main.cachedGridItems)
        assertEquals(listOf(false, true), f.grid.reads)
    }
}
