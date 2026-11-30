package com.example.comtanruimingweatherlab.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFA8C3FF),
    onPrimary = Color(0xFF122C54),
    primaryContainer = Color(0xFF21395C),
    onPrimaryContainer = Color(0xFFDCE8FF),
    secondaryContainer = Color(0xFF29466B),
    onSecondaryContainer = Color(0xFFE2ECFF),
    tertiaryContainer = Color(0xFF173B34),
    onTertiaryContainer = Color(0xFFA6EDD7),
    background = Color(0xFF111A2A),
    onBackground = Color(0xFFF1F5FC),
    surface = Color(0xFF192538),
    onSurface = Color(0xFFF1F5FC),
    surfaceVariant = Color(0xFF263752),
    onSurfaceVariant = Color(0xFFB1C2DC),
    surfaceContainer = Color(0xFF1D2B41),
    outline = Color(0xFF677F9F),
    outlineVariant = Color(0xFF384862)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF204CA0),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE9F1FF),
    onPrimaryContainer = Color(0xFF17376B),
    secondaryContainer = Color(0xFFDFEAFA),
    onSecondaryContainer = Color(0xFF213957),
    tertiaryContainer = Color(0xFFE4F5EE),
    onTertiaryContainer = Color(0xFF145747),
    background = Color(0xFFF0F4F9),
    onBackground = Color(0xFF17253D),
    surface = Color.White,
    onSurface = Color(0xFF17253D),
    surfaceVariant = Color(0xFFE6EDF7),
    onSurfaceVariant = Color(0xFF4E607B),
    surfaceContainer = Color(0xFFF6F8FC),
    outline = Color(0xFF6C7D99),
    outlineVariant = Color(0xFFCFDBEA)
)

@Composable
fun ComtanruimingweatherlabTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}
