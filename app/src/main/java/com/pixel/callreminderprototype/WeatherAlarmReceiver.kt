package com.pixel.callreminderprototype

import com.pixel.callreminderprototype.platform.alarm.WeatherAlarmScheduler
import com.pixel.callreminderprototype.platform.telecom.ReminderCallContract
import com.pixel.callreminderprototype.features.weather.domain.model.DetailedWeather
import com.pixel.callreminderprototype.features.weather.domain.model.HourlyWeatherSlot
import com.pixel.callreminderprototype.features.weather.data.remote.OpenMeteoWeatherDataSource
import com.pixel.callreminderprototype.features.weather.domain.WeatherReportPolicy

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import android.util.Log
import org.json.JSONObject

/**
 * Fetches a forecast for the city explicitly entered by the user.
 * No device location is read. The report is delivered only through the
 * app's existing Android Telecom reminder-call connection.
 */
class WeatherAlarmReceiver : BroadcastReceiver() {
    companion object {
        const val PREFS = "call_reminder_weather"
        const val KEY_CITY = "weather_city"
        const val KEY_LANGUAGE = "weather_language"
        const val KEY_ENABLED = "weather_enabled"
        private const val TAG = "WeatherBriefing"

        fun fetchAndCall(context: Context, city: String, language: String, pendingResult: PendingResult? = null) {
            Thread {
                try {
                    val report = buildReport(city)
                    val handle = PhoneAccountHandle(
                        ComponentName(context, ReminderConnectionService::class.java),
                        "call_reminder_managed_account"
                    )
                    val extras = ReminderCallContract.createExtras(
                        title = "Weather",
                        callerName = "Weather",
                        speechLanguage = "en",
                        spokenMessage = report
                    )
                    ReminderNotification.show(
                        context,
                        "Weather update",
                        "Your weather update is ready. Answer the reminder call to hear it.",
                        "weather:${System.currentTimeMillis()}"
                    )
                    context.getSystemService(TelecomManager::class.java)
                        .addNewIncomingCall(handle, extras)
                    Log.i(TAG, "Weather reminder call requested for $city")
                } catch (error: Exception) {
                    Log.e(TAG, "Could not fetch or deliver weather for $city", error)
                } finally {
                    pendingResult?.finish()
                }
            }.start()
        }

        private fun buildReport(city: String): String {
            val forecast = OpenMeteoWeatherDataSource.fetchForecast(city, forecastDays = 1, includeHourly = false)
            return WeatherReportPolicy.buildSpokenReport(forecast.city, forecast.forecast)
        }

        private fun WeatherReportPolicy.format12Hour(isoLocal: String): String {
            val timePart = isoLocal.substringAfter("T", "")
            val parts = timePart.split(":")
            val h24 = parts.getOrNull(0)?.toIntOrNull() ?: return timePart
            val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
            val period = if (h24 >= 12) "PM" else "AM"
            val h12 = if (h24 % 12 == 0) 12 else h24 % 12
            return String.format("%d:%02d %s", h12, m, period)
        }

        private fun WeatherReportPolicy.toLocalMinutesKey(isoLocal: String): Long {
            val datePart = isoLocal.substringBefore("T", "")
            val timePart = isoLocal.substringAfter("T", "")
            if (datePart.isBlank() || timePart.isBlank()) return 0L
            val dParts = datePart.split("-")
            val tParts = timePart.split(":")
            val cal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
                set(
                    dParts.getOrNull(0)?.toIntOrNull() ?: 2026,
                    (dParts.getOrNull(1)?.toIntOrNull() ?: 1) - 1,
                    dParts.getOrNull(2)?.toIntOrNull() ?: 1,
                    tParts.getOrNull(0)?.toIntOrNull() ?: 0,
                    tParts.getOrNull(1)?.toIntOrNull() ?: 0,
                    0
                )
                set(Calendar.MILLISECOND, 0)
            }
            return cal.timeInMillis / 60000L
        }

