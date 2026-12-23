package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.TheaterComedy
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AgencyBrief
import com.example.data.DepartmentTab
import com.example.data.GenerateUiState
import com.example.data.PipelineStatus
import com.example.ui.components.StudioCard
import com.example.ui.components.departmentAccentColor
import com.example.ui.components.departmentContainerColor
import com.example.ui.components.formatBriefTimestamp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    briefs: List<AgencyBrief>,
    taskInput: String,
    generateState: GenerateUiState,
    webhookBusy: Boolean,
    weeklyDoneCount: Int,
    onTaskInputChange: (String) -> Unit,
    onRunFullPipeline: (String?) -> Unit,
    onDismissGenerateError: () -> Unit,
    onOpenBrief: (Long) -> Unit,
    onAdvanceStatus: (AgencyBrief, PipelineStatus) -> Unit,
    onDeleteBrief: (Long) -> Unit,
    onSendWebhook: () -> Unit,
    onGetCsvExport: () -> String,
    onGetJsonExport: () -> String,
    onCopy: (String, String) -> Unit,
    onShare: (String, String) -> Unit,
    onOpenPlaybook: () -> Unit,
    onOpenCast: () -> Unit,
    onOpenVault: () -> Unit,
    onOpenAutopilot: () -> Unit,
) {
    var showExportDialog by remember { mutableStateOf(false) }

    val todayKey = remember { SimpleDateFormat("yyyyMMdd", Locale.US).format(Date()) }
    val todaysTrends = remember(briefs, todayKey) {
        val fmt = SimpleDateFormat("yyyyMMdd", Locale.US)
        briefs.count { fmt.format(Date(it.createdAtMillis)) == todayKey }
    }
    val clipsReady = remember(briefs) { briefs.count { it.deptB.strongHook.isNotBlank() } }
    val scripts3dReady = remember(briefs) { briefs.count { it.deptD.scenes.isNotEmpty() } }
    val postsReadyOrScheduled = remember(briefs) {
        briefs.count { it.status == PipelineStatus.READY_TO_POST || it.status == PipelineStatus.PUBLISHED }
    }

    val deptAAccent = departmentAccentColor(DepartmentTab.DEPT_A)
    val deptBAccent = departmentAccentColor(DepartmentTab.DEPT_B)
    val deptDAccent = departmentAccentColor(DepartmentTab.DEPT_D)
    val deptCAccent = departmentAccentColor(DepartmentTab.DEPT_C)

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Hero Banner + Full Auto Pipeline CTA
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(132.dp),
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_agency_hero),
                                contentDescription = "AI Content Agency HQ banner",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                Color.Transparent,
                                                MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.94f),
                                            )
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(16.dp),
                            ) {
                                Text(
                                    text = "CONTROL ROOM • 9:16 REELS & SHORTS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = "4-Department Auto Pipeline",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedTextField(
                                value = taskInput,
                                onValueChange = onTaskInputChange,
                                label = { Text("Topic, Video Idea, or \"Aaj ka task do\"") },
                                placeholder = { Text("e.g., Sheru Bhai chai stall UPI scam comedy twist") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("dashboard_task_input"),
                            )
                            val isRunning = generateState is GenerateUiState.Loading
                            Button(
                                onClick = { onRunFullPipeline(null) },
                                enabled = !isRunning,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("run_full_pipeline_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                ),
                            ) {
                                if (isRunning) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text("Running Dept A → B → D → C...")
                                } else {
                                    Icon(Icons.Filled.RocketLaunch, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Run Full Auto Pipeline")
                                }
                            }

                            AnimatedVisibility(visible = generateState is GenerateUiState.Loading) {
                                val loading = generateState as? GenerateUiState.Loading
                                if (loading != null) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text(
                                                text = loading.statusLabel,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary,
                                            )
                                            Text(
                                                text = "${loading.streamedChars} chars",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        LinearProgressIndicator(
                                            progress = { ((loading.stageIndex + 1) / 4f).coerceIn(0.1f, 1f) },
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                }
                            }

                            if (generateState is GenerateUiState.Error) {
                                Surface(
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = generateState.message,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                            modifier = Modifier.weight(1f),
                                        )
                                        TextButton(
                                            onClick = onDismissGenerateError,
                                            modifier = Modifier.testTag("dismiss_pipeline_error"),
                                        ) {
                                            Text("OK")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4 KPI Cards (2x2 Grid)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        KpiTile(
                            label = "Today's Trends",
                            value = "$todaysTrends",
                            accent = deptAAccent,
                            container = departmentContainerColor(DepartmentTab.DEPT_A),
                            icon = Icons.Filled.TrendingUp,
                            modifier = Modifier.weight(1f),
                        )
                        KpiTile(
                            label = "Clips Ready",
                            value = "$clipsReady",
                            accent = deptBAccent,
                            container = departmentContainerColor(DepartmentTab.DEPT_B),
                            icon = Icons.Filled.MovieCreation,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        KpiTile(
                            label = "3D Scripts Ready",
                            value = "$scripts3dReady",
                            accent = deptDAccent,
                            container = departmentContainerColor(DepartmentTab.DEPT_D),
                            icon = Icons.Filled.AutoAwesome,
                            modifier = Modifier.weight(1f),
                        )
                        KpiTile(
                            label = "Ready / Live",
                            value = "$postsReadyOrScheduled",
                            accent = deptCAccent,
                            container = departmentContainerColor(DepartmentTab.DEPT_C),
                            icon = Icons.Filled.Schedule,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // 90-Day Creator Growth System Banner (from PDF)
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenPlaybook() }
                        .testTag("growth_system_banner"),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MenuBook,
                                contentDescription = "90-Day Growth Guide",
                                tint = MaterialTheme.colorScheme.secondary,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "0 Se 100K Tak • 90-Day System",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "3 Phases, 7 Niche Playbooks, Mistakes & Worksheet ($weeklyDoneCount/5 weekly checks)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open playbook",
                            tint = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
            }

            // Action Toolbar: Export + Webhook + Quick Shortcuts
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = { showExportDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("export_all_button"),
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Export CSV/JSON", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Button(
                        onClick = onSendWebhook,
                        enabled = !webhookBusy,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.tertiary,
                            contentColor = MaterialTheme.colorScheme.onTertiary,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("send_webhook_button"),
                    ) {
                        if (webhookBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onTertiary,
                            )
                        } else {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                        Spacer(Modifier.width(6.dp))
                        Text("Send Webhook", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            // Studio Shortcuts Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    QuickStudioChip(
                        label = "3D Cast",
                        icon = Icons.Filled.TheaterComedy,
                        testTag = "shortcut_cast",
                        onClick = onOpenCast,
                        modifier = Modifier.weight(1f),
                    )
                    QuickStudioChip(
                        label = "Vault",
                        icon = Icons.Filled.FolderSpecial,
                        testTag = "shortcut_vault",
                        onClick = onOpenVault,
                        modifier = Modifier.weight(1f),
                    )
                    QuickStudioChip(
                        label = "Blueprint",
                        icon = Icons.Filled.AccountTree,
                        testTag = "shortcut_blueprint",
                        onClick = onOpenAutopilot,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Content Tracker Table Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Content Tracker (${briefs.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "New → Script → Ready → Published",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (briefs.isEmpty()) {
                item {
                    StudioCard {
                        Text(
                            text = "No pipeline items yet",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Tap \"Run Full Auto Pipeline\" above or hunt trends in Dept A to populate your tracker table.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                items(briefs, key = { it.id }) { brief ->
                    TrackerRowCard(
                        brief = brief,
                        onOpen = { onOpenBrief(brief.id) },
                        onAdvanceStatus = { next -> onAdvanceStatus(brief, next) },
                        onDelete = { onDeleteBrief(brief.id) },
                    )
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    if (showExportDialog) {
        val csvText = remember(briefs) { onGetCsvExport() }
        val jsonText = remember(briefs) { onGetJsonExport() }
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("Export Content Tracker") },
            text = {
                Text(
                    "Export all ${briefs.size} tracker rows as CSV (for Google Sheets) or JSON (for n8n / Make.com).",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onCopy(csvText, "Copied CSV (${briefs.size} rows)")
                        showExportDialog = false
                    },
                    modifier = Modifier.testTag("export_copy_csv"),
                ) { Text("Copy CSV") }
            },
            dismissButton = {
                Row {
                    TextButton(
                        onClick = {
                            onCopy(jsonText, "Copied JSON (${briefs.size} rows)")
                            showExportDialog = false
                        },
                        modifier = Modifier.testTag("export_copy_json"),
                    ) { Text("Copy JSON") }
                    TextButton(
                        onClick = {
                            onShare("AI Content Agency HQ Export", csvText)
                            showExportDialog = false
                        },
                        modifier = Modifier.testTag("export_share_csv"),
                    ) { Text("Share") }
                }
            },
        )
    }
}

@Composable
private fun KpiTile(
    label: String,
    value: String,
    accent: Color,
    container: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = container,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = accent,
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
}

@Composable
private fun QuickStudioChip(
    label: String,
    icon: ImageVector,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clickable(onClick = onClick)
            .testTag(testTag),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun TrackerRowCard(
    brief: AgencyBrief,
    onOpen: () -> Unit,
    onAdvanceStatus: (PipelineStatus) -> Unit,
    onDelete: () -> Unit,
) {
    val (statusAccent, statusContainer) = statusColors(brief.status)
    val nextStatus = when (brief.status) {
        PipelineStatus.NEW_TREND -> PipelineStatus.SCRIPT_READY
        PipelineStatus.SCRIPT_READY -> PipelineStatus.READY_TO_POST
        PipelineStatus.READY_TO_POST -> PipelineStatus.PUBLISHED
        PipelineStatus.PUBLISHED -> null
    }

    StudioCard(
        modifier = Modifier
            .clickable(onClick = onOpen)
            .testTag("tracker_row_${brief.id}"),
        contentPadding = PaddingValues(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = brief.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = formatBriefTimestamp(brief.createdAtMillis),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Surface(
                color = statusContainer,
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, statusAccent.copy(alpha = 0.4f)),
            ) {
                Text(
                    text = brief.status.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = statusAccent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            TextButton(
                onClick = onOpen,
                modifier = Modifier.testTag("tracker_open_${brief.id}"),
            ) {
                Text("Open Brief")
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (nextStatus != null) {
                    TextButton(
                        onClick = { onAdvanceStatus(nextStatus) },
                        modifier = Modifier.testTag("tracker_advance_${brief.id}"),
                    ) {
                        Text("→ ${nextStatus.label}", maxLines = 1)
                    }
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("tracker_delete_${brief.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Delete tracker item",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun statusColors(status: PipelineStatus): Pair<Color, Color> = when (status) {
    PipelineStatus.NEW_TREND ->
        departmentAccentColor(DepartmentTab.DEPT_A) to departmentContainerColor(DepartmentTab.DEPT_A)
    PipelineStatus.SCRIPT_READY ->
        departmentAccentColor(DepartmentTab.DEPT_B) to departmentContainerColor(DepartmentTab.DEPT_B)
    PipelineStatus.READY_TO_POST ->
        departmentAccentColor(DepartmentTab.DEPT_C) to departmentContainerColor(DepartmentTab.DEPT_C)
    PipelineStatus.PUBLISHED ->
        MaterialTheme.colorScheme.secondary to MaterialTheme.colorScheme.secondaryContainer
}
