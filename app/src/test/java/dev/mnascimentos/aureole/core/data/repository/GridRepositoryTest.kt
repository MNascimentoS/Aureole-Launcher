package dev.mnascimentos.aureole.core.data.repository

import android.content.Context
import androidx.room.Room
import dev.mnascimentos.aureole.core.data.db.AppDatabase
import dev.mnascimentos.aureole.core.data.db.HomeLayoutEntity
import dev.mnascimentos.aureole.feature.home.grid.GridDefaults
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class GridRepositoryTest {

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

    @Test
    fun `when json is null or blank, should return default grid items`() {
        repository.resetToDefault()
        val items = repository.getGridItems(isLandscape = false)
        val defaultItems = GridDefaults.getDefaultGridItems(isLandscape = false)
        assertEquals(defaultItems.size, items.size)
    }

    @Test
    fun `when json is malformed or invalid, should gracefully fallback to default grid items`() {
        openWith(HomeLayoutEntity(HomeLayoutEntity.PORTRAIT, "invalid_json_content"))

        val items = repository.getGridItems(isLandscape = false)
        val defaultItems = GridDefaults.getDefaultGridItems(isLandscape = false)
        assertEquals(defaultItems.size, items.size)
    }

    @Test
    fun `when json contains null elements or missing fields, should sanitize and handle gracefully`() {
        openWith(
            HomeLayoutEntity(
                HomeLayoutEntity.PORTRAIT,
                "[null, {\"id\":\"custom\",\"col\":0,\"row\":0,\"colSpan\":1,\"rowSpan\":1}]"
            )
        )

        val items = repository.getGridItems(isLandscape = false)
        assertEquals(1, items.size)
        assertEquals("custom", items[0].id)
    }
}
