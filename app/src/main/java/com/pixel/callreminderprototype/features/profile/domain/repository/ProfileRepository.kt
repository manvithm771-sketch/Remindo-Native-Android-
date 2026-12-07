package com.pixel.callreminderprototype.features.profile.domain.repository

import com.pixel.callreminderprototype.features.profile.domain.model.UserProfile

/**
 * Domain-facing contract for the single Remindo account profile.
 *
 * Implementations own all persistence and legacy migration details. Callers
 * must not depend on Android Context, JSON, SharedPreferences or file paths.
 */
interface ProfileRepository {
    suspend fun getProfile(): UserProfile?

    suspend fun saveProfile(profile: UserProfile)
}
