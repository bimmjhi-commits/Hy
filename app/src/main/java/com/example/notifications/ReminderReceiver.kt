package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.ThemePreferencesRepository

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val appContext = context.applicationContext
        val repo = ThemePreferencesRepository(appContext)
        if (!repo.notificationsEnabledFlow.value) {
            LocalReminderScheduler.cancelAll(appContext)
            return
        }
        LocalReminderScheduler.showAlternatingReminderNotification(appContext)
        LocalReminderScheduler.scheduleNextFromNow(appContext)
    }
}
