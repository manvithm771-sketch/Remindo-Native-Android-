package com.pixel.callreminderprototype.features.profile.presentation

import android.widget.Toast
import android.util.Log

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pixel.callreminderprototype.core.designsystem.components.RemindoButton
import com.pixel.callreminderprototype.core.designsystem.components.RemindoTextField
import com.pixel.callreminderprototype.core.presentation.state.RemindoUiState

/** Request contract injected by application navigation; this feature does not depend on Android hosts. */
typealias CityLocationRequest = (
    onCityDetected: (String) -> Unit,
    onError: (String) -> Unit
) -> Unit

/** Native account creation/edit form. Onboarding permissions are deliberately handled in a later phase. */
@Composable
fun AccountSetupScreen(
    viewModel: ProfileViewModel,
    isEditing: Boolean,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    showCancel: Boolean = true,
    onRequestCityLocation: CityLocationRequest? = null
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                is ProfileFeatureEvent.ProfileSaved -> {
                    Log.i("RemindoOnboarding", "PROFILE_SAVED_EVENT_RECEIVED")
                    com.pixel.callreminderprototype.application.navigation.OnboardingNavigationTrace.record("PROFILE saved event received")
                    onSaved()
                }
                is ProfileFeatureEvent.ShowMessage -> Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    val isLoading = state.profile is RemindoUiState.Loading
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = if (isEditing) "Edit account" else "Create your account",
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            "Enter your details. Your profile is saved locally on this device.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
        }

        RemindoTextField(
            value = state.name,
            onValueChange = viewModel::updateName,
            label = "Name",
            placeholder = "Enter your name",
            enabled = !state.isSaving && !isLoading,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
        )
        RemindoTextField(
            value = state.phoneNumber,
            onValueChange = { value ->
                if (value.length <= 10 && value.all(Char::isDigit)) {
                    viewModel.updatePhoneNumber(value)
                }
            },
            label = "Phone number",
            placeholder = "10-digit mobile number",
            supportingText = "Enter exactly 10 digits.",
            enabled = !state.isSaving && !isLoading,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
        )
        RemindoTextField(
            value = state.email,
            onValueChange = viewModel::updateEmail,
            label = "Email",
            placeholder = "name@example.com",
            enabled = !state.isSaving && !isLoading,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )
        if (onRequestCityLocation != null) {
            RemindoButton(
                label = "Use current location",
                onClick = {
                    onRequestCityLocation.invoke(
                        viewModel::updateCity,
                        { message -> Toast.makeText(context, message, Toast.LENGTH_SHORT).show() }
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isSaving && !isLoading,
                style = com.pixel.callreminderprototype.core.designsystem.components.RemindoButtonStyle.Secondary
            )
        }

        RemindoTextField(
            value = state.city,
            onValueChange = viewModel::updateCity,
            label = "City",
            placeholder = "Enter your city",
            enabled = !state.isSaving && !isLoading,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
        )

        Spacer(Modifier.height(2.dp))
        RemindoButton(
            label = if (state.isSaving) "Saving…" else if (isEditing) "Save changes" else "Create account",
            onClick = viewModel::saveProfile,
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.isSaving && !isLoading
        )
        if (showCancel) {
            RemindoButton(
                label = "Cancel",
                onClick = onBack,
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isSaving,
                style = com.pixel.callreminderprototype.core.designsystem.components.RemindoButtonStyle.Text
            )
        }
    }
}
