package com.pixel.callreminderprototype.features.profile.domain.model

/**
 * Account profile information collected during Remindo's first-run setup.
 *
 * [createdAt] is the original account creation timestamp. Keeping it in the
 * domain model prevents a read/edit/save cycle from silently replacing it.
 */
data class UserProfile(
    val name: String,
    val phoneNumber: String,
    val email: String,
    val city: String,
    val createdAt: Long = 0L
)
