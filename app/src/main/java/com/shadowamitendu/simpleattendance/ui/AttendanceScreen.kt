package com.shadowamitendu.simpleattendance.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.spring
import androidx.compose.animation.rememberSplineBasedDecay
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.gestures.animateTo
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.withFrameMillis
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import coil3.compose.AsyncImage
import com.shadowamitendu.simpleattendance.MainViewModel
import com.shadowamitendu.simpleattendance.data.AttendanceStatus
import com.shadowamitendu.simpleattendance.data.StudentEntity
import com.shadowamitendu.simpleattendance.ui.components.ExportPdfBottomSheet
import com.shadowamitendu.simpleattendance.ui.theme.LocalAttendanceColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun AttendanceScreen(
    viewModel: MainViewModel,
    onImportClick: () -> Unit,
    onExportClick: (fileName: String, subject: String, primary: Int, secondary: Int, error: Int) -> Unit,
    onShowDatePicker: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val context = LocalContext.current
    val students by viewModel.filteredStudents.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val selectedRolls by viewModel.selectedRolls.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val subjects by viewModel.subjects.collectAsState()
    val showProfilePictures by viewModel.showProfilePictures.collectAsState()
    val showOnboarding by viewModel.showOnboarding.collectAsState()

    val fullDateFormat = remember { SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault()) }
    val fileDateFormat = remember { SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()) }

    var showBottomSheet by remember { mutableStateOf(false) }
    var showExportSheet by remember { mutableStateOf(false) }
    var editingStudent by remember { mutableStateOf<StudentEntity?>(null) }

    var isSearchActive by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val focusRequester = remember { FocusRequester() }
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val haptic = LocalHapticFeedback.current
    val lazyListState = rememberLazyListState()
    val sheetState = rememberModalBottomSheetState()
    val exportSheetState = rememberModalBottomSheetState()

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    val primaryColor = MaterialTheme.colorScheme.primary.toArgb()
    val secondaryColor = MaterialTheme.colorScheme.secondary.toArgb()
    val errorColor = MaterialTheme.colorScheme.error.toArgb()

    val isSelectionMode = selectedRolls.isNotEmpty()

    // Back button handling
    BackHandler(isSelectionMode || isSearchActive) {
        if (isSelectionMode) {
            viewModel.clearSelection()
        } else if (isSearchActive) {
            isSearchActive = false
            viewModel.onSearchQueryChanged("")
        }
    }

    LaunchedEffect(isSearchActive) {
        if (isSearchActive) {
            delay(100) // Ensure TextField is composed
            focusRequester.requestFocus()
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset Attendance?") },
            text = { Text("This will mark all students as Absent.") },
            confirmButton = {
                TextButton(onClick = {
                    showResetConfirm = false
                    viewModel.resetAttendance { success, message ->
                        if (success) {
                            scope.launch {
                                val result = snackbarHostState.showSnackbar(
                                    message = "Attendance Reset",
                                    actionLabel = "Undo",
                                    duration = SnackbarDuration.Short
                                )
                                if (result == SnackbarResult.ActionPerformed) {
                                    viewModel.undoReset()
                                }
                            }
                        }
                    }
                }) { Text("Reset") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Cancel") }
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                if (isSelectionMode) {
                    TopAppBar(
                        title = { Text("${selectedRolls.size} selected") },
                        navigationIcon = {
                            IconButton(onClick = { viewModel.clearSelection() }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear Selection")
                            }
                        },
                        actions = {
                            IconButton(onClick = { viewModel.markSelectedAsPresent { _, _ -> } }) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = "Mark as Present"
                                )
                            }
                            IconButton(onClick = { viewModel.markSelectedAsLeft { _, _ -> } }) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ExitToApp,
                                    contentDescription = "Mark as Left"
                                )
                            }
                            IconButton(onClick = { viewModel.deleteSelected { _, _ -> } }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            titleContentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    )
                } else if (isSearchActive) {
                    TopAppBar(
                        title = {
                            TextField(
                                value = searchQuery,
                                onValueChange = { viewModel.onSearchQueryChanged(it) },
                                placeholder = { Text("Search students...") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(focusRequester),
                                singleLine = true,
                                trailingIcon = {
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { viewModel.onSearchQueryChanged("") }) {
                                            Icon(Icons.Default.Close, contentDescription = "Clear")
                                        }
                                    }
                                },
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    disabledContainerColor = Color.Transparent,
                                    cursorColor = MaterialTheme.colorScheme.primary,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent
                                ),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() })
                            )
                        },
                        navigationIcon = {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = null,
                                modifier = Modifier.padding(start = 16.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        actions = {
                            IconButton(onClick = {
                                isSearchActive = false
                                viewModel.onSearchQueryChanged("")
                            }) {
                                Icon(Icons.Default.Close, contentDescription = "Close Search")
                            }
                        }
                    )
                } else {
                    TopAppBar(
                        title = {
                            Column(modifier = Modifier.clickable { onShowDatePicker() }) {
                                Text("Attendance", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = fullDateFormat.format(selectedDate),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        scrollBehavior = scrollBehavior,
                        actions = {
                            IconButton(onClick = { isSearchActive = true }) {
                                Icon(Icons.Default.Search, contentDescription = "Search")
                            }
                            IconButton(onClick = onShowDatePicker) {
                                Icon(Icons.Default.DateRange, contentDescription = "Select Date")
                            }
                            if (students.isNotEmpty() || searchQuery.isNotEmpty()) {
                                IconButton(onClick = { showExportSheet = true }) {
                                    Icon(Icons.Default.PictureAsPdf, contentDescription = "Export PDF")
                                }
                            }
                            IconButton(onClick = onNavigateToSettings) {
                                Icon(Icons.Default.Settings, contentDescription = "Settings")
                            }
                        }
                    )
                }
            }
        ) { padding ->
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = { 
                    if (!isSelectionMode) {
                        showResetConfirm = true 
                    }
                },
                modifier = Modifier.padding(padding)
            ) {
                if (students.isNotEmpty() || searchQuery.isNotEmpty()) {
                    val allStudents by viewModel.students.collectAsState()
                    val presentCount = allStudents.count { it.status == AttendanceStatus.PRESENT }
                    val absentCount = allStudents.count { it.status == AttendanceStatus.ABSENT }
                    val leftCount = allStudents.count { it.status == AttendanceStatus.LEFT }

                    // Track drag selection
                    var initialDragIndex by remember { mutableStateOf<Int?>(null) }
                    var currentDragIndex by remember { mutableStateOf<Int?>(null) }
                    var dragSelectMode by remember { mutableStateOf<Boolean?>(null) } // true for select, false for deselect
                    var currentDragY by remember { mutableStateOf<Float?>(null) }

                    val currentStudents by rememberUpdatedState(students)
                    val currentSelectedRolls by rememberUpdatedState(selectedRolls)

                    // Auto-scrolling logic
                    LaunchedEffect(initialDragIndex, currentDragY) {
                        if (initialDragIndex != null && currentDragY != null) {
                            while (true) {
                                val y = currentDragY ?: break
                                val viewportHeight = lazyListState.layoutInfo.viewportSize.height.toFloat()
                                if (viewportHeight <= 0f) {
                                    delay(16)
                                    continue
                                }
                                
                                val scrollZone = 120f
                                val scrollAmount = when {
                                    y < scrollZone -> {
                                        val ratio = ((scrollZone - y) / scrollZone).coerceIn(0f, 1f)
                                        -ratio * ratio * 25f 
                                    }
                                    y > viewportHeight - scrollZone -> {
                                        val ratio = ((y - (viewportHeight - scrollZone)) / scrollZone).coerceIn(0f, 1f)
                                        ratio * ratio * 25f
                                    }
                                    else -> 0f
                                }
                                
                                if (scrollAmount != 0f) {
                                    lazyListState.scrollBy(scrollAmount)
                                    
                                    val items = lazyListState.layoutInfo.visibleItemsInfo
                                    val hitItem = items.find { 
                                        y.toInt() in it.offset..(it.offset + it.size) 
                                    }
                                    if (hitItem != null && hitItem.index > 0) {
                                        val studentIndex = hitItem.index - 1
                                        if (studentIndex in currentStudents.indices && studentIndex != currentDragIndex) {
                                            currentDragIndex = studentIndex
                                            initialDragIndex?.let { start ->
                                                val min = if (start < studentIndex) start else studentIndex
                                                val max = if (start > studentIndex) start else studentIndex
                                                val rollsInRange = (min..max).map { currentStudents[it].roll }
                                                viewModel.updateSelectionRange(rollsInRange, dragSelectMode ?: true)
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            }
                                        }
                                    }
                                }
                                withFrameMillis { } 
                            }
                        }
                    }

                    LazyColumn(
                        state = lazyListState,
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                detectDragGesturesAfterLongPress(
                                    onDragStart = { offset ->
                                        currentDragY = offset.y
                                        val items = lazyListState.layoutInfo.visibleItemsInfo
                                        // Find item with a bit of tolerance to ensure hits
                                        val hitItem = items.find { 
                                            offset.y.toInt() in (it.offset - 10)..(it.offset + it.size + 10)
                                        }
                                        if (hitItem != null && hitItem.index > 0) {
                                            val studentIndex = hitItem.index - 1
                                            if (studentIndex in currentStudents.indices) {
                                                initialDragIndex = studentIndex
                                                currentDragIndex = studentIndex
                                                val student = currentStudents[studentIndex]
                                                val isSelected = student.roll in currentSelectedRolls
                                                dragSelectMode = !isSelected
                                                
                                                viewModel.toggleSelection(student.roll)
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            }
                                        }
                                    },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        val y = change.position.y
                                        currentDragY = y
                                        val items = lazyListState.layoutInfo.visibleItemsInfo
                                        val hitItem = items.find { 
                                            y.toInt() in (it.offset - 10)..(it.offset + it.size + 10)
                                        }
                                        
                                        if (hitItem != null && hitItem.index > 0) {
                                            val studentIndex = hitItem.index - 1
                                            if (studentIndex in currentStudents.indices && studentIndex != currentDragIndex) {
                                                currentDragIndex = studentIndex
                                                initialDragIndex?.let { start ->
                                                    val min = if (start < studentIndex) start else studentIndex
                                                    val max = if (start > studentIndex) start else studentIndex
                                                    val rollsInRange = (min..max).map { currentStudents[it].roll }
                                                    viewModel.updateSelectionRange(rollsInRange, dragSelectMode ?: true)
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                }
                                            }
                                        }
                                    },
                                    onDragEnd = {
                                        initialDragIndex = null
                                        currentDragIndex = null
                                        dragSelectMode = null
                                        currentDragY = null
                                    },
                                    onDragCancel = {
                                        initialDragIndex = null
                                        currentDragIndex = null
                                        dragSelectMode = null
                                        currentDragY = null
                                    }
                                )
                            },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        item {
                            // Summary Card
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    StatItem(
                                        "Total",
                                        allStudents.size.toString(),
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    StatItem(
                                        "Present",
                                        presentCount.toString(),
                                        MaterialTheme.colorScheme.primary
                                    )
                                    StatItem(
                                        "Absent",
                                        absentCount.toString(),
                                        MaterialTheme.colorScheme.error
                                    )
                                    StatItem(
                                        "Left",
                                        leftCount.toString(),
                                        MaterialTheme.colorScheme.outline
                                    )
                                }
                            }
                        }

                        itemsIndexed(students, key = { _, s -> s.roll }) { index, student ->
                            val shape = when {
                                students.size == 1 -> RoundedCornerShape(24.dp)
                                index == 0 -> RoundedCornerShape(
                                    topStart = 24.dp,
                                    topEnd = 24.dp,
                                    bottomStart = 4.dp,
                                    bottomEnd = 4.dp
                                )

                                index == students.lastIndex -> RoundedCornerShape(
                                    topStart = 4.dp,
                                    topEnd = 4.dp,
                                    bottomStart = 24.dp,
                                    bottomEnd = 24.dp
                                )

                                else -> RoundedCornerShape(4.dp)
                            }

                            SwipeToRevealStudentItem(
                                student = student,
                                query = searchQuery,
                                isSelected = student.roll in selectedRolls,
                                isSelectionMode = isSelectionMode,
                                shape = shape,
                                onToggleAttendance = { viewModel.toggleAttendance(student) },
                                onToggleSelection = { viewModel.toggleSelection(student.roll) },
                                onSwipeRight = {
                                    viewModel.toggleAttendance(student)
                                },
                                onMarkLeft = {
                                    viewModel.setStatus(
                                        student,
                                        AttendanceStatus.LEFT
                                    )
                                },
                                onDelete = { viewModel.deleteStudent(student) },
                                onEditDetails = {
                                    editingStudent = student
                                    showBottomSheet = true
                                },
                                showProfilePictures = showProfilePictures
                            )
                        }
                    }
                } else {
                    EmptyState(onImportClick)
                }
            }
        }

        // Onboarding Overlay
        if (showOnboarding) {
            OnboardingOverlay(onDismiss = { viewModel.dismissOnboarding() })
        }
    }

    if (showExportSheet) {
        ExportPdfBottomSheet(
            initialFileName = "Attendance_${fileDateFormat.format(selectedDate)}",
            subjects = subjects,
            sheetState = exportSheetState,
            onDismiss = { showExportSheet = false },
            onConfirm = { fileName, subject ->
                scope.launch { exportSheetState.hide() }.invokeOnCompletion {
                    if (!exportSheetState.isVisible) showExportSheet = false
                }
                onExportClick(
                    fileName,
                    subject,
                    primaryColor,
                    secondaryColor,
                    errorColor
                )
            }
        )
    }

    if (showBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = { showBottomSheet = false },
            sheetState = sheetState
        ) {
            StudentBottomSheetContent(
                student = editingStudent,
                onDismiss = {
                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                        if (!sheetState.isVisible) showBottomSheet = false
                    }
                },
                onConfirm = { roll, name, pickedUri ->
                    val finalImageUri = pickedUri?.let { uriString ->
                        if (uriString.startsWith("content://")) {
                            viewModel.saveImageToInternalStorage(
                                context,
                                uriString.toUri()
                            )
                        } else {
                            uriString
                        }
                    }

                    if (editingStudent == null) {
                        viewModel.addStudent(roll, name, finalImageUri) { _, _ -> }
                    } else {
                        viewModel.updateStudent(
                            editingStudent!!.copy(
                                name = name,
                                imageUri = finalImageUri
                            )
                        )
                    }
                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                        if (!sheetState.isVisible) showBottomSheet = false
                    }
                }
            )
        }
    }
}

