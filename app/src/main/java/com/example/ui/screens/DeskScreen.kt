package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AgencyBrief
import com.example.data.CastCharacter
import com.example.data.DepartmentTab
import com.example.data.GenerateUiState
import com.example.ui.components.CharacterAvatar
import com.example.ui.components.DepartmentTagPill
import com.example.ui.components.StudioCard
import com.example.ui.components.departmentAccentColor
import com.example.ui.components.departmentContainerColor
import com.example.ui.components.formatBriefTimestamp
import com.example.ui.theme.LocalDepartmentColors

@Composable
fun DeskScreen(
    taskInput: String,
    castCharacters: List<CastCharacter>,
    selectedCharacterIds: Set<Long>,
    generateState: GenerateUiState,
    recentBriefs: List<AgencyBrief>,
    isDarkTheme: Boolean,
    onTaskInputChange: (String) -> Unit,
    onToggleCharacter: (Long) -> Unit,
    onLaunchAgency: (String?) -> Unit,
    onDismissError: () -> Unit,
    onOpenBrief: (Long) -> Unit,
    onSeeAllVault: () -> Unit,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val deptPalette = LocalDepartmentColors.current
    val starterIdeas = listOf(
        stringResource(R.string.starter_ideas),
        stringResource(R.string.starter_wedding),
        stringResource(R.string.starter_office),
        stringResource(R.string.starter_chai),
    )

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                AgencyHeroBanner(
                    castCharacters = castCharacters,
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = onToggleTheme,
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DepartmentTagPill("A", "Trend Hunt", deptPalette.deptA, deptPalette.deptAContainer)
                    DepartmentTagPill("B", "CapCut Hook", deptPalette.deptB, deptPalette.deptBContainer)
                    DepartmentTagPill("D", "3D Toon", deptPalette.deptD, deptPalette.deptDContainer)
                    DepartmentTagPill("C", "SEO Pack", deptPalette.deptC, deptPalette.deptCContainer)
                }
            }

            item {
                CommandComposerCard(
                    taskInput = taskInput,
                    starterIdeas = starterIdeas,
                    castCharacters = castCharacters,
                    selectedCharacterIds = selectedCharacterIds,
                    isLoading = generateState is GenerateUiState.Loading,
                    onTaskInputChange = onTaskInputChange,
                    onToggleCharacter = onToggleCharacter,
                    onLaunch = { onLaunchAgency(null) },
                    onQuickPrompt = { prompt -> onLaunchAgency(prompt) },
                )
            }

            item {
                AnimatedVisibility(
                    visible = generateState is GenerateUiState.Loading,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    val loading = generateState as? GenerateUiState.Loading
                    if (loading != null) {
                        PipelineProgressCard(loading)
                    }
                }
            }

            item {
                AnimatedVisibility(
                    visible = generateState is GenerateUiState.Error,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    val err = generateState as? GenerateUiState.Error
                    if (err != null) {
                        ErrorBannerCard(
                            message = err.message,
                            onRetry = { onLaunchAgency(null) },
                            onDismiss = onDismissError,
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.recent_briefs_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    if (recentBriefs.isNotEmpty()) {
                        TextButton(
                            onClick = onSeeAllVault,
                            modifier = Modifier.testTag("see_all_briefs_button"),
                        ) {
                            Text(stringResource(R.string.see_all))
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }

            if (recentBriefs.isEmpty()) {
                item {
                    StudioCard(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            CharacterAvatar(
                                avatarKey = "chai",
                                name = "Chai Dada",
                                size = 56.dp,
                                borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Ready when you are!",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = stringResource(R.string.empty_desk_tip),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            } else {
                items(recentBriefs.take(4), key = { it.id }) { brief ->
                    RecentBriefRowCard(
                        brief = brief,
                        onClick = { onOpenBrief(brief.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun AgencyHeroBanner(
    castCharacters: List<CastCharacter>,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(196.dp)
            .clip(MaterialTheme.shapes.extraLarge)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
                shape = MaterialTheme.shapes.extraLarge,
            ),
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_agency_hero),
            contentDescription = "ReelDesk 3D animation and reels creator desk",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.28f),
                            Color.Black.copy(alpha = 0.58f),
                            Color.Black.copy(alpha = 0.90f),
                        )
                    )
                )
        )

        IconButton(
            onClick = onToggleTheme,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
                .testTag("theme_toggle_button"),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.48f))
                    .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                    contentDescription = stringResource(R.string.toggle_theme_desc),
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.MovieCreation,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = stringResource(R.string.agency_tagline),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White,
                    )
                    Text(
                        text = stringResource(R.string.hero_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f),
                    )
                }
                if (castCharacters.isNotEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy((-10).dp)) {
                        castCharacters.take(3).forEach { character ->
                            CharacterAvatar(
                                avatarKey = character.avatarKey,
                                name = character.name,
                                size = 34.dp,
                                borderColor = Color.White.copy(alpha = 0.85f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CommandComposerCard(
    taskInput: String,
    starterIdeas: List<String>,
    castCharacters: List<CastCharacter>,
    selectedCharacterIds: Set<Long>,
    isLoading: Boolean,
    onTaskInputChange: (String) -> Unit,
    onToggleCharacter: (Long) -> Unit,
    onLaunch: () -> Unit,
    onQuickPrompt: (String) -> Unit,
) {
    StudioCard(
        accentBorder = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
        contentPadding = PaddingValues(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = stringResource(R.string.composer_heading),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            if (taskInput.isNotBlank() && !isLoading) {
                IconButton(
                    onClick = { onTaskInputChange("") },
                    modifier = Modifier.testTag("clear_task_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Clear task input",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        OutlinedTextField(
            value = taskInput,
            onValueChange = onTaskInputChange,
            placeholder = {
                Text(
                    text = stringResource(R.string.composer_placeholder),
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            enabled = !isLoading,
            minLines = 2,
            maxLines = 4,
            shape = MaterialTheme.shapes.medium,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { onLaunch() }),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("task_input_field"),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            starterIdeas.forEachIndexed { idx, idea ->
                SuggestionChip(
                    onClick = { onQuickPrompt(idea) },
                    enabled = !isLoading,
                    label = {
                        Text(
                            text = idea,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                        )
                    },
                    shape = RoundedCornerShape(999.dp),
                    colors = SuggestionChipDefaults.suggestionChipColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    ),
                    modifier = Modifier.testTag("starter_chip_$idx"),
                )
            }
        }

        if (castCharacters.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.cast_selector_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    castCharacters.forEach { character ->
                        val selected = character.id in selectedCharacterIds
                        FilterChip(
                            selected = selected,
                            onClick = { onToggleCharacter(character.id) },
                            enabled = !isLoading,
                            leadingIcon = {
                                CharacterAvatar(
                                    avatarKey = character.avatarKey,
                                    name = character.name,
                                    size = 24.dp,
                                    borderColor = if (selected) {
                                        MaterialTheme.colorScheme.tertiary
                                    } else {
                                        null
                                    },
                                )
                            },
                            label = {
                                Text(
                                    text = character.name,
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            ),
                            modifier = Modifier.testTag("desk_cast_chip_${character.id}"),
                        )
                    }
                }
            }
        }

        Button(
            onClick = onLaunch,
            enabled = !isLoading,
            shape = MaterialTheme.shapes.medium,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("generate_brief_button"),
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.launching_label),
                    style = MaterialTheme.typography.labelLarge,
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.RocketLaunch,
                    contentDescription = null,
                    modifier = Modifier.size(19.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.launch_agency_cta),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun PipelineProgressCard(loading: GenerateUiState.Loading) {
    val stages = listOf(
        DepartmentTab.DEPT_A to "Trends",
        DepartmentTab.DEPT_B to "Hook",
        DepartmentTab.DEPT_D to "3D Toon",
        DepartmentTab.DEPT_C to "SEO",
    )

    StudioCard(
        accentBorder = MaterialTheme.colorScheme.secondary,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = loading.statusLabel,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "${loading.streamedChars} chars",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        LinearProgressIndicator(
            progress = { ((loading.stageIndex + 1) / 4f).coerceIn(0.18f, 0.96f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = departmentAccentColor(stages[loading.stageIndex.coerceIn(0, 3)].first),
            trackColor = MaterialTheme.colorScheme.outlineVariant,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            stages.forEachIndexed { idx, (dept, label) ->
                val done = idx < loading.stageIndex
                val active = idx == loading.stageIndex
                val accent = departmentAccentColor(dept)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (done) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(14.dp),
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) accent else MaterialTheme.colorScheme.outlineVariant
                                )
                        )
                    }
                    Text(
                        text = "${dept.code} $label",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (done || active) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun ErrorBannerCard(
    message: String,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
) {
    StudioCard(
        accentBorder = MaterialTheme.colorScheme.error,
        containerColor = MaterialTheme.colorScheme.errorContainer,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.ErrorOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.size(20.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Agency request failed",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            TextButton(onClick = onDismiss) {
                Text("Dismiss", color = MaterialTheme.colorScheme.onErrorContainer)
            }
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedButton(
                onClick = onRetry,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onErrorContainer),
                modifier = Modifier.testTag("retry_generate_button"),
            ) {
                Text(
                    text = stringResource(R.string.retry_label),
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
        }
    }
}

@Composable
fun RecentBriefRowCard(
    brief: AgencyBrief,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
            .testTag("brief_card_${brief.id}"),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(departmentContainerColor(DepartmentTab.DEPT_B)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "4D",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = departmentAccentColor(DepartmentTab.DEPT_B),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = brief.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = brief.taskInput,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = formatBriefTimestamp(brief.createdAtMillis),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (brief.totalChecksCount > 0) {
                        Text(
                            text = "• ${brief.completedChecksCount}/${brief.totalChecksCount} checks",
                            style = MaterialTheme.typography.labelSmall,
                            color = departmentAccentColor(DepartmentTab.DEPT_C),
                        )
                    }
                }
            }
            Icon(
                imageVector = if (brief.isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                contentDescription = if (brief.isFavorite) "Favorite brief" else "Brief",
                tint = if (brief.isFavorite) {
                    departmentAccentColor(DepartmentTab.DEPT_C)
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
