package com.pixel.callreminderprototype.platform.host

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import com.pixel.callreminderprototype.application.navigation.RemindoAppShell
import com.pixel.callreminderprototype.core.navigation.RemindoDestination
import com.pixel.callreminderprototype.application.RemindoApplication
import com.pixel.callreminderprototype.platform.lifecycle.RemindoHostLifecycle
import com.pixel.callreminderprototype.platform.location.CityLocationPermissionController
import com.pixel.callreminderprototype.platform.location.CityLocationPermissionHost
import com.pixel.callreminderprototype.platform.notification.NativeNotificationRoute
import com.pixel.callreminderprototype.platform.permission.NativeOnboardingPermissionController
import com.pixel.callreminderprototype.platform.permission.NativeOnboardingPermissionHost
import com.pixel.callreminderprototype.platform.tts.NativeSpeechCoordinator
import com.pixel.callreminderprototype.platform.tts.NativeSpeechHost

/**
 * Production Compose application host.
 *
 * This is the release and debug launcher. The legacy MainActivity remains
 * temporarily compiled for bridge-retirement work, but it is no longer an
 * exported launcher and is not used for visible app navigation.
 *
 * Window ownership is split deliberately: this Activity configures only the
 * navigation bar; the active Compose destination owns status-bar colour and
 * status-icon contrast through ApplyNativeSystemBarStyle.
 */
open class NativeComposeHostActivity :
    ComponentActivity(),
    CityLocationPermissionHost,
    NativeOnboardingPermissionHost,
    NativeSpeechHost {

    private val cityLocationPermissionController by lazy {
        CityLocationPermissionController(this)
    }

    private val onboardingPermissionController by lazy {
        NativeOnboardingPermissionController(this)
    }

    private val nativeSpeechCoordinatorDelegate = lazy {
        NativeSpeechCoordinator(this, ::onNativeSpeechEvent)
    }
    private val nativeSpeechCoordinator by nativeSpeechCoordinatorDelegate

    override fun readPermissionStatus() = onboardingPermissionController.readStatus()

    override fun requestNotifications() = onboardingPermissionController.requestNotifications()

    override fun requestNotificationsThen(onResult: () -> Unit) =
        onboardingPermissionController.requestNotificationsThen(onResult)

    override fun requestPhoneState() = onboardingPermissionController.requestPhoneState()

    override fun openExactAlarmSettings() = onboardingPermissionController.openExactAlarmSettings()

    override fun openCallingAccountSettings() = onboardingPermissionController.openCallingAccountSettings()

    override fun speakText(text: String, rate: Float, pitch: Float, utteranceId: String): Boolean =
        nativeSpeechCoordinator.speakText(text, rate, pitch, utteranceId)

    override fun stopSpeech() = nativeSpeechCoordinator.stopSpeech()

    /** Subclasses may observe native utterance lifecycle without a WebView event bridge. */
    protected open fun onNativeSpeechEvent(type: String, utteranceId: String) = Unit

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        RemindoHostLifecycle.initialize(this)

        window.navigationBarColor = Color.rgb(250, 223, 182)
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightNavigationBars = true

        val startDestination = NativeNotificationRoute.destinationFrom(intent)
            ?: RemindoDestination.OnboardingGate.route

        setContent {
            RemindoAppShell(
                appContainer = (application as RemindoApplication).appContainer,
                startDestination = startDestination
            )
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
        onboardingPermissionController.onRequestPermissionsResult(requestCode)
    }

    override fun onResume() {
        super.onResume()
        RemindoHostLifecycle.onHostResumed(this)
    }

    override fun onDestroy() {
        if (nativeSpeechCoordinatorDelegate.isInitialized()) nativeSpeechCoordinator.release()
        super.onDestroy()
    }
}
