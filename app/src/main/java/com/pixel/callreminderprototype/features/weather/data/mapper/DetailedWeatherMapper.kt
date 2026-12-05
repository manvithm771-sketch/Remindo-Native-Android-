package com.pixel.callreminderprototype.features.weather.data.mapper

import com.pixel.callreminderprototype.features.weather.domain.model.DetailedWeather
import com.pixel.callreminderprototype.features.weather.domain.model.HourlyWeatherSlot
import com.pixel.callreminderprototype.features.weather.domain.WeatherReportPolicy

import org.json.JSONObject

/**
 * Maps the Open-Meteo forecast response into the weather feature's domain model.
 * No Android APIs or network access are used here.
 */
internal object DetailedWeatherMapper {
    fun map(city: String, country: String, forecastJson: JSONObject): DetailedWeather {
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
        val nowMin = if (currentIso.isNotBlank()) WeatherReportPolicy.WeatherReportPolicy.toLocalMinutesKey(currentIso) else 0L
        val hourlyObj = forecastJson.optJSONObject("hourly")
        val hTimes = hourlyObj?.optJSONArray("time")
        val hTemps = hourlyObj?.optJSONArray("temperature_2m")
        val hCodes = hourlyObj?.optJSONArray("weather_code")

        val rawSlots = mutableListOf<Pair<Long, HourlyWeatherSlot>>()
        val pickedCodes = mutableListOf<Int>()

        if (hTimes != null) {
            for (i in 0 until hTimes.length()) {
                val tStr = hTimes.optString(i)
                val tMin = WeatherReportPolicy.toLocalMinutesKey(tStr)
                if (nowMin > 0L && tMin < nowMin - 30L) continue
                if (pickedCodes.size >= 24) break
                val code = hCodes?.optInt(i, currentCode) ?: currentCode
                val hourNum = tStr.substringAfter("T", "12").substringBefore(":").toIntOrNull() ?: 12
                val hTemp = kotlin.math.round(hTemps?.optDouble(i, temp.toDouble()) ?: temp.toDouble()).toInt()
                pickedCodes.add(code)
                rawSlots.add(
                    tMin to HourlyWeatherSlot(
                        timeLabel = WeatherReportPolicy.WeatherReportPolicy.format12Hour(tStr),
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
                    val m = WeatherReportPolicy.toLocalMinutesKey(sr)
                    if (m in minW..maxW) {
                        rawSlots.add(m to HourlyWeatherSlot(WeatherReportPolicy.format12Hour(sr), "sunrise", 0, null, false))
                    }
                }
            }
            if (ssArr != null) {
                for (i in 0 until ssArr.length()) {
                    val ss = ssArr.optString(i)
                    val m = WeatherReportPolicy.toLocalMinutesKey(ss)
                    if (m in minW..maxW) {
                        rawSlots.add(m to HourlyWeatherSlot(WeatherReportPolicy.format12Hour(ss), "sunset", 0, null, false))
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
