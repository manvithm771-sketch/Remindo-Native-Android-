package com.pixel.callreminderprototype.platform.location

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager

/**
 * Activity-scoped permission and lookup adapter shared by native and WebView
 * hosts. Request code 915 and coarse-location permission remain unchanged.
 */
internal class CityLocationPermissionController(
    private val activity: Activity
) {
    private var pendingCityCallback: ((String) -> Unit)? = null
    private var pendingErrorCallback: ((String) -> Unit)? = null

    fun requestCityLocation(
        onCityDetected: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        pendingCityCallback = onCityDetected
        pendingErrorCallback = onError

        if (activity.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            fetchCurrentCity()
        } else {
            activity.requestPermissions(
                arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION),
                REQUEST_LOCATION_PERMISSION
            )
        }
    }

    fun onRequestPermissionsResult(
        requestCode: Int,
        grantResults: IntArray
    ): Boolean {
        if (requestCode != REQUEST_LOCATION_PERMISSION) return false
        // MainActivity still supports the legacy JavaScript bridge, which owns
        // its own request callback path for code 915. Do not consume that result.
        if (pendingCityCallback == null || pendingErrorCallback == null) return false

        val granted = grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED

        if (granted) {
            fetchCurrentCity()
        } else {
            dispatchError("Location permission was not granted. You can enter your city manually.")
        }
        return true
    }

    private fun fetchCurrentCity() {
        val onCityDetected = pendingCityCallback ?: return
        val onError = pendingErrorCallback ?: return
        CityLocationCoordinator(
            activity = activity,
            onCityDetected = { city ->
                clearCallbacks()
                onCityDetected(city)
            },
            onError = { message ->
                clearCallbacks()
                onError(message)
            }
        ).fetchCurrentCity()
    }

    private fun dispatchError(message: String) {
        val callback = pendingErrorCallback
        clearCallbacks()
        callback?.invoke(message)
    }

    private fun clearCallbacks() {
        pendingCityCallback = null
        pendingErrorCallback = null
    }

    private companion object {
        const val REQUEST_LOCATION_PERMISSION = 915
    }
}
