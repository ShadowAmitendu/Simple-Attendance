package com.shadowamitendu.simpleattendance.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.shadowamitendu.simpleattendance.ui.theme.expressiveBounce

data class TutorialStep(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val spotlightFractionX: Float,
    val spotlightFractionY: Float,
    val spotlightWidthDp: Float,
    val spotlightHeightDp: Float,
    val spotlightCornerRadiusDp: Float,
    val cardAlignment: Alignment
)

private val tutorialSteps = listOf(
    // Step 1: Search & Date
    TutorialStep(
        title = "Search & Date Selector",
        description = "Live search students by name or roll number. Tap the date pill on the right to view past records or take attendance for any day.",
        icon = Icons.Default.DateRange,
        spotlightFractionX = 0.42f,
        spotlightFractionY = 0.081f,
        spotlightWidthDp = 300f,
        spotlightHeightDp = 59f,
        spotlightCornerRadiusDp = 29f,
        cardAlignment = Alignment.BottomCenter
    ),
    // Step 2: PDF Export Button
    TutorialStep(
        title = "Export PDF Reports",
        description = "Tap the PDF button anytime to export and share beautifully formatted attendance sheets, tables, and subject reports.",
        icon = Icons.Default.PictureAsPdf,
        spotlightFractionX = 0.895f,
        spotlightFractionY = 0.081f,
        spotlightWidthDp = 59f,
        spotlightHeightDp = 59f,
        spotlightCornerRadiusDp = 29f,
        cardAlignment = Alignment.BottomCenter
    ),
    // Step 3: Attendance Summary & Filters
    TutorialStep(
        title = "Summary & Filter Cards",
        description = "Live breakdown of Total, Present, Absent, and Left counts with attendance rate. Tap any card to instantly filter students by that status!",
        icon = Icons.Default.Assessment,
        spotlightFractionX = 0.50f,
        spotlightFractionY = 0.201f,
        spotlightWidthDp = 360f,
        spotlightHeightDp = 124f,
        spotlightCornerRadiusDp = 22f,
        cardAlignment = Alignment.BottomCenter
    ),
    // Step 4: Hold to Select & Glide
    TutorialStep(
        title = "Hold to Select & Glide",
        description = "• Long-press & glide across students to fluidly multi-select\n• Tap status buttons to mark Present, Absent, or Left Early\n• Swipe Right to toggle status\n• Swipe Left for quick actions\n• Tap card for complete student history",
        icon = Icons.Default.TouchApp,
        spotlightFractionX = 0.50f,
        spotlightFractionY = 0.395f,
        spotlightWidthDp = 360f,
        spotlightHeightDp = 156f,
        spotlightCornerRadiusDp = 22f,
        cardAlignment = Alignment.BottomCenter
    ),
    // Step 5: Roll Call
    TutorialStep(
        title = "Roll Call",
        description = "Tap the Roll Call button at the bottom right for rapid, distraction-free attendance with tactile gestures and animated progress!",
        icon = Icons.Default.PlayArrow,
        spotlightFractionX = 0.774f,
        spotlightFractionY = 0.819f,
        spotlightWidthDp = 134f,
        spotlightHeightDp = 62f,
        spotlightCornerRadiusDp = 22f,
        cardAlignment = Alignment.TopCenter
    ),
    // Step 6: Navigation Drawer & Tools
    TutorialStep(
        title = "Navigation Drawer & Tools",
        description = "Tap the menu icon on the top left or swipe from the left edge to open the drawer for reports, sections, settings, and backup tools.",
        icon = Icons.Default.Menu,
        spotlightFractionX = 0.110f,
        spotlightFractionY = 0.081f,
        spotlightWidthDp = 52f,
        spotlightHeightDp = 52f,
        spotlightCornerRadiusDp = 26f,
        cardAlignment = Alignment.BottomCenter
    )
)

/**
 * Interactive Game-Style Tutorial Overlay with pulsing spotlight targets.
 */
