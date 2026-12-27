package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.PreferencesManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val prefs = PreferencesManager(context).prefs.first()
                    if (prefs.reminderEnabled) {
                        ReminderScheduler.scheduleDailyReminder(
                            context,
                            prefs.reminderHour,
                            prefs.reminderMinute
                        )
                    }
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
