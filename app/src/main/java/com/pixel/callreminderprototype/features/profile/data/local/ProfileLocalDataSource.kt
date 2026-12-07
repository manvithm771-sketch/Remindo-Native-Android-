package com.pixel.callreminderprototype.features.profile.data.local

import android.content.Context
import com.pixel.callreminderprototype.core.data.local.DurableJsonStore
import com.pixel.callreminderprototype.features.profile.data.mapper.ProfileJsonCodec
import java.util.Locale

/** Handles durable profile I/O and one-time import from the previous SharedPreferences schema. */
internal class ProfileLocalDataSource(context: Context) {
    private val appContext = context.applicationContext

    fun readProfileDocument(): String =
        DurableJsonStore.read(appContext, DATA_FILE, "")

    fun writeProfileDocument(raw: String) {
        DurableJsonStore.write(appContext, DATA_FILE, raw)
    }

    fun migrateLegacyPreferencesIfNeeded() {
        if (DurableJsonStore.exists(appContext, DATA_FILE)) return

        val legacy = appContext.getSharedPreferences(LEGACY_PREFS, Context.MODE_PRIVATE)
        val name = legacy.getString(LEGACY_FIRST_NAME, "").orEmpty().trim()
        val phoneNumber = legacy.getString(LEGACY_PHONE_NUMBER, "").orEmpty().trim()
        val email = legacy.getString(LEGACY_EMAIL, "").orEmpty()
            .trim()
            .lowercase(Locale.ROOT)

        if (name.isBlank() || phoneNumber.isBlank() || email.isBlank()) return

        val createdAt = legacy.getLong(LEGACY_CREATED_AT, System.currentTimeMillis())
        writeProfileDocument(ProfileJsonCodec.encodeLegacy(name, phoneNumber, email, createdAt))
    }

    private companion object {
        const val DATA_FILE = "user-account"
        const val LEGACY_PREFS = "call_reminder_user_account"
        const val LEGACY_FIRST_NAME = "first_name"
        const val LEGACY_PHONE_NUMBER = "phone_number"
        const val LEGACY_EMAIL = "email"
        const val LEGACY_CREATED_AT = "created_at"
    }
}
