package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CastCharacter
import com.example.data.DepartmentTab
import com.example.data.SampleCartoonScript
import com.example.data.SampleScriptUiState
import com.example.ui.components.CardHeaderRow
import com.example.ui.components.CharacterAvatar
import com.example.ui.components.StudioCard
import com.example.ui.components.departmentAccentColor
import com.example.ui.components.departmentContainerColor
import com.example.ui.theme.JetBrainsMonoFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SampleScriptTesterView(
    castCharacters: List<CastCharacter>,
    state: SampleScriptUiState,
    onGenerate: (viralReason: String, hookIdea: String, charIds: Set<Long>) -> Unit,
    onDismissError: () -> Unit,
    onCopy: (String, String) -> Unit,
    onShare: (String, String) -> Unit,
) {
    val accent = departmentAccentColor(DepartmentTab.DEPT_D)
    val container = departmentContainerColor(DepartmentTab.DEPT_D)

    var viralReason by remember { mutableStateOf("") }
    var hookIdea by remember { mutableStateOf("") }
    var selectedIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var showRawJson by remember { mutableStateOf(true) }

    LaunchedEffect(castCharacters) {
        if (selectedIds.isEmpty() && castCharacters.isNotEmpty()) {
            val lionPanda = castCharacters.filter {
                it.avatarKey == "sheru_lion" || it.avatarKey == "samosa_panda"
            }.map { it.id }.toSet()
            selectedIds = lionPanda.ifEmpty { castCharacters.take(2).map { it.id }.toSet() }
        }
    }

    val isLoading = state is SampleScriptUiState.Loading

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        StudioCard(accentBorder = accent) {
            CardHeaderRow(
                title = "Live Dept D (Module D1) JSON Tester",
                subtitle = "Tests exact n8n schema • <= 25 words/scene • safe prompts",
                accentColor = accent,
            )

            // Quick Character Pair Switchers
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val lionPandaIds = castCharacters
                    .filter { it.avatarKey == "sheru_lion" || it.avatarKey == "samosa_panda" }
                    .map { it.id }.toSet()
                val mohallaIds = castCharacters
                    .filter { it.avatarKey == "sheru" || it.avatarKey == "samosa" }
                    .map { it.id }.toSet()

                if (lionPandaIds.isNotEmpty()) {
                    SuggestionChip(
                        onClick = { selectedIds = lionPandaIds },
                        enabled = !isLoading,
                        label = { Text("Pair: Lion + Panda") },
                        modifier = Modifier.testTag("pair_lion_panda_chip"),
                    )
                }
                if (mohallaIds.isNotEmpty()) {
                    SuggestionChip(
                        onClick = { selectedIds = mohallaIds },
                        enabled = !isLoading,
                        label = { Text("Pair: Mohalla + Crispy") },
                        modifier = Modifier.testTag("pair_mohalla_chip"),
                    )
                }
                SuggestionChip(
                    onClick = {
                        viralReason = "Chai stall par achanak suspense mystery twist jo sabko funny aur relatable lage"
                        hookIdea = "Ruko! Is cutting chai ke bill ke peeche ek secret map tha!"
                    },
                    enabled = !isLoading,
                    label = { Text("Fill Sample Trend") },
                    modifier = Modifier.testTag("fill_sample_trend_chip"),
                )
            }

            if (castCharacters.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    castCharacters.forEach { character ->
                        val selected = character.id in selectedIds
                        FilterChip(
                            selected = selected,
                            onClick = {
                                selectedIds = if (selected) {
                                    selectedIds - character.id
                                } else {
                                    selectedIds + character.id
                                }
                            },
                            enabled = !isLoading,
                            leadingIcon = {
                                CharacterAvatar(
                                    avatarKey = character.avatarKey,
                                    name = character.name,
                                    size = 22.dp,
                                )
                            },
                            label = {
                                Text(
                                    text = character.name,
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            },
                            modifier = Modifier.testTag("tester_cast_chip_${character.id}"),
                        )
                    }
                }
            }

            OutlinedTextField(
                value = viralReason,
                onValueChange = { viralReason = it },
                enabled = !isLoading,
                label = { Text("Trend idea / Viral_Reason") },
                placeholder = { Text("e.g., Chai stall mystery jo funny twist par khatam ho") },
                minLines = 2,
                maxLines = 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tester_viral_reason_input"),
            )

            OutlinedTextField(
                value = hookIdea,
                onValueChange = { hookIdea = it },
                enabled = !isLoading,
                label = { Text("Hook idea / Hook_Line") },
                placeholder = { Text("e.g., Arre! Is samosa mein aalu nahi, ek chithi thi!") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tester_hook_input"),
            )

            Button(
                onClick = { onGenerate(viralReason, hookIdea, selectedIds) },
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    contentColor = Color.White,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("generate_sample_json_button"),
            ) {
                if (state is SampleScriptUiState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = Color.White,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generating JSON (${state.streamedChars} chars)…")
                } else {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generate Sample Script JSON")
                }
            }
        }

        if (state is SampleScriptUiState.Error) {
            StudioCard(
                accentBorder = MaterialTheme.colorScheme.error,
                containerColor = MaterialTheme.colorScheme.errorContainer,
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ErrorOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismissError) {
                        Text("Dismiss", color = MaterialTheme.colorScheme.onErrorContainer)
                    }
                    OutlinedButton(
                        onClick = { onGenerate(viralReason, hookIdea, selectedIds) },
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onErrorContainer),
                        modifier = Modifier.testTag("retry_sample_json_button"),
                    ) {
                        Text("Retry", color = MaterialTheme.colorScheme.onErrorContainer)
                    }
                }
            }
        }

        if (state is SampleScriptUiState.Success) {
            SampleScriptResultCard(
                script = state.script,
                showRawJson = showRawJson,
                accent = accent,
                container = container,
                onToggleMode = { showRawJson = it },
                onCopy = onCopy,
                onShare = onShare,
            )
        }
    }
}

