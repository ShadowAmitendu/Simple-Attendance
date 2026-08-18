package com.shadowamitendu.simpleattendance.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

@Composable
fun AlphabetFastScroller(
    availableLetters: List<Char>,
    onLetterSelected: (Char) -> Unit,
    modifier: Modifier = Modifier
) {
    if (availableLetters.size < 2) return

    val haptic = LocalHapticFeedback.current
    var isDragging by remember { mutableStateOf(false) }
    var selectedLetter by remember { mutableStateOf<Char?>(null) }
    var barHeightPx by remember { mutableFloatStateOf(0f) }
    var dragYPx by remember { mutableFloatStateOf(0f) }

    fun handleSelectionAtY(y: Float) {
        if (barHeightPx <= 0f || availableLetters.isEmpty()) return
        val clampedY = y.coerceIn(0f, barHeightPx)
        val letterHeight = barHeightPx / availableLetters.size
        val index = (clampedY / letterHeight).toInt().coerceIn(0, availableLetters.size - 1)
        val letter = availableLetters[index]
        if (letter != selectedLetter) {
            selectedLetter = letter
            dragYPx = clampedY
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onLetterSelected(letter)
        }
    }

    Box(
        modifier = modifier
            .fillMaxHeight()
            .padding(vertical = 12.dp, horizontal = 2.dp),
        contentAlignment = Alignment.CenterEnd
    ) {
        // Floating Bubble Indicator (Google Contacts style)
        AnimatedVisibility(
            visible = isDragging && selectedLetter != null,
            enter = scaleIn(initialScale = 0.75f, animationSpec = androidx.compose.animation.core.tween(500)) + fadeIn(animationSpec = androidx.compose.animation.core.tween(500)),
            exit = scaleOut(targetScale = 0.75f, animationSpec = androidx.compose.animation.core.tween(200)) + fadeOut(animationSpec = androidx.compose.animation.core.tween(200)),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset {
                    IntOffset(
                        x = -(64.dp.roundToPx()),
                        y = (dragYPx - 26.dp.roundToPx()).roundToInt().coerceAtLeast(0)
                    )
                }
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                tonalElevation = 6.dp,
                shadowElevation = 6.dp,
                modifier = Modifier.size(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = selectedLetter?.toString() ?: "",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontSize = 24.sp
                    )
                }
            }
        }

        // Alphabet Vertical Strip
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.75f),
            tonalElevation = 2.dp,
            modifier = Modifier
                .width(22.dp)
                .onGloballyPositioned { coordinates ->
                    barHeightPx = coordinates.size.height.toFloat()
                }
                .pointerInput(availableLetters) {
                    detectVerticalDragGestures(
                        onDragStart = { offset ->
                            isDragging = true
                            handleSelectionAtY(offset.y)
                        },
                        onDragEnd = {
                            isDragging = false
                            selectedLetter = null
                        },
                        onDragCancel = {
                            isDragging = false
                            selectedLetter = null
                        },
                        onVerticalDrag = { change, _ ->
                            change.consume()
                            handleSelectionAtY(change.position.y)
                        }
                    )
                }
                .pointerInput(availableLetters) {
                    detectTapGestures(
                        onPress = { offset ->
                            isDragging = true
                            handleSelectionAtY(offset.y)
                            tryAwaitRelease()
                            isDragging = false
                            selectedLetter = null
                        }
                    )
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                availableLetters.forEach { char ->
                    val isSelected = isDragging && selectedLetter == char
                    Text(
                        text = char.toString(),
                        fontSize = if (availableLetters.size > 18) 9.sp else 11.sp,
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
