package com.shadowamitendu.simpleattendance.ui.theme

import android.os.Build
import android.util.Log
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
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

enum class ThemeMode(val id: String, val displayName: String) {
    SYSTEM("system", "Auto"),
    LIGHT("light", "Light"),
    DARK("dark", "Dark");

    companion object {
        fun fromId(id: String?): ThemeMode {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: SYSTEM
        }
    }
}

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

fun getPresetColorScheme(preset: AppThemePreset, darkTheme: Boolean = true): ColorScheme {
    return when (preset) {
        AppThemePreset.EMERALD -> if (darkTheme) DarkColorScheme else LightColorScheme
        AppThemePreset.SAPPHIRE -> if (darkTheme) {
            darkColorScheme(
                primary = Color(0xFFA8C7FA),
                onPrimary = Color(0xFF003062),
                primaryContainer = Color(0xFF0842A0),
                onPrimaryContainer = Color(0xFFD6E3FF),
                secondary = Color(0xFFBEC6DC),
                onSecondary = Color(0xFF283141),
                secondaryContainer = Color(0xFF3E4759),
                onSecondaryContainer = Color(0xFFDAE2F9),
                tertiary = Color(0xFFDABDE2),
                onTertiary = Color(0xFF3D2846),
                tertiaryContainer = Color(0xFF553E5E),
                onTertiaryContainer = Color(0xFFF7D8FF),
                background = Color(0xFF111318),
                onBackground = Color(0xFFE2E2E9),
                surface = Color(0xFF111318),
                onSurface = Color(0xFFE2E2E9),
                surfaceVariant = Color(0xFF44474E),
                onSurfaceVariant = Color(0xFFC4C6D0),
                surfaceContainerLow = Color(0xFF191C20),
                surfaceContainer = Color(0xFF1D2024),
                surfaceContainerHigh = Color(0xFF282A2F)
            )
        } else {
            lightColorScheme(
                primary = Color(0xFF0B57D0),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFD3E3FD),
                onPrimaryContainer = Color(0xFF041E49),
                secondary = Color(0xFF565E71),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFDAE2F9),
                onSecondaryContainer = Color(0xFF131C2B),
                tertiary = Color(0xFF705574),
                onTertiary = Color(0xFFFFFFFF),
                background = Color(0xFFF9F9FF),
                surface = Color(0xFFF9F9FF)
            )
        }
        AppThemePreset.AMETHYST -> if (darkTheme) {
            darkColorScheme(
                primary = Color(0xFFD0BCFF),
                onPrimary = Color(0xFF381E72),
                primaryContainer = Color(0xFF4F378B),
                onPrimaryContainer = Color(0xFFEADDFF),
                secondary = Color(0xFFCCC2DC),
                onSecondary = Color(0xFF332D41),
                secondaryContainer = Color(0xFF4A4458),
                onSecondaryContainer = Color(0xFFE8DEF8),
                tertiary = Color(0xFFEFB8C8),
                onTertiary = Color(0xFF492532),
                tertiaryContainer = Color(0xFF633B48),
                onTertiaryContainer = Color(0xFFFFD8E4),
                background = Color(0xFF141218),
                onBackground = Color(0xFFE6E0E9),
                surface = Color(0xFF141218),
                onSurface = Color(0xFFE6E0E9),
                surfaceVariant = Color(0xFF49454F),
                onSurfaceVariant = Color(0xFFCAC4D0),
                surfaceContainerLow = Color(0xFF1D1B20),
                surfaceContainer = Color(0xFF211F24),
                surfaceContainerHigh = Color(0xFF2B292F)
            )
        } else {
            lightColorScheme(
                primary = Color(0xFF6750A4),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFEADDFF),
                onPrimaryContainer = Color(0xFF21005D),
                secondary = Color(0xFF625B71),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFE8DEF8),
                onSecondaryContainer = Color(0xFF1D192B),
                background = Color(0xFFFEF7FF),
                surface = Color(0xFFFEF7FF)
            )
        }
        AppThemePreset.CORAL -> if (darkTheme) {
            darkColorScheme(
                primary = Color(0xFFFFB4AB),
                onPrimary = Color(0xFF690005),
                primaryContainer = Color(0xFF93000A),
                onPrimaryContainer = Color(0xFFFFDAD6),
                secondary = Color(0xFFE7BDB8),
                onSecondary = Color(0xFF442926),
                secondaryContainer = Color(0xFF5D3F3C),
                onSecondaryContainer = Color(0xFFFFDAD6),
                tertiary = Color(0xFFE5C18D),
                onTertiary = Color(0xFF422C05),
                tertiaryContainer = Color(0xFF5B4219),
                onTertiaryContainer = Color(0xFFFFDDAF),
                background = Color(0xFF1A1110),
                onBackground = Color(0xFFF1DFDD),
                surface = Color(0xFF1A1110),
                onSurface = Color(0xFFF1DFDD),
                surfaceVariant = Color(0xFF534341),
                onSurfaceVariant = Color(0xFFD8C2BF),
                surfaceContainerLow = Color(0xFF231918),
                surfaceContainer = Color(0xFF271D1C),
                surfaceContainerHigh = Color(0xFF322826)
            )
        } else {
            lightColorScheme(
                primary = Color(0xFFBA1A1A),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFFFDAD6),
                onPrimaryContainer = Color(0xFF410002),
                secondary = Color(0xFF775653),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFFFDAD6),
                onSecondaryContainer = Color(0xFF2C1513),
                background = Color(0xFFFFF8F7),
                surface = Color(0xFFFFF8F7)
            )
        }
        AppThemePreset.AMBER -> if (darkTheme) {
            darkColorScheme(
                primary = Color(0xFFF5BD6C),
                onPrimary = Color(0xFF432C00),
                primaryContainer = Color(0xFF604100),
                onPrimaryContainer = Color(0xFFFFDDB3),
                secondary = Color(0xFFD7C3A0),
                onSecondary = Color(0xFF3B2F15),
                secondaryContainer = Color(0xFF534529),
                onSecondaryContainer = Color(0xFFF4DFBB),
                tertiary = Color(0xFFB4CEA6),
                onTertiary = Color(0xFF203619),
                tertiaryContainer = Color(0xFF364D2D),
                onTertiaryContainer = Color(0xFFD0EAC0),
                background = Color(0xFF16130B),
                onBackground = Color(0xFFEAE1D4),
                surface = Color(0xFF16130B),
                onSurface = Color(0xFFEAE1D4),
                surfaceVariant = Color(0xFF4F4539),
                onSurfaceVariant = Color(0xFFD3C4B4),
                surfaceContainerLow = Color(0xFF1E1B13),
                surfaceContainer = Color(0xFF231F17),
                surfaceContainerHigh = Color(0xFF2E2921)
            )
        } else {
            lightColorScheme(
                primary = Color(0xFF7E5700),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFFFDDB3),
                onPrimaryContainer = Color(0xFF281800),
                secondary = Color(0xFF6C5C3F),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFF5E0BC),
                onSecondaryContainer = Color(0xFF241A04),
                background = Color(0xFFFFF8F2),
                surface = Color(0xFFFFF8F2)
            )
        }
        AppThemePreset.TEAL -> if (darkTheme) {
            darkColorScheme(
                primary = Color(0xFF80D8DA),
                onPrimary = Color(0xFF003738),
                primaryContainer = Color(0xFF004F52),
                onPrimaryContainer = Color(0xFF9CF4F6),
                secondary = Color(0xFFB1CBCB),
                onSecondary = Color(0xFF1C3435),
                secondaryContainer = Color(0xFF334B4B),
                onSecondaryContainer = Color(0xFFCCE7E7),
                tertiary = Color(0xFFBAC6EA),
                onTertiary = Color(0xFF24304D),
                tertiaryContainer = Color(0xFF3B4664),
                onTertiaryContainer = Color(0xFFD9E2FF),
                background = Color(0xFF0E1515),
                onBackground = Color(0xFFDEE4E3),
                surface = Color(0xFF0E1515),
                onSurface = Color(0xFFDEE4E3),
                surfaceVariant = Color(0xFF3F4948),
                onSurfaceVariant = Color(0xFFBEC8C7),
                surfaceContainerLow = Color(0xFF161D1D),
                surfaceContainer = Color(0xFF1A2121),
                surfaceContainerHigh = Color(0xFF242C2C)
            )
        } else {
            lightColorScheme(
                primary = Color(0xFF00696C),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFF9CF4F6),
                onPrimaryContainer = Color(0xFF002021),
                secondary = Color(0xFF4A6363),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFCCE7E7),
                onSecondaryContainer = Color(0xFF051F20),
                background = Color(0xFFF4FAFA),
                surface = Color(0xFFF4FAFA)
            )
        }
        AppThemePreset.ROSE -> if (darkTheme) {
            darkColorScheme(
                primary = Color(0xFFFFB1C8),
                onPrimary = Color(0xFF5E1133),
                primaryContainer = Color(0xFF7B2949),
                onPrimaryContainer = Color(0xFFFFD9E2),
                secondary = Color(0xFFE2BDC6),
                onSecondary = Color(0xFF422931),
                secondaryContainer = Color(0xFF5A3F47),
                onSecondaryContainer = Color(0xFFFFD9E2),
                tertiary = Color(0xFFF2B8B5),
                onTertiary = Color(0xFF4C2524),
                tertiaryContainer = Color(0xFF653B39),
                onTertiaryContainer = Color(0xFFFFDAD6),
                background = Color(0xFF191114),
                onBackground = Color(0xFFEFE0E2),
                surface = Color(0xFF191114),
                onSurface = Color(0xFFEFE0E2),
                surfaceVariant = Color(0xFF514347),
                onSurfaceVariant = Color(0xFFD5C2C6),
                surfaceContainerLow = Color(0xFF22191C),
                surfaceContainer = Color(0xFF271D20),
                surfaceContainerHigh = Color(0xFF32282B)
            )
        } else {
            lightColorScheme(
                primary = Color(0xFF984061),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFFFD9E2),
                onPrimaryContainer = Color(0xFF3E001D),
                secondary = Color(0xFF74565F),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFFFD9E2),
                onSecondaryContainer = Color(0xFF2B151C),
                background = Color(0xFFFFF8F8),
                surface = Color(0xFFFFF8F8)
            )
        }
    }
}

