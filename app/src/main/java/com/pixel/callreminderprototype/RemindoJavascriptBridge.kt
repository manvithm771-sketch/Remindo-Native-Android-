package com.pixel.callreminderprototype

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.webkit.JavascriptInterface
import androidx.core.view.WindowInsetsControllerCompat
import com.pixel.callreminderprototype.data.local.DurableJsonStore
import com.pixel.callreminderprototype.features.automation.data.AutomationStore
import com.pixel.callreminderprototype.features.automation.domain.model.AutomationItem
import com.pixel.callreminderprototype.features.reminders.data.ReminderStore
import com.pixel.callreminderprototype.features.reminders.domain.model.ReminderItem
import com.pixel.callreminderprototype.features.todo.data.TodoStore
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
            activity.runOnUiThread {
                if (::activity.rootLayout.isInitialized) activity.rootLayout.setBackgroundColor(color)
                activity.window.statusBarColor = color
                WindowInsetsControllerCompat(window, activity.window.decorView).isAppearanceLightStatusBars =
                    android.graphics.Color.luminance(color) > 0.5f
            }
        }

        private val activity.permissionCoordinator by lazy {
            PermissionCoordinator(activity, telecom, activity.accountHandle) { activity.notifyPermissionStatusChanged() }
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
        fun getReminders(): String = JSONArray().also { array ->
            ReminderStore.all(activity).forEach { item ->
                array.put(JSONObject().apply {
                    put("id", item.id); put("title", item.title); put("timeMillis", item.timeMillis)
                    if (item.startAt != null) put("startAt", item.startAt)
                    put("language", item.language); put("repeat", item.repeat); put("enabled", item.enabled)
                    put("description", item.description)
                    if (item.completedOccurrenceAt != null) put("completedOccurrenceAt", item.completedOccurrenceAt)
                    put("hiddenFromHome", item.hiddenFromHome)
                })
            }
        }.toString()

        @JavascriptInterface
        fun replaceReminders(raw: String): String {
            return try {
                val old = ReminderStore.all(activity)
                val parsed = JSONArray(raw)
                val next = mutableListOf<ReminderItem>()
                for (i in 0 until parsed.length()) {
                    val o = parsed.getJSONObject(i)
                    next.add(ReminderItem(
                        id = o.optString("id"),
                        title = o.optString("title"),
                        timeMillis = o.optLong("timeMillis"),
                        language = o.optString("language", "en"),
                        repeat = o.optString("repeat", "None"),
                        enabled = o.optBoolean("enabled", true),
                        description = o.optString("description", ""),
                        completedOccurrenceAt = if (o.has("completedOccurrenceAt") && !o.isNull("completedOccurrenceAt")) o.optLong("completedOccurrenceAt") else null,
                        hiddenFromHome = o.optBoolean("hiddenFromHome", false),
                        startAt = if (o.has("startAt") && !o.isNull("startAt")) o.optLong("startAt") else null
                    ))
                }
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
        fun getTodos(): String = JSONArray().also { array ->
            TodoStore.all(activity).forEach { item ->
                array.put(JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("completed", item.completed)
                    put("createdAt", item.createdAt)
                    if (item.dueAt != null) put("dueAt", item.dueAt)
                    put("missed", item.missed)
                })
            }
        }.toString()

        @JavascriptInterface
        fun replaceTodos(raw: String): String {
            return try {
                val parsed = JSONArray(raw)
                val normalized = mutableListOf<TodoItem>()
                for (i in 0 until parsed.length()) {
                    val item = parsed.getJSONObject(i)
                    val id = item.optString("id").trim()
                    val title = item.optString("title").trim()
                    if (id.isNotBlank() && title.isNotBlank()) {
                        normalized.add(
                            TodoItem(
                                id = id,
                                title = title,
                                completed = item.optBoolean("completed", false),
                                createdAt = item.optLong("createdAt", System.currentTimeMillis()),
                                dueAt = if (item.has("dueAt") && !item.isNull("dueAt")) item.optLong("dueAt") else null,
                                missed = item.optBoolean("missed", false)
                            )
                        )
                    }
                }
                TodoStore.saveAll(activity, normalized)
                getTodos()
            } catch (error: Exception) {
                JSONObject().put("error", error.message ?: "Unable to save tasks").toString()
            }
        }

        @JavascriptInterface
        fun getAutomations(): String = JSONArray().also { array ->
            AutomationStore.all(activity).forEach { item ->
                array.put(JSONObject().apply {
                    put("id", item.id); put("type", item.type); put("title", item.title)
                    put("city", item.city); put("hour", item.hour); put("minute", item.minute)
                    put("language", item.language); put("enabled", item.enabled)
                    put("category", item.category); put("subtitle", item.subtitle)
                    put("mealTiming", item.mealTiming)
                    put("days", JSONArray(item.days))
                    if (item.startAt != null) put("startAt", item.startAt)
                })
            }
        }.toString()

        @JavascriptInterface
        fun replaceAutomations(raw: String): String {
            return try {
                val old = AutomationStore.all(activity)
                val parsed = JSONArray(raw)
                val next = mutableListOf<AutomationItem>()
                for (i in 0 until parsed.length()) {
                    val o = parsed.getJSONObject(i)
                    val days = mutableListOf<Int>()
                    val dayArray = o.optJSONArray("days")
                    if (dayArray != null) for (j in 0 until dayArray.length()) {
                        val day = dayArray.optInt(j, -1)
                        if (day in 0..6 && day !in days) days.add(day)
                    }
                    next.add(AutomationItem(
                        id = o.optString("id"), type = o.optString("type", AutomationStore.TYPE_REMINDER),
                        title = o.optString("title"), city = o.optString("city"),
                        hour = o.optInt("hour", 8).coerceIn(0, 23),
                        minute = o.optInt("minute", 0).coerceIn(0, 59),
                        language = o.optString("language", "en"), enabled = o.optBoolean("enabled", true),
                        category = o.optString("category", "auto"),
                        subtitle = o.optString("subtitle", ""),
                        mealTiming = o.optString("mealTiming", ""),
                        days = days,
                        startAt = if (o.has("startAt") && !o.isNull("startAt")) o.optLong("startAt") else null
                    ))
                }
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
