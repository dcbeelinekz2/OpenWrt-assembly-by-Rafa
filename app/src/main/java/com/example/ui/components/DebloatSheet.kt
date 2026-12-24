package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DebloatGroup
import com.example.data.model.SourceBuildTweaks
import com.example.data.util.PackagePresets
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.WrtAmber
import com.example.ui.theme.WrtCyan
import com.example.ui.theme.WrtEmerald
import com.example.ui.theme.WrtRose

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebloatSheet(
    removedPackages: Set<String>,
    disabledServices: Set<String>,
    sourceTweaks: SourceBuildTweaks,
    onToggleGroup: (DebloatGroup) -> Unit,
    onToggleService: (String) -> Unit,
    onUpdateSourceTweaks: ((SourceBuildTweaks) -> SourceBuildTweaks) -> Unit,
    onApplyDcbeelinekzProfile: () -> Unit,
    onApplyRawList: (String, Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember { mutableIntStateOf(0) }
    var rawPaste by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.90f)
                .padding(horizontal = 16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.CleaningServices,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Очистка и твики ${SourceBuildTweaks.PROFILE_AUTHOR}",
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Закрыть")
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            PrimaryTabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Твики (${sourceTweaks.activeCount})") },
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Пакеты") },
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Службы") },
                )
                Tab(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    text = { Text("Импорт") },
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (selectedTab) {
                0 -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        item {
                            Button(
                                onClick = onApplyDcbeelinekzProfile,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("apply_dcbeelinekz_profile_button"),
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Применить профиль ${SourceBuildTweaks.PROFILE_AUTHOR}")
                            }
                        }

                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                                border = BorderStroke(1.dp, WrtCyan.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                                    Icon(
                                        Icons.Rounded.Info,
                                        contentDescription = null,
                                        tint = WrtCyan,
                                        modifier = Modifier
                                            .size(16.dp)
                                            .padding(top = 2.dp),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Автор профиля: ${SourceBuildTweaks.PROFILE_AUTHOR}. Опции ядра, squashfs и tplinkpart.c применяются в скрипте сборки из исходников (.config). Не отключайте debugfs ядра — пропадёт overlay!",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }

                        item { TweakHeader("Память, Wi-Fi и утилиты") }
                        item {
                            TweakSwitchCard(
                                title = "zram-swap (сжатие RAM)",
                                subtitle = "Оставляет CONFIG_KERNEL_SWAP=y и добавляет пакет zram-swap",
                                badge = "RAM+",
                                checked = sourceTweaks.enableZramSwap,
                                onToggle = { onUpdateSourceTweaks { it.copy(enableZramSwap = !it.enableZramSwap) } },
                            )
                        }
                        item {
                            TweakSwitchCard(
                                title = "PROCD_ZRAM_TMPFS",
                                subtitle = "Сжатие /tmp в оперативной памяти для 32 МБ RAM",
                                badge = "zRAM",
                                checked = sourceTweaks.enableProcdZramTmpfs,
                                onToggle = { onUpdateSourceTweaks { it.copy(enableProcdZramTmpfs = !it.enableProcdZramTmpfs) } },
                            )
                        }
                        item {
                            TweakSwitchCard(
                                title = "Удалить vi, поставить nano",
                                subtitle = "Добавляет nano и убирает vi для удобства редактирования конфигов",
                                checked = sourceTweaks.replaceViWithNano,
                                onToggle = { onUpdateSourceTweaks { it.copy(replaceViWithNano = !it.replaceViWithNano) } },
                            )
                        }
                        item {
                            TweakSwitchCard(
                                title = "Отключить системный журнал (logd)",
                                subtitle = "/etc/init.d/log stop && disable — экономит процессы и RAM",
                                checked = sourceTweaks.disableSysLog,
                                onToggle = { onUpdateSourceTweaks { it.copy(disableSysLog = !it.disableSysLog) } },
                            )
                        }
                        item {
                            TweakSwitchCard(
                                title = "ВКЛ Wi-Fi по умолчанию (OpenWrt-XXXX)",
                                subtitle = "Добавляет 99_wireless_on с SSID из последних 4 символов MAC",
                                badge = "uci",
                                checked = sourceTweaks.wifiAutoOnMacSsid,
                                onToggle = { onUpdateSourceTweaks { it.copy(wifiAutoOnMacSsid = !it.wifiAutoOnMacSsid) } },
                            )
                        }

                        item { TweakHeader("SquashFS (оптимизация CPU/RAM)") }
                        item {
                            TweakSwitchCard(
                                title = "SquashFS блок 256 КБ",
                                subtitle = "TARGET_SQUASHFS_BLOCK_SIZE=256 (меньше нагрузка на CPU)",
                                checked = sourceTweaks.squashfsBlock256,
                                onToggle = { onUpdateSourceTweaks { it.copy(squashfsBlock256 = !it.squashfsBlock256) } },
                            )
                        }
                        item {
                            TweakSwitchCard(
                                title = "Фрагменты кэша SquashFS = 1",
                                subtitle = "SQUASHFS_EMBEDDED=y, FRAGMENT_CACHE_SIZE=1",
                                checked = sourceTweaks.squashfsFragCache1,
                                onToggle = { onUpdateSourceTweaks { it.copy(squashfsFragCache1 = !it.squashfsFragCache1) } },
                            )
                        }

                        item { TweakHeader("Очистка ядра и Wi-Fi (~100–300 КБ)") }
                        item {
                            TweakSwitchCard(
                                title = "Отключить KERNEL_CRASHLOG",
                                subtitle = "# CONFIG_KERNEL_CRASHLOG is not set",
                                checked = sourceTweaks.stripKernelCrashlog,
                                onToggle = { onUpdateSourceTweaks { it.copy(stripKernelCrashlog = !it.stripKernelCrashlog) } },
                            )
                        }
                        item {
                            TweakSwitchCard(
                                title = "Отключить KERNEL_KALLSYMS",
                                subtitle = "Убирает таблицу символов ядра",
                                checked = sourceTweaks.stripKernelKallsyms,
                                onToggle = { onUpdateSourceTweaks { it.copy(stripKernelKallsyms = !it.stripKernelKallsyms) } },
                            )
                        }
                        item {
                            TweakSwitchCard(
                                title = "Отключить KERNEL_DEBUG_INFO / DEBUG_KERNEL",
                                subtitle = "Убирает отладочную информацию ядра",
                                checked = sourceTweaks.stripKernelDebugInfo,
                                onToggle = { onUpdateSourceTweaks { it.copy(stripKernelDebugInfo = !it.stripKernelDebugInfo) } },
                            )
                        }
                        item {
                            TweakSwitchCard(
                                title = "Отключить ELF_CORE / COREDUMP",
                                subtitle = "Убирает дампы памяти упавших процессов",
                                checked = sourceTweaks.stripKernelCoreDump,
                                onToggle = { onUpdateSourceTweaks { it.copy(stripKernelCoreDump = !it.stripKernelCoreDump) } },
                            )
                        }
                        item {
                            TweakSwitchCard(
                                title = "Отключить KERNEL_MAGIC_SYSRQ",
                                subtitle = "Убирает поддержку SysRq в ядре",
                                checked = sourceTweaks.stripKernelSysRq,
                                onToggle = { onUpdateSourceTweaks { it.copy(stripKernelSysRq = !it.stripKernelSysRq) } },
                            )
                        }
                        item {
                            TweakSwitchCard(
                                title = "Отключить MAC80211_DEBUGFS",
                                subtitle = "Не экспортирует отладку Wi-Fi в DebugFS",
                                checked = sourceTweaks.stripMac80211Debugfs,
                                onToggle = { onUpdateSourceTweaks { it.copy(stripMac80211Debugfs = !it.stripMac80211Debugfs) } },
                            )
                        }
                        item {
                            TweakSwitchCard(
                                title = "Отключить MAC80211_MESH (802.11s)",
                                subtitle = "Убирает неиспользуемую поддержку mesh-сетей",
                                checked = sourceTweaks.stripMac80211Mesh,
                                onToggle = { onUpdateSourceTweaks { it.copy(stripMac80211Mesh = !it.stripMac80211Mesh) } },
                            )
                        }

                        item { TweakHeader("Безопасная очистка (без вреда прошивке)") }
                        item {
                            TweakSwitchCard(
                                title = "Глобально выключить IPv6",
                                subtitle = "# CONFIG_IPV6 is not set — уменьшает ядро и библиотеки",
                                badge = "safe",
                                checked = sourceTweaks.disableGlobalIpv6,
                                onToggle = { onUpdateSourceTweaks { it.copy(disableGlobalIpv6 = !it.disableGlobalIpv6) } },
                            )
                        }
                        item {
                            TweakSwitchCard(
                                title = "Убрать отладку userspace",
                                subtitle = "# CONFIG_DEBUG is not set — без debug-символов в пакетах",
                                badge = "safe",
                                checked = sourceTweaks.stripUserspaceDebug,
                                onToggle = { onUpdateSourceTweaks { it.copy(stripUserspaceDebug = !it.stripUserspaceDebug) } },
                            )
                        }
                        item {
                            TweakSwitchCard(
                                title = "Отключить KERNEL_AIO",
                                subtitle = "Асинхронный ввод-вывод (не нужен на простых роутерах)",
                                badge = "safe",
                                checked = sourceTweaks.disableKernelAio,
                                onToggle = { onUpdateSourceTweaks { it.copy(disableKernelAio = !it.disableKernelAio) } },
                            )
                        }
                        item {
                            TweakSwitchCard(
                                title = "Отключить KERNEL_CGROUPS",
                                subtitle = "Контейнерные группы (не используются на 4/32 и 8/64)",
                                badge = "safe",
                                checked = sourceTweaks.disableKernelCgroups,
                                onToggle = { onUpdateSourceTweaks { it.copy(disableKernelCgroups = !it.disableKernelCgroups) } },
                            )
                        }
                        item {
                            TweakSwitchCard(
                                title = "Отключить KERNEL_NAMESPACES",
                                subtitle = "Пространства имён контейнеров (экономия ядра и RAM)",
                                badge = "safe",
                                checked = sourceTweaks.disableKernelNamespaces,
                                onToggle = { onUpdateSourceTweaks { it.copy(disableKernelNamespaces = !it.disableKernelNamespaces) } },
                            )
                        }
                        item {
                            TweakSwitchCard(
                                title = "Отключить KERNEL_PERF_EVENTS",
                                subtitle = "Счётчики профилирования производительности ядра",
                                badge = "safe",
                                checked = sourceTweaks.disableKernelPerfEvents,
                                onToggle = { onUpdateSourceTweaks { it.copy(disableKernelPerfEvents = !it.disableKernelPerfEvents) } },
                            )
                        }
                        item {
                            TweakSwitchCard(
                                title = "Отключить KERNEL_AUDIT",
                                subtitle = "Подсистема аудита ядра (не нужна домашним роутерам)",
                                badge = "safe",
                                checked = sourceTweaks.disableKernelAudit,
                                onToggle = { onUpdateSourceTweaks { it.copy(disableKernelAudit = !it.disableKernelAudit) } },
                            )
                        }
                        item {
                            TweakSwitchCard(
                                title = "Отключить KERNEL_PRINTK_TIME",
                                subtitle = "Убирает метки времени в раннем логе ядра",
                                badge = "safe",
                                checked = sourceTweaks.disableKernelPrintkTime,
                                onToggle = { onUpdateSourceTweaks { it.copy(disableKernelPrintkTime = !it.disableKernelPrintkTime) } },
                            )
                        }
                        item {
                            TweakSwitchCard(
                                title = "Урезать справку BusyBox",
                                subtitle = "# CONFIG_BUSYBOX_CONFIG_FEATURE_VERBOSE_USAGE is not set",
                                badge = "safe",
                                checked = sourceTweaks.stripBusyboxVerboseUsage,
                                onToggle = { onUpdateSourceTweaks { it.copy(stripBusyboxVerboseUsage = !it.stripBusyboxVerboseUsage) } },
                            )
                        }
                        item {
                            TweakSwitchCard(
                                title = "Выключить IPv6 в BusyBox",
                                subtitle = "# CONFIG_BUSYBOX_CONFIG_FEATURE_IPV6 is not set",
                                badge = "safe",
                                checked = sourceTweaks.stripBusyboxIpv6,
                                onToggle = { onUpdateSourceTweaks { it.copy(stripBusyboxIpv6 = !it.stripBusyboxIpv6) } },
                            )
                        }

                        item { TweakHeader("Экспериментально (в оригинале выкл.)") }
                        item {
                            TweakSwitchCard(
                                title = "CONFIG_STRIP_KERNEL_EXPORTS=y",
                                subtitle = "Вырезает неиспользуемые экспорты ядра",
                                badge = "опц.",
                                checked = sourceTweaks.stripKernelExports,
                                onToggle = { onUpdateSourceTweaks { it.copy(stripKernelExports = !it.stripKernelExports) } },
                            )
                        }
                        item {
                            TweakSwitchCard(
                                title = "CONFIG_USE_MKLIBS=y",
                                subtitle = "Урезает неиспользуемые функции библиотек",
                                badge = "опц.",
                                checked = sourceTweaks.useMklibs,
                                onToggle = { onUpdateSourceTweaks { it.copy(useMklibs = !it.useMklibs) } },
                            )
                        }

                        item { TweakHeader("Загрузчик (ОПАСНО)") }
                        item {
                            TweakSwitchCard(
                                title = "Разблокировать запись u-boot",
                                subtitle = "Патчит tplinkpart.c: parts[0].mask_flags = 0 вместо MTD_WRITEABLE",
                                warning = "Риск окирпичивания! Включайте только если нужно шить u-boot.",
                                badge = "danger",
                                checked = sourceTweaks.unlockUBootWrite,
                                onToggle = { onUpdateSourceTweaks { it.copy(unlockUBootWrite = !it.unlockUBootWrite) } },
                            )
                        }
                    }
                }

                1 -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(PackagePresets.debloatGroups, key = { it.id }) { group ->
                            val isEnabled = group.packagesToRemove.all { it in removedPackages }
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onToggleGroup(group) }
                                    .testTag("debloat_group_${group.id}"),
                                shape = RoundedCornerShape(16.dp),
                                color = if (isEnabled) {
                                    MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (isEnabled) WrtRose.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant,
                                ),
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            ) {
                                                Text(
                                                    text = group.title,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                )
                                                TechBadge(
                                                    text = "-${group.approxSavedKb} КБ",
                                                    accentColor = WrtEmerald,
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = group.description,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Switch(
                                            checked = isEnabled,
                                            onCheckedChange = { onToggleGroup(group) },
                                        )
                                    }

                                    Text(
                                        text = group.packagesToRemove.joinToString(" ") { "-$it" },
                                        fontFamily = JetBrainsMonoFamily,
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )

                                    if (group.warning != null) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Rounded.WarningAmber,
                                                contentDescription = null,
                                                tint = WrtAmber,
                                                modifier = Modifier.size(14.dp),
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = group.warning,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = WrtAmber,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        item {
                            Text(
                                text = "Отключённые службы попадут в DISABLED_SERVICES=\"...\" и /etc/init.d/<svc> disable.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 6.dp),
                            )
                        }
                        items(PackagePresets.optionalServices, key = { it.first }) { (service, desc) ->
                            val isDisabled = service in disabledServices
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onToggleService(service) },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = service,
                                            fontFamily = JetBrainsMonoFamily,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = if (isDisabled) WrtRose else MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = desc,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Switch(
                                        checked = isDisabled,
                                        onCheckedChange = { onToggleService(service) },
                                    )
                                }
                            }
                        }
                    }
                }

                3 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "Вставьте список пакетов или целиком команду make image из поста. Парсер сам выделит плюсы и исключения (-пакет).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        OutlinedTextField(
                            value = rawPaste,
                            onValueChange = { rawPaste = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                                .testTag("debloat_raw_paste_input"),
                            placeholder = {
                                Text(
                                    "PACKAGES=\"-ppp -ppp-mod-pppoe -ip6tables -odhcp6c -odhcpd-ipv6only -vi nano zram-swap\""
                                )
                            },
                            textStyle = TextStyle(
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                            ),
                            shape = RoundedCornerShape(14.dp),
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onApplyRawList(rawPaste, false)
                                    rawPaste = ""
                                },
                                enabled = rawPaste.isNotBlank(),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("debloat_merge_button"),
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Text("Дополнить")
                            }
                            Button(
                                onClick = {
                                    onApplyRawList(rawPaste, true)
                                    rawPaste = ""
                                    onDismiss()
                                },
                                enabled = rawPaste.isNotBlank(),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("debloat_replace_button"),
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Text("Заменить")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TweakHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 6.dp),
    )
}

@Composable
private fun TweakSwitchCard(
    title: String,
    subtitle: String,
    checked: Boolean,
    onToggle: () -> Unit,
    badge: String? = null,
    warning: String? = null,
) {
    val isDanger = badge == "danger"
    val borderColor = when {
        checked && isDanger -> WrtRose
        checked -> MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (checked && isDanger) {
            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle),
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Medium,
                        )
                        if (badge != null) {
                            TechBadge(
                                text = if (isDanger) "Риск" else badge,
                                accentColor = if (isDanger) WrtRose else WrtEmerald,
                            )
                        }
                    }
                    Text(
                        text = subtitle,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 10.sp,
                        lineHeight = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Switch(checked = checked, onCheckedChange = { onToggle() })
            }
            if (warning != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = if (isDanger) WrtRose else WrtAmber,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = warning,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isDanger) WrtRose else WrtAmber,
                    )
                }
            }
        }
    }
}
