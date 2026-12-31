package dev.mnascimentos.aureole.core.data.repository

import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.ContainerModel
import dev.mnascimentos.aureole.core.data.model.FolderDetails

/** What the groups area of the home reads and writes of the app groups ([ContainerRepository]). */
interface ContainerStorage {
    /** Every saved group, with its items and folders. */
    suspend fun getAllContainers(): List<ContainerModel>

    /** The group [panelId], or null when it was never saved. */
    suspend fun getContainer(panelId: String): ContainerModel?

    /** The group [panelId], created with [position] and [isExpandCell] when it does not exist yet. */
    suspend fun ensureContainer(panelId: String, position: String, isExpandCell: Boolean): ContainerModel

    /** Saves [panel] with its items and folders. */
    suspend fun saveContainer(panel: ContainerModel)

    /** Erases the group [panelId] and its folders. */
    suspend fun deleteContainer(panelId: String)

    /** Saves [folder] inside the group [panelId], as its last item. */
    suspend fun addFolderToPanel(panelId: String, folder: AppFolder)
}

/** What the groups area of the home reads and writes of the folders ([FolderRepository]). */
interface FolderStorage {
    /** Every saved folder. */
    suspend fun getFolders(): List<AppFolder>

    /** Saves [folder] on its own (outside a group). */
    suspend fun addFolder(folder: AppFolder)

    /** Saves the name, icon and look of the folder [folderId]. */
    suspend fun updateFolderDetails(folderId: String, details: FolderDetails)

    /** Saves [packageNames] as the apps of the folder [folderId], in that order. */
    suspend fun updateFolderApps(folderId: String, packageNames: List<String>)

    /** Saves [widgetIds] as the widgets of the folder [folderId], in carousel order. */
    suspend fun updateFolderWidgets(folderId: String, widgetIds: List<Int>)

    /** Erases the folder [folderId]. */
    suspend fun deleteFolder(folderId: String)
}

/** What the groups area of the home reads and writes of the favorites ([FavoriteContainerRepository]). */
interface FavoritesStorage {
    /** The legacy favorites list, followed by the list `default_favorites`. */
    var legacyFavorites: List<String>

    /** Saves [packageNames] as the favorites of the list [containerId]. */
    suspend fun updateContainerFavorites(containerId: String, packageNames: List<String>)

    /** Erases the saved favorites of the list [containerId]. */
    suspend fun deleteFavorites(containerId: String)
}

/** The settings of the groups the groups area of the home reads and writes ([GroupSettings]). */
interface GroupPrefs {
    /** Where the items of a new group sit. */
    val containerPosition: String

    /** Whether a new group fills its cell. */
    val isContainerExpandCell: Boolean

    /** Whether the tips of the first group were seen. */
    var isContainerTipsSeen: Boolean
}
