package com.xiaoyu.s35484632.medtrack.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Light = lightColorScheme(
    primary = Teal, onPrimary = Color.White,
    primaryContainer = Color(0xFFA1F2E3), onPrimaryContainer = Color(0xFF00201C),
    secondary = Color(0xFF47645F), secondaryContainer = Color(0xFFCEE8E0),
    onSecondaryContainer = Color(0xFF102D28), surface = WarmWhite, background = WarmWhite,
    onSurface = Charcoal, onBackground = Charcoal
)
private val Dark = darkColorScheme(
    primary = Mint, onPrimary = Color(0xFF003731),
    primaryContainer = Color(0xFF005048), onPrimaryContainer = Color(0xFFA1F2E3),
    secondary = Color(0xFFAECBC3), secondaryContainer = Color(0xFF304D46),
    onSecondaryContainer = Color(0xFFCEE8E0), surface = Charcoal, background = Charcoal,
    onSurface = WarmWhite, onBackground = WarmWhite
)

@Composable
fun MedtrackProTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (darkTheme) Dark else Light, typography = Typography, content = content)
}
