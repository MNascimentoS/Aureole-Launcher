package dev.mnascimentos.aureole.feature.home.grid.model

import dev.mnascimentos.aureole.composable.favorites.model.FavoritesEmptyNotice
import dev.mnascimentos.aureole.composable.favorites.model.favoritesEmptyNotice
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.data.repository.migrateLegacyAppsList
import dev.mnascimentos.aureole.core.data.repository.withExplicitShowAllApps
import dev.mnascimentos.aureole.feature.home.components.overlays.model.CustomizeAddItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** How an item of the Widget hub stays on the home, or leaves it, as its editor closes (hub-widgets RF-19 to RF-25). */
class NewGroupRulesTest {

    private val groups = listOf(LauncherItemType.SCROLL_VIEW, LauncherItemType.SHORTCUTS_CONTAINER)

    @Test
    fun `a group just added that closes empty leaves the home`() {
        groups.forEach { assertTrue(shouldDropNewEmptyGroup(it, childCount = 0, isNew = true)) }
    }

    @Test
    fun `a group just added that got an item stays`() {
        groups.forEach {
            assertFalse(shouldDropNewEmptyGroup(it, childCount = 1, isNew = true))
            assertFalse(shouldDropNewEmptyGroup(it, childCount = 4, isNew = true))
        }
    }

    @Test
    fun `a group that was already on the home stays even when it becomes empty`() {
        groups.forEach { assertFalse(shouldDropNewEmptyGroup(it, childCount = 0, isNew = false)) }
    }

    @Test
    fun `an item that is not a group never leaves on its own`() {
        val others = LauncherItemType.entries - groups.toSet()
        others.forEach { assertFalse(shouldDropNewEmptyGroup(it, childCount = 0, isNew = true)) }
        assertFalse(shouldDropNewEmptyGroup(null, childCount = 0, isNew = true))
    }

    @Test
    fun `only the apps list flies from the hub, the others arrive under their editor`() {
        assertEquals(listOf(CustomizeAddItem.APPS_LIST), CustomizeAddItem.entries.filter { it.takesOff })
    }

    @Test
    fun `a new apps list with no favorites shows every app, and still does after it is saved and read`() {
        val added = LauncherItemState(id = "list", type = LauncherItemType.APPS_LIST)

        assertTrue(added.isShowingAllApps)
        val read = added.withExplicitShowAllApps().migrateLegacyAppsList()
        assertEquals(true, read.showAllApps)
        assertEquals(
            FavoritesEmptyNotice.HOME_SHOWS_ALL,
            favoritesEmptyNotice(favoriteCount = 0, showAllApps = read.showAllApps, isSearching = false)
        )
    }
}
