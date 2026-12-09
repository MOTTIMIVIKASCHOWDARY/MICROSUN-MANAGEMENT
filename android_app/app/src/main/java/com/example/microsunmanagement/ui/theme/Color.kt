package com.example.microsunmanagement.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val Emerald80 = Color(0xFFA7F3D0)
val Emerald40 = Color(0xFF10B981)
val EmeraldGrey80 = Color(0xFFB2D8C7)
val Lime80 = Color(0xFFBEF264)
val Lime40 = Color(0xFF84CC16)

val EmeraldPrimary = Color(0xFF10B981)
val EmeraldDark = Color(0xFF059669)
val EmeraldDeep = Color(0xFF047857)
val EmeraldGradientStart = Color(0xFF064E3B)
val EmeraldGradientEnd = Color(0xFF022C22)

val DarkBackground = Color(0xFF0F172A)
val DarkSurface = Color(0xFF1E293B)
val DarkCardBorder = Color(0xFF059669).copy(alpha = 0.35f)

val GoldAccent = Color(0xFFF59E0B)
val RedWarning = Color(0xFFEF4444)
val BlueInfo = Color(0xFF38BDF8)
val PurpleAccent = Color(0xFF8B5CF6)
val PinkAccent = Color(0xFFEC4899)

val AppBackgroundGradient = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF064E3B),
        Color(0xFF0F172A),
        Color(0xFF022C22)
    )
)

val HeaderGradient = Brush.horizontalGradient(
    colors = listOf(
        Color(0xFF064E3B),
        Color(0xFF059669)
    )
)
