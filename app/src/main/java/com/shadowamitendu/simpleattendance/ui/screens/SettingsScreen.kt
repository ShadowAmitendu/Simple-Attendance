package com.shadowamitendu.simpleattendance.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Subject
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BrightnessMedium
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Portrait
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Update
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.shadowamitendu.simpleattendance.MainViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onNavigateToUpdates: () -> Unit
) {
    val showProfilePictures by viewModel.showProfilePictures.collectAsState()
    val clearSelectionAfterAction by viewModel.clearSelectionAfterAction.collectAsState()
    val subjects by viewModel.subjects.collectAsState()

    var showResetConfirm by remember { mutableStateOf(false) }
    var showClearAllConfirm by remember { mutableStateOf(false) }
    var showAddSubjectDialog by remember { mutableStateOf(false) }
    var newSubjectName by remember { mutableStateOf("") }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset Attendance?") },
            text = { Text("This will mark all students as Absent.") },
            confirmButton = {
                TextButton(onClick = {
                    showResetConfirm = false
                    viewModel.resetAttendance { _, message ->
                        scope.launch { snackbarHostState.showSnackbar(message) }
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
            text = { Text("This will permanently delete all students and records.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearAllConfirm = false
                        viewModel.clearAllData { _, message ->
                            scope.launch { snackbarHostState.showSnackbar(message) }
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Clear All") }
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

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            SettingsSectionTitle("Appearance")
            SettingsToggleItem(
                title = "Show Profile Pictures",
                subtitle = "Display student photos in the list",
                icon = Icons.Default.Portrait,
                checked = showProfilePictures,
                onCheckedChange = { viewModel.toggleProfilePictures() }
            )
            SettingsToggleItem(
                title = "Always Dark Mode",
                subtitle = "Force dark theme regardless of system settings",
                icon = Icons.Default.BrightnessMedium,
                checked = viewModel.forceDarkMode.collectAsState().value,
                onCheckedChange = { viewModel.toggleForceDarkMode() }
            )
            val isBiometricEnabled by viewModel.isBiometricEnabled.collectAsState()
            SettingsToggleItem(
                title = "Biometric Lock",
                subtitle = "Require fingerprint/face to open app",
                icon = Icons.Default.Fingerprint,
                checked = isBiometricEnabled,
                onCheckedChange = { viewModel.toggleBiometric() }
            )

            Spacer(modifier = Modifier.height(16.dp))
            SettingsSectionTitle("Attendance Logic")
            SettingsToggleItem(
                title = "Auto-clear Selection",
                subtitle = "Clear selection after marking multiple students",
                icon = Icons.Default.Group,
                checked = clearSelectionAfterAction,
                onCheckedChange = { viewModel.toggleClearSelection() }
            )

            Spacer(modifier = Modifier.height(16.dp))
            SettingsSectionTitle("Subjects")
            subjects.forEach { subject ->
                ListItem(
                    headlineContent = { Text(subject) },
                    leadingContent = { Icon(Icons.AutoMirrored.Filled.Subject, contentDescription = null) },
                    trailingContent = {
                        IconButton(onClick = { viewModel.deleteSubject(subject) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete Subject")
                        }
                    }
                )
            }
            ListItem(
                headlineContent = { Text("Add Subject", color = MaterialTheme.colorScheme.primary) },
                leadingContent = {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                modifier = Modifier.clickable { showAddSubjectDialog = true }
            )

            Spacer(modifier = Modifier.height(16.dp))
            SettingsSectionTitle("Data Management")
            ListItem(
                headlineContent = { Text("Reset Attendance") },
                supportingContent = { Text("Mark all students as Absent") },
                leadingContent = { Icon(Icons.Default.Refresh, contentDescription = null) },
                modifier = Modifier.clickable { showResetConfirm = true }
            )
            ListItem(
                headlineContent = { Text("Clear All Data", color = MaterialTheme.colorScheme.error) },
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

            Spacer(modifier = Modifier.height(16.dp))
            SettingsSectionTitle("App Information")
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
    }
}

@Composable
fun SettingsSectionTitle(title: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 16.dp, top = 20.dp, bottom = 10.dp)
        )
    }
}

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

