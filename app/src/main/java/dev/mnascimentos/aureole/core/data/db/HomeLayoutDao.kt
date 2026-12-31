package dev.mnascimentos.aureole.core.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
interface HomeLayoutDao {

    @Query("SELECT * FROM home_layouts")
    suspend fun getLayouts(): List<HomeLayoutEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveLayouts(layouts: List<HomeLayoutEntity>)

    /**
     * Writes [layouts] only when no layout is stored yet, so a layout already here is never overwritten by an older
     * one. The rows are read back before the transaction ends: if they differ, it throws and nothing is kept.
     */
    @Transaction
    suspend fun importLayouts(layouts: List<HomeLayoutEntity>) {
        if (getLayouts().isNotEmpty()) return
        saveLayouts(layouts)
        check(getLayouts().toSet() == layouts.toSet()) { "The imported layouts were not stored as they were" }
    }
}
