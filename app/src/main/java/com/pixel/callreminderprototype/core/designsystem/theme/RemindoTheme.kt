package com.pixel.callreminderprototype.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable

private val RemindoDarkColorScheme = darkColorScheme(
    primary = RemindoColors.PrimaryTan,
    onPrimary = RemindoColors.OnPrimary,
    secondary = RemindoColors.PrimaryTan,
    onSecondary = RemindoColors.OnPrimary,
    background = RemindoColors.Background,
    onBackground = RemindoColors.TextPrimary,
    surface = RemindoColors.Surface,
    onSurface = RemindoColors.TextPrimary,
    surfaceVariant = RemindoColors.SurfaceVariant,
    onSurfaceVariant = RemindoColors.TextSecondary,
    outline = RemindoColors.Outline
)

/**
 * Shared Material 3 theme for new native Remindo screens.
 *
 * This is intentionally not installed into MainActivity yet; the current
 * WebView UI remains the active application interface during Phase 3.1.
 */
@Composable
fun RemindoTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RemindoDarkColorScheme,
        typography = Typography(),
        content = content
    )
}
