package com.shadowamitendu.simpleattendance.ui.theme

import androidx.compose.ui.graphics.Color

// ─── Material You Theme Preset Enum ──────────────────────────────────

enum class AppThemePreset(
    val id: String,
    val displayName: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val containerColor: Color
) {
    EMERALD(
        id = "emerald",
        displayName = "Emerald",
        primaryColor = Color(0xFF78DC77),
        secondaryColor = Color(0xFFB9CCB4),
        containerColor = Color(0xFF005313)
    ),
    SAPPHIRE(
        id = "sapphire",
        displayName = "Sapphire",
        primaryColor = Color(0xFFA8C7FA),
        secondaryColor = Color(0xFFBEC6DC),
        containerColor = Color(0xFF0842A0)
    ),
    AMETHYST(
        id = "amethyst",
        displayName = "Amethyst",
        primaryColor = Color(0xFFD0BCFF),
        secondaryColor = Color(0xFFCCC2DC),
        containerColor = Color(0xFF4F378B)
    ),
    CORAL(
        id = "coral",
        displayName = "Coral",
        primaryColor = Color(0xFFFFB4AB),
        secondaryColor = Color(0xFFE7BDB8),
        containerColor = Color(0xFF690005)
    ),
    AMBER(
        id = "amber",
        displayName = "Amber",
        primaryColor = Color(0xFFF5BD6C),
        secondaryColor = Color(0xFFD7C3A0),
        containerColor = Color(0xFF5C3E00)
    ),
    TEAL(
        id = "teal",
        displayName = "Teal",
        primaryColor = Color(0xFF80D8DA),
        secondaryColor = Color(0xFFB1CBCB),
        containerColor = Color(0xFF004F53)
    ),
    ROSE(
        id = "rose",
        displayName = "Rose",
        primaryColor = Color(0xFFFFB1C8),
        secondaryColor = Color(0xFFE2BDC6),
        containerColor = Color(0xFF650033)
    );

    companion object {
        fun fromId(id: String?): AppThemePreset {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: EMERALD
        }
    }
}

// ─── Default Green Theme Palette ──────────────────────────────────────

// Light Scheme (Material 3 Green)
val PrimaryLight = Color(0xFF006E1C)
val OnPrimaryLight = Color(0xFFFFFFFF)
val PrimaryContainerLight = Color(0xFF94F990)
val OnPrimaryContainerLight = Color(0xFF002204)

val SecondaryLight = Color(0xFF52634F)
val OnSecondaryLight = Color(0xFFFFFFFF)
val SecondaryContainerLight = Color(0xFFD5E8CF)
val OnSecondaryContainerLight = Color(0xFF111F10)

val TertiaryLight = Color(0xFF386567)
val OnTertiaryLight = Color(0xFFFFFFFF)
val TertiaryContainerLight = Color(0xFFBCEBEF)
val OnTertiaryContainerLight = Color(0xFF002022)

val ErrorLight = Color(0xFFBA1A1A)
val OnErrorLight = Color(0xFFFFFFFF)
val ErrorContainerLight = Color(0xFFFFDAD6)
val OnErrorContainerLight = Color(0xFF93000A)

val BackgroundLight = Color(0xFFF7FBF1)
val OnBackgroundLight = Color(0xFF191D17)
val SurfaceLight = Color(0xFFF7FBF1)
val OnSurfaceLight = Color(0xFF191D17)
val SurfaceVariantLight = Color(0xFFDEE5D9)
val OnSurfaceVariantLight = Color(0xFF424940)
val OutlineLight = Color(0xFF72796F)
val OutlineVariantLight = Color(0xFFC2C9BD)

val SurfaceContainerLowestLight = Color(0xFFFFFFFF)
val SurfaceContainerLowLight = Color(0xFFF1F5EB)
val SurfaceContainerLight = Color(0xFFEBEFE5)
val SurfaceContainerHighLight = Color(0xFFE5EAE0)
val SurfaceContainerHighestLight = Color(0xFFDFE4DA)

// Dark Scheme (Material 3 Green)
val PrimaryDark = Color(0xFF78DC77)
val OnPrimaryDark = Color(0xFF003A0B)
val PrimaryContainerDark = Color(0xFF005313)
val OnPrimaryContainerDark = Color(0xFF94F990)

val SecondaryDark = Color(0xFFB9CCB4)
val OnSecondaryDark = Color(0xFF253424)
val SecondaryContainerDark = Color(0xFF3B4B39)
val OnSecondaryContainerDark = Color(0xFFD5E8CF)

val TertiaryDark = Color(0xFFA0CFD2)
val OnTertiaryDark = Color(0xFF003639)
val TertiaryContainerDark = Color(0xFF1F4D50)
val OnTertiaryContainerDark = Color(0xFFBCEBEF)

val ErrorDark = Color(0xFFFFB4AB)
val OnErrorDark = Color(0xFF690005)
val ErrorContainerDark = Color(0xFF93000A)
val OnErrorContainerDark = Color(0xFFFFDAD6)

val BackgroundDark = Color(0xFF10140F)
val OnBackgroundDark = Color(0xFFE1E4DA)
val SurfaceDark = Color(0xFF10140F)
val OnSurfaceDark = Color(0xFFE1E4DA)
val SurfaceVariantDark = Color(0xFF424940)
val OnSurfaceVariantDark = Color(0xFFC2C9BD)
val OutlineDark = Color(0xFF8C9388)
val OutlineVariantDark = Color(0xFF424940)

val SurfaceContainerLowestDark = Color(0xFF0B0F0A)
val SurfaceContainerLowDark = Color(0xFF191D17)
val SurfaceContainerDark = Color(0xFF1D211B)
val SurfaceContainerHighDark = Color(0xFF272C25)
val SurfaceContainerHighestDark = Color(0xFF323630)

// ─── Attendance Semantic Status Colors ────────────────────────────────
val PresentGreen = Color(0xFF16A34A)
val PresentContainerLight = Color(0xFFDCFCE7)
val OnPresentContainerLight = Color(0xFF15803D)
val PresentGreenDark = Color(0xFF4ADE80)
val PresentContainerDark = Color(0xFF052E16)
val OnPresentContainerDark = Color(0xFF86EFAC)

val AbsentRed = Color(0xFFBA1A1A)
val AbsentContainerLight = Color(0xFFFFDAD6)
val OnAbsentContainerLight = Color(0xFF93000A)
val AbsentRedDark = Color(0xFFFFB4AB)
val AbsentContainerDark = Color(0xFF93000A)
val OnAbsentContainerDark = Color(0xFFFFDAD6)

val LeftAmber = Color(0xFFD97706)
val LeftContainerLight = Color(0xFFFEF3C7)
val OnLeftContainerLight = Color(0xFFB45309)
val LeftAmberDark = Color(0xFFFBBF24)
val LeftContainerDark = Color(0xFF451A03)
val OnLeftContainerDark = Color(0xFFFDE68A)
