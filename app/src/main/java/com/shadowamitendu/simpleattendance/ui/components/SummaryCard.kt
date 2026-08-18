package com.shadowamitendu.simpleattendance.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shadowamitendu.simpleattendance.AttendanceFilter
import com.shadowamitendu.simpleattendance.ui.theme.LeftContainerDark
import com.shadowamitendu.simpleattendance.ui.theme.LeftContainerLight
import com.shadowamitendu.simpleattendance.ui.theme.OnLeftContainerDark
import com.shadowamitendu.simpleattendance.ui.theme.OnLeftContainerLight
import com.shadowamitendu.simpleattendance.ui.theme.OnPresentContainerDark
import com.shadowamitendu.simpleattendance.ui.theme.OnPresentContainerLight
import com.shadowamitendu.simpleattendance.ui.theme.PresentContainerDark
import com.shadowamitendu.simpleattendance.ui.theme.PresentContainerLight
import com.shadowamitendu.simpleattendance.ui.theme.PresentGreen
import com.shadowamitendu.simpleattendance.ui.theme.PresentGreenDark
import com.shadowamitendu.simpleattendance.ui.theme.expressiveBounce
import java.util.Locale

@Composable
fun SummaryCard(
    totalCount: Int,
    presentCount: Int,
    absentCount: Int,
    leftCount: Int,
    selectedFilter: AttendanceFilter = AttendanceFilter.ALL,
    onFilterSelected: (AttendanceFilter) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val rate = if (totalCount > 0) (presentCount.toFloat() / totalCount) else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = rate,
        animationSpec = spring(
            stiffness = Spring.StiffnessMedium,
            dampingRatio = Spring.DampingRatioMediumBouncy
        ),
        label = "AttendanceRateProgress"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StatItem(
                    label = "Total",
                    value = totalCount,
                    isSelected = selectedFilter == AttendanceFilter.ALL,
                    onClick = {
                        onFilterSelected(AttendanceFilter.ALL)
                    },
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    activeBorderColor = MaterialTheme.colorScheme.primary
                )
                StatItem(
                    label = "Present",
                    value = presentCount,
                    isSelected = selectedFilter == AttendanceFilter.PRESENT_TODAY,
                    onClick = {
                        if (selectedFilter == AttendanceFilter.PRESENT_TODAY) {
                            onFilterSelected(AttendanceFilter.ALL)
                        } else {
                            onFilterSelected(AttendanceFilter.PRESENT_TODAY)
                        }
                    },
                    containerColor = if (isDark) PresentContainerDark else PresentContainerLight,
                    contentColor = if (isDark) OnPresentContainerDark else OnPresentContainerLight,
                    activeBorderColor = if (isDark) PresentGreenDark else PresentGreen
                )
                StatItem(
                    label = "Absent",
                    value = absentCount,
                    isSelected = selectedFilter == AttendanceFilter.ABSENT_TODAY,
                    onClick = {
                        if (selectedFilter == AttendanceFilter.ABSENT_TODAY) {
                            onFilterSelected(AttendanceFilter.ALL)
                        } else {
                            onFilterSelected(AttendanceFilter.ABSENT_TODAY)
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    activeBorderColor = MaterialTheme.colorScheme.error
                )
                StatItem(
                    label = "Left",
                    value = leftCount,
                    isSelected = selectedFilter == AttendanceFilter.LEFT_EARLY,
                    onClick = {
                        if (selectedFilter == AttendanceFilter.LEFT_EARLY) {
                            onFilterSelected(AttendanceFilter.ALL)
                        } else {
                            onFilterSelected(AttendanceFilter.LEFT_EARLY)
                        }
                    },
                    containerColor = if (isDark) LeftContainerDark else LeftContainerLight,
                    contentColor = if (isDark) OnLeftContainerDark else OnLeftContainerLight,
                    activeBorderColor = if (isDark) OnLeftContainerDark else OnLeftContainerLight
                )
            }

            if (totalCount > 0) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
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
                        text = String.format(Locale.getDefault(), "%.1f%%", animatedProgress * 100),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) PresentGreenDark else PresentGreen
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (isDark) PresentGreenDark else PresentGreen,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
            }
        }
    }
}

@Composable
private fun RowScope.StatItem(
    label: String,
    value: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    containerColor: Color,
    contentColor: Color,
    activeBorderColor: Color
) {
    val haptic = LocalHapticFeedback.current
    val borderWidth by animateDpAsState(
        targetValue = if (isSelected) 2.dp else 0.dp,
        animationSpec = spring(
            stiffness = Spring.StiffnessMedium,
            dampingRatio = Spring.DampingRatioMediumBouncy
        ),
        label = "stat_border_width_$label"
    )
    val animatedBorderColor by animateColorAsState(
        targetValue = if (isSelected) activeBorderColor else Color.Transparent,
        animationSpec = spring(
            stiffness = Spring.StiffnessMedium,
            dampingRatio = Spring.DampingRatioMediumBouncy
        ),
        label = "stat_border_color_$label"
    )

    Surface(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        modifier = Modifier
            .weight(1f)
            .expressiveBounce(pressedScale = 0.94f),
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = if (borderWidth > 0.dp) BorderStroke(borderWidth, animatedBorderColor) else null
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                color = contentColor.copy(alpha = if (isSelected) 1f else 0.85f),
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            AnimatedContent(
                targetState = value,
                transitionSpec = {
                    if (targetState > initialState) {
                        slideInVertically(animationSpec = androidx.compose.animation.core.tween(120)) { height -> height } + fadeIn(
                            animationSpec = androidx.compose.animation.core.tween(120)
                        ) togetherWith
                                slideOutVertically(
                                    animationSpec = androidx.compose.animation.core.tween(120)
                                ) { height -> -height } + fadeOut(
                            animationSpec = androidx.compose.animation.core.tween(120)
                        )
                    } else {
                        slideInVertically(animationSpec = androidx.compose.animation.core.tween(120)) { height -> -height } + fadeIn(
                            animationSpec = androidx.compose.animation.core.tween(120)
                        ) togetherWith
                                slideOutVertically(
                                    animationSpec = androidx.compose.animation.core.tween(120)
                                ) { height -> height } + fadeOut(
                            animationSpec = androidx.compose.animation.core.tween(120)
                        )
                    }
                },
                label = "stat_$label"
            ) { targetValue ->
                Text(
                    text = targetValue.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = contentColor
                )
            }
        }
    }
}
