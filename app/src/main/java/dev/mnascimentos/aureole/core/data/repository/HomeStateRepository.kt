package dev.mnascimentos.aureole.core.data.repository

import dev.mnascimentos.aureole.core.data.backup.BackupWidgetIds
import dev.mnascimentos.aureole.core.telemetry.TelemetryLogger
import kotlinx.coroutines.Deferred

/** Runs the writes of its block as one: all of them stay, or none when it throws. */
fun interface HomeTransaction {
    suspend fun run(block: suspend () -> Unit)
}

/** The rows the grid points to ([groups], with their folders, and [favorites]) and the [transaction] they share. */
class HomeTables(
    val groups: ContainerRepository,
    val favorites: FavoriteContainerRepository,
    val transaction: HomeTransaction,
)

/**
 * The home as one thing: the grid and what it points to change in the same transaction, in the single line of the
 * home writes, so one is never saved without the other.
 */
class HomeStateRepository(
    grid: GridRepository,
    private val tables: HomeTables,
    private val settings: GroupSettings,
    private val backups: BackupWidgetIds,
    private val telemetry: TelemetryLogger,
) {
    private val memory = grid.memory
    private val codec = GridLayoutCodec()

    /** Changes the layouts in memory at once; the result tells when, and if, the database took the whole [change]. */
    fun apply(change: HomeChange): Deferred<Unit> {
        if (change.erasesHome) {
            // The copy of a layout that could not be read stays.
            listOf(false, true).forEach { isLandscape ->
                memory.change(isLandscape) { it.copy(itemsJson = null, lastGoodJson = null) }
            }
        }
        listOf(false to change.portrait, true to change.landscape).forEach { (isLandscape, items) ->
            if (items != null) memory.change(isLandscape) { it.copy(itemsJson = codec.encode(items)) }
        }
        return write(change)
    }

    /**
     * Writes [change] with the layouts as they are in memory now, so repeating a refused one never brings an older
     * layout back.
     */
    fun write(change: HomeChange): Deferred<Unit> = memory.write { saveLayouts ->
        tables.transaction.run {
            saveLayouts()
            writeRows(change)
        }
        // The favorites of older versions would fill the first list again.
        if (change.erasesHome) settings.favoriteAppPackages = emptyList()
    }

    private suspend fun writeRows(change: HomeChange) {
        val groups = tables.groups
        if (change.erasesHome) {
            groups.deleteAllContainers()
            tables.favorites.deleteAllContainers()
        }
        change.deletedGroups.forEach { groups.deleteContainer(it) }
        change.savedGroups.forEach { groups.saveContainer(it) }
        change.restoredGroups.forEach { if (groups.getContainer(it.id) == null) groups.saveContainer(it) }
        change.newGroups.forEach { create(it) }
        change.deletedFavorites.forEach { tables.favorites.deleteContainer(it) }
        change.savedFavorites.forEach { (id, apps) -> tables.favorites.updateContainerFavorites(id, apps) }
    }

    /**
     * Reads the groups in their turn, so the grid and the groups compared are of the same moment, and settles what
     * does not match ([planGroups]). The groups on no layout are erased once, never one of [shown].
     */
    suspend fun readGroups(shown: Set<String>): HomeGroupsRead {
        var result = HomeGroupsRead(emptyList())
        memory.inLine {
            val layouts = memory.dao.storedLayouts().map { codec.readStored(it) }
            val saved = tables.groups.getAllContainers()
            val plan = planGroups(
                layouts = layouts,
                groups = saved.map { it.id }.toSet(),
                shown = shown,
                isRestorePending = backups.isRestorePending()
            )
            val leftovers = if (settings.areLeftoverGroupsErased) emptySet() else plan.leftovers
            settle(layouts, plan, leftovers)
            if (plan.isTidy) settings.areLeftoverGroupsErased = true
            result = HomeGroupsRead(
                groups = tables.groups.getAllContainers(),
                withoutContent = plan.withoutContent,
                erased = saved.filter { it.id in leftovers }
            )
        }.await()
        return result
    }

    private suspend fun settle(layouts: List<StoredLayout>, plan: GroupsPlan, leftovers: Set<String>) {
        if (plan.withoutContent.isEmpty() && plan.toCreate.isEmpty() && leftovers.isEmpty()) return
        val cleaned = layouts.filter { it.source == StoredSource.Saved }
            .map { it.row.copy(itemsJson = codec.encode(it.items.withoutItems(plan.withoutContent))) }
        tables.transaction.run {
            if (plan.withoutContent.isNotEmpty()) memory.dao.saveLayouts(cleaned)
            leftovers.forEach { tables.groups.deleteContainer(it) }
            plan.toCreate.forEach { create(it) }
        }
        if (plan.withoutContent.isEmpty()) return
        // The memory can be ahead of the table: only the groups leave it, whatever else changed stays.
        listOf(false, true).forEach { isLandscape ->
            memory.change(isLandscape) { row ->
                val now = codec.readStored(row)
                if (now.source != StoredSource.Saved) return@change row
                row.copy(itemsJson = codec.encode(now.items.withoutItems(plan.withoutContent)))
            }
        }
        telemetry.logHandledFailure(place = "group_without_content", errorType = "MissingGroup")
    }

    private suspend fun create(id: String) = tables.groups.ensureContainerExists(
        panelId = id,
        position = settings.containerPosition,
        isExpandCell = settings.isContainerExpandCell
    )
}
