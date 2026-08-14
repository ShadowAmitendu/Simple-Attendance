package com.shadowamitendu.simpleattendance.ui.screens

import android.os.Build
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Subject
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BrightnessMedium
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.Portrait
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Update
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.shadowamitendu.simpleattendance.MainViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    onOpenDrawer: () -> Unit,
    onExportBackupClick: () -> Unit = {},
    onRestoreBackupClick: () -> Unit = {},
    onNavigateToAbout: () -> Unit = {},
    onNavigateToUpdates: () -> Unit = {}
) {
    val showProfilePictures by viewModel.showProfilePictures.collectAsState()
    val clearSelectionAfterAction by viewModel.clearSelectionAfterAction.collectAsState()
    val forceDarkMode by viewModel.forceDarkMode.collectAsState()
    val dynamicColor by viewModel.dynamicColor.collectAsState()
    val isBiometricEnabled by viewModel.isBiometricEnabled.collectAsState()
    val subjects by viewModel.subjects.collectAsState()
    val defaulterThreshold by viewModel.defaulterThreshold.collectAsState()

    var showResetConfirm by remember { mutableStateOf(false) }
    var showClearAllConfirm by remember { mutableStateOf(false) }
    var showAddSubjectDialog by remember { mutableStateOf(false) }
    var newSubjectName by remember { mutableStateOf("") }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    // ── Dialogs ───────────────────────────────────────────────────────
    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset Attendance?") },
            text = { Text("This will mark all students as Absent.") },
            confirmButton = {
                TextButton(onClick = {
                    showResetConfirm = false
                    viewModel.resetAttendance { success, message ->
                        scope.launch {
                            snackbarHostState.showSnackbar(message)
                        }
                    }
                }) { Text("Reset") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Cancel") }
            }
        )
    }

    if (showClearAllConfirm) {
        AlertDialog(
            onDismissRequest = { showClearAllConfirm = false },
            title = { Text("Clear All Data?") },
            text = { Text("This will permanently delete all students and subjects. This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    showClearAllConfirm = false
                    viewModel.clearAllData { success, message ->
                        scope.launch {
                            snackbarHostState.showSnackbar(message)
                        }
                    }
                }) {
                    Text("Clear All", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearAllConfirm = false }) { Text("Cancel") }
            }
        )
    }

    if (showAddSubjectDialog) {
        AlertDialog(
            onDismissRequest = { showAddSubjectDialog = false },
            title = { Text("Add Subject") },
            text = {
                OutlinedTextField(
                    value = newSubjectName,
                    onValueChange = { newSubjectName = it },
                    label = { Text("Subject Name") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newSubjectName.isNotBlank()) {
                        viewModel.addSubject(newSubjectName)
                        newSubjectName = ""
                        showAddSubjectDialog = false
                    }
                }) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { showAddSubjectDialog = false }) { Text("Cancel") }
            }
        )
    }

    // ── Scaffold ──────────────────────────────────────────────────────
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            LargeTopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Default.Menu, contentDescription = "Open navigation menu")
                    }
                },
                scrollBehavior = scrollBehavior
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // ── Appearance ────────────────────────────────────────────
            SettingsSectionTitle("Appearance")
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    SettingsToggleItem(
                        title = "Dynamic System Colors",
                        subtitle = "Use Material You colors extracted from system wallpaper",
                        icon = Icons.Default.Palette,
                        checked = dynamicColor,
                        onCheckedChange = { viewModel.toggleDynamicColor() }
                    )
                }
                SettingsToggleItem(
                    title = "Profile Pictures",
                    subtitle = "Show student photos next to names in attendance list",
                    icon = Icons.Default.Portrait,
                    checked = showProfilePictures,
                    onCheckedChange = { viewModel.toggleProfilePictures() }
                )
                SettingsToggleItem(
                    title = "Always Dark Mode",
                    subtitle = "Force dark theme regardless of system settings",
                    icon = Icons.Default.BrightnessMedium,
                    checked = forceDarkMode,
                    onCheckedChange = { viewModel.toggleForceDarkMode() }
                )
                SettingsToggleItem(
                    title = "Biometric Lock",
                    subtitle = "Require fingerprint/face to open app",
                    icon = Icons.Default.Fingerprint,
                    checked = isBiometricEnabled,
                    onCheckedChange = { viewModel.toggleBiometric() }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Attendance Logic & Analytics ──────────────────────────
            SettingsSectionTitle("Attendance & Analytics")
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                SettingsToggleItem(
                    title = "Auto-clear Selection",
                    subtitle = "Clear selection after marking multiple students",
                    icon = Icons.Default.Group,
                    checked = clearSelectionAfterAction,
                    onCheckedChange = { viewModel.toggleClearSelection() }
                )
                ListItem(
                    headlineContent = { Text("Minimum Attendance: ${defaulterThreshold.toInt()}%") },
                    supportingContent = {
                        Column {
                            Text(
                                "Students below this rate are flagged as Defaulters",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Slider(
                                value = defaulterThreshold,
                                onValueChange = { viewModel.setDefaulterThreshold(it) },
                                valueRange = 50f..95f,
                                steps = 8
                            )
                        }
                    },
                    leadingContent = { Icon(Icons.Default.Percent, contentDescription = null) }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Subjects ──────────────────────────────────────────────
            SettingsSectionTitle("Subjects")
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                subjects.forEach { subject ->
                    ListItem(
                        headlineContent = { Text(subject) },
                        leadingContent = {
                            Icon(
                                Icons.AutoMirrored.Filled.Subject,
                                contentDescription = null
                            )
                        },
                        trailingContent = {
                            IconButton(onClick = { viewModel.deleteSubject(subject) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete Subject")
                            }
                        }
                    )
                }
                ListItem(
                    headlineContent = {
                        Text(
                            "Add Subject",
                            color = MaterialTheme.colorScheme.primary
                        )
                    },
                    leadingContent = {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    modifier = Modifier.clickable { showAddSubjectDialog = true }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Data Management & Backup ──────────────────────────────
            SettingsSectionTitle("Data Management & Backup")
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                ListItem(
                    headlineContent = { Text("Backup Data (JSON)") },
                    supportingContent = { Text("Export all students, subjects, and records") },
                    leadingContent = { Icon(Icons.Default.Save, contentDescription = null) },
                    modifier = Modifier.clickable { onExportBackupClick() }
                )
                ListItem(
                    headlineContent = { Text("Restore Data (JSON)") },
                    supportingContent = { Text("Restore database from backup file") },
                    leadingContent = { Icon(Icons.Default.UploadFile, contentDescription = null) },
                    modifier = Modifier.clickable { onRestoreBackupClick() }
                )
                ListItem(
                    headlineContent = { Text("Reset Attendance") },
                    supportingContent = { Text("Mark all students as Absent") },
                    leadingContent = { Icon(Icons.Default.Refresh, contentDescription = null) },
                    modifier = Modifier.clickable { showResetConfirm = true }
                )
                ListItem(
                    headlineContent = {
                        Text(
                            "Clear All Data",
                            color = MaterialTheme.colorScheme.error
                        )
                    },
                    supportingContent = { Text("Delete all students and subjects") },
                    leadingContent = {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                    },
                    modifier = Modifier.clickable { showClearAllConfirm = true }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── App Information ───────────────────────────────────────
            SettingsSectionTitle("App Information")
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                ListItem(
                    headlineContent = { Text("App Feature Tour") },
                    supportingContent = { Text("Replay interactive game-style tutorial") },
                    leadingContent = { Icon(Icons.Default.Info, contentDescription = null) },
                    modifier = Modifier.clickable {
                        viewModel.restartOnboarding()
                    }
                )
                ListItem(
                    headlineContent = { Text("About") },
                    supportingContent = { Text("App information and licenses") },
                    leadingContent = { Icon(Icons.Default.Info, contentDescription = null) },
                    modifier = Modifier.clickable { onNavigateToAbout() }
                )
                ListItem(
                    headlineContent = { Text("Check Updates") },
                    supportingContent = { Text("Current Version: 1.0.4") },
                    leadingContent = { Icon(Icons.Default.Update, contentDescription = null) },
                    modifier = Modifier.clickable { onNavigateToUpdates() }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// ─── Section Title ───────────────────────────────────────────────────

@Composable
fun SettingsSectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(start = 16.dp, top = 20.dp, bottom = 10.dp)
    )
}

// ─── Toggle Item ─────────────────────────────────────────────────────

@Composable
fun SettingsToggleItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    ListItem(
        headlineContent = { Text(title) },
        supportingContent = { Text(subtitle) },
        leadingContent = { Icon(icon, contentDescription = null) },
        trailingContent = {
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        }
    )
}
