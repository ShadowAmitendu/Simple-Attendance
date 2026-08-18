package com.shadowamitendu.simpleattendance.ui.theme

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer

object ExpressiveMotion {
    // Standard durations specified for Expressive Motion Scheme
    const val ENTER_DURATION_MS = 500
    const val EXIT_DURATION_MS = 200

    val EnterEasing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f) // Material 3 Emphasized Decelerate
    val ExitEasing = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)  // Material 3 Emphasized Accelerate

    fun <T> enterTween(): TweenSpec<T> = tween(
        durationMillis = ENTER_DURATION_MS,
        easing = EnterEasing
    )

    fun <T> exitTween(): TweenSpec<T> = tween(
        durationMillis = EXIT_DURATION_MS,
        easing = ExitEasing
    )

    /**
     * Material 3 Recommended screen forward enter transition (Slide in from Right)
     */
    fun screenEnterTransition(): EnterTransition =
        slideInHorizontally(
            initialOffsetX = { it },
            animationSpec = tween(350, easing = EnterEasing)
        ) + fadeIn(animationSpec = tween(250, easing = FastOutSlowInEasing))

    /**
     * Material 3 Recommended screen forward exit transition (Slide out to Left)
     */
    fun screenExitTransition(): ExitTransition =
        slideOutHorizontally(
            targetOffsetX = { -it / 3 },
            animationSpec = tween(250, easing = ExitEasing)
        ) + fadeOut(animationSpec = tween(200, easing = FastOutLinearInEasing))

    /**
     * Material 3 Recommended screen pop-enter transition (Slide in from Left)
     */
    fun screenPopEnterTransition(): EnterTransition =
        slideInHorizontally(
            initialOffsetX = { -it / 3 },
            animationSpec = tween(350, easing = EnterEasing)
        ) + fadeIn(animationSpec = tween(250, easing = FastOutSlowInEasing))

    /**
     * Material 3 Recommended screen pop-exit transition (Slide out to Right)
     */
    fun screenPopExitTransition(): ExitTransition =
        slideOutHorizontally(
            targetOffsetX = { it },
            animationSpec = tween(250, easing = ExitEasing)
        ) + fadeOut(animationSpec = tween(200, easing = FastOutLinearInEasing))

    /**
     * Modal/Full screen pop-up enter transition (pop up from center with scale & fade)
     */
    fun modalEnterTransition(): EnterTransition =
        scaleIn(
            initialScale = 0.88f,
            animationSpec = tween(300, easing = EnterEasing)
        ) + fadeIn(animationSpec = tween(250, easing = FastOutSlowInEasing))

    /**
     * Modal/Full screen pop-up exit transition (pop down into center with scale & fade)
     */
    fun modalExitTransition(): ExitTransition =
        scaleOut(
            targetScale = 0.88f,
            animationSpec = tween(220, easing = ExitEasing)
        ) + fadeOut(animationSpec = tween(180, easing = FastOutLinearInEasing))

    /**
     * Material 3 Expressive standard spring (medium bouncy)
     */
    fun <T> standardSpring(): AnimationSpec<T> = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMedium
    )

    /**
     * Material 3 Expressive fast & lively spring for button clicks / taps
     */
    fun <T> fastBouncySpring(): AnimationSpec<T> = spring(
        dampingRatio = 0.70f,
        stiffness = 420f
    )
}

/**
 * Adds an expressive Material 3 spring scale-down and bouncy pop-up effect on press.
 */
fun Modifier.expressiveBounce(
    pressedScale: Float = 0.93f,
    interactionSource: MutableInteractionSource? = null
): Modifier = composed {
    val actualSource = interactionSource ?: remember { MutableInteractionSource() }
    val isPressed by actualSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = 0.68f,
            stiffness = 450f
        ),
        label = "ExpressiveBounceScale"
    )

    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}
