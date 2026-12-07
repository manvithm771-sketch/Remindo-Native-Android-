package com.pixel.callreminderprototype.platform.alarm

import android.content.Context
import com.pixel.callreminderprototype.features.automation.domain.model.AutomationItem
import com.pixel.callreminderprototype.features.automation.domain.scheduling.AutomationAlarmController

/** Android adapter that translates the automation feature contract to AlarmManager operations. */
class AndroidAutomationAlarmController(context: Context) : AutomationAlarmController {
    private val appContext = context.applicationContext
    override fun schedule(item: AutomationItem) = AutomationAlarmScheduler.schedule(appContext, item)
    override fun cancel(id: String) = AutomationAlarmScheduler.cancel(appContext, id)
}
