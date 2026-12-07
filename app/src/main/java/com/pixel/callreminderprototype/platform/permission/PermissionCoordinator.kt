package com.pixel.callreminderprototype.platform.permission

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import android.util.Log
import android.widget.Toast
import org.json.JSONObject
import com.pixel.callreminderprototype.features.onboarding.domain.model.OnboardingPermissionStatus

/** Owns runtime permission status, permission prompts and related Settings navigation. */
internal class PermissionCoordinator(
    private val activity: Activity,
    private val telecom: TelecomManager,
    private val accountHandle: PhoneAccountHandle,
    private val onPermissionStatusChanged: () -> Unit
) {
    @SuppressLint("MissingPermission")
    fun readRequiredPermissionStatus(): OnboardingPermissionStatus {
        val phoneStateGranted = Build.VERSION.SDK_INT < 23 ||
            activity.checkSelfPermission(Manifest.permission.READ_PHONE_STATE) == android.content.pm.PackageManager.PERMISSION_GRANTED
        val notificationsGranted = Build.VERSION.SDK_INT < 33 ||
            activity.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED
        val exactAlarmsGranted = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            (activity.getSystemService(android.app.AlarmManager::class.java)?.canScheduleExactAlarms() == true)
        // Query the enabled account list only after READ_PHONE_STATE is granted.
        val callingAccountEnabled = if (!phoneStateGranted) false else try {
            telecom.callCapablePhoneAccounts.contains(accountHandle)
        } catch (_: SecurityException) {
            false
        } catch (_: Exception) {
            false
        }
        return OnboardingPermissionStatus(
            notifications = notificationsGranted,
            exactAlarms = exactAlarmsGranted,
            phoneState = phoneStateGranted,
            callingAccount = callingAccountEnabled
        )
    }

    fun getRequiredPermissionStatus(): String {
        val status = readRequiredPermissionStatus()
        return JSONObject()
            .put("notifications", status.notifications)
            .put("exactAlarms", status.exactAlarms)
            .put("phoneState", status.phoneState)
            .put("callingAccount", status.callingAccount)
            .toString()
    }

    fun requestNotificationPermission(): Boolean {
        activity.runOnUiThread {
            if (Build.VERSION.SDK_INT < 33 ||
                activity.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                onPermissionStatusChanged()
                return@runOnUiThread
            }
            val prefs = activity.getSharedPreferences("remindo_permission_setup", Activity.MODE_PRIVATE)
            if (!prefs.getBoolean("notification_prompt_attempted", false)) {
                prefs.edit().putBoolean("notification_prompt_attempted", true).apply()
                activity.requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 913)
            } else {
                try {
                    activity.startActivity(
                        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                            .putExtra(Settings.EXTRA_APP_PACKAGE, activity.packageName)
                    )
                } catch (_: Exception) {
                    openApplicationSettings()
                }
            }
        }
        return true
    }

    fun requestPhoneStatePermission(): Boolean {
        activity.runOnUiThread {
            if (Build.VERSION.SDK_INT < 23 ||
                activity.checkSelfPermission(Manifest.permission.READ_PHONE_STATE) == android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                onPermissionStatusChanged()
            } else {
                activity.requestPermissions(arrayOf(Manifest.permission.READ_PHONE_STATE), 914)
            }
        }
        return true
    }

    fun openExactAlarmPermissionSettings(): Boolean {
        activity.runOnUiThread {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                onPermissionStatusChanged()
                return@runOnUiThread
            }
            try {
                activity.startActivity(
                    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${activity.packageName}"))
                )
            } catch (_: Exception) {
                openApplicationSettings()
            }
        }
        return true
    }

    private fun openApplicationSettings() {
        try {
            activity.startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${activity.packageName}"))
            )
        } catch (error: Exception) {
            Log.e("RemindoPermissions", "Could not open app settings", error)
        }
    }
}
