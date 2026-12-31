package dev.mnascimentos.aureole.fakes

import android.content.Context
import androidx.room.withTransaction
import dev.mnascimentos.aureole.core.data.backup.BackupWidgetIds
import dev.mnascimentos.aureole.core.data.db.AppDatabase
import dev.mnascimentos.aureole.core.data.model.ContainerModel
import dev.mnascimentos.aureole.core.data.repository.ContainerRepository
import dev.mnascimentos.aureole.core.data.repository.FavoriteContainerRepository
import dev.mnascimentos.aureole.core.data.repository.GridRepository
import dev.mnascimentos.aureole.core.data.repository.HomeChange
import dev.mnascimentos.aureole.core.data.repository.HomeGroupsRead
import dev.mnascimentos.aureole.core.data.repository.HomeStateRepository
import dev.mnascimentos.aureole.core.data.repository.HomeStateStorage
import dev.mnascimentos.aureole.core.data.repository.HomeTables
import dev.mnascimentos.aureole.core.data.repository.HomeTransaction
import dev.mnascimentos.aureole.core.data.repository.SettingsRepository
import dev.mnascimentos.aureole.feature.home.extensions.HomeSaves

/**
 * What the areas save together, over the fake storages: the layouts change at once and the rest through [saves], as
 * in the home. Every change is recorded; [withoutContent] and [erased] are what a read of the groups settles.
 */
class FakeHomeState(
    private val grid: FakeGridStorage,
    private val containers: FakeContainerStorage,
    private val favorites: FakeFavoritesStorage,
    private val saves: HomeSaves,
) : HomeStateStorage {
    val changes = mutableListOf<HomeChange>()
    val shownOnReads = mutableListOf<Set<String>>()
    var withoutContent: Set<String> = emptySet()
    var erased: List<ContainerModel> = emptyList()

    override fun save(
        place: String,
        change: HomeChange,
        onFailed: suspend () -> Unit,
        onSaved: suspend () -> Unit
    ) {
        if (change.isEmpty) return
        changes += change
        change.portrait?.let { grid.saveGridItems(it, isLandscape = false) }
        change.landscape?.let { grid.saveGridItems(it, isLandscape = true) }
        saves.saveOrOfferRetry(place = place, onFailed = onFailed, onSaved = onSaved) { writeRows(change) }
    }

    private suspend fun writeRows(change: HomeChange) {
        change.deletedGroups.forEach { containers.deleteContainer(it) }
        change.savedGroups.forEach { containers.saveContainer(it) }
        change.restoredGroups.filter { it.id !in containers.containers }.forEach { containers.saveContainer(it) }
        change.newGroups.forEach { containers.ensureContainer(it, position = "Center", isExpandCell = true) }
        change.deletedFavorites.forEach { favorites.deleteFavorites(it) }
        change.savedFavorites.forEach { (id, apps) -> favorites.updateContainerFavorites(id, apps) }
    }

    override suspend fun readGroups(shown: Set<String>): HomeGroupsRead {
        shownOnReads += shown
        return HomeGroupsRead(containers.getAllContainers(), withoutContent, erased)
    }
}

/** The real home state over [grid] and the database of the app, for a test that builds a view model. */
fun homeStateRepository(context: Context, grid: GridRepository, settings: SettingsRepository): HomeStateRepository =
    HomeStateRepository(
        grid = grid,
        tables = HomeTables(
            groups = ContainerRepository(context),
            favorites = FavoriteContainerRepository(context, settings),
            transaction = HomeTransaction { block -> AppDatabase.getInstance(context).withTransaction { block() } }
        ),
        settings = settings.groups,
        backups = BackupWidgetIds.None,
        telemetry = FakeTelemetry()
    )
