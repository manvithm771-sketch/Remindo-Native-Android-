package com.pixel.callreminderprototype.platform.location

import android.annotation.SuppressLint
import android.app.Activity
import android.location.Criteria
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Looper
import java.util.Locale

/**
 * Resolves the device's coarse location to a city.
 *
 * This class has no WebView or Compose dependency. Hosts decide how to deliver
 * the city/error callbacks to their own UI.
 */
internal class CityLocationCoordinator(
    private val activity: Activity,
    private val onCityDetected: (String) -> Unit,
    private val onError: (String) -> Unit
) {
    @SuppressLint("MissingPermission")
    fun fetchCurrentCity() {
        try {
            val manager = activity.getSystemService(LocationManager::class.java)
            if (manager == null) {
                onError("Unable to access device location. Please enter your city manually.")
                return
            }
            val provider = manager.getBestProvider(Criteria().apply {
                accuracy = Criteria.ACCURACY_COARSE
                isCostAllowed = false
            }, true) ?: manager.getProviders(true).firstOrNull()
            if (provider == null) {
                onError("Turn on device location and try again.")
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
                            // Preserve the legacy district-first fallback order.
                            val city = address?.subAdminArea
                                ?: address?.locality
                                ?: address?.subLocality
                                ?: address?.adminArea
                            activity.runOnUiThread {
                                if (!city.isNullOrBlank()) onCityDetected(city)
                                else onError("Could not identify the city. Please enter it manually.")
                            }
                        } catch (_: Exception) {
                            activity.runOnUiThread {
                                onError("Could not identify the city. Please enter it manually.")
                            }
                        }
                    }.start()
                }

                override fun onProviderDisabled(providerName: String) {
                    onError("Turn on device location and try again.")
                }
            }
            manager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
        } catch (_: SecurityException) {
            onError("Location permission is required to detect your city.")
        } catch (_: Exception) {
            onError("Unable to detect your location. Please enter your city manually.")
        }
    }
}
