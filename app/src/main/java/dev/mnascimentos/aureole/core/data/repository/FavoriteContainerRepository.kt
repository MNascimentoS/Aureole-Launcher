package dev.mnascimentos.aureole.core.data.repository

import android.content.Context
import dev.mnascimentos.aureole.core.data.db.AppDatabase
import dev.mnascimentos.aureole.core.data.db.FavoriteContainerDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class FavoriteContainerRepository(
    private val favoriteContainerDao: FavoriteContainerDao,
    private val settingsRepository: SettingsRepository,
) {
    constructor(context: Context, settingsRepository: SettingsRepository) : this(
        AppDatabase.getInstance(context).favoriteContainerDao(),
        settingsRepository
    )

    suspend fun getFavoritesForContainer(containerId: String): List<String> = withContext(Dispatchers.IO) {
        val items = favoriteContainerDao.getFavoriteItemsForContainer(containerId)
        if (items.isEmpty()) {
            val legacyFavorites = settingsRepository.groups.favoriteAppPackages
            if (legacyFavorites.isNotEmpty()) {
                favoriteContainerDao.updateContainerItems(containerId, legacyFavorites)
                return@withContext legacyFavorites
            }
        }
        items
    }

    suspend fun getAllContainerFavorites(): Map<String, List<String>> = withContext(Dispatchers.IO) {
        val containers = favoriteContainerDao.getAllFavoriteContainers()
        val result = mutableMapOf<String, List<String>>()
        for (container in containers) {
            val items = favoriteContainerDao.getFavoriteItemsForContainer(container.id)
            result[container.id] = items
        }

        if (result.isEmpty()) {
            val legacyFavorites = settingsRepository.groups.favoriteAppPackages
            if (legacyFavorites.isNotEmpty()) {
                val defaultId = DEFAULT_CONTAINER_ID
                favoriteContainerDao.updateContainerItems(defaultId, legacyFavorites)
                return@withContext mapOf(defaultId to legacyFavorites)
            }
        }
        result
    }

    suspend fun updateContainerFavorites(containerId: String, packageNames: List<String>) = withContext(
        Dispatchers.IO
    ) {
        favoriteContainerDao.updateContainerItems(containerId, packageNames)
    }

    /**
     * The removed "show all apps on Home" switch was on: an empty favorites list now means "show all", so the saved
     * favorites (the legacy list and every container's) are cleared once to keep what the user saw.
     */
    suspend fun migrateLegacyShowAllApps() {
        if (!settingsRepository.groups.consumeLegacyShowAllApps()) return
        settingsRepository.groups.favoriteAppPackages = emptyList()
        clearAllFavorites()
    }

    /** Empties the favorites of every container (an empty list shows all apps). */
    suspend fun clearAllFavorites() = withContext(Dispatchers.IO) {
        favoriteContainerDao.getAllFavoriteContainers().forEach { container ->
            favoriteContainerDao.updateContainerItems(container.id, emptyList())
        }
    }

    suspend fun deleteContainer(containerId: String) = withContext(Dispatchers.IO) {
        favoriteContainerDao.deleteFavoriteContainer(containerId)
    }

    /** Deletes the favorites of every list. */
    suspend fun deleteAllContainers() = withContext(Dispatchers.IO) {
        favoriteContainerDao.deleteAllFavoriteContainers()
    }

    companion object {
        const val DEFAULT_CONTAINER_ID = "default_favorites"
    }
}
