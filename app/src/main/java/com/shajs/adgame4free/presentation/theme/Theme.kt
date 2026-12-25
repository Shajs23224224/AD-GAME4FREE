package com.shajs.adgame4free.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val AssistantColors = darkColorScheme(
    primary = Color(0xFF9B8CFF),
    onPrimary = Color(0xFF17102E),
    secondary = Color(0xFF68D7D0),
    background = Color(0xFF0B0D14),
    surface = Color(0xFF141824),
    surfaceContainer = Color(0xFF1A2030)
)

@Composable
fun AdAssistantTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = AssistantColors, content = content)
}
