package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DeviceCacheDao {
    @Query("SELECT COUNT(*) FROM cached_devices WHERE version = :version")
    suspend fun countByVersion(version: String): Int

    @Query("SELECT * FROM cached_devices WHERE version = :version ORDER BY title ASC")
    suspend fun getByVersion(version: String): List<CachedDeviceEntity>

    @Query(
        "SELECT * FROM cached_devices WHERE version = :version AND (" +
            "title LIKE '%' || :query || '%' OR " +
            "target LIKE '%' || :query || '%' OR " +
            "subtarget LIKE '%' || :query || '%' OR " +
            "profileId LIKE '%' || :query || '%') " +
            "ORDER BY title ASC LIMIT 120"
    )
    suspend fun searchByVersion(version: String, query: String): List<CachedDeviceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(devices: List<CachedDeviceEntity>)

    @Query("DELETE FROM cached_devices WHERE version = :version")
    suspend fun deleteByVersion(version: String)

    @Query("DELETE FROM cached_devices")
    suspend fun clearAll()
}

@Dao
interface BuildRecordDao {
    @Query("SELECT * FROM build_records ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<BuildRecordEntity>>

    @Query("SELECT * FROM build_records WHERE requestHash = :hash LIMIT 1")
    suspend fun getByHash(hash: String): BuildRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(record: BuildRecordEntity)

    @Query("DELETE FROM build_records WHERE requestHash = :hash")
    suspend fun deleteByHash(hash: String)
}

@Dao
interface SavedPresetDao {
    @Query("SELECT * FROM saved_presets ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<SavedPresetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(preset: SavedPresetEntity): Long

    @Query("DELETE FROM saved_presets WHERE id = :id")
    suspend fun deleteById(id: Long)
}
