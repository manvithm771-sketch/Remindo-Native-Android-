package com.pixel.callreminderprototype.features.weather.data.remote

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Owns the HTTP transport used by the Open-Meteo weather feature.
 *
 * Endpoint construction and interpretation of the returned JSON are kept
 * outside this transport class so they can be migrated independently.
 */
internal object OpenMeteoHttpClient {
    fun getJson(address: String): JSONObject {
        val connection = URL(address).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 15000
            connection.readTimeout = 15000
            connection.setRequestProperty("Accept", "application/json")
            if (connection.responseCode !in 200..299) {
                throw IllegalStateException("Weather server returned HTTP ${connection.responseCode}")
            }
            return JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
        } finally {
            connection.disconnect()
        }
    }
}
