package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_devices")
data class CachedDeviceEntity(
    @PrimaryKey val uniqueKey: String,
    val version: String,
    val profileId: String,
    val title: String,
    val vendor: String,
    val model: String,
    val target: String,
    val subtarget: String,
    val cachedAt: Long,
)

@Entity(tableName = "build_records")
data class BuildRecordEntity(
    @PrimaryKey val requestHash: String,
    val version: String,
    val target: String,
    val subtarget: String,
    val profileId: String,
    val deviceTitle: String,
    val status: String,
    val queuePosition: Int,
    val detail: String,
    val binDir: String?,
    val serverBaseUrl: String,
    val packagesJson: String,
    val filesystem: String?,
    val rootfsSize: Int?,
    val uciDefaults: String?,
    val imagesJson: String,
    val buildLogs: String,
    val buildCommand: String,
    val createdAt: Long,
    val updatedAt: Long,
)

@Entity(tableName = "saved_presets")
data class SavedPresetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String,
    val addedPackagesJson: String,
    val removedPackagesJson: String,
    val uciDefaults: String,
    val filesystem: String?,
    val rootfsSize: Int?,
    val createdAt: Long,
)
