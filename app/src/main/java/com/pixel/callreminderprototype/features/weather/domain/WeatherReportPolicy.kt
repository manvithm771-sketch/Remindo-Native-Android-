package com.pixel.callreminderprototype.features.weather.domain

import org.json.JSONObject
import java.util.Calendar

/**
 * Pure weather interpretation and spoken-report policy.
 * This class does not perform network, Android, alarm, notification or Telecom work.
 */
internal object WeatherReportPolicy {
    fun format12Hour(isoLocal: String): String {
        val timePart = isoLocal.substringAfter("T", "")
        val parts = timePart.split(":")
        val h24 = parts.getOrNull(0)?.toIntOrNull() ?: return timePart
        val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
        val period = if (h24 >= 12) "PM" else "AM"
        val h12 = if (h24 % 12 == 0) 12 else h24 % 12
        return String.format("%d:%02d %s", h12, m, period)
    }
    fun toLocalMinutesKey(isoLocal: String): Long {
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
    fun buildHourlySummary(codes: List<Int>, lowC: Int): String {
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
        return "$lead Low ${lowC}C."
    }
    fun conditionText(code: Int): String = when (code) {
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

    fun buildSpokenReport(city: String, forecast: JSONObject): String {
        val current = forecast.getJSONObject("current")
        val daily = forecast.getJSONObject("daily")
        val high = daily.getJSONArray("temperature_2m_max").optDouble(0)
        val low = daily.getJSONArray("temperature_2m_min").optDouble(0)
        val rain = daily.getJSONArray("precipitation_probability_max").optInt(0)
        return buildSpokenReport(
            city = city,
            currentTemperatureC = current.getDouble("temperature_2m"),
            highTemperatureC = high,
            lowTemperatureC = low,
            rainProbabilityPercent = rain,
            sunriseIso = daily.getJSONArray("sunrise").optString(0),
            sunsetIso = daily.getJSONArray("sunset").optString(0)
        )
    }

    /** Pure policy overload: keeps forecast JSON parsing outside business-rule tests. */
    fun buildSpokenReport(
        city: String,
        currentTemperatureC: Double,
        highTemperatureC: Double,
        lowTemperatureC: Double,
        rainProbabilityPercent: Int,
        sunriseIso: String,
        sunsetIso: String
    ): String {
        val sunrise = format12Hour(sunriseIso)
        val sunset = format12Hour(sunsetIso)
        val temp = currentTemperatureC.toInt()
        val todayHigh = highTemperatureC.toInt()
        val todayLow = lowTemperatureC.toInt()
        val rainAdvice = if (rainProbabilityPercent >= 60) {
            "Rain is likely today. Carry an umbrella if you're going outside."
        } else {
            "No significant rain is expected today. You can go outside freely without an umbrella."
        }
        val temperatureAdvice = when {
            todayHigh < 23 ->
                "Today’s weather is cool, wear the light jokect when you go outside and avoid the cold water."
            todayHigh in 24..30 ->
                "Today’s temperature is between 24 and 30 degrees Celsius. When you go outside take a lite sunscreen and today at least you drink 2 L of water."
            todayHigh in 32..35 ->
                "Today’s temperature is between 32 and 35 degrees Celsius. When you go outside do not forget teh sunscreen. Today at least you drink 3 L of water."
            else -> ""
        }
        val advicePart = if (temperatureAdvice.isNotBlank()) " $temperatureAdvice" else ""
        return "Here's your weather update for today. Today in $city, the current temperature is $temp degrees Celsius. The highest temperature today will be around $todayHigh degrees, and the lowest will be $todayLow degrees. $rainAdvice$advicePart The sun will rise at $sunrise and set at $sunset. That's your weather update, boss. Have a wonderful day!"
    }
}
