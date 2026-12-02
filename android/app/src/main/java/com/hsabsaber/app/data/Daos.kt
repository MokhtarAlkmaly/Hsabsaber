package com.hsabsaber.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemDao {
    @Query("SELECT * FROM items WHERE deleted = 0 ORDER BY date DESC, updatedAt DESC")
    fun observeAll(): Flow<List<ItemEntity>>

    @Query("SELECT * FROM items WHERE dirty = 1")
    suspend fun getDirty(): List<ItemEntity>

    @Query("SELECT * FROM items WHERE deleted = 0")
    suspend fun getAllForExport(): List<ItemEntity>

    @Query("SELECT * FROM items WHERE id = :id")
    suspend fun getById(id: String): ItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ItemEntity)

    @Query("UPDATE items SET dirty = 0 WHERE id IN (:ids)")
    suspend fun clearDirty(ids: List<String>)

    @Query("DELETE FROM items WHERE deleted = 1")
    suspend fun purgeDeleted()

    @Query("DELETE FROM items")
    suspend fun clearAll()
}

@Dao
interface CompareDao {
    @Query("SELECT * FROM compare_options WHERE deleted = 0 ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<CompareEntity>>

    @Query("SELECT * FROM compare_options WHERE dirty = 1")
    suspend fun getDirty(): List<CompareEntity>

    @Query("SELECT * FROM compare_options WHERE deleted = 0")
    suspend fun getAllForExport(): List<CompareEntity>

    @Query("SELECT * FROM compare_options WHERE id = :id")
    suspend fun getById(id: String): CompareEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: CompareEntity)

    @Query("UPDATE compare_options SET dirty = 0 WHERE id IN (:ids)")
    suspend fun clearDirty(ids: List<String>)

    @Query("DELETE FROM compare_options WHERE deleted = 1")
    suspend fun purgeDeleted()

    @Query("DELETE FROM compare_options")
    suspend fun clearAll()
}
