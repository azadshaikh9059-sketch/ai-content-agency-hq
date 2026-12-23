package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DepartmentTab
import com.example.ui.theme.LocalDepartmentColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun departmentAccentColor(department: DepartmentTab): Color {
    val palette = LocalDepartmentColors.current
    return when (department) {
        DepartmentTab.DEPT_A -> palette.deptA
        DepartmentTab.DEPT_B -> palette.deptB
        DepartmentTab.DEPT_D -> palette.deptD
        DepartmentTab.DEPT_C -> palette.deptC
    }
}

@Composable
fun departmentContainerColor(department: DepartmentTab): Color {
    val palette = LocalDepartmentColors.current
    return when (department) {
        DepartmentTab.DEPT_A -> palette.deptAContainer
        DepartmentTab.DEPT_B -> palette.deptBContainer
        DepartmentTab.DEPT_D -> palette.deptDContainer
        DepartmentTab.DEPT_C -> palette.deptCContainer
    }
}

@Composable
fun CharacterAvatar(
    avatarKey: String,
    name: String,
    size: Dp,
    modifier: Modifier = Modifier,
    borderColor: Color? = null,
) {
    val drawableRes = when (avatarKey) {
        "sheru" -> R.drawable.img_char_sheru
        "samosa" -> R.drawable.img_char_samosa
        "chai" -> R.drawable.img_char_chai
        else -> null
    }

    val boxModifier = modifier
        .size(size)
        .clip(CircleShape)
        .then(
            if (borderColor != null) {
                Modifier.border(2.dp, borderColor, CircleShape)
            } else {
                Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
            }
        )

    if (drawableRes != null) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = "$name 3D avatar",
            contentScale = ContentScale.Crop,
            modifier = boxModifier,
        )
    } else if (avatarKey == "sheru_lion") {
        Box(
            modifier = boxModifier.background(
                Brush.radialGradient(
                    listOf(
                        departmentAccentColor(DepartmentTab.DEPT_B),
                        departmentContainerColor(DepartmentTab.DEPT_B),
                    )
                )
            ),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "SL",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    text = "LION",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = androidx.compose.ui.unit.TextUnit(8f, androidx.compose.ui.unit.TextUnitType.Sp)),
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f),
                )
            }
        }
    } else if (avatarKey == "samosa_panda") {
        Box(
            modifier = boxModifier.background(
                Brush.linearGradient(
                    listOf(
                        departmentContainerColor(DepartmentTab.DEPT_D),
                        MaterialTheme.colorScheme.surfaceContainerHighest,
                    )
                )
            ),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "SP",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = departmentAccentColor(DepartmentTab.DEPT_D),
                )
                Text(
                    text = "PANDA",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = androidx.compose.ui.unit.TextUnit(7.5f, androidx.compose.ui.unit.TextUnitType.Sp)),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                )
            }
        }
    } else {
        val initials = name.split(" ")
            .mapNotNull { it.firstOrNull()?.uppercaseChar()?.toString() }
            .take(2)
            .joinToString("")
            .ifBlank { "3D" }
        Box(
            modifier = boxModifier.background(
                Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.tertiaryContainer,
                    )
                )
            ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = initials,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}

@Composable
fun DepartmentTagPill(
    code: String,
    label: String,
    accent: Color,
    container: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = container,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
            Text(
                text = "$code • $label",
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun StudioCard(
    modifier: Modifier = Modifier,
    accentBorder: Color? = null,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = containerColor,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(
            width = 1.dp,
            color = accentBorder?.copy(alpha = 0.4f) ?: MaterialTheme.colorScheme.outlineVariant,
        ),
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content,
        )
    }
}

@Composable
fun CopyIconButton(
    onCopy: () -> Unit,
    contentDescription: String,
    testTag: String,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    modifier: Modifier = Modifier,
) {
    var justCopied by remember { mutableStateOf(false) }

    LaunchedEffect(justCopied) {
        if (justCopied) {
            delay(1400)
            justCopied = false
        }
    }

    IconButton(
        onClick = {
            onCopy()
            justCopied = true
        },
        modifier = modifier.testTag(testTag),
    ) {
        Icon(
            imageVector = if (justCopied) Icons.Filled.Check else Icons.Outlined.ContentCopy,
            contentDescription = contentDescription,
            tint = if (justCopied) MaterialTheme.colorScheme.secondary else tint,
            modifier = Modifier.size(19.dp),
        )
    }
}

@Composable
fun CardHeaderRow(
    title: String,
    subtitle: String? = null,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    onCopy: (() -> Unit)? = null,
    copyTestTag: String = "copy_section_button",
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(width = 4.dp, height = 16.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(accentColor)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 12.dp, top = 2.dp),
                )
            }
        }
        if (onCopy != null) {
            CopyIconButton(
                onCopy = onCopy,
                contentDescription = "Copy $title",
                testTag = copyTestTag,
                tint = accentColor,
            )
        }
    }
}

fun formatBriefTimestamp(millis: Long): String {
    val formatter = SimpleDateFormat("dd MMM • hh:mm a", Locale.getDefault())
    return formatter.format(Date(millis))
}
