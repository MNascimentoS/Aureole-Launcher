package dev.mnascimentos.aureole.core.data.db

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Runs every exported schema through Room's own migration validation, so a version bump without its `Migration`
 * (or without its exported schema) turns the build red instead of wiping the user's home on update.
 */
@RunWith(RobolectricTestRunner::class)
class AppDatabaseMigrationStepsTest {

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java
    )

    @Test
    fun `when the database version is bumped, should have a migration and an exported schema for every step`() {
        val current = currentVersion()
        val steps = ALL_MIGRATIONS.associateBy { it.startVersion }

        assertTrue("$current is below the first exported schema", current >= FIRST_SCHEMA_VERSION)
        (FIRST_SCHEMA_VERSION until current).forEach { from ->
            val step = steps[from]
            assertTrue("Missing Migration from $from to ${from + 1}", step != null)
            assertEquals("Migration from $from must end at ${from + 1}", from + 1, step?.endVersion)
        }
        (FIRST_SCHEMA_VERSION..current).forEach { version ->
            val schema = runCatching {
                InstrumentationRegistry.getInstrumentation().context.assets.open("$SCHEMA_FOLDER/$version.json").close()
            }
            assertTrue("Missing exported schema $version.json", schema.isSuccess)
        }
    }

    @Test
    fun `when migrating one step, should keep the group, the folder and the favorite of every version`() {
        ALL_MIGRATIONS.forEach { step ->
            val name = "step_${step.startVersion}"
            helper.createDatabase(name, step.startVersion).use { it.seedHome() }

            helper.runMigrationsAndValidate(name, step.endVersion, true, step).use { it.assertHomeKept() }
        }
    }

    @Test
    fun `when migrating the whole chain, should keep the group, the folder and the favorite`() {
        helper.createDatabase(CHAIN_DB, FIRST_SCHEMA_VERSION).use { it.seedHome() }

        val latest = ALL_MIGRATIONS.last().endVersion
        helper.runMigrationsAndValidate(CHAIN_DB, latest, true, *ALL_MIGRATIONS.toTypedArray())
            .use { it.assertHomeKept() }
    }

    @Test
    fun `when migrating from version 9, should start with no home layout`() {
        helper.createDatabase(LAYOUTS_DB, MIGRATION_9_10.startVersion).use { it.seedHome() }

        helper.runMigrationsAndValidate(LAYOUTS_DB, MIGRATION_9_10.endVersion, true, MIGRATION_9_10).use { db ->
            assertEquals(emptyList<String>(), db.column("SELECT orientation FROM home_layouts"))
            db.assertHomeKept()
        }
    }

    @Test
    fun `when opened with the real builder, should migrate the oldest schema without dropping tables`() {
        helper.createDatabase(CHAIN_DB, FIRST_SCHEMA_VERSION).use { it.seedHome() }
        val context: Context = InstrumentationRegistry.getInstrumentation().targetContext

        val database = AppDatabase.buildDatabase(context, CHAIN_DB)
        val containers = database.openHelper.writableDatabase.query("SELECT id FROM containers")
            .use { cursor -> buildList { while (cursor.moveToNext()) add(cursor.getString(0)) } }
        database.close()

        assertEquals(listOf(GROUP_ID), containers)
    }

    /** The `@Database` version, read from the generated implementation (the annotation is not kept at runtime). */
    private fun currentVersion(): Int {
        val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        return database.openHelper.readableDatabase.version.also { database.close() }
    }

    private fun SupportSQLiteDatabase.seedHome() {
        execSQL(
            "INSERT INTO containers (id, title, position, orientation, is_background_enabled, is_expand_cell, " +
                "show_add_folder_button, show_folder_labels, is_grid_folder_enabled, hide_text, stroke_enabled, " +
                "folder_stroke_enabled, created_at) VALUES ('$GROUP_ID', 'Work', 0, 'PORTRAIT', 1, 0, 1, 1, 0, 0, " +
                "0, 0, 1)"
        )
        execSQL(
            "INSERT INTO folders (id, panel_id, name, display_as_grid, created_at) " +
                "VALUES ('$FOLDER_ID', '$GROUP_ID', 'Social', 1, 1)"
        )
        execSQL("INSERT INTO folder_items (id, folder_id, package_name, item_order) VALUES (1, '$FOLDER_ID', 'a.b', 0)")
        execSQL(
            "INSERT INTO container_items (id, panel_id, item_type, package_name, folder_id, order_index) " +
                "VALUES ('item_folder', '$GROUP_ID', 'FOLDER', NULL, '$FOLDER_ID', 0)"
        )
        execSQL("INSERT INTO favorite_containers (id, created_at) VALUES ('$FAVORITES_ID', 1)")
        execSQL(
            "INSERT INTO container_favorite_items (id, container_id, package_name, item_order) " +
                "VALUES (1, '$FAVORITES_ID', 'c.d', 0)"
        )
    }

    private fun SupportSQLiteDatabase.assertHomeKept() {
        assertEquals(listOf("Work"), column("SELECT title FROM containers WHERE id = '$GROUP_ID'"))
        assertEquals(listOf("Social"), column("SELECT name FROM folders WHERE id = '$FOLDER_ID'"))
        assertEquals(listOf("a.b"), column("SELECT package_name FROM folder_items WHERE folder_id = '$FOLDER_ID'"))
        assertEquals(listOf(FOLDER_ID), column("SELECT folder_id FROM container_items WHERE panel_id = '$GROUP_ID'"))
        assertEquals(
            listOf("c.d"),
            column("SELECT package_name FROM container_favorite_items WHERE container_id = '$FAVORITES_ID'")
        )
    }

    private fun SupportSQLiteDatabase.column(sql: String): List<String> =
        query(sql).use { cursor -> buildList { while (cursor.moveToNext()) add(cursor.getString(0)) } }

    private companion object {
        const val SCHEMA_FOLDER = "dev.mnascimentos.aureole.core.data.db.AppDatabase"
        const val FIRST_SCHEMA_VERSION = 3
        const val CHAIN_DB = "migration_chain.db"
        const val LAYOUTS_DB = "migration_layouts.db"
        const val GROUP_ID = "group_1"
        const val FOLDER_ID = "folder_1"
        const val FAVORITES_ID = "favorites_1"
        val ALL_MIGRATIONS: List<Migration> = listOf(
            MIGRATION_3_4,
            MIGRATION_4_5,
            MIGRATION_5_6,
            MIGRATION_6_7,
            MIGRATION_7_8,
            MIGRATION_8_9,
            MIGRATION_9_10
        )
    }
}
