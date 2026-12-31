package dev.mnascimentos.aureole.core.data.repository

import android.content.Context
import androidx.room.Room
import dev.mnascimentos.aureole.core.data.db.AppDatabase
import dev.mnascimentos.aureole.core.data.db.HomeLayoutEntity
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.data.model.ScrollOrientation
import dev.mnascimentos.aureole.feature.home.grid.GridDefaults
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class GridRepositoryParsingTest {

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

    /** Puts [layout] in the table as it is and opens the app over it. */
    private fun openWith(layout: HomeLayoutEntity) {
        runBlocking {
            repository.writeLayouts().await()
            database.homeLayoutDao().saveLayouts(listOf(layout))
        }
        open()
    }

    private fun ids(isLandscape: Boolean) = repository.getGridItems(isLandscape).map { it.safeType }

    private fun defaults(isLandscape: Boolean) = GridDefaults.getDefaultGridItems(isLandscape).map { it.safeType }

    @Test
    fun `when nothing is saved, should return the defaults for each orientation`() {
        assertEquals(defaults(isLandscape = false), ids(isLandscape = false))
        assertEquals(defaults(isLandscape = true), ids(isLandscape = true))
    }

    @Test
    fun `when nothing is saved in left-handed mode, should return the mirrored defaults`() {
        val items = repository.getGridItems(isLandscape = false, isLeftHanded = true)

        assertEquals(GridDefaults.getDefaultGridItems(isLandscape = false, isLeftHanded = true), items)
    }

    @Test
    fun `when only the legacy portrait key exists, should read it`() {
        context.getSharedPreferences("aureole_grid_prefs", Context.MODE_PRIVATE).edit()
            .putString("grid_items_json", """[{"id":"legacy","type":"CLOCK"}]""").commit()
        open()

        assertEquals(listOf("legacy"), repository.getGridItems(isLandscape = false).map { it.id })
        assertEquals(defaults(isLandscape = true), ids(isLandscape = true))
    }

    @Test
    fun `when the saved data is broken, should fall back to the defaults`() {
        openWith(HomeLayoutEntity(HomeLayoutEntity.PORTRAIT, "{broken"))
        assertEquals(defaults(isLandscape = false), ids(isLandscape = false))

        openWith(HomeLayoutEntity(HomeLayoutEntity.PORTRAIT, "null"))
        assertEquals(defaults(isLandscape = false), ids(isLandscape = false))

        openWith(HomeLayoutEntity(HomeLayoutEntity.PORTRAIT, "[null]"))
        assertEquals(defaults(isLandscape = false), ids(isLandscape = false))
    }

    @Test
    fun `when the saved list is empty, should keep the home empty`() {
        openWith(HomeLayoutEntity(HomeLayoutEntity.PORTRAIT, "[]"))

        assertTrue(repository.getGridItems(isLandscape = false).isEmpty())
        assertTrue(repository.hasSavedLayout())
    }

    @Test
    fun `when saved items miss fields, should fill ids, types and orientation`() {
        openWith(
            HomeLayoutEntity(
                HomeLayoutEntity.PORTRAIT,
                """[{"id":"","type":null,"scrollOrientation":null,"children":[{"id":null,"type":"CLOCK"}]}]"""
            )
        )

        val item = repository.getGridItems(isLandscape = false).single()

        assertTrue(item.id.startsWith("item_"))
        assertEquals(LauncherItemType.APPS_LIST, item.type)
        assertEquals(ScrollOrientation.VERTICAL, item.scrollOrientation)
        assertTrue(item.safeChildren.single().id.startsWith("item_"))
    }
}
