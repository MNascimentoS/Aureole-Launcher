package dev.mnascimentos.aureole.core.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import dev.mnascimentos.aureole.core.data.model.AppFolder
import dev.mnascimentos.aureole.core.data.model.FolderDetailsUpdate
import dev.mnascimentos.aureole.core.data.model.FolderEntity
import dev.mnascimentos.aureole.core.data.model.FolderItemEntity
import dev.mnascimentos.aureole.core.data.model.FolderWithItems
import dev.mnascimentos.aureole.core.data.model.encodeWidgetIds

@Dao
interface FolderDao {

    @Transaction
    @Query("SELECT * FROM folders ORDER BY created_at ASC")
    suspend fun getAllFoldersWithItems(): List<FolderWithItems>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFolderEntity(folder: FolderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFolderItems(items: List<FolderItemEntity>)

    @Query("DELETE FROM folder_items WHERE folder_id = :folderId")
    suspend fun deleteFolderItems(folderId: String)

    @Transaction
    suspend fun insertFolder(appFolder: AppFolder) {
        val folderEntity = FolderEntity(
            id = appFolder.id,
            panelId = appFolder.panelId,
            name = appFolder.name,
            color = appFolder.color?.toJson(),
            iconFallback = appFolder.iconPackage,
            icon = appFolder.icon,
            displayAsGrid = appFolder.displayAsGrid,
            iconType = appFolder.iconType,
            emoji = appFolder.emoji,
            widgetIds = encodeWidgetIds(appFolder.widgetIds)
        )
        insertFolderEntity(folderEntity)
        deleteFolderItems(appFolder.id)
        val items = appFolder.appPackageNames.mapIndexed { index, pkg ->
            FolderItemEntity(
                folderId = appFolder.id,
                packageName = pkg,
                itemOrder = index
            )
        }
        insertFolderItems(items)
    }

    /** Saves the name and the look of a folder (icon, kind, emoji and own color); apps and container stay. */
    @Update(entity = FolderEntity::class)
    suspend fun updateFolderDetails(details: FolderDetailsUpdate)

    /** Saves whether a closed folder shows a preview of its apps (and opens as a grid) or its icon (a list). */
    @Query("UPDATE folders SET display_as_grid = :displayAsGrid WHERE id = :folderId")
    suspend fun updateFolderDisplay(folderId: String, displayAsGrid: Boolean)

    /** Saves the widgets of a folder, as [encodeWidgetIds] writes them. */
    @Query("UPDATE folders SET widget_ids = :widgetIds WHERE id = :folderId")
    suspend fun updateFolderWidgets(folderId: String, widgetIds: String)

    /** The saved widgets of a folder ([encodeWidgetIds]), or null when the folder is not saved. */
    @Query("SELECT widget_ids FROM folders WHERE id = :folderId")
    suspend fun getFolderWidgets(folderId: String): String?

    @Query("UPDATE folders SET name = :name WHERE id = :folderId")
    suspend fun renameFolder(folderId: String, name: String)

    @Transaction
    suspend fun updateFolderItems(folderId: String, packageNames: List<String>) {
        deleteFolderItems(folderId)
        val items = packageNames.mapIndexed { index, pkg ->
            FolderItemEntity(
                folderId = folderId,
                packageName = pkg,
                itemOrder = index
            )
        }
        insertFolderItems(items)
    }

    @Query("DELETE FROM folders WHERE id = :folderId")
    suspend fun deleteFolder(folderId: String)
}
