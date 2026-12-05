package com.pixel.callreminderprototype

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.pixel.callreminderprototype.core.navigation.RemindoAppShell

/**
 * Debug-only launcher for exercising Compose feature migrations.
 * The production launcher remains MainActivity and continues to use WebView.
 */
class NativePreviewActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RemindoAppShell()
        }
    }
}
