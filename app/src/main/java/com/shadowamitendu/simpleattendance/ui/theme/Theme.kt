package com.shadowamitendu.simpleattendance.ui.theme

import android.os.Build
import android.util.Log
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.shadowamitendu.simpleattendance.BuildConfig

private const val THEME_TAG = "SimpleAttendanceTheme"

private val LightColorScheme = lightColorScheme(
    primary = PrimaryLight,
    onPrimary = OnPrimaryLight,
    primaryContainer = PrimaryContainerLight,
    onPrimaryContainer = OnPrimaryContainerLight,

    secondary = SecondaryLight,
    onSecondary = OnSecondaryLight,
    secondaryContainer = SecondaryContainerLight,
    onSecondaryContainer = OnSecondaryContainerLight,

    tertiary = TertiaryLight,
    onTertiary = OnTertiaryLight,
    tertiaryContainer = TertiaryContainerLight,
    onTertiaryContainer = OnTertiaryContainerLight,

    error = ErrorLight,
    onError = OnErrorLight,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,

    background = BackgroundLight,
    onBackground = OnBackgroundLight,

    surface = SurfaceLight,
    onSurface = OnSurfaceLight,

    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,

    outline = OutlineLight,
    outlineVariant = OutlineVariantLight,

    surfaceContainerLowest = SurfaceContainerLowestLight,
    surfaceContainerLow = SurfaceContainerLowLight,
    surfaceContainer = SurfaceContainerLight,
    surfaceContainerHigh = SurfaceContainerHighLight,
    surfaceContainerHighest = SurfaceContainerHighestLight
)

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryDark,
    onPrimary = OnPrimaryDark,
    primaryContainer = PrimaryContainerDark,
    onPrimaryContainer = OnPrimaryContainerDark,

    secondary = SecondaryDark,
    onSecondary = OnSecondaryDark,
    secondaryContainer = SecondaryContainerDark,
    onSecondaryContainer = OnSecondaryContainerDark,

    tertiary = TertiaryDark,
    onTertiary = OnTertiaryDark,
    tertiaryContainer = TertiaryContainerDark,
    onTertiaryContainer = OnTertiaryContainerDark,

    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,

    background = BackgroundDark,
    onBackground = OnBackgroundDark,

    surface = SurfaceDark,
    onSurface = OnSurfaceDark,

    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,

    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,

    surfaceContainerLowest = SurfaceContainerLowestDark,
    surfaceContainerLow = SurfaceContainerLowDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceContainerHighDark,
    surfaceContainerHighest = SurfaceContainerHighestDark
)

@Composable
fun SimpleAttendanceTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current

    val isSdkEligible = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val isDynamicAvailable = dynamicColor && isSdkEligible

    val colorScheme = remember(
        darkTheme,
        dynamicColor,
        context
    ) {
        when {
            isDynamicAvailable -> {
                try {
                    val scheme = if (darkTheme) {
                        dynamicDarkColorScheme(context)
                    } else {
                        dynamicLightColorScheme(context)
                    }

                    if (BuildConfig.DEBUG) {
                        Log.d(
                            THEME_TAG,
                            "Dynamic color scheme applied. primary=${scheme.primary}"
                        )
                    }

                    scheme
                } catch (e: Exception) {
                    if (BuildConfig.DEBUG) {
                        Log.e(
                            THEME_TAG,
                            "Failed to load dynamic colors. Falling back to static theme.",
                            e
                        )
                    }

                    if (darkTheme) DarkColorScheme else LightColorScheme
                }
            }

            else -> {
                if (BuildConfig.DEBUG) {
                    when {
                        !dynamicColor ->
                            Log.d(
                                THEME_TAG,
                                "Dynamic colors disabled by caller."
                            )

                        else -> Log.d(
                            THEME_TAG,
                            "Dynamic colors unavailable. Android 12+ required."
                        )
                    }
                }

                if (darkTheme) DarkColorScheme else LightColorScheme
            }
        }
    }

    val attendanceColors = remember(
        colorScheme,
        darkTheme,
        isDynamicAvailable
    ) {
        if (darkTheme) {
            AttendanceColors(
                present = PresentGreenDark,
                onPresent = Color(0xFF003314),
                absent = AbsentRedDark,
                onAbsent = Color(0xFF4C0519),
                left = LeftAmberDark,
                onLeft = Color(0xFF451A03)
            )
        } else {
            AttendanceColors(
                present = PresentGreen,
                onPresent = Color(0xFFFFFFFF),
                absent = AbsentRed,
                onAbsent = Color(0xFFFFFFFF),
                left = LeftAmber,
                onLeft = Color(0xFFFFFFFF)
            )
        }
    }

    CompositionLocalProvider(
        LocalAttendanceColors provides attendanceColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            content = content
        )
    }
}