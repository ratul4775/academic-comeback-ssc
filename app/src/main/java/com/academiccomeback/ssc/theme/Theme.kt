package com.academiccomeback.ssc.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Nothing OS Inspired Design System:
 * Pure OLED Black, Stark White, Graphite Hairline Borders,
 * Monospace Dot-Matrix Typography, and Iconic Signal Red (#D71921).
 */
object AppColors {
    val Bg = Color(0xFF000000)            // Pure OLED Black
    val Surface = Color(0xFF0A0A0A)       // Subtle matte layer
    val Card = Color(0xFF121212)          // Dark widget card
    val CardAlt = Color(0xFF1A1A1A)       // Elevated pill / chip
    val Border = Color(0xFF2B2B2B)        // Hairline 1dp border
    val BorderBright = Color(0xFF444444)  // Active outline

    val Primary = Color(0xFFFFFFFF)       // Stark White primary action
    val PrimarySoft = Color(0x1FFFFFFF)   // Subtle white tint
    val Red = Color(0xFFD71921)           // Signature Nothing Signal Red
    val RedSoft = Color(0x28D71921)       // Soft red indicator tint
    val Green = Color(0xFF34D399)         // Minimal completion check
    val GreenSoft = Color(0x2234D399)
    val Ash = Color(0xFF9E9E9E)           // Secondary metadata
    val Dim = Color(0xFF5A5A5A)           // Inactive dots / captions

    val Text = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFCFCFCF)
    val TextMuted = Color(0xFF8C8C8C)
    val DarkOnWhite = Color(0xFF000000)
}

private val NothingTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        letterSpacing = (-0.5).sp,
        color = AppColors.Text
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        letterSpacing = 0.5.sp,
        color = AppColors.Text
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        color = AppColors.Text
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 13.5.sp,
        lineHeight = 19.sp,
        color = AppColors.TextSecondary
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        letterSpacing = 1.sp,
        color = AppColors.TextMuted
    )
)

private val NothingDarkScheme = darkColorScheme(
    primary = AppColors.Primary,
    onPrimary = AppColors.DarkOnWhite,
    secondary = AppColors.Red,
    onSecondary = AppColors.Text,
    tertiary = AppColors.Ash,
    background = AppColors.Bg,
    surface = AppColors.Surface,
    surfaceVariant = AppColors.Card,
    onBackground = AppColors.Text,
    onSurface = AppColors.Text,
    onSurfaceVariant = AppColors.TextSecondary,
    outline = AppColors.Border,
    error = AppColors.Red
)

fun toBanglaDigits(value: Any): String {
    val map = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    return value.toString().map { ch ->
        if (ch in '0'..'9') map[ch - '0'] else ch
    }.joinToString("")
}

@Composable
fun AcademicComebackTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NothingDarkScheme,
        typography = NothingTypography,
        content = content
    )
}
