package com.shadowamitendu.simpleattendance.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.rememberSplineBasedDecay
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.gestures.animateTo
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.shadowamitendu.simpleattendance.data.AttendanceStatus
import com.shadowamitendu.simpleattendance.data.StudentEntity
import com.shadowamitendu.simpleattendance.ui.theme.PresentGreen
import com.shadowamitendu.simpleattendance.ui.theme.expressiveBounce
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

// ─── Drag Anchors ────────────────────────────────────────────────────

enum class DragValue {
    Center,
    EndReveal,
    StartToggle
}

// ─── Swipe-to-Reveal Student Item ────────────────────────────────────

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SwipeToRevealStudentItem(
    student: StudentEntity,
    query: String,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    shape: Shape,
    onToggleAttendance: () -> Unit,
    onToggleSelection: () -> Unit,
    onSwipeRight: () -> Unit,
    onMarkLeft: () -> Unit,
    onDelete: () -> Unit,
    onEditDetails: () -> Unit,
    onItemClick: () -> Unit = onToggleAttendance,
    showProfilePictures: Boolean = true,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val actionsWidth = 180.dp
    val actionsWidthPx = with(density) { actionsWidth.toPx() }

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
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                when {
                    state.requireOffset() > 0 -> MaterialTheme.colorScheme.primaryContainer
                    state.requireOffset() < 0 -> MaterialTheme.colorScheme.surfaceContainerHigh
                    else -> MaterialTheme.colorScheme.surfaceContainer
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
                    color = if (isTargetPresent) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            if (isTargetPresent) Icons.Default.Check else Icons.Default.Close,
                            contentDescription = null,
                            tint = if (isTargetPresent) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            } else if (state.offset < 0) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ActionIconButtonSmall(
                        onClick = onEditDetails,
                        icon = Icons.Default.Edit,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    ActionIconButtonSmall(
                        onClick = {
                            onMarkLeft(); scope.launch { state.animateTo(DragValue.Center) }
                        },
                        icon = Icons.AutoMirrored.Filled.ExitToApp,
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    ActionIconButtonSmall(
                        onClick = {
                            onDelete(); scope.launch { state.animateTo(DragValue.Center) }
                        },
                        icon = Icons.Default.Delete,
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .offset { IntOffset(state.requireOffset().roundToInt(), 0) }
                .anchoredDraggable(
                    state = state,
                    orientation = Orientation.Horizontal,
                    enabled = !isSelectionMode && !student.isLeftCollege
                )
        ) {
            StudentItemContent(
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
                onItemClick = onItemClick,
                showProfilePictures = showProfilePictures
            )
        }
    }
}

// ─── Action Icon Button ──────────────────────────────────────────────

@Composable
fun ActionIconButtonSmall(
    onClick: () -> Unit,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = containerColor,
        modifier = Modifier
            .size(44.dp)
            .expressiveBounce(pressedScale = 0.88f)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

// ─── Student Item Content ────────────────────────────────────────────

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun StudentItemContent(
    student: StudentEntity,
    query: String,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    shape: Shape,
    onToggleAttendance: () -> Unit,
    onToggleSelection: () -> Unit,
    onEditPhoto: () -> Unit,
    onItemClick: () -> Unit = onToggleAttendance,
    showProfilePictures: Boolean = true
) {
    val animatedCardColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainer,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "StudentCardColor"
    )
    val animatedElevation by animateDpAsState(
        targetValue = if (isSelected) 4.dp else 1.5.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "StudentCardElevation"
    )

    val isCardInteractive = isSelectionMode || !student.isLeftCollege

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .expressiveBounce(pressedScale = if (isCardInteractive) 0.985f else 1.0f)
            .clickable(
                enabled = isCardInteractive,
                onClick = {
                    if (isSelectionMode) onToggleSelection() else onItemClick()
                }
            ),
        shape = shape,
        color = if (student.isLeftCollege && !isSelected) MaterialTheme.colorScheme.surfaceContainerLowest else animatedCardColor,
        tonalElevation = if (student.isLeftCollege && !isSelected) 0.dp else animatedElevation,
        shadowElevation = if (isSelected) 2.dp else 0.5.dp,
        border = if (isSelected) {
            BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
        } else {
            BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))
        }
    ) {
        ListItem(
            colors = ListItemDefaults.colors(
                containerColor = Color.Transparent
            ),
            headlineContent = {
                HighlightedText(
                    text = student.name.uppercase(),
                    query = query,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                    highlightStyle = SpanStyle(
                        background = MaterialTheme.colorScheme.primaryContainer,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier.alpha(if (student.isLeftCollege) 0.65f else 1.0f)
                )
            },
            supportingContent = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.alpha(if (student.isLeftCollege) 0.75f else 1.0f)
                ) {
                    HighlightedText(
                        text = "Roll: ${student.roll}",
                        query = query,
                        style = MaterialTheme.typography.bodySmall,
                        highlightStyle = SpanStyle(
                            background = MaterialTheme.colorScheme.primaryContainer,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            },
            leadingContent = {
                if (showProfilePictures || isSelected || student.isLeftCollege) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(
                                color = when {
                                    isSelected -> MaterialTheme.colorScheme.primary
                                    student.imageUri != null -> MaterialTheme.colorScheme.surfaceContainerHigh
                                    else -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                }
                            )
                            .expressiveBounce(pressedScale = 0.92f)
                            .clickable(!isSelectionMode) { onEditPhoto() },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        } else if (student.imageUri != null) {
                            AsyncImage(
                                model = student.imageUri,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            val initial = student.name.trim().take(1).uppercase()
                            if (initial.isNotEmpty()) {
                                Text(
                                    text = initial,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            } else {
                                Icon(
                                    Icons.Default.Person,
                                    contentDescription = null,
                                    modifier = Modifier.size(26.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                        }
                    }
                }
            },
            trailingContent = {
                if (student.isLeftCollege) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.height(34.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        ) {
                            Text(
                                text = "Left College",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                } else {
                    AnimatedContent(
                        targetState = student.status,
                        transitionSpec = {
                            (scaleIn(
                                initialScale = 0.8f,
                                animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMedium)
                            ) + fadeIn(animationSpec = androidx.compose.animation.core.tween(150))) togetherWith
                                    (scaleOut(
                                        targetScale = 0.8f,
                                        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMedium)
                                    ) + fadeOut(animationSpec = androidx.compose.animation.core.tween(100)))
                        },
                        label = "StudentStatusButtonMorph"
                    ) { status ->
                        when (status) {
                            AttendanceStatus.PRESENT -> {
                                Button(
                                    onClick = onToggleAttendance,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = PresentGreen,
                                        contentColor = Color.White
                                    ),
                                    shape = CircleShape,
                                    contentPadding = PaddingValues(horizontal = 14.dp),
                                    modifier = Modifier
                                        .height(34.dp)
                                        .expressiveBounce(pressedScale = 0.90f)
                                ) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        " Present",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            AttendanceStatus.ABSENT -> {
                                OutlinedButton(
                                    onClick = onToggleAttendance,
                                    contentPadding = PaddingValues(horizontal = 14.dp),
                                    modifier = Modifier
                                        .height(34.dp)
                                        .expressiveBounce(pressedScale = 0.90f),
                                    shape = CircleShape,
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(
                                            alpha = 0.35f
                                        ),
                                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                                    ),
                                    border = BorderStroke(
                                        1.2.dp,
                                        MaterialTheme.colorScheme.error.copy(alpha = 0.65f)
                                    )
                                ) {
                                    Text(
                                        "Absent",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            AttendanceStatus.LEFT -> {
                                FilledTonalButton(
                                    onClick = onToggleAttendance,
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                                    ),
                                    shape = CircleShape,
                                    contentPadding = PaddingValues(horizontal = 14.dp),
                                    modifier = Modifier
                                        .height(34.dp)
                                        .expressiveBounce(pressedScale = 0.90f)
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ExitToApp,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        " Left Early",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        )
    }
}

// ─── Highlighted Text (for search) ───────────────────────────────────

@Composable
fun HighlightedText(
    text: String,
    query: String,
    style: TextStyle,
    highlightStyle: SpanStyle,
    modifier: Modifier = Modifier
) {
    if (query.isBlank() || !text.contains(query, ignoreCase = true)) {
        Text(text = text, style = style, modifier = modifier)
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
    Text(text = annotatedString, style = style, modifier = modifier)
}
