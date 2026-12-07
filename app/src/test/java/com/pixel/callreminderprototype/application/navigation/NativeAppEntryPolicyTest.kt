package com.pixel.callreminderprototype.application.navigation

import com.pixel.callreminderprototype.application.navigation.NativeAppEntryPolicy

import org.junit.Assert.assertEquals
import org.junit.Test

class NativeAppEntryPolicyTest {
    @Test
    fun waitsUntilProfileHasLoaded() {
        assertEquals(
            NativeAppEntryPolicy.Decision.WAIT,
            NativeAppEntryPolicy.resolve(false, false, null, false, false)
        )
    }

    @Test
    fun missingProfileRoutesToAccountSetup() {
        assertEquals(
            NativeAppEntryPolicy.Decision.ACCOUNT_SETUP,
            NativeAppEntryPolicy.resolve(true, false, null, true, true)
        )
    }

    @Test
    fun blankCityRoutesExistingProfileToAccountSetup() {
        assertEquals(
            NativeAppEntryPolicy.Decision.ACCOUNT_SETUP,
            NativeAppEntryPolicy.resolve(true, true, "  ", true, true)
        )
    }

    @Test
    fun waitsWhenNativePermissionControllerIsUnavailable() {
        assertEquals(
            NativeAppEntryPolicy.Decision.WAIT,
            NativeAppEntryPolicy.resolve(true, true, "Bengaluru", false, false)
        )
    }

    @Test
    fun incompletePermissionsRouteToPermissionSetup() {
        assertEquals(
            NativeAppEntryPolicy.Decision.PERMISSIONS,
            NativeAppEntryPolicy.resolve(true, true, "Bengaluru", true, false)
        )
    }

    @Test
    fun completedOnboardingRoutesToHome() {
        assertEquals(
            NativeAppEntryPolicy.Decision.HOME,
            NativeAppEntryPolicy.resolve(true, true, "Bengaluru", true, true)
        )
    }
}
