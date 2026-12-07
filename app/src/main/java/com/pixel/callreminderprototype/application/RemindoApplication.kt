package com.pixel.callreminderprototype.application

import android.app.Application
import com.pixel.callreminderprototype.application.di.RemindoAppContainer

/**
 * Process-level application root.
 *
 * Owns the single dependency graph for this Android process so Activities and
 * Compose navigation consume shared repositories/controllers instead of
 * reconstructing the graph during UI composition.
 */
class RemindoApplication : Application() {
    val appContainer: RemindoAppContainer by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        RemindoAppContainer(applicationContext)
    }
}
