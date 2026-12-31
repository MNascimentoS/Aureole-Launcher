package dev.mnascimentos.aureole.feature.home.components.onboarding.area

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.data.model.OnboardingStage
import dev.mnascimentos.aureole.fakes.OnboardingAreaFixture
import dev.mnascimentos.aureole.feature.home.components.containers.model.GroupsUiState
import dev.mnascimentos.aureole.feature.home.components.onboarding.model.OnboardingUiState
import dev.mnascimentos.aureole.feature.home.grid.GridDefaults
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The items the onboarding places and the way to the apps it keeps when the tour ends, on the plain JVM. */
@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingLayoutLogicTest {

    private fun TestScope.fixture() = OnboardingAreaFixture(backgroundScope, StandardTestDispatcher(testScheduler))

    @Test
    fun `a new item goes to its default spot with the stable id and opens the grid edit`() = runTest {
        val f = fixture()

        val id = f.area.layout.placeNewGridItem(LauncherItemType.CLOCK)

        assertEquals(GridDefaults.CLOCK_ITEM_ID, id)
        assertTrue(f.main.isGridEditMode)
        assertEquals(listOf(GridDefaults.CLOCK_ITEM_ID), f.newClocks)
    }

    @Test
    fun `a new clock from Customize always gets a fresh id`() = runTest {
        val f = fixture()

        val id = f.area.layout.placeNewGridItem(LauncherItemType.CLOCK, alwaysNewId = true)

        assertNotNull(id)
        assertNotEquals(GridDefaults.CLOCK_ITEM_ID, id)
    }

    @Test
    fun `a taken default spot puts the item in the largest free slot`() = runTest {
        val f = fixture()
        val first = checkNotNull(f.area.layout.placeNewGridItem(LauncherItemType.CLOCK))

        val second = f.area.layout.placeNewGridItem(LauncherItemType.CLOCK)

        assertNotNull(second)
        assertNotEquals(first, second)
        assertEquals(2, f.main.gridItems.size)
        assertEquals(listOf(first, second), f.newClocks)
    }

    @Test
    fun `the tour ending turns all apps on in an apps list with no favorites, saved in both orientations`() =
        runTest {
            val f = fixture()
            val list = LauncherItemState(id = "list", type = LauncherItemType.APPS_LIST, showAllApps = false)
            f.withLayout(list)
            f.withLandscapeLayout(list)
            f.atChecklist(OnboardingUiState())

            f.area.checklist.dismissChecklist()

            assertEquals(OnboardingStage.COMPLETED, f.state.stage)
            assertTrue(f.main.gridItems.single { it.id == "list" }.isShowingAllApps)
            assertTrue(f.grid.lastSaved(isLandscape = false)!!.single { it.id == "list" }.isShowingAllApps)
            assertTrue(f.grid.lastSaved(isLandscape = true)!!.single { it.id == "list" }.isShowingAllApps)
        }

    @Test
    fun `an apps list with favorites is kept as it is`() = runTest {
        val f = fixture()
        val list = LauncherItemState(id = "list", type = LauncherItemType.APPS_LIST, showAllApps = false)
        f.withLayout(list)
        f.withLandscapeLayout(list)
        f.holder.updateRaw { it.copy(groups = GroupsUiState(containerFavorites = mapOf("list" to listOf("a.mail")))) }
        val savesBefore = f.grid.saves.size

        f.area.layout.ensureAppsComponent()

        assertEquals(savesBefore, f.grid.saves.size)
        assertEquals(listOf(list), f.main.gridItems)
    }
}
