package com.pixel.callreminderprototype.features.profile.domain.model

/**
 * Account profile information collected during Remindo's first-run setup.
 *
 * This is a domain model only. Legacy serialization names, defaults and
 * validation remain owned by the data layer and must be verified before
 * implementing persistence migration.
 */
data class UserProfile(
    val name: String,
    val phoneNumber: String,
    val email: String,
    val city: String
)
