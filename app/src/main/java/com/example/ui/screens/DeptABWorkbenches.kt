package com.example.ui.screens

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DepartmentTab
import com.example.data.DeptATrendIdea
import com.example.ui.DeptAWorkState
import com.example.ui.DeptBWorkState
import com.example.ui.components.CardHeaderRow
import com.example.ui.components.DepartmentTagPill
import com.example.ui.components.StudioCard
import com.example.ui.components.departmentAccentColor
import com.example.ui.components.departmentContainerColor

private val NicheOptions = listOf(
    "Comedy", "Mystery", "Viral Facts", "Finance", "Real Estate",
    "Vlogs", "Travel", "Gym", "Cooking", "Tech", "Custom",
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DeptATrendsScreen(
    state: DeptAWorkState,
    onSelectNiche: (String) -> Unit,
    onCustomNicheChange: (String) -> Unit,
    onYoutubeUrlChange: (String) -> Unit,
    onFindTopics: () -> Unit,
    onSendToBAndD: (DeptATrendIdea) -> Unit,
    onCopy: (String, String) -> Unit,
) {
    val accent = departmentAccentColor(DepartmentTab.DEPT_A)
    val container = departmentContainerColor(DepartmentTab.DEPT_A)

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                DepartmentTagPill("DEPT A", "Research & Trend Hunter", accent, container)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Viral Topic Finder",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            item {
                StudioCard(accentBorder = accent) {
                    Text(
                        text = "Select Niche",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        NicheOptions.forEach { niche ->
                            FilterChip(
                                selected = state.selectedNiche == niche,
                                onClick = { onSelectNiche(niche) },
                                label = { Text(niche) },
                                modifier = Modifier.testTag("dept_a_niche_${niche.lowercase().replace(" ", "_")}"),
                            )
                        }
                    }

                    if (state.selectedNiche == "Custom") {
                        OutlinedTextField(
                            value = state.customNiche,
                            onValueChange = onCustomNicheChange,
                            label = { Text("Custom Niche") },
                            placeholder = { Text("e.g., Desi Cricket Memes") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dept_a_custom_niche_input"),
                        )
                    }

                    OutlinedTextField(
                        value = state.youtubeUrl,
                        onValueChange = onYoutubeUrlChange,
                        label = { Text("Optional YouTube URL or Reference") },
                        placeholder = { Text("https://youtube.com/watch?v=...") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dept_a_youtube_url_input"),
                    )

                    Button(
                        onClick = onFindTopics,
                        enabled = !state.isLoading,
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = MaterialTheme.colorScheme.onSecondary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("dept_a_find_topics_button"),
                    ) {
                        if (state.isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onSecondary)
                            Spacer(Modifier.width(8.dp))
                            Text("Hunting trends (${state.streamedChars} chars)...")
                        } else {
                            Icon(Icons.Filled.TrendingUp, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Find Viral Topics")
                        }
                    }

                    if (state.error != null) {
                        ErrorBanner(state.error)
                    }
                }
            }

            if (state.ideas.isNotEmpty()) {
                itemsIndexed(state.ideas) { index, idea ->
                    StudioCard(accentBorder = accent) {
                        CardHeaderRow(
                            title = "${index + 1}. ${idea.title}",
                            accentColor = accent,
                            onCopy = {
                                onCopy(
                                    "${idea.title}\nViral Angle: ${idea.viralAngle}\nBest Timestamp: ${idea.bestTimestamp}\nDept D Twist: ${idea.funnyTwist}",
                                    "Copied trend idea #${index + 1}",
                                )
                            },
                            copyTestTag = "dept_a_copy_idea_$index",
                        )
                        LabeledLine("Viral Angle", idea.viralAngle)
                        LabeledLine("Best Timestamp (Dept B)", idea.bestTimestamp)
                        LabeledLine("Funny Cartoon Twist (Dept D)", idea.funnyTwist)
                        Button(
                            onClick = { onSendToBAndD(idea) },
                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = MaterialTheme.colorScheme.onSecondary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("dept_a_send_to_bd_$index"),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Send to B & D")
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
fun DeptBEditorScreen(
    state: DeptBWorkState,
    onInputChange: (String) -> Unit,
    onGenerateGuide: () -> Unit,
    onMarkReadyToPost: () -> Unit,
    onCopy: (String, String) -> Unit,
) {
    val accent = departmentAccentColor(DepartmentTab.DEPT_B)
    val container = departmentContainerColor(DepartmentTab.DEPT_B)

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                DepartmentTagPill("DEPT B", "CapCut Editing & Hook Specialist", accent, container)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Hook & Edit Blueprint",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            item {
                StudioCard(accentBorder = accent) {
                    OutlinedTextField(
                        value = state.topicOrUrl,
                        onValueChange = onInputChange,
                        label = { Text("Topic, Script, or Video URL") },
                        placeholder = { Text("Auto-filled from Dept A or paste your own idea") },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dept_b_input"),
                    )
                    Button(
                        onClick = onGenerateGuide,
                        enabled = !state.isLoading,
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = MaterialTheme.colorScheme.onPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("dept_b_generate_button"),
                    ) {
                        if (state.isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                            Spacer(Modifier.width(8.dp))
                            Text("Crafting edit guide (${state.streamedChars} chars)...")
                        } else {
                            Icon(Icons.Filled.ContentCut, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Generate Hook & Edit Guide")
                        }
                    }
                    if (state.error != null) {
                        ErrorBanner(state.error)
                    }
                }
            }

            val guide = state.guide
            if (guide != null) {
                item {
                    StudioCard(accentBorder = accent) {
                        CardHeaderRow(
                            title = "Strong 3-Second Hook",
                            accentColor = accent,
                            onCopy = { onCopy(guide.strongHook, "Copied 3-second hook") },
                            copyTestTag = "dept_b_copy_hook",
                        )
                        Text(guide.strongHook, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
                item {
                    StudioCard(accentBorder = accent) {
                        CardHeaderRow(
                            title = "Cut & Pacing Guide (CapCut)",
                            accentColor = accent,
                            onCopy = { onCopy(guide.cutAndPacingGuide.joinToString("\n"), "Copied cut & pacing guide") },
                            copyTestTag = "dept_b_copy_pacing",
                        )
                        guide.cutAndPacingGuide.forEachIndexed { idx, step ->
                            Text(
                                text = "${idx + 1}. $step",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
                item {
                    StudioCard(accentBorder = accent) {
                        CardHeaderRow(
                            title = "Stopping Point & Captions",
                            accentColor = accent,
                            onCopy = {
                                onCopy(
                                    "Cliffhanger: ${guide.cliffhangerStoppingPoint}\nCaptions: ${guide.captionStyle}",
                                    "Copied cliffhanger & captions",
                                )
                            },
                            copyTestTag = "dept_b_copy_style",
                        )
                        LabeledLine("Cliffhanger / Stopping Point", guide.cliffhangerStoppingPoint)
                        LabeledLine("Caption Style (Color / Placement)", guide.captionStyle)
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = {
                                    val full = "HOOK: ${guide.strongHook}\n\nPACING:\n${guide.cutAndPacingGuide.joinToString("\n")}\n\nCLIFFHANGER: ${guide.cliffhangerStoppingPoint}\n\nCAPTIONS: ${guide.captionStyle}"
                                    onCopy(full, "Copied full CapCut blueprint")
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("dept_b_copy_all"),
                            ) { Text("Copy All") }
                            Button(
                                onClick = onMarkReadyToPost,
                                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = MaterialTheme.colorScheme.onPrimary),
                                modifier = Modifier
                                    .weight(1.4f)
                                    .height(48.dp)
                                    .testTag("dept_b_mark_ready"),
                            ) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Ready to Post → Dept C", maxLines = 1)
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
internal fun LabeledLine(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
internal fun ErrorBanner(message: String) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.padding(12.dp),
        )
    }
}
