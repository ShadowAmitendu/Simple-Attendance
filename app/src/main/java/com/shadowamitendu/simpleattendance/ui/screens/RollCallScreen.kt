package com.shadowamitendu.simpleattendance.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TableView
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.shadowamitendu.simpleattendance.MainViewModel
import com.shadowamitendu.simpleattendance.data.AttendanceStatus
import com.shadowamitendu.simpleattendance.data.StudentEntity
import com.shadowamitendu.simpleattendance.ui.components.DoodleBackground
import com.shadowamitendu.simpleattendance.ui.theme.LocalAttendanceColors
import com.shadowamitendu.simpleattendance.ui.theme.expressiveBounce
import com.shadowamitendu.simpleattendance.util.ShareUtils
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RollCallScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onExportPdfClick: ((fileName: String, subject: String, primary: Int, secondary: Int, error: Int) -> Unit)? = null,
    onExportCsvClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val attendanceColors = LocalAttendanceColors.current
    val allStudents by viewModel.filteredStudents.collectAsState()
    val students = remember(allStudents) { allStudents.filter { !it.isLeftCollege } }
    val selectedDate by viewModel.selectedDate.collectAsState()
    val selectedCourse by viewModel.selectedCourse.collectAsState()
    val selectedSection by viewModel.selectedSection.collectAsState()
    val haptic = LocalHapticFeedback.current

    var currentIndex by remember { mutableIntStateOf(0) }
    var isCompleted by remember { mutableStateOf(false) }
    var isForward by remember { mutableStateOf(true) }
    var lastMarkedInfo by remember { mutableStateOf<Triple<String, String, AttendanceStatus>?>(null) }

    val dateFormat = remember { SimpleDateFormat("EEEE, MMM d, yyyy", Locale.getDefault()) }
    val shortDateFormat = remember { SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()) }
    val totalStudents = students.size
    val currentStudent =
        if (students.isNotEmpty() && currentIndex in students.indices) students[currentIndex] else null
    val progress = if (totalStudents > 0) (currentIndex + 1).toFloat() / totalStudents else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = spring(
            dampingRatio = 0.78f,
            stiffness = 380f
        ),
        label = "RollCallProgress"
    )

    DoodleBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    modifier = Modifier.statusBarsPadding(),
                    title = {
                        Column {
                            Text(
                                text = if (isCompleted) "Roll Call Summary" else "Roll Call",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = dateFormat.format(selectedDate),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.Close, contentDescription = "Close Roll Call")
                        }
                    },
                    actions = {
                        if (!isCompleted) {
                            Button(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    isCompleted = true
                                },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier
                                    .padding(end = 8.dp)
                                    .height(36.dp)
                                    .expressiveBounce()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Done",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Done",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            }
        ) { padding ->
            AnimatedContent(
                targetState = isCompleted,
                transitionSpec = {
                    (fadeIn(tween(200)) + slideInVertically(spring(stiffness = 500f)) { it / 4 }) togetherWith
                            (fadeOut(tween(150)) + slideOutVertically(spring(stiffness = 500f)) { -it / 4 })
                },
                label = "RollCallScreenStateMorph",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) { completed ->
                if (completed) {
                    // ══════════════════════════════════════════════════════════════
                    // 🌟 1. ROLL CALL SUMMARY & SHARE RESULT SCREEN
                    // ══════════════════════════════════════════════════════════════
                    val presentCount = students.count { it.status == AttendanceStatus.PRESENT }
                    val absentCount = students.count { it.status == AttendanceStatus.ABSENT }
                    val leftCount = students.count { it.status == AttendanceStatus.LEFT }
                    val rate = if (totalStudents > 0) (presentCount * 100f / totalStudents) else 0f
                    val absentStudents = students.filter { it.status == AttendanceStatus.ABSENT }
                    val leftStudents = students.filter { it.status == AttendanceStatus.LEFT }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Celebration Banner Card
                        item {
                            ElevatedCard(
                                shape = RoundedCornerShape(24.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = attendanceColors.presentContainer,
                                        modifier = Modifier.size(64.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.Celebration,
                                                contentDescription = null,
                                                tint = attendanceColors.onPresentContainer,
                                                modifier = Modifier.size(36.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "Roll Call Complete! 🎉",
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (selectedCourse == "All" && selectedSection == "All") "All Classes" else "$selectedCourse • $selectedSection",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        // Summary Statistics Cards
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SummaryStatPill(
                                    label = "Total",
                                    value = totalStudents.toString(),
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                SummaryStatPill(
                                    label = "Present",
                                    value = presentCount.toString(),
                                    containerColor = attendanceColors.presentContainer,
                                    contentColor = attendanceColors.onPresentContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                SummaryStatPill(
                                    label = "Absent",
                                    value = absentCount.toString(),
                                    containerColor = attendanceColors.absentContainer,
                                    contentColor = attendanceColors.onAbsentContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                SummaryStatPill(
                                    label = "Left",
                                    value = leftCount.toString(),
                                    containerColor = attendanceColors.leftContainer,
                                    contentColor = attendanceColors.onLeftContainer,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Attendance Rate Progress
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Attendance Rate",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = String.format(
                                                Locale.getDefault(),
                                                "%.1f%%",
                                                rate
                                            ),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = attendanceColors.present
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    LinearProgressIndicator(
                                        progress = { if (totalStudents > 0) rate / 100f else 0f },
                                        color = attendanceColors.present,
                                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(CircleShape)
                                    )
                                }
                            }
                        }

                        // Absent / Left Students Scannable List
                        if (absentStudents.isNotEmpty() || leftStudents.isNotEmpty()) {
                            item {
                                Text(
                                    text = "Review Absentees (${absentStudents.size + leftStudents.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(top = 6.dp)
                                )
                            }

                            items(absentStudents, key = { "absent_${it.roll}" }) { student ->
                                QuickReviewStudentCard(
                                    student = student,
                                    status = AttendanceStatus.ABSENT,
                                    onToggle = {
                                        viewModel.setStatus(student, AttendanceStatus.PRESENT)
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    }
                                )
                            }

                            items(leftStudents, key = { "left_${it.roll}" }) { student ->
                                QuickReviewStudentCard(
                                    student = student,
                                    status = AttendanceStatus.LEFT,
                                    onToggle = {
                                        viewModel.setStatus(student, AttendanceStatus.PRESENT)
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    }
                                )
                            }
                        }

                        // Export & Share Action Buttons
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // 1. Share on WhatsApp / Messenger
                                Button(
                                    onClick = {
                                        ShareUtils.shareAttendanceSummary(
                                            context = context,
                                            students = students,
                                            dateText = dateFormat.format(selectedDate)
                                        )
                                    },
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Share Summary", fontWeight = FontWeight.Bold)
                                }

                                // 2. Export PDF
                                FilledTonalButton(
                                    onClick = {
                                        val fileName =
                                            "Attendance_${shortDateFormat.format(selectedDate)}"
                                        onExportPdfClick?.invoke(fileName, "", 0, 0, 0)
                                    },
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                ) {
                                    Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Export PDF Report", fontWeight = FontWeight.Bold)
                                }

                                // 3. Export CSV
                                if (onExportCsvClick != null) {
                                    OutlinedButton(
                                        onClick = onExportCsvClick,
                                        shape = CircleShape,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp)
                                    ) {
                                        Icon(Icons.Default.TableView, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Export CSV Report", fontWeight = FontWeight.Bold)
                                    }
                                }

                                // 4. Secondary actions (Review again / Done)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    TextButton(
                                        onClick = {
                                            currentIndex = 0
                                            isCompleted = false
                                        }
                                    ) {
                                        Icon(Icons.Default.Refresh, contentDescription = null)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Retake Roll Call")
                                    }

                                    Button(
                                        onClick = onBack,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                        ),
                                        shape = CircleShape
                                    ) {
                                        Text("Done & Return", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // ══════════════════════════════════════════════════════════════
                    // 📱 2. ACTIVE ROLL CALL STEPPER
                    // ══════════════════════════════════════════════════════════════
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Progress & Header
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Student ${if (totalStudents > 0) currentIndex + 1 else 0} of $totalStudents",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "${(progress * 100).toInt()}%",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { animatedProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(CircleShape),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                strokeCap = StrokeCap.Round
                            )
                        }

                        // Large Focused Student Card
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            AnimatedContent(
                                targetState = Pair(currentStudent, isForward),
                                transitionSpec = {
                                    val forward = targetState.second
                                    if (forward) {
                                        (slideInHorizontally(tween(160)) { it / 2 } + fadeIn(tween(160))) togetherWith
                                                (slideOutHorizontally(tween(140)) { -it / 2 } + fadeOut(tween(140)))
                                    } else {
                                        (slideInHorizontally(tween(160)) { -it / 2 } + fadeIn(tween(160))) togetherWith
                                                (slideOutHorizontally(tween(140)) { it / 2 } + fadeOut(tween(140)))
                                    }
                                },
                                label = "StudentCardFlip"
                            ) { (student, _) ->
                                if (student != null) {
                                    ElevatedCard(
                                        shape = RoundedCornerShape(28.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 4.dp)
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(14.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(24.dp)
                                        ) {
                                            // Avatar
                                            Box(
                                                modifier = Modifier
                                                    .size(110.dp)
                                                    .clip(CircleShape)
                                                    .border(
                                                        3.dp,
                                                        if (student.status == AttendanceStatus.PRESENT) attendanceColors.present else MaterialTheme.colorScheme.outlineVariant,
                                                        CircleShape
                                                    )
                                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (student.imageUri != null) {
                                                    AsyncImage(
                                                        model = student.imageUri,
                                                        contentDescription = null,
                                                        modifier = Modifier.fillMaxSize(),
                                                        contentScale = ContentScale.Crop
                                                    )
                                                } else {
                                                    val initial =
                                                        student.name.trim().take(1).uppercase()
                                                    Text(
                                                        text = initial.ifEmpty { "?" },
                                                        style = MaterialTheme.typography.displayMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                            }

                                            // Roll Badge
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = MaterialTheme.colorScheme.secondaryContainer
                                            ) {
                                                Text(
                                                    text = "Roll No: ${student.roll}",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                    modifier = Modifier.padding(
                                                        horizontal = 14.dp,
                                                        vertical = 6.dp
                                                    )
                                                )
                                            }

                                            // Student Name
                                            Text(
                                                text = student.name,
                                                style = MaterialTheme.typography.headlineMedium,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center,
                                                maxLines = 2,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )

                                            // Prominent Status Pill
                                            val (statusText, statusBg, statusFg, statusIcon) = when (student.status) {
                                                AttendanceStatus.PRESENT -> Quadruple(
                                                    "Present",
                                                    attendanceColors.presentContainer,
                                                    attendanceColors.onPresentContainer,
                                                    Icons.Default.CheckCircle
                                                )

                                                AttendanceStatus.ABSENT -> Quadruple(
                                                    "Absent",
                                                    attendanceColors.absentContainer,
                                                    attendanceColors.onAbsentContainer,
                                                    Icons.Default.Cancel
                                                )

                                                AttendanceStatus.LEFT -> Quadruple(
                                                    "Left Early",
                                                    attendanceColors.leftContainer,
                                                    attendanceColors.onLeftContainer,
                                                    Icons.AutoMirrored.Filled.ExitToApp
                                                )
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = statusBg,
                                                border = BorderStroke(
                                                    1.dp,
                                                    statusFg.copy(alpha = 0.35f)
                                                )
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    modifier = Modifier.padding(
                                                        horizontal = 14.dp,
                                                        vertical = 6.dp
                                                    )
                                                ) {
                                                    Icon(
                                                        statusIcon,
                                                        contentDescription = null,
                                                        tint = statusFg,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Text(
                                                        text = statusText,
                                                        style = MaterialTheme.typography.labelLarge,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = statusFg
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Bottom Action Controls
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Navigation row (Prev / Skip / Finish)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        if (currentIndex > 0) {
                                            isForward = false
                                            currentIndex--
                                        }
                                    },
                                    enabled = currentIndex > 0
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = null
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Previous")
                                }

                                TextButton(
                                    onClick = {
                                        isForward = true
                                        if (currentIndex < totalStudents - 1) {
                                            currentIndex++
                                        } else {
                                            isCompleted = true
                                        }
                                    }
                                ) {
                                    Text(if (currentIndex == totalStudents - 1) "Finish" else "Skip")
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null
                                    )
                                }
                            }

                            // Tactile Action Buttons (Absent / Left / Present)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // ABSENT BUTTON
                                Button(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        currentStudent?.let {
                                            viewModel.setStatus(it, AttendanceStatus.ABSENT)
                                            lastMarkedInfo =
                                                Triple(it.roll, it.name, AttendanceStatus.ABSENT)
                                        }
                                        isForward = true
                                        if (currentIndex < totalStudents - 1) {
                                            currentIndex++
                                        } else {
                                            isCompleted = true
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.error,
                                        contentColor = MaterialTheme.colorScheme.onError
                                    ),
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(62.dp)
                                        .expressiveBounce(pressedScale = 0.90f)
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Default.Close, contentDescription = "Absent")
                                        Text("Absent", fontWeight = FontWeight.Bold)
                                    }
                                }

                                // LEFT BUTTON (Warm Amber)
                                FilledTonalButton(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        currentStudent?.let {
                                            viewModel.setStatus(it, AttendanceStatus.LEFT)
                                            lastMarkedInfo =
                                                Triple(it.roll, it.name, AttendanceStatus.LEFT)
                                        }
                                        isForward = true
                                        if (currentIndex < totalStudents - 1) {
                                            currentIndex++
                                        } else {
                                            isCompleted = true
                                        }
                                    },
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = attendanceColors.leftContainer,
                                        contentColor = attendanceColors.onLeftContainer
                                    ),
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(62.dp)
                                        .expressiveBounce(pressedScale = 0.90f)
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.ExitToApp,
                                            contentDescription = "Left Early"
                                        )
                                        Text(
                                            "Left Early",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                }

                                // PRESENT BUTTON (Emerald Green)
                                Button(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        currentStudent?.let {
                                            viewModel.setStatus(it, AttendanceStatus.PRESENT)
                                            lastMarkedInfo =
                                                Triple(it.roll, it.name, AttendanceStatus.PRESENT)
                                        }
                                        isForward = true
                                        if (currentIndex < totalStudents - 1) {
                                            currentIndex++
                                        } else {
                                            isCompleted = true
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = attendanceColors.present,
                                        contentColor = attendanceColors.onPresent
                                    ),
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(62.dp)
                                        .expressiveBounce(pressedScale = 0.90f)
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Default.Check, contentDescription = "Present")
                                        Text("Present", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryStatPill(
    label: String,
    value: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = contentColor.copy(alpha = 0.85f)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )
        }
    }
}

@Composable
private fun QuickReviewStudentCard(
    student: StudentEntity,
    status: AttendanceStatus,
    onToggle: () -> Unit
) {
    val attendanceColors = LocalAttendanceColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = if (status == AttendanceStatus.ABSENT) attendanceColors.absentContainer else attendanceColors.leftContainer,
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (status == AttendanceStatus.ABSENT) Icons.Default.Close else Icons.AutoMirrored.Filled.ExitToApp,
                        contentDescription = null,
                        tint = if (status == AttendanceStatus.ABSENT) attendanceColors.onAbsentContainer else attendanceColors.onLeftContainer,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = student.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Roll: ${student.roll}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            TextButton(
                onClick = onToggle,
                shape = CircleShape
            ) {
                Text("Mark Present", fontWeight = FontWeight.Bold, color = attendanceColors.present)
            }
        }
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
