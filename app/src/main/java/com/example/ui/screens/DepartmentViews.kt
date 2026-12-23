package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MovieFilter
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.Subtitles
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CartoonScene
import com.example.data.CastCharacter
import com.example.data.DepartmentTab
import com.example.data.DeptAResearch
import com.example.data.DeptBEditing
import com.example.data.DeptCUpload
import com.example.data.DeptDCartoon
import com.example.ui.components.CardHeaderRow
import com.example.ui.components.CharacterAvatar
import com.example.ui.components.CopyIconButton
import com.example.ui.components.StudioCard
import com.example.ui.components.departmentAccentColor
import com.example.ui.components.departmentContainerColor
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun DeptAView(
    deptA: DeptAResearch,
    onCopy: (String, String) -> Unit,
    onJumpToDeptB: () -> Unit,
    onJumpToDeptD: () -> Unit,
) {
    val accent = departmentAccentColor(DepartmentTab.DEPT_A)
    val container = departmentContainerColor(DepartmentTab.DEPT_A)

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        StudioCard(accentBorder = accent) {
            CardHeaderRow(
                title = "1. Trending Topic / Video Concept",
                subtitle = "Comedy / mystery radar • Hindi / Hinglish",
                accentColor = accent,
                onCopy = { onCopy(deptA.trendingTopicIdea, "Topic concept copied") },
                copyTestTag = "copy_depta_topic",
            )
            Text(
                text = deptA.trendingTopicIdea,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        StudioCard(containerColor = container, accentBorder = accent) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.TrendingUp,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "2. Viral Angle (1 Line)",
                    style = MaterialTheme.typography.labelLarge,
                    color = accent,
                )
            }
            Text(
                text = deptA.whyViralOneLine,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        StudioCard {
            CardHeaderRow(
                title = "3. Best Timestamp / Moment (Dept B)",
                accentColor = departmentAccentColor(DepartmentTab.DEPT_B),
                onCopy = { onCopy(deptA.bestTimestampMoment, "Timestamp copied") },
                copyTestTag = "copy_depta_timestamp",
            )
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Schedule,
                    contentDescription = null,
                    tint = departmentAccentColor(DepartmentTab.DEPT_B),
                    modifier = Modifier.padding(top = 2.dp).size(18.dp),
                )
                Text(
                    text = deptA.bestTimestampMoment,
                    style = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            FilledTonalButton(
                onClick = onJumpToDeptB,
                modifier = Modifier.testTag("jump_to_dept_b_button"),
            ) {
                Text("Open Dept B Edit Guide")
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
            }
        }

        StudioCard(accentBorder = departmentAccentColor(DepartmentTab.DEPT_D)) {
            CardHeaderRow(
                title = "4. Funny Cartoon Twist (Dept D)",
                subtitle = "3D Pixar comedy adaptation",
                accentColor = departmentAccentColor(DepartmentTab.DEPT_D),
                onCopy = { onCopy(deptA.deptDTwistIdea, "Twist idea copied") },
                copyTestTag = "copy_depta_twist",
            )
            Text(
                text = deptA.deptDTwistIdea,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            FilledTonalButton(
                onClick = onJumpToDeptD,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = departmentContainerColor(DepartmentTab.DEPT_D),
                    contentColor = departmentAccentColor(DepartmentTab.DEPT_D),
                ),
                modifier = Modifier.testTag("jump_to_dept_d_button"),
            ) {
                Text("Open Dept D 3D Cartoon")
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
fun DeptBView(
    deptB: DeptBEditing,
    onCopy: (String, String) -> Unit,
) {
    val accent = departmentAccentColor(DepartmentTab.DEPT_B)
    val container = departmentContainerColor(DepartmentTab.DEPT_B)

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        StudioCard(containerColor = container, accentBorder = accent) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "1. STRONG HOOK (0-3 SEC)",
                        style = MaterialTheme.typography.labelLarge,
                        color = accent,
                    )
                }
                CopyIconButton(
                    onCopy = { onCopy(deptB.strongHook, "Hook copied") },
                    contentDescription = "Copy hook line",
                    testTag = "copy_deptb_hook",
                    tint = accent,
                )
            }
            Text(
                text = deptB.strongHook,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        StudioCard {
            CardHeaderRow(
                title = "2. CapCut Cut & Pacing Guide",
                subtitle = "Zooms, SFX & meme timing",
                accentColor = accent,
                onCopy = {
                    val text = deptB.cutAndPacingGuide.mapIndexed { i, s -> "${i + 1}. $s" }.joinToString("\n")
                    onCopy(text, "Pacing guide copied")
                },
                copyTestTag = "copy_deptb_pacing",
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                deptB.cutAndPacingGuide.forEachIndexed { idx, beat ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "${idx + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = accent,
                            )
                        }
                        Text(
                            text = beat,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        StudioCard(accentBorder = departmentAccentColor(DepartmentTab.DEPT_D)) {
            CardHeaderRow(
                title = "3. Stopping Point / Cliffhanger",
                subtitle = "Drives comments & Part 2 requests",
                accentColor = departmentAccentColor(DepartmentTab.DEPT_D),
                onCopy = { onCopy(deptB.cliffhangerStoppingPoint, "Cliffhanger copied") },
                copyTestTag = "copy_deptb_cliffhanger",
            )
            Text(
                text = deptB.cliffhangerStoppingPoint,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        StudioCard {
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
                        imageVector = Icons.Outlined.Subtitles,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "4. Captions Style (Color / Placement)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                CopyIconButton(
                    onCopy = { onCopy(deptB.captionStyle, "Caption style copied") },
                    contentDescription = "Copy caption style",
                    testTag = "copy_deptb_caption_style",
                    tint = accent,
                )
            }
            Text(
                text = deptB.captionStyle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun DeptDView(
    deptD: DeptDCartoon,
    castCharacters: List<CastCharacter>,
    onCopy: (String, String) -> Unit,
) {
    val accent = departmentAccentColor(DepartmentTab.DEPT_D)

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        StudioCard(
            containerColor = departmentContainerColor(DepartmentTab.DEPT_D),
            accentBorder = accent,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.MovieFilter,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "30s • 9:16 • 3D Pixar Comedy",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                )
            }
            Text(
                text = deptD.title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        if (deptD.consistentCharacters.isNotEmpty()) {
            StudioCard {
                CardHeaderRow(
                    title = "Consistent Character Lock",
                    subtitle = "Paste across video tool for identical look",
                    accentColor = accent,
                )
                deptD.consistentCharacters.forEach { spec ->
                    val matchedAvatar = castCharacters.firstOrNull {
                        spec.name.contains(it.name, ignoreCase = true) ||
                            it.name.contains(spec.name, ignoreCase = true)
                    }?.avatarKey ?: when {
                        spec.name.contains("sheru", ignoreCase = true) -> "sheru"
                        spec.name.contains("samosa", ignoreCase = true) -> "samosa"
                        spec.name.contains("chai", ignoreCase = true) -> "chai"
                        else -> "custom"
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        CharacterAvatar(
                            avatarKey = matchedAvatar,
                            name = spec.name,
                            size = 46.dp,
                            borderColor = accent.copy(alpha = 0.7f),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = spec.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = spec.exactOutfitAndLook,
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        CopyIconButton(
                            onCopy = { onCopy("${spec.name}: ${spec.exactOutfitAndLook}", "${spec.name} prompt copied") },
                            contentDescription = "Copy ${spec.name} character spec",
                            testTag = "copy_char_lock_${spec.name.lowercase().replace(" ", "_")}",
                            tint = accent,
                        )
                    }
                }
            }
        }

        deptD.scenes.forEach { scene ->
            CartoonSceneCard(
                scene = scene,
                accent = accent,
                onCopy = onCopy,
            )
        }
    }
}

@Composable
private fun CartoonSceneCard(
    scene: CartoonScene,
    accent: Color,
    onCopy: (String, String) -> Unit,
) {
    StudioCard(accentBorder = accent.copy(alpha = 0.5f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    color = accent,
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = "S${scene.sceneNumber}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
                Text(
                    text = scene.roleLabel,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(999.dp),
            ) {
                Text(
                    text = "9:16 • 4K",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }
        }

        // Visual Prompt Box
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "AI VIDEO PROMPT (EN)",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                )
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(999.dp))
                        .clickable {
                            onCopy(scene.visualPromptEn, "Scene ${scene.sceneNumber} prompt copied")
                        }
                        .testTag("copy_scene_prompt_${scene.sceneNumber}"),
                    color = accent.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text(
                        text = stringResource(R.string.copy_prompt),
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }
            Text(
                text = scene.visualPromptEn,
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        // Hindi Dialogue Bubble
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = Icons.Outlined.FormatQuote,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "HINDI DIALOGUE",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = scene.hindiDialogue,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            CopyIconButton(
                onCopy = { onCopy(scene.hindiDialogue, "Dialogue copied") },
                contentDescription = "Copy dialogue",
                testTag = "copy_scene_dialogue_${scene.sceneNumber}",
                tint = MaterialTheme.colorScheme.primary,
            )
        }

        // SFX Pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.GraphicEq,
                contentDescription = null,
                tint = departmentAccentColor(DepartmentTab.DEPT_A),
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = "SFX / BGM: ${scene.sfx}",
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DeptCView(
    deptC: DeptCUpload,
    onToggleCheck: (Int) -> Unit,
    onCopy: (String, String) -> Unit,
) {
    val accent = departmentAccentColor(DepartmentTab.DEPT_C)
    val container = departmentContainerColor(DepartmentTab.DEPT_C)

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // 1. Scroll-Stopping Thumbnail Preview
        StudioCard(accentBorder = accent) {
            CardHeaderRow(
                title = "1. Thumbnail / Cover Text",
                subtitle = "2-3 words designed to stop the scroll",
                accentColor = accent,
                onCopy = { onCopy(deptC.thumbnailCoverText, "Cover text copied") },
                copyTestTag = "copy_deptc_cover",
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .width(104.dp)
                        .aspectRatio(9f / 16f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    departmentContainerColor(DepartmentTab.DEPT_D),
                                    departmentContainerColor(DepartmentTab.DEPT_B),
                                    Color.Black,
                                )
                            )
                        )
                        .border(2.dp, accent, RoundedCornerShape(14.dp))
                        .padding(10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = deptC.thumbnailCoverText.uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        textAlign = TextAlign.Center,
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "9:16 Safe Zone Mockup",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                    )
                    Text(
                        text = "Keep text centered inside the middle third with thick dark stroke so it stays readable on both Reels grids and Shorts feeds.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // 2. Catchy Hinglish Caption
        StudioCard {
            CardHeaderRow(
                title = "2. Catchy Hinglish Caption",
                accentColor = accent,
                onCopy = { onCopy(deptC.catchyCaptionHinglish, "Caption copied") },
                copyTestTag = "copy_deptc_caption",
            )
            Text(
                text = deptC.catchyCaptionHinglish,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        // 3. Hashtags + Keywords
        StudioCard {
            CardHeaderRow(
                title = "3. Hashtags & SEO Keywords",
                subtitle = "${deptC.hashtags.size} tags • ${deptC.searchableKeywords.size} keywords",
                accentColor = accent,
                onCopy = {
                    val text = deptC.hashtags.joinToString(" ")
                    onCopy(text, "All hashtags copied")
                },
                copyTestTag = "copy_deptc_hashtags",
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                deptC.hashtags.forEach { tag ->
                    val normalized = if (tag.startsWith("#")) tag else "#$tag"
                    Surface(
                        color = container,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Tag,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = normalized.removePrefix("#"),
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                            )
                        }
                    }
                }
            }
            if (deptC.searchableKeywords.isNotEmpty()) {
                val csvKeywords = deptC.searchableKeywords.joinToString(", ")
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "SEARCHABLE KEYWORDS (CSV)",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                        )
                        Text(
                            text = csvKeywords,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    CopyIconButton(
                        onCopy = { onCopy(csvKeywords, "Keywords copied") },
                        contentDescription = "Copy searchable keywords",
                        testTag = "copy_deptc_keywords",
                        tint = accent,
                    )
                }
            }
        }

        // 4. Comment Auto-Reply Templates
        StudioCard {
            CardHeaderRow(
                title = "4. Comment Auto-Reply Templates",
                subtitle = "3 funny replies for the first 1 hour",
                accentColor = accent,
            )
            deptC.commentReplies.forEachIndexed { idx, reply ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = reply,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    CopyIconButton(
                        onCopy = { onCopy(reply, "Reply ${idx + 1} copied") },
                        contentDescription = "Copy reply ${idx + 1}",
                        testTag = "copy_reply_$idx",
                        tint = accent,
                    )
                }
            }
        }

        // 5. Daily Account Check (3 Metrics, Persisted in Room!)
        val completed = deptC.dailyChecklist.count { it.isChecked }
        StudioCard(accentBorder = accent) {
            CardHeaderRow(
                title = "5. Daily Account Check (3 Metrics)",
                subtitle = "$completed / ${deptC.dailyChecklist.size} checked • retention, swipe-away, time",
                accentColor = accent,
            )
            deptC.dailyChecklist.forEachIndexed { idx, item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(MaterialTheme.shapes.medium)
                        .clickable { onToggleCheck(idx) }
                        .background(
                            if (item.isChecked) {
                                container.copy(alpha = 0.5f)
                            } else {
                                Color.Transparent
                            }
                        )
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                        .testTag("checklist_item_$idx"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = item.isChecked,
                        onCheckedChange = { onToggleCheck(idx) },
                        colors = CheckboxDefaults.colors(
                            checkedColor = accent,
                            uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                    )
                    Text(
                        text = item.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (item.isChecked) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        textDecoration = if (item.isChecked) TextDecoration.LineThrough else null,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 10.dp),
                    )
                }
            }
        }
    }
}
