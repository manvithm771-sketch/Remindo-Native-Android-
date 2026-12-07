package com.pixel.callreminderprototype.features.profile.data.mapper

import com.pixel.callreminderprototype.features.profile.domain.model.UserProfile
import org.json.JSONObject
import java.util.Locale

/** Owns the durable JSON schema for profile records and legacy migration payloads. */
internal object ProfileJsonCodec {
    private const val KEY_FIRST_NAME = "firstName"
    private const val KEY_PHONE_NUMBER = "phoneNumber"
    private const val KEY_EMAIL = "email"
    private const val KEY_CITY = "city"
    private const val KEY_CREATED_AT = "createdAt"

    fun decode(raw: String): UserProfile? {
        if (raw.isBlank()) return null
        return try {
            val account = JSONObject(raw)
            val name = account.optString(KEY_FIRST_NAME, "").trim()
            val phoneNumber = account.optString(KEY_PHONE_NUMBER, "").trim()
            val email = account.optString(KEY_EMAIL, "").trim().lowercase(Locale.ROOT)
            val city = account.optString(KEY_CITY, "").trim()
            if (name.isBlank() || phoneNumber.isBlank() || email.isBlank()) return null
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

    fun encode(profile: UserProfile): String = JSONObject()
        .put(KEY_FIRST_NAME, profile.name.trim())
        .put(KEY_PHONE_NUMBER, profile.phoneNumber.trim())
        .put(KEY_EMAIL, profile.email.trim().lowercase(Locale.ROOT))
        .put(KEY_CITY, profile.city.trim())
        .put(KEY_CREATED_AT, profile.createdAt.takeIf { it > 0L } ?: System.currentTimeMillis())
        .toString()

    fun encodeLegacy(name: String, phoneNumber: String, email: String, createdAt: Long): String =
        JSONObject()
            .put(KEY_FIRST_NAME, name)
            .put(KEY_PHONE_NUMBER, phoneNumber)
            .put(KEY_EMAIL, email)
            .put(KEY_CREATED_AT, createdAt)
            .toString()
}
