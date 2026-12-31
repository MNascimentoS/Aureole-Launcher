package dev.mnascimentos.aureole.feature.home.components.containers.area

import dev.mnascimentos.aureole.R
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.designsystem.model.TextResource
import dev.mnascimentos.aureole.fakes.GroupsAreaFixture
import dev.mnascimentos.aureole.feature.home.extensions.updateGroupsState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The favorites of the apps lists on the plain JVM: toggling with its undo, a refused save, the legacy list, the
 * switches of a list and erasing one, with fakes in place of the database and the other areas.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class FavoritesLogicTest {

    private fun TestScope.fixture() = GroupsAreaFixture(backgroundScope)

    private fun GroupsAreaFixture.withList(id: String, favorites: List<String>) {
        holder.updateGroupsState { it.copy(containerFavorites = it.containerFavorites + (id to favorites)) }
    }

    @Test
    fun `adding a favorite shows once saved and its undo saves the previous list back`() = runTest {
        val f = fixture()
        f.withList(LIST, listOf("a"))

        f.area.favorites.toggleFavorite("b", LIST)
        assertEquals(listOf("a"), f.groups.containerFavorites[LIST])
        runCurrent()

        assertEquals(listOf("a", "b"), f.favorites.lists[LIST])
        assertEquals(listOf("a", "b"), f.groups.containerFavorites[LIST])
        assertEquals(1, f.links.appsRefreshed)
        assertEquals(TextResource.fromResId(R.string.home_undo_favorite_added, "b"), f.undo.offers.single().first)

        f.undo.undoLast()
        runCurrent()
        assertEquals(listOf("a"), f.favorites.lists[LIST])
        assertEquals(listOf("a"), f.groups.containerFavorites[LIST])
    }

    @Test
    fun `a refused favorite keeps the screen as saved and offers Try again instead of the undo`() = runTest {
        val f = fixture()
        f.withList(LIST, listOf("a"))
        f.favorites.failWrites = true

        f.area.favorites.toggleFavorite("b", LIST)
        runCurrent()

        assertEquals(listOf("a"), f.groups.containerFavorites[LIST])
        assertEquals(TextResource.fromResId(R.string.home_save_favorites_failed), f.snackbar?.message)
        assertTrue(f.undo.offers.isEmpty())
    }

    @Test
    fun `the legacy list also writes the global favorites, another list does not`() = runTest {
        val f = fixture()
        f.favorites.legacyFavorites = listOf("old")
        f.holder.updateGroupsState { it.copy(favoriteAppPackages = listOf("old")) }

        f.area.favorites.updateContainerFavorites(LIST, listOf("x"))
        runCurrent()
        assertEquals(listOf("old"), f.favorites.legacyFavorites)
        assertEquals(listOf("old"), f.groups.favoriteAppPackages)

        f.area.favorites.updateFavoritePackages(listOf("y"))
        runCurrent()
        assertEquals(listOf("y"), f.favorites.lists["default_favorites"])
        assertEquals(listOf("y"), f.favorites.legacyFavorites)
        assertEquals(listOf("y"), f.groups.favoriteAppPackages)
    }

    @Test
    fun `the picker opens on the list asked and closes with no list`() = runTest {
        val f = fixture()

        f.area.favorites.setShowFavoritePicker(true, LIST)
        assertTrue(f.groups.showFavoritePickerDialog)
        assertEquals(LIST, f.groups.activeFavoriteContainerId)

        f.area.favorites.setShowFavoritePicker(false)
        assertFalse(f.groups.showFavoritePickerDialog)
        assertNull(f.groups.activeFavoriteContainerId)
    }

    @Test
    fun `adding an apps list places a new one and opens its picker, unless there is no room`() = runTest {
        val f = fixture()

        f.area.favorites.addAppsList()
        assertFalse(f.groups.showFavoritePickerDialog)

        f.links.placeItem = { "new_list" }
        f.area.favorites.addAppsList()
        assertEquals(listOf(LauncherItemType.APPS_LIST, LauncherItemType.APPS_LIST), f.links.placed)
        assertEquals("new_list", f.groups.activeFavoriteContainerId)
    }

    @Test
    fun `the switches of a list apply at once and save only the layouts they changed`() = runTest {
        val f = fixture()
        val list = LauncherItemState(id = LIST, type = LauncherItemType.APPS_LIST, showAllApps = false)
        f.holder.updateAreas {
            it.copy(
                main = it.main.copy(gridItems = listOf(list), portraitGridItems = listOf(list))
            )
        }

        f.area.favorites.setShowAllApps(LIST, true)
        assertEquals(true, f.holder.mainState.value.portraitGridItems.single().showAllApps)
        assertEquals(listOf(false), f.links.savedLayouts.map { it.second })

        f.area.favorites.setShowAllApps(LIST, true)
        assertEquals(1, f.links.savedLayouts.size)

        f.area.favorites.setShowLabels(LIST, false)
        assertEquals(false, f.holder.mainState.value.portraitGridItems.single().showLabels)
        assertEquals(2, f.links.savedLayouts.size)
    }

    @Test
    fun `erasing a list drops its favorites and its restore saves them back`() = runTest {
        val f = fixture()
        f.withList(LIST, listOf("a"))

        val restore = f.area.favorites.dropFavoritesList(LIST)
        runCurrent()
        assertEquals(listOf(LIST), f.favorites.deleted)
        assertFalse(LIST in f.groups.containerFavorites)

        restore()
        runCurrent()
        assertEquals(listOf("a"), f.groups.containerFavorites[LIST])
    }

    @Test
    fun `erasing the legacy list empties the global favorites`() = runTest {
        val f = fixture()
        f.favorites.legacyFavorites = listOf("a")
        f.holder.updateGroupsState { it.copy(favoriteAppPackages = listOf("a")) }

        f.area.favorites.dropFavoritesList("default_favorites")
        runCurrent()

        assertTrue(f.favorites.legacyFavorites.isEmpty())
        assertTrue(f.groups.favoriteAppPackages.isEmpty())
    }

    private companion object {
        const val LIST = "list_2"
    }
}
