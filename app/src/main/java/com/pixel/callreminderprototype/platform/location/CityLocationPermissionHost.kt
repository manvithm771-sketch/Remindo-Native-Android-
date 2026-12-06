package com.pixel.callreminderprototype.platform.location

import android.content.Context
import android.content.ContextWrapper

/**
 * Activity boundary for requesting a city lookup from either the WebView or
 * Compose host. The UI receives a result callback and never depends on WebView.
 */
internal interface CityLocationPermissionHost {
    fun requestCityLocation(
        onCityDetected: (String) -> Unit,
        onError: (String) -> Unit
    )

    companion object {
        fun find(context: Context): CityLocationPermissionHost? {
            var current: Context = context
            while (current is ContextWrapper) {
                if (current is CityLocationPermissionHost) return current
                current = current.baseContext
            }
            return current as? CityLocationPermissionHost
        }
    }
}
