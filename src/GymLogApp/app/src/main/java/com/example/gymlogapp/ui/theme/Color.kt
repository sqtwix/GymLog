package com.example.gymlogapp.ui.theme

import androidx.compose.ui.graphics.Color

// Dark palette
val DarkBackground = Color(0xFF121417)
val DarkSurface = Color(0xFF1E2228)
val DarkBorder = Color(0xFF2D323B)
// User-provided #42D9C0FE is RGBA; Compose Color expects ARGB.
val DarkPrimary = Color(0xFE42D9C0)
val DarkSecondary = Color(0xFFB48CFF)
val DarkTextPrimary = Color(0xFFF1F5F9)
val DarkTextSecondary = Color(0xFF94A3B8)

// Light palette
val LightBackground = Color(0xFFF7F8FA)
val LightSurface = Color(0xFFFFFFFF)
val LightBorder = Color(0xFFE2E8F0)
val LightPrimary = Color(0xFF1B7F64)
val LightSecondary = Color(0xFF7B2869)
val LightTextPrimary = Color(0xFF0F172A)
val LightTextSecondary = Color(0xFF64748B)

// Semantic error colors for validation and destructive actions.
val DarkError = Color(0xFFFFB4AB)
val DarkOnError = Color(0xFF690005)
val DarkErrorContainer = Color(0xFF93000A)
val DarkOnErrorContainer = Color(0xFFFFDAD6)
val LightError = Color(0xFFBA1A1A)
val LightOnError = LightSurface
val LightErrorContainer = DarkOnErrorContainer
val LightOnErrorContainer = Color(0xFF410002)
