package com.catalogue.designsystem.tokens

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Clarity Design System color palette tokens (VMware Clarity inspired):
 * crisp cool-neutral surfaces, deep slate headers, cerulean action blue,
 * and structured hairline borders for high-clarity data & commerce views.
 */
object ClarityColors {
    val HeaderSlate = Color(0xFF00364D)
    val ActionBlue = Color(0xFF0072A3)
    val ActionBlueHover = Color(0xFF00567A)
    val ActionBlueSubtle = Color(0xFFE1F1F8)

    val CanvasBackground = Color(0xFFFAFAFA)
    val SurfaceWhite = Color(0xFFFFFFFF)
    val SurfaceMuted = Color(0xFFF3F6F8)
    val BorderHairline = Color(0xFFD7E0E6)

    val TextPrimary = Color(0xFF1B2A32)
    val TextSecondary = Color(0xFF566570)
    val TextOnDark = Color(0xFFFFFFFF)

    val SuccessGreen = Color(0xFF2F8400)
    val SuccessGreenSubtle = Color(0xFFEAF5E3)
    val WarningAmber = Color(0xFFF59E0B)
    val DangerRed = Color(0xFFC92100)
    val DangerRedSubtle = Color(0xFFFCEAE6)
}

object ClaritySpacing {
    val xxs = 4.dp
    val xs = 8.dp
    val sm = 12.dp
    val md = 16.dp
    val lg = 24.dp
    val xl = 32.dp
}

object ClarityRadius {
    val sm = 4.dp
    val md = 8.dp
    val lg = 12.dp
    val pill = 20.dp
}
