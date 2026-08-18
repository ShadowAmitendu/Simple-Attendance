package com.shadowamitendu.simpleattendance.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Tag
import androidx.core.net.toUri
import java.io.File
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.shadowamitendu.simpleattendance.data.StudentEntity
import com.shadowamitendu.simpleattendance.ui.theme.expressiveBounce

@Composable
fun StudentBottomSheetContent(
    student: StudentEntity?,
    onDismiss: () -> Unit,
    onConfirm: (
        roll: String,
        name: String,
        imageUri: String?,
        course: String,
        batch: String,
        section: String,
        phone: String?,
        parentPhone: String?,
        email: String?,
        isLeftCollege: Boolean,
        leftCollegeReason: String?
    ) -> Unit
) {
    var roll by remember { mutableStateOf(student?.roll ?: "") }
    var name by remember { mutableStateOf(student?.name ?: "") }
    var imageUri by remember { mutableStateOf(student?.imageUri) }
    var isLeftCollege by remember { mutableStateOf(student?.isLeftCollege ?: false) }
    var leftCollegeReason by remember { mutableStateOf(student?.leftCollegeReason ?: "") }
    var isSaving by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current
    var pendingCropUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var useFallbackCropDialog by remember { mutableStateOf(false) }

    val systemCropLauncher = rememberLauncherForActivityResult(
        contract = com.shadowamitendu.simpleattendance.util.SystemCropContract()
    ) { croppedPath: String? ->
        if (croppedPath != null) {
            imageUri = croppedPath
        }
        pendingCropUri = null
    }

    fun startCropFlow(uri: android.net.Uri) {
        pendingCropUri = uri
        if (com.shadowamitendu.simpleattendance.util.ImageUtils.isSystemCropAvailable(context)) {
            try {
                systemCropLauncher.launch(com.shadowamitendu.simpleattendance.util.SystemCropInput(uri))
            } catch (e: Throwable) {
                e.printStackTrace()
                useFallbackCropDialog = true
            }
        } else {
            useFallbackCropDialog = true
        }
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        if (uri != null) {
            startCropFlow(uri)
        }
    }

    if (useFallbackCropDialog && pendingCropUri != null) {
        CropImageDialog(
            imageUri = pendingCropUri!!,
            onCropSuccess = { savedPath ->
                imageUri = savedPath
                pendingCropUri = null
                useFallbackCropDialog = false
            },
            onDismiss = {
                pendingCropUri = null
                useFallbackCropDialog = false
            }
        )
    }

    val isEditMode = student != null
    val isFormValid = roll.isNotBlank() && name.isNotBlank()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // ── 1. Header ─────────────────────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isEditMode) "Edit Student" else "Add Student",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (isEditMode) "Update student record" else "Enter student details below",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── 2. Profile Avatar ──────────────────────────────────────────
        Box(
            modifier = Modifier.size(100.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                modifier = Modifier
                    .size(94.dp)
                    .clip(CircleShape)
                    .clickable {
                        if (imageUri != null) {
                            val uri = if (imageUri!!.startsWith("content://") || imageUri!!.startsWith("file://")) {
                                imageUri!!.toUri()
                            } else {
                                android.net.Uri.fromFile(File(imageUri!!))
                            }
                            startCropFlow(uri)
                        } else {
                            launcher.launch("image/*")
                        }
                    }
            ) {
                if (imageUri != null) {
                    AsyncImage(
                        model = imageUri,
                        contentDescription = "Photo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = "Add Photo",
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            // Camera Badge
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.surfaceContainerHigh),
                tonalElevation = 2.dp,
                modifier = Modifier
                    .size(34.dp)
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .clickable { launcher.launch("image/*") }
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(
                        imageVector = if (imageUri != null) Icons.Default.Edit else Icons.Default.CameraAlt,
                        contentDescription = "Pick Photo",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        if (imageUri != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = {
                        val uri = if (imageUri!!.startsWith("content://") || imageUri!!.startsWith("file://")) {
                            imageUri!!.toUri()
                        } else {
                            android.net.Uri.fromFile(File(imageUri!!))
                        }
                        startCropFlow(uri)
                    }
                ) {
                    Icon(
                        Icons.Default.Crop,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Crop", style = MaterialTheme.typography.labelSmall)
                }

                TextButton(
                    onClick = { launcher.launch("image/*") }
                ) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Change", style = MaterialTheme.typography.labelSmall)
                }

                TextButton(
                    onClick = { imageUri = null },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Remove", style = MaterialTheme.typography.labelSmall)
                }
            }
        } else {
            Spacer(modifier = Modifier.height(14.dp))
        }

        // ── 3. Identity Card (Roll & Name) ────────────────────────────
        OutlinedCard(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.outlinedCardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(26.dp)
                    ) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(4.dp)
                        )
                    }
                    Text(
                        text = "Student Info",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Roll Number
                OutlinedTextField(
                    value = roll,
                    onValueChange = { roll = it },
                    label = { Text("Roll Number") },
                    placeholder = { Text("e.g. 101, CS-24") },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Tag,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Full Name
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    placeholder = { Text("e.g. John Doe") },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (isEditMode) {
            Spacer(modifier = Modifier.height(12.dp))

            // ── 4. Enrollment Status (Edit mode only) ──────────────────
            OutlinedCard(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.outlinedCardColors(
                    containerColor = if (isLeftCollege) MaterialTheme.colorScheme.errorContainer.copy(
                        alpha = 0.2f
                    ) else MaterialTheme.colorScheme.surfaceContainerLow
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Left College",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isLeftCollege) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Excludes student from daily attendance",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = isLeftCollege,
                            onCheckedChange = { isLeftCollege = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.error,
                                checkedTrackColor = MaterialTheme.colorScheme.errorContainer
                            )
                        )
                    }

                    AnimatedVisibility(
                        visible = isLeftCollege,
                        enter = expandVertically(animationSpec = androidx.compose.animation.core.tween(500)) + fadeIn(animationSpec = androidx.compose.animation.core.tween(500)),
                        exit = shrinkVertically(animationSpec = androidx.compose.animation.core.tween(200)) + fadeOut(animationSpec = androidx.compose.animation.core.tween(200))
                    ) {
                        OutlinedTextField(
                            value = leftCollegeReason,
                            onValueChange = { leftCollegeReason = it },
                            label = { Text("Reason (Optional)") },
                            placeholder = { Text("e.g. Transferred") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // ── 5. Action Buttons ─────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onDismiss,
                shape = CircleShape,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .expressiveBounce(pressedScale = 0.92f)
            ) {
                Text("Cancel", fontWeight = FontWeight.SemiBold)
            }

            Button(
                onClick = {
                    if (isFormValid && !isSaving) {
                        isSaving = true
                        onConfirm(
                            roll.trim(),
                            name.trim(),
                            imageUri,
                            student?.course ?: "General",
                            student?.batch ?: "General",
                            student?.section ?: "General",
                            student?.phone,
                            student?.parentPhone,
                            student?.email,
                            isLeftCollege,
                            if (isLeftCollege) leftCollegeReason.trim().ifEmpty { null } else null
                        )
                    }
                },
                enabled = isFormValid && !isSaving,
                shape = CircleShape,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .expressiveBounce(pressedScale = 0.92f)
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.5.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isEditMode) "Saving..." else "Adding...",
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Text(
                        text = if (isEditMode) "Save Changes" else "Add Student",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
