package com.shadowamitendu.simpleattendance.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DriveFileMove
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shadowamitendu.simpleattendance.MainViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MoveStudentsDialog(
    viewModel: MainViewModel,
    selectedRolls: Set<String>,
    onDismiss: () -> Unit,
    onMoved: (String) -> Unit
) {
    val availableSections by viewModel.availableSections.collectAsState()
    val availableCourses by viewModel.availableCourses.collectAsState()
    val availableBatches by viewModel.availableBatches.collectAsState()

    val currentCourse by viewModel.selectedCourse.collectAsState()
    val currentBatch by viewModel.selectedBatch.collectAsState()

    var targetSection by remember { mutableStateOf("Section B") }
    var targetCourse by remember { mutableStateOf(if (currentCourse == "All") "BCA" else currentCourse) }
    var targetBatch by remember { mutableStateOf(if (currentBatch == "All") "1st Year" else currentBatch) }
    var customSectionText by remember { mutableStateOf("") }
    var isCustomSection by remember { mutableStateOf(false) }

    val sectionsList = remember(availableSections) {
        val list = availableSections.filter { it != "All" }.toMutableList()
        if ("Section A" !in list) list.add(0, "Section A")
        if ("Section B" !in list) list.add(1, "Section B")
        if ("Section C" !in list) list.add(2, "Section C")
        list.distinct()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.DriveFileMove,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(10.dp)
                )
            }
        },
        title = {
            Text(
                text = "Move ${selectedRolls.size} Students",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Assign selected students to a new Section or Academic Batch:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Quick Section Selection
                Text(
                    text = "Target Section:",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    sectionsList.forEach { sec ->
                        val isSelected = !isCustomSection && targetSection == sec
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                isCustomSection = false
                                targetSection = sec
                            },
                            label = { Text(sec) },
                            leadingIcon = if (isSelected) {
                                {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            } else null,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    FilterChip(
                        selected = isCustomSection,
                        onClick = { isCustomSection = true },
                        label = { Text("Other...") },
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                if (isCustomSection) {
                    OutlinedTextField(
                        value = customSectionText,
                        onValueChange = { customSectionText = it },
                        label = { Text("Enter Section Name (e.g. Section D)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalSection =
                        if (isCustomSection) customSectionText.trim() else targetSection.trim()
                    if (finalSection.isNotBlank()) {
                        viewModel.moveSelectedStudentsToSection(
                            rolls = selectedRolls.toList(),
                            newSection = finalSection
                        ) { success, msg ->
                            if (success) {
                                onMoved(msg)
                            }
                        }
                        onDismiss()
                    }
                },
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Move Now")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
