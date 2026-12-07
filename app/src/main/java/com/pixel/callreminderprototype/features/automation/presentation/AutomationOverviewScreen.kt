package com.pixel.callreminderprototype.features.automation.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pixel.callreminderprototype.core.designsystem.components.NativeTimeWheelField
import com.pixel.callreminderprototype.core.designsystem.components.SwipeActionButton
import com.pixel.callreminderprototype.core.presentation.state.RemindoUiState
import com.pixel.callreminderprototype.features.automation.domain.model.AutomationItem
import java.text.DateFormat
import java.util.Calendar
import java.util.UUID

@Composable
internal fun AutomationOverviewScreen(
    viewModel: AutomationViewModel,
    onOpenCategory: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Column(
        modifier = Modifier.fillMaxSize().background(AutomationPaper).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Daily Automation", style = MaterialTheme.typography.headlineMedium, color = AutomationInk, fontWeight = FontWeight.Bold)
        Text("Manage your recurring Auto, Tablets and Hydration reminders.", color = AutomationInk.copy(alpha = 0.72f))
        when (val records = state.automations) {
            RemindoUiState.Loading -> Text("Loading automations…", color = AutomationInk)
            is RemindoUiState.Error -> Text(records.message, color = AutomationInk)
            is RemindoUiState.Success -> {
                Text("${records.data.count { it.enabled }} active · ${records.data.size} total", color = AutomationInk.copy(alpha = 0.72f), style = MaterialTheme.typography.labelLarge)
            }
        }
        automationCategories.forEach { category ->
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onOpenCategory(category.key) },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEBD2AE))
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(category.title, style = MaterialTheme.typography.titleLarge, color = AutomationInk, fontWeight = FontWeight.SemiBold)
                    Text(category.description, color = AutomationInk.copy(alpha = 0.72f), style = MaterialTheme.typography.bodyMedium)
                    val count = (state.automations as? RemindoUiState.Success)?.data
                        ?.count { it.type == "REMINDER" && it.category == category.key } ?: 0
                    Text("$count saved", color = AutomationGreen, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

