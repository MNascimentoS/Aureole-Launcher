package dev.mnascimentos.aureole.core.data.repository

import android.content.Context
import android.database.sqlite.SQLiteFullException
import dev.mnascimentos.aureole.core.data.backup.model.DatabaseRecoveryState
import dev.mnascimentos.aureole.core.data.db.HomeLayoutEntity
import dev.mnascimentos.aureole.core.data.model.ClockConfig
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.core.undo.UndoController
import dev.mnascimentos.aureole.fakes.FakeHomeLayoutDao
import dev.mnascimentos.aureole.fakes.FakeTelemetry
import dev.mnascimentos.aureole.feature.home.extensions.HomeAreasHolder
import dev.mnascimentos.aureole.feature.home.extensions.HomeFeedback
import dev.mnascimentos.aureole.feature.home.grid.area.GridGate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.job
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/** When the grid is read, when a save reaches the table and what happens when the table refuses it. */
@RunWith(RobolectricTestRunner::class)
class GridRepositorySaveTest {

    private lateinit var context: Context
    private val recovery = MutableStateFlow(DatabaseRecoveryState.Unchanged)
    private val dao = FakeHomeLayoutDao(HomeLayoutEntity(HomeLayoutEntity.PORTRAIT, """[{"id":"saved"}]"""))

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
    }

    private fun repository() = GridRepository(context, dao = dao, recovery = recovery)

    private fun item(id: String) = LauncherItemState(id = id, type = LauncherItemType.CLOCK)

    private fun GridRepository.ids() = getGridItems().map { it.id }

    private fun storedPortrait() = dao.rows[HomeLayoutEntity.PORTRAIT]?.itemsJson.orEmpty()

    @Test
    fun `before the first read, should show no items and refuse to save`() = runBlocking {
        val repository = repository()

        assertTrue(repository.getGridItems().isEmpty())
        assertTrue(repository.hasSavedLayout())
        assertTrue(repository.hasSavedLandscapeLayout())
        val failure = runCatching { repository.saveGridItems(listOf(item("new"))).await() }.exceptionOrNull()

        assertTrue(failure is IllegalStateException)
        assertEquals(0, dao.writes)
        repository.load()
        assertEquals(listOf("saved"), repository.ids())
        assertFalse(repository.hasSavedLandscapeLayout())
    }

    @Test
    fun `while the database is not recovered, should wait for the decision`() = runBlocking {
        recovery.value = DatabaseRecoveryState.Failed
        val repository = repository()
        val load = async(start = CoroutineStart.UNDISPATCHED) { repository.load() }

        assertFalse(load.isCompleted)
        assertFalse(repository.isLoaded)

        recovery.value = DatabaseRecoveryState.Unchanged
        load.await()
        assertEquals(listOf("saved"), repository.ids())
    }

    @Test
    fun `a save, should show at once and reach the table in order`() = runBlocking {
        val repository = repository().also { it.load() }

        val writes = (1..SAVES).map { repository.saveGridItems(listOf(item("v$it"))) }

        assertEquals(listOf("v$SAVES"), repository.ids())
        writes.forEach { it.await() }
        assertTrue(storedPortrait().contains("\"v$SAVES\""))
    }

    @Test
    fun `a refused save, should keep the table and be written by the retry with the newest layout`() = runBlocking {
        val repository = repository().also { it.load() }
        dao.failure = SQLiteFullException()

        val failure = runCatching { repository.saveGridItems(listOf(item("first"))).await() }.exceptionOrNull()
        assertTrue(failure is SQLiteFullException)
        assertTrue(storedPortrait().contains("saved"))

        dao.failure = null
        repository.saveGridItems(listOf(item("second")))
        repository.writeLayouts().await()
        assertTrue(storedPortrait().contains("second"))
    }

    @Test
    fun `after a restore, should read the table again`() = runBlocking {
        val repository = repository().also { it.load() }
        dao.saveLayouts(listOf(HomeLayoutEntity(HomeLayoutEntity.PORTRAIT, """[{"id":"restored"}]""")))

        repository.replaceHome { true }

        assertEquals(listOf("restored"), repository.ids())
    }

    @Test
    fun `a save asked for during a restore, should not touch the restored grid even when it cannot be read`() =
        runBlocking {
            val repository = repository().also { it.load() }
            val restored = HomeLayoutEntity(HomeLayoutEntity.PORTRAIT, """[{"id":"restored"}]""")
            dao.readFailure = SQLiteFullException()

            repository.replaceHome {
                dao.saveLayouts(listOf(restored))
                repository.saveGridItems(listOf(item("old")))
                true
            }
            dao.readFailure = null
            repository.load()

            assertEquals(listOf("restored"), repository.ids())
        }

    @Test
    fun `a restore that changed nothing, should keep the memory and what waits to be saved`() = runBlocking {
        val repository = repository().also { it.load() }

        repository.replaceHome {
            repository.saveGridItems(listOf(item("mine")))
            false
        }
        repository.writeLayouts().await()

        assertTrue(storedPortrait().contains("mine"))
    }

    @Test
    fun `the clocks, should wait for the grid before they take the old look`() = runBlocking {
        recovery.value = DatabaseRecoveryState.Failed
        val settings = SettingsRepository(context)
        settings.clock.clockStyle = "TIME_ONLY"
        val clocks = ClockConfigRepository(context, repository(), settings)
        dao.saveLayouts(listOf(HomeLayoutEntity(HomeLayoutEntity.PORTRAIT, """[{"id":"mine","type":"CLOCK"}]""")))
        val configs = async(Dispatchers.IO) { clocks.getAll() }

        assertEquals(emptyMap<String, ClockConfig>(), clocks.configs.value)
        recovery.value = DatabaseRecoveryState.Unchanged

        assertEquals("TIME_ONLY", configs.await()["mine"]?.style)
    }

    @Test
    fun `a save refused by the table, should offer to try again on the home`() = runBlocking {
        val home = Home(repository().also { it.load() }, GridGate(isOpen = true))
        dao.failure = SQLiteFullException()

        home.storage.saveGridItems(listOf(item("new")), isLandscape = false)
        home.settle()
        assertNotNull(home.offer)

        dao.failure = null
        home.feedback.onUndo()
        home.settle()
        assertNull(home.offer)
        assertTrue(storedPortrait().contains("new"))
    }

    @Test
    fun `with the saved home not on screen yet, should save nothing`() = runBlocking {
        val home = Home(repository().also { it.load() }, GridGate())

        home.storage.saveGridItems(emptyList(), isLandscape = false)
        home.settle()

        assertEquals(0, dao.writes)
        assertTrue(home.storage.hasSavedLayout())
    }

    /** The layouts as the home sees them, with its real snackbar. */
    private inner class Home(repository: GridRepository, gate: GridGate) {
        private val scope = CoroutineScope(Dispatchers.Unconfined)
        private val holder = HomeAreasHolder()
        val feedback = HomeFeedback(holder, UndoController(), FakeTelemetry(), scope)
        val storage = GridRepositoryStorage(repository, SettingsRepository(context).system, feedback, gate)
        val offer get() = holder.mainState.value.undoSnackbar

        suspend fun settle() = scope.coroutineContext.job.children.toList().forEach { it.join() }
    }

    private companion object {
        const val SAVES = 20
    }
}
