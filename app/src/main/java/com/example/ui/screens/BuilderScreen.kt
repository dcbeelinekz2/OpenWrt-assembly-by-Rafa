package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.BuildImage
import com.example.data.model.OpenWrtDevice
import com.example.data.remote.OpenWrtNetwork
import com.example.ui.BuilderUiState
import com.example.ui.components.LiveDot
import com.example.ui.components.SectionHeader
import com.example.ui.components.TechBadge
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.WrtAmber
import com.example.ui.theme.WrtCyan
import com.example.ui.theme.WrtEmerald
import com.example.ui.theme.WrtRose
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BuilderScreen(
    uiState: BuilderUiState,
    legacyWr740nDevices: List<OpenWrtDevice>,
    onSelectVersion: (String) -> Unit,
    onActivateLegacyWr740n: (OpenWrtDevice) -> Unit,
    onDownloadArchiveImage: (BuildImage, String) -> Unit,
    onRefreshVersions: () -> Unit,
    onOpenDevicePicker: () -> Unit,
    onOpenPackageEditor: () -> Unit,
    onOpenDebloat: () -> Unit,
    onOpenUciEditor: () -> Unit,
    onOpenCliPreview: () -> Unit,
    onOpenSavePreset: () -> Unit,
    onSetDiffPackages: (Boolean) -> Unit,
    onSetFilesystem: (String?) -> Unit,
    onSetRootfsSizeMb: (Int?) -> Unit,
    onRemoveAddedPackage: (String) -> Unit,
    onSubmitBuild: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAdvanced by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Hero Banner
            item {
                HeroBannerCard(
                    serverReachable = uiState.serverReachable,
                    selectedVersion = uiState.selectedVersion,
                    catalogCount = uiState.catalogCount,
                    isSyncingCatalog = uiState.isSyncingCatalog,
                )
            }

            // Quick switch card for TP-Link TL-WR740N & OpenWrt 19.07.10 (4/32 MB)
            if (!uiState.isLegacyMode) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onActivateLegacyWr740n(legacyWr740nDevices.first()) }
                            .testTag("activate_wr740n_card"),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                modifier = Modifier.size(40.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Memory,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(9.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Старые TP-Link (4/32 и 8/64 МБ) • OpenWrt 19.07.10",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "WR740N, WR841N, WR941ND, WR842N, WR1043ND, WDR3600/4300, Archer C20i/C50 и др.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }

            // Server offline notice
            if (uiState.serverError != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, WrtAmber.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = WrtAmber,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Нет связи с сервером ASU",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                )
                                Text(
                                    text = uiState.serverError,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f),
                                )
                            }
                            TextButton(onClick = onRefreshVersions) {
                                Text("Повторить")
                            }
                        }
                    }
                }
            }

            // Section 1: OpenWrt Release
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = stringResource(R.string.section_release),
                        trailing = {
                            IconButton(
                                onClick = onRefreshVersions,
                                enabled = !uiState.isLoadingVersions,
                                modifier = Modifier.testTag("refresh_versions_button"),
                            ) {
                                if (uiState.isLoadingVersions) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "Обновить версии",
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        },
                    )

                    val versions = (uiState.availableVersions.ifEmpty {
                        listOf("24.10.0", "23.05.5", OpenWrtNetwork.LEGACY_19_VERSION, "SNAPSHOT")
                    } + OpenWrtNetwork.LEGACY_19_VERSION).distinct()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        versions.forEach { ver ->
                            val selected = ver == uiState.selectedVersion
                            val isSnapshot = ver.equals("SNAPSHOT", ignoreCase = true)
                            val isLegacy = OpenWrtNetwork.isLegacyVersion(ver)
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectVersion(ver) },
                                label = {
                                    Text(
                                        text = when {
                                            isSnapshot -> "SNAPSHOT"
                                            isLegacy -> "v$ver (legacy)"
                                            else -> "v$ver"
                                        },
                                        fontFamily = JetBrainsMonoFamily,
                                        fontSize = 12.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    )
                                },
                                modifier = Modifier.testTag("version_chip_$ver"),
                            )
                        }
                    }
                }
            }

            // Legacy 19.07.10 banner + TL-WR740N revision chips
            if (uiState.isLegacyMode) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, WrtAmber.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = WrtAmber,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Архивный режим OpenWrt 19.07.10 (EOL)",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    )
                                    Text(
                                        text = "Облако sysupgrade.openwrt.org больше не собирает 19.07. Здесь доступны готовые .bin с archive.openwrt.org, счётчик 4 МБ flash и генератор скрипта ImageBuilder 19.07.10.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.9f),
                                    )
                                }
                            }
                            var legacyMemFilter by remember { mutableStateOf(0) } // 0 = all, 4 = 4/32, 8 = 8/64+
                            val filteredLegacy = remember(legacyWr740nDevices, legacyMemFilter) {
                                when (legacyMemFilter) {
                                    4 -> legacyWr740nDevices.filter { it.flashMb == 4 }
                                    8 -> legacyWr740nDevices.filter { it.flashMb >= 8 }
                                    else -> legacyWr740nDevices
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Модели TP-Link (${filteredLegacy.size}):",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                            ) {
                                listOf(0 to "Все", 4 to "4/32 МБ", 8 to "8/32–128 МБ").forEach { (code, label) ->
                                    FilterChip(
                                        selected = legacyMemFilter == code,
                                        onClick = { legacyMemFilter = code },
                                        label = { Text(label, fontSize = 11.sp) },
                                        modifier = Modifier.testTag("legacy_filter_$code"),
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                filteredLegacy.forEach { dev ->
                                    val selected = uiState.selectedDevice?.profileId == dev.profileId
                                    val memTag = if (dev.flashMb > 0 && dev.ramMb > 0) " (${dev.flashMb}/${dev.ramMb})" else ""
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onActivateLegacyWr740n(dev) },
                                        label = {
                                            Text(
                                                text = dev.model + memTag,
                                                fontFamily = JetBrainsMonoFamily,
                                                fontSize = 11.sp,
                                            )
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Section 2: Target Device
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = stringResource(R.string.section_device),
                        trailing = if (uiState.catalogCount > 0) {
                            {
                                Text(
                                    text = "${uiState.catalogCount} моделей",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        } else {
                            null
                        },
                    )

                    val device = uiState.selectedDevice
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenDevicePicker)
                            .testTag("open_device_picker_card"),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (device != null) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            },
                        ),
                    ) {
                        if (device == null) {
                            Row(
                                modifier = Modifier.padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                    modifier = Modifier.size(48.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Router,
                                        contentDescription = stringResource(R.string.cd_device_icon),
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(12.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.btn_select_device),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "Поиск по официальному каталогу OpenWrt ${uiState.selectedVersion}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        } else {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier.size(46.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Router,
                                            contentDescription = stringResource(R.string.cd_device_icon),
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(11.dp),
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = device.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = device.profileId,
                                            fontFamily = JetBrainsMonoFamily,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    TextButton(onClick = onOpenDevicePicker) {
                                        Text(stringResource(R.string.btn_change_device))
                                    }
                                }

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    TechBadge(text = device.fullTarget)
                                    device.memoryBadge?.let { mem ->
                                        TechBadge(text = mem, accentColor = WrtCyan)
                                    }
                                    uiState.profileDetails?.archPackages?.takeIf { it.isNotBlank() }?.let { arch ->
                                        TechBadge(text = arch, accentColor = WrtEmerald)
                                    }
                                    uiState.profileDetails?.versionCode?.takeIf { it.isNotBlank() }?.let { code ->
                                        TechBadge(text = code, accentColor = WrtAmber)
                                    }
                                }

                                if (uiState.isLoadingProfile) {
                                    LinearProgressIndicator(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(4.dp)),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Section 3: Packages & Modules
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = stringResource(R.string.section_packages),
                        trailing = {
                            TextButton(
                                onClick = onOpenPackageEditor,
                                modifier = Modifier.testTag("open_package_editor_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Extension,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.btn_add_packages))
                            }
                        },
                    )

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                StatPill(
                                    label = "Добавлено",
                                    value = "${uiState.addedPackages.size}",
                                    color = WrtEmerald,
                                    modifier = Modifier.weight(1f),
                                )
                                StatPill(
                                    label = "Исключено",
                                    value = "${uiState.removedPackages.size}",
                                    color = WrtRose,
                                    modifier = Modifier.weight(1f),
                                )
                                StatPill(
                                    label = "Базовых",
                                    value = "${uiState.profileDetails?.defaultPackages?.size ?: 0}",
                                    color = WrtCyan,
                                    modifier = Modifier.weight(1f),
                                )
                            }

                            if (uiState.isTinyFlashDevice) {
                                val estimate = uiState.flashEstimate
                                val flashMbLabel = if (estimate.limitKb > 5000) 8 else 4
                                val meterColor = when {
                                    estimate.isOverLimit -> WrtRose
                                    estimate.isTight -> WrtAmber
                                    else -> WrtEmerald
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = meterColor.copy(alpha = 0.1f),
                                    border = BorderStroke(1.dp, meterColor.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text(
                                                text = "Оценка flash ($flashMbLabel МБ)",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = meterColor,
                                                fontWeight = FontWeight.SemiBold,
                                            )
                                            Text(
                                                text = "~${estimate.estimatedKb} / ${estimate.limitKb} КБ",
                                                fontFamily = JetBrainsMonoFamily,
                                                fontSize = 11.sp,
                                                color = meterColor,
                                            )
                                        }
                                        LinearProgressIndicator(
                                            progress = { estimate.fraction.coerceAtMost(1f) },
                                            color = meterColor,
                                            trackColor = meterColor.copy(alpha = 0.2f),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(7.dp)
                                                .clip(RoundedCornerShape(4.dp)),
                                        )
                                        if (estimate.isOverLimit) {
                                            Text(
                                                text = "Образ не поместится в $flashMbLabel МБ! Откройте «Очистка прошивки / DCBEELINEKZ» или исключите лишние пакеты.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = WrtRose,
                                            )
                                        } else if (estimate.isTight) {
                                            Text(
                                                text = "Впритык по памяти — оставьте минимум 250 КБ запаса под настройки (overlay).",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = WrtAmber,
                                            )
                                        }
                                    }
                                }
                            }

                            if (uiState.addedPackages.isNotEmpty() || uiState.removedPackages.isNotEmpty()) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    uiState.addedPackages.take(12).forEach { pkg ->
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                            modifier = Modifier.clickable { onRemoveAddedPackage(pkg) },
                                        ) {
                                            Text(
                                                text = "+$pkg",
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                                fontFamily = JetBrainsMonoFamily,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            )
                                        }
                                    }
                                    if (uiState.addedPackages.size > 12) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                            modifier = Modifier.clickable(onClick = onOpenPackageEditor),
                                        ) {
                                            Text(
                                                text = "+ещё ${uiState.addedPackages.size - 12}",
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                                fontFamily = JetBrainsMonoFamily,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                    uiState.removedPackages.take(6).forEach { pkg ->
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
                                        ) {
                                            Text(
                                                text = "-$pkg",
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                                fontFamily = JetBrainsMonoFamily,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onErrorContainer,
                                            )
                                        }
                                    }
                                }
                            } else {
                                Text(
                                    text = "Будет собран чистый стандартный образ OpenWrt для выбранного устройства.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            OutlinedButton(
                                onClick = onOpenDebloat,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("open_debloat_button"),
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CleaningServices,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (uiState.disabledServices.isEmpty()) {
                                        "Очистка прошивки / DCBEELINEKZ"
                                    } else {
                                        "Очистка прошивки (откл. служб: ${uiState.disabledServices.size})"
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            // Section 4: Image Options & First Boot
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = stringResource(R.string.section_options),
                        trailing = {
                            TextButton(
                                onClick = { showAdvanced = !showAdvanced },
                                modifier = Modifier.testTag("toggle_advanced_options_button"),
                            ) {
                                Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (showAdvanced) "Свернуть" else "Настроить")
                            }
                        },
                    )

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(onClick = onOpenUciEditor)
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier.size(40.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Code,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(9.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.btn_edit_uci),
                                        style = MaterialTheme.typography.titleSmall,
                                    )
                                    Text(
                                        text = if (uiState.uciDefaults.isBlank()) {
                                            "Не задан (опционально)"
                                        } else {
                                            "Активно строк: ${uiState.uciDefaults.lines().count { it.isNotBlank() }}"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (uiState.uciDefaults.isNotBlank()) WrtEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            AnimatedVisibility(visible = showAdvanced) {
                                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                    // Filesystem
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = stringResource(R.string.option_filesystem),
                                            style = MaterialTheme.typography.labelLarge,
                                        )
                                        val fsOptions = listOf(null to "Авто", "squashfs" to "squashfs", "ext4" to "ext4")
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            fsOptions.forEach { (value, label) ->
                                                FilterChip(
                                                    selected = uiState.selectedFilesystem == value,
                                                    onClick = { onSetFilesystem(value) },
                                                    label = {
                                                        Text(
                                                            text = label,
                                                            fontFamily = if (value != null) JetBrainsMonoFamily else null,
                                                        )
                                                    },
                                                )
                                            }
                                        }
                                    }

                                    // Rootfs size
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        val sizeLabel = uiState.rootfsSizeMb?.let { "$it МБ" }
                                            ?: stringResource(R.string.option_rootfs_auto)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text(
                                                text = stringResource(R.string.option_rootfs_size),
                                                style = MaterialTheme.typography.labelLarge,
                                            )
                                            Text(
                                                text = sizeLabel,
                                                fontFamily = JetBrainsMonoFamily,
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.primary,
                                            )
                                        }
                                        Slider(
                                            value = (uiState.rootfsSizeMb ?: 0).toFloat(),
                                            onValueChange = { raw ->
                                                val snapped = ((raw / 32f).roundToInt() * 32)
                                                onSetRootfsSizeMb(if (snapped <= 0) null else snapped)
                                            },
                                            valueRange = 0f..1024f,
                                        )
                                    }

                                    // diff_packages switch
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = stringResource(R.string.option_diff_packages),
                                                style = MaterialTheme.typography.labelLarge,
                                            )
                                            Text(
                                                text = stringResource(R.string.option_diff_packages_desc),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Switch(
                                            checked = uiState.diffPackages,
                                            onCheckedChange = onSetDiffPackages,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Secondary actions row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onOpenCliPreview,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("preview_cli_button"),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Icon(Icons.Rounded.Terminal, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("CLI", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onOpenSavePreset,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("save_preset_button"),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("В пресет", maxLines = 1)
                    }
                }
            }

            // Direct official archive downloads when OpenWrt 19.07.10 is active
            if (uiState.isLegacyMode && uiState.selectedDevice != null) {
                item {
                    val archiveImages = uiState.archiveImagesForCurrentDevice()
                    if (archiveImages.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, WrtEmerald.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = "Готовые образы OpenWrt 19.07.10 (archive.openwrt.org)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = WrtEmerald,
                                )
                                archiveImages.forEach { (image, url) ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainer,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = image.type.uppercase().ifBlank { "IMAGE" },
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = WrtEmerald,
                                                )
                                                Text(
                                                    text = image.name,
                                                    fontFamily = JetBrainsMonoFamily,
                                                    fontSize = 11.sp,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Button(
                                                onClick = { onDownloadArchiveImage(image, url) },
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.testTag("archive_download_${image.type}"),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Download,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(".bin")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Primary Build CTA (switches to ImageBuilder .sh generator in 19.07.10 mode)
            item {
                if (uiState.isLegacyMode) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onOpenCliPreview,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("open_legacy_script_button"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                        ) {
                            Icon(Icons.Rounded.Terminal, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Скрипт сборки 19.07.10 (.sh)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        OutlinedButton(
                            onClick = onSubmitBuild,
                            enabled = !uiState.isSubmittingBuild,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("start_build_button"),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Text("Попробовать отправить на свой ASU-сервер")
                        }
                    }
                } else {
                    Button(
                        onClick = onSubmitBuild,
                        enabled = !uiState.isSubmittingBuild,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("start_build_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                    ) {
                        if (uiState.isSubmittingBuild) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.5.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(R.string.btn_building),
                                style = MaterialTheme.typography.titleMedium,
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Build,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(R.string.btn_start_build),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroBannerCard(
    serverReachable: Boolean?,
    selectedVersion: String,
    catalogCount: Int,
    isSyncingCatalog: Boolean,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_router_1798118113429)
    } else {
        null
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFF0B1320)),
    ) {
        AsyncImage(
            model = R.drawable.img_hero_router_1798118113429,
            contentDescription = stringResource(R.string.cd_hero_banner),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to Color(0xF00B1320),
                        0.58f to Color(0xC80B1320),
                        1.0f to Color(0x280B1320),
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0x990F172A),
                    border = BorderStroke(1.dp, Color(0x5500B5E2)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        val dotColor = when (serverReachable) {
                            true -> WrtEmerald
                            false -> WrtRose
                            null -> WrtAmber
                        }
                        LiveDot(color = dotColor)
                        Text(
                            text = stringResource(R.string.hero_badge),
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 10.sp,
                            color = Color(0xFFE2E8F0),
                        )
                    }
                }
                if (isSyncingCatalog) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        strokeWidth = 2.dp,
                        color = WrtCyan,
                    )
                }
            }

            Column(modifier = Modifier.fillMaxWidth(0.76f)) {
                Text(
                    text = stringResource(R.string.hero_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.hero_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFCBD5E1),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TechBadge(text = "OpenWrt $selectedVersion", accentColor = WrtCyan)
                    if (catalogCount > 0) {
                        TechBadge(text = "$catalogCount dev", accentColor = WrtEmerald)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatPill(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.1f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.25f)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = color,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
