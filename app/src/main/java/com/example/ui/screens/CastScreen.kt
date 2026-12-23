package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CastCharacter
import com.example.data.DepartmentTab
import com.example.ui.components.CharacterAvatar
import com.example.ui.components.CopyIconButton
import com.example.ui.components.StudioCard
import com.example.ui.components.departmentAccentColor
import com.example.ui.components.departmentContainerColor
import com.example.ui.theme.JetBrainsMonoFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CastScreen(
    castCharacters: List<CastCharacter>,
    selectedCharacterIds: Set<Long>,
    onToggleSelect: (Long) -> Unit,
    onAddCharacter: (name: String, role: String, catchphrase: String, visualSpec: String) -> Unit,
    onDeleteCharacter: (Long) -> Unit,
    onCopyPrompt: (String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAddSheet by remember { mutableStateOf(false) }
    val deptDAccent = departmentAccentColor(DepartmentTab.DEPT_D)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddSheet = true },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.add_character_cta)) },
                containerColor = deptDAccent,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_character_fab"),
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = stringResource(R.string.cast_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = stringResource(R.string.cast_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                items(castCharacters, key = { it.id }) { character ->
                    val isSelected = character.id in selectedCharacterIds
                    StudioCard(
                        accentBorder = if (isSelected) deptDAccent else null,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            CharacterAvatar(
                                avatarKey = character.avatarKey,
                                name = character.name,
                                size = 72.dp,
                                borderColor = if (isSelected) deptDAccent else MaterialTheme.colorScheme.outlineVariant,
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = character.name,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    if (character.isBuiltIn) {
                                        Icon(
                                            imageVector = Icons.Filled.Lock,
                                            contentDescription = "Built-in preset character",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(14.dp),
                                        )
                                    }
                                }
                                Surface(
                                    color = departmentContainerColor(DepartmentTab.DEPT_D),
                                    shape = RoundedCornerShape(999.dp),
                                ) {
                                    Text(
                                        text = character.roleTag,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = deptDAccent,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                                Text(
                                    text = "\"${character.catchphrase}\"",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontStyle = FontStyle.Italic,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (!character.isBuiltIn) {
                                IconButton(
                                    onClick = { onDeleteCharacter(character.id) },
                                    modifier = Modifier.testTag("delete_character_${character.id}"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteOutline,
                                        contentDescription = "Delete ${character.name}",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.medium)
                                .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "CONSISTENT 3D PROMPT SPEC",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = deptDAccent,
                                )
                                CopyIconButton(
                                    onCopy = {
                                        onCopyPrompt(
                                            "${character.name}: ${character.visualPromptSpec}",
                                            "${character.name} spec copied",
                                        )
                                    },
                                    contentDescription = "Copy ${character.name} visual spec",
                                    testTag = "copy_cast_spec_${character.id}",
                                    tint = deptDAccent,
                                )
                            }
                            Text(
                                text = character.visualPromptSpec,
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            Surface(
                                onClick = { onToggleSelect(character.id) },
                                shape = RoundedCornerShape(999.dp),
                                color = if (isSelected) {
                                    deptDAccent.copy(alpha = 0.2f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) deptDAccent else MaterialTheme.colorScheme.outlineVariant,
                                ),
                                modifier = Modifier.testTag("toggle_cast_active_${character.id}"),
                            ) {
                                Text(
                                    text = if (isSelected) "Active in Dept D" else "Use in Dept D",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSelected) deptDAccent else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        AddCharacterSheet(
            onDismiss = { showAddSheet = false },
            onSave = { name, role, catchphrase, spec ->
                onAddCharacter(name, role, catchphrase, spec)
                showAddSheet = false
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddCharacterSheet(
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("") }
    var catchphrase by remember { mutableStateOf("") }
    var visualSpec by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Add 3D Mohalla Character",
                style = MaterialTheme.typography.headlineSmall,
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Character Name") },
                placeholder = { Text("e.g., Pappu Auto") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("new_char_name_input"),
            )
            OutlinedTextField(
                value = role,
                onValueChange = { role = it },
                label = { Text("Role / Vibe") },
                placeholder = { Text("e.g., Speed-Loving Auto Driver") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("new_char_role_input"),
            )
            OutlinedTextField(
                value = catchphrase,
                onValueChange = { catchphrase = it },
                label = { Text("Signature Hindi Line") },
                placeholder = { Text("e.g., Meter down, logic out!") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("new_char_catchphrase_input"),
            )
            OutlinedTextField(
                value = visualSpec,
                onValueChange = { visualSpec = it },
                label = { Text("Exact Outfit & Look (EN prompt)") },
                placeholder = { Text("3D Pixar-style Indian auto driver in bright green uniform, red bandana, big expressive grin…") },
                minLines = 3,
                maxLines = 4,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("new_char_spec_input"),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { onSave(name, role, catchphrase, visualSpec) },
                    enabled = name.isNotBlank() && visualSpec.isNotBlank(),
                    modifier = Modifier.testTag("save_new_char_button"),
                ) {
                    Text("Save Character")
                }
            }
        }
    }
}
