package com.example.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.example.MyAlarmApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val reminderId = intent.getLongExtra(AlarmScheduler.EXTRA_REMINDER_ID, -1L)
        if (reminderId <= 0L) return

        val app = context.applicationContext as? MyAlarmApp ?: return
        val repo = app.container.repository

        when (action) {
            AlarmScheduler.ACTION_TRIGGER_ALARM -> {
                val serviceIntent = Intent(context, AlarmPlaybackService::class.java).apply {
                    putExtra(AlarmScheduler.EXTRA_REMINDER_ID, reminderId)
                    putExtra(
                        AlarmScheduler.EXTRA_IS_ADVANCE,
                        intent.getBooleanExtra(AlarmScheduler.EXTRA_IS_ADVANCE, false),
                    )
                    putExtra(
                        AlarmScheduler.EXTRA_ADVANCE_DAYS,
                        intent.getIntExtra(AlarmScheduler.EXTRA_ADVANCE_DAYS, 0),
                    )
                }
                try {
                    ContextCompat.startForegroundService(context, serviceIntent)
                } catch (_: Exception) {
                }
            }

            AlarmScheduler.ACTION_COMPLETE_ALARM -> {
                stopService(context)
                val pending = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        repo.markCompleted(reminderId)
                    } finally {
                        pending.finish()
                    }
                }
            }

            AlarmScheduler.ACTION_SNOOZE_ALARM -> {
                val minutes = intent.getIntExtra(AlarmScheduler.EXTRA_SNOOZE_MINUTES, 10)
                stopService(context)
                val pending = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        repo.snoozeReminder(reminderId, minutes)
                    } finally {
                        pending.finish()
                    }
                }
            }

            AlarmScheduler.ACTION_DISMISS_TODAY -> {
                stopService(context)
                val pending = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        repo.dismissForToday(reminderId)
                    } finally {
                        pending.finish()
                    }
                }
            }
        }
    }

    private fun stopService(context: Context) {
        val stopIntent = Intent(context, AlarmPlaybackService::class.java).apply {
            action = AlarmPlaybackService.ACTION_STOP
        }
        try {
            context.startService(stopIntent)
        } catch (_: Exception) {
        }
    }
}
