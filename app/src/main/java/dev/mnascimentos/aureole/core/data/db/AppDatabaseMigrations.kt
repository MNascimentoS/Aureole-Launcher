package dev.mnascimentos.aureole.core.data.db

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import dev.mnascimentos.aureole.core.data.model.migratedContainerColors

private const val VERSION_WITHOUT_QUICK_BUTTONS = 2
private const val VERSION_WITH_QUICK_BUTTONS = 3
private const val VERSION_WITH_FOLDER_STYLE = 4
private const val VERSION_WITH_GROUP_COLORS = 5
private const val VERSION_WITH_BACKGROUND_FILL = 6
private const val VERSION_WITH_ITEM_FILL = 7
private const val VERSION_WITH_FOLDER_WIDGETS = 8
private const val VERSION_WITH_FOLDER_OPENING = 9
private const val VERSION_WITH_HOME_LAYOUTS = 10

/** Version 3 lets containers hold quick buttons. */
val MIGRATION_2_3 = object : Migration(VERSION_WITHOUT_QUICK_BUTTONS, VERSION_WITH_QUICK_BUTTONS) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE container_items ADD COLUMN quick_button_id TEXT")
        db.execSQL("ALTER TABLE container_items ADD COLUMN quick_button_json TEXT")
    }
}

/** Version 4 lets a folder show an icon, its letter or an emoji (`icon_type`, `emoji`); `color` already exists. */
val MIGRATION_3_4 = object : Migration(VERSION_WITH_QUICK_BUTTONS, VERSION_WITH_FOLDER_STYLE) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE folders ADD COLUMN icon_type TEXT NOT NULL DEFAULT 'ICON'")
        db.execSQL("ALTER TABLE folders ADD COLUMN emoji TEXT")
    }
}

/**
 * Version 5 gives each app & folder group its two colors and its item spacing:
 * the old background switch becomes the background color ([migratedContainerColors]), so every group keeps its look.
 */
val MIGRATION_4_5 = object : Migration(VERSION_WITH_FOLDER_STYLE, VERSION_WITH_GROUP_COLORS) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE containers ADD COLUMN background_color_ref TEXT")
        db.execSQL("ALTER TABLE containers ADD COLUMN item_color_ref TEXT")
        db.execSQL("ALTER TABLE containers ADD COLUMN item_spacing TEXT NOT NULL DEFAULT 'NORMAL'")
        val rows = db.query("SELECT id, is_background_enabled, background_color FROM containers").use { cursor ->
            buildList {
                while (cursor.moveToNext()) {
                    val legacyColor = if (cursor.isNull(2)) null else cursor.getLong(2)
                    add(cursor.getString(0) to migratedContainerColors(cursor.getInt(1) != 0, legacyColor))
                }
            }
        }
        rows.forEach { (id, colors) ->
            db.execSQL(
                "UPDATE containers SET background_color_ref = ?, item_color_ref = ? WHERE id = ?",
                arrayOf(colors.background?.toJson(), colors.item?.toJson(), id)
            )
        }
    }
}

/**
 * Version 6 lets the background of a group be glass or solid on its own (`background_fill`); every group keeps
 * following the glass of the launcher.
 */
val MIGRATION_5_6 = object : Migration(VERSION_WITH_GROUP_COLORS, VERSION_WITH_BACKGROUND_FILL) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE containers ADD COLUMN background_fill TEXT NOT NULL DEFAULT 'LAUNCHER'")
    }
}

/**
 * Version 7 lets the background of each item of a group be glass or solid on its own (`item_fill`); every group
 * keeps following the glass of the launcher.
 */
val MIGRATION_6_7 = object : Migration(VERSION_WITH_BACKGROUND_FILL, VERSION_WITH_ITEM_FILL) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE containers ADD COLUMN item_fill TEXT NOT NULL DEFAULT 'LAUNCHER'")
    }
}

/** Version 8 lets a folder hold app widgets (`widget_ids`); every folder starts with none. */
val MIGRATION_7_8 = object : Migration(VERSION_WITH_ITEM_FILL, VERSION_WITH_FOLDER_WIDGETS) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE folders ADD COLUMN widget_ids TEXT NOT NULL DEFAULT ''")
    }
}

/**
 * Version 9 splits how a folder opens (`opens_expanded`) from how it looks closed (`display_as_grid`): until now a
 * folder opened as the big popup when it previewed its apps or when its group turned grid folders on, so every
 * folder keeps opening as it did.
 */
val MIGRATION_8_9 = object : Migration(VERSION_WITH_FOLDER_WIDGETS, VERSION_WITH_FOLDER_OPENING) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE folders ADD COLUMN opens_expanded INTEGER NOT NULL DEFAULT 1")
        db.execSQL(
            "UPDATE folders SET opens_expanded = (display_as_grid OR COALESCE(" +
                "(SELECT is_grid_folder_enabled FROM containers WHERE containers.id = folders.panel_id), 0))"
        )
    }
}

/**
 * Version 10 keeps the home grid next to the groups it shows (`home_layouts`). The table starts empty: the grid is
 * still in the preferences, which a migration cannot read, and is imported once the database is open.
 */
val MIGRATION_9_10 = object : Migration(VERSION_WITH_FOLDER_OPENING, VERSION_WITH_HOME_LAYOUTS) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `home_layouts` (`orientation` TEXT NOT NULL, `items_json` TEXT, " +
                "`last_good_json` TEXT, `unreadable_json` TEXT, PRIMARY KEY(`orientation`))"
        )
    }
}