@Composable
fun OnboardingOverlay(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var stepIndex by remember { mutableIntStateOf(0) }
    val haptic = LocalHapticFeedback.current
    val currentStep = tutorialSteps[stepIndex]

    // Pulsing spotlight animation
    val infiniteTransition = rememberInfiniteTransition(label = "SpotlightPulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.20f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PulseScale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 0.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PulseAlpha"
    )

    val primaryColor = MaterialTheme.colorScheme.primary

    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {} // Intercept clicks
            )
    ) {
        // ── Spotlight Backdrop Canvas ─────────────────────────────────
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(alpha = 0.99f) // Required for BlendMode.Clear
        ) {
            val spotWidthPx = currentStep.spotlightWidthDp.dp.toPx()
            val spotHeightPx = currentStep.spotlightHeightDp.dp.toPx()
            val cornerRadiusPx = currentStep.spotlightCornerRadiusDp.dp.toPx()
            val topLeft = Offset(
                x = size.width * currentStep.spotlightFractionX - spotWidthPx / 2f,
                y = size.height * currentStep.spotlightFractionY - spotHeightPx / 2f
            )

            // Dark greyed-out overlay
            drawRect(color = Color.Black.copy(alpha = 0.65f))

            // Spotlight transparent cutout (keeps the highlighted component completely visible)
            drawRoundRect(
                color = Color.Transparent,
                topLeft = topLeft,
                size = Size(spotWidthPx, spotHeightPx),
                cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx),
                blendMode = BlendMode.Clear
            )

            // Animated pulsing glowing ring
            val pulseExpandPx = 4.dp.toPx() * (pulseScale - 1f) * 2.5f
            drawRoundRect(
                color = primaryColor.copy(alpha = pulseAlpha),
                topLeft = Offset(topLeft.x - pulseExpandPx, topLeft.y - pulseExpandPx),
                size = Size(spotWidthPx + pulseExpandPx * 2f, spotHeightPx + pulseExpandPx * 2f),
                cornerRadius = CornerRadius(cornerRadiusPx + pulseExpandPx, cornerRadiusPx + pulseExpandPx),
                style = Stroke(width = 3.dp.toPx())
            )

            // Crisp highlighted accent ring around the component
            drawRoundRect(
                color = primaryColor,
                topLeft = topLeft,
                size = Size(spotWidthPx, spotHeightPx),
                cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx),
                style = Stroke(width = 2.5.dp.toPx())
            )
        }

        // ── Floating Tutorial Step Card ───────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    top = if (currentStep.cardAlignment == Alignment.TopCenter) 76.dp else 24.dp,
                    bottom = if (currentStep.cardAlignment == Alignment.BottomCenter) 36.dp else 24.dp
                ),
            contentAlignment = currentStep.cardAlignment
        ) {
            AnimatedContent(
                targetState = currentStep,
                transitionSpec = {
                    slideInHorizontally { width -> (width * 0.35f).toInt() } + fadeIn() togetherWith
                            slideOutHorizontally { width -> (-width * 0.35f).toInt() } + fadeOut()
                },
                label = "TutorialStepCard"
            ) { step ->
                ElevatedCard(
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Header row with step badge & icon
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "Step ${stepIndex + 1} of ${tutorialSteps.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }

                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = step.icon,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Title
                        Text(
                            text = step.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Description
                        Text(
                            text = step.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = if (step.description.contains("•")) TextAlign.Start else TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // Progress Indicator Dots
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(bottom = 16.dp)
                        ) {
                            tutorialSteps.indices.forEach { idx ->
                                Box(
                                    modifier = Modifier
                                        .size(
                                            width = if (idx == stepIndex) 20.dp else 7.dp,
                                            height = 7.dp
                                        )
                                        .clip(RoundedCornerShape(3.5.dp))
                                        .background(
                                            if (idx == stepIndex) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.surfaceContainerHighest
                                        )
                                )
                            }
                        }

                        // Navigation Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onDismiss()
                                },
                                modifier = Modifier.expressiveBounce()
                            ) {
                                Text("Skip Tour")
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (stepIndex > 0) {
                                    OutlinedButton(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            stepIndex--
                                        },
                                        shape = CircleShape,
                                        modifier = Modifier.expressiveBounce()
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "Back",
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                Button(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        if (stepIndex < tutorialSteps.size - 1) {
                                            stepIndex++
                                        } else {
                                            onDismiss()
                                        }
                                    },
                                    shape = CircleShape,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary
                                    ),
                                    modifier = Modifier.expressiveBounce()
                                ) {
                                    Text(if (stepIndex == tutorialSteps.size - 1) "Got It!" else "Next")
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = if (stepIndex == tutorialSteps.size - 1) Icons.Default.Check else Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
