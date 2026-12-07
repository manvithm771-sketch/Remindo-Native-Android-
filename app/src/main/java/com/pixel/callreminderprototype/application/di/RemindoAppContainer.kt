package com.pixel.callreminderprototype.application.di

import android.content.Context
import com.pixel.callreminderprototype.application.session.AppSessionCoordinator
import com.pixel.callreminderprototype.features.automation.data.repository.AutomationRepositoryImpl
import com.pixel.callreminderprototype.platform.alarm.AndroidAutomationAlarmController
import com.pixel.callreminderprototype.features.automation.presentation.AutomationViewModelFactory
import com.pixel.callreminderprototype.features.profile.data.repository.ProfileRepositoryImpl
import com.pixel.callreminderprototype.features.profile.presentation.ProfileViewModelFactory
import com.pixel.callreminderprototype.features.reminders.data.repository.ReminderRepositoryImpl
import com.pixel.callreminderprototype.platform.alarm.AndroidReminderAlarmController
import com.pixel.callreminderprototype.platform.alarm.AndroidWeatherAlarmController
import com.pixel.callreminderprototype.features.reminders.presentation.ReminderViewModelFactory
import com.pixel.callreminderprototype.features.todo.data.repository.TodoRepositoryImpl
import com.pixel.callreminderprototype.features.todo.presentation.TodoViewModelFactory
import com.pixel.callreminderprototype.features.weather.data.repository.WeatherRepositoryImpl
import com.pixel.callreminderprototype.features.weather.presentation.WeatherViewModelFactory

/**
 * Application composition root for Remindo's single-process Android app.
 *
 * Android-specific implementations are created here and supplied to feature
 * presentation through domain repository interfaces. UI navigation consumes
 * factories and cross-feature coordinators; it does not construct data sources.
 *
 * This lightweight container deliberately avoids adding a DI framework while
 * the project is being reorganized. It can later be replaced by Hilt without
 * changing feature contracts.
 */
class RemindoAppContainer(context: Context) {
    private val appContext = context.applicationContext

    val reminderAlarmController = AndroidReminderAlarmController(appContext)
    val automationAlarmController = AndroidAutomationAlarmController(appContext)
    val weatherAlarmController = AndroidWeatherAlarmController(appContext)

    val reminderRepository = ReminderRepositoryImpl(appContext, reminderAlarmController)
    val todoRepository = TodoRepositoryImpl(appContext)
    val automationRepository = AutomationRepositoryImpl(appContext, automationAlarmController)
    val weatherRepository = WeatherRepositoryImpl(appContext, weatherAlarmController)
    val profileRepository = ProfileRepositoryImpl(appContext)

    val reminderViewModelFactory = ReminderViewModelFactory(reminderRepository)
    val todoViewModelFactory = TodoViewModelFactory(todoRepository)
    val automationViewModelFactory = AutomationViewModelFactory(automationRepository)
    val weatherViewModelFactory = WeatherViewModelFactory(weatherRepository)
    val profileViewModelFactory = ProfileViewModelFactory(profileRepository)

    val appSessionCoordinator = AppSessionCoordinator(
        profileRepository = profileRepository,
        weatherRepository = weatherRepository
    )
}
