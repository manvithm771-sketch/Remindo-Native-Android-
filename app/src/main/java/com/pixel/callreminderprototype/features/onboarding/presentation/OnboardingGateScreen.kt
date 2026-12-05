package com.pixel.callreminderprototype.features.onboarding.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pixel.callreminderprototype.core.designsystem.components.RemindoButton
import com.pixel.callreminderprototype.core.designsystem.components.RemindoCard
import com.pixel.callreminderprototype.core.presentation.state.RemindoUiState
import com.pixel.callreminderprototype.features.profile.domain.model.UserProfile

/** Loading/error surface while the native launcher resolves the local onboarding state. */
@Composable
fun OnboardingGateScreen(
    profileState: RemindoUiState<UserProfile?>,
    permissionCheckAvailable: Boolean,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        when (profileState) {
            RemindoUiState.Loading -> {
                CircularProgressIndicator()
                Text(
                    "Preparing Remindo…",
                    modifier = Modifier.padding(top = 16.dp),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            is RemindoUiState.Error -> {
                RemindoCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Unable to load your account", style = MaterialTheme.typography.titleMedium)
                        Text(profileState.message, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        RemindoButton(
                            label = "Retry",
                            onClick = onRetry,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            is RemindoUiState.Success -> {
                if (!permissionCheckAvailable) {
                    RemindoCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("Unable to check Android permissions", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Close and reopen the native preview to retry permission setup.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            RemindoButton(
                                label = "Reload account",
                                onClick = onRetry,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                } else {
                    CircularProgressIndicator()
                    Text(
                        "Checking setup…",
                        modifier = Modifier.padding(top = 16.dp),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}
