package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ApiKeyChecklistItem
import com.example.data.AutomationBlueprintData
import com.example.data.AutomationPlatform
import com.example.data.BlueprintSection
import com.example.data.CastCharacter
import com.example.data.DepartmentTab
import com.example.data.HttpEndpointSpec
import com.example.data.SampleScriptUiState
import com.example.ui.components.CardHeaderRow
import com.example.ui.components.CopyIconButton
import com.example.ui.components.StudioCard
import com.example.ui.components.departmentAccentColor
import com.example.ui.components.departmentContainerColor
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun AutopilotScreen(
    castCharacters: List<CastCharacter>,
    checkedKeyIds: Set<String>,
    sampleScriptState: SampleScriptUiState,
    onToggleKeyChecked: (String) -> Unit,
    onGenerateSampleScript: (viralReason: String, hookIdea: String, charIds: Set<Long>) -> Unit,
    onDismissSampleError: () -> Unit,
    onCopy: (String, String) -> Unit,
    onShare: (String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeSection by remember { mutableStateOf(BlueprintSection.SHEET) }
    var selectedPlatform by remember { mutableStateOf(AutomationPlatform.N8N) }
    var safetyExpanded by remember { mutableStateOf(false) }
    var expandedHttpId by remember { mutableStateOf<String?>(AutomationBlueprintData.httpEndpoints.first().id) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.auto_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = stringResource(R.string.auto_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Collapsible Safety & Policy Guardrails Banner
            item {
                SafetyGuardrailsBanner(
                    expanded = safetyExpanded,
                    onToggle = { safetyExpanded = !safetyExpanded },
                )
            }

            // 5-Section Switcher (Sheet, Flow, HTTP, Keys, Live D1 Test)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    BlueprintSection.entries.forEach { section ->
                        val selected = section == activeSection
                        val isTest = section == BlueprintSection.TEST
                        val activeColor = if (isTest) {
                            departmentAccentColor(DepartmentTab.DEPT_D)
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                        val activeBg = if (isTest) {
                            departmentContainerColor(DepartmentTab.DEPT_D)
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        }
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { activeSection = section }
                                .testTag("auto_section_${section.name.lowercase()}"),
                            color = if (selected) activeBg else MaterialTheme.colorScheme.surfaceContainer,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) activeColor else MaterialTheme.colorScheme.outlineVariant,
                            ),
                        ) {
                            Text(
                                text = section.shortLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) activeColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            when (activeSection) {
                BlueprintSection.SHEET -> {
                    item {
                        StudioCard(accentBorder = departmentAccentColor(DepartmentTab.DEPT_A)) {
                            CardHeaderRow(
                                title = "Sheet: ${AutomationBlueprintData.sheetName} (A–U)",
                                subtitle = "21 columns • paste Row 1 directly",
                                accentColor = departmentAccentColor(DepartmentTab.DEPT_A),
                            )
                            Text(
                                text = AutomationBlueprintData.csvHeaderRow,
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.small)
                                    .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                                    .padding(10.dp),
                            )
                            FilledTonalButton(
                                onClick = {
                                    onCopy(
                                        AutomationBlueprintData.csvHeaderRow,
                                        "21-column CSV header copied",
                                    )
                                },
                                modifier = Modifier.testTag("copy_sheet_csv_button"),
                            ) {
                                Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Copy 21-Column CSV Row")
                            }
                        }
                    }

                    item {
                        StudioCard(accentBorder = MaterialTheme.colorScheme.primary) {
                            CardHeaderRow(
                                title = "Status Flow (with Manual Gate)",
                                subtitle = "Dept C ONLY picks rows set to Ready_to_Post",
                                accentColor = MaterialTheme.colorScheme.primary,
                            )
                            AutomationBlueprintData.statusFlow.forEachIndexed { idx, step ->
                                val badgeBg = when {
                                    step.isManualGate -> departmentContainerColor(DepartmentTab.DEPT_C)
                                    step.isErrorState -> MaterialTheme.colorScheme.errorContainer
                                    else -> MaterialTheme.colorScheme.primaryContainer
                                }
                                val badgeText = when {
                                    step.isManualGate -> departmentAccentColor(DepartmentTab.DEPT_C)
                                    step.isErrorState -> MaterialTheme.colorScheme.onErrorContainer
                                    else -> MaterialTheme.colorScheme.primary
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(MaterialTheme.shapes.medium)
                                        .background(
                                            if (step.isManualGate) {
                                                badgeBg.copy(alpha = 0.55f)
                                            } else {
                                                MaterialTheme.colorScheme.surfaceContainerHigh
                                            }
                                        )
                                        .then(
                                            if (step.isManualGate) {
                                                Modifier.border(1.dp, badgeText.copy(alpha = 0.6f), MaterialTheme.shapes.medium)
                                            } else {
                                                Modifier
                                            }
                                        )
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Surface(color = badgeBg, shape = RoundedCornerShape(6.dp)) {
                                        Text(
                                            text = step.status,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = badgeText,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = step.setBy,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = step.nextAction,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                if (idx < AutomationBlueprintData.statusFlow.lastIndex - 1) {
                                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                        Icon(Icons.Filled.ArrowDownward, contentDescription = null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(13.dp))
                                    }
                                }
                            }
                        }
                    }

                    items(AutomationBlueprintData.sheetColumns, key = { it.column }) { col ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = col.column,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = col.headerName,
                                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = "• ${col.ownerDept}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary,
                                        )
                                    }
                                    Text(
                                        text = col.purpose,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }

                BlueprintSection.FLOW -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            AutomationPlatform.entries.forEach { platform ->
                                val selected = platform == selectedPlatform
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(MaterialTheme.shapes.medium)
                                        .clickable { selectedPlatform = platform }
                                        .testTag("platform_toggle_${platform.name.lowercase()}"),
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.secondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainer
                                    },
                                    shape = MaterialTheme.shapes.medium,
                                    border = BorderStroke(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.secondary
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant
                                        },
                                    ),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Text(
                                            text = platform.label,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = platform.badge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    val nodes = if (selectedPlatform == AutomationPlatform.N8N) {
                        AutomationBlueprintData.n8nWorkflow
                    } else {
                        AutomationBlueprintData.makeWorkflow
                    }
                    items(nodes, key = { "${selectedPlatform.name}_${it.deptCode}" }) { node ->
                        val accent = departmentAccentColor(deptTabFromCode(node.deptCode))
                        val container = departmentContainerColor(deptTabFromCode(node.deptCode))
                        StudioCard(
                            accentBorder = if (node.isPhaseOne) accent else null,
                        ) {
                            Surface(
                                color = if (node.isPhaseOne) container else MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = RoundedCornerShape(999.dp),
                            ) {
                                Text(
                                    text = node.phaseLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (node.isPhaseOne) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                )
                            }
                            CardHeaderRow(
                                title = node.deptTitle,
                                accentColor = accent,
                                onCopy = {
                                    val copyText = buildString {
                                        appendLine("[${node.phaseLabel}] ${node.deptTitle} (${selectedPlatform.label})")
                                        appendLine("Trigger: ${node.triggerLabel}")
                                        node.steps.forEachIndexed { idx, s -> appendLine("${idx + 1}. $s") }
                                    }
                                    onCopy(copyText, "Dept ${node.deptCode} flow copied")
                                },
                                copyTestTag = "copy_flow_${node.deptCode.lowercase()}",
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(Icons.Filled.Schedule, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
                                Text(node.triggerLabel, style = MaterialTheme.typography.labelSmall, color = accent)
                            }
                            node.steps.forEachIndexed { idx, step ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(MaterialTheme.shapes.small)
                                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text("${idx + 1}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = accent)
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(13.dp))
                                    Text(step, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                BlueprintSection.HTTP -> {
                    item {
                        Text(
                            text = "Phase 1 (D1–D4, C1–C5) listed first. Replace {{...}} placeholders with your keys in n8n or Make.com.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    items(AutomationBlueprintData.httpEndpoints, key = { it.id }) { spec ->
                        HttpEndpointCard(
                            spec = spec,
                            expanded = expandedHttpId == spec.id,
                            onToggleExpand = {
                                expandedHttpId = if (expandedHttpId == spec.id) null else spec.id
                            },
                            onCopy = onCopy,
                        )
                    }
                }

                BlueprintSection.KEYS -> {
                    val coreItems = AutomationBlueprintData.apiKeysChecklist.filter { !it.isOptionalPaid }
                    val paidItems = AutomationBlueprintData.apiKeysChecklist.filter { it.isOptionalPaid }
                    item {
                        val coreDone = coreItems.count { it.id in checkedKeyIds }
                        StudioCard(
                            containerColor = departmentContainerColor(DepartmentTab.DEPT_C),
                            accentBorder = departmentAccentColor(DepartmentTab.DEPT_C),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.Filled.Key, contentDescription = null, tint = departmentAccentColor(DepartmentTab.DEPT_C), modifier = Modifier.size(20.dp))
                                Text(
                                    text = "Free / Low-Budget Core: $coreDone / ${coreItems.size}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            Text(
                                text = "Complete the free stack first for Phase 1 (Dept D + C). Optional paid APIs are listed separately below.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    items(coreItems, key = { it.id }) { item ->
                        ApiKeyRow(item = item, checked = item.id in checkedKeyIds, onToggle = { onToggleKeyChecked(item.id) })
                    }
                    item {
                        Text(
                            text = "Paid (Optional to Start)",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    }
                    items(paidItems, key = { it.id }) { item ->
                        ApiKeyRow(item = item, checked = item.id in checkedKeyIds, onToggle = { onToggleKeyChecked(item.id) })
                    }
                }

                BlueprintSection.TEST -> {
                    item {
                        SampleScriptTesterView(
                            castCharacters = castCharacters,
                            state = sampleScriptState,
                            onGenerate = onGenerateSampleScript,
                            onDismissError = onDismissSampleError,
                            onCopy = onCopy,
                            onShare = onShare,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SafetyGuardrailsBanner(
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    val accent = departmentAccentColor(DepartmentTab.DEPT_C)
    val container = departmentContainerColor(DepartmentTab.DEPT_C)
    Surface(
        color = container.copy(alpha = 0.6f),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .testTag("safety_banner_toggle"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(Icons.Filled.Shield, contentDescription = null, tint = accent, modifier = Modifier.size(19.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Safety & Policy Guardrails (5 Rules)",
                        style = MaterialTheme.typography.titleSmall,
                        color = accent,
                    )
                    Text(
                        text = "Manual approval gate • Private YT default • Own footage only",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Hide safety rules" else "Show safety rules",
                    tint = accent,
                )
            }
            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                Column(
                    modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AutomationBlueprintData.safetyGuardrails.forEachIndexed { idx, rule ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.small)
                                .background(MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.8f))
                                .padding(10.dp),
                        ) {
                            Text(
                                text = "${idx + 1}. ${rule.title}",
                                style = MaterialTheme.typography.labelMedium,
                                color = accent,
                            )
                            Text(
                                text = rule.detail,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ApiKeyRow(
    item: ApiKeyChecklistItem,
    checked: Boolean,
    onToggle: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onToggle)
            .testTag("api_key_item_${item.id}"),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(
            1.dp,
            if (checked) MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.secondary),
            )
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (checked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                        textDecoration = if (checked) TextDecoration.LineThrough else null,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh, shape = RoundedCornerShape(6.dp)) {
                        Text(
                            text = item.tierInfo,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (item.isOptionalPaid) departmentAccentColor(DepartmentTab.DEPT_D) else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
                Text(
                    text = "${item.deptTag} • ${item.purpose}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun HttpEndpointCard(
    spec: HttpEndpointSpec,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onCopy: (String, String) -> Unit,
) {
    val accent = departmentAccentColor(deptTabFromCode(spec.deptCode))
    val container = departmentContainerColor(deptTabFromCode(spec.deptCode))

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(
            width = 1.dp,
            color = if (expanded) accent.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .testTag("http_endpoint_${spec.id}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(color = container, shape = RoundedCornerShape(6.dp)) {
                    Text(
                        text = spec.method,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = spec.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        Surface(
                            color = if (spec.isPhaseOne) container else MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = RoundedCornerShape(4.dp),
                        ) {
                            Text(
                                text = spec.phaseTag,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (spec.isPhaseOne) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                            )
                        }
                    }
                    Text(
                        text = spec.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Collapse endpoint" else "Expand endpoint",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CodeBlockBox("ENDPOINT URL", spec.url, accent, { onCopy(spec.url, "Endpoint URL copied") }, "copy_url_${spec.id}")
                    CodeBlockBox("HEADERS", spec.headersText, accent, { onCopy(spec.headersText, "Headers copied") }, "copy_headers_${spec.id}")
                    CodeBlockBox("JSON BODY / STEPS", spec.bodyJson, accent, { onCopy(spec.bodyJson, "JSON body copied") }, "copy_body_${spec.id}")
                }
            }
        }
    }
}

@Composable
private fun CodeBlockBox(
    label: String,
    content: String,
    accent: Color,
    onCopy: () -> Unit,
    testTag: String,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.small)
            .padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = accent)
            CopyIconButton(onCopy = onCopy, contentDescription = "Copy $label", testTag = testTag, tint = accent)
        }
        Text(
            text = content,
            style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(end = 6.dp),
        )
    }
}

private fun deptTabFromCode(code: String): DepartmentTab = when (code) {
    "A" -> DepartmentTab.DEPT_A
    "B" -> DepartmentTab.DEPT_B
    "D" -> DepartmentTab.DEPT_D
    else -> DepartmentTab.DEPT_C
}
