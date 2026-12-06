package com.pixel.callreminderprototype.features.profile.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.pixel.callreminderprototype.InstrumentedTestData
import com.pixel.callreminderprototype.data.local.DurableJsonStore
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProfileRepositoryMigrationInstrumentedTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Before
    fun setUp() = InstrumentedTestData.clear(context)

    @After
    fun tearDown() = InstrumentedTestData.clear(context)

    @Test
    fun legacyProfileMigratesWithoutInventingCityAndPreservesCreationTimestamp() = runBlocking {
        val createdAt = 1796553600000L
        context.getSharedPreferences("call_reminder_user_account", Context.MODE_PRIVATE).edit()
            .putString("first_name", "  Manvith  ")
            .putString("phone_number", "9876543210")
            .putString("email", "  USER@EXAMPLE.COM ")
            .putLong("created_at", createdAt)
            .commit()

        val repository = ProfileRepositoryImpl(context)
        val migrated = repository.getProfile()

        assertEquals("Manvith", migrated?.name)
        assertEquals("9876543210", migrated?.phoneNumber)
        assertEquals("user@example.com", migrated?.email)
        assertEquals("", migrated?.city)
        assertEquals(createdAt, migrated?.createdAt ?: -1L)
        assertTrue(DurableJsonStore.exists(context, "user-account"))

        context.getSharedPreferences("call_reminder_user_account", Context.MODE_PRIVATE).edit()
            .putString("email", "changed@example.com").commit()
        assertEquals("user@example.com", repository.getProfile()?.email)
    }
}
