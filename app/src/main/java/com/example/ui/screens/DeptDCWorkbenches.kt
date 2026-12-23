package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PublishedWithChanges
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AgencyBrief
import com.example.data.CastCharacter
import com.example.data.DepartmentTab
import com.example.data.PipelineStatus
import com.example.ui.DeptCWorkState
import com.example.ui.DeptDWorkState
import com.example.ui.components.CardHeaderRow
import com.example.ui.components.CharacterAvatar
import com.example.ui.components.DepartmentTagPill
import com.example.ui.components.StudioCard
import com.example.ui.components.departmentAccentColor
import com.example.ui.components.departmentContainerColor

@Composable
fun DeptDCartoonScreen(
    state: DeptDWorkState,
    castCharacters: List<CastCharacter>,
    selectedCharacterIds: Set<Long>,
    onToggleCharacter: (Long) -> Unit,
    onAddCustomCharacter: (name: String, role: String, catchphrase: String, visualSpec: String) -> Unit,
    onSituationChange: (String) -> Unit,
    onGenerateScript: () -> Unit,
    onSendToDeptC: () -> Unit,
    onCopy: (String, String) -> Unit,
) {
    val accent = departmentAccentColor(DepartmentTab.DEPT_D)
    val container = departmentContainerColor(DepartmentTab.DEPT_D)
    var showAddCharDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                DepartmentTagPill("DEPT D", "AI 3D Cartoon Comedy Creator", accent, container)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "30s Pixar-Style 3D Reel",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            item {
                StudioCard(accentBorder = accent) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Character Presets (pick up to 3)",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        TextButton(
                            onClick = { showAddCharDialog = true },
                            modifier = Modifier.testTag("dept_d_add_custom_char"),
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Custom")
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        castCharacters.forEach { character ->
                            val selected = character.id in selectedCharacterIds
                            Surface(
                                color = if (selected) container else MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) accent else MaterialTheme.colorScheme.outlineVariant,
                                ),
                                modifier = Modifier
                                    .width(126.dp)
                                    .clickable { onToggleCharacter(character.id) }
                                    .testTag("dept_d_char_${character.id}"),
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    CharacterAvatar(
                                        avatarKey = character.avatarKey,
                                        name = character.name,
                                        size = 44.dp,
                                        borderColor = if (selected) accent else null,
                                    )
                                    Text(
                                        text = character.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = state.situation,
                        onValueChange = onSituationChange,
                        label = { Text("Comedy Situation / Topic") },
                        placeholder = { Text("e.g., Sheru Bhai ka online order galti se Samosa Ninja ne kha liya") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dept_d_situation_input"),
                    )

                    Button(
                        onClick = onGenerateScript,
                        enabled = !state.isLoading,
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = MaterialTheme.colorScheme.onTertiary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("dept_d_generate_button"),
                    ) {
                        if (state.isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onTertiary)
                            Spacer(Modifier.width(8.dp))
                            Text("Directing 4 scenes (${state.streamedChars} chars)...")
                        } else {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Generate 4-Scene 3D Script")
                        }
                    }
                    if (state.error != null) {
                        ErrorBanner(state.error)
                    }
                }
            }

            val script = state.script
            if (script != null) {
                item {
                    StudioCard(accentBorder = accent) {
                        CardHeaderRow(
                            title = script.title,
                            subtitle = "Consistent 3D Cast & Look",
                            accentColor = accent,
                        )
                        script.consistentCharacters.forEach { c ->
                            Text(
                                text = "• ${c.name}: ${c.exactOutfitAndLook}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                items(script.scenes, key = { it.sceneNumber }) { scene ->
                    StudioCard(accentBorder = accent) {
                        CardHeaderRow(
                            title = "Scene ${scene.sceneNumber} • ${scene.roleLabel}",
                            accentColor = accent,
                            onCopy = { onCopy(scene.visualPromptEn, "Copied Scene ${scene.sceneNumber} English prompt") },
                            copyTestTag = "dept_d_copy_prompt_${scene.sceneNumber}",
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = scene.visualPromptEn,
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(10.dp),
                            )
                        }
                        LabeledLine("Hindi / Hinglish Dialogue", scene.hindiDialogue)
                        LabeledLine("SFX / BGM Cue", scene.sfx)
                    }
                }

                item {
                    Button(
                        onClick = onSendToDeptC,
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = MaterialTheme.colorScheme.onTertiary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("dept_d_send_to_c"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Send to Dept C (Ready to Post)")
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    if (showAddCharDialog) {
        AddCustomCharacterDialog(
            onDismiss = { showAddCharDialog = false },
            onCreate = { name, role, phrase, spec ->
                onAddCustomCharacter(name, role, phrase, spec)
                showAddCharDialog = false
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DeptCUploadSeoScreen(
    state: DeptCWorkState,
    briefs: List<AgencyBrief>,
    onSelectBrief: (Long) -> Unit,
    onGenerateSeo: (AgencyBrief) -> Unit,
    onToggleChecklist: (AgencyBrief, Int) -> Unit,
    onMarkPublished: (AgencyBrief) -> Unit,
    onCopy: (String, String) -> Unit,
) {
    val accent = departmentAccentColor(DepartmentTab.DEPT_C)
    val container = departmentContainerColor(DepartmentTab.DEPT_C)

    val readyQueue = remember(briefs) {
        briefs.filter { it.status == PipelineStatus.READY_TO_POST }
    }
    val selectable = readyQueue.ifEmpty { briefs }
    val activeBrief = remember(selectable, state.selectedBriefId) {
        selectable.firstOrNull { it.id == state.selectedBriefId } ?: selectable.firstOrNull()
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                DepartmentTagPill("DEPT C", "Upload, SEO & Account Management", accent, container)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Publish Queue & SEO",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            if (activeBrief == null) {
                item {
                    StudioCard(accentBorder = accent) {
                        Text(
                            text = "No reels ready yet",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Mark a reel \"Ready to Post\" from Dept B or Dept D (or run the Full Auto Pipeline on Home).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                item {
                    StudioCard(accentBorder = accent) {
                        Text(
                            text = if (readyQueue.isNotEmpty()) {
                                "Ready to Post Queue (${readyQueue.size})"
                            } else {
                                "All Drafts (${briefs.size}) — mark items Ready to Post to queue them"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            selectable.take(8).forEach { b ->
                                FilterChip(
                                    selected = b.id == activeBrief.id,
                                    onClick = { onSelectBrief(b.id) },
                                    label = { Text(b.title.take(22), maxLines = 1) },
                                    modifier = Modifier.testTag("dept_c_pick_${b.id}"),
                                )
                            }
                        }

                        Button(
                            onClick = { onGenerateSeo(activeBrief) },
                            enabled = !state.isLoading,
                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = MaterialTheme.colorScheme.onPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("dept_c_generate_seo_button"),
                        ) {
                            if (state.isLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                                Spacer(Modifier.width(8.dp))
                                Text("Packaging SEO (${state.streamedChars} chars)...")
                            } else {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Generate SEO Package")
                            }
                        }
                        if (state.error != null) ErrorBanner(state.error)
                    }
                }

                val seo = activeBrief.deptC
                item {
                    StudioCard(accentBorder = accent) {
                        CardHeaderRow(
                            title = "Cover Text & Caption",
                            accentColor = accent,
                            onCopy = {
                                onCopy("${seo.thumbnailCoverText}\n\n${seo.catchyCaptionHinglish}\n\n${seo.hashtags.joinToString(" ")}", "Copied caption & hashtags")
                            },
                            copyTestTag = "dept_c_copy_caption",
                        )
                        LabeledLine("Thumbnail / Cover Text", seo.thumbnailCoverText.ifBlank { "Tap Generate SEO Package" })
                        LabeledLine("Hinglish Caption", seo.catchyCaptionHinglish.ifBlank { "—" })
                        LabeledLine("Hashtags", seo.hashtags.joinToString(" ").ifBlank { "—" })
                        LabeledLine("Keywords (CSV)", seo.searchableKeywords.joinToString(", ").ifBlank { "—" })
                    }
                }

                if (seo.commentReplies.isNotEmpty()) {
                    item {
                        StudioCard(accentBorder = accent) {
                            CardHeaderRow(
                                title = "3 Comment Reply Templates",
                                accentColor = accent,
                                onCopy = { onCopy(seo.commentReplies.joinToString("\n"), "Copied comment replies") },
                                copyTestTag = "dept_c_copy_replies",
                            )
                            seo.commentReplies.forEachIndexed { idx, reply ->
                                Text("${idx + 1}. $reply", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }

                item {
                    StudioCard(accentBorder = accent) {
                        Text(
                            text = "Daily Account Check Checklist",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        seo.dailyChecklist.forEachIndexed { idx, item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onToggleChecklist(activeBrief, idx) }
                                    .padding(vertical = 2.dp)
                                    .testTag("dept_c_check_$idx"),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Checkbox(
                                    checked = item.isChecked,
                                    onCheckedChange = { onToggleChecklist(activeBrief, idx) },
                                )
                                Text(
                                    text = item.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }

                item {
                    val alreadyPublished = activeBrief.status == PipelineStatus.PUBLISHED
                    Button(
                        onClick = { onMarkPublished(activeBrief) },
                        enabled = !alreadyPublished,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("dept_c_mark_published"),
                    ) {
                        Icon(
                            if (alreadyPublished) Icons.Filled.CheckCircle else Icons.Filled.PublishedWithChanges,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(if (alreadyPublished) "Published ✓" else "Mark as Published")
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun AddCustomCharacterDialog(
    onDismiss: () -> Unit,
    onCreate: (name: String, role: String, phrase: String, spec: String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("") }
    var phrase by remember { mutableStateOf("") }
    var visual by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Mohalla 3D Character") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    placeholder = { Text("e.g., Pappu Auto Wala") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("custom_char_name"),
                )
                OutlinedTextField(
                    value = role,
                    onValueChange = { role = it },
                    label = { Text("Role Tag") },
                    placeholder = { Text("e.g., Speedster Storyteller") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = phrase,
                    onValueChange = { phrase = it },
                    label = { Text("Catchphrase") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = visual,
                    onValueChange = { visual = it },
                    label = { Text("Exact Outfit & Look (English)") },
                    placeholder = { Text("3D Pixar-style auto driver in khaki uniform, green scarf...") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth().testTag("custom_char_visual"),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onCreate(name, role, phrase, visual) },
                enabled = name.isNotBlank() && visual.isNotBlank(),
                modifier = Modifier.testTag("custom_char_save"),
            ) { Text("Save Character") }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
