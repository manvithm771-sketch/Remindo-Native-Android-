package com.pixel.callreminderprototype.platform.host

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import com.pixel.callreminderprototype.core.navigation.RemindoAppShell
import com.pixel.callreminderprototype.core.navigation.RemindoDestination
import com.pixel.callreminderprototype.platform.lifecycle.RemindoHostLifecycle
import com.pixel.callreminderprototype.platform.location.CityLocationPermissionController
import com.pixel.callreminderprototype.platform.location.CityLocationPermissionHost
import com.pixel.callreminderprototype.platform.notification.NativeNotificationRoute
import com.pixel.callreminderprototype.platform.permission.NativeOnboardingPermissionController
import com.pixel.callreminderprototype.platform.permission.NativeOnboardingPermissionHost

/**
 * Reusable Compose application host.
 *
 * This class is compiled into the app but is deliberately not registered as a
 * release launcher in the main manifest. The debug-only NativePreviewActivity
 * subclasses it so the native host can be exercised without replacing the
 * existing MainActivity/WebView production entry point.
 *
 * Window ownership is split deliberately: this Activity configures only the
 * navigation bar; the active Compose destination owns status-bar colour and
 * status-icon contrast through ApplyNativeSystemBarStyle.
 */
open class NativeComposeHostActivity :
    ComponentActivity(),
    CityLocationPermissionHost,
    NativeOnboardingPermissionHost {

    private val cityLocationPermissionController by lazy {
        CityLocationPermissionController(this)
    }

    private val onboardingPermissionController by lazy {
        NativeOnboardingPermissionController(this)
    }

    override fun readPermissionStatus() = onboardingPermissionController.readStatus()

    override fun requestNotifications() = onboardingPermissionController.requestNotifications()

    override fun requestPhoneState() = onboardingPermissionController.requestPhoneState()

    override fun openExactAlarmSettings() = onboardingPermissionController.openExactAlarmSettings()

    override fun openCallingAccountSettings() = onboardingPermissionController.openCallingAccountSettings()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        RemindoHostLifecycle.initialize(this)

        window.navigationBarColor = Color.rgb(250, 223, 182)
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightNavigationBars = true

        val startDestination = NativeNotificationRoute.destinationFrom(intent)
            ?: RemindoDestination.OnboardingGate.route

        setContent {
            RemindoAppShell(startDestination = startDestination)
        }
    }

    override fun requestCityLocation(
        onCityDetected: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        cityLocationPermissionController.requestCityLocation(onCityDetected, onError)
    }

    @Deprecated("Deprecated in Java")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        cityLocationPermissionController.onRequestPermissionsResult(requestCode, grantResults)
    }

    override fun onResume() {
        super.onResume()
        RemindoHostLifecycle.onHostResumed(this)
    }
}