@Composable
fun SimpleAttendanceTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    themePreset: AppThemePreset = AppThemePreset.EMERALD,
    amoledMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current

    val isSdkEligible = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val isDynamicAvailable = dynamicColor && isSdkEligible

    val baseColorScheme = remember(
        darkTheme,
        dynamicColor,
        themePreset,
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
                            "Failed to load dynamic colors. Falling back to preset theme.",
                            e
                        )
                    }

                    getPresetColorScheme(themePreset, darkTheme)
                }
            }

            else -> {
                getPresetColorScheme(themePreset, darkTheme)
            }
        }
    }

    val colorScheme = remember(baseColorScheme, darkTheme, amoledMode) {
        if (darkTheme && amoledMode) {
            baseColorScheme.copy(
                background = Color.Black,
                surface = Color.Black,
                surfaceContainerLowest = Color.Black,
                surfaceContainerLow = Color(0xFF0D0D0D),
                surfaceContainer = Color(0xFF141414),
                surfaceContainerHigh = Color(0xFF1C1C1C),
                surfaceContainerHighest = Color(0xFF262626)
            )
        } else {
            baseColorScheme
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
                presentContainer = PresentContainerDark,
                onPresentContainer = OnPresentContainerDark,
                absent = AbsentRedDark,
                onAbsent = Color(0xFF4C0519),
                absentContainer = AbsentContainerDark,
                onAbsentContainer = OnAbsentContainerDark,
                left = LeftAmberDark,
                onLeft = Color(0xFF451A03),
                leftContainer = LeftContainerDark,
                onLeftContainer = OnLeftContainerDark
            )
        } else {
            AttendanceColors(
                present = PresentGreen,
                onPresent = Color(0xFFFFFFFF),
                presentContainer = PresentContainerLight,
                onPresentContainer = OnPresentContainerLight,
                absent = AbsentRed,
                onAbsent = Color(0xFFFFFFFF),
                absentContainer = AbsentContainerLight,
                onAbsentContainer = OnAbsentContainerLight,
                left = LeftAmber,
                onLeft = Color(0xFFFFFFFF),
                leftContainer = LeftContainerLight,
                onLeftContainer = OnLeftContainerLight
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