package com.pixel.callreminderprototype.platform.location

import android.annotation.SuppressLint
import android.app.Activity
import android.location.Criteria
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Looper
import android.webkit.WebView
import org.json.JSONObject
import java.util.Locale

/** Owns device-location lookup and the WebView events emitted by city detection. */
internal class CityLocationCoordinator(
    private val activity: Activity,
    private val webViewProvider: () -> WebView?
) {
    fun dispatchError(message: String) {
        val webView = webViewProvider() ?: return
        val detail = JSONObject().put("message", message).toString()
        webView.post {
            webView.evaluateJavascript(
                "window.dispatchEvent(new CustomEvent('remindo-city-error',{detail:$detail}));",
                null
            )
        }
    }

    private fun dispatchDetectedCity(city: String) {
        val webView = webViewProvider() ?: return
        val detail = JSONObject().put("city", city).toString()
        webView.post {
            webView.evaluateJavascript(
                "window.dispatchEvent(new CustomEvent('remindo-city-detected',{detail:$detail}));",
                null
            )
        }
    }

    @SuppressLint("MissingPermission")
    fun fetchCurrentCity() {
        try {
            val manager = activity.getSystemService(LocationManager::class.java)
            val provider = manager.getBestProvider(Criteria().apply {
                accuracy = Criteria.ACCURACY_COARSE
                isCostAllowed = false
            }, true) ?: manager.getProviders(true).firstOrNull()
            if (provider == null) {
                dispatchError("Turn on device location and try again.")
                return
            }
            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    try { manager.removeUpdates(this) } catch (_: Exception) {}
                    Thread {
                        try {
                            val addresses = Geocoder(activity, Locale.getDefault())
                                .getFromLocation(location.latitude, location.longitude, 1)
                            val address = addresses?.firstOrNull()
                            // Keep the existing district-first fallback order.
                            val city = address?.subAdminArea
                                ?: address?.locality
                                ?: address?.subLocality
                                ?: address?.adminArea
                            activity.runOnUiThread {
                                if (!city.isNullOrBlank()) dispatchDetectedCity(city)
                                else dispatchError("Could not identify the city. Please enter it manually.")
                            }
                        } catch (_: Exception) {
                            activity.runOnUiThread {
                                dispatchError("Could not identify the city. Please enter it manually.")
                            }
                        }
                    }.start()
                }
                override fun onProviderDisabled(providerName: String) {
                    dispatchError("Turn on device location and try again.")
                }
            }
            manager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
        } catch (_: SecurityException) {
            dispatchError("Location permission is required to detect your city.")
        } catch (_: Exception) {
            dispatchError("Unable to detect your location. Please enter your city manually.")
        }
    }
}
