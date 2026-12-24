package com.example.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

enum class AppThemeMode(val id: String) {
    SYSTEM("system"),
    DARK("dark"),
    LIGHT("light");

    companion object {
        fun fromId(id: String?): AppThemeMode = entries.firstOrNull { it.id == id } ?: DARK
    }
}

enum class BuildStatus(val raw: String) {
    QUEUED("queued"),
    BUILDING("started"),
    DONE("done"),
    FAILED("failed");

    val isActive: Boolean
        get() = this == QUEUED || this == BUILDING

    companion object {
        fun fromRaw(raw: String?): BuildStatus = when (raw?.lowercase()) {
            "queued", "pending", "enqueued" -> QUEUED
            "started", "building", "running" -> BUILDING
            "done", "finished", "success" -> DONE
            else -> FAILED
        }
    }
}

data class OpenWrtDevice(
    val profileId: String,
    val title: String,
    val vendor: String,
    val model: String,
    val target: String,
    val subtarget: String,
    val version: String,
    val flashMb: Int = 0,
    val ramMb: Int = 0,
) {
    val fullTarget: String get() = "$target/$subtarget"
    val uniqueKey: String get() = "$version|$target|$subtarget|$profileId"
    val memoryBadge: String?
        get() = if (flashMb > 0 && ramMb > 0) "$flashMb/$ramMb МБ" else null
}

data class DeviceProfileDetails(
    val profileId: String,
    val archPackages: String,
    val defaultPackages: List<String>,
    val supportedFilesystems: List<String>,
    val titles: List<String>,
    val sourceDateEpoch: Long? = null,
    val versionNumber: String? = null,
    val versionCode: String? = null,
    val imagePrefix: String? = null,
    val archiveImages: List<BuildImage> = emptyList(),
)

data class FlashEstimate(
    val estimatedKb: Int,
    val limitKb: Int = 3968, // ~3.88 MB usable firmware partition on 4 MB flash
) {
    val fraction: Float get() = (estimatedKb.toFloat() / limitKb.toFloat()).coerceIn(0f, 1.35f)
    val isOverLimit: Boolean get() = estimatedKb > limitKb
    val isTight: Boolean get() = estimatedKb in (limitKb - 350)..limitKb
}

data class DebloatGroup(
    val id: String,
    val title: String,
    val description: String,
    val packagesToRemove: List<String>,
    val approxSavedKb: Int,
    val warning: String? = null,
    val disabledServices: List<String> = emptyList(),
)

data class SourceBuildTweaks(
    val enableZramSwap: Boolean = false,
    val enableProcdZramTmpfs: Boolean = false,
    val replaceViWithNano: Boolean = false,
    val disableSysLog: Boolean = false,
    val wifiAutoOnMacSsid: Boolean = false,
    val unlockUBootWrite: Boolean = false,
    val squashfsBlock256: Boolean = false,
    val squashfsFragCache1: Boolean = false,
    val stripKernelCrashlog: Boolean = false,
    val stripKernelKallsyms: Boolean = false,
    val stripKernelDebugInfo: Boolean = false,
    val stripKernelCoreDump: Boolean = false,
    val stripKernelSysRq: Boolean = false,
    val stripMac80211Debugfs: Boolean = false,
    val stripMac80211Mesh: Boolean = false,
    // Safe additional OpenWrt stripping options (no overlay/wifi breakage)
    val disableGlobalIpv6: Boolean = false,
    val stripUserspaceDebug: Boolean = false,
    val disableKernelAio: Boolean = false,
    val disableKernelCgroups: Boolean = false,
    val disableKernelNamespaces: Boolean = false,
    val disableKernelPerfEvents: Boolean = false,
    val disableKernelAudit: Boolean = false,
    val disableKernelPrintkTime: Boolean = false,
    val stripBusyboxVerboseUsage: Boolean = false,
    val stripBusyboxIpv6: Boolean = false,
    val stripKernelExports: Boolean = false,
    val useMklibs: Boolean = false,
) {
    val activeCount: Int
        get() = listOf(
            enableZramSwap,
            enableProcdZramTmpfs,
            replaceViWithNano,
            disableSysLog,
            wifiAutoOnMacSsid,
            unlockUBootWrite,
            squashfsBlock256,
            squashfsFragCache1,
            stripKernelCrashlog,
            stripKernelKallsyms,
            stripKernelDebugInfo,
            stripKernelCoreDump,
            stripKernelSysRq,
            stripMac80211Debugfs,
            stripMac80211Mesh,
            disableGlobalIpv6,
            stripUserspaceDebug,
            disableKernelAio,
            disableKernelCgroups,
            disableKernelNamespaces,
            disableKernelPerfEvents,
            disableKernelAudit,
            disableKernelPrintkTime,
            stripBusyboxVerboseUsage,
            stripBusyboxIpv6,
            stripKernelExports,
            useMklibs,
        ).count { it }

    companion object {
        const val PROFILE_AUTHOR = "DCBEELINEKZ"

        val PROFILE_DCBEELINEKZ = SourceBuildTweaks(
            enableZramSwap = true,
            enableProcdZramTmpfs = true,
            replaceViWithNano = true,
            disableSysLog = true,
            wifiAutoOnMacSsid = true,
            unlockUBootWrite = false, // Requires explicit user opt-in due to brick risk
            squashfsBlock256 = true,
            squashfsFragCache1 = true,
            stripKernelCrashlog = true,
            stripKernelKallsyms = true,
            stripKernelDebugInfo = true,
            stripKernelCoreDump = true,
            stripKernelSysRq = true,
            stripMac80211Debugfs = true,
            stripMac80211Mesh = true,
            // Safe zero-harm extras
            disableGlobalIpv6 = true,
            stripUserspaceDebug = true,
            disableKernelAio = true,
            disableKernelCgroups = true,
            disableKernelNamespaces = true,
            disableKernelPerfEvents = true,
            disableKernelAudit = true,
            disableKernelPrintkTime = true,
            stripBusyboxVerboseUsage = true,
            stripBusyboxIpv6 = true,
            stripKernelExports = false, // Author explicitly noted not enabled
            useMklibs = false, // Author explicitly noted not enabled
        )

        val WIRELESS_ON_SCRIPT = buildString {
            appendLine("#!/bin/sh")
            appendLine()
            appendLine("m1=$(cat /sys/class/net/wlan0/address | awk -F':' '{ print \$5 }' | awk '{print toupper(\$0)}')")
            appendLine("m2=$(cat /sys/class/net/wlan0/address | awk -F':' '{ print \$6 }' | awk '{print toupper(\$0)}')")
            appendLine()
            appendLine("uci -q batch <<-EOF > /dev/null")
            appendLine("set wireless.@wifi-iface[0].ssid='OpenWrt-\$m1\$m2'")
            appendLine("set wireless.@wifi-device[0].disabled=0")
            appendLine("commit wireless")
            appendLine("EOF")
            appendLine()
            append("exit 0")
        }
    }
}

