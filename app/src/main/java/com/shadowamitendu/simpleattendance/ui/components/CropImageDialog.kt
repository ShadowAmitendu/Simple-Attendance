package com.shadowamitendu.simpleattendance.ui.components

import android.graphics.Bitmap
import android.graphics.Matrix
import android.net.Uri
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.shadowamitendu.simpleattendance.ui.theme.expressiveBounce
import com.shadowamitendu.simpleattendance.util.ImageUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

@Composable
fun CropImageDialog(
    imageUri: Uri,
    onCropSuccess: (savedPath: String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    var sourceBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var isCropping by remember { mutableStateOf(false) }

    val scaleAnim = remember { Animatable(1f) }
    val panXAnim = remember { Animatable(0f) }
    val panYAnim = remember { Animatable(0f) }
    var userRotation by remember { mutableIntStateOf(0) }
    var showFaceBadge by remember { mutableStateOf(false) }

    // Clear bitmap reference when dialog leaves composition
    DisposableEffect(Unit) {
        onDispose {
            sourceBitmap = null
        }
    }

    // Load bitmap and detect face BEFORE showing the crop canvas
    LaunchedEffect(imageUri) {
        isLoading = true
        val loaded = withContext(Dispatchers.IO) {
            ImageUtils.loadBitmapFromUri(context, imageUri, maxDimension = 1024)
        }
        if (loaded != null && !loaded.isRecycled) {
            val displayMetrics = context.resources.displayMetrics
            val screenW = displayMetrics.widthPixels.toFloat()
            val screenH = displayMetrics.heightPixels.toFloat()
            val cropSizePx = minOf(screenW * 0.82f, screenH * 0.72f, 320 * displayMetrics.density)

            val faceFocus = withContext(Dispatchers.Default) {
                ImageUtils.detectFaceFocus(loaded, cropSizePx, userRotation = 0)
            }
            if (faceFocus != null) {
                scaleAnim.snapTo(faceFocus.userScale)
                panXAnim.snapTo(faceFocus.panOffsetX)
                panYAnim.snapTo(faceFocus.panOffsetY)
                showFaceBadge = true
            } else {
                scaleAnim.snapTo(1f)
                panXAnim.snapTo(0f)
                panYAnim.snapTo(0f)
            }

            sourceBitmap = loaded
            isLoading = false

            if (faceFocus != null) {
                delay(2200)
                showFaceBadge = false
            }
        } else {
            isLoading = false
            onDismiss()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0F0F11))
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            if (isLoading || sourceBitmap == null || sourceBitmap!!.isRecycled) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 3.dp
                        )
                        Text(
                            text = "Detecting face & preparing photo...",
                            color = Color.White.copy(alpha = 0.85f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            } else {
                val bitmap = sourceBitmap!!
                val imgBitmap = remember(bitmap) {
                    if (!bitmap.isRecycled) bitmap.asImageBitmap() else null
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    // ── 1. Top Bar ─────────────────────────────────────────
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = Color.White
                            )
                        }

                        Text(
                            text = "Crop Photo",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        TextButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                scope.launch {
                                    launch { scaleAnim.animateTo(1f, tween(300)) }
                                    launch { panXAnim.animateTo(0f, tween(300)) }
                                    launch { panYAnim.animateTo(0f, tween(300)) }
                                }
                                userRotation = 0
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Reset",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // ── 2. Interactive Crop Canvas ─────────────────────────
                    BoxWithConstraints(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        val viewWidth = constraints.maxWidth.toFloat()
                        val viewHeight = constraints.maxHeight.toFloat()

                        val cropSizePx = minOf(viewWidth * 0.82f, viewHeight * 0.72f, 320.dp.value * 2.75f)
                        val cropLeft = (viewWidth - cropSizePx) / 2f
                        val cropTop = (viewHeight - cropSizePx) / 2f
                        val cropRight = cropLeft + cropSizePx
                        val cropBottom = cropTop + cropSizePx

                        // Effective rotated dimensions
                        val isQuarterTurn = (userRotation % 180 != 0)
                        val effWidth = if (isQuarterTurn) bitmap.height.toFloat() else bitmap.width.toFloat()
                        val effHeight = if (isQuarterTurn) bitmap.width.toFloat() else bitmap.height.toFloat()

                        val baseScale = maxOf(cropSizePx / effWidth, cropSizePx / effHeight)
                        val currentScale = scaleAnim.value
                        val totalScale = baseScale * currentScale

                        val maxPanX = (effWidth * totalScale - cropSizePx) / 2f
                        val maxPanY = (effHeight * totalScale - cropSizePx) / 2f

                        val clampedOffsetX = panXAnim.value.coerceIn(-maxPanX, maxPanX)
                        val clampedOffsetY = panYAnim.value.coerceIn(-maxPanY, maxPanY)

                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(userRotation) {
                                    detectTransformGestures { _, pan, zoom, _ ->
                                        scope.launch {
                                            val newScale = (scaleAnim.value * zoom).coerceIn(1f, 4.5f)
                                            scaleAnim.snapTo(newScale)

                                            val newPanX = (panXAnim.value + pan.x).coerceIn(-maxPanX, maxPanX)
                                            val newPanY = (panYAnim.value + pan.y).coerceIn(-maxPanY, maxPanY)
                                            panXAnim.snapTo(newPanX)
                                            panYAnim.snapTo(newPanY)
                                        }
                                    }
                                }
                        ) {
                            val centerOffset = Offset(viewWidth / 2f + clampedOffsetX, viewHeight / 2f + clampedOffsetY)

                            // 1. Draw Transformed Image
                            if (imgBitmap != null && !bitmap.isRecycled) {
                                rotate(degrees = userRotation.toFloat(), pivot = centerOffset) {
                                    scale(scale = totalScale, pivot = centerOffset) {
                                        drawImage(
                                            image = imgBitmap,
                                            topLeft = Offset(
                                                centerOffset.x - bitmap.width / 2f,
                                                centerOffset.y - bitmap.height / 2f
                                            )
                                        )
                                    }
                                }
                            }

                            // 2. Darkened Scrim Outside Crop Window
                            val scrimColor = Color.Black.copy(alpha = 0.68f)
                            drawRect(scrimColor, topLeft = Offset(0f, 0f), size = Size(viewWidth, cropTop))
                            drawRect(scrimColor, topLeft = Offset(0f, cropBottom), size = Size(viewWidth, viewHeight - cropBottom))
                            drawRect(scrimColor, topLeft = Offset(0f, cropTop), size = Size(cropLeft, cropSizePx))
                            drawRect(scrimColor, topLeft = Offset(cropRight, cropTop), size = Size(viewWidth - cropRight, cropSizePx))

                            // 3. Circular Outline Guide
                            drawOval(
                                color = Color.White,
                                topLeft = Offset(cropLeft, cropTop),
                                size = Size(cropSizePx, cropSizePx),
                                style = Stroke(width = 2.dp.toPx())
                            )

                            // 4. Subtle Rule-of-Thirds Grid inside crop area
                            val third = cropSizePx / 3f
                            val gridColor = Color.White.copy(alpha = 0.35f)
                            val gridStrokeWidth = 1.dp.toPx()

                            // Vertical grid lines
                            drawLine(
                                color = gridColor,
                                start = Offset(cropLeft + third, cropTop),
                                end = Offset(cropLeft + third, cropBottom),
                                strokeWidth = gridStrokeWidth
                            )
                            drawLine(
                                color = gridColor,
                                start = Offset(cropLeft + third * 2f, cropTop),
                                end = Offset(cropLeft + third * 2f, cropBottom),
                                strokeWidth = gridStrokeWidth
                            )

                            // Horizontal grid lines
                            drawLine(
                                color = gridColor,
                                start = Offset(cropLeft, cropTop + third),
                                end = Offset(cropRight, cropTop + third),
                                strokeWidth = gridStrokeWidth
                            )
                            drawLine(
                                color = gridColor,
                                start = Offset(cropLeft, cropTop + third * 2f),
                                end = Offset(cropRight, cropTop + third * 2f),
                                strokeWidth = gridStrokeWidth
                            )
                        }

                        // Auto-Focus Toast Badge
                        if (showFaceBadge) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f),
                                tonalElevation = 4.dp,
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 16.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Face,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Face Auto-Focused",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }

                        // ── 3. Bottom Controls ─────────────────────────────
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .background(Color(0xFF141416).copy(alpha = 0.94f))
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            // Rotate & Face Auto-Focus Controls
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Face Auto-Focus Button
                                Surface(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        scope.launch(Dispatchers.Default) {
                                            try {
                                                val focus = ImageUtils.detectFaceFocus(bitmap, cropSizePx, userRotation)
                                                if (focus != null) {
                                                    showFaceBadge = true
                                                    launch {
                                                        scaleAnim.animateTo(
                                                            focus.userScale,
                                                            animationSpec = tween(500, easing = FastOutSlowInEasing)
                                                        )
                                                    }
                                                    launch {
                                                        panXAnim.animateTo(
                                                            focus.panOffsetX,
                                                            animationSpec = tween(500, easing = FastOutSlowInEasing)
                                                        )
                                                    }
                                                    launch {
                                                        panYAnim.animateTo(
                                                            focus.panOffsetY,
                                                            animationSpec = tween(500, easing = FastOutSlowInEasing)
                                                        )
                                                    }
                                                    delay(2200)
                                                    showFaceBadge = false
                                                }
                                            } catch (e: Throwable) {
                                                e.printStackTrace()
                                            }
                                        }
                                    },
                                    shape = CircleShape,
                                    color = Color(0xFF26262B),
                                    modifier = Modifier
                                        .size(46.dp)
                                        .expressiveBounce(pressedScale = 0.92f)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.CenterFocusStrong,
                                            contentDescription = "Auto Focus Face",
                                            tint = Color.White,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(20.dp))

                                // Rotate Button
                                Surface(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        userRotation = (userRotation + 90) % 360
                                        scope.launch {
                                            panXAnim.snapTo(0f)
                                            panYAnim.snapTo(0f)
                                        }
                                    },
                                    shape = CircleShape,
                                    color = Color(0xFF26262B),
                                    modifier = Modifier
                                        .size(46.dp)
                                        .expressiveBounce(pressedScale = 0.92f)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.RotateRight,
                                            contentDescription = "Rotate 90°",
                                            tint = Color.White,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Action Buttons
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = onDismiss,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .expressiveBounce(pressedScale = 0.94f)
                                ) {
                                    Text("Cancel", color = Color.White)
                                }

                                Button(
                                    onClick = {
                                        if (!isCropping && !bitmap.isRecycled) {
                                            isCropping = true
                                            scope.launch(Dispatchers.IO) {
                                                try {
                                                    // 1. Rotate source bitmap if user rotated
                                                    val rotatedSource = if (userRotation % 360 != 0) {
                                                        val mat = Matrix().apply { postRotate(userRotation.toFloat()) }
                                                        Bitmap.createBitmap(
                                                            bitmap,
                                                            0,
                                                            0,
                                                            bitmap.width,
                                                            bitmap.height,
                                                            mat,
                                                            true
                                                        )
                                                    } else {
                                                        bitmap
                                                    }

                                                    val rotW = rotatedSource.width.toFloat()
                                                    val rotH = rotatedSource.height.toFloat()

                                                    val bScale = maxOf(cropSizePx / rotW, cropSizePx / rotH)
                                                    val tScale = bScale * scaleAnim.value

                                                    val imgLeft = (rotW * tScale / 2f) - (cropSizePx / 2f) - clampedOffsetX
                                                    val imgTop = (rotH * tScale / 2f) - (cropSizePx / 2f) - clampedOffsetY

                                                    val cropX = (imgLeft / tScale).toInt().coerceIn(0, (rotatedSource.width - 1).coerceAtLeast(0))
                                                    val cropY = (imgTop / tScale).toInt().coerceIn(0, (rotatedSource.height - 1).coerceAtLeast(0))
                                                    val maxAllowedW = rotatedSource.width - cropX
                                                    val maxAllowedH = rotatedSource.height - cropY
                                                    val cropW = (cropSizePx / tScale).toInt().coerceIn(1, maxAllowedW.coerceAtLeast(1))
                                                    val cropH = (cropSizePx / tScale).toInt().coerceIn(1, maxAllowedH.coerceAtLeast(1))
                                                    val cropDimension = minOf(cropW, cropH).coerceAtLeast(1)

                                                    val cropped = Bitmap.createBitmap(
                                                        rotatedSource,
                                                        cropX,
                                                        cropY,
                                                        cropDimension,
                                                        cropDimension
                                                    )

                                                    val outputSize = 512
                                                    val scaled = Bitmap.createScaledBitmap(cropped, outputSize, outputSize, true)
                                                    if (scaled != cropped && !cropped.isRecycled) {
                                                        cropped.recycle()
                                                    }

                                                    val fileName = "profile_${UUID.randomUUID()}.jpg"
                                                    val file = File(context.filesDir, fileName)
                                                    FileOutputStream(file).use { out ->
                                                        scaled.compress(Bitmap.CompressFormat.JPEG, 88, out)
                                                        out.flush()
                                                    }

                                                    withContext(Dispatchers.Main) {
                                                        onCropSuccess(file.absolutePath)
                                                        onDismiss()
                                                    }
                                                } catch (e: Throwable) {
                                                    e.printStackTrace()
                                                    withContext(Dispatchers.Main) {
                                                        isCropping = false
                                                    }
                                                }
                                            }
                                        }
                                    },
                                    enabled = !isCropping,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .expressiveBounce(pressedScale = 0.94f)
                                ) {
                                    if (isCropping) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            strokeWidth = 2.5.dp
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Saving...", fontWeight = FontWeight.Bold)
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.Crop,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Apply", fontWeight = FontWeight.Bold)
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
