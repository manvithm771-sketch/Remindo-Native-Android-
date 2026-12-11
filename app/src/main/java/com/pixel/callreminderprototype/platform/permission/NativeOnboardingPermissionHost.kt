package com.pixel.callreminderprototype.platform.permission

import android.content.Context
import android.content.ContextWrapper
import com.pixel.callreminderprototype.features.onboarding.domain.model.OnboardingPermissionStatus

/**
 * Typed boundary between native Compose onboarding and the Android Activity.
 *
 * Compose depends on this contract rather than holding an Activity reference or
 * constructing Activity-scoped permission/Telecom coordinators itself.
 */
internal interface NativeOnboardingPermissionHost {
    fun readPermissionStatus(): OnboardingPermissionStatus
    fun requestNotifications()
    fun requestNotificationsThen(onResult: () -> Unit)
    fun requestPhoneState()
    fun openExactAlarmSettings()
    fun openCallingAccountSettings()

    companion object {
        fun find(context: Context): NativeOnboardingPermissionHost? {
            var current: Context = context
            while (current is ContextWrapper) {
                if (current is NativeOnboardingPermissionHost) return current
                current = current.baseContext
            }
            return current as? NativeOnboardingPermissionHost
        }
    }
}
