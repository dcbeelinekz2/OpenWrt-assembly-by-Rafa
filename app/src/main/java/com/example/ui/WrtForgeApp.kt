package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.util.FirmwareDownloader
import com.example.ui.components.CliPreviewDialog
import com.example.ui.components.DebloatSheet
import com.example.ui.components.DevicePickerSheet
import com.example.ui.components.PackageEditorSheet
import com.example.ui.components.SavePresetDialog
import com.example.ui.components.UciDefaultsSheet
import com.example.ui.screens.BuilderScreen
import com.example.ui.screens.BuildsScreen
import com.example.ui.screens.PresetsScreen
import com.example.ui.screens.SettingsScreen
import kotlinx.coroutines.launch

private data class NavDestination(
    val tab: WrtTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val destinations = listOf(
    NavDestination(WrtTab.BUILDER, R.string.nav_builder, Icons.Rounded.Build, Icons.Outlined.Build, "nav_builder"),
    NavDestination(WrtTab.BUILDS, R.string.nav_builds, Icons.Rounded.CloudQueue, Icons.Outlined.CloudQueue, "nav_builds"),
    NavDestination(WrtTab.PRESETS, R.string.nav_presets, Icons.Rounded.Bookmarks, Icons.Outlined.Bookmarks, "nav_presets"),
    NavDestination(WrtTab.SETTINGS, R.string.nav_settings, Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings"),
)

@Composable
fun WrtForgeApp(viewModel: MainViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val buildRecords by viewModel.buildRecords.collectAsStateWithLifecycle()
    val userPresets by viewModel.userPresets.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var showDevicePicker by remember { mutableStateOf(false) }
    var showPackageEditor by remember { mutableStateOf(false) }
    var showDebloat by remember { mutableStateOf(false) }
    var showUciEditor by remember { mutableStateOf(false) }
    var showCliPreview by remember { mutableStateOf(false) }
    var showSavePreset by remember { mutableStateOf(false) }

    val activeBuildsCount = remember(buildRecords) {
        buildRecords.count { it.status.isActive }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.Snackbar -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    // Allow system Back to return from secondary tabs to Builder
    BackHandler(enabled = uiState.selectedTab != WrtTab.BUILDER) {
        viewModel.selectTab(WrtTab.BUILDER)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp,
                    ) {
                        destinations.forEach { dest ->
                            val selected = uiState.selectedTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                modifier = Modifier.testTag(dest.testTag),
                                icon = {
                                    NavIcon(
                                        dest = dest,
                                        selected = selected,
                                        activeBuildsCount = activeBuildsCount,
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets(0, 0, 0, 0)),
                    ) {
                        destinations.forEach { dest ->
                            val selected = uiState.selectedTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                modifier = Modifier.testTag(dest.testTag),
                                icon = {
                                    NavIcon(
                                        dest = dest,
                                        selected = selected,
                                        activeBuildsCount = activeBuildsCount,
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    Crossfade(
                        targetState = uiState.selectedTab,
                        label = "tab_crossfade",
                    ) { tab ->
                        when (tab) {
                            WrtTab.BUILDER -> BuilderScreen(
                                uiState = uiState,
                                legacyWr740nDevices = viewModel.legacyWr740nDevices,
                                onSelectVersion = viewModel::selectVersion,
                                onActivateLegacyWr740n = viewModel::activateLegacyWr740nMode,
                                onDownloadArchiveImage = { image, url ->
                                    val ok = FirmwareDownloader.enqueueDownload(context, url, image)
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            if (ok) {
                                                context.getString(R.string.msg_download_started)
                                            } else {
                                                context.getString(R.string.msg_download_error)
                                            }
                                        )
                                    }
                                },
                                onRefreshVersions = viewModel::refreshVersions,
                                onOpenDevicePicker = { showDevicePicker = true },
                                onOpenPackageEditor = { showPackageEditor = true },
                                onOpenDebloat = { showDebloat = true },
                                onOpenUciEditor = { showUciEditor = true },
                                onOpenCliPreview = { showCliPreview = true },
                                onOpenSavePreset = { showSavePreset = true },
                                onSetDiffPackages = viewModel::setDiffPackages,
                                onSetFilesystem = viewModel::setFilesystem,
                                onSetRootfsSizeMb = viewModel::setRootfsSizeMb,
                                onRemoveAddedPackage = viewModel::removeAddedPackage,
                                onSubmitBuild = viewModel::submitBuild,
                            )

                            WrtTab.BUILDS -> BuildsScreen(
                                records = buildRecords,
                                activeLogsBuild = uiState.activeLogsBuild,
                                onDownloadImage = { record, image ->
                                    val url = record.downloadUrlFor(image)
                                    val ok = url != null && FirmwareDownloader.enqueueDownload(context, url, image)
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            if (ok) {
                                                context.getString(R.string.msg_download_started)
                                            } else {
                                                context.getString(R.string.msg_download_error)
                                            }
                                        )
                                    }
                                },
                                onCopySha = { sha ->
                                    FirmwareDownloader.copyToClipboard(context, "SHA-256", sha)
                                    scope.launch { snackbarHostState.showSnackbar(context.getString(R.string.msg_copied)) }
                                },
                                onOpenLogs = viewModel::openLogs,
                                onRefreshBuild = viewModel::manualPollBuild,
                                onCloneToBuilder = viewModel::cloneBuildToBuilder,
                                onDeleteBuild = viewModel::deleteBuild,
                                onCopyLogs = { logs ->
                                    FirmwareDownloader.copyToClipboard(context, "OpenWrt Build Logs", logs)
                                    scope.launch { snackbarHostState.showSnackbar(context.getString(R.string.msg_copied)) }
                                },
                                onGoToBuilder = { viewModel.selectTab(WrtTab.BUILDER) },
                            )

                            WrtTab.PRESETS -> PresetsScreen(
                                userPresets = userPresets,
                                builtInPresets = viewModel.builtInPresets,
                                onApplyPreset = viewModel::applyPreset,
                                onDeletePreset = viewModel::deletePreset,
                            )

                            WrtTab.SETTINGS -> SettingsScreen(
                                settings = settings,
                                isTestingConnection = uiState.isTestingConnection,
                                connectionTestMessage = uiState.connectionTestMessage,
                                serverReachable = uiState.serverReachable,
                                onSaveAndTestServers = viewModel::saveAndTestServers,
                                onResetServers = viewModel::resetServers,
                                onThemeModeChange = viewModel::setThemeMode,
                                onClearCache = viewModel::clearDeviceCache,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDevicePicker) {
        DevicePickerSheet(
            version = uiState.selectedVersion,
            catalogCount = uiState.catalogCount,
            searchQuery = uiState.deviceSearchQuery,
            results = uiState.deviceSearchResults,
            isSyncing = uiState.isSyncingCatalog,
            catalogError = uiState.catalogError,
            selectedDevice = uiState.selectedDevice,
            onSearchChange = viewModel::onDeviceSearchChange,
            onRefreshCatalog = viewModel::refreshCatalog,
            onSelectDevice = viewModel::selectDevice,
            onDismiss = { showDevicePicker = false },
        )
    }

    if (showPackageEditor) {
        PackageEditorSheet(
            addedPackages = uiState.addedPackages,
            removedPackages = uiState.removedPackages,
            defaultPackages = uiState.profileDetails?.defaultPackages.orEmpty(),
            onTogglePackage = viewModel::togglePackage,
            onAddManual = viewModel::addManualPackages,
            onRemoveAdded = viewModel::removeAddedPackage,
            onRemoveExcluded = viewModel::removeExcludedPackage,
            onToggleDefaultExclusion = viewModel::toggleDefaultPackageExclusion,
            onDismiss = { showPackageEditor = false },
        )
    }

    if (showDebloat) {
        DebloatSheet(
            removedPackages = uiState.removedPackages,
            disabledServices = uiState.disabledServices,
            sourceTweaks = uiState.sourceTweaks,
            onToggleGroup = viewModel::toggleDebloatGroup,
            onToggleService = viewModel::toggleDisabledService,
            onUpdateSourceTweaks = viewModel::updateSourceTweaks,
            onApplyDcbeelinekzProfile = viewModel::applyDcbeelinekzProfile,
            onApplyRawList = viewModel::applyRawCleanupList,
            onDismiss = { showDebloat = false },
        )
    }

    if (showUciEditor) {
        UciDefaultsSheet(
            initialScript = uiState.uciDefaults,
            onSave = viewModel::setUciDefaults,
            onDismiss = { showUciEditor = false },
        )
    }

    if (showCliPreview) {
        val cmd = remember(uiState) { uiState.buildMakeImageCommand() }
        val script = remember(uiState) { uiState.buildFullImageBuilderScript() }
        val source4PdaScript = remember(uiState) { uiState.build4PdaSourceBuildScript() }
        CliPreviewDialog(
            command = cmd,
            fullScript = script,
            source4PdaScript = source4PdaScript,
            hasSourceTweaks = uiState.sourceTweaks.activeCount > 0,
            isLegacy19 = uiState.isLegacyMode,
            onCopy = { text ->
                FirmwareDownloader.copyToClipboard(context, "OpenWrt Build Script", text)
                scope.launch { snackbarHostState.showSnackbar(context.getString(R.string.msg_copied)) }
                showCliPreview = false
            },
            onShare = { text ->
                FirmwareDownloader.shareText(context, "OpenWrt Build Script", text)
            },
            onDismiss = { showCliPreview = false },
        )
    }

    if (showSavePreset) {
        SavePresetDialog(
            onSave = viewModel::saveCurrentAsPreset,
            onDismiss = { showSavePreset = false },
        )
    }
}

@Composable
private fun NavIcon(
    dest: NavDestination,
    selected: Boolean,
    activeBuildsCount: Int,
) {
    val icon = if (selected) dest.selectedIcon else dest.unselectedIcon
    val label = stringResource(dest.labelRes)
    if (dest.tab == WrtTab.BUILDS && activeBuildsCount > 0) {
        BadgedBox(
            badge = {
                Badge { Text(activeBuildsCount.toString()) }
            }
        ) {
            Icon(imageVector = icon, contentDescription = label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = label)
    }
}