val String.isLegacy19Version: Boolean
    get() = startsWith("19.07") || startsWith("18.06") || startsWith("17.01")

@JsonClass(generateAdapter = true)
data class BuildImage(
    val name: String,
    val type: String = "",
    val filesystem: String = "",
    val sha256: String = "",
    @Json(name = "sha256_unsigned") val sha256Unsigned: String = "",
)

@JsonClass(generateAdapter = true)
data class AsuBuildRequest(
    val distro: String = "openwrt",
    val version: String,
    val target: String,
    val subtarget: String,
    val profile: String,
    val packages: List<String>,
    @Json(name = "diff_packages") val diffPackages: Boolean = true,
    val filesystem: String? = null,
    @Json(name = "rootfs_size") val rootfsSize: Int? = null,
    @Json(name = "uci_defaults") val uciDefaults: String? = null,
    val client: String = "wrtforge-android/1.0",
)

@JsonClass(generateAdapter = true)
data class AsuBuildResponse(
    val status: Int? = null,
    val detail: String? = null,
    @Json(name = "request_hash") val requestHash: String? = null,
    @Json(name = "queue_position") val queuePosition: Int? = null,
    @Json(name = "enqueued_at") val enqueuedAt: String? = null,
    @Json(name = "bin_dir") val binDir: String? = null,
    val images: List<BuildImage>? = null,
    val stdout: String? = null,
    val stderr: String? = null,
    @Json(name = "build_cmd") val buildCmd: List<String>? = null,
    @Json(name = "imagebuilder_status") val imageBuilderStatus: String? = null,
    @Json(name = "version_code") val versionCode: String? = null,
    @Json(name = "version_number") val versionNumber: String? = null,
)

data class BuildRecord(
    val requestHash: String,
    val version: String,
    val target: String,
    val subtarget: String,
    val profileId: String,
    val deviceTitle: String,
    val status: BuildStatus,
    val queuePosition: Int,
    val detail: String,
    val binDir: String?,
    val serverBaseUrl: String,
    val packages: List<String>,
    val filesystem: String?,
    val rootfsSize: Int?,
    val uciDefaults: String?,
    val images: List<BuildImage>,
    val buildLogs: String,
    val buildCommand: String,
    val createdAt: Long,
    val updatedAt: Long,
) {
    fun downloadUrlFor(image: BuildImage): String? {
        val dir = binDir?.trim('/')?.takeIf { it.isNotEmpty() } ?: return null
        val base = serverBaseUrl.trimEnd('/')
        return "$base/store/$dir/${image.name}"
    }
}

data class FirmwarePreset(
    val id: Long = 0,
    val name: String,
    val description: String,
    val addedPackages: List<String>,
    val removedPackages: List<String>,
    val uciDefaults: String,
    val filesystem: String?,
    val rootfsSize: Int?,
    val isBuiltIn: Boolean = false,
    val iconKey: String = "router",
)

data class PackageItem(
    val name: String,
    val description: String,
)

data class PackageCategory(
    val id: String,
    val title: String,
    val subtitle: String,
    val packages: List<PackageItem>,
)

data class UciTemplate(
    val id: String,
    val title: String,
    val description: String,
    val script: String,
)

data class ServerCheckResult(
    val ok: Boolean,
    val versions: List<String>,
    val errorMessage: String? = null,
)
