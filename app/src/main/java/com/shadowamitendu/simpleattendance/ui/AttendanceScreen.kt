package com.shadowamitendu.simpleattendance.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.shadowamitendu.simpleattendance.MainViewModel
import com.shadowamitendu.simpleattendance.data.AttendanceStatus
import com.shadowamitendu.simpleattendance.data.StudentEntity
import com.shadowamitendu.simpleattendance.ui.components.EmptyState
import com.shadowamitendu.simpleattendance.ui.components.ExportPdfBottomSheet
import com.shadowamitendu.simpleattendance.ui.components.MaterialYouSearchTopBar
import com.shadowamitendu.simpleattendance.ui.components.MoveToSectionBottomSheet
import com.shadowamitendu.simpleattendance.ui.components.OnboardingOverlay
import com.shadowamitendu.simpleattendance.ui.components.StudentBottomSheetContent
import com.shadowamitendu.simpleattendance.ui.components.StudentListSkeleton
import com.shadowamitendu.simpleattendance.ui.components.SummaryCard
import com.shadowamitendu.simpleattendance.ui.components.SwipeToRevealStudentItem
import com.shadowamitendu.simpleattendance.ui.theme.expressiveBounce
import com.shadowamitendu.simpleattendance.util.ShareUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalFoundationApi::class
)
@Composable
fun AttendanceScreen(
    viewModel: MainViewModel,
    onImportClick: () -> Unit,
    onExportPdfClick: (fileName: String, subject: String, primary: Int, secondary: Int, error: Int) -> Unit,
    onExportCsvClick: () -> Unit,
    onStartRollCall: () -> Unit,
    onShowDatePicker: () -> Unit,
    onOpenDrawer: () -> Unit
) {
    val context = LocalContext.current
    val students by viewModel.filteredStudents.collectAsState()
    val allStudents by viewModel.students.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val selectedRolls by viewModel.selectedRolls.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val subjects by viewModel.subjects.collectAsState()
    val showProfilePictures by viewModel.showProfilePictures.collectAsState()
    val showOnboarding by viewModel.showOnboarding.collectAsState()
    val currentFilter by viewModel.currentFilter.collectAsState()
    val defaulterThreshold by viewModel.defaulterThreshold.collectAsState()
    val isLoaded by viewModel.isLoaded.collectAsState()
    val availableSections by viewModel.availableSections.collectAsState()

    val fileDateFormat = remember { SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()) }
    val displayDateFormat = remember { SimpleDateFormat("EEEE, MMM d, yyyy", Locale.getDefault()) }

    var showBottomSheet by remember { mutableStateOf(false) }
    var showExportSheet by remember { mutableStateOf(false) }
    var showMoveToSectionSheet by remember { mutableStateOf(false) }

    var editingStudent by remember { mutableStateOf<StudentEntity?>(null) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val lazyListState = rememberLazyListState()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val exportSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val moveToSectionSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val primaryColor = MaterialTheme.colorScheme.primary.toArgb()
    val secondaryColor = MaterialTheme.colorScheme.secondary.toArgb()
    val errorColor = MaterialTheme.colorScheme.error.toArgb()

    val isSelectionMode = selectedRolls.isNotEmpty()
    val hasStudents = allStudents.isNotEmpty()

    // Back button handling
    BackHandler(isSelectionMode || searchQuery.isNotEmpty()) {
        if (isSelectionMode) {
            viewModel.clearSelection()
        } else if (searchQuery.isNotEmpty()) {
            viewModel.onSearchQueryChanged("")
        }
    }

    // ── Reset Confirm Dialog ──────────────────────────────────────────
    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset Attendance?") },
            text = {
                Text(
                    "This will mark all students as Absent for ${
                        fileDateFormat.format(
                            selectedDate
                        )
                    }."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showResetConfirm = false
                    viewModel.resetAttendance { success, _ ->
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
    BackHandler(enabled = isSelectionMode || searchQuery.isNotEmpty()) {
        if (isSelectionMode) {
            viewModel.clearSelection()
        } else if (searchQuery.isNotEmpty()) {
            viewModel.onSearchQueryChanged("")
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                if (isSelectionMode) {
                    SelectionModeTopBar(
                        selectedCount = selectedRolls.size,
                        onClearSelection = { viewModel.clearSelection() },
                        onMarkPresent = { viewModel.markSelectedAsPresent { _, _ -> } },
                        onMarkLeft = { viewModel.markSelectedAsLeft { _, _ -> } },
                        onMoveToSection = { showMoveToSectionSheet = true },
                        onDelete = { viewModel.deleteSelected { _, _ -> } }
                    )
                } else {
                    MaterialYouSearchTopBar(
                        query = searchQuery,
                        onQueryChange = { viewModel.onSearchQueryChanged(it) },
                        selectedDate = selectedDate,
                        onOpenDrawer = onOpenDrawer,
                        onShowDatePicker = onShowDatePicker,
                        onExportPdf = { showExportSheet = true }
                    )
                }
            },
            floatingActionButton = {
                if (!isSelectionMode && hasStudents) {
                    ExtendedFloatingActionButton(
                        onClick = onStartRollCall,
                        icon = {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Roll Call Mode"
                            )
                        },
                        text = {
                            Text(
                                text = "Roll Call",
                                fontWeight = FontWeight.Bold
                            )
                        },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .padding(bottom = 8.dp, end = 8.dp)
                            .expressiveBounce(pressedScale = 0.92f)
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
                if (!isLoaded) {
                    StudentListSkeleton()
                } else if (hasStudents) {
                    val (presentCount, absentCount, leftCount) = remember(allStudents) {
                        var p = 0
                        var a = 0
                        var l = 0
                        for (s in allStudents) {
                            when (s.status) {
                                AttendanceStatus.PRESENT -> p++
                                AttendanceStatus.ABSENT -> a++
                                AttendanceStatus.LEFT -> l++
                            }
                        }
                        Triple(p, a, l)
                    }

                    // Drag selection state
                    var initialDragIndex by remember { mutableStateOf<Int?>(null) }
                    var currentDragIndex by remember { mutableStateOf<Int?>(null) }
                    var dragSelectMode by remember { mutableStateOf<Boolean?>(null) }
                    var currentDragY by remember { mutableStateOf<Float?>(null) }
                    var selectionSnapshot by remember { mutableStateOf<Set<String>>(emptySet()) }

                    val currentStudents by rememberUpdatedState(students)
                    val currentSelectedRolls by rememberUpdatedState(selectedRolls)

                    // Auto-scrolling logic during Glide selection
                    LaunchedEffect(initialDragIndex, currentDragY) {
                        if (initialDragIndex != null && currentDragY != null) {
                            while (true) {
                                val y = currentDragY ?: break
                                val viewportHeight =
                                    lazyListState.layoutInfo.viewportSize.height.toFloat()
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
                                        val ratio =
                                            ((y - (viewportHeight - scrollZone)) / scrollZone).coerceIn(
                                                0f,
                                                1f
                                            )
                                        ratio * ratio * 25f
                                    }

                                    else -> 0f
                                }

                                if (scrollAmount != 0f) {
                                    lazyListState.scrollBy(scrollAmount)
                                    val items = lazyListState.layoutInfo.visibleItemsInfo
                                    val studentIndex = getStudentIndexAtY(y, items, currentStudents)
                                    if (studentIndex != null && studentIndex in currentStudents.indices && studentIndex != currentDragIndex) {
                                        currentDragIndex = studentIndex
                                        initialDragIndex?.let { start ->
                                            val willSelect = dragSelectMode ?: true
                                            val min = minOf(start, studentIndex)
                                            val max = maxOf(start, studentIndex)
                                            val rangeRolls =
                                                (min..max).map { currentStudents[it].roll }.toSet()
                                            val newSelection = if (willSelect) {
                                                selectionSnapshot + rangeRolls
                                            } else {
                                                selectionSnapshot - rangeRolls
                                            }
                                            if (newSelection != currentSelectedRolls) {
                                                viewModel.setSelectedRolls(newSelection)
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
                                            val visibleItems = lazyListState.layoutInfo.visibleItemsInfo
                                            val studentIndex = getStudentIndexAtY(
                                                offset.y,
                                                visibleItems,
                                                currentStudents
                                            )
                                            if (studentIndex != null && studentIndex in currentStudents.indices) {
                                                initialDragIndex = studentIndex
                                                currentDragIndex = studentIndex
                                                currentDragY = offset.y
                                                val studentRoll = currentStudents[studentIndex].roll
                                                val isCurrentlySelected = studentRoll in currentSelectedRolls
                                                val willSelect = !isCurrentlySelected
                                                dragSelectMode = willSelect
                                                selectionSnapshot = currentSelectedRolls
                                                val newSelection = if (willSelect) {
                                                    selectionSnapshot + studentRoll
                                                } else {
                                                    selectionSnapshot - studentRoll
                                                }
                                                viewModel.setSelectedRolls(newSelection)
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            }
                                        },
                                        onDrag = { change, _ ->
                                            change.consume()
                                            currentDragY = change.position.y
                                            val visibleItems = lazyListState.layoutInfo.visibleItemsInfo
                                            val hitIdx = getStudentIndexAtY(
                                                change.position.y,
                                                visibleItems,
                                                currentStudents
                                            )
                                            if (hitIdx != null && hitIdx in currentStudents.indices && hitIdx != currentDragIndex) {
                                                currentDragIndex = hitIdx
                                                initialDragIndex?.let { start ->
                                                    val mode = dragSelectMode ?: true
                                                    val min = minOf(start, hitIdx)
                                                    val max = maxOf(start, hitIdx)
                                                    val rangeRolls = (min..max).map { currentStudents[it].roll }.toSet()
                                                    val updatedSelection = if (mode) {
                                                        selectionSnapshot + rangeRolls
                                                    } else {
                                                        selectionSnapshot - rangeRolls
                                                    }
                                                    if (updatedSelection != currentSelectedRolls) {
                                                        viewModel.setSelectedRolls(updatedSelection)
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
                                            selectionSnapshot = emptySet()
                                        },
                                        onDragCancel = {
                                            initialDragIndex = null
                                            currentDragIndex = null
                                            dragSelectMode = null
                                            currentDragY = null
                                            selectionSnapshot = emptySet()
                                        }
                                    )
                                },
                        contentPadding = PaddingValues(
                            top = 8.dp,
                            bottom = 128.dp,
                            start = 16.dp,
                            end = 16.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // 1. Summary Card & Interactive Filters
                        item(key = "summary_card", contentType = "header") {
                            SummaryCard(
                                totalCount = allStudents.size,
                                presentCount = presentCount,
                                absentCount = absentCount,
                                leftCount = leftCount,
                                selectedFilter = currentFilter,
                                onFilterSelected = { viewModel.setFilter(it) },
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }

                        // 3. Student Items
                        itemsIndexed(
                            items = students,
                            key = { _, student -> student.roll },
                            contentType = { _, _ -> "student_card" }
                        ) { index, student ->
                            val isSelected = student.roll in selectedRolls
                            val shape = when {
                                students.size == 1 -> RoundedCornerShape(20.dp)
                                index == 0 -> RoundedCornerShape(
                                    topStart = 20.dp,
                                    topEnd = 20.dp,
                                    bottomStart = 4.dp,
                                    bottomEnd = 4.dp
                                )

                                index == students.size - 1 -> RoundedCornerShape(
                                    topStart = 4.dp,
                                    topEnd = 4.dp,
                                    bottomStart = 20.dp,
                                    bottomEnd = 20.dp
                                )

                                else -> RoundedCornerShape(4.dp)
                            }

                            SwipeToRevealStudentItem(
                                student = student,
                                query = searchQuery,
                                isSelected = isSelected,
                                isSelectionMode = isSelectionMode,
                                shape = shape,
                                onToggleAttendance = { viewModel.toggleAttendance(student) },
                                onToggleSelection = {
                                    viewModel.toggleSelection(student.roll)
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                },
                                onSwipeRight = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    viewModel.toggleAttendance(student)
                                },
                                onMarkLeft = {
                                    viewModel.setStatus(student, AttendanceStatus.LEFT)
                                },
                                onDelete = { viewModel.deleteStudent(student) },
                                onEditDetails = {
                                    editingStudent = student
                                    showBottomSheet = true
                                },
                                onItemClick = {
                                    viewModel.toggleAttendance(student)
                                },
                                showProfilePictures = showProfilePictures,
                                modifier = Modifier.animateItem()
                            )
                        }
                    }
                } else {
                    EmptyState(
                        onImportClick = onImportClick,
                        onAddStudentClick = {
                            editingStudent = null
                            showBottomSheet = true
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        // Interactive Spotlight Walkthrough Tour Overlay (only shown after importing when full UI is present)
        if (showOnboarding && hasStudents) {
            OnboardingOverlay(
                onDismiss = { viewModel.dismissOnboarding() }
            )
        }
    }

    // Export PDF Bottom Sheet
    if (showExportSheet) {
        ExportPdfBottomSheet(
            initialFileName = "Attendance_${fileDateFormat.format(selectedDate)}",
            subjects = subjects,
            sheetState = exportSheetState,
            onDismiss = { showExportSheet = false },
            onConfirm = { fileName, subject ->
                onExportPdfClick(fileName, subject, primaryColor, secondaryColor, errorColor)
                showExportSheet = false
            }
        )
    }

    // Add / Edit Student Bottom Sheet
    if (showBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = { showBottomSheet = false },
            sheetState = sheetState
        ) {
            StudentBottomSheetContent(
                student = editingStudent,
                onDismiss = {
                    scope.launch {
                        sheetState.hide()
                        showBottomSheet = false
                    }
                },
                onConfirm = { roll, name, pickedUri, course, batch, section, phone, parentPhone, email, isLeftCollege, leftCollegeReason ->
                    scope.launch {
                        val finalImageUri = withContext(Dispatchers.IO) {
                            pickedUri?.let { uriString ->
                                if (uriString.startsWith("content://")) {
                                    viewModel.saveImageToInternalStorage(context, uriString.toUri())
                                } else {
                                    uriString
                                }
                            }
                        }

                        if (editingStudent == null) {
                            viewModel.addStudent(
                                roll = roll,
                                name = name,
                                imageUri = finalImageUri,
                                course = course,
                                batch = batch,
                                section = section,
                                phone = phone,
                                parentPhone = parentPhone,
                                email = email,
                                isLeftCollege = isLeftCollege,
                                leftCollegeReason = leftCollegeReason
                            ) { _, _ -> }
                        } else {
                            viewModel.updateStudent(
                                editingStudent!!.copy(
                                    name = name,
                                    imageUri = finalImageUri,
                                    course = course,
                                    batch = batch,
                                    section = section,
                                    phone = phone,
                                    parentPhone = parentPhone,
                                    email = email,
                                    isLeftCollege = isLeftCollege,
                                    leftCollegeReason = leftCollegeReason
                                )
                            )
                        }

                        // Smooth transition delay so the user sees the confirmation before the sheet glides down smoothly
                        delay(240)
                        sheetState.hide()
                        showBottomSheet = false
                    }
                }
            )
        }
    }

    if (showExportSheet) {
        ExportPdfBottomSheet(
            initialFileName = "Attendance_${fileDateFormat.format(selectedDate)}",
            subjects = subjects,
            sheetState = exportSheetState,
            onDismiss = {
                scope.launch { exportSheetState.hide() }.invokeOnCompletion {
                    if (!exportSheetState.isVisible) showExportSheet = false
                }
            },
            onConfirm = { fileName, subject ->
                scope.launch { exportSheetState.hide() }.invokeOnCompletion {
                    if (!exportSheetState.isVisible) showExportSheet = false
                }
                onExportPdfClick(fileName, subject, primaryColor, secondaryColor, errorColor)
            }
        )
    }

    if (showMoveToSectionSheet) {
        MoveToSectionBottomSheet(
            sheetState = moveToSectionSheetState,
            selectedCount = selectedRolls.size,
            availableSections = availableSections,
            onDismiss = {
                scope.launch { moveToSectionSheetState.hide() }.invokeOnCompletion {
                    if (!moveToSectionSheetState.isVisible) showMoveToSectionSheet = false
                }
            },
            onMoveToSection = { sectionName ->
                scope.launch { moveToSectionSheetState.hide() }.invokeOnCompletion {
                    if (!moveToSectionSheetState.isVisible) showMoveToSectionSheet = false
                }
                viewModel.moveSelectedToSection(sectionName) { success, message ->
                    scope.launch {
                        snackbarHostState.showSnackbar(message)
                    }
                }
            },
            onCreateAndMoveToSection = { newSectionName ->
                scope.launch { moveToSectionSheetState.hide() }.invokeOnCompletion {
                    if (!moveToSectionSheetState.isVisible) showMoveToSectionSheet = false
                }
                viewModel.moveSelectedToSection(newSectionName) { success, message ->
                    scope.launch {
                        snackbarHostState.showSnackbar(message)
                    }
                }
            },
            onRenameSection = { oldName, newName ->
                viewModel.renameSection(oldName, newName) { _, message ->
                    scope.launch { snackbarHostState.showSnackbar(message) }
                }
            },
            onDeleteSection = { sectionName ->
                viewModel.deleteSection(sectionName) { _, message ->
                    scope.launch { snackbarHostState.showSnackbar(message) }
                }
            }
        )
    }
}

// ─── Selection Mode Top Bar ──────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectionModeTopBar(
    selectedCount: Int,
    onClearSelection: () -> Unit,
    onMarkPresent: () -> Unit,
    onMarkLeft: () -> Unit,
    onMoveToSection: () -> Unit,
    onDelete: () -> Unit
) {
    TopAppBar(
        modifier = Modifier.statusBarsPadding(),
        title = { Text("$selectedCount selected") },
        navigationIcon = {
            IconButton(onClick = onClearSelection) {
                Icon(Icons.Default.Close, contentDescription = "Clear Selection")
            }
        },
        actions = {
            FilledIconButton(onClick = onMarkPresent) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = "Mark as Present",
                    modifier = Modifier.size(20.dp)
                )
            }
            FilledIconButton(onClick = onMarkLeft) {
                Icon(
                    Icons.AutoMirrored.Filled.ExitToApp,
                    contentDescription = "Mark as Left",
                    modifier = Modifier.size(20.dp)
                )
            }
            FilledIconButton(onClick = onMoveToSection) {
                Icon(
                    Icons.Default.Folder,
                    contentDescription = "Move to Section",
                    modifier = Modifier.size(20.dp)
                )
            }
            FilledIconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Delete",
                    modifier = Modifier.size(20.dp)
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            titleContentColor = MaterialTheme.colorScheme.onSecondaryContainer
        )
    )
}

private fun getStudentIndexAtY(
    y: Float,
    visibleItems: List<androidx.compose.foundation.lazy.LazyListItemInfo>,
    studentsList: List<StudentEntity>
): Int? {
    val studentItems = visibleItems.mapNotNull { item ->
        val roll = item.key as? String ?: return@mapNotNull null
        val sIndex = studentsList.indexOfFirst { it.roll == roll }
        if (sIndex != -1) item to sIndex else null
    }.sortedBy { it.first.offset }

    if (studentItems.isEmpty()) return null

    val first = studentItems.first()
    val last = studentItems.last()

    if (y <= first.first.offset) {
        return first.second
    }
    if (y >= last.first.offset + last.first.size) {
        return last.second
    }

    val hit = studentItems.find { (item, _) ->
        val top = item.offset.toFloat()
        val bottom = (item.offset + item.size).toFloat()
        y in (top - 10f)..(bottom + 10f)
    }
    if (hit != null) {
        return hit.second
    }

    return studentItems.minByOrNull { (item, _) ->
        val center = item.offset + item.size / 2f
        kotlin.math.abs(y - center)
    }?.second
}
