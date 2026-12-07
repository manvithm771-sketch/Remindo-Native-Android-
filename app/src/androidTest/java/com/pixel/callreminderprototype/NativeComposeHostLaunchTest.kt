package com.pixel.callreminderprototype

import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.pixel.callreminderprototype.platform.host.NativeComposeHostActivity
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NativeComposeHostLaunchTest {

    @Test
    fun productionNativeComposeHostLaunchesAndCreatesItsWindow() {
        ActivityScenario.launch(NativeComposeHostActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                assertNotNull(activity.window)
                assertNotNull(activity.window.decorView)
            }
        }
    }
}
