package com.pixel.callreminderprototype.features.weather.data.remote

import com.pixel.callreminderprototype.features.weather.data.mapper.DetailedWeatherMapper
import com.pixel.callreminderprototype.features.weather.domain.model.DetailedWeather

import org.json.JSONObject
import java.net.URLEncoder

/**
 * Open-Meteo endpoint and response-envelope ownership for the weather feature.
 * Weather policy and conversion into domain models remain outside this class.
 */
internal object OpenMeteoWeatherDataSource {
    data class ForecastResponse(
        val city: String,
        val country: String,
        val forecast: JSONObject
    )

    fun fetchDetailedWeather(city: String): DetailedWeather {
        val trimmed = city.trim().ifBlank { "Bengaluru" }
        val response = fetchForecast(trimmed, forecastDays = 2, includeHourly = true)
        return DetailedWeatherMapper.map(response.city, response.country, response.forecast)
    }

    fun fetchForecast(city: String, forecastDays: Int, includeHourly: Boolean): ForecastResponse {
        val encodedCity = URLEncoder.encode(city, "UTF-8")
        val geocoding = OpenMeteoHttpClient.getJson(
            "https://geocoding-api.open-meteo.com/v1/search?name=$encodedCity&count=1&language=en&format=json"
        )
        val results = geocoding.optJSONArray("results")
            ?: throw IllegalArgumentException("City not found. Check the spelling.")
        if (results.length() == 0) throw IllegalArgumentException("City not found. Check the spelling.")
        val place = results.getJSONObject(0)
        val latitude = place.getDouble("latitude")
        val longitude = place.getDouble("longitude")
        val resolvedCity = place.optString("name", city)
        val country = place.optString("country", "")

        val hourlyParameter = if (includeHourly) "&hourly=temperature_2m,weather_code" else ""
        val forecast = OpenMeteoHttpClient.getJson(
            "https://api.open-meteo.com/v1/forecast?latitude=$latitude&longitude=$longitude" +
                "&current=temperature_2m,relative_humidity_2m,apparent_temperature,precipitation,weather_code,wind_speed_10m" +
                hourlyParameter +
                "&daily=temperature_2m_max,temperature_2m_min,precipitation_probability_max,sunrise,sunset" +
                "&timezone=auto&forecast_days=$forecastDays"
        )
        return ForecastResponse(resolvedCity, country, forecast)
    }
}
