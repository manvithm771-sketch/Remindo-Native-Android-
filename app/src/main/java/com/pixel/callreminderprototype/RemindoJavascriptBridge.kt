package com.pixel.callreminderprototype

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.webkit.JavascriptInterface
import com.pixel.callreminderprototype.features.automation.data.AutomationStore
import com.pixel.callreminderprototype.features.automation.data.AutomationJsonCodec
import com.pixel.callreminderprototype.features.automation.domain.model.AutomationItem
import com.pixel.callreminderprototype.features.profile.data.ProfileRepositoryImpl
import com.pixel.callreminderprototype.features.profile.domain.model.UserProfile
import com.pixel.callreminderprototype.features.reminders.data.ReminderStore
import com.pixel.callreminderprototype.features.reminders.data.ReminderJsonCodec
import com.pixel.callreminderprototype.features.reminders.domain.model.ReminderItem
import com.pixel.callreminderprototype.features.todo.data.TodoStore
import com.pixel.callreminderprototype.features.todo.data.TodoJsonCodec
import com.pixel.callreminderprototype.features.todo.domain.model.TodoItem
import com.pixel.callreminderprototype.features.weather.data.WeatherRepositoryImpl
import com.pixel.callreminderprototype.features.weather.domain.model.WeatherSettings
import com.pixel.callreminderprototype.features.weather.domain.repository.WeatherRepository
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject

internal class RemindoJavascriptBridge(private val activity: MainActivity) {
        private val profileRepository by lazy { ProfileRepositoryImpl(activity.applicationContext) }
        private val weatherRepository: WeatherRepository by lazy {
            WeatherRepositoryImpl(activity.applicationContext)
        }

        @JavascriptInterface
        fun requestCityLocation(): Boolean {
            activity.runOnUiThread {
                val coarse = android.Manifest.permission.ACCESS_COARSE_LOCATION
                val hasLocationPermission =
                    activity.checkSelfPermission(coarse) == android.content.pm.PackageManager.PERMISSION_GRANTED
                if (hasLocationPermission) {
                    activity.fetchCurrentCity()
                } else {
                    activity.waitingForCityPermission = true
                    activity.requestPermissions(arrayOf(coarse), 915)
                }
            }
            return true
        }


        @JavascriptInterface
        fun setStatusBarBackground(colorHex: String) {
            val value = colorHex.trim()
            if (!Regex("^#[0-9A-Fa-f]{6}$").matches(value)) return
            val color = try { android.graphics.Color.parseColor(value) } catch (_: Exception) { return }
            activity.applyStatusBarBackground(color)
        }

        @JavascriptInterface
        fun getRequiredPermissionStatus(): String = activity.permissionCoordinator.getRequiredPermissionStatus()

        @JavascriptInterface
        fun requestNotificationPermission(): Boolean = activity.permissionCoordinator.requestNotificationPermission()

        @JavascriptInterface
        fun requestPhoneStatePermission(): Boolean = activity.permissionCoordinator.requestPhoneStatePermission()

        @JavascriptInterface
        fun openExactAlarmPermissionSettings(): Boolean = activity.permissionCoordinator.openExactAlarmPermissionSettings()

        @JavascriptInterface
        fun openCallingAccountSetup(): Boolean {
            activity.runOnUiThread { activity.registerAccount(openSettings = true) }
            return true
        }

        @JavascriptInterface
        fun getInstallIdentity(): String {
            val identity = InstallIdentity.get(activity)
            return JSONObject()
                .put("installationId", identity.installationId)
                .put("firstInstalledAt", identity.firstInstalledAt)
                .put("appVersion", identity.appVersion)
                .put("storageScope", "this-device-installation")
                .toString()
        }

        @JavascriptInterface
        fun getReminders(): String = ReminderJsonCodec.encodeArray(ReminderStore.all(activity))

        @JavascriptInterface
        fun replaceReminders(raw: String): String {
            return try {
                val old = ReminderStore.all(activity)
                val next = ReminderJsonCodec.decodeArrayStrict(raw)
                ReminderStore.saveAll(activity, next)
                old.filter { previous -> next.none { it.id == previous.id && it.enabled } }
                    .forEach { ReminderStore.cancel(activity, it.id) }
                next.filter { it.enabled }.forEach { ReminderStore.schedule(activity, it) }
                getReminders()
            } catch (error: Exception) {
                JSONObject().put("error", error.message ?: "Unable to save reminders").toString()
            }
        }

        @JavascriptInterface
        fun getTodos(): String = TodoJsonCodec.encodeArray(TodoStore.all(activity))

