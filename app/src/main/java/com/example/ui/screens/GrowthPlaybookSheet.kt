package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.GrowthSystemData
import com.example.data.GrowthWorksheetRow
import com.example.ui.components.StudioCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GrowthPlaybookSheet(
    weeklyCheckedIds: Set<String>,
    worksheetRows: List<GrowthWorksheetRow>,
    onToggleWeeklyCheck: (String) -> Unit,
    onUpdateWorksheetRow: (Int, GrowthWorksheetRow) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var tabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Roadmap", "7 Niches", "Mistakes", "Checklist", "Worksheet")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .padding(horizontal = 16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "0 Se 100K Tak • 90 Din Ka System",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${weeklyCheckedIds.size}/5 weekly checks completed",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_playbook_sheet"),
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close playbook")
                }
            }

            PrimaryScrollableTabRow(
                selectedTabIndex = tabIndex,
                edgePadding = 0.dp,
                containerColor = MaterialTheme.colorScheme.surface,
            ) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = tabIndex == idx,
                        onClick = { tabIndex = idx },
                        text = { Text(label) },
                        modifier = Modifier.testTag("playbook_tab_$idx"),
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                when (tabIndex) {
                    0 -> {
                        item {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = MaterialTheme.shapes.medium,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = GrowthSystemData.coreNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(12.dp),
                                )
                            }
                        }
                        item {
                            StudioCard {
                                Text(
                                    text = "5 Common Traits (Top Creators)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                GrowthSystemData.fiveCommonTraits.forEachIndexed { idx, trait ->
                                    Text(
                                        text = "${idx + 1}. $trait",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                        items(GrowthSystemData.phases) { phase ->
                            StudioCard(accentBorder = MaterialTheme.colorScheme.primary) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(999.dp),
                                ) {
                                    Text(
                                        text = "${phase.dayRange} • ${phase.title}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                                Text(
                                    text = phase.goal,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                phase.actions.forEach { action ->
                                    Text(
                                        text = "✓ $action",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }

                    1 -> {
                        items(GrowthSystemData.nichePlaybooks) { pb ->
                            StudioCard {
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(999.dp),
                                ) {
                                    Text(
                                        text = pb.niche.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                    )
                                }
                                LabeledLine("Content Pillars", pb.contentPillars)
                                LabeledLine("Hook Style", pb.hookStyle)
                                LabeledLine("Trust Factor", pb.trustFactor)
                            }
                        }
                    }

                    2 -> {
                        items(GrowthSystemData.mistakesAndFixes) { mf ->
                            StudioCard(accentBorder = MaterialTheme.colorScheme.tertiary) {
                                Text(
                                    text = "Mistake: ${mf.mistake}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.tertiary,
                                )
                                Text(
                                    text = "Fix: ${mf.fix}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }

                    3 -> {
                        item {
                            StudioCard {
                                Text(
                                    text = "Weekly Tracking Checklist",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                GrowthSystemData.weeklyChecklist.forEach { (id, label) ->
                                    val checked = id in weeklyCheckedIds
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onToggleWeeklyCheck(id) }
                                            .padding(vertical = 2.dp)
                                            .testTag("weekly_check_$id"),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Checkbox(
                                            checked = checked,
                                            onCheckedChange = { onToggleWeeklyCheck(id) },
                                        )
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    4 -> {
                        item {
                            Text(
                                text = "Is worksheet ko har 30 din mein review karo. Changes auto-save hote hain.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        itemsIndexed(worksheetRows) { index, row ->
                            StudioCard {
                                Text(
                                    text = row.phase,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                OutlinedTextField(
                                    value = row.mainGoal,
                                    onValueChange = { onUpdateWorksheetRow(index, row.copy(mainGoal = it)) },
                                    label = { Text("Main Goal") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("ws_goal_$index"),
                                )
                                OutlinedTextField(
                                    value = row.contentPillars,
                                    onValueChange = { onUpdateWorksheetRow(index, row.copy(contentPillars = it)) },
                                    label = { Text("Content Pillars") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("ws_pillars_$index"),
                                )
                                OutlinedTextField(
                                    value = row.reviewDate,
                                    onValueChange = { onUpdateWorksheetRow(index, row.copy(reviewDate = it)) },
                                    label = { Text("Review Date") },
                                    placeholder = { Text("e.g., 2027-01-22") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("ws_date_$index"),
                                )
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}
