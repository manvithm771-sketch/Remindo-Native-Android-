package com.pixel.callreminderprototype.platform.telecom

import android.content.ComponentName
import android.content.Context
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import android.util.Log

/**
 * Single native boundary for Remindo's managed PhoneAccount identity and
 * incoming-call submission. Reminder, automation and weather alarm producers
 * must use this gateway rather than constructing Telecom identities themselves.
 */
internal object ReminderTelecomGateway {
    const val PHONE_ACCOUNT_ID = "call_reminder_managed_account"
    const val PHONE_ACCOUNT_LABEL = "Call Reminder - Reminder Alerts"
    private const val TAG = "ReminderTelecomGateway"

    fun accountHandle(context: Context): PhoneAccountHandle =
        PhoneAccountHandle(
            ComponentName(context, com.pixel.callreminderprototype.ReminderConnectionService::class.java),
            PHONE_ACCOUNT_ID
        )

    fun requestIncomingCall(
        context: Context,
        title: String,
        callerName: String? = null,
        spokenMessage: String? = null,
        reminderId: String? = null,
        occurrenceTimeMillis: Long? = null,
        speechLanguage: String = "en"
    ): Boolean {
        val payload = ReminderCallPayloadPolicy.create(
            title = title,
            callerName = callerName,
            speechLanguage = speechLanguage,
            spokenMessage = spokenMessage,
            reminderId = reminderId,
            occurrenceTimeMillis = occurrenceTimeMillis
        )
        val extras = ReminderCallContract.createExtras(
            title = payload.title,
            callerName = payload.callerName,
            speechLanguage = payload.speechLanguage,
            spokenMessage = payload.spokenMessage,
            reminderId = payload.reminderId,
            occurrenceTimeMillis = payload.occurrenceTimeMillis
        )
        return try {
            val telecom = context.getSystemService(TelecomManager::class.java)
                ?: return false
            telecom.addNewIncomingCall(accountHandle(context), extras)
            true
        } catch (error: Exception) {
            Log.e(TAG, "Android Telecom rejected the incoming reminder call request", error)
            false
        }
    }
}
