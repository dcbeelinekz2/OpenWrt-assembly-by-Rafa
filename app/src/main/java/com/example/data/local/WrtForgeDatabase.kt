package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CachedDeviceEntity::class,
        BuildRecordEntity::class,
        SavedPresetEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class WrtForgeDatabase : RoomDatabase() {
    abstract fun deviceCacheDao(): DeviceCacheDao
    abstract fun buildRecordDao(): BuildRecordDao
    abstract fun savedPresetDao(): SavedPresetDao

    companion object {
        @Volatile
        private var instance: WrtForgeDatabase? = null

        fun getInstance(context: Context): WrtForgeDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    WrtForgeDatabase::class.java,
                    "wrtforge.db",
                ).fallbackToDestructiveMigration(dropAllTables = true).build()
                    .also { instance = it }
            }
    }
}
