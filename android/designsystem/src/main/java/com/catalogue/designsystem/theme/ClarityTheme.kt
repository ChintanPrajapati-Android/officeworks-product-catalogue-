package com.catalogue.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.catalogue.designsystem.tokens.ClarityColors

private val ClarityLightColorScheme = lightColorScheme(
    primary = ClarityColors.ActionBlue,
    onPrimary = ClarityColors.TextOnDark,
    primaryContainer = ClarityColors.ActionBlueSubtle,
    onPrimaryContainer = ClarityColors.HeaderSlate,
    secondary = ClarityColors.HeaderSlate,
    onSecondary = ClarityColors.TextOnDark,
    background = ClarityColors.CanvasBackground,
    onBackground = ClarityColors.TextPrimary,
    surface = ClarityColors.SurfaceWhite,
    onSurface = ClarityColors.TextPrimary,
    surfaceVariant = ClarityColors.SurfaceMuted,
    onSurfaceVariant = ClarityColors.TextSecondary,
    outline = ClarityColors.BorderHairline,
    error = ClarityColors.DangerRed,
    onError = ClarityColors.TextOnDark,
)

private val ClarityTypography = Typography(
    headlineSmall = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.2).sp,
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 20.sp,
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.4.sp,
    ),
)

@Composable
fun ClarityTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ClarityLightColorScheme,
        typography = ClarityTypography,
        content = content,
    )
}
