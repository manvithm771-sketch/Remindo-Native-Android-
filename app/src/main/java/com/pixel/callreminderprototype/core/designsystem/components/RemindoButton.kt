package com.pixel.callreminderprototype.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.pixel.callreminderprototype.core.designsystem.tokens.RemindoShapes
import com.pixel.callreminderprototype.core.designsystem.tokens.RemindoSpacing

enum class RemindoButtonStyle {
    Primary,
    Secondary,
    Tonal,
    Text,
    Destructive
}

/**
 * Standard action button for native Remindo screens.
 *
 * The component contains no feature logic. The caller supplies the action.
 */
@Composable
fun RemindoButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: RemindoButtonStyle = RemindoButtonStyle.Primary,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    val content: @Composable () -> Unit = {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(Modifier.width(RemindoSpacing.Small))
            }
            Text(text = label)
        }
    }

    when (style) {
        RemindoButtonStyle.Primary -> Button(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            shape = RemindoShapes.Pill,
            content = { content() }
        )
        RemindoButtonStyle.Secondary -> OutlinedButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            shape = RemindoShapes.Pill,
            content = { content() }
        )
        RemindoButtonStyle.Tonal -> FilledTonalButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            shape = RemindoShapes.Pill,
            content = { content() }
        )
        RemindoButtonStyle.Text -> TextButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            content = { content() }
        )
        RemindoButtonStyle.Destructive -> Button(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            shape = RemindoShapes.Pill,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError
            ),
            content = { content() }
        )
    }
}
