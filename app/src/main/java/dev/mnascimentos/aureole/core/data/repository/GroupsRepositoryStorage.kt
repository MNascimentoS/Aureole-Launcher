package dev.mnascimentos.aureole.core.data.repository

import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.ContainerModel
import dev.mnascimentos.aureole.core.data.model.FolderDetails

// The ports of the groups area over the real repositories, which stay as they are: classes of their own, so the
// repositories keep their defaults and their room for functions.

/** [ContainerStorage] over the real [repository]. */
class ContainerRepositoryStorage(private val repository: ContainerRepository) : ContainerStorage {
    override suspend fun getAllContainers(): List<ContainerModel> = repository.getAllContainers()

    override suspend fun getContainer(panelId: String): ContainerModel? = repository.getContainer(panelId)

    override suspend fun ensureContainer(panelId: String, position: String, isExpandCell: Boolean): ContainerModel =
        repository.ensureContainerExists(panelId = panelId, position = position, isExpandCell = isExpandCell)

    override suspend fun saveContainer(panel: ContainerModel) {
        repository.saveContainer(panel)
    }

    override suspend fun deleteContainer(panelId: String) {
        repository.deleteContainer(panelId)
    }

    override suspend fun addFolderToPanel(panelId: String, folder: AppFolder) {
        repository.addFolderToPanel(panelId, folder)
    }
}

/** [FolderStorage] over the real [repository]. */
class FolderRepositoryStorage(private val repository: FolderRepository) : FolderStorage {
    override suspend fun getFolders(): List<AppFolder> = repository.getFolders()

    override suspend fun addFolder(folder: AppFolder) {
        repository.addFolder(folder)
    }

    override suspend fun updateFolderDetails(folderId: String, details: FolderDetails) {
        repository.updateFolderDetails(folderId, details)
    }

    override suspend fun updateFolderApps(folderId: String, packageNames: List<String>) {
        repository.updateFolderApps(folderId, packageNames)
    }

    override suspend fun updateFolderWidgets(folderId: String, widgetIds: List<Int>) {
        repository.updateFolderWidgets(folderId, widgetIds)
    }

    override suspend fun deleteFolder(folderId: String) {
        repository.deleteFolder(folderId)
    }
}

/** [FavoritesStorage] over the real [repository] and the legacy list of [settings]. */
class FavoritesRepositoryStorage(
    private val repository: FavoriteContainerRepository,
    private val settings: GroupSettings,
) : FavoritesStorage {
    override var legacyFavorites: List<String>
        get() = settings.favoriteAppPackages
        set(value) {
            settings.favoriteAppPackages = value
        }

    override suspend fun updateContainerFavorites(containerId: String, packageNames: List<String>) {
        repository.updateContainerFavorites(containerId, packageNames)
    }

    override suspend fun deleteFavorites(containerId: String) {
        repository.deleteContainer(containerId)
    }
}

/** [GroupPrefs] over the real [settings]. */
class GroupSettingsPrefs(private val settings: GroupSettings) : GroupPrefs {
    override val containerPosition: String
        get() = settings.containerPosition

    override val isContainerExpandCell: Boolean
        get() = settings.isContainerExpandCell

    override var isContainerTipsSeen: Boolean
        get() = settings.isContainerTipsSeen
        set(value) {
            settings.isContainerTipsSeen = value
        }
}
