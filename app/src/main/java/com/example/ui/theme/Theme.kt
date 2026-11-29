package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val SheruColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = ObsidianDark,
    primaryContainer = GoldDark,
    onPrimaryContainer = TextLight,
    secondary = GoldBright,
    onSecondary = ObsidianDark,
    background = ObsidianDark,
    onBackground = TextLight,
    surface = ObsidianCard,
    onSurface = TextLight,
    surfaceVariant = CreamSurface,
    onSurfaceVariant = TextDark,
    outline = GoldPrimary
)

@Composable
fun SheruBhaiTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SheruColorScheme,
        typography = Typography,
        content = content
    )
}