@Composable
fun StudentBottomSheetContent(
    student: StudentEntity?,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String?) -> Unit
) {
    var roll by remember { mutableStateOf(student?.roll ?: "") }
    var name by remember { mutableStateOf(student?.name ?: "") }
    var imageUri by remember { mutableStateOf(student?.imageUri) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        if (uri != null) {
            imageUri = uri.toString()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (student == null) "Add Student" else "Edit Student",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Profile Picture
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable { launcher.launch("image/*") },
            contentAlignment = Alignment.Center
        ) {
            if (imageUri != null) {
                AsyncImage(
                    model = imageUri,
                    contentDescription = "Profile Picture",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    Icons.Default.Person,
                    contentDescription = "Add Photo",
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Edit Overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f)),
                contentAlignment = Alignment.BottomCenter
            ) {
                Icon(
                    Icons.Default.Edit,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .size(20.dp)
                        .padding(bottom = 4.dp)
                )
            }
        }

        if (imageUri != null) {
            TextButton(
                onClick = { imageUri = null },
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Remove Photo")
            }
        } else {
            Spacer(modifier = Modifier.height(24.dp))
        }

        TextField(
            value = roll,
            onValueChange = { roll = it },
            label = { Text("Roll Number") },
            modifier = Modifier.fillMaxWidth(),
            enabled = student == null // Don't allow editing PK
        )
        Spacer(modifier = Modifier.height(16.dp))
        TextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Full Name") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(32.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onDismiss) { Text("Cancel") }
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = { onConfirm(roll, name, imageUri) }) {
                Text(if (student == null) "Add" else "Save")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun OnboardingOverlay(onDismiss: () -> Unit) {
    var step by remember { mutableStateOf(0) }
    val steps = listOf(
        OnboardingStep(
            title = "Welcome to Simple Attendance!",
            description = "Let's quickly show you how to use the app.",
            icon = Icons.Default.Info
        ),
        OnboardingStep(
            title = "Import Your Data",
            description = "Click the 'Import CSV' button below to quickly load your student list from a spreadsheet.",
            icon = Icons.Default.Add
        ),
        OnboardingStep(
            title = "Mark Attendance",
            description = "Tap a student to mark them Present. Swipe Right to toggle status, or Swipe Left for more options like 'Mark as Left'.",
            icon = Icons.Default.Check
        ),
        OnboardingStep(
            title = "Select Date",
            description = "Tap the date in the top bar to change the attendance day.",
            icon = Icons.Default.DateRange
        ),
        OnboardingStep(
            title = "Export Reports",
            description = "Once done, tap the PDF icon to generate a professional attendance report for your records.",
            icon = Icons.Default.PictureAsPdf
        ),
        OnboardingStep(
            title = "App Settings",
            description = "Access subjects, dark mode, and data management from the Settings icon.",
            icon = Icons.Default.Settings
        )
    )

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.Black.copy(alpha = 0.7f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(24.dp)
                ) {
                    val currentStep = steps[step]
                    
                    Icon(
                        imageVector = currentStep.icon,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Text(
                        text = currentStep.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = currentStep.description,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    Spacer(modifier = Modifier.height(32.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text("Skip")
                        }
                        
                        Row {
                            if (step > 0) {
                                TextButton(onClick = { step-- }) {
                                    Text("Back")
                                }
                            }
                            
                            Button(
                                onClick = {
                                    if (step < steps.size - 1) step++ else onDismiss()
                                }
                            ) {
                                Text(if (step < steps.size - 1) "Next" else "Get Started")
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Progress dots
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        steps.forEachIndexed { index, _ ->
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (index == step) MaterialTheme.colorScheme.primary 
                                        else MaterialTheme.colorScheme.outlineVariant
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}

data class OnboardingStep(
    val title: String,
    val description: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

@Composable
fun HighlightedText(text: String, query: String, style: TextStyle, highlightStyle: SpanStyle) {
    if (query.isBlank() || !text.contains(query, ignoreCase = true)) {
        Text(text = text, style = style)
        return
    }
    val annotatedString = buildAnnotatedString {
        val lowerText = text.lowercase()
        val lowerQuery = query.lowercase()
        var start = 0
        while (true) {
            val index = lowerText.indexOf(lowerQuery, start)
            if (index == -1) {
                append(text.substring(start))
                break
            }
            append(text.substring(start, index))
            withStyle(highlightStyle) {
                append(text.substring(index, index + query.length))
            }
            start = index + query.length
        }
    }
    Text(text = annotatedString, style = style)
}

enum class DragValue {
    Center,
    EndReveal,
    StartToggle
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SwipeToRevealStudentItem(
    student: StudentEntity,
    query: String,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    shape: androidx.compose.ui.graphics.Shape,
    onToggleAttendance: () -> Unit,
    onToggleSelection: () -> Unit,
    onSwipeRight: () -> Unit,
    onMarkLeft: () -> Unit,
    onDelete: () -> Unit,
    onEditDetails: () -> Unit,
    showProfilePictures: Boolean = true
) {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val actionsWidth = 180.dp
    val actionsWidthPx = with(density) { actionsWidth.toPx() }
    val attendanceColors = LocalAttendanceColors.current

    val anchors = remember(density, actionsWidthPx) {
        DraggableAnchors {
            DragValue.Center at 0f
            DragValue.EndReveal at -actionsWidthPx
            DragValue.StartToggle at density.run { 80.dp.toPx() }
        }
    }

    val decaySpec = rememberSplineBasedDecay<Float>()
    val currentOnSwipeRight by rememberUpdatedState(onSwipeRight)
    var hasTriggeredAction by remember(student.roll) { mutableStateOf(false) }

    val state = remember(student.roll) {
        AnchoredDraggableState(
            initialValue = DragValue.Center,
            anchors = anchors,
            positionalThreshold = { distance: Float -> distance * 0.3f },
            velocityThreshold = { density.run { 100.dp.toPx() } },
            snapAnimationSpec = spring(),
            decayAnimationSpec = decaySpec,
            confirmValueChange = { newValue ->
                if (newValue == DragValue.StartToggle) {
                    if (!hasTriggeredAction) {
                        currentOnSwipeRight()
                        hasTriggeredAction = true
                    }
                    false
                } else {
                    true
                }
            }
        )
    }

    // Reset the trigger flag when the item is back at center
    LaunchedEffect(state.offset) {
        if (state.offset == 0f) {
            hasTriggeredAction = false
        }
    }

    LaunchedEffect(anchors) {
        state.updateAnchors(anchors)
    }

    // Keep the status stable while the user is swiping or the item is snapping back
    var stableStatus by remember(student.roll) { mutableStateOf(student.status) }
    LaunchedEffect(state.currentValue, state.isAnimationRunning, student.status) {
        if (state.currentValue == DragValue.Center && !state.isAnimationRunning) {
            stableStatus = student.status
        }
    }

    LaunchedEffect(isSelectionMode) {
        if (isSelectionMode && state.currentValue != DragValue.Center) {
            state.animateTo(DragValue.Center)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                when {
                    state.requireOffset() > 0 -> MaterialTheme.colorScheme.primaryContainer
                    state.requireOffset() < 0 -> MaterialTheme.colorScheme.secondaryContainer
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
            )
    ) {
        Row(
            modifier = Modifier
                .matchParentSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (state.requireOffset() > 0) Arrangement.Start else Arrangement.End
        ) {
            if (state.offset > 0) {
                val nextStatus = when (stableStatus) {
                    AttendanceStatus.PRESENT -> AttendanceStatus.ABSENT
                    AttendanceStatus.ABSENT -> AttendanceStatus.PRESENT
                    AttendanceStatus.LEFT -> AttendanceStatus.ABSENT
                }
                val isTargetPresent = nextStatus == AttendanceStatus.PRESENT
                Surface(
                    shape = CircleShape,
                    color = if (isTargetPresent) attendanceColors.present else attendanceColors.absent,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            if (isTargetPresent) Icons.Default.Check else Icons.Default.Close,
                            contentDescription = null,
                            tint = if (isTargetPresent) attendanceColors.onPresent else attendanceColors.onAbsent
                        )
                    }
                }
            } else if (state.offset < 0) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ActionIconButtonSmall(
                        onClick = onEditDetails,
                        icon = Icons.Default.Edit,
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                    ActionIconButtonSmall(
                        onClick = {
                            onMarkLeft(); scope.launch {
                            state.animateTo(
                                DragValue.Center
                            )
                        }
                        },
                        icon = Icons.AutoMirrored.Filled.ExitToApp,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                    ActionIconButtonSmall(
                        onClick = {
                            onDelete(); scope.launch {
                            state.animateTo(
                                DragValue.Center
                            )
                        }
                        },
                        icon = Icons.Default.Delete,
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .offset { IntOffset(state.requireOffset().roundToInt(), 0) }
                .anchoredDraggable(state, Orientation.Horizontal, enabled = !isSelectionMode)
        ) {
            StudentItem(
                student = student,
                query = query,
                isSelected = isSelected,
                isSelectionMode = isSelectionMode,
                shape = shape,
                onToggleAttendance = {
                    if (state.currentValue != DragValue.Center) {
                        scope.launch { state.animateTo(DragValue.Center) }
                    } else {
                        onToggleAttendance()
                    }
                },
                onToggleSelection = onToggleSelection,
                onEditPhoto = onEditDetails,
                showProfilePictures = showProfilePictures
            )
        }
    }
}

@Composable
fun ActionIconButtonSmall(
    onClick: () -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    containerColor: Color
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = containerColor,
        modifier = Modifier.size(44.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
fun StatItem(
    label: String,
    value: String,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun StudentItem(
    student: StudentEntity,
    query: String,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    shape: androidx.compose.ui.graphics.Shape,
    onToggleAttendance: () -> Unit,
    onToggleSelection: () -> Unit,
    onEditPhoto: () -> Unit,
    showProfilePictures: Boolean = true
) {
    val haptic = LocalHapticFeedback.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = {
                    if (isSelectionMode) onToggleSelection() else onToggleAttendance()
                }
            ),
        shape = shape,
        color = if (isSelected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = if (isSelected) 4.dp else 0.dp
    ) {
        val attendanceColors = LocalAttendanceColors.current
        ListItem(
            headlineContent = {
                HighlightedText(
                    text = student.name.uppercase(),
                    query = query,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                    highlightStyle = SpanStyle(
                        background = MaterialTheme.colorScheme.primaryContainer,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            },
            supportingContent = {
                HighlightedText(
                    text = "Roll: ${student.roll}",
                    query = query,
                    style = MaterialTheme.typography.bodySmall,
                    highlightStyle = SpanStyle(
                        background = MaterialTheme.colorScheme.primaryContainer,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            },
            leadingContent = {
                if (showProfilePictures || isSelected) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer
                            )
                            .clickable(!isSelectionMode) { onEditPhoto() },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        } else if (student.imageUri != null) {
                            AsyncImage(
                                model = student.imageUri,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = null,
                                modifier = Modifier.size(32.dp),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            },
            trailingContent = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when (student.status) {
                        AttendanceStatus.PRESENT -> {
                            Button(
                                onClick = onToggleAttendance,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = attendanceColors.present.copy(alpha = 0.15f),
                                    contentColor = attendanceColors.present
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text("Present", style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        AttendanceStatus.ABSENT -> {
                            OutlinedButton(
                                onClick = onToggleAttendance,
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                modifier = Modifier.height(36.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = attendanceColors.absent
                                ),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    attendanceColors.absent.copy(alpha = 0.4f)
                                )
                            ) {
                                Text("Absent", style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        AttendanceStatus.LEFT -> {
                            Button(
                                onClick = onToggleAttendance,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = attendanceColors.left.copy(alpha = 0.15f),
                                    contentColor = attendanceColors.left
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text("Left", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            },
            colors = ListItemDefaults.colors(
                containerColor = Color.Transparent
            )
        )
    }
}

@Composable
fun EmptyState(onImportClick: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(32.dp)
        ) {
            Icon(
                Icons.Default.Warning,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.outline
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "No students added yet",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.outline
            )
            Text(
                text = "Add students manually or import a CSV file",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(top = 8.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = onImportClick) {
                Text("Import CSV")
            }
        }
    }
}
