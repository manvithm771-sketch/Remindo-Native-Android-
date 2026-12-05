package com.pixel.callreminderprototype.platform.permission

import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.ContextWrapper
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import com.pixel.callreminderprototype.ReminderConnectionService
import com.pixel.callreminderprototype.platform.telecom.TelecomAccountCoordinator
import com.pixel.callreminderprototype.features.onboarding.domain.model.OnboardingPermissionStatus
import org.json.JSONObject

/**
 * Activity-scoped adapter for the existing Remindo permission and Telecom flows.
 * It deliberately reuses the same permission request codes, account handle and
 * Android Settings intents as the production WebView implementation.
 */
internal class NativeOnboardingPermissionController(
    private val activity: Activity
) {
    private val telecom = activity.getSystemService(TelecomManager::class.java)
    private val accountHandle = PhoneAccountHandle(
        ComponentName(activity, ReminderConnectionService::class.java),
        "call_reminder_managed_account"
    )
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

    fun readStatus(): OnboardingPermissionStatus {
        val status = JSONObject(permissionCoordinator.getRequiredPermissionStatus())
        return OnboardingPermissionStatus(
            notifications = status.optBoolean("notifications", false),
            exactAlarms = status.optBoolean("exactAlarms", false),
            phoneState = status.optBoolean("phoneState", false),
            callingAccount = status.optBoolean("callingAccount", false)
        )
    }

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

    companion object {
        fun findActivity(context: Context): Activity? {
            var current: Context = context
            while (current is ContextWrapper) {
                if (current is Activity) return current
                current = current.baseContext
            }
            return current as? Activity
        }
    }
}
