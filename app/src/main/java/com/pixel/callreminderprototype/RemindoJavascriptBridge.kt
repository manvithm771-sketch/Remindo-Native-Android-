package com.pixel.callreminderprototype

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.webkit.JavascriptInterface
import com.pixel.callreminderprototype.data.local.DurableJsonStore
import com.pixel.callreminderprototype.features.automation.data.AutomationStore
import com.pixel.callreminderprototype.features.automation.data.AutomationJsonCodec
import com.pixel.callreminderprototype.features.automation.domain.model.AutomationItem
import com.pixel.callreminderprototype.features.reminders.data.ReminderStore
import com.pixel.callreminderprototype.features.reminders.data.ReminderJsonCodec
import com.pixel.callreminderprototype.features.reminders.domain.model.ReminderItem
import com.pixel.callreminderprototype.features.todo.data.TodoStore
import com.pixel.callreminderprototype.features.todo.data.TodoJsonCodec
import com.pixel.callreminderprototype.features.todo.domain.model.TodoItem
import com.pixel.callreminderprototype.features.weather.data.WeatherSettingsStore
import com.pixel.callreminderprototype.platform.alarm.WeatherAlarmScheduler
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

internal class RemindoJavascriptBridge(private val activity: MainActivity) {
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
        @JavascriptInterface
        fun getTodos(): String = TodoJsonCodec.encodeArray(TodoStore.all(activity))

        @JavascriptInterface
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
        @JavascriptInterface
        fun getAutomations(): String = AutomationJsonCodec.encodeArray(AutomationStore.all(activity))

        @JavascriptInterface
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
        @JavascriptInterface
        fun getWeatherSettings(): String = WeatherSettingsStore.read(activity).toJson().toString()

        @JavascriptInterface
        fun saveWeatherSettings(raw: String): String {
            return try {
                val o = JSONObject(raw)
                val city = o.optString("city", "").trim()
                val language = o.optString("language", "en")
                val enabled = o.optBoolean("enabled", false)
                WeatherSettingsStore.save(activity, city, language, enabled)
                if (enabled && city.isNotBlank()) WeatherAlarmScheduler.scheduleNext(activity)
                else WeatherAlarmScheduler.cancelScheduled(activity)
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
            // Migrate the previous SharedPreferences account exactly once.
            if (!DurableJsonStore.exists(activity, "user-account")) {
                val legacy = activity.getSharedPreferences("call_reminder_user_account", Activity.MODE_PRIVATE)
                val firstName = legacy.getString("first_name", "") ?: ""
                val phoneNumber = legacy.getString("phone_number", "") ?: ""
                val email = legacy.getString("email", "") ?: ""
                if (firstName.isNotBlank() && phoneNumber.isNotBlank() && email.isNotBlank()) {
                    val migrated = JSONObject()
                        .put("firstName", firstName.trim())
                        .put("phoneNumber", phoneNumber.trim())
                        .put("email", email.trim().lowercase(Locale.ROOT))
                        .put("createdAt", legacy.getLong("created_at", System.currentTimeMillis()))
                    DurableJsonStore.write(activity, "user-account", migrated.toString())
                }
            }

            val raw = DurableJsonStore.read(activity, "user-account", "")
            if (raw.isBlank()) return ""
            return try {
                val account = JSONObject(raw)
                val firstName = account.optString("firstName", "").trim()
                val phoneNumber = account.optString("phoneNumber", "").trim()
                val email = account.optString("email", "").trim().lowercase(Locale.ROOT)
                val city = account.optString("city", "").trim()
                if (firstName.isBlank() || phoneNumber.isBlank() || email.isBlank()) return ""
                JSONObject()
                    .put("firstName", firstName)
                    .put("phoneNumber", phoneNumber)
                    .put("email", email)
                    .put("city", city)
                    .put("createdAt", account.optLong("createdAt", System.currentTimeMillis()))
                    .toString()
            } catch (_: Exception) {
                ""
            }
        }

        @JavascriptInterface
        fun saveUserAccount(raw: String): String {
            return try {
                val o = JSONObject(raw)
                val firstName = o.optString("firstName", "").trim()
                val phoneNumber = o.optString("phoneNumber", "").trim()
                val email = o.optString("email", "").trim().lowercase(Locale.ROOT)
                val city = o.optString("city", "").trim()
                require(firstName.isNotBlank() && phoneNumber.isNotBlank() && email.isNotBlank() && city.isNotBlank()) {
                    "Name, phone number, email and city are required"
                }
                val createdAt = o.optLong("createdAt", System.currentTimeMillis())
                val account = JSONObject()
                    .put("firstName", firstName)
                    .put("phoneNumber", phoneNumber)
                    .put("email", email)
                    .put("city", city)
                    .put("createdAt", createdAt)
                // AtomicFile + fsync: do not report account creation until committed.
                DurableJsonStore.write(activity, "user-account", account.toString())
                getUserAccount()
            } catch (error: Exception) {
                JSONObject().put("error", error.message ?: "Unable to save user account").toString()
            }
        }
    }
