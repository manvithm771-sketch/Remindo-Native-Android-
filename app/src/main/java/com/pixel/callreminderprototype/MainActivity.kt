package com.pixel.callreminderprototype

import com.pixel.callreminderprototype.platform.lifecycle.RemindoHostLifecycle
import com.pixel.callreminderprototype.platform.location.CityLocationPermissionController
import com.pixel.callreminderprototype.platform.location.CityLocationPermissionHost
import com.pixel.callreminderprototype.platform.location.CityLocationCoordinator
import com.pixel.callreminderprototype.platform.telecom.TelecomAccountCoordinator
import com.pixel.callreminderprototype.platform.permission.PermissionCoordinator
import com.pixel.callreminderprototype.platform.tts.WebSpeechCoordinator
import com.pixel.callreminderprototype.platform.webview.RemindoWebViewFactory

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import android.webkit.ValueCallback
import android.webkit.WebView
import android.webkit.WebChromeClient
import android.widget.FrameLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import org.json.JSONObject

/**
 * Android host for the React frontend built from the Google AI Studio UI.
 * All visible product screens are rendered by the bundled web app.
 * Android alarm, storage, weather and Telecom services remain native.
 */
class MainActivity : Activity(), CityLocationPermissionHost {
    private lateinit var webView: WebView
    internal lateinit var rootLayout: FrameLayout
    internal lateinit var telecom: TelecomManager
    internal lateinit var accountHandle: PhoneAccountHandle
    private var fileChooserCallback: ValueCallback<Array<Uri>>? = null
    internal var waitingForCityPermission = false
    private val fileChooserRequest = 7401
    internal val webSpeechCoordinator by lazy { WebSpeechCoordinator(this) { if (::webView.isInitialized) webView else null } }
    private val cityLocationPermissionController by lazy { CityLocationPermissionController(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Shared app-wide identity, TTS warm-up and notification channel setup.
        RemindoHostLifecycle.initialize(this)
        telecom = getSystemService(TelecomManager::class.java)
        accountHandle = PhoneAccountHandle(
            ComponentName(this, ReminderConnectionService::class.java),
            "call_reminder_managed_account"
        )

        // Keep the tan status-bar area, but use black behind the app content
        // so no tan strip is exposed at the bottom edge in edge-to-edge screens.
        // Edge-to-edge must be configured at the Window level (targetSdk 35).
        val remindoTan = android.graphics.Color.rgb(250, 223, 182)
        val remindoBlack = android.graphics.Color.rgb(15, 15, 16)
        window.decorView.setBackgroundColor(remindoBlack)
        window.statusBarColor = remindoTan
        if (android.os.Build.VERSION.SDK_INT >= 29) window.isStatusBarContrastEnforced = false
        window.navigationBarColor = android.graphics.Color.rgb(15, 15, 16)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            hide(WindowInsetsCompat.Type.navigationBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        webView = RemindoWebViewFactory.create(this, RemindoJavascriptBridge(this)) { callback, params ->
            showFileChooser(callback, params)
        }
        rootLayout = FrameLayout(this)
        rootLayout.setBackgroundColor(remindoBlack)
        rootLayout.addView(
            webView,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )
        setContentView(rootLayout)
        ViewCompat.setOnApplyWindowInsetsListener(rootLayout) { _, insets ->
            // Root background remains visible behind the status bar. Only the WebView
            // is offset, so React content starts below the clock/status icons.
            val topInset = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            val params = webView.layoutParams as FrameLayout.LayoutParams
            if (params.topMargin != topInset) {
                params.topMargin = topInset
                params.height = FrameLayout.LayoutParams.MATCH_PARENT
                webView.layoutParams = params
            }
            insets
        }
        ViewCompat.requestApplyInsets(rootLayout)
        webSpeechCoordinator.initialize()

        // Load the bundled app directly. Core Remindo screens and local storage work offline.
        webView.loadUrl("https://appassets.androidplatform.net/assets/www/index.html")
    }

    private fun showFileChooser(
        callback: ValueCallback<Array<Uri>>?,
        params: WebChromeClient.FileChooserParams?
    ): Boolean {
        fileChooserCallback?.onReceiveValue(null)
        fileChooserCallback = callback
        return try {
            val intent = params?.createIntent()
                ?: Intent(Intent.ACTION_GET_CONTENT).apply {
                    type = "image/*"
                    addCategory(Intent.CATEGORY_OPENABLE)
                }
            startActivityForResult(intent, fileChooserRequest)
            true
        } catch (_: Exception) {
            fileChooserCallback?.onReceiveValue(null)
            fileChooserCallback = null
            false
        }
    }

    private fun hideSystemNavigationBar() {
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            hide(WindowInsetsCompat.Type.navigationBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemNavigationBar()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) webView.goBack()
        else super.onBackPressed()
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == fileChooserRequest) {
            val result = if (resultCode == RESULT_OK && data?.data != null) {
                arrayOf(data.data!!)
            } else null
            fileChooserCallback?.onReceiveValue(result)
            fileChooserCallback = null
        }
    }

    override fun onResume() {
        super.onResume()
        RemindoHostLifecycle.onHostResumed(this)
        if (::webView.isInitialized) {
            // Keep the existing delayed refreshes for Telecom settings that
            // may persist the enabled PhoneAccount shortly after returning.
            val refreshPermissionEvent = Runnable {
                if (::webView.isInitialized) {
                    webView.evaluateJavascript(
                        "window.dispatchEvent(new Event('remindo-permissions-updated'))",
                        null
                    )
                }
            }
            webView.post(refreshPermissionEvent)
            webView.postDelayed(refreshPermissionEvent, 350)
            webView.postDelayed(refreshPermissionEvent, 900)
            webView.postDelayed(refreshPermissionEvent, 1800)
        }
    }

    override fun requestCityLocation(
        onCityDetected: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        cityLocationPermissionController.requestCityLocation(onCityDetected, onError)
    }

    internal fun fetchCurrentCity() {
        CityLocationCoordinator(this, ::dispatchCityDetected, ::dispatchCityError).fetchCurrentCity()
    }

    internal fun dispatchCityError(message: String) {
        if (!::webView.isInitialized) return
        val detail = JSONObject().put("message", message).toString()
        webView.post {
            webView.evaluateJavascript(
                "window.dispatchEvent(new CustomEvent('remindo-city-error',{detail:$detail}));",
                null
            )
        }
    }

    internal fun dispatchCityDetected(city: String) {
        if (!::webView.isInitialized) return
        val detail = JSONObject().put("city", city).toString()
        webView.post {
            webView.evaluateJavascript(
                "window.dispatchEvent(new CustomEvent('remindo-city-detected',{detail:$detail}));",
                null
            )
        }
    }

    internal fun applyStatusBarBackground(color: Int) {
        runOnUiThread {
            if (::rootLayout.isInitialized) rootLayout.setBackgroundColor(color)
            window.statusBarColor = color
            WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars =
                android.graphics.Color.luminance(color) > 0.5f
        }
    }

    internal fun notifyPermissionStatusChanged() {
        if (!::webView.isInitialized) return
        webView.post {
            webView.evaluateJavascript("window.dispatchEvent(new Event('remindo-permissions-updated'))", null)
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 913 || requestCode == 914) notifyPermissionStatusChanged()
        val handledByNativeHost = cityLocationPermissionController.onRequestPermissionsResult(requestCode, grantResults)
        if (requestCode == 915 && !handledByNativeHost) {
            val granted = grantResults.isNotEmpty() && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED
            if (granted && waitingForCityPermission) fetchCurrentCity()
            else dispatchCityError("Location permission was not granted. You can enter your city manually.")
            waitingForCityPermission = false
        }
    }

    override fun onDestroy() {
        if (::webView.isInitialized) {
            webView.removeJavascriptInterface("RemindoNative")
            webView.destroy()
        }
        webSpeechCoordinator.shutdown()
        super.onDestroy()
    }

    internal val permissionCoordinator by lazy {
        PermissionCoordinator(this, telecom, accountHandle) { notifyPermissionStatusChanged() }
    }

    private val telecomAccountCoordinator by lazy { TelecomAccountCoordinator(this, telecom, accountHandle) }

    internal fun registerAccount(openSettings: Boolean) = telecomAccountCoordinator.registerAccount(openSettings)

    private fun openCallingAccountsSettings() = telecomAccountCoordinator.openCallingAccountsSettings()

    internal fun requestReminderCall(
        title: String,
        message: String,
        reminderId: String,
        occurrenceTimeMillis: Long
    ): Boolean = telecomAccountCoordinator.requestReminderCall(
        title,
        message,
        reminderId,
        occurrenceTimeMillis
    )
}
