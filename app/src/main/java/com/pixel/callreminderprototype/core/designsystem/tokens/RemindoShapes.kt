package com.pixel.callreminderprototype.core.designsystem.tokens

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/**
 * Shared component shapes. Feature-specific decoration belongs in the feature
 * screen, not in these foundational tokens.
 */
object RemindoShapes {
    val Small: Shape = RoundedCornerShape(8.dp)
    val Medium: Shape = RoundedCornerShape(12.dp)
    val Large: Shape = RoundedCornerShape(20.dp)
    val ExtraLarge: Shape = RoundedCornerShape(28.dp)
    val Pill: Shape = RoundedCornerShape(50)
}
