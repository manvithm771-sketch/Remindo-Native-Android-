package com.pixel.callreminderprototype.features.weather.data.repository

import com.pixel.callreminderprototype.features.weather.data.local.WeatherSettingsStore

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.pixel.callreminderprototype.InstrumentedTestData
import com.pixel.callreminderprototype.features.weather.domain.model.WeatherSettings
import com.pixel.callreminderprototype.platform.alarm.AndroidWeatherAlarmController
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WeatherRepositorySettingsInstrumentedTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private lateinit var repository: WeatherRepositoryImpl

    @Before
    fun setUp() {
        InstrumentedTestData.clear(context)
        repository = WeatherRepositoryImpl(context, AndroidWeatherAlarmController(context))
    }

    @After
    fun tearDown() = InstrumentedTestData.clear(context)

    @Test
    fun readsExistingPreferenceDefaults() = runBlocking {
        assertEquals(
            WeatherSettings(city = "", language = "en", enabled = false),
            repository.getSettings()
        )
    }

    @Test
    fun savesNormalizedCityUsingExistingPreferenceKeys() = runBlocking {
        repository.saveSettings(
            WeatherSettings(
                city = "  Bengaluru  ",
                language = "kn",
                enabled = false
            )
        )

        assertEquals(
            WeatherSettings(city = "Bengaluru", language = "kn", enabled = false),
            repository.getSettings()
        )

        val preferences = context.getSharedPreferences(
            WeatherSettingsStore.PREFS,
            Context.MODE_PRIVATE
        )
        assertEquals("Bengaluru", preferences.getString(WeatherSettingsStore.KEY_CITY, null))
        assertEquals("kn", preferences.getString(WeatherSettingsStore.KEY_LANGUAGE, null))
        assertFalse(preferences.getBoolean(WeatherSettingsStore.KEY_ENABLED, true))
    }

    @Test
    fun readsPreviouslySavedWeatherPreferenceValues() = runBlocking {
        context.getSharedPreferences(WeatherSettingsStore.PREFS, Context.MODE_PRIVATE).edit()
            .putString(WeatherSettingsStore.KEY_CITY, "Mysuru")
            .putString(WeatherSettingsStore.KEY_LANGUAGE, "hi")
            .putBoolean(WeatherSettingsStore.KEY_ENABLED, true)
            .commit()

        assertEquals(
            WeatherSettings(city = "Mysuru", language = "hi", enabled = true),
            repository.getSettings()
        )
        assertTrue(
            context.getSharedPreferences(WeatherSettingsStore.PREFS, Context.MODE_PRIVATE)
                .getBoolean(WeatherSettingsStore.KEY_ENABLED, false)
        )
    }
}
