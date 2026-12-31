package dev.mnascimentos.aureole.feature.home.extensions

import dev.mnascimentos.aureole.fakes.FakeHomeTogglePrefs
import dev.mnascimentos.aureole.feature.home.components.appsdrawer.DrawerAreaLogic
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The menus of the home on the plain JVM: the toggles saved and shown, the sheets and the apps list. */
@OptIn(ExperimentalCoroutinesApi::class)
class HomeMenuLogicTest {

    private val holder = HomeAreasHolder()
    private val prefs = FakeHomeTogglePrefs()
    private var foldersClosed = 0

    private fun TestScope.menus() = HomeMenuLogic(holder, prefs, DrawerAreaLogic(holder, backgroundScope)) {
        foldersClosed++
    }

    @Test
    fun `the toggles of the side panel are saved and shown`() = runTest {
        val menus = menus()

        menus.toggleLeftHandedMode()
        menus.toggleContainer()
        menus.setContainerPosition("Top")
        menus.toggleHomeOpensAllApps()

        assertTrue(prefs.isLeftHandedMode && holder.systemState.value.isLeftHandedMode)
        assertEquals(prefs.isContainerEnabled, holder.groupsState.value.isContainerEnabled)
        assertEquals("Top", prefs.containerPosition)
        assertEquals("Top", holder.groupsState.value.containerPosition)
        assertEquals(prefs.homeButtonOpensAllApps, holder.drawerState.value.homeButtonOpensAllApps)
    }

    @Test
    fun `opening the apps list closes the folder and clears the search`() = runTest {
        val menus = menus()
        holder.updateDrawerState { it.copy(searchQuery = "abc") }

        menus.setAllAppsDrawerOpen(true)

        assertEquals(1, foldersClosed)
        assertEquals("", holder.drawerState.value.searchQuery)
    }

    @Test
    fun `closing the apps list with a search drops it`() = runTest {
        val menus = menus()
        menus.setAllAppsDrawerOpen(true)
        holder.updateDrawerState { it.copy(searchQuery = "abc", appliedSearchQuery = "abc") }

        menus.setAllAppsDrawerOpen(false)

        assertEquals(1, foldersClosed)
        assertEquals("", holder.drawerState.value.appliedSearchQuery)
    }

    @Test
    fun `the customize sheet leaves only while it is open`() = runTest {
        val menus = menus()

        menus.setCustomizeLeaving(true)
        assertFalse(holder.mainState.value.isCustomizeLeaving)

        menus.setShowCustomizeBottomSheet(true)
        menus.setCustomizeLeaving(true)
        assertTrue(holder.mainState.value.isCustomizeLeaving)

        menus.setShowSettingsDialog(true)
        assertTrue(holder.mainState.value.showSettingsDialog)
    }
}
