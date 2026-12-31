package dev.mnascimentos.aureole.core.data.repository

import android.content.Context
import androidx.room.Room
import dev.mnascimentos.aureole.core.data.db.AppDatabase
import dev.mnascimentos.aureole.core.data.db.HomeLayoutEntity
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/** The layout JSON saved by 0.9.30 or older is migrated on the first read and saved back. */
@RunWith(RobolectricTestRunner::class)
class GridRepositoryAppsListMigrationTest {

    private lateinit var context: Context
    private lateinit var database: AppDatabase
    private lateinit var repository: GridRepository

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        open()
    }

    @After
    fun tearDown() {
        database.close()
    }

    /** The app opening again over the same table. */
    private fun open() {
        repository = GridRepository(context, dao = database.homeLayoutDao())
        runBlocking { repository.load() }
    }

    private fun stored(orientation: String): HomeLayoutEntity? = runBlocking {
        repository.writeLayouts().await()
        database.homeLayoutDao().getLayouts().find { it.orientation == orientation }
    }

    /** Puts [layout] in the table as it is and opens the app over it. */
    private fun openWith(layout: HomeLayoutEntity) {
        runBlocking {
            repository.writeLayouts().await()
            database.homeLayoutDao().saveLayouts(listOf(layout))
        }
        open()
    }

    @Test
    fun `a home of 0_9_30 keeps its lists, in both orientations and inside scroll views`() {
        openWith(HomeLayoutEntity(HomeLayoutEntity.PORTRAIT, LEGACY_JSON))
        openWith(HomeLayoutEntity(HomeLayoutEntity.LANDSCAPE, LEGACY_JSON))

        for (isLandscape in listOf(false, true)) {
            val items = repository.getGridItems(isLandscape = isLandscape)

            val (all, favs, scroll) = items
            assertEquals(listOf("all", "favs", "scroll"), items.map { it.id })
            assertEquals(LauncherItemType.APPS_LIST, all.type)
            assertTrue(all.isShowingAllApps)
            assertEquals(LauncherItemType.APPS_LIST, favs.type)
            assertFalse(favs.isShowingAllApps)
            assertEquals(listOf(true, false), scroll.safeChildren.map { it.showAllApps })
            assertEquals(listOf("child_all", "child_favs"), scroll.safeChildren.map { it.id })
            assertEquals(listOf(2, 3, 5, 7), listOf(favs.col, favs.row, favs.colSpan, favs.rowSpan))
        }
    }

    @Test
    fun `the migrated layout is saved back, so a second read gives the same home`() {
        openWith(HomeLayoutEntity(HomeLayoutEntity.PORTRAIT, LEGACY_JSON))

        val first = repository.getGridItems(isLandscape = false)
        val saved = stored(HomeLayoutEntity.PORTRAIT)?.itemsJson.orEmpty()

        assertFalse(saved.contains("ALL_APPS_LIST"))
        assertTrue(saved.contains("\"showAllApps\":false"))
        assertEquals(first, repository.getGridItems(isLandscape = false))
    }

    @Test
    fun `a home saved only under the legacy key is migrated too`() {
        context.getSharedPreferences("aureole_grid_prefs", Context.MODE_PRIVATE).edit()
            .putString("grid_items_json", """[{"id":"all","type":"ALL_APPS_LIST"}]""").commit()
        open()

        val list = repository.getGridItems(isLandscape = false).single()

        assertEquals(LauncherItemType.APPS_LIST, list.type)
        assertTrue(list.isShowingAllApps)
    }

    @Test
    fun `a list created in this version still shows all apps after it is saved and read back`() {
        val newList = LauncherItemState(id = "new", type = LauncherItemType.APPS_LIST)
        val off = LauncherItemState(id = "off", type = LauncherItemType.APPS_LIST, showAllApps = false)

        repository.saveGridItems(listOf(newList, off), isLandscape = false)
        val readBack = repository.getGridItems(isLandscape = false)

        assertEquals(listOf(true, false), readBack.map { it.showAllApps })
    }

    private companion object {
        const val LEGACY_JSON = """[
            {"id":"all","type":"ALL_APPS_LIST","col":0,"row":0,"colSpan":5,"rowSpan":5},
            {"id":"favs","type":"APPS_LIST","col":2,"row":3,"colSpan":5,"rowSpan":7},
            {"id":"scroll","type":"SCROLL_VIEW","scrollOrientation":"VERTICAL","children":[
                {"id":"child_all","type":"ALL_APPS_LIST"},
                {"id":"child_favs","type":"APPS_LIST"}
            ]}
        ]"""
    }
}
