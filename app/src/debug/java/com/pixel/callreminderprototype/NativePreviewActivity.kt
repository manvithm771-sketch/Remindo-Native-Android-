package com.pixel.callreminderprototype

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import com.pixel.callreminderprototype.core.navigation.RemindoAppShell
import com.pixel.callreminderprototype.platform.lifecycle.RemindoHostLifecycle

/**
 * Debug-only launcher for exercising Compose feature migrations.
 * Uses the same shared startup and alarm-restoration lifecycle as production,
 * without creating a WebView. The production launcher remains MainActivity.
 */
class NativePreviewActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        RemindoHostLifecycle.initialize(this)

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
        RemindoHostLifecycle.onHostResumed(this)
    }
}
