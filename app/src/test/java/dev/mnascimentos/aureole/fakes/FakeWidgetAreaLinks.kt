package dev.mnascimentos.aureole.fakes

import dev.mnascimentos.aureole.core.data.model.LauncherItemState
import dev.mnascimentos.aureole.core.data.repository.ReleaseNotesStorage
import dev.mnascimentos.aureole.core.data.repository.WidgetMigrationFlags
import dev.mnascimentos.aureole.feature.home.components.widgets.area.WidgetAreaLinks
import dev.mnascimentos.aureole.feature.home.grid.model.GridItemSpec

/**
 * The other areas as the widget area sees them: [placeItem] stands for the grid placing an item (null: no room),
 * [folderTakes] for a folder waiting for the widget; the saves and the specs asked are recorded.
 */
class FakeWidgetAreaLinks(
    var placeItem: (GridItemSpec) -> String? = { null },
    var folderTakes: Boolean = false,
    var hostIds: List<Int> = emptyList(),
    var folderIds: List<Int> = emptyList(),
) : WidgetAreaLinks {
    val placed = mutableListOf<GridItemSpec>()
    val savedLayouts = mutableListOf<Pair<List<LauncherItemState>, Boolean>>()
    val takenByFolder = mutableListOf<Int>()

    override fun addGridItem(spec: GridItemSpec): String? {
        placed += spec
        return placeItem(spec)
    }

    override fun saveGridItems(items: List<LauncherItemState>, isLandscape: Boolean) {
        savedLayouts += items to isLandscape
    }

    override fun takeWidgetForFolder(widgetId: Int): Boolean {
        if (folderTakes) takenByFolder += widgetId
        return folderTakes
    }

    override suspend fun folderWidgetIds(): List<Int> = folderIds

    override fun hostWidgetIds(): List<Int> = hostIds
}

/** The one-time widget migrations in memory. */
class FakeWidgetMigrationFlags(
    override var areSingleWidgetsMigrated: Boolean = true,
    var legacyDotsOff: Boolean = false,
) : WidgetMigrationFlags {
    override fun consumeLegacyWidgetDotsOff(): Boolean = legacyDotsOff.also { legacyDotsOff = false }
}

/** The release notes seen, in memory. */
class FakeReleaseNotesStorage(
    override var lastSeenVersionCode: Int = 0,
    override var lastSeenReleaseNotesVersion: String? = null,
) : ReleaseNotesStorage
