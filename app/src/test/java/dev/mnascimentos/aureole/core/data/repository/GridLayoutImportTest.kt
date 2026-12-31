package dev.mnascimentos.aureole.core.data.repository

import android.content.Context
import androidx.room.Room
import dev.mnascimentos.aureole.core.data.backup.model.DatabaseRecoveryState
import dev.mnascimentos.aureole.core.data.db.AppDatabase
import dev.mnascimentos.aureole.core.data.db.HomeLayoutDao
import dev.mnascimentos.aureole.core.data.db.HomeLayoutEntity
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

@RunWith(RobolectricTestRunner::class)
class GridLayoutImportTest {

    private lateinit var context: Context
    private lateinit var database: AppDatabase
    private lateinit var dao: HomeLayoutDao
    private val prefs get() = context.getSharedPreferences("aureole_grid_prefs", Context.MODE_PRIVATE)

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        dao = database.homeLayoutDao()
        prefs.edit().clear().commit()
    }

    @After
    fun tearDown() {
        prefs.edit().clear().commit()
        database.close()
    }

    @Test
    fun `when both orientations are saved, should move them with their last good and unreadable copies`() {
        save(
            PORTRAIT to "[1]",
            LANDSCAPE to "[2]",
            "grid_items_portrait_last_good_json" to "[3]",
            "grid_items_landscape_last_good_json" to "[4]",
            "grid_items_portrait_unreadable_json" to "{5",
            "grid_items_landscape_unreadable_json" to "{6"
        )

        assertTrue(import())

        assertEquals(
            setOf(
                HomeLayoutEntity(HomeLayoutEntity.PORTRAIT, "[1]", "[3]", "{5"),
                HomeLayoutEntity(HomeLayoutEntity.LANDSCAPE, "[2]", "[4]", "{6")
            ),
            layouts()
        )
        assertEquals(emptySet<String>(), prefs.all.keys)
    }

    @Test
    fun `when only the legacy key is saved, should import it as the portrait layout`() {
        save(LEGACY to "[1]")

        import()

        assertEquals(setOf(HomeLayoutEntity(HomeLayoutEntity.PORTRAIT, "[1]")), layouts())
        assertEquals(emptySet<String>(), prefs.all.keys)
    }

    @Test
    fun `when the home was left empty on purpose, should import it as empty`() {
        save(PORTRAIT to "[]")

        import()

        assertEquals(setOf(HomeLayoutEntity(HomeLayoutEntity.PORTRAIT, "[]")), layouts())
    }

    @Test
    fun `when nothing was ever saved, should leave the table without layouts`() {
        assertTrue(import())

        assertEquals(emptySet<HomeLayoutEntity>(), layouts())
    }

    @Test
    fun `when the layout cannot be read, should import it as it is`() {
        save(PORTRAIT to "{ not a layout")

        import()

        assertEquals("{ not a layout", layouts().single().itemsJson)
    }

    @Test
    fun `when cut short between writing and erasing, should keep the database and only erase the keys`() {
        val edited = HomeLayoutEntity(HomeLayoutEntity.PORTRAIT, "[2]")
        runBlocking { dao.saveLayouts(listOf(edited)) }
        save(PORTRAIT to "[1]", LANDSCAPE to "[1]")

        assertTrue(import())

        assertEquals(setOf(edited), layouts())
        assertEquals(emptySet<String>(), prefs.all.keys)
    }

    @Test
    fun `when the stored layouts differ from the saved ones, should keep the preferences and import again later`() {
        save(PORTRAIT to "[1]")
        execute(
            "CREATE TRIGGER spoil AFTER INSERT ON home_layouts BEGIN " +
                "UPDATE home_layouts SET items_json = 'spoiled' WHERE orientation = NEW.orientation; END"
        )

        val failure = runCatching { import() }.exceptionOrNull()

        assertTrue(failure is IllegalStateException)
        assertEquals(emptySet<HomeLayoutEntity>(), layouts())
        assertEquals("[1]", prefs.getString(PORTRAIT, null))

        execute("DROP TRIGGER spoil")
        assertTrue(import())
        assertEquals("[1]", layouts().single().itemsJson)
        assertEquals(emptySet<String>(), prefs.all.keys)
    }

    @Test
    fun `when the database could not be recovered, should not touch anything`() {
        save(PORTRAIT to "[1]")

        assertFalse(import(DatabaseRecoveryState.Failed))

        assertEquals(emptySet<HomeLayoutEntity>(), layouts())
        assertEquals("[1]", prefs.getString(PORTRAIT, null))
    }

    private fun import(recovery: DatabaseRecoveryState = DatabaseRecoveryState.Unchanged): Boolean =
        runBlocking { GridLayoutImport(context, dao) { recovery }.run() }

    private fun layouts(): Set<HomeLayoutEntity> = runBlocking { dao.getLayouts().toSet() }

    private fun execute(sql: String) = database.openHelper.writableDatabase.execSQL(sql)

    private fun save(vararg values: Pair<String, String>) {
        prefs.edit().apply { values.forEach { (key, json) -> putString(key, json) } }.commit()
    }

    private companion object {
        const val LEGACY = "grid_items_json"
        const val PORTRAIT = "grid_items_portrait_json"
        const val LANDSCAPE = "grid_items_landscape_json"
    }
}