        private fun WeatherReportPolicy.buildHourlySummary(codes: List<Int>, lowC: Int): String {
            val upcoming = codes.take(6)
            val lead = when {
                upcoming.any { it >= 95 } -> "Thunderstorms likely early."
                upcoming.any { it in 51..67 || it in 80..82 } -> "Rain showers likely early."
                upcoming.any { it in 71..77 } -> "Snowfall expected early."
                upcoming.any { it == 45 || it == 48 } -> "Foggy conditions expected."
                upcoming.any { it == 3 } -> "Mostly cloudy skies."
                upcoming.any { it == 1 || it == 2 } -> "Partly cloudy skies."
                else -> "Clear skies expected."
            }
            return "$lead Low ${l"current")
            val daily = forecastJson.getJSONObject("daily")
            val high = kotlin.math.round(daily.getJSONArray("temperature_2m_max").optDouble(0)).toInt()
            val low = kotlin.math.round(daily.getJSONArray("temperature_2m_min").optDouble(0)).toInt()
            val rain = daily.getJSONArray("precipitation_probability_max").optInt(0)
            val sunrise = daily.getJSONArray("sunrise").optString(0).takeLast(5).ifBlank { "--:--" }
            val sunset")
            val hTimes = hourlyObj?.optJSONArray("time")
            val hTemps = hourlyObj?.optJSONArray("temperature_2m")
            val hCodes = hourlyObj?.optJSONArray("weather_code")

            val rawSlots = mutableListOf<Pair<Long, HourlyWeatherSlot>>()
            val pickedCodes = mutableListOf<Int>()

            if (hTimes != null) {
                for (i in 0 until hTimes.length()) {
                    val tStr = hTimes.optString(i)
                    val tMin = toLocalMinutesKey(tStr)
                    if (nowMin > 0L && tMin < nowMin - 30L) continue
                    if (pickedCodes.size >= 24) break
                    val code = hCodes?.optInt(i, currentCode) ?: currentCode
                    val hourNum = tStr.substringAfter("T", "12").substringBefore(":").toIntOrNull() ?: 12
                    val hTemp = kotlin.math.round(hTemps?.optDouble(i, temp.toDouble()) ?: temp.toDouble(set")
                if (srArr != null) {
                    for (i in 0 until srArr.length()) {
                        val sr = srArr.optString(i)
                        val m = toLocalMinutesKey(sr)
                        if (m in minW..maxW) {
                            rawSlots.add(m to HourlyWeatherSlot(format12Hour(sr), "sunrise", 0, null, false))
                        }
                    }
                }
                if (ssArr != null) {
                    for (i in 0 until ssArr.length()) {
                        val ss = ssArr.optString(i)
                        val m = toLocalMinutesKey(ss)
                        if (m in minW..maxW) {
                            rawSlots.add(m to HourlyWeatherSlot(format12Hour(ss), "sunset", 0, null, false))
                        }
                    }
                }
            }

            rawSlots.sortBy { it.first }
            val hourlySlots = rawSlots.map { it.second }
            val summary = buildHourlySummary(if (pickedCodes.isNotEmpty()) pickedCodes else listOf(currentCode), low)

            return DetailedWeather(
                city = resolvedCity,
                country = country,
                temperatureC = temp,
                feelsLikeC = feels,
                condition = titleCond,
                highC = high,
                lowC = low,
                humidityPercent = humidity,
                windKmh = wind,
                rainChancePercent = rain,
                sunrise = sunrise,
                sunset = sunset,
                hourlySummary = summary,
                hourlySlots = hourlySlots
            )
        }

        private fun WeatherReportPolicy.conditionText(code: Int): String = when (code) {
            0 -> "clear skies"
            1 -> "mainly clear"
            2 -> "partly cloudy"
            3 -> "overcast"
            45, 48 -> "foggy"
            in 51..67 -> "drizzle or rain"
            in 71..77 -> "snowfall"
            in 80..82 -> "rain showers"
            in 95..99 -> "thunderstorms"
            else -> "variable conditions"
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            WeatherAlarmScheduler.scheduleNext(context)
            return
        }

        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!prefs.getBoolean(KEY_ENABLED, false)) return
        val city = prefs.getString(KEY_CITY, null) ?: return
        val language = "en"

        // Schedule tomorrow first, so a network failure does not stop future reports.
        WeatherAlarmScheduler.scheduleNext(context)
        val pendingResult = goAsync()
        fetchAndCall(context, city, language, pendingResult)
    }
}
