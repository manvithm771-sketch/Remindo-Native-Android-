package com.pixel.callreminderprototype.features.onboarding.domain.model

/** Snapshot of Android capabilities Remindo needs for its reminder-call workflow. */
data class OnboardingPermissionStatus(
    val notifications: Boolean,
    val exactAlarms: Boolean,
    val phoneState: Boolean,
    val callingAccount: Boolean
) {
    val isComplete: Boolean
        get() = notifications && exactAlarms && phoneState && callingAccount
}
