package dev.mnascimentos.aureole.feature.home.model

import dev.mnascimentos.aureole.feature.home.components.appsdrawer.model.DrawerUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AllAppsOpenSourceTest {

    @Test
    fun `when opened from the bottom, should slide up for either hand`() {
        assertEquals(DrawerMotion.FROM_BOTTOM, drawerMotionFor(AllAppsOpenSource.BOTTOM, isLeftHanded = false))
        assertEquals(DrawerMotion.FROM_BOTTOM, drawerMotionFor(AllAppsOpenSource.BOTTOM, isLeftHanded = true))
    }

    @Test
    fun `when opened from the edge, should come from the pulled side`() {
        assertEquals(DrawerMotion.FROM_RIGHT, drawerMotionFor(AllAppsOpenSource.EDGE, isLeftHanded = false))
        assertEquals(DrawerMotion.FROM_LEFT, drawerMotionFor(AllAppsOpenSource.EDGE, isLeftHanded = true))
    }

    @Test
    fun `when swipe up, home button or quick button open the list, should record the bottom`() {
        val edgeBefore = DrawerUiState(allAppsOpenSource = AllAppsOpenSource.EDGE)

        val opened = edgeBefore.withAllAppsDrawer(open = true)

        assertTrue(opened.isAllAppsDrawerOpen)
        assertEquals(AllAppsOpenSource.BOTTOM, opened.allAppsOpenSource)
    }

    @Test
    fun `when the edge scrub opens the list, should record the edge`() {
        val opened = DrawerUiState().withAllAppsDrawer(open = true, source = AllAppsOpenSource.EDGE)

        assertEquals(AllAppsOpenSource.EDGE, opened.allAppsOpenSource)
    }

    @Test
    fun `when the list closes, should keep the source so it leaves the same way`() {
        val open = DrawerUiState().withAllAppsDrawer(open = true, source = AllAppsOpenSource.EDGE)

        val closed = open.withAllAppsDrawer(open = false)

        assertFalse(closed.isAllAppsDrawerOpen)
        assertEquals(AllAppsOpenSource.EDGE, closed.allAppsOpenSource)
    }

    @Test
    fun `when already open, a second open should not change the source`() {
        val open = DrawerUiState().withAllAppsDrawer(open = true, source = AllAppsOpenSource.EDGE)

        val again = open.withAllAppsDrawer(open = true, source = AllAppsOpenSource.BOTTOM)

        assertEquals(AllAppsOpenSource.EDGE, again.allAppsOpenSource)
    }

    @Test
    fun `when nothing opened the list yet, should default to the bottom`() {
        assertEquals(AllAppsOpenSource.BOTTOM, DrawerUiState().allAppsOpenSource)
    }

    @Test
    fun `when the list closes, should drop the search so the home is plain again`() {
        val searching = DrawerUiState(isAllAppsDrawerOpen = true, searchQuery = "cam")

        val closed = searching.withAllAppsDrawer(open = false)

        assertEquals("", closed.searchQuery)
        // Nothing left in front: the alphabet edge, the swipes and the full-screen exclusion come back at once.
        assertFalse(HomeAreas(drawer = closed).isOverlayActive)
        assertEquals(GestureExclusion.FULL_SCREEN, HomeAreas(drawer = closed).gestureExclusion())
    }

    @Test
    fun `when the list opens again, should keep what it holds until the open clears it`() {
        val opened = DrawerUiState(searchQuery = "cam").withAllAppsDrawer(open = true)

        assertTrue(opened.isAllAppsDrawerOpen)
        assertEquals("cam", opened.searchQuery)
    }

    @Test
    fun `when the list is closed and off screen, should go back to the first app`() {
        assertTrue(shouldResetDrawerScroll(isOpen = false, isStillVisible = false))
    }

    @Test
    fun `when the list is still leaving the screen, should not jump to the first app`() {
        assertFalse(shouldResetDrawerScroll(isOpen = false, isStillVisible = true))
    }

    @Test
    fun `when the list is open or opening, should keep where it is so the edge scrub lands on its letter`() {
        assertFalse(shouldResetDrawerScroll(isOpen = true, isStillVisible = true))
        assertFalse(shouldResetDrawerScroll(isOpen = true, isStillVisible = false))
    }
}
