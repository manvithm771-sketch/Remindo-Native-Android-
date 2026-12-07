package com.pixel.callreminderprototype.features.onboarding.domain.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OnboardingPermissionStatusTest {

    @Test
    fun completeWhenEveryRequiredCapabilityIsGranted() {
        val status = OnboardingPermissionStatus(
            notifications = true,
            exactAlarms = true,
            phoneState = true,
            callingAccount = true
        )

        assertTrue(status.isComplete)
    }

    @Test
    fun incompleteWhenNotificationsAreMissing() {
        assertFalse(status(notifications = false).isComplete)
    }

    @Test
    fun incompleteWhenExactAlarmAccessIsMissing() {
        assertFalse(status(exactAlarms = false).isComplete)
    }

    @Test
    fun incompleteWhenPhoneStatePermissionIsMissing() {
        assertFalse(status(phoneState = false).isComplete)
    }

    @Test
    fun incompleteWhenCallingAccountIsNotEnabled() {
        assertFalse(status(callingAccount = false).isComplete)
    }

    private fun status(
        notifications: Boolean = true,
        exactAlarms: Boolean = true,
        phoneState: Boolean = true,
        callingAccount: Boolean = true
    ) = OnboardingPermissionStatus(
        notifications = notifications,
        exactAlarms = exactAlarms,
        phoneState = phoneState,
        callingAccount = callingAccount
    )
}
