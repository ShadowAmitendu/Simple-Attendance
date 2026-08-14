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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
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
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.shadowamitendu.simpleattendance.data.StudentEntity

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudentBottomSheetContent(
    student: StudentEntity?,
    defaultCourse: String = "All",
    defaultBatch: String = "All",
    defaultSection: String = "All",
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
    val context = LocalContext.current
    var roll by remember { mutableStateOf(student?.roll ?: "") }
    var name by remember { mutableStateOf(student?.name ?: "") }
    var imageUri by remember { mutableStateOf(student?.imageUri) }

    var course by remember {
        mutableStateOf(
            student?.course ?: (if (defaultCourse == "All") "BCA" else defaultCourse)
        )
    }
    var batch by remember {
        mutableStateOf(
            student?.batch ?: (if (defaultBatch == "All") "1st Year" else defaultBatch)
        )
    }
    var section by remember {
        mutableStateOf(
            student?.section ?: (if (defaultSection == "All") "Section A" else defaultSection)
        )
    }

    var phone by remember { mutableStateOf(student?.phone ?: "") }
    var parentPhone by remember { mutableStateOf(student?.parentPhone ?: student?.phone ?: "") }
    var isLeftCollege by remember { mutableStateOf(student?.isLeftCollege ?: false) }
    var leftCollegeReason by remember { mutableStateOf(student?.leftCollegeReason ?: "") }

    // Multi-number picker dialog state
    var multiplePhoneOptions by remember { mutableStateOf<List<Pair<String, String>>?>(null) }

    val contactPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val contactUri = result.data?.data
            if (contactUri != null) {
                try {
                    val cursor = context.contentResolver.query(
                        contactUri,
                        arrayOf(
                            android.provider.ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
                            android.provider.ContactsContract.CommonDataKinds.Phone.NUMBER,
                            android.provider.ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                            android.provider.ContactsContract.CommonDataKinds.Phone.TYPE,
                            android.provider.ContactsContract.CommonDataKinds.Phone.LABEL
                        ),
                        null,
                        null,
                        null
                    )
                    cursor?.use { c ->
                        if (c.moveToFirst()) {
                            val idIdx =
                                c.getColumnIndex(android.provider.ContactsContract.CommonDataKinds.Phone.CONTACT_ID)
                            val nameIdx =
                                c.getColumnIndex(android.provider.ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                            val numIdx =
                                c.getColumnIndex(android.provider.ContactsContract.CommonDataKinds.Phone.NUMBER)

                            if (name.isBlank() && nameIdx >= 0) {
                                val contactName = c.getString(nameIdx)
                                if (!contactName.isNullOrBlank()) {
                                    name = contactName
                                }
                            }

                            val contactId = if (idIdx >= 0) c.getString(idIdx) else null
                            val extractedNumbers = mutableListOf<Pair<String, String>>()

                            if (contactId != null) {
                                val allNumbersCursor = context.contentResolver.query(
                                    android.provider.ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                                    arrayOf(
                                        android.provider.ContactsContract.CommonDataKinds.Phone.NUMBER,
                                        android.provider.ContactsContract.CommonDataKinds.Phone.TYPE,
                                        android.provider.ContactsContract.CommonDataKinds.Phone.LABEL
                                    ),
                                    "${android.provider.ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?",
                                    arrayOf(contactId),
                                    null
                                )
                                allNumbersCursor?.use { ac ->
                                    val numColumn =
                                        ac.getColumnIndex(android.provider.ContactsContract.CommonDataKinds.Phone.NUMBER)
                                    val typeColumn =
                                        ac.getColumnIndex(android.provider.ContactsContract.CommonDataKinds.Phone.TYPE)
                                    val labelColumn =
                                        ac.getColumnIndex(android.provider.ContactsContract.CommonDataKinds.Phone.LABEL)

                                    while (ac.moveToNext()) {
                                        if (numColumn >= 0) {
                                            val raw = ac.getString(numColumn)
                                            if (!raw.isNullOrBlank()) {
                                                val clean = raw.replace("[^0-9+]".toRegex(), "")
                                                val type =
                                                    if (typeColumn >= 0) ac.getInt(typeColumn) else android.provider.ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE
                                                val label =
                                                    if (labelColumn >= 0) ac.getString(labelColumn) else null
                                                val typeLabel = when (type) {
                                                    android.provider.ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE -> "Mobile"
                                                    android.provider.ContactsContract.CommonDataKinds.Phone.TYPE_HOME -> "Home"
                                                    android.provider.ContactsContract.CommonDataKinds.Phone.TYPE_WORK -> "Work"
                                                    android.provider.ContactsContract.CommonDataKinds.Phone.TYPE_OTHER -> "Other"
                                                    android.provider.ContactsContract.CommonDataKinds.Phone.TYPE_CUSTOM -> label
                                                        ?: "Custom"

                                                    else -> "Phone"
                                                }
                                                val finalNumber =
                                                    if (clean.isNotBlank()) clean else raw
                                                if (extractedNumbers.none { it.first == finalNumber }) {
                                                    extractedNumbers.add(finalNumber to typeLabel)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // If multiple numbers found, prompt teacher to select which one!
                            if (extractedNumbers.size > 1) {
                                multiplePhoneOptions = extractedNumbers
                            } else if (extractedNumbers.size == 1) {
                                val single = extractedNumbers.first().first
                                parentPhone = single
                                phone = single
                            } else if (numIdx >= 0) {
                                val rawNum = c.getString(numIdx)
                                if (!rawNum.isNullOrBlank()) {
                                    val cleaned = rawNum.replace("[^0-9+]".toRegex(), "")
                                    parentPhone = if (cleaned.isNotBlank()) cleaned else rawNum
                                    phone = parentPhone
                                }
                            }
                        }
                    }
                } catch (e: Exception) {
                    // Fallback
                }
            }
        }
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        if (uri != null) {
            imageUri = uri.toString()
        }
    }

    val isEditMode = student != null
    val isFormValid = roll.isNotBlank() && name.isNotBlank()

    // ── Multi-Phone Selection Dialog ──────────────────────────────────────
    multiplePhoneOptions?.let { options ->
        AlertDialog(
            onDismissRequest = { multiplePhoneOptions = null },
            icon = {
                Icon(
                    Icons.Default.Phone,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = {
                Text(
                    text = "Select Phone Number",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Found ${options.size} numbers for this contact. Choose one to assign:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    options.forEach { (number, label) ->
                        Surface(
                            onClick = {
                                parentPhone = number
                                phone = number
                                multiplePhoneOptions = null
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                            ) {
                                Column {
                                    Text(
                                        text = number,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = "Select",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { multiplePhoneOptions = null }) {
                    Text("Cancel")
                }
            }
        )
    }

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
                    .clickable { launcher.launch("image/*") }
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
            FilledIconButton(
                onClick = { launcher.launch("image/*") },
                shape = CircleShape,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .size(32.dp)
                    .align(Alignment.BottomEnd)
                    .shadow(4.dp, CircleShape)
            ) {
                Icon(
                    imageVector = if (imageUri != null) Icons.Default.Edit else Icons.Default.CameraAlt,
                    contentDescription = "Pick Photo",
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        if (imageUri != null) {
            Spacer(modifier = Modifier.height(2.dp))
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
                Text("Remove Photo", style = MaterialTheme.typography.labelSmall)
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
                        text = "Identity",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Roll Number
                OutlinedTextField(
                    value = roll,
                    onValueChange = { roll = it },
                    label = { Text("Roll Number *") },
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
                    label = { Text("Full Name *") },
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

        Spacer(modifier = Modifier.height(12.dp))

        // ── 4. Classroom Organization ─────────────────────────────────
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
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.size(26.dp)
                    ) {
                        Icon(
                            Icons.Default.School,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(4.dp)
                        )
                    }
                    Text(
                        text = "Classroom",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Course
                OutlinedTextField(
                    value = course,
                    onValueChange = { course = it },
                    label = { Text("Class / Course") },
                    placeholder = { Text("e.g. BCA, Grade 10") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Section
                OutlinedTextField(
                    value = section,
                    onValueChange = { section = it },
                    label = { Text("Section") },
                    placeholder = { Text("e.g. Section A") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ── 5. Contact (Optional) ─────────────────────────────────────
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
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        modifier = Modifier.size(26.dp)
                    ) {
                        Icon(
                            Icons.Default.Call,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(4.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Contact (Optional)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "For WhatsApp reports & direct calls",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                OutlinedTextField(
                    value = parentPhone,
                    onValueChange = {
                        parentPhone = it
                        phone = it
                    },
                    label = { Text("Phone Number") },
                    placeholder = { Text("Type number or tap contacts") },
                    leadingIcon = {
                        Icon(
                            Icons.AutoMirrored.Filled.Chat,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        FilledIconButton(
                            onClick = {
                                val intent = android.content.Intent(
                                    android.content.Intent.ACTION_PICK,
                                    android.provider.ContactsContract.CommonDataKinds.Phone.CONTENT_URI
                                )
                                contactPickerLauncher.launch(intent)
                            },
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            ),
                            modifier = Modifier
                                .padding(end = 4.dp)
                                .size(36.dp)
                        ) {
                            Icon(
                                Icons.Default.Contacts,
                                contentDescription = "Pick from Contacts",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ── 6. Enrollment Status ──────────────────────────────────────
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
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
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

        Spacer(modifier = Modifier.height(20.dp))

        // ── 7. Action Buttons ─────────────────────────────────────────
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
            ) {
                Text("Cancel", fontWeight = FontWeight.SemiBold)
            }

            Button(
                onClick = {
                    if (isFormValid) {
                        onConfirm(
                            roll.trim(),
                            name.trim(),
                            imageUri,
                            course.trim().ifEmpty { "General" },
                            batch.trim().ifEmpty { "General" },
                            section.trim().ifEmpty { "Section A" },
                            phone.trim().ifEmpty { null },
                            parentPhone.trim().ifEmpty { null },
                            null,
                            isLeftCollege,
                            if (isLeftCollege) leftCollegeReason.trim().ifEmpty { null } else null
                        )
                    }
                },
                enabled = isFormValid,
                shape = CircleShape,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
            ) {
                Text(
                    text = if (isEditMode) "Save Changes" else "Add Student",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
