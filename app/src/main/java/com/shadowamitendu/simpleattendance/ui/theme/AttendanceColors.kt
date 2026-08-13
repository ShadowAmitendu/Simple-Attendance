package com.shadowamitendu.simpleattendance.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class AttendanceColors(
    val present: Color,
    val onPresent: Color,
    val absent: Color,
    val onAbsent: Color,
    val left: Color,
    val onLeft: Color
)

val LocalAttendanceColors = staticCompositionLocalOf {
    AttendanceColors(
        present = Color.Unspecified,
        onPresent = Color.Unspecified,
        absent = Color.Unspecified,
        onAbsent = Color.Unspecified,
        left = Color.Unspecified,
        onLeft = Color.Unspecified
    )
}
