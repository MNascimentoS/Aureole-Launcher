package dev.mnascimentos.aureole.core.data.repository

import android.content.Context
import androidx.room.Room
import dev.mnascimentos.aureole.core.data.backup.model.DatabaseRecoveryEvent
import dev.mnascimentos.aureole.core.data.db.AppDatabase
import dev.mnascimentos.aureole.core.data.db.HomeLayoutEntity
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.telemetry.TelemetryLogger
import dev.mnascimentos.aureole.feature.home.grid.GridDefaults
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class GridRepositoryLastGoodTest {

    private lateinit var context: Context
    private lateinit var database: AppDatabase
    private lateinit var repository: GridRepository
    private val failures = mutableListOf<Pair<String, String>>()

    private val telemetry = object : TelemetryLogger {
        override fun logTlsPinningFailure(
            domain: String,
            reason: String,
            expectedPins: List<String>,
            details: Map<String, String>
        ) = Unit

        override fun logSecurityEvent(eventName: String, params: Map<String, String>) = Unit

        override fun logHandledFailure(place: String, errorType: String) {
            failures += place to errorType
        }

        override fun logDatabaseRecovery(
            event: DatabaseRecoveryEvent,
            fromVersion: Int,
            toVersion: Int,
            error: Throwable?
        ) = Unit
    }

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
        repository = GridRepository(context, telemetry, dao = database.homeLayoutDao())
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

    private fun item(id: String) = LauncherItemState(id = id, col = 0, row = 0, colSpan = 1, rowSpan = 1)

    /** Breaks the saved layout of [orientation], as a bad write would, and opens the app again. */
    private fun breakLayout(orientation: String, json: String = "{ not a layout") =
        openWith((stored(orientation) ?: HomeLayoutEntity(orientation)).copy(itemsJson = json))

    @Test
    fun `when the layout reads well, should keep it as the last good one per orientation`() {
        repository.saveGridItems(listOf(item("p")), isLandscape = false)
        repository.saveGridItems(listOf(item("l")), isLandscape = true)

        assertEquals(GridSource.Read, repository.readGridItems(isLandscape = false).source)
        assertEquals(GridSource.Read, repository.readGridItems(isLandscape = true).source)

        assertTrue(stored(HomeLayoutEntity.PORTRAIT)?.lastGoodJson.orEmpty().contains("\"p\""))
        assertTrue(stored(HomeLayoutEntity.LANDSCAPE)?.lastGoodJson.orEmpty().contains("\"l\""))
    }

    @Test
    fun `when nothing is saved, should read the default and keep no last good`() {
        val result = repository.readGridItems(isLandscape = false)

        assertEquals(GridSource.Read, result.source)
        assertNull(stored(HomeLayoutEntity.PORTRAIT)?.lastGoodJson)
    }

    @Test
    fun `when the json is broken and a last good exists, should return the last good`() {
        repository.saveGridItems(listOf(item("kept")), isLandscape = false)
        repository.readGridItems(isLandscape = false)
        breakLayout(HomeLayoutEntity.PORTRAIT)

        val result = repository.readGridItems(isLandscape = false)

        assertEquals(GridSource.LastGood, result.source)
        assertEquals(listOf("kept"), result.items.map { it.id })
        assertEquals(listOf("grid_read" to "JsonSyntaxException"), failures)
    }

    @Test
    fun `when the json is broken and there is no last good, should return the default`() {
        breakLayout(HomeLayoutEntity.PORTRAIT, "null")

        val result = repository.readGridItems(isLandscape = false)

        assertEquals(GridSource.Default, result.source)
        assertEquals(GridDefaults.getDefaultGridItems(isLandscape = false), result.items)
    }

    @Test
    fun `when only one orientation is broken, should leave the other one read`() {
        repository.saveGridItems(listOf(item("p")), isLandscape = false)
        repository.saveGridItems(listOf(item("l")), isLandscape = true)
        repository.readGridItems(isLandscape = false)
        repository.readGridItems(isLandscape = true)
        breakLayout(HomeLayoutEntity.LANDSCAPE)

        assertEquals(GridSource.Read, repository.readGridItems(isLandscape = false).source)
        assertEquals(GridSource.LastGood, repository.readGridItems(isLandscape = true).source)
        assertNull(stored(HomeLayoutEntity.PORTRAIT)?.unreadableJson)
    }

    @Test
    fun `when the json is broken, should keep the unreadable copy after the next save`() {
        breakLayout(HomeLayoutEntity.PORTRAIT, "{ broken")
        repository.readGridItems(isLandscape = false)

        repository.saveGridItems(listOf(item("edited")), isLandscape = false)

        assertEquals("{ broken", stored(HomeLayoutEntity.PORTRAIT)?.unreadableJson)
        assertEquals(listOf("edited"), repository.getGridItems(isLandscape = false).map { it.id })
    }

    @Test
    fun `when the layout is reset, should drop the last good ones`() {
        repository.saveGridItems(listOf(item("p")), isLandscape = false)
        repository.readGridItems(isLandscape = false)

        repository.resetToDefault()

        assertNull(stored(HomeLayoutEntity.PORTRAIT)?.lastGoodJson)
    }
}
