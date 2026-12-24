package com.example.data.repository

import com.example.data.local.BuildRecordDao
import com.example.data.local.BuildRecordEntity
import com.example.data.local.CachedDeviceEntity
import com.example.data.local.DeviceCacheDao
import com.example.data.local.SavedPresetDao
import com.example.data.local.SavedPresetEntity
import com.example.data.local.SettingsDataStore
import com.example.data.local.UserSettings
import com.example.data.model.AppThemeMode
import com.example.data.model.AsuBuildRequest
import com.example.data.model.AsuBuildResponse
import com.example.data.model.BuildImage
import com.example.data.model.BuildRecord
import com.example.data.model.BuildStatus
import com.example.data.model.DeviceProfileDetails
import com.example.data.model.FirmwarePreset
import com.example.data.model.OpenWrtDevice
import com.example.data.model.ServerCheckResult
import com.example.data.remote.OpenWrtApiService
import com.example.data.remote.OpenWrtNetwork
import com.squareup.moshi.Types
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONObject

class OpenWrtRepository(
    private val api: OpenWrtApiService,
    private val deviceCacheDao: DeviceCacheDao,
    private val buildRecordDao: BuildRecordDao,
    private val savedPresetDao: SavedPresetDao,
    private val settingsStore: SettingsDataStore,
) {
    private val stringListAdapter = OpenWrtNetwork.moshi.adapter<List<String>>(
        Types.newParameterizedType(List::class.java, String::class.java)
    )
    private val imageListAdapter = OpenWrtNetwork.moshi.adapter<List<BuildImage>>(
        Types.newParameterizedType(List::class.java, BuildImage::class.java)
    )

    val settings: Flow<UserSettings> = settingsStore.settings

    val buildRecords: Flow<List<BuildRecord>> = buildRecordDao.observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val userPresets: Flow<List<FirmwarePreset>> = savedPresetDao.observeAll().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun updateServerUrls(asuUrl: String, downloadsUrl: String) {
        settingsStore.updateServerUrls(asuUrl, downloadsUrl)
    }

    suspend fun resetServerUrls() = settingsStore.resetServerUrls()

    suspend fun updateThemeMode(mode: AppThemeMode) = settingsStore.updateThemeMode(mode)

    suspend fun clearDeviceCache() = deviceCacheDao.clearAll()

    suspend fun checkServerAndFetchVersions(customAsuUrl: String? = null): ServerCheckResult =
        withContext(Dispatchers.IO) {
            val base = (customAsuUrl ?: settings.first().asuBaseUrl).trim().trimEnd('/')
            runCatching {
                val resp = api.getRawJson("$base/json/v1/latest.json")
                if (resp.isSuccessful) {
                    val body = resp.body()?.string().orEmpty()
                    val parsed = OpenWrtNetwork.parseVersions(body)
                    if (parsed.isNotEmpty()) {
                        return@withContext ServerCheckResult(ok = true, versions = parsed)
                    }
                }
                // Fallback to overview.json on ASU server
                val overviewResp = api.getRawJson("$base/json/v1/overview.json")
                if (!overviewResp.isSuccessful) {
                    return@withContext ServerCheckResult(
                        ok = false,
                        versions = emptyList(),
                        errorMessage = "HTTP ${overviewResp.code()}",
                    )
                }
                val parsed = OpenWrtNetwork.parseVersions(overviewResp.body()?.string().orEmpty())
                if (parsed.isEmpty()) {
                    ServerCheckResult(ok = false, versions = emptyList(), errorMessage = "Пустой список релизов")
                } else {
                    ServerCheckResult(ok = true, versions = parsed)
                }
            }.getOrElse { ex ->
                ServerCheckResult(
                    ok = false,
                    versions = emptyList(),
                    errorMessage = ex.localizedMessage ?: "Нет подключения к серверу",
                )
            }
        }

    suspend fun getCachedDeviceCount(version: String): Int = deviceCacheDao.countByVersion(version)

    suspend fun syncDeviceCatalog(version: String, forceRefresh: Boolean = false): Result<Int> =
        withContext(Dispatchers.IO) {
            runCatching {
                val existing = deviceCacheDao.countByVersion(version)
                if (existing > 0 && !forceRefresh) {
                    return@runCatching existing
                }
                val downloadsBase = settings.first().downloadsBaseUrl
                val url = OpenWrtNetwork.overviewUrl(downloadsBase, version)
                val response = api.getRawJson(url)
                if (!response.isSuccessful) {
                    if (OpenWrtNetwork.isLegacyVersion(version)) {
                        // Archive 19.07.10 may not expose .overview.json; seed verified TL-WR740N ar71xx/tiny profiles
                        val now = System.currentTimeMillis()
                        val legacy = com.example.data.util.PackagePresets.legacyWr740nDevices
                        deviceCacheDao.deleteByVersion(version)
                        deviceCacheDao.insertAll(legacy.map { it.toEntity(now) })
                        return@runCatching legacy.size
                    }
                    error("Не удалось загрузить каталог (HTTP ${response.code()})")
                }
                val raw = response.body()?.string().orEmpty()
                val devices = OpenWrtNetwork.parseOverviewDevices(raw, version)
                if (devices.isEmpty()) {
                    if (OpenWrtNetwork.isLegacyVersion(version)) {
                        val now = System.currentTimeMillis()
                        val legacy = com.example.data.util.PackagePresets.legacyWr740nDevices
                        deviceCacheDao.deleteByVersion(version)
                        deviceCacheDao.insertAll(legacy.map { it.toEntity(now) })
                        return@runCatching legacy.size
                    }
                    error("Сервер вернул пустой каталог для $version")
                }
                val now = System.currentTimeMillis()
                deviceCacheDao.deleteByVersion(version)
                deviceCacheDao.insertAll(devices.map { it.toEntity(now) })
                devices.size
            }
        }

    suspend fun searchDevices(version: String, query: String): List<OpenWrtDevice> =
        withContext(Dispatchers.IO) {
            val cleaned = query.trim()
            val entities = if (cleaned.isEmpty()) {
                deviceCacheDao.getByVersion(version).take(120)
            } else {
                deviceCacheDao.searchByVersion(version, cleaned)
            }
            entities.map { it.toDomain() }
        }

    suspend fun fetchProfileDetails(device: OpenWrtDevice): Result<DeviceProfileDetails> =
        withContext(Dispatchers.IO) {
            runCatching {
                val downloadsBase = settings.first().downloadsBaseUrl
                val url = OpenWrtNetwork.profilesUrl(
                    downloadsBase = downloadsBase,
                    version = device.version,
                    target = device.target,
                    subtarget = device.subtarget,
                )
                val resp = api.getRawJson(url)
                if (!resp.isSuccessful) {
                    error("HTTP ${resp.code()} при загрузке профиля")
                }
                OpenWrtNetwork.parseProfileDetails(resp.body()?.string().orEmpty(), device.profileId)
            }
        }

    suspend fun resolveDirectArchiveImageUrl(device: OpenWrtDevice, imageName: String): String {
        val downloadsBase = settings.first().downloadsBaseUrl
        return OpenWrtNetwork.targetImageUrl(
            version = device.version,
            target = device.target,
            subtarget = device.subtarget,
            imageName = imageName,
            downloadsBase = downloadsBase,
        )
    }

    suspend fun resolveImageBuilderUrl(device: OpenWrtDevice): String {
        val downloadsBase = settings.first().downloadsBaseUrl
        return OpenWrtNetwork.imageBuilderTarUrl(
            version = device.version,
            target = device.target,
            subtarget = device.subtarget,
            downloadsBase = downloadsBase,
        )
    }

    suspend fun submitBuild(
        device: OpenWrtDevice,
        packages: List<String>,
        diffPackages: Boolean,
        filesystem: String?,
        rootfsSizeMb: Int?,
        uciDefaults: String?,
    ): Result<BuildRecord> = withContext(Dispatchers.IO) {
        runCatching {
            val currentSettings = settings.first()
            val base = currentSettings.asuBaseUrl.trimEnd('/')
            val sanitizedUci = uciDefaults?.trim()?.takeIf { it.isNotEmpty() }
            val req = AsuBuildRequest(
                distro = "openwrt",
                version = device.version,
                target = device.target,
                subtarget = device.subtarget,
                profile = device.profileId,
                packages = packages.map { it.trim() }.filter { it.isNotEmpty() }.distinct(),
                diffPackages = diffPackages,
                filesystem = filesystem?.takeIf { it.isNotBlank() },
                rootfsSize = rootfsSizeMb?.takeIf { it > 0 },
                uciDefaults = sanitizedUci,
            )
            val response = api.submitBuild("$base/api/v1/build", req)
            val body = response.body()
            if (!response.isSuccessful && response.code() != 202) {
                val errorText = response.errorBody()?.string().orEmpty()
                val detail = extractErrorDetail(errorText).ifBlank { "HTTP ${response.code()}" }
                error("Сервер отклонил сборку: $detail")
            }
            if (body == null) {
                error("Пустой ответ от сервера ASU")
            }
            val hash = body.requestHash?.takeIf { it.isNotBlank() }
                ?: error("Сервер не вернул request_hash")

            val record = mapResponseToRecord(
                hash = hash,
                httpCode = response.code(),
                response = body,
                device = device,
                serverBaseUrl = base,
                packages = req.packages,
                filesystem = req.filesystem,
                rootfsSize = req.rootfsSize,
                uciDefaults = req.uciDefaults,
                existingCreatedAt = System.currentTimeMillis(),
            )
            buildRecordDao.upsert(record.toEntity())
            record
        }
    }

    suspend fun pollBuildStatus(requestHash: String): Result<BuildRecord> =
        withContext(Dispatchers.IO) {
            runCatching {
                val existing = buildRecordDao.getByHash(requestHash)?.toDomain()
                    ?: error("Сборка не найдена в истории")
                val base = existing.serverBaseUrl.trimEnd('/')
                val response = api.getBuildStatus("$base/api/v1/build/$requestHash")
                val body = response.body()

                val updated = if (response.isSuccessful || response.code() == 202) {
                    if (body == null) {
                        existing.copy(updatedAt = System.currentTimeMillis())
                    } else {
                        val status = when {
                            response.code() == 200 && !body.images.isNullOrEmpty() -> BuildStatus.DONE
                            response.code() == 202 -> BuildStatus.fromRaw(body.detail)
                            else -> BuildStatus.fromRaw(body.detail)
                        }
                        val logs = combineLogs(body.stdout, body.stderr, body.detail)
                        existing.copy(
                            status = status,
                            queuePosition = body.queuePosition ?: 0,
                            detail = body.detail ?: existing.detail,
                            binDir = body.binDir ?: existing.binDir,
                            images = body.images ?: existing.images,
                            buildLogs = logs.ifBlank { existing.buildLogs },
                            buildCommand = body.buildCmd?.joinToString(" ").orEmpty()
                                .ifBlank { existing.buildCommand },
                            updatedAt = System.currentTimeMillis(),
                        )
                    }
                } else {
                    val errText = extractErrorDetail(response.errorBody()?.string().orEmpty())
                    existing.copy(
                        status = BuildStatus.FAILED,
                        detail = errText.ifBlank { "HTTP ${response.code()}" },
                        buildLogs = buildString {
                            if (existing.buildLogs.isNotBlank()) appendLine(existing.buildLogs)
                            append("Ошибка HTTP ${response.code()}: $errText")
                        },
                        updatedAt = System.currentTimeMillis(),
                    )
                }
                buildRecordDao.upsert(updated.toEntity())
                updated
            }
        }

    suspend fun deleteBuildRecord(requestHash: String) = buildRecordDao.deleteByHash(requestHash)

    suspend fun savePreset(
        name: String,
        description: String,
        addedPackages: List<String>,
        removedPackages: List<String>,
        uciDefaults: String,
        filesystem: String?,
        rootfsSize: Int?,
    ) {
        savedPresetDao.insert(
            SavedPresetEntity(
                name = name.trim(),
                description = description.trim(),
                addedPackagesJson = stringListAdapter.toJson(addedPackages.distinct()),
                removedPackagesJson = stringListAdapter.toJson(removedPackages.distinct()),
                uciDefaults = uciDefaults.trim(),
                filesystem = filesystem?.takeIf { it.isNotBlank() },
                rootfsSize = rootfsSize?.takeIf { it > 0 },
                createdAt = System.currentTimeMillis(),
            )
        )
    }

    suspend fun deletePreset(id: Long) = savedPresetDao.deleteById(id)

    private fun mapResponseToRecord(
        hash: String,
        httpCode: Int,
        response: AsuBuildResponse,
        device: OpenWrtDevice,
        serverBaseUrl: String,
        packages: List<String>,
        filesystem: String?,
        rootfsSize: Int?,
        uciDefaults: String?,
        existingCreatedAt: Long,
    ): BuildRecord {
        val status = when {
            httpCode == 200 && !response.images.isNullOrEmpty() -> BuildStatus.DONE
            httpCode == 202 -> BuildStatus.fromRaw(response.detail)
            response.status == 200 && !response.images.isNullOrEmpty() -> BuildStatus.DONE
            else -> BuildStatus.fromRaw(response.detail)
        }
        return BuildRecord(
            requestHash = hash,
            version = device.version,
            target = device.target,
            subtarget = device.subtarget,
            profileId = device.profileId,
            deviceTitle = device.title,
            status = status,
            queuePosition = response.queuePosition ?: 0,
            detail = response.detail ?: if (status == BuildStatus.DONE) "Готово" else "В очереди",
            binDir = response.binDir,
            serverBaseUrl = serverBaseUrl,
            packages = packages,
            filesystem = filesystem,
            rootfsSize = rootfsSize,
            uciDefaults = uciDefaults,
            images = response.images.orEmpty(),
            buildLogs = combineLogs(response.stdout, response.stderr, response.detail),
            buildCommand = response.buildCmd?.joinToString(" ").orEmpty(),
            createdAt = existingCreatedAt,
            updatedAt = System.currentTimeMillis(),
        )
    }

    private fun combineLogs(stdout: String?, stderr: String?, detail: String?): String {
        val parts = mutableListOf<String>()
        if (!detail.isNullOrBlank()) parts.add("[STATUS] $detail")
        if (!stdout.isNullOrBlank()) parts.add(stdout.trim())
        if (!stderr.isNullOrBlank()) parts.add("[STDERR]\n${stderr.trim()}")
        return parts.joinToString("\n\n")
    }

    private fun extractErrorDetail(raw: String): String {
        if (raw.isBlank()) return ""
        return runCatching {
            val obj = JSONObject(raw)
            obj.opt("detail")?.toString().orEmpty()
        }.getOrDefault(raw.take(240))
    }

    private fun OpenWrtDevice.toEntity(now: Long) = CachedDeviceEntity(
        uniqueKey = uniqueKey,
        version = version,
        profileId = profileId,
        title = title,
        vendor = vendor,
        model = model,
        target = target,
        subtarget = subtarget,
        cachedAt = now,
    )

    private fun CachedDeviceEntity.toDomain() = OpenWrtDevice(
        profileId = profileId,
        title = title,
        vendor = vendor,
        model = model,
        target = target,
        subtarget = subtarget,
        version = version,
    )

    private fun BuildRecord.toEntity() = BuildRecordEntity(
        requestHash = requestHash,
        version = version,
        target = target,
        subtarget = subtarget,
        profileId = profileId,
        deviceTitle = deviceTitle,
        status = status.raw,
        queuePosition = queuePosition,
        detail = detail,
        binDir = binDir,
        serverBaseUrl = serverBaseUrl,
        packagesJson = stringListAdapter.toJson(packages),
        filesystem = filesystem,
        rootfsSize = rootfsSize,
        uciDefaults = uciDefaults,
        imagesJson = imageListAdapter.toJson(images),
        buildLogs = buildLogs,
        buildCommand = buildCommand,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )

    private fun BuildRecordEntity.toDomain() = BuildRecord(
        requestHash = requestHash,
        version = version,
        target = target,
        subtarget = subtarget,
        profileId = profileId,
        deviceTitle = deviceTitle,
        status = BuildStatus.fromRaw(status),
        queuePosition = queuePosition,
        detail = detail,
        binDir = binDir,
        serverBaseUrl = serverBaseUrl,
        packages = runCatching { stringListAdapter.fromJson(packagesJson).orEmpty() }.getOrDefault(emptyList()),
        filesystem = filesystem,
        rootfsSize = rootfsSize,
        uciDefaults = uciDefaults,
        images = runCatching { imageListAdapter.fromJson(imagesJson).orEmpty() }.getOrDefault(emptyList()),
        buildLogs = buildLogs,
        buildCommand = buildCommand,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )

    private fun SavedPresetEntity.toDomain() = FirmwarePreset(
        id = id,
        name = name,
        description = description,
        addedPackages = runCatching { stringListAdapter.fromJson(addedPackagesJson).orEmpty() }.getOrDefault(emptyList()),
        removedPackages = runCatching { stringListAdapter.fromJson(removedPackagesJson).orEmpty() }.getOrDefault(emptyList()),
        uciDefaults = uciDefaults,
        filesystem = filesystem,
        rootfsSize = rootfsSize,
        isBuiltIn = false,
        iconKey = "custom",
    )
}
