package com.shadowamitendu.simpleattendance.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class AttendanceColors(
    val present: Color,
    val onPresent: Color,
    val presentContainer: Color = Color.Unspecified,
    val onPresentContainer: Color = Color.Unspecified,
    val absent: Color,
    val onAbsent: Color,
    val absentContainer: Color = Color.Unspecified,
    val onAbsentContainer: Color = Color.Unspecified,
    val left: Color,
    val onLeft: Color,
    val leftContainer: Color = Color.Unspecified,
    val onLeftContainer: Color = Color.Unspecified
)

val LocalAttendanceColors = staticCompositionLocalOf {
    AttendanceColors(
        present = Color.Unspecified,
        onPresent = Color.Unspecified,
        presentContainer = Color.Unspecified,
        onPresentContainer = Color.Unspecified,
        absent = Color.Unspecified,
        onAbsent = Color.Unspecified,
        absentContainer = Color.Unspecified,
        onAbsentContainer = Color.Unspecified,
        left = Color.Unspecified,
        onLeft = Color.Unspecified,
        leftContainer = Color.Unspecified,
        onLeftContainer = Color.Unspecified
    )
}
