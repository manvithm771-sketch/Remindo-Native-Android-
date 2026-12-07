package com.pixel.callreminderprototype.features.profile.data.repository

import android.content.Context
import com.pixel.callreminderprototype.core.data.local.DurableJsonStore
import com.pixel.callreminderprototype.features.profile.domain.model.UserProfile
import com.pixel.callreminderprototype.features.profile.domain.repository.ProfileRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.util.Locale

/**
 * Local-only profile persistence compatible with the original RemindoX app.
 *
 * The durable JSON document is authoritative. The previous SharedPreferences
 * record is imported once, and only when the durable document does not exist.
 */
class ProfileRepositoryImpl(
    context: Context
) : ProfileRepository {

    private val appContext = context.applicationContext

    override suspend fun getProfile(): UserProfile? = withContext(Dispatchers.IO) {
        migrateLegacyPreferencesIfNeeded()

        val raw = DurableJsonStore.read(appContext, DATA_FILE, "")
        if (raw.isBlank()) return@withContext null

        try {
            val account = JSONObject(raw)
            val name = account.optString(KEY_FIRST_NAME, "").trim()
            val phoneNumber = account.optString(KEY_PHONE_NUMBER, "").trim()
            val email = account.optString(KEY_EMAIL, "").trim().lowercase(Locale.ROOT)
            val city = account.optString(KEY_CITY, "").trim()

            // Match the original account-read contract: city may be blank in
            // a migrated legacy record, but name, phone and email are required.
            if (name.isBlank() || phoneNumber.isBlank() || email.isBlank()) {
                return@withContext null
            }

            UserProfile(
                name = name,
                phoneNumber = phoneNumber,
                email = email,
                city = city,
                createdAt = account.optLong(KEY_CREATED_AT, System.currentTimeMillis())
            )
        } catch (_: Exception) {
            null
        }
    }

    override suspend fun saveProfile(profile: UserProfile) = withContext(Dispatchers.IO) {
        val name = profile.name.trim()
        val phoneNumber = profile.phoneNumber.trim()
        val email = profile.email.trim().lowercase(Locale.ROOT)
        val city = profile.city.trim()

        require(
            name.isNotBlank() &&
                phoneNumber.isNotBlank() &&
                email.isNotBlank() &&
                city.isNotBlank()
        ) {
            "Name, phone number, email and city are required"
        }

        val createdAt = profile.createdAt.takeIf { it > 0L } ?: System.currentTimeMillis()
        val account = JSONObject()
            .put(KEY_FIRST_NAME, name)
            .put(KEY_PHONE_NUMBER, phoneNumber)
            .put(KEY_EMAIL, email)
            .put(KEY_CITY, city)
            .put(KEY_CREATED_AT, createdAt)

        // DurableJsonStore uses AtomicFile, fsync and a serialized access lock.
        DurableJsonStore.write(appContext, DATA_FILE, account.toString())
    }

    private fun migrateLegacyPreferencesIfNeeded() {
        if (DurableJsonStore.exists(appContext, DATA_FILE)) return

        val legacy = appContext.getSharedPreferences(LEGACY_PREFS, Context.MODE_PRIVATE)
        val name = legacy.getString(LEGACY_FIRST_NAME, "").orEmpty().trim()
        val phoneNumber = legacy.getString(LEGACY_PHONE_NUMBER, "").orEmpty().trim()
        val email = legacy.getString(LEGACY_EMAIL, "").orEmpty()
            .trim()
            .lowercase(Locale.ROOT)

        if (name.isBlank() || phoneNumber.isBlank() || email.isBlank()) return

        // The original migration did not have a city field in SharedPreferences.
        // Keep that legacy value empty rather than inventing a city.
        val migrated = JSONObject()
            .put(KEY_FIRST_NAME, name)
            .put(KEY_PHONE_NUMBER, phoneNumber)
            .put(KEY_EMAIL, email)
            .put(KEY_CREATED_AT, legacy.getLong(LEGACY_CREATED_AT, System.currentTimeMillis()))

        DurableJsonStore.write(appContext, DATA_FILE, migrated.toString())
    }

    private companion object {
        const val DATA_FILE = "user-account"

        const val LEGACY_PREFS = "call_reminder_user_account"
        const val LEGACY_FIRST_NAME = "first_name"
        const val LEGACY_PHONE_NUMBER = "phone_number"
        const val LEGACY_EMAIL = "email"
        const val LEGACY_CREATED_AT = "created_at"

        const val KEY_FIRST_NAME = "firstName"
        const val KEY_PHONE_NUMBER = "phoneNumber"
        const val KEY_EMAIL = "email"
        const val KEY_CITY = "city"
        const val KEY_CREATED_AT = "createdAt"
    }
}