        @JavascriptInterface
        fun replaceTodos(raw: String): String {
            return try {
                val normalized = TodoJsonCodec.decodeArrayStrict(raw).filter { item ->
                    item.id.isNotBlank() && item.title.isNotBlank()
                }.map { it.copy(id = it.id.trim(), title = it.title.trim()) }
                TodoStore.saveAll(activity, normalized)
                getTodos()
            } catch (error: Exception) {
                JSONObject().put("error", error.message ?: "Unable to save tasks").toString()
            }
        }

        @JavascriptInterface
        fun getAutomations(): String = AutomationJsonCodec.encodeArray(AutomationStore.all(activity))

        @JavascriptInterface
        fun replaceAutomations(raw: String): String {
            return try {
                val old = AutomationStore.all(activity)
                val next = AutomationJsonCodec.decodeArrayStrict(raw)
                old.forEach { previous ->
                    if (next.none { it.id == previous.id }) AutomationStore.delete(activity, previous.id)
                }
                next.forEach { AutomationStore.save(activity, it) }
                getAutomations()
            } catch (error: Exception) {
                JSONObject().put("error", error.message ?: "Unable to save automations").toString()
            }
        }

        @JavascriptInterface
        fun getWeatherSettings(): String {
            return try {
                runBlocking { weatherRepository.getSettings() }.toBridgeJson()
            } catch (_: Exception) {
                JSONObject().put("error", "Unable to read weather settings").toString()
            }
        }

        @JavascriptInterface
        fun saveWeatherSettings(raw: String): String {
            return try {
                val input = JSONObject(raw)
                val settings = WeatherSettings(
                    city = input.optString("city", "").trim(),
                    language = input.optString("language", "en"),
                    enabled = input.optBoolean("enabled", false)
                )
                runBlocking { weatherRepository.saveSettings(settings) }
                getWeatherSettings()
            } catch (error: Exception) {
                JSONObject().put("error", error.message ?: "Unable to save weather settings").toString()
            }
        }

        @SuppressLint("MissingPermission")
        @JavascriptInterface
        fun isCallingAccountEnabled(): Boolean {
            return try {
                activity.telecom.callCapablePhoneAccounts.contains(activity.accountHandle)
            } catch (_: SecurityException) {
                // Some Android builds restrict this Telecom status query.
                // Treat unavailable Telecom status as not enabled.
                false
            } catch (_: Exception) {
                false
            }
        }

        @JavascriptInterface
        fun speakText(text: String, rate: Float, pitch: Float, utteranceId: String): Boolean =
            activity.webSpeechCoordinator.speakText(text, rate, pitch, utteranceId)

        @JavascriptInterface
        fun stopSpeech() = activity.webSpeechCoordinator.stop()

        @JavascriptInterface
        fun requestIncomingCall(title: String, spokenMessage: String): Boolean =
            activity.requestReminderCall(title, spokenMessage)

        @JavascriptInterface
        fun testWeatherCall(city: String): Boolean {
            val trimmed = city.trim()
            if (trimmed.isBlank()) return false
            WeatherAlarmReceiver.fetchAndCall(activity, trimmed, "en")
            return true
        }

        @JavascriptInterface
        fun getUserAccount(): String {
            return try {
                val profile = runBlocking { profileRepository.getProfile() } ?: return ""
                profile.toBridgeJson()
            } catch (_: Exception) {
                ""
            }
        }

        @JavascriptInterface
        fun saveUserAccount(raw: String): String {
            return try {
                val input = JSONObject(raw)
                val profile = UserProfile(
                    name = input.optString("firstName", ""),
                    phoneNumber = input.optString("phoneNumber", ""),
                    email = input.optString("email", ""),
                    city = input.optString("city", ""),
                    createdAt = input.optLong("createdAt", 0L)
                )
                runBlocking { profileRepository.saveProfile(profile) }
                getUserAccount().also { saved ->
                    require(saved.isNotBlank()) { "Unable to read the saved account" }
                }
            } catch (error: Exception) {
                JSONObject().put("error", error.message ?: "Unable to save user account").toString()
            }
        }

        private fun WeatherSettings.toBridgeJson(): String = JSONObject()
            .put("city", city)
            .put("language", language)
            .put("enabled", enabled)
            .toString()

        private fun UserProfile.toBridgeJson(): String = JSONObject()
            .put("firstName", name)
            .put("phoneNumber", phoneNumber)
            .put("email", email)
            .put("city", city)
            .put("createdAt", createdAt)
            .toString()
}
