package dev.mnascimentos.aureole.core.data.repository

import android.content.Context
import dev.mnascimentos.aureole.core.data.backup.model.DatabaseRecoveryEvent
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.telemetry.TelemetryLogger
import dev.mnascimentos.aureole.feature.home.grid.GridDefaults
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
        repository = GridRepository(context, telemetry)
        prefs().edit().clear().commit()
    }

    @After
    fun tearDown() {
        prefs().edit().clear().commit()
    }

    private fun prefs() = context.getSharedPreferences("aureole_grid_prefs", Context.MODE_PRIVATE)

    private fun item(id: String) = LauncherItemState(id = id, col = 0, row = 0, colSpan = 1, rowSpan = 1)

    private fun breakLayout(key: String, json: String = "{ not a layout") {
        prefs().edit().putString(key, json).commit()
    }

    @Test
    fun `when the layout reads well, should keep it as the last good one per orientation`() {
        repository.saveGridItems(listOf(item("p")), isLandscape = false)
        repository.saveGridItems(listOf(item("l")), isLandscape = true)

        assertEquals(GridSource.Read, repository.readGridItems(isLandscape = false).source)
        assertEquals(GridSource.Read, repository.readGridItems(isLandscape = true).source)

        assertTrue(prefs().getString("grid_items_portrait_last_good_json", null).orEmpty().contains("\"p\""))
        assertTrue(prefs().getString("grid_items_landscape_last_good_json", null).orEmpty().contains("\"l\""))
    }

    @Test
    fun `when nothing is saved, should read the default and keep no last good`() {
        val result = repository.readGridItems(isLandscape = false)

        assertEquals(GridSource.Read, result.source)
        assertNull(prefs().getString("grid_items_portrait_last_good_json", null))
    }

    @Test
    fun `when the json is broken and a last good exists, should return the last good`() {
        repository.saveGridItems(listOf(item("kept")), isLandscape = false)
        repository.readGridItems(isLandscape = false)
        breakLayout("grid_items_portrait_json")

        val result = repository.readGridItems(isLandscape = false)

        assertEquals(GridSource.LastGood, result.source)
        assertEquals(listOf("kept"), result.items.map { it.id })
        assertEquals(listOf("grid_read" to "JsonSyntaxException"), failures)
    }

    @Test
    fun `when the json is broken and there is no last good, should return the default`() {
        breakLayout("grid_items_portrait_json", "null")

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
        breakLayout("grid_items_landscape_json")

        assertEquals(GridSource.Read, repository.readGridItems(isLandscape = false).source)
        assertEquals(GridSource.LastGood, repository.readGridItems(isLandscape = true).source)
        assertNull(prefs().getString("grid_items_portrait_unreadable_json", null))
    }

    @Test
    fun `when the json is broken, should keep the unreadable copy after the next save`() {
        breakLayout("grid_items_portrait_json", "{ broken")
        repository.readGridItems(isLandscape = false)

        repository.saveGridItems(listOf(item("edited")), isLandscape = false)

        assertEquals("{ broken", prefs().getString("grid_items_portrait_unreadable_json", null))
        assertEquals(listOf("edited"), repository.getGridItems(isLandscape = false).map { it.id })
    }

    @Test
    fun `when the layout is reset, should drop the last good ones`() {
        repository.saveGridItems(listOf(item("p")), isLandscape = false)
        repository.readGridItems(isLandscape = false)

        repository.resetToDefault()

        assertNull(prefs().getString("grid_items_portrait_last_good_json", null))
    }
}
