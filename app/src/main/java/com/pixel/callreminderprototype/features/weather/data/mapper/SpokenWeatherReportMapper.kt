package com.pixel.callreminderprototype.features.weather.data.mapper

import com.pixel.callreminderprototype.features.weather.domain.model.SpokenWeatherReportInput
import org.json.JSONObject

/** Converts the Open-Meteo response envelope into typed domain input. */
internal object SpokenWeatherReportMapper {
    fun map(city: String, forecast: JSONObject): SpokenWeatherReportInput {
        val current = forecast.getJSONObject("current")
        val daily = forecast.getJSONObject("daily")
        return SpokenWeatherReportInput(
            city = city,
            currentTemperatureC = current.getDouble("temperature_2m"),
            highTemperatureC = daily.getJSONArray("temperature_2m_max").optDouble(0),
            lowTemperatureC = daily.getJSONArray("temperature_2m_min").optDouble(0),
            rainProbabilityPercent = daily.getJSONArray("precipitation_probability_max").optInt(0),
            sunriseIso = daily.getJSONArray("sunrise").optString(0),
            sunsetIso = daily.getJSONArray("sunset").optString(0)
        )
    }
}
