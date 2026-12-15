package me.hirarkipratama.starter.styling.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

private val CinemaGold = Color(0xFFD6B35A)
private val WarmWhite = Color(0xFFF4F0E8)
private val Charcoal = Color(0xFF111316)
private val CharcoalElevated = Color(0xFF1A1D21)

val LightColorScheme = lightColorScheme(
    primary = Color(0xFF755B1F),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF2DFB0),
    onPrimaryContainer = Color(0xFF271B05),
    secondary = Color(0xFF666051),
    onSecondary = Color(0xFFFFFFFF),
    tertiary = Color(0xFF526653),
    background = Color(0xFFF7F3EA),
    onBackground = Color(0xFF1D1C18),
    surface = Color(0xFFFFFCF5),
    onSurface = Color(0xFF1D1C18),
    surfaceVariant = Color(0xFFE8E1D4),
    onSurfaceVariant = Color(0xFF4D4A42),
    outline = Color(0xFF817B70),
    outlineVariant = Color(0xFFD1CABB),
)

val DarkColorScheme = darkColorScheme(
    primary = CinemaGold,
    onPrimary = Color(0xFF1D1708),
    primaryContainer = Color(0xFF4A3B16),
    onPrimaryContainer = Color(0xFFEFDFAF),
    secondary = Color(0xFFB9B4A8),
    onSecondary = Charcoal,
    tertiary = Color(0xFFA9B8A6),
    background = Charcoal,
    onBackground = WarmWhite,
    surface = CharcoalElevated,
    onSurface = WarmWhite,
    surfaceVariant = Color(0xFF24282D),
    onSurfaceVariant = Color(0xFFB7B4AD),
    outline = Color(0xFF777A75),
    outlineVariant = Color(0xFF353941),
)
