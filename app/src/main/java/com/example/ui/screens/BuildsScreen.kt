package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.BuildImage
import com.example.data.model.BuildRecord
import com.example.data.model.BuildStatus
import com.example.ui.components.BuildStatusBadge
import com.example.ui.components.MonospaceCodeBlock
import com.example.ui.components.TechBadge
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.WrtCyan
import com.example.ui.theme.WrtEmerald
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BuildsScreen(
    records: List<BuildRecord>,
    activeLogsBuild: BuildRecord?,
    onDownloadImage: (BuildRecord, BuildImage) -> Unit,
    onCopySha: (String) -> Unit,
    onOpenLogs: (BuildRecord?) -> Unit,
    onRefreshBuild: (String) -> Unit,
    onCloneToBuilder: (BuildRecord) -> Unit,
    onDeleteBuild: (String) -> Unit,
    onCopyLogs: (String) -> Unit,
    onGoToBuilder: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        if (records.isEmpty()) {
            EmptyBuildsState(onGoToBuilder = onGoToBuilder)
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = stringResource(R.string.builds_title),
                            style = MaterialTheme.typography.headlineSmall,
                        )
                        Text(
                            text = "Всего записей: ${records.size}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                items(records, key = { it.requestHash }) { record ->
                    BuildRecordCard(
                        record = record,
                        onDownloadImage = { img -> onDownloadImage(record, img) },
                        onCopySha = onCopySha,
                        onOpenLogs = { onOpenLogs(record) },
                        onRefresh = { onRefreshBuild(record.requestHash) },
                        onClone = { onCloneToBuilder(record) },
                        onDelete = { onDeleteBuild(record.requestHash) },
                    )
                }
            }
        }
    }

    if (activeLogsBuild != null) {
        AlertDialog(
            onDismissRequest = { onOpenLogs(null) },
            title = { Text(stringResource(R.string.builds_logs_title)) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (activeLogsBuild.buildCommand.isNotBlank()) {
                        Text(
                            text = "Команда сервера:",
                            style = MaterialTheme.typography.labelLarge,
                        )
                        MonospaceCodeBlock(code = activeLogsBuild.buildCommand)
                    }
                    Text(
                        text = "Вывод ImageBuilder:",
                        style = MaterialTheme.typography.labelLarge,
                    )
                    MonospaceCodeBlock(
                        code = activeLogsBuild.buildLogs.ifBlank {
                            stringResource(R.string.builds_logs_empty)
                        }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { onCopyLogs(activeLogsBuild.buildLogs) },
                    enabled = activeLogsBuild.buildLogs.isNotBlank(),
                ) {
                    Text(stringResource(R.string.action_copy))
                }
            },
            dismissButton = {
                TextButton(onClick = { onOpenLogs(null) }) {
                    Text(stringResource(R.string.action_close))
                }
            },
        )
    }
}

@Composable
private fun BuildRecordCard(
    record: BuildRecord,
    onDownloadImage: (BuildImage) -> Unit,
    onCopySha: (String) -> Unit,
    onOpenLogs: () -> Unit,
    onRefresh: () -> Unit,
    onClone: () -> Unit,
    onDelete: () -> Unit,
) {
    val dateFormat = SimpleDateFormat("dd.MM HH:mm", Locale.getDefault())
    val timeLabel = dateFormat.format(Date(record.createdAt))

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("build_card_${record.requestHash.take(8)}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = 1.dp,
            color = when (record.status) {
                BuildStatus.DONE -> WrtEmerald.copy(alpha = 0.4f)
                BuildStatus.BUILDING -> WrtCyan.copy(alpha = 0.45f)
                else -> MaterialTheme.colorScheme.outlineVariant
            },
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = record.deviceTitle,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TechBadge(text = "v${record.version}")
                        TechBadge(text = "${record.target}/${record.subtarget}", accentColor = WrtCyan)
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                BuildStatusBadge(status = record.status, queuePosition = record.queuePosition)
            }

            if (record.status.isActive) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp)),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "hash: ${record.requestHash.take(12)}… • пакетов: ${record.packages.size}",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = timeLabel,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (record.status == BuildStatus.FAILED && record.detail.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = record.detail,
                        modifier = Modifier.padding(10.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                    )
                }
            }

            if (record.images.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.builds_images_title),
                        style = MaterialTheme.typography.labelLarge,
                        color = WrtEmerald,
                    )
                    record.images.forEach { image ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = image.name,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        if (image.type.isNotBlank()) {
                                            TechBadge(text = image.type, accentColor = WrtEmerald)
                                        }
                                        if (image.filesystem.isNotBlank()) {
                                            TechBadge(text = image.filesystem, accentColor = WrtCyan)
                                        }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (image.sha256.isNotBlank()) {
                                            IconButton(
                                                onClick = { onCopySha(image.sha256) },
                                                modifier = Modifier.testTag("copy_sha_${image.type}"),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.ContentCopy,
                                                    contentDescription = stringResource(R.string.cd_copy_hash),
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                        }
                                        Button(
                                            onClick = { onDownloadImage(image) },
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.testTag("download_image_${image.type}"),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Download,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(stringResource(R.string.builds_action_download))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = onOpenLogs) {
                        Icon(Icons.Rounded.Terminal, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.builds_action_logs))
                    }
                    TextButton(onClick = onClone) {
                        Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.builds_action_clone))
                    }
                }
                Row {
                    if (record.status.isActive) {
                        IconButton(onClick = onRefresh) {
                            Icon(
                                imageVector = Icons.Rounded.Sync,
                                contentDescription = stringResource(R.string.builds_action_refresh),
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.builds_action_delete),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyBuildsState(onGoToBuilder: () -> Unit) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_empty_builds_1798118111853)
    } else {
        null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        AsyncImage(
            model = R.drawable.img_empty_builds_1798118111853,
            contentDescription = stringResource(R.string.cd_empty_builds),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(180.dp)
                .clip(RoundedCornerShape(24.dp)),
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = stringResource(R.string.builds_empty_title),
            style = MaterialTheme.typography.headlineSmall,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.builds_empty_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(20.dp))
        OutlinedButton(onClick = onGoToBuilder, shape = RoundedCornerShape(14.dp)) {
            Text("Перейти к сборке")
        }
    }
}
