package com.pixel.callreminderprototype.features.profile.presentation

import com.pixel.callreminderprototype.core.presentation.state.RemindoUiState
import com.pixel.callreminderprototype.features.profile.domain.model.UserProfile

/**
 * In-memory state for profile loading and editing.
 *
 * The draft fields are presentation state only. Durable profile data remains
 * owned by ProfileRepository.
 */
data class ProfileFeatureState(
    val profile: RemindoUiState<UserProfile?> = RemindoUiState.Loading,
    val name: String = "",
    val phoneNumber: String = "",
    val email: String = "",
    val city: String = "",
    val isSaving: Boolean = false
)

sealed interface ProfileFeatureEvent {
    data class ShowMessage(val message: String) : ProfileFeatureEvent
    data object ProfileSaved : ProfileFeatureEvent
}