@Composable
private fun SampleScriptResultCard(
    script: SampleCartoonScript,
    showRawJson: Boolean,
    accent: Color,
    container: Color,
    onToggleMode: (Boolean) -> Unit,
    onCopy: (String, String) -> Unit,
    onShare: (String, String) -> Unit,
) {
    StudioCard(accentBorder = accent) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = script.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "${script.scenes.size} scenes • ${script.caption.length}/100 caption chars",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                )
            }
            IconButton(
                onClick = { onCopy(script.rawPrettyJson, "Script_JSON copied") },
                modifier = Modifier.testTag("copy_sample_json_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.ContentCopy,
                    contentDescription = "Copy Script JSON",
                    tint = accent,
                )
            }
            IconButton(
                onClick = { onShare(script.title, script.rawPrettyJson) },
                modifier = Modifier.testTag("share_sample_json_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Share,
                    contentDescription = "Share Script JSON",
                    tint = accent,
                )
            }
        }

        // Toggle Raw JSON vs 4-Scene Preview
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onToggleMode(true) }
                    .testTag("tester_mode_json"),
                color = if (showRawJson) container else MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(
                    1.dp,
                    if (showRawJson) accent else MaterialTheme.colorScheme.outlineVariant,
                ),
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Code, contentDescription = null, modifier = Modifier.size(16.dp), tint = if (showRawJson) accent else MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Raw JSON", style = MaterialTheme.typography.labelMedium, color = if (showRawJson) accent else MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onToggleMode(false) }
                    .testTag("tester_mode_preview"),
                color = if (!showRawJson) container else MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(
                    1.dp,
                    if (!showRawJson) accent else MaterialTheme.colorScheme.outlineVariant,
                ),
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.ViewAgenda, contentDescription = null, modifier = Modifier.size(16.dp), tint = if (!showRawJson) accent else MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("4-Scene Preview", style = MaterialTheme.typography.labelMedium, color = if (!showRawJson) accent else MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        AnimatedContent(
            targetState = showRawJson,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "tester_view_switch",
        ) { raw ->
            if (raw) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.small)
                        .horizontalScroll(rememberScrollState())
                        .padding(12.dp),
                ) {
                    Text(
                        text = script.rawPrettyJson,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        color = container,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("HOOK_LINE (0-3s)", style = MaterialTheme.typography.labelSmall, color = accent)
                            Text(script.hookLine, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                    script.scenes.forEach { scene ->
                        val wordCount = scene.dialogue.trim().split(Regex("\\s+")).count { it.isNotBlank() }
                        val underLimit = wordCount <= 25
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.medium)
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Scene ${scene.id}: ${scene.name}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = accent,
                                )
                                Surface(
                                    color = if (underLimit) {
                                        departmentContainerColor(DepartmentTab.DEPT_A)
                                    } else {
                                        MaterialTheme.colorScheme.errorContainer
                                    },
                                    shape = RoundedCornerShape(999.dp),
                                ) {
                                    Text(
                                        text = "$wordCount / 25 words",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (underLimit) {
                                            departmentAccentColor(DepartmentTab.DEPT_A)
                                        } else {
                                            MaterialTheme.colorScheme.onErrorContainer
                                        },
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    )
                                }
                            }
                            Text(
                                text = "Dialogue: \"${scene.dialogue}\"",
                                style = MaterialTheme.typography.bodyMedium,
                                fontStyle = FontStyle.Italic,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Visual: ${scene.visual}",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "Camera: ${scene.camera}",
                                style = MaterialTheme.typography.labelSmall,
                                color = departmentAccentColor(DepartmentTab.DEPT_B),
                            )
                        }
                    }
                    Text(
                        text = "Caption: ${script.caption}\nHashtags: ${script.hashtags.joinToString(" ")}\nKeywords: ${script.keywords.joinToString(", ")}",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
