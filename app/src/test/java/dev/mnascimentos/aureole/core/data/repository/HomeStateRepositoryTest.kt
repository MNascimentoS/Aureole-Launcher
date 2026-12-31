package dev.mnascimentos.aureole.core.data.repository

import android.content.Context
import androidx.room.Room
import androidx.room.withTransaction
import dev.mnascimentos.aureole.core.data.backup.BackupWidgetIds
import dev.mnascimentos.aureole.core.data.db.AppDatabase
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.ContainerModel
import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.model.LauncherItemType
import dev.mnascimentos.aureole.fakes.FakeTelemetry
import dev.mnascimentos.aureole.fakes.RefusedWrite
import dev.mnascimentos.aureole.feature.home.grid.GridDefaults
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/** The grid, the groups and the favorites saved as one over a real database: all of it, or nothing. */
@RunWith(RobolectricTestRunner::class)
class HomeStateRepositoryTest {

    private lateinit var context: Context
    private lateinit var database: AppDatabase
    private lateinit var grid: GridRepository
    private lateinit var groups: ContainerRepository
    private lateinit var favorites: FavoriteContainerRepository
    private lateinit var settings: SettingsRepository
    private val telemetry = FakeTelemetry()
    private var isRestorePending = false

    /** Thrown right before the transaction ends, with everything already written. */
    private var failure: Exception? = null

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        settings = SettingsRepository(context)
        groups = ContainerRepository(database.containerDao(), database.folderDao())
        favorites = FavoriteContainerRepository(database.favoriteContainerDao(), settings)
        grid = newGrid()
    }

    @After
    fun tearDown() = database.close()

    private fun newGrid() = GridRepository(context, dao = database.homeLayoutDao())

    private fun home(grid: GridRepository = this.grid) = HomeStateRepository(
        grid = grid,
        tables = HomeTables(groups, favorites) { block ->
            database.withTransaction {
                block()
                failure?.let { throw it }
            }
        },
        settings = settings.groups,
        backups = object : BackupWidgetIds {
            override suspend fun widgetIdsInCopies(): Set<Int> = emptySet()
            override suspend fun isRestorePending() = this@HomeStateRepositoryTest.isRestorePending
        },
        telemetry = telemetry
    )

    private fun group(id: String) = LauncherItemState(id = id, type = LauncherItemType.SHORTCUTS_CONTAINER)

    private fun model(id: String) = ContainerModel(
        id = id,
        title = "T$id",
        folders = listOf(AppFolder(id = "folder_$id", name = "F", panelId = id, widgetIds = listOf(5)))
    )

    /** The ids of the grid and of the groups, as an app opened now would read them. */
    private suspend fun stored(): Pair<List<String>, List<String>> {
        val reopened = newGrid().also { it.load() }
        return reopened.getGridItems().map { it.id } to groups.getAllContainers().map { it.id }
    }

    private suspend fun withGroupA(): HomeStateRepository {
        grid.load()
        val home = home()
        home.apply(
            HomeChange(
                portrait = listOf(group("a")),
                landscape = emptyList(),
                savedGroups = listOf(model("a")),
                savedFavorites = mapOf("list" to listOf("app"))
            )
        ).await()
        return home
    }

    @Test
    fun `a change cut short leaves the database as it was, and repeating it saves everything`() = runBlocking {
        val home = withGroupA()
        val change = HomeChange(
            portrait = listOf(group("b")),
            deletedGroups = listOf("a"),
            newGroups = listOf("b"),
            deletedFavorites = listOf("list")
        )
        failure = RefusedWrite()

        assertTrue(runCatching { home.apply(change).await() }.exceptionOrNull() is RefusedWrite)
        assertEquals(listOf("a") to listOf("a"), stored())
        assertEquals(listOf("app"), favorites.getFavoritesForContainer("list"))
        assertEquals(1, groups.getContainer("a")?.folders?.size)

        failure = null
        home.write(change).await()
        assertEquals(listOf("b") to listOf("b"), stored())
        assertTrue(database.folderDao().getAllFoldersWithItems().isEmpty())
        assertTrue(favorites.getAllContainerFavorites().isEmpty())
    }

    @Test
    fun `erasing a group and undoing it keep the grid and the groups with the same ids`() = runBlocking {
        val home = withGroupA()
        val before = checkNotNull(groups.getContainer("a"))

        home.apply(HomeChange(portrait = emptyList(), deletedGroups = listOf("a"))).await()
        assertEquals(emptyList<String>() to emptyList<String>(), stored())

        home.apply(HomeChange(portrait = listOf(group("a")), restoredGroups = listOf(before))).await()
        assertEquals(listOf("a") to listOf("a"), stored())
        assertEquals(listOf(5), groups.getContainer("a")?.folders?.single()?.widgetIds)
    }

    @Test
    fun `an undo never makes a group still there older`() = runBlocking {
        val home = withGroupA()

        home.apply(HomeChange(restoredGroups = listOf(model("a").copy(title = "Older")))).await()

        assertEquals("Ta", groups.getContainer("a")?.title)
    }

    @Test
    fun `a layout with a new group never reaches the database before the group`() = runBlocking {
        val home = withGroupA()
        failure = RefusedWrite()
        val first = home.apply(HomeChange(portrait = listOf(group("a"), group("b")), newGroups = listOf("b")))
        runCatching { first.await() }

        assertEquals(listOf("a") to listOf("a"), stored())
    }

    @Test
    fun `a write asked for before the home was read again does not touch the new one`() = runBlocking {
        val home = withGroupA()
        val restored = CompletableDeferred<Unit>()
        grid.memory.inLine { restored.await() }
        val reading = async(start = CoroutineStart.UNDISPATCHED) { grid.replaceHome { true } }
        val late = home.apply(HomeChange(portrait = emptyList(), deletedGroups = listOf("a")))
        restored.complete(Unit)
        reading.await()
        late.await()

        assertEquals(listOf("a"), grid.getGridItems().map { it.id })
        assertEquals(listOf("a") to listOf("a"), stored())
    }

    @Test
    fun `a group with nothing saved leaves the grid for good and is reported without its id`() = runBlocking {
        val home = withGroupA()
        val scroll = LauncherItemState(
            id = "scroll",
            type = LauncherItemType.SCROLL_VIEW,
            children = listOf(group("lost"))
        )
        grid.saveGridItems(listOf(group("a"), group("lost"), scroll)).await()

        val read = home.readGroups(shown = setOf("lost"))

        assertEquals(setOf("lost"), read.withoutContent)
        assertEquals(listOf("a"), read.groups.map { it.id })
        assertEquals(listOf("a", "scroll"), grid.getGridItems().map { it.id })
        assertEquals(listOf("a", "scroll") to listOf("a"), stored())
        assertTrue(newGrid().also { it.load() }.getGridItems().last().safeChildren.isEmpty())
        assertEquals(listOf("group_without_content" to "MissingGroup"), telemetry.failures)
    }

    @Test
    fun `the group of the default layout is created and stays`() = runBlocking {
        grid.load()

        val read = home().readGroups(shown = emptySet())

        assertEquals(listOf(GridDefaults.CONTAINER_ITEM_ID), read.groups.map { it.id })
        assertTrue(read.withoutContent.isEmpty())
        assertTrue(grid.getGridItems().any { it.id == GridDefaults.CONTAINER_ITEM_ID })
        assertFalse(grid.hasSavedLayout())
    }

    @Test
    fun `groups on no layout are erased once, with their folders`() = runBlocking {
        val home = withGroupA()
        groups.saveContainer(model("old"))

        val read = home.readGroups(shown = emptySet())

        assertEquals(listOf("old"), read.erased.map { it.id })
        assertEquals(listOf(5), read.erased.single().folders.single().widgetIds)
        assertEquals(listOf("a"), groups.getAllContainers().map { it.id })
        assertEquals(1, database.folderDao().getAllFoldersWithItems().size)

        groups.saveContainer(model("later"))
        assertTrue(home.readGroups(shown = emptySet()).erased.isEmpty())
        assertNotNull(groups.getContainer("later"))
    }

    @Test
    fun `starting over erases the grid, the groups and the favorites together, or nothing`() = runBlocking {
        val home = withGroupA()
        grid.readGridItems()
        settings.groups.favoriteAppPackages = listOf("legacy")
        failure = RefusedWrite()
        assertTrue(runCatching { home.apply(HomeChange(erasesHome = true)).await() }.isFailure)
        assertEquals(listOf("a") to listOf("a"), stored())
        assertEquals(listOf("app"), favorites.getFavoritesForContainer("list"))

        failure = null
        home.write(HomeChange(erasesHome = true)).await()

        assertTrue(groups.getAllContainers().isEmpty())
        assertTrue(database.folderDao().getAllFoldersWithItems().isEmpty())
        assertTrue(favorites.getAllContainerFavorites().isEmpty())
        assertTrue(database.homeLayoutDao().getLayouts().all { it.itemsJson == null && it.lastGoodJson == null })
        assertFalse(newGrid().also { it.load() }.hasSavedLayout())
    }

    @Test
    fun `with a restore pending nothing is erased, and it is looked at again later`() = runBlocking {
        val home = withGroupA()
        groups.saveContainer(model("old"))
        isRestorePending = true

        assertTrue(home.readGroups(shown = emptySet()).erased.isEmpty())
        assertFalse(settings.groups.areLeftoverGroupsErased)

        isRestorePending = false
        assertEquals(listOf("old"), home.readGroups(shown = emptySet()).erased.map { it.id })
    }
}
