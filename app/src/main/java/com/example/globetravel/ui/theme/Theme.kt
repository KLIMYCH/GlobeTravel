package com.example.globetravel.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Space = darkColorScheme(
    primary = Color(0xFF65CFFF), secondary = Color(0xFF9B8CFF),
    background = Color(0xFF050B18), surface = Color(0xE8172338),
    surfaceVariant = Color(0xFF1B2940), onSurface = Color(0xFFEAF2FF),
    onBackground = Color(0xFFEAF2FF)
)
@Composable fun GlobeTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Space, typography = Typography(), content = content)
}
