package com.shadowamitendu.simpleattendance.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView

private val DarkColorScheme = darkColorScheme(
    primary = GreenPrimaryDark,
    secondary = GreenSecondaryDark,
    tertiary = GreenTertiaryDark
)

private val LightColorScheme = lightColorScheme(
    primary = GreenPrimary,
    secondary = GreenSecondary,
    tertiary = GreenTertiary
)

@Composable
fun SimpleAttendanceTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val attendanceColors = if (darkTheme) {
        AttendanceColors(
            present = PresentGreenDark,
            onPresent = OnPresentGreenDark,
            absent = AbsentRedDark,
            onAbsent = OnAbsentRedDark,
            left = LeftGrayDark,
            onLeft = OnLeftGrayDark
        )
    } else {
        AttendanceColors(
            present = PresentGreen,
            onPresent = OnPresentGreen,
            absent = AbsentRed,
            onAbsent = OnAbsentRed,
            left = LeftGray,
            onLeft = OnLeftGray
        )
    }

    CompositionLocalProvider(LocalAttendanceColors provides attendanceColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
