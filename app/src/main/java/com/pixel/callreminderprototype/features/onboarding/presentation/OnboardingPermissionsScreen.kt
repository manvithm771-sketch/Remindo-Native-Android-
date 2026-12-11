package com.pixel.callreminderprototype.features.onboarding.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pixel.callreminderprototype.core.designsystem.components.RemindoButton
import com.pixel.callreminderprototype.core.designsystem.components.RemindoCard
import com.pixel.callreminderprototype.features.onboarding.domain.model.OnboardingPermissionStatus

@Composable
fun OnboardingPermissionsScreen(
    viewModel: OnboardingViewModel,
    onBack: () -> Unit,
    onContinue: () -> Unit,
    showBack: Boolean = true,
    autoContinueWhenComplete: Boolean = false
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val status = state.permissionStatus

    // Match the React Native onboarding gate: once the final required permission
    // is enabled, continue automatically instead of requiring a second tap.
    LaunchedEffect(status?.isComplete, autoContinueWhenComplete) {
        if (autoContinueWhenComplete && status?.isComplete == true) onContinue()
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Set up Remindo", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Allow these Android capabilities so scheduled reminders and reminder calls can work reliably. You can change permissions later in Android Settings.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (state.isRefreshing || status == null) {
            RemindoCard(modifier = Modifier.fillMaxWidth()) {
                Text("Checking device permissions…", modifier = Modifier.padding(16.dp))
            }
        } else {
            PermissionRow(
                title = "Notifications",
                description = "Show reminder notifications and app status.",
                granted = status.notifications,
                actionLabel = "Allow",
                onAction = { viewModel.request(OnboardingPermissionAction.RequestNotifications) }
            )
            PermissionRow(
                title = "Alarms & reminders",
                description = "Allow Remindo to schedule reminders at the selected time.",
                granted = status.exactAlarms,
                actionLabel = "Open settings",
                onAction = { viewModel.request(OnboardingPermissionAction.OpenExactAlarmSettings) }
            )
            PermissionRow(
                title = "Phone state",
                description = "Required by Android Telecom to check Remindo's calling account.",
                granted = status.phoneState,
                actionLabel = "Allow",
                onAction = { viewModel.request(OnboardingPermissionAction.RequestPhoneState) }
            )
            PermissionRow(
                title = "Calling account",
                description = "Enable Remindo under Android Calling Accounts to present reminder calls.",
                granted = status.callingAccount,
                actionLabel = "Open settings",
                onAction = { viewModel.request(OnboardingPermissionAction.OpenCallingAccountSettings) }
            )

            RemindoCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        if (status.isComplete) "Permission setup complete" else "Permission setup incomplete",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        if (status.isComplete) "Remindo has the Android access required for reminder-call setup."
                        else "Complete the remaining items. If you skip them, some reminder features may not work.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (!autoContinueWhenComplete) {
                RemindoButton(
                    label = "Continue",
                    onClick = onContinue,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = status.isComplete
                )
            }
        }
        if (showBack) {
            RemindoButton(
                label = "Back",
                onClick = onBack,
                modifier = Modifier.fillMaxWidth(),
                style = com.pixel.callreminderprototype.core.designsystem.components.RemindoButtonStyle.Text
            )
        }
    }
}

@Composable
private fun PermissionRow(
    title: String,
    description: String,
    granted: Boolean,
    actionLabel: String,
    onAction: () -> Unit
) {
    RemindoCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(
                    if (granted) "Granted" else "Needed",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (granted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
            }
            Text(
                description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (!granted) {
                RemindoButton(
                    label = actionLabel,
                    onClick = onAction,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
