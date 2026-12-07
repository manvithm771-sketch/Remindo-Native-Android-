package com.pixel.callreminderprototype.features.automation.presentation.tablets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pixel.callreminderprototype.features.automation.presentation.AutomationInk
import com.pixel.callreminderprototype.features.automation.presentation.AutomationPaper

/** Tablet-specific meal timing control used by the shared automation editor. */
@Composable
internal fun TabletMealTimingSelector(
    options: List<String>,
    selectedTiming: String,
    onSelectionChanged: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            "Meal Timing",
            color = AutomationInk,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { option ->
                val selected = selectedTiming == option
                OutlinedButton(
                    onClick = { onSelectionChanged(if (selected) "" else option) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (selected) AutomationInk else Color.Transparent,
                        contentColor = if (selected) AutomationPaper else AutomationInk
                    )
                ) {
                    Text(option)
                }
            }
        }
    }
}
