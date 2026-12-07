package com.pixel.callreminderprototype.platform.permission

import android.app.Activity
import android.telecom.TelecomManager
import com.pixel.callreminderprototype.platform.telecom.TelecomAccountCoordinator
import com.pixel.callreminderprototype.platform.telecom.ReminderTelecomGateway
import com.pixel.callreminderprototype.features.onboarding.domain.model.OnboardingPermissionStatus

/**
 * Activity-scoped adapter for the existing Remindo permission and Telecom flows.
 * It deliberately reuses the same permission request codes, account handle and
 * Android Settings intents as the production WebView implementation.
 */
internal class NativeOnboardingPermissionController(
    activity: Activity
) {
    private val telecom = activity.getSystemService(TelecomManager::class.java)
    private val accountHandle = ReminderTelecomGateway.accountHandle(activity)
    private val permissionCoordinator = PermissionCoordinator(
        activity = activity,
        telecom = telecom,
        accountHandle = accountHandle,
        onPermissionStatusChanged = {}
    )
    private val telecomCoordinator = TelecomAccountCoordinator(
        activity = activity,
        telecom = telecom,
        accountHandle = accountHandle
    )

    fun readStatus(): OnboardingPermissionStatus =
        permissionCoordinator.readRequiredPermissionStatus()

    fun requestNotifications() {
        permissionCoordinator.requestNotificationPermission()
    }

    fun requestPhoneState() {
        permissionCoordinator.requestPhoneStatePermission()
    }

    fun openExactAlarmSettings() {
        permissionCoordinator.openExactAlarmPermissionSettings()
    }

    fun openCallingAccountSettings() {
        telecomCoordinator.registerAccount(openSettings = true)
    }
}
