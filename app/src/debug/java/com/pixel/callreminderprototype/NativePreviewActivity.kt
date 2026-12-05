package com.pixel.callreminderprototype

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import com.pixel.callreminderprototype.core.navigation.RemindoAppShell

/**
 * Debug-only launcher for exercising Compose feature migrations.
 * The production launcher remains MainActivity and continues to use WebView.
 */
class NativePreviewActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
}
