package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ColorOnEmerald = Color(0xFF003823)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldLight,
    onPrimary = ColorOnEmerald,
    primaryContainer = EmeraldDark,
    onPrimaryContainer = EmeraldLight,
    secondary = Color(0xFF95D3BA),
    onSecondary = Color(0xFF003829),
    secondaryContainer = EmeraldDark,
    onSecondaryContainer = Color(0xFFC6FFDE),
    tertiary = Color(0xFF45DFA4),
    background = DarkBackground,
    surface = DarkSurface,
    surfaceVariant = Color(0xFF1A263E),
    onBackground = Color(0xFFF1F5F9),
    onSurface = Color(0xFFF1F5F9),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF64748B),
    outlineVariant = Color(0xFF24324E),
    error = Color(0xFFFFB4AB)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF006341),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = EmeraldPrimary,
    onPrimaryContainer = Color(0xFFC6FFDE),
    secondary = Color(0xFF2B6954),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD9F5EA),
    onSecondaryContainer = EmeraldDark,
    tertiary = Color(0xFF006344),
    background = SoftBackground,
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFF1F5F9),
    onBackground = DarkNavy,
    onSurface = DarkNavy,
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFF64748B),
    outlineVariant = Color(0xFFCBD5E1),
    error = Color(0xFFBA1A1A)
)

@Composable
fun NAHBALPharmaTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    NAHBALPharmaTheme(darkTheme = darkTheme, content = content)
}
