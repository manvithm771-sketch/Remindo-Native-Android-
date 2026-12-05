package com.pixel.callreminderprototype

import com.pixel.callreminderprototype.platform.alarm.WeatherAlarmScheduler
import com.pixel.callreminderprototype.platform.telecom.ReminderCallContract
import com.pixel.callreminderprototype.features.weather.data.WeatherSettingsStore
import com.pixel.callreminderprototype.features.weather.domain.model.DetailedWeather
import com.pixel.callreminderprototype.features.weather.domain.model.HourlyWeatherSlot
import com.pixel.callreminderprototype.features.weather.data.remote.OpenMeteoWeatherDataSource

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
        const val PREFS = WeatherSettingsStore.PREFS
        const val KEY_CITY = WeatherSettingsStore.KEY_CITY
        const val KEY_LANGUAGE = WeatherSettingsStore.KEY_LANGUAGE
        const val KEY_ENABLED = WeatherSettingsStore.KEY_ENABLED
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

        fun fetchDetailedWeather(city: String): DetailedWeather {
            val trimmed = city.trim().ifBlank { "Bengaluru" }
            val forecastResponse = OpenMeteoWeatherDataSource.fetchForecast(trimmed, forecastDays = 2, includeHourly = true)
            val resolvedCity = forecastResponse.city
            val country = forecastResponse.country
            val forecastJson = forecastResponse.forecast
            val current = forecastJson.getJSONObject("current")
            val daily = forecastJson.getJSONObject("daily")
            val high = kotlin.math.round(daily.getJSONArray("temperature_2m_max").optDouble(0)).toInt()
            val low = kotlin.math.round(daily.getJSONArray("temperature_2m_min").optDouble(0)).toInt()
            val rain = daily.getJSONArray("precipitation_probability_max").optInt(0)
            val sunrise = daily.getJSONArray("sunrise").optString(0).takeLast(5).ifBlank { "--:--" }
            val sunset = daily.getJSONArray("sunset").optString(0).takeLast(5).ifBlank { "--:--" }
            val temp = kotlin.math.round(current.getDouble("temperature_2m")).toInt()
            val feels = kotlin.math.round(current.getDouble("apparent_temperature")).toInt()
            val humidity = current.getInt("relative_humidity_2m")
            val wind = kotlin.math.round(current.getDouble("wind_speed_10m")).toInt()
            val currentCode = current.getInt("weather_code")
            val rawCond = WeatherReportPolicy.conditionText(currentCode)
            val titleCond = rawCond.split(" ").joinToString(" ") { w ->
                w.replaceFirstChar { ch -> if (ch.isLowerCase()) ch.titlecase() else ch.toString() }
            }

            val currentIso = current.optString("time", "")
            val nowMin = if (currentIso.isNotBlank()) WeatherReportPolicy.toLocalMinutesKey(currentIso) else 0L
            val hourlyObj = forecastJson.optJSONObject("hourly")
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
                    val hTemp = kotlin.math.round(hTemps?.optDouble(i, temp.toDouble()) ?: temp.toDouble()).toInt()
                    pickedCodes.add(code)
                    rawSlots.add(
                        tMin to HourlyWeatherSlot(
                            timeLabel = WeatherReportPolicy.format12Hour(tStr),
                            kind = "weather",
                            weatherCode = code,
                            temperatureC = hTemp,
                            isNight = hourNum < 6 || hourNum >= 19
                        )
                    )
                }
            }

            if (rawSlots.isNotEmpty()) {
                val minW = rawSlots.first().first
                val maxW = rawSlots.last().first
                val srArr = daily.optJSONArray("sunrise")
                val ssArr = daily.optJSONArray("sunset")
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
            val summary = WeatherReportPolicy.buildHourlySummary(if (pickedCodes.isNotEmpty()) pickedCodes else listOf(currentCode), low)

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

    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            WeatherAlarmScheduler.scheduleNext(context)
            return
        }

        val settings = WeatherSettingsStore.read(context)
        if (!settings.enabled) return
        val city = settings.city.takeIf { it.isNotBlank() } ?: return
        val language = settings.language

        // Schedule tomorrow first, so a network failure does not stop future reports.
        WeatherAlarmScheduler.scheduleNext(context)
        val pendingResult = goAsync()
        fetchAndCall(context, city, language, pendingResult)
    }
}
