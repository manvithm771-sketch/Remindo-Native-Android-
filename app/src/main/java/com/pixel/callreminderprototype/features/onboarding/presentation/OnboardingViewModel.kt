package com.pixel.callreminderprototype.features.onboarding.presentation

import androidx.lifecycle.viewModelScope
import com.pixel.callreminderprototype.core.presentation.state.RemindoViewModel
import com.pixel.callreminderprototype.features.onboarding.domain.model.OnboardingPermissionStatus
import kotlinx.coroutines.launch

/** Owns onboarding permission snapshot state and emits platform-action requests. */
class OnboardingViewModel : RemindoViewModel<OnboardingFeatureState, OnboardingFeatureEvent>(
    OnboardingFeatureState()
) {
    fun updatePermissionStatus(status: OnboardingPermissionStatus) {
        updateUiState { it.copy(permissionStatus = status, isRefreshing = false) }
    }

    fun setRefreshing() {
        updateUiState { it.copy(isRefreshing = true) }
    }

    fun request(action: OnboardingPermissionAction) {
        viewModelScope.launch {
            sendUiEvent(OnboardingFeatureEvent.PerformPermissionAction(action))
        }
    }
}
