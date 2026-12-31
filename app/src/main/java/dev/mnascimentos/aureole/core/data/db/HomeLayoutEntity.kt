package dev.mnascimentos.aureole.core.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * The home grid of one [orientation] ([PORTRAIT] or [LANDSCAPE]), as the JSON of its items.
 * A null [itemsJson] means the layout was never saved, which is not the same as `[]`, a home left empty on purpose.
 */
@Entity(tableName = "home_layouts")
data class HomeLayoutEntity(
    @PrimaryKey
    val orientation: String,
    @ColumnInfo(name = "items_json")
    val itemsJson: String? = null,
    /** The last layout that read well, used when [itemsJson] cannot be read. */
    @ColumnInfo(name = "last_good_json")
    val lastGoodJson: String? = null,
    /** The copy of a layout that could not be read, never overwritten by a save. */
    @ColumnInfo(name = "unreadable_json")
    val unreadableJson: String? = null
) {
    companion object {
        const val PORTRAIT = "PORTRAIT"
        const val LANDSCAPE = "LANDSCAPE"
    }
}
