package com.shadowamitendu.simpleattendance.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp

/**
 * WhatsApp-style doodle wallpaper background rendered dynamically on Canvas.
 * Supports Light & Dark themes with subtle opacity.
 */
@Composable
fun DoodleBackground(
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.background,
    contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.08f),
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stepX = 85.dp.toPx()
            val stepY = 85.dp.toPx()
            val strokeWidth = 1.5.dp.toPx()

            var row = 0
            var y = 20.dp.toPx()
            while (y < size.height + stepY) {
                val offsetX = if (row % 2 == 1) stepX / 2 else 0f
                var col = 0
                var x = offsetX
                while (x < size.width + stepX) {
                    val doodleType = (row * 7 + col * 3 + (col % 5)) % 10
                    val rotation = ((row * 17 + col * 23) % 45) - 22.5f

                    rotate(degrees = rotation, pivot = Offset(x, y)) {
                        drawDoodle(
                            type = doodleType,
                            center = Offset(x, y),
                            color = contentColor,
                            strokeWidth = strokeWidth
                        )
                    }
                    x += stepX
                    col++
                }
                y += stepY
                row++
            }
        }
        content()
    }
}

private fun DrawScope.drawDoodle(
    type: Int,
    center: Offset,
    color: Color,
    strokeWidth: Float
) {
    val style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val r = 14.dp.toPx()

    when (type) {
        // 0: Graduation Cap / Hat
        0 -> {
            val path = Path().apply {
                moveTo(center.x, center.y - r * 0.6f)
                lineTo(center.x + r, center.y)
                lineTo(center.x, center.y + r * 0.6f)
                lineTo(center.x - r, center.y)
                close()
                moveTo(center.x - r * 0.6f, center.y + r * 0.25f)
                lineTo(center.x - r * 0.6f, center.y + r * 0.8f)
                lineTo(center.x + r * 0.6f, center.y + r * 0.8f)
                lineTo(center.x + r * 0.6f, center.y + r * 0.25f)
            }
            drawPath(path, color, style = style)
        }

        // 1: Open Book
        1 -> {
            val path = Path().apply {
                moveTo(center.x, center.y + r * 0.6f)
                lineTo(center.x, center.y - r * 0.5f)
                quadraticTo(
                    center.x - r * 0.5f,
                    center.y - r * 0.8f,
                    center.x - r,
                    center.y - r * 0.5f
                )
                lineTo(center.x - r, center.y + r * 0.6f)
                quadraticTo(center.x - r * 0.5f, center.y + r * 0.3f, center.x, center.y + r * 0.6f)

                moveTo(center.x, center.y - r * 0.5f)
                quadraticTo(
                    center.x + r * 0.5f,
                    center.y - r * 0.8f,
                    center.x + r,
                    center.y - r * 0.5f
                )
                lineTo(center.x + r, center.y + r * 0.6f)
                quadraticTo(center.x + r * 0.5f, center.y + r * 0.3f, center.x, center.y + r * 0.6f)
            }
            drawPath(path, color, style = style)
        }

        // 2: Pencil / Pen
        2 -> {
            val path = Path().apply {
                moveTo(center.x - r * 0.6f, center.y + r * 0.8f)
                lineTo(center.x - r * 0.8f, center.y + r * 0.6f)
                lineTo(center.x + r * 0.4f, center.y - r * 0.6f)
                lineTo(center.x + r * 0.6f, center.y - r * 0.4f)
                close()
                moveTo(center.x - r * 0.6f, center.y + r * 0.8f)
                lineTo(center.x - r * 0.9f, center.y + r * 0.9f)
                lineTo(center.x - r * 0.8f, center.y + r * 0.6f)
            }
            drawPath(path, color, style = style)
        }

        // 3: Clock / Watch
        3 -> {
            drawCircle(color, radius = r * 0.8f, center = center, style = style)
            val path = Path().apply {
                moveTo(center.x, center.y - r * 0.4f)
                lineTo(center.x, center.y)
                lineTo(center.x + r * 0.35f, center.y)
            }
            drawPath(path, color, style = style)
        }

        // 4: Lightbulb (Idea)
        4 -> {
            val path = Path().apply {
                arcTo(
                    rect = Rect(
                        center.x - r * 0.7f,
                        center.y - r * 0.9f,
                        center.x + r * 0.7f,
                        center.y + r * 0.3f
                    ),
                    startAngleDegrees = 30f,
                    sweepAngleDegrees = 300f,
                    forceMoveTo = false
                )
                lineTo(center.x + r * 0.35f, center.y + r * 0.5f)
                lineTo(center.x - r * 0.35f, center.y + r * 0.5f)
                close()
                moveTo(center.x - r * 0.25f, center.y + r * 0.7f)
                lineTo(center.x + r * 0.25f, center.y + r * 0.7f)
            }
            drawPath(path, color, style = style)
        }

        // 5: Star (Achievement)
        5 -> {
            val path = Path().apply {
                val outer = r * 0.85f
                val inner = r * 0.4f
                for (i in 0 until 5) {
                    val angleOuter = (i * 72 - 90) * (Math.PI / 180.0)
                    val angleInner = ((i * 72) + 36 - 90) * (Math.PI / 180.0)
                    val ox = center.x + (outer * Math.cos(angleOuter)).toFloat()
                    val oy = center.y + (outer * Math.sin(angleOuter)).toFloat()
                    val ix = center.x + (inner * Math.cos(angleInner)).toFloat()
                    val iy = center.y + (inner * Math.sin(angleInner)).toFloat()
                    if (i == 0) moveTo(ox, oy) else lineTo(ox, oy)
                    lineTo(ix, iy)
                }
                close()
            }
            drawPath(path, color, style = style)
        }

        // 6: Checkmark inside badge / shield
        6 -> {
            val path = Path().apply {
                moveTo(center.x - r * 0.8f, center.y - r * 0.5f)
                lineTo(center.x, center.y - r * 0.8f)
                lineTo(center.x + r * 0.8f, center.y - r * 0.5f)
                lineTo(center.x + r * 0.8f, center.y + r * 0.2f)
                quadraticTo(center.x, center.y + r * 0.9f, center.x, center.y + r * 0.9f)
                quadraticTo(
                    center.x - r * 0.8f,
                    center.y + r * 0.2f,
                    center.x - r * 0.8f,
                    center.y - r * 0.5f
                )
                close()

                moveTo(center.x - r * 0.4f, center.y)
                lineTo(center.x - r * 0.1f, center.y + r * 0.35f)
                lineTo(center.x + r * 0.45f, center.y - r * 0.25f)
            }
            drawPath(path, color, style = style)
        }

        // 7: School Bag / Backpack
        7 -> {
            val path = Path().apply {
                addRoundRect(
                    androidx.compose.ui.geometry.RoundRect(
                        rect = Rect(
                            center.x - r * 0.7f,
                            center.y - r * 0.5f,
                            center.x + r * 0.7f,
                            center.y + r * 0.8f
                        ),
                        radiusX = r * 0.25f,
                        radiusY = r * 0.25f
                    )
                )
                moveTo(center.x - r * 0.35f, center.y - r * 0.5f)
                quadraticTo(
                    center.x,
                    center.y - r * 0.9f,
                    center.x + r * 0.35f,
                    center.y - r * 0.5f
                )
            }
            drawPath(path, color, style = style)
        }

        // 8: Chat Bubble
        8 -> {
            val path = Path().apply {
                addRoundRect(
                    androidx.compose.ui.geometry.RoundRect(
                        rect = Rect(
                            center.x - r * 0.8f,
                            center.y - r * 0.6f,
                            center.x + r * 0.8f,
                            center.y + r * 0.4f
                        ),
                        radiusX = r * 0.3f,
                        radiusY = r * 0.3f
                    )
                )
                moveTo(center.x - r * 0.3f, center.y + r * 0.4f)
                lineTo(center.x - r * 0.5f, center.y + r * 0.8f)
                lineTo(center.x + r * 0.1f, center.y + r * 0.4f)
            }
            drawPath(path, color, style = style)
        }

        // 9: Mathematics / Pi Symbol or Sparkles
        else -> {
            val path = Path().apply {
                // Sparkle / Plus
                moveTo(center.x, center.y - r * 0.7f)
                lineTo(center.x, center.y + r * 0.7f)
                moveTo(center.x - r * 0.7f, center.y)
                lineTo(center.x + r * 0.7f, center.y)

                moveTo(center.x - r * 0.4f, center.y - r * 0.4f)
                lineTo(center.x + r * 0.4f, center.y + r * 0.4f)
                moveTo(center.x + r * 0.4f, center.y - r * 0.4f)
                lineTo(center.x - r * 0.4f, center.y + r * 0.4f)
            }
            drawPath(path, color, style = style)
        }
    }
}
