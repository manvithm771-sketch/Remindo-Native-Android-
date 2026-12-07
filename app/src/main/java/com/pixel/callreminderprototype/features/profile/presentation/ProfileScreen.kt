package com.pixel.callreminderprototype.features.profile.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pixel.callreminderprototype.core.designsystem.components.RemindoButton
import com.pixel.callreminderprototype.core.designsystem.components.RemindoButtonStyle
import com.pixel.callreminderprototype.core.presentation.state.RemindoUiState
import com.pixel.callreminderprototype.features.profile.domain.model.UserProfile

/** Read-only profile overview backed by the persisted local account record. */
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onOpenAccountSetup: () -> Unit,
    onOpenPermissions: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Profile", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Your account information is stored locally on this device.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        when (val profileState = state.profile) {
            RemindoUiState.Loading -> {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator()
                }
            }
            is RemindoUiState.Error -> {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Profile unavailable", style = MaterialTheme.typography.titleMedium)
                        Text(profileState.message, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        RemindoButton(
                            label = "Try again",
                            onClick = viewModel::loadProfile,
                            style = RemindoButtonStyle.Secondary
                        )
                    }
                }
            }
            is RemindoUiState.Success -> {
                val profile = profileState.data
                if (profile == null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("Set up your account", style = MaterialTheme.typography.titleLarge)
                            Text(
                                "Add your name, phone number, email and city to create your local Remindo profile.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            RemindoButton(
                                label = "Set up account",
                                onClick = onOpenAccountSetup,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                } else {
                    ProfileDetailsCard(profile)
                    RemindoButton(
                        label = "Edit profile",
                        onClick = onOpenAccountSetup,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        RemindoButton(
            label = "Review permissions",
            onClick = onOpenPermissions,
            modifier = Modifier.fillMaxWidth(),
            style = RemindoButtonStyle.Secondary
        )
    }
}

@Composable
private fun ProfileDetailsCard(profile: UserProfile) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ProfileDetail("Name", profile.name)
            ProfileDetail("Phone number", profile.phoneNumber)
            ProfileDetail("Email", profile.email)
            ProfileDetail("City", profile.city.ifBlank { "Not provided" })
        }
    }
}

@Composable
private fun ProfileDetail(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}
