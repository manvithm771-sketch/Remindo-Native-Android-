package com.pixel.callreminderprototype

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import com.pixel.callreminderprototype.core.navigation.RemindoAppShell
import com.pixel.callreminderprototype.features.automation.data.AutomationStore
import com.pixel.callreminderprototype.features.reminders.data.ReminderStore
import com.pixel.callreminderprototype.platform.tts.ReminderTtsPreloader

/**
 * Debug-only launcher for exercising Compose feature migrations.
 * Mirrors the production host's install identity, notification channel,
 * reminder voice warm-up and alarm restoration without creating a WebView.
 * The production launcher remains MainActivity.
 */
class NativePreviewActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Establish the same per-install identity before any local feature data
        // is read, and initialize the platform facilities used by reminder calls.
        InstallIdentity.initialize(this)
        ReminderTtsPreloader.prepare(this)
        ReminderNotification.createChannel(this)

        window.statusBarColor = Color.rgb(250, 223, 182)
        window.navigationBarColor = Color.rgb(250, 223, 182)
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }
        setContent {
            RemindoAppShell()
        }
    }

    override fun onResume() {
        super.onResume()
        // Match MainActivity's safety net: restore persisted reminder and
        // automation alarms whenever the user returns to the app.
        ReminderStore.scheduleAll(this)
        AutomationStore.scheduleAll(this)
    }
}
