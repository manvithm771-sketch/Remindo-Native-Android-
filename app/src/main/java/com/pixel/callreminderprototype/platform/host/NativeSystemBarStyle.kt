package com.pixel.callreminderprototype.platform.host

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat

/**
 * Applies the route-specific status-bar colour on the native Compose host.
 * The policy is intentionally limited to the status bar; it does not alter
 * navigation-bar styling, edge-to-edge layout, or Activity ownership.
 */
@Composable
internal fun ApplyNativeSystemBarStyle(route: String?) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val style = NativeSystemBarPolicy.forDestination(route)

    SideEffect {
        val window = activity?.window ?: return@SideEffect
        window.statusBarColor = style.color
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars =
            style.useDarkIcons
    }
}

@Composable
internal fun ApplyNativeNavigationBarStyle(route: String?) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val style = NativeNavigationBarPolicy.forDestination(route)

    SideEffect {
        val window = activity?.window ?: return@SideEffect
        window.navigationBarColor = style.color
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightNavigationBars =
            style.useDarkIcons
    }
}

internal tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
