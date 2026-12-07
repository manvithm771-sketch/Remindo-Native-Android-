package com.pixel.callreminderprototype.features.weather.data.local

import android.content.Context
import org.json.JSONObject

/**
 * Owns the existing weather SharedPreferences contract.
 * Preference file and keys remain unchanged for installed-user compatibility.
 */
internal object WeatherSettingsLocalDataSource {
    const val PREFS = "call_reminder_weather"
    const val KEY_CITY = "weather_city"
    const val KEY_LANGUAGE = "weather_language"
    const val KEY_ENABLED = "weather_enabled"

    data class Settings(val city: String, val language: String, val enabled: Boolean) {
        fun toJson(): JSONObject = JSONObject()
            .put("city", city)
            .put("language", language)
            .put("enabled", enabled)
    }

    fun read(context: Context): Settings {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return Settings(
            city = prefs.getString(KEY_CITY, "") ?: "",
            language = prefs.getString(KEY_LANGUAGE, "en") ?: "en",
            enabled = prefs.getBoolean(KEY_ENABLED, false)
        )
    }

    fun save(context: Context, city: String, language: String, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_CITY, city)
            .putString(KEY_LANGUAGE, language)
            .putBoolean(KEY_ENABLED, enabled)
            .apply()
    }
}
