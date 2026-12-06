package com.pixel.callreminderprototype.platform.telecom

import android.app.Activity
import android.content.Intent
import android.telecom.PhoneAccount
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import android.widget.Toast

/** Owns registration of Remindo's managed calling account and outgoing incoming-call requests. */
internal class TelecomAccountCoordinator(
    private val activity: Activity,
    private val telecom: TelecomManager,
    private val accountHandle: PhoneAccountHandle
) {
    fun registerAccount(openSettings: Boolean) {
        try {
            val account = PhoneAccount.builder(accountHandle, "Call Reminder - Reminder Alerts")
                .setCapabilities(PhoneAccount.CAPABILITY_CALL_PROVIDER)
                .build()
            telecom.registerPhoneAccount(account)
            if (openSettings) openCallingAccountsSettings()
        } catch (error: Exception) {
            Toast.makeText(activity, "Calling account setup error: ${error.message}", Toast.LENGTH_LONG).show()
        }
    }

    fun openCallingAccountsSettings() {
        try {
            activity.startActivity(Intent(TelecomManager.ACTION_CHANGE_PHONE_ACCOUNTS))
        } catch (_: Exception) {
            Toast.makeText(activity, "Open Phone settings and find Calling Accounts.", Toast.LENGTH_LONG).show()
        }
    }

    fun requestReminderCall(
        title: String,
        message: String,
        reminderId: String,
        occurrenceTimeMillis: Long
    ): Boolean {
        return try {
            val extras = ReminderCallContract.createExtras(
                title = title.ifBlank { "Reminder" },
                speechLanguage = "en",
                spokenMessage = message,
                reminderId = reminderId.takeIf { it.isNotBlank() },
                occurrenceTimeMillis = occurrenceTimeMillis.takeIf { it > 0L }
            )
            telecom.addNewIncomingCall(accountHandle, extras)
            true
        } catch (error: Exception) {
            activity.runOnUiThread {
                Toast.makeText(activity, "Could not start reminder call: ${error.message}", Toast.LENGTH_LONG).show()
            }
            false
        }
    }
}
