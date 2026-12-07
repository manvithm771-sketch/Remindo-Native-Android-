package com.pixel.callreminderprototype.application.navigation

/**
 * Resolves the native app's first-run gate without performing navigation.
 * Persistence and Android permission reads remain owned by their repositories
 * and platform controllers; this policy only decides the next root destination.
 */
internal object NativeAppEntryPolicy {
    enum class Decision {
        WAIT,
        ACCOUNT_SETUP,
        PERMISSIONS,
        HOME
    }

    fun resolve(
        profileLoaded: Boolean,
        profileExists: Boolean,
        city: String?,
        permissionCheckAvailable: Boolean,
        permissionsComplete: Boolean
    ): Decision {
        if (!profileLoaded) return Decision.WAIT
        if (!profileExists || city.isNullOrBlank()) return Decision.ACCOUNT_SETUP
        if (!permissionCheckAvailable) return Decision.WAIT
        return if (permissionsComplete) Decision.HOME else Decision.PERMISSIONS
    }
}
