package dev.mnascimentos.aureole.feature.home.components.appsdrawer

import android.content.ComponentName
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import dev.mnascimentos.aureole.core.data.model.AppInfo
import dev.mnascimentos.aureole.feature.home.extensions.HomeAreasHolder
import dev.mnascimentos.aureole.feature.home.extensions.updateGroupsState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * The apps drawer area on the plain JVM: the field shows the typing at once, the list filters once the typing
 * stops, a newer letter wins and a new list of apps keeps the search.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class DrawerAreaLogicTest {

    private val holder = HomeAreasHolder()

    private fun app(label: String, pkg: String) = AppInfo(
        label = label,
        packageName = pkg,
        componentName = ComponentName(pkg, "MainActivity"),
        icon = ColorDrawable(Color.BLACK)
    )

    private val apps = listOf(app("Alpha", "com.a"), app("Beta", "com.b"), app("Alphabet", "com.c"))

    private val drawer get() = holder.drawerState.value

    @Test
    fun `the field follows the typing at once and the list once the typing stops`() = runTest {
        val area = DrawerAreaLogic(holder, backgroundScope)
        area.onAppsChanged(apps)

        area.onSearchQueryChanged("alp")
        assertEquals("alp", drawer.searchQuery)
        assertEquals("", drawer.appliedSearchQuery)

        advanceTimeBy(SEARCH_DEBOUNCE_MS + 1)
        assertEquals("alp", drawer.appliedSearchQuery)
        assertEquals(listOf("Alpha", "Alphabet"), drawer.filteredApps.map { it.label })
    }

    @Test
    fun `a newer letter cancels the search still waiting`() = runTest {
        val area = DrawerAreaLogic(holder, backgroundScope)
        area.onAppsChanged(apps)

        area.onSearchQueryChanged("b")
        advanceTimeBy(SEARCH_DEBOUNCE_MS / 2)
        area.onSearchQueryChanged("beta")
        advanceTimeBy(SEARCH_DEBOUNCE_MS + 1)

        assertEquals("beta", drawer.appliedSearchQuery)
        assertEquals(listOf("Beta"), drawer.filteredApps.map { it.label })
    }

    @Test
    fun `a cancelled search never filters`() = runTest {
        val area = DrawerAreaLogic(holder, backgroundScope)
        area.onAppsChanged(apps)

        area.onSearchQueryChanged("beta")
        area.cancelPendingSearch()
        advanceTimeBy(SEARCH_DEBOUNCE_MS * 2)
        runCurrent()

        assertEquals("", drawer.appliedSearchQuery)
        assertEquals(apps, drawer.filteredApps)
    }

    @Test
    fun `a blank filter shows every app with the alphabet`() = runTest {
        val area = DrawerAreaLogic(holder, backgroundScope)
        area.onAppsChanged(apps)

        area.applySearchFilter("")

        assertEquals(apps, drawer.filteredApps)
        assertEquals(listOf('A', 'B'), drawer.alphabet)
    }

    @Test
    fun `a new list of apps keeps the search and the favorites in favorite order`() = runTest {
        val area = DrawerAreaLogic(holder, backgroundScope)
        holder.updateGroupsState { it.copy(favoriteAppPackages = listOf("com.c", "com.a")) }
        area.onAppsChanged(apps)
        area.onSearchQueryChanged("alpha")
        advanceTimeBy(SEARCH_DEBOUNCE_MS + 1)

        area.onAppsChanged(apps + app("Alphanote", "com.d"))

        assertEquals(listOf("Alpha", "Alphabet", "Alphanote"), drawer.filteredApps.map { it.label })
        assertEquals(4, holder.mainState.value.apps.size)
        assertEquals(listOf("Alphabet", "Alpha"), holder.groupsState.value.favoriteApps.map { it.label })
    }
}
