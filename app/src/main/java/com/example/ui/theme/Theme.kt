package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldLight,
    onPrimary = DarkNavy,
    primaryContainer = EmeraldDark,
    onPrimaryContainer = EmeraldLight,
    secondary = NavyLight,
    onSecondary = SoftSurface,
    background = DarkBackground,
    surface = DarkSurface,
    onBackground = SoftSurface,
    onSurface = SoftSurface,
    error = ErrorRed
)

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = SoftSurface,
    primaryContainer = Color(0xFFD1FAE5),
    onPrimaryContainer = EmeraldDark,
    secondary = DarkNavy,
    onSecondary = SoftSurface,
    background = SoftBackground,
    surface = SoftSurface,
    onBackground = DarkNavy,
    onSurface = DarkNavy,
    error = ErrorRed
)

@Composable
fun NAHBALPharmaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    NAHBALPharmaTheme(darkTheme = darkTheme, dynamicColor = dynamicColor, content = content)
}
