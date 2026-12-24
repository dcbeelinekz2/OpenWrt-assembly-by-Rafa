package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.UserSettings
import com.example.data.model.AppThemeMode
import com.example.data.model.BuildImage
import com.example.data.model.BuildRecord
import com.example.data.model.DebloatGroup
import com.example.data.model.DeviceProfileDetails
import com.example.data.model.FirmwarePreset
import com.example.data.model.FlashEstimate
import com.example.data.model.OpenWrtDevice
import com.example.data.model.SourceBuildTweaks
import com.example.data.model.isLegacy19Version
import com.example.data.remote.OpenWrtNetwork
import com.example.data.repository.OpenWrtRepository
import com.example.data.util.PackagePresets
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class WrtTab {
    BUILDER,
    BUILDS,
    PRESETS,
    SETTINGS,
}

data class BuilderUiState(
    val selectedTab: WrtTab = WrtTab.BUILDER,
    val availableVersions: List<String> = emptyList(),
    val selectedVersion: String = "24.10.0",
    val isLoadingVersions: Boolean = false,
    val serverError: String? = null,
    val serverReachable: Boolean? = null,

    val catalogCount: Int = 0,
    val isSyncingCatalog: Boolean = false,
    val catalogError: String? = null,
    val deviceSearchQuery: String = "",
    val deviceSearchResults: List<OpenWrtDevice> = emptyList(),

    val selectedDevice: OpenWrtDevice? = null,
    val profileDetails: DeviceProfileDetails? = null,
    val isLoadingProfile: Boolean = false,

    val addedPackages: Set<String> = linkedSetOf(
        "luci",
        "luci-ssl",
        "luci-i18n-base-ru",
        "luci-app-attendedsysupgrade",
    ),
    val removedPackages: Set<String> = linkedSetOf(),
    val disabledServices: Set<String> = linkedSetOf(),
    val sourceTweaks: SourceBuildTweaks = SourceBuildTweaks(),
    val diffPackages: Boolean = true,
    val selectedFilesystem: String? = "squashfs",
    val rootfsSizeMb: Int? = null,
    val uciDefaults: String = "",

    val isSubmittingBuild: Boolean = false,
    val pollingBuildHashes: Set<String> = emptySet(),
    val activeLogsBuild: BuildRecord? = null,
    val isTestingConnection: Boolean = false,
    val connectionTestMessage: String? = null,
) {
    val isLegacyMode: Boolean
        get() = selectedVersion.isLegacy19Version

    val isTinyFlashDevice: Boolean
        get() = selectedDevice?.subtarget?.equals("tiny", ignoreCase = true) == true ||
            selectedDevice?.flashMb in listOf(4, 8) ||
            selectedDevice?.profileId?.contains("wr740", ignoreCase = true) == true ||
            selectedDevice?.profileId?.contains("wr741", ignoreCase = true) == true ||
            selectedVersion.isLegacy19Version

    val flashMbForEstimate: Int
        get() = when {
            (selectedDevice?.flashMb ?: 0) >= 8 -> 8
            selectedDevice?.subtarget?.equals("tiny", ignoreCase = true) == true -> 4
            selectedDevice?.profileId?.contains("wr740", ignoreCase = true) == true -> 4
            selectedDevice?.flashMb == 4 -> 4
            selectedVersion.isLegacy19Version -> 4
            else -> 8
        }

    val flashEstimate: FlashEstimate
        get() = PackagePresets.estimateTinyFlash(
            addedPackages = addedPackages,
            removedPackages = removedPackages,
            flashMb = flashMbForEstimate,
        )

    val effectivePackages: List<String>
        get() {
            val added = addedPackages.map { it.trim() }.filter { it.isNotEmpty() }
            val removed = removedPackages.map { "-${it.trim().removePrefix("-")}" }
            return if (diffPackages) {
                (added + removed).distinct()
            } else {
                val base = profileDetails?.defaultPackages.orEmpty()
                    .filterNot { it in removedPackages }
                (base + added).distinct()
            }
        }

    fun archiveImagesForCurrentDevice(): List<Pair<BuildImage, String>> {
        val dev = selectedDevice ?: return emptyList()
        val base = OpenWrtNetwork.effectiveDownloadsBase(OpenWrtNetwork.DEFAULT_DOWNLOADS_URL, dev.version)
        val fromProfile = profileDetails?.archiveImages.orEmpty()
        if (fromProfile.isNotEmpty()) {
            return fromProfile.map { img ->
                img to OpenWrtNetwork.targetImageUrl(dev.version, dev.target, dev.subtarget, img.name, base)
            }
        }
        // Standard OpenWrt 19.07.10 ar71xx/tiny naming convention fallback
        if (dev.version.isLegacy19Version) {
            val prefix = "openwrt-${dev.version}-${dev.target}-${dev.subtarget}-${dev.profileId}-squashfs"
            return listOf("factory", "sysupgrade").map { type ->
                val name = "$prefix-$type.bin"
                BuildImage(name = name, type = type, filesystem = "squashfs") to
                    OpenWrtNetwork.targetImageUrl(dev.version, dev.target, dev.subtarget, name, base)
            }
        }
        return emptyList()
    }

    fun buildMakeImageCommand(): String {
        val dev = selectedDevice ?: return "make image PROFILE=<model> PACKAGES=\"...\""
        val pkgs = effectivePackages.joinToString(" ")
        val parts = mutableListOf(
            "make image",
            "PROFILE=\"${dev.profileId}\"",
        )
        if (pkgs.isNotBlank()) parts.add("PACKAGES=\"$pkgs\"")
        if (disabledServices.isNotEmpty()) {
            parts.add("DISABLED_SERVICES=\"${disabledServices.joinToString(" ")}\"")
        }
        rootfsSizeMb?.takeIf { it > 0 }?.let { parts.add("ROOTFS_PARTSIZE=$it") }
        if (uciDefaults.isNotBlank()) parts.add("FILES=\"files/\"")
        return parts.joinToString(" \\\n  ")
    }

    fun buildFullImageBuilderScript(): String {
        val dev = selectedDevice ?: PackagePresets.legacyWr740nDevices.first()
        val ver = dev.version
        val tarName = "openwrt-imagebuilder-$ver-${dev.target}-${dev.subtarget}.Linux-x86_64.tar.xz"
        val dirName = tarName.removeSuffix(".tar.xz")
        val tarUrl = OpenWrtNetwork.imageBuilderTarUrl(ver, dev.target, dev.subtarget, OpenWrtNetwork.DEFAULT_DOWNLOADS_URL)
        val pkgs = effectivePackages.joinToString(" ")

        return buildString {
            appendLine("#!/usr/bin/env bash")
            appendLine("set -e")
            appendLine("# Сборка OpenWrt $ver для ${dev.title} (${dev.target}/${dev.subtarget})")
            appendLine("if [ ! -d \"$dirName\" ]; then")
            appendLine("  wget -c \"$tarUrl\"")
            appendLine("  tar -xf \"$tarName\"")
            appendLine("fi")
            appendLine("cd \"$dirName\"")
            if (uciDefaults.isNotBlank()) {
                appendLine("mkdir -p files/etc/uci-defaults")
                appendLine("cat <<'EOF' > files/etc/uci-defaults/99-wrtforge")
                appendLine(uciDefaults.trim())
                appendLine("EOF")
                appendLine("chmod +x files/etc/uci-defaults/99-wrtforge")
            }
            append("make image PROFILE=\"${dev.profileId}\"")
            if (pkgs.isNotBlank()) append(" \\\n  PACKAGES=\"$pkgs\"")
            if (disabledServices.isNotEmpty()) {
                append(" \\\n  DISABLED_SERVICES=\"${disabledServices.joinToString(" ")}\"")
            }
            if (uciDefaults.isNotBlank()) append(" \\\n  FILES=\"files/\"")
            appendLine()
            appendLine("ls -lh bin/targets/${dev.target}/${dev.subtarget}/*${dev.profileId}*")
        }
    }

    fun build4PdaConfigFragment(): String {
        val dev = selectedDevice ?: PackagePresets.legacyTpLinkDevices.first()
        val t = sourceTweaks
        return buildString {
            appendLine("# Профиль сборки OpenWrt ${dev.version} для ${dev.title}")
            appendLine("# Автор оптимизаций: ${SourceBuildTweaks.PROFILE_AUTHOR}")
            appendLine("CONFIG_TARGET_${dev.target}=y")
            appendLine("CONFIG_TARGET_${dev.target}_${dev.subtarget}=y")
            appendLine("CONFIG_TARGET_${dev.target}_${dev.subtarget}_DEVICE_${dev.profileId}=y")
            appendLine()
            if (t.enableZramSwap) {
                appendLine("CONFIG_PACKAGE_zram-swap=y")
                appendLine("CONFIG_KERNEL_SWAP=y")
            }
            if (t.enableProcdZramTmpfs) appendLine("CONFIG_PROCD_ZRAM_TMPFS=y")
            if (t.replaceViWithNano) {
                appendLine("# CONFIG_PACKAGE_vi is not set")
                appendLine("CONFIG_PACKAGE_nano=y")
            }
            if (t.squashfsBlock256) {
                appendLine("CONFIG_TARGET_SQUASHFS_BLOCK_SIZE=256")
            }
            if (t.squashfsFragCache1) {
                appendLine("CONFIG_SQUASHFS_EMBEDDED=y")
                appendLine("CONFIG_SQUASHFS_FRAGMENT_CACHE_SIZE=1")
            }
            if (t.stripKernelCrashlog) appendLine("# CONFIG_KERNEL_CRASHLOG is not set")
            if (t.stripKernelKallsyms) appendLine("# CONFIG_KERNEL_KALLSYMS is not set")
            if (t.stripKernelDebugInfo) {
                appendLine("# CONFIG_KERNEL_DEBUG_INFO is not set")
                appendLine("# CONFIG_KERNEL_DEBUG_KERNEL is not set")
            }
            if (t.stripKernelCoreDump) {
                appendLine("# CONFIG_KERNEL_ELF_CORE is not set")
                appendLine("# CONFIG_KERNEL_COREDUMP is not set")
            }
            if (t.stripKernelSysRq) appendLine("# CONFIG_KERNEL_MAGIC_SYSRQ is not set")
            if (t.stripMac80211Debugfs) appendLine("# CONFIG_PACKAGE_MAC80211_DEBUGFS is not set")
            if (t.stripMac80211Mesh) appendLine("# CONFIG_PACKAGE_MAC80211_MESH is not set")
            // Безопасная дополнительная очистка (без вреда overlay/Wi-Fi/загрузке)
            if (t.disableGlobalIpv6) appendLine("# CONFIG_IPV6 is not set")
            if (t.stripUserspaceDebug) appendLine("# CONFIG_DEBUG is not set")
            if (t.disableKernelAio) appendLine("# CONFIG_KERNEL_AIO is not set")
            if (t.disableKernelCgroups) appendLine("# CONFIG_KERNEL_CGROUPS is not set")
            if (t.disableKernelNamespaces) appendLine("# CONFIG_KERNEL_NAMESPACES is not set")
            if (t.disableKernelPerfEvents) appendLine("# CONFIG_KERNEL_PERF_EVENTS is not set")
            if (t.disableKernelAudit) appendLine("# CONFIG_KERNEL_AUDIT is not set")
            if (t.disableKernelPrintkTime) appendLine("# CONFIG_KERNEL_PRINTK_TIME is not set")
            if (t.stripBusyboxVerboseUsage) appendLine("# CONFIG_BUSYBOX_CONFIG_FEATURE_VERBOSE_USAGE is not set")
            if (t.stripBusyboxIpv6) appendLine("# CONFIG_BUSYBOX_CONFIG_FEATURE_IPV6 is not set")
            if (t.stripKernelExports) appendLine("CONFIG_STRIP_KERNEL_EXPORTS=y")
            if (t.useMklibs) appendLine("CONFIG_USE_MKLIBS=y")
            // Reflect added/removed packages in .config
            addedPackages.forEach { pkg ->
                if (pkg !in listOf("zram-swap", "nano")) {
                    appendLine("CONFIG_PACKAGE_$pkg=y")
                }
            }
            removedPackages.forEach { pkg ->
                appendLine("# CONFIG_PACKAGE_$pkg is not set")
            }
        }
    }

    fun build4PdaSourceBuildScript(): String {
        val dev = selectedDevice ?: PackagePresets.legacyTpLinkDevices.first()
        val t = sourceTweaks
        val verTag = if (dev.version.startsWith("19.07")) "v${dev.version}" else "v19.07.10"
        return buildString {
            appendLine("#!/usr/bin/env bash")
            appendLine("set -e")
            appendLine("# Полная сборка OpenWrt $verTag из исходников (профиль ${SourceBuildTweaks.PROFILE_AUTHOR})")
            appendLine("# Автор оптимизаций: ${SourceBuildTweaks.PROFILE_AUTHOR}")
            appendLine("git clone --depth 1 --branch $verTag https://github.com/openwrt/openwrt.git openwrt-$verTag")
            appendLine("cd openwrt-$verTag")
            appendLine("./scripts/feeds update -a && ./scripts/feeds install -a")
            appendLine()
            if (t.unlockUBootWrite) {
                appendLine("# Разблокировка записи u-boot (tplinkpart.c)")
                appendLine("sed -i 's/\\.mask_flags = MTD_WRITEABLE,/\\.mask_flags = 0,/g' target/linux/ar71xx/files/drivers/mtd/tplinkpart.c")
                appendLine("grep -n -C 2 'name = \"u-boot\"' target/linux/ar71xx/files/drivers/mtd/tplinkpart.c || true")
                appendLine()
            }
            if (t.wifiAutoOnMacSsid) {
                appendLine("# Авто-включение Wi-Fi со случайным SSID OpenWrt-XXXX из MAC")
                appendLine("mkdir -p package/base-files/files/etc/uci-defaults")
                appendLine("cat <<'EOF_WIFI' > package/base-files/files/etc/uci-defaults/99_wireless_on")
                appendLine(SourceBuildTweaks.WIRELESS_ON_SCRIPT)
                appendLine("EOF_WIFI")
                appendLine("chmod +x package/base-files/files/etc/uci-defaults/99_wireless_on")
                appendLine()
            }
            if (t.disableSysLog) {
                appendLine("# Отключение системного журнала (logd) при первом запуске")
                appendLine("mkdir -p package/base-files/files/etc/uci-defaults")
                appendLine("cat <<'EOF_LOG' > package/base-files/files/etc/uci-defaults/99_disable_log")
                appendLine("#!/bin/sh")
                appendLine("/etc/init.d/log stop && /etc/init.d/log disable")
                appendLine("exit 0")
                appendLine("EOF_LOG")
                appendLine("chmod +x package/base-files/files/etc/uci-defaults/99_disable_log")
                appendLine()
            }
            if (uciDefaults.isNotBlank()) {
                appendLine("mkdir -p files/etc/uci-defaults")
                appendLine("cat <<'EOF_UCI' > files/etc/uci-defaults/99_custom_wrtforge")
                appendLine(uciDefaults.trim())
                appendLine("EOF_UCI")
                appendLine("chmod +x files/etc/uci-defaults/99_custom_wrtforge")
                appendLine()
            }
            appendLine("cat <<'EOF_CFG' > .config")
            append(build4PdaConfigFragment())
            appendLine("EOF_CFG")
            if (t.squashfsFragCache1) {
                appendLine("# Примечание: для CONFIG_SQUASHFS_FRAGMENT_CACHE_SIZE=1 проверьте в make kernel_menuconfig:")
                appendLine("# File systems -> Miscellaneous filesystems -> Number of fragments cached (1)")
            }
            appendLine("make defconfig")
            appendLine("make -j\$(nproc) download")
            appendLine("make -j\$(nproc) V=s")
            appendLine("ls -lh bin/targets/${dev.target}/${dev.subtarget}/*${dev.profileId}*")
        }
    }
}

