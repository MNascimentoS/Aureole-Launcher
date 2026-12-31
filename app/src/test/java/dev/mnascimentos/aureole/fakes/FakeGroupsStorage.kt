package dev.mnascimentos.aureole.fakes

import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.ContainerModel
import dev.mnascimentos.aureole.core.data.model.FolderDetails
import dev.mnascimentos.aureole.core.data.model.withDetails
import dev.mnascimentos.aureole.core.data.repository.ContainerStorage
import dev.mnascimentos.aureole.core.data.repository.FavoritesStorage
import dev.mnascimentos.aureole.core.data.repository.FolderStorage
import dev.mnascimentos.aureole.core.data.repository.GroupPrefs

/** Thrown by a fake write that was told to fail, as a database that refuses the write. */
class RefusedWrite : RuntimeException("refused")

/** The saved folders in memory; [failWrites] makes every write throw [RefusedWrite]. */
class FakeFolderStorage(var failWrites: Boolean = false) : FolderStorage {
    val folders = mutableListOf<AppFolder>()

    override suspend fun getFolders(): List<AppFolder> = folders.toList()

    override suspend fun addFolder(folder: AppFolder) = write { folders += folder }

    override suspend fun updateFolderDetails(folderId: String, details: FolderDetails) =
        change(folderId) { it.withDetails(details) }

    override suspend fun updateFolderApps(folderId: String, packageNames: List<String>) =
        change(folderId) { it.copy(appPackageNames = packageNames) }

    override suspend fun updateFolderWidgets(folderId: String, widgetIds: List<Int>) =
        change(folderId) { it.copy(widgetIds = widgetIds) }

    override suspend fun deleteFolder(folderId: String) = write { folders.removeAll { it.id == folderId } }

    /** The saved folder [id]. */
    fun folder(id: String): AppFolder? = folders.find { it.id == id }

    private fun change(folderId: String, transform: (AppFolder) -> AppFolder) = write {
        val index = folders.indexOfFirst { it.id == folderId }
        if (index >= 0) folders[index] = transform(folders[index])
    }

    internal fun write(block: () -> Unit) {
        if (failWrites) throw RefusedWrite()
        block()
    }
}

/** The saved groups in memory; their folders live in [folderStorage], as in the database. */
class FakeContainerStorage(
    private val folderStorage: FakeFolderStorage,
    var failWrites: Boolean = false,
) : ContainerStorage {
    val containers = linkedMapOf<String, ContainerModel>()
    val deleted = mutableListOf<String>()

    override suspend fun getAllContainers(): List<ContainerModel> = containers.values.map(::withFolders)

    override suspend fun getContainer(panelId: String): ContainerModel? = containers[panelId]?.let(::withFolders)

    override suspend fun ensureContainer(panelId: String, position: String, isExpandCell: Boolean): ContainerModel {
        val existing = containers[panelId]
        if (existing != null) return withFolders(existing)
        val created = ContainerModel(id = panelId, position = position, isExpandCell = isExpandCell)
        containers[panelId] = created
        return created
    }

    override suspend fun saveContainer(panel: ContainerModel) = write { containers[panel.id] = panel }

    override suspend fun deleteContainer(panelId: String) = write {
        containers.remove(panelId)
        deleted += panelId
        folderStorage.folders.removeAll { it.panelId == panelId }
    }

    override suspend fun addFolderToPanel(panelId: String, folder: AppFolder) = write {
        if (panelId !in containers) containers[panelId] = ContainerModel(id = panelId)
        folderStorage.folders += folder.copy(panelId = panelId)
    }

    private fun withFolders(model: ContainerModel) =
        model.copy(folders = folderStorage.folders.filter { it.panelId == model.id })

    private fun write(block: () -> Unit) {
        if (failWrites) throw RefusedWrite()
        block()
    }
}

/** The saved favorites in memory; [failWrites] makes the saves throw [RefusedWrite]. */
class FakeFavoritesStorage(
    override var legacyFavorites: List<String> = emptyList(),
    var failWrites: Boolean = false,
) : FavoritesStorage {
    val lists = mutableMapOf<String, List<String>>()
    val deleted = mutableListOf<String>()

    override suspend fun updateContainerFavorites(containerId: String, packageNames: List<String>) {
        if (failWrites) throw RefusedWrite()
        lists[containerId] = packageNames
    }

    override suspend fun deleteFavorites(containerId: String) {
        lists.remove(containerId)
        deleted += containerId
    }
}

/** The group settings in memory. */
class FakeGroupPrefs(
    override val containerPosition: String = "Center",
    override val isContainerExpandCell: Boolean = true,
    override var isContainerTipsSeen: Boolean = false,
) : GroupPrefs
