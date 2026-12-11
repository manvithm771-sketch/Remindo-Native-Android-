package com.pixel.callreminderprototype.platform.permission

import android.Manifest
import android.app.Activity
import android.app.AlarmManager
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.telecom.TelecomManager
import androidx.core.content.ContextCompat
import com.pixel.callreminderprototype.features.onboarding.domain.model.OnboardingPermissionStatus
import com.pixel.callreminderprototype.platform.telecom.ReminderTelecomGateway
import com.pixel.callreminderprototype.platform.telecom.TelecomAccountCoordinator

/**
 * Activity-scoped native owner for onboarding runtime permissions and special
 * access settings. No WebView or JavaScript permission bridge is involved.
 */
internal class NativeOnboardingPermissionController(
    private val activity: Activity
) {
    private var notificationResult: (() -> Unit)? = null

    private val telecom by lazy { activity.getSystemService(TelecomManager::class.java) }
    private val accountHandle by lazy { ReminderTelecomGateway.accountHandle(activity) }
    private val telecomCoordinator by lazy {
        TelecomAccountCoordinator(
            activity = activity,
            telecom = requireNotNull(telecom),
            accountHandle = accountHandle
        )
    }

    fun readStatus(): OnboardingPermissionStatus {
        val notificationsGranted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                activity,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        val phoneStateGranted = ContextCompat.checkSelfPermission(
            activity,
            Manifest.permission.READ_PHONE_STATE
        ) == PackageManager.PERMISSION_GRANTED
        val exactAlarmsGranted = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            activity.getSystemService(AlarmManager::class.java)?.canScheduleExactAlarms() == true
        val callingAccountEnabled = telecom?.isIncomingCallPermitted(accountHandle) == true

        return OnboardingPermissionStatus(
            notifications = notificationsGranted,
            exactAlarms = exactAlarmsGranted,
            phoneState = phoneStateGranted,
            callingAccount = callingAccountEnabled
        )
    }

    fun requestNotifications() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            activity.requestPermissions(
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                REQUEST_NOTIFICATIONS
            )
        }
    }

    fun requestNotificationsThen(onResult: () -> Unit) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                activity,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            onResult()
            return
        }

        notificationResult = onResult
        requestNotifications()
    }

    fun onRequestPermissionsResult(requestCode: Int) {
        if (requestCode != REQUEST_NOTIFICATIONS) return
        val callback = notificationResult
        notificationResult = null
        callback?.invoke()
    }

    fun requestPhoneState() {
        activity.requestPermissions(
            arrayOf(Manifest.permission.READ_PHONE_STATE),
            REQUEST_PHONE_STATE
        )
    }

    fun openExactAlarmSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val intent = Intent(
                Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                Uri.parse("package:${activity.packageName}")
            )
            activity.startActivity(intent)
        }
    }

    fun openCallingAccountSettings() {
        telecomCoordinator.registerAccount(openSettings = true)
    }

    private companion object {
        const val REQUEST_NOTIFICATIONS = 7401
        const val REQUEST_PHONE_STATE = 7402
    }
}