sealed interface UiEvent {
    data class Snackbar(val message: String, val isError: Boolean = false) : UiEvent
}

class MainViewModel(private val repository: OpenWrtRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(BuilderUiState())
    val uiState: StateFlow<BuilderUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    val settings: StateFlow<UserSettings> = repository.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserSettings(),
    )

    val buildRecords: StateFlow<List<BuildRecord>> = repository.buildRecords.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val userPresets: StateFlow<List<FirmwarePreset>> = repository.userPresets.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val builtInPresets: List<FirmwarePreset> = PackagePresets.builtInPresets
    val legacyWr740nDevices: List<OpenWrtDevice> = PackagePresets.legacyWr740nDevices

    private var searchJob: Job? = null
    private var pollingJobs = mutableMapOf<String, Job>()

    init {
        loadInitialData()
        observeActiveBuildsForPolling()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingVersions = true, serverError = null) }
            val result = repository.checkServerAndFetchVersions()
            if (result.ok && result.versions.isNotEmpty()) {
                val defaultVer = result.versions.firstOrNull { !it.equals("SNAPSHOT", ignoreCase = true) }
                    ?: result.versions.first()
                _uiState.update {
                    it.copy(
                        availableVersions = result.versions,
                        selectedVersion = defaultVer,
                        isLoadingVersions = false,
                        serverReachable = true,
                        serverError = null,
                    )
                }
                ensureCatalogLoaded(defaultVer, force = false)
            } else {
                _uiState.update {
                    it.copy(
                        isLoadingVersions = false,
                        serverReachable = false,
                        serverError = result.errorMessage,
                    )
                }
                // Still load cached catalog if present
                val cachedCount = repository.getCachedDeviceCount(_uiState.value.selectedVersion)
                _uiState.update { it.copy(catalogCount = cachedCount) }
                if (cachedCount > 0) performDeviceSearch(_uiState.value.deviceSearchQuery)
            }
        }
    }

    private fun observeActiveBuildsForPolling() {
        viewModelScope.launch {
            buildRecords.collect { records ->
                val activeHashes = records.filter { it.status.isActive }.map { it.requestHash }.toSet()
                // Start polling for any newly active hash
                activeHashes.forEach { hash ->
                    if (!pollingJobs.containsKey(hash)) {
                        startPollingBuild(hash)
                    }
                }
                // Cancel completed/removed jobs
                val toStop = pollingJobs.keys.filter { it !in activeHashes }
                toStop.forEach { hash ->
                    pollingJobs.remove(hash)?.cancel()
                }
                _uiState.update { it.copy(pollingBuildHashes = activeHashes) }
            }
        }
    }

    private fun startPollingBuild(hash: String) {
        val job = viewModelScope.launch {
            while (isActive) {
                delay(3500)
                val res = repository.pollBuildStatus(hash)
                res.onSuccess { record ->
                    if (!record.status.isActive) {
                        val msg = if (record.status == com.example.data.model.BuildStatus.DONE) {
                            "Сборка готова: ${record.deviceTitle}"
                        } else {
                            "Сборка завершилась с ошибкой: ${record.detail}"
                        }
                        _events.emit(
                            UiEvent.Snackbar(
                                message = msg,
                                isError = record.status == com.example.data.model.BuildStatus.FAILED,
                            )
                        )
                        pollingJobs.remove(hash)
                        return@launch
                    }
                }
            }
        }
        pollingJobs[hash] = job
    }

    fun selectTab(tab: WrtTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun selectVersion(version: String) {
        if (version == _uiState.value.selectedVersion) return
        _uiState.update {
            it.copy(
                selectedVersion = version,
                selectedDevice = null,
                profileDetails = null,
                deviceSearchQuery = "",
                deviceSearchResults = emptyList(),
                catalogError = null,
            )
        }
        ensureCatalogLoaded(version, force = false)
    }

    fun activateLegacyWr740nMode(device: OpenWrtDevice = PackagePresets.legacyTpLinkDevices.first()) {
        val is8Mb = device.flashMb >= 8
        val preset = if (is8Mb) {
            PackagePresets.builtInPresets.first { it.id == -1L }
        } else {
            PackagePresets.builtInPresets.first { it.id == -10L }
        }
        val added = if (is8Mb) {
            linkedSetOf("luci", "luci-i18n-base-ru", "nano", "zram-swap")
        } else {
            preset.addedPackages.toCollection(linkedSetOf())
        }
        val removed = if (is8Mb) {
            linkedSetOf("ip6tables", "odhcp6c", "odhcpd-ipv6only", "kmod-ipv6", "vi")
        } else {
            preset.removedPackages.toCollection(linkedSetOf())
        }
        _uiState.update {
            val versions = (it.availableVersions + OpenWrtNetwork.LEGACY_19_VERSION).distinct()
            it.copy(
                availableVersions = versions,
                selectedVersion = OpenWrtNetwork.LEGACY_19_VERSION,
                selectedDevice = device,
                addedPackages = added,
                removedPackages = removed,
                selectedFilesystem = "squashfs",
                rootfsSizeMb = null,
                diffPackages = true,
                catalogError = null,
            )
        }
        selectDevice(device)
        ensureCatalogLoaded(OpenWrtNetwork.LEGACY_19_VERSION, force = false)
        viewModelScope.launch {
            val memInfo = device.memoryBadge?.let { " ($it)" }.orEmpty()
            _events.emit(UiEvent.Snackbar("OpenWrt 19.07.10 включён для ${device.title}$memInfo"))
        }
    }

    fun refreshCatalog() {
        ensureCatalogLoaded(_uiState.value.selectedVersion, force = true)
    }

    fun refreshVersions() {
        loadInitialData()
    }

    private fun ensureCatalogLoaded(version: String, force: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncingCatalog = true, catalogError = null) }
            val res = repository.syncDeviceCatalog(version, forceRefresh = force)
            res.onSuccess { count ->
                _uiState.update { it.copy(catalogCount = count, isSyncingCatalog = false) }
                performDeviceSearch(_uiState.value.deviceSearchQuery)
                if (force) {
                    _events.emit(UiEvent.Snackbar("Каталог обновлён: $count устройств"))
                }
            }.onFailure { err ->
                val count = repository.getCachedDeviceCount(version)
                _uiState.update {
                    it.copy(
                        catalogCount = count,
                        isSyncingCatalog = false,
                        catalogError = err.localizedMessage ?: "Ошибка загрузки каталога",
                    )
                }
                if (count > 0) performDeviceSearch(_uiState.value.deviceSearchQuery)
            }
        }
    }

    fun onDeviceSearchChange(query: String) {
        _uiState.update { it.copy(deviceSearchQuery = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(180)
            performDeviceSearch(query)
        }
    }

    private suspend fun performDeviceSearch(query: String) {
        val list = repository.searchDevices(_uiState.value.selectedVersion, query)
        _uiState.update { it.copy(deviceSearchResults = list) }
    }

    fun selectDevice(device: OpenWrtDevice) {
        _uiState.update {
            it.copy(
                selectedDevice = device,
                profileDetails = null,
                isLoadingProfile = true,
            )
        }
        viewModelScope.launch {
            repository.fetchProfileDetails(device)
                .onSuccess { details ->
                    _uiState.update { state ->
                        val nextFs = when {
                            details.supportedFilesystems.isEmpty() -> state.selectedFilesystem
                            state.selectedFilesystem in details.supportedFilesystems -> state.selectedFilesystem
                            else -> details.supportedFilesystems.first()
                        }
                        state.copy(
                            profileDetails = details,
                            selectedFilesystem = nextFs,
                            isLoadingProfile = false,
                        )
                    }
                }
                .onFailure {
                    _uiState.update { it.copy(isLoadingProfile = false) }
                }
        }
    }

    fun togglePackage(pkg: String) {
        val clean = pkg.trim()
        if (clean.isEmpty()) return
        if (clean.startsWith("-")) {
            val target = clean.removePrefix("-").trim()
            if (target.isEmpty()) return
            _uiState.update { state ->
                val newAdded = state.addedPackages.toMutableSet().apply { remove(target) }
                val newRemoved = state.removedPackages.toMutableSet().apply {
                    if (!add(target)) remove(target)
                }
                state.copy(addedPackages = newAdded, removedPackages = newRemoved)
            }
        } else {
            _uiState.update { state ->
                val newRemoved = state.removedPackages.toMutableSet().apply { remove(clean) }
                val newAdded = state.addedPackages.toMutableSet().apply {
                    if (!add(clean)) remove(clean)
                }
                state.copy(addedPackages = newAdded, removedPackages = newRemoved)
            }
        }
    }

    fun addManualPackages(rawInput: String) {
        val tokens = rawInput.split(" ", ",", ";", "\n")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        if (tokens.isEmpty()) return
        _uiState.update { state ->
            val newAdded = state.addedPackages.toMutableSet()
            val newRemoved = state.removedPackages.toMutableSet()
            tokens.forEach { token ->
                if (token.startsWith("-")) {
                    val pkg = token.removePrefix("-").trim()
                    if (pkg.isNotEmpty()) {
                        newAdded.remove(pkg)
                        newRemoved.add(pkg)
                    }
                } else {
                    newRemoved.remove(token)
                    newAdded.add(token)
                }
            }
            state.copy(addedPackages = newAdded, removedPackages = newRemoved)
        }
    }

    fun removeAddedPackage(pkg: String) {
        _uiState.update { state ->
            state.copy(addedPackages = state.addedPackages - pkg)
        }
    }

    fun removeExcludedPackage(pkg: String) {
        _uiState.update { state ->
            state.copy(removedPackages = state.removedPackages - pkg)
        }
    }

    fun toggleDefaultPackageExclusion(pkg: String) {
        _uiState.update { state ->
            val newRemoved = state.removedPackages.toMutableSet()
            val newAdded = state.addedPackages.toMutableSet()
            if (pkg in newRemoved) {
                newRemoved.remove(pkg)
            } else {
                newRemoved.add(pkg)
                newAdded.remove(pkg)
            }
            state.copy(addedPackages = newAdded, removedPackages = newRemoved)
        }
    }

    fun setDiffPackages(enabled: Boolean) {
        _uiState.update { it.copy(diffPackages = enabled) }
    }

    fun setFilesystem(fs: String?) {
        _uiState.update { it.copy(selectedFilesystem = fs) }
    }

    fun setRootfsSizeMb(sizeMb: Int?) {
        _uiState.update { it.copy(rootfsSizeMb = sizeMb?.takeIf { s -> s > 0 }) }
    }

    fun setUciDefaults(script: String) {
        _uiState.update { it.copy(uciDefaults = script) }
    }

    fun toggleDebloatGroup(group: DebloatGroup) {
        _uiState.update { state ->
            val allRemoved = group.packagesToRemove.all { it in state.removedPackages }
            val newRemoved = state.removedPackages.toMutableSet()
            val newAdded = state.addedPackages.toMutableSet()
            val newDisabled = state.disabledServices.toMutableSet()
            if (allRemoved) {
                newRemoved.removeAll(group.packagesToRemove.toSet())
                newDisabled.removeAll(group.disabledServices.toSet())
            } else {
                newRemoved.addAll(group.packagesToRemove)
                newAdded.removeAll(group.packagesToRemove.toSet())
                newDisabled.addAll(group.disabledServices)
            }
            state.copy(
                addedPackages = newAdded,
                removedPackages = newRemoved,
                disabledServices = newDisabled,
            )
        }
    }

    fun toggleDisabledService(service: String) {
        _uiState.update { state ->
            val next = state.disabledServices.toMutableSet().apply {
                if (!add(service)) remove(service)
            }
            state.copy(disabledServices = next)
        }
    }

    fun applyRawCleanupList(rawText: String, replaceExisting: Boolean) {
        val (parsedAdded, parsedRemoved) = PackagePresets.parseRawPackageList(rawText)
        if (parsedAdded.isEmpty() && parsedRemoved.isEmpty()) {
            viewModelScope.launch {
                _events.emit(UiEvent.Snackbar("Не найдено валидных имён пакетов", isError = true))
            }
            return
        }
        _uiState.update { state ->
            val baseAdded = if (replaceExisting) linkedSetOf() else state.addedPackages.toMutableSet()
            val baseRemoved = if (replaceExisting) linkedSetOf() else state.removedPackages.toMutableSet()
            baseAdded.removeAll(parsedRemoved)
            baseRemoved.removeAll(parsedAdded)
            baseAdded.addAll(parsedAdded)
            baseRemoved.addAll(parsedRemoved)
            state.copy(addedPackages = baseAdded, removedPackages = baseRemoved)
        }
        viewModelScope.launch {
            _events.emit(
                UiEvent.Snackbar(
                    "Импортировано: +${parsedAdded.size} / -${parsedRemoved.size} пакетов"
                )
            )
        }
    }

    fun updateSourceTweaks(transform: (SourceBuildTweaks) -> SourceBuildTweaks) {
        _uiState.update { state ->
            val updated = transform(state.sourceTweaks)
            val newAdded = state.addedPackages.toMutableSet()
            val newRemoved = state.removedPackages.toMutableSet()
            val newDisabled = state.disabledServices.toMutableSet()

            if (updated.enableZramSwap && !state.sourceTweaks.enableZramSwap) {
                newAdded.add("zram-swap")
                newRemoved.remove("zram-swap")
            } else if (!updated.enableZramSwap && state.sourceTweaks.enableZramSwap) {
                newAdded.remove("zram-swap")
            }

            if (updated.replaceViWithNano && !state.sourceTweaks.replaceViWithNano) {
                newAdded.add("nano")
                newRemoved.add("vi")
            }

            if (updated.disableSysLog && !state.sourceTweaks.disableSysLog) {
                newDisabled.add("log")
            } else if (!updated.disableSysLog && state.sourceTweaks.disableSysLog) {
                newDisabled.remove("log")
            }

            state.copy(
                sourceTweaks = updated,
                addedPackages = newAdded,
                removedPackages = newRemoved,
                disabledServices = newDisabled,
            )
        }
    }

    fun applyDcbeelinekzProfile() {
        _uiState.update { state ->
            val newAdded = state.addedPackages.toMutableSet().apply {
                add("zram-swap")
                add("nano")
                remove("vi")
            }
            val newRemoved = state.removedPackages.toMutableSet().apply {
                add("vi")
                addAll(listOf("ip6tables", "odhcp6c", "odhcpd-ipv6only", "kmod-ipv6", "luci-proto-ipv6"))
                remove("zram-swap")
                remove("nano")
            }
            val newDisabled = state.disabledServices.toMutableSet().apply {
                add("log")
                add("odhcpd")
            }
            state.copy(
                sourceTweaks = SourceBuildTweaks.PROFILE_DCBEELINEKZ,
                addedPackages = newAdded,
                removedPackages = newRemoved,
                disabledServices = newDisabled,
                selectedFilesystem = "squashfs",
                selectedVersion = OpenWrtNetwork.LEGACY_19_VERSION,
                selectedDevice = state.selectedDevice ?: PackagePresets.legacyTpLinkDevices.first(),
            )
        }
        viewModelScope.launch {
            _events.emit(
                UiEvent.Snackbar(
                    "Профиль ${SourceBuildTweaks.PROFILE_AUTHOR} применён (zram, nano, squashfs 256k, безопасная очистка ядра и Wi-Fi MAC)"
                )
            )
        }
    }

    fun submitBuild() {
        val state = _uiState.value
        val device = state.selectedDevice
        if (device == null) {
            viewModelScope.launch {
                _events.emit(UiEvent.Snackbar("Сначала выберите устройство OpenWrt", isError = true))
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingBuild = true) }
            val result = repository.submitBuild(
                device = device,
                packages = state.effectivePackages,
                diffPackages = state.diffPackages,
                filesystem = state.selectedFilesystem,
                rootfsSizeMb = state.rootfsSizeMb,
                uciDefaults = state.uciDefaults,
            )
            _uiState.update { it.copy(isSubmittingBuild = false) }
            result.onSuccess { record ->
                _uiState.update { it.copy(selectedTab = WrtTab.BUILDS) }
                val msg = if (record.status == com.example.data.model.BuildStatus.DONE) {
                    "Образ уже готов и найден в кэше OpenWrt!"
                } else {
                    "Запрос отправлен в очередь ASU"
                }
                _events.emit(UiEvent.Snackbar(msg))
            }.onFailure { err ->
                _events.emit(
                    UiEvent.Snackbar(
                        message = err.localizedMessage ?: "Не удалось отправить сборку",
                        isError = true,
                    )
                )
            }
        }
    }

    fun manualPollBuild(requestHash: String) {
        viewModelScope.launch {
            repository.pollBuildStatus(requestHash).onFailure { err ->
                _events.emit(
                    UiEvent.Snackbar(
                        message = err.localizedMessage ?: "Не удалось обновить статус",
                        isError = true,
                    )
                )
            }
        }
    }

    fun deleteBuild(requestHash: String) {
        viewModelScope.launch {
            repository.deleteBuildRecord(requestHash)
        }
    }

    fun cloneBuildToBuilder(record: BuildRecord) {
        val added = linkedSetOf<String>()
        val removed = linkedSetOf<String>()
        record.packages.forEach { token ->
            if (token.startsWith("-")) {
                removed.add(token.removePrefix("-"))
            } else {
                added.add(token)
            }
        }
        val device = OpenWrtDevice(
            profileId = record.profileId,
            title = record.deviceTitle,
            vendor = record.deviceTitle.substringBefore(" ", "OpenWrt"),
            model = record.deviceTitle,
            target = record.target,
            subtarget = record.subtarget,
            version = record.version,
        )
        _uiState.update {
            it.copy(
                selectedTab = WrtTab.BUILDER,
                selectedVersion = record.version,
                selectedDevice = device,
                addedPackages = added,
                removedPackages = removed,
                selectedFilesystem = record.filesystem,
                rootfsSizeMb = record.rootfsSize,
                uciDefaults = record.uciDefaults.orEmpty(),
            )
        }
        selectDevice(device)
        viewModelScope.launch {
            _events.emit(UiEvent.Snackbar("Конфигурация загружена в сборщик"))
        }
    }

    fun openLogs(record: BuildRecord?) {
        _uiState.update { it.copy(activeLogsBuild = record) }
    }

    fun saveCurrentAsPreset(name: String, description: String) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        val state = _uiState.value
        viewModelScope.launch {
            repository.savePreset(
                name = cleanName,
                description = description,
                addedPackages = state.addedPackages.toList(),
                removedPackages = state.removedPackages.toList(),
                uciDefaults = state.uciDefaults,
                filesystem = state.selectedFilesystem,
                rootfsSize = state.rootfsSizeMb,
            )
            _events.emit(UiEvent.Snackbar("Пресет «$cleanName» сохранён"))
        }
    }

    fun applyPreset(preset: FirmwarePreset) {
        _uiState.update {
            it.copy(
                addedPackages = preset.addedPackages.toCollection(linkedSetOf()),
                removedPackages = preset.removedPackages.toCollection(linkedSetOf()),
                uciDefaults = preset.uciDefaults,
                selectedFilesystem = preset.filesystem,
                rootfsSizeMb = preset.rootfsSize,
                selectedTab = WrtTab.BUILDER,
            )
        }
        viewModelScope.launch {
            _events.emit(UiEvent.Snackbar("Пресет «${preset.name}» применён"))
        }
    }

    fun deletePreset(id: Long) {
        viewModelScope.launch { repository.deletePreset(id) }
    }

    fun saveAndTestServers(asuUrl: String, downloadsUrl: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isTestingConnection = true, connectionTestMessage = null) }
            repository.updateServerUrls(asuUrl, downloadsUrl)
            val result = repository.checkServerAndFetchVersions(asuUrl)
            if (result.ok) {
                _uiState.update {
                    it.copy(
                        isTestingConnection = false,
                        serverReachable = true,
                        serverError = null,
                        availableVersions = result.versions,
                        selectedVersion = result.versions.firstOrNull { v ->
                            !v.equals("SNAPSHOT", ignoreCase = true)
                        } ?: result.versions.first(),
                        connectionTestMessage = "Сервер доступен! Найдено релизов: ${result.versions.size}",
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isTestingConnection = false,
                        serverReachable = false,
                        connectionTestMessage = "Ошибка: ${result.errorMessage}",
                    )
                }
            }
        }
    }

    fun resetServers() {
        viewModelScope.launch {
            repository.resetServerUrls()
            _uiState.update { it.copy(connectionTestMessage = "Восстановлены официальные серверы OpenWrt") }
            loadInitialData()
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { repository.updateThemeMode(mode) }
    }

    fun clearDeviceCache() {
        viewModelScope.launch {
            repository.clearDeviceCache()
            _uiState.update { it.copy(catalogCount = 0, deviceSearchResults = emptyList()) }
            _events.emit(UiEvent.Snackbar("Кэш устройств очищен"))
        }
    }

    class Factory(private val repository: OpenWrtRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(repository) as T
        }
    }
}
