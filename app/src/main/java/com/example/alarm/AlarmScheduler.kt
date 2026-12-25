package com.example.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.ReminderEntity
import com.example.data.StoredStatus

object AlarmScheduler {
    const val ACTION_TRIGGER_ALARM = "com.example.myalarm.ACTION_TRIGGER_ALARM"
    const val ACTION_COMPLETE_ALARM = "com.example.myalarm.ACTION_COMPLETE_ALARM"
    const val ACTION_SNOOZE_ALARM = "com.example.myalarm.ACTION_SNOOZE_ALARM"
    const val ACTION_DISMISS_TODAY = "com.example.myalarm.ACTION_DISMISS_TODAY"

    const val EXTRA_REMINDER_ID = "extra_reminder_id"
    const val EXTRA_IS_ADVANCE = "extra_is_advance"
    const val EXTRA_ADVANCE_DAYS = "extra_advance_days"
    const val EXTRA_SNOOZE_MINUTES = "extra_snooze_minutes"

    private const val MAIN_REQUEST_OFFSET = 100_000
    private const val ADVANCE_REQUEST_OFFSET = 500_000

    fun canScheduleExactAlarms(context: Context): Boolean {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun scheduleReminder(context: Context, reminder: ReminderEntity) {
        cancelReminder(context, reminder.id, reminder.parsedAdvanceDays())
        if (reminder.status != StoredStatus.UPCOMING.name) return

        val now = System.currentTimeMillis()
        val mainTrigger = reminder.snoozeUntilMillis ?: reminder.nextTriggerMillis

        if (mainTrigger > now - 10_000L) {
            val triggerAt = maxOf(mainTrigger, now + 1_500L)
            val intent = Intent(context, AlarmReceiver::class.java).apply {
                action = ACTION_TRIGGER_ALARM
                putExtra(EXTRA_REMINDER_ID, reminder.id)
                putExtra(EXTRA_IS_ADVANCE, false)
                putExtra(EXTRA_ADVANCE_DAYS, 0)
            }
            val requestCode = (MAIN_REQUEST_OFFSET + (reminder.id % 100_000L)).toInt()
            scheduleExactOrFallback(context, triggerAt, requestCode, intent)
        }

        // Schedule multiple advance alerts (only relative to nextTriggerMillis, not snooze)
        if (reminder.snoozeUntilMillis == null) {
            val daysList = reminder.parsedAdvanceDays()
            for (daysBefore in daysList) {
                val advanceTime = reminder.nextTriggerMillis - (daysBefore * 86_400_000L)
                if (advanceTime > now + 5_000L) {
                    val advIntent = Intent(context, AlarmReceiver::class.java).apply {
                        action = ACTION_TRIGGER_ALARM
                        putExtra(EXTRA_REMINDER_ID, reminder.id)
                        putExtra(EXTRA_IS_ADVANCE, true)
                        putExtra(EXTRA_ADVANCE_DAYS, daysBefore)
                    }
                    val advRequestCode = advanceRequestCode(reminder.id, daysBefore)
                    scheduleExactOrFallback(context, advanceTime, advRequestCode, advIntent)
                }
            }
        }
    }

    fun scheduleSnooze(context: Context, reminderId: Long, minutes: Int) {
        val triggerAt = System.currentTimeMillis() + (minutes.coerceAtLeast(1) * 60_000L)
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = ACTION_TRIGGER_ALARM
            putExtra(EXTRA_REMINDER_ID, reminderId)
            putExtra(EXTRA_IS_ADVANCE, false)
            putExtra(EXTRA_ADVANCE_DAYS, 0)
        }
        val requestCode = (MAIN_REQUEST_OFFSET + (reminderId % 100_000L)).toInt()
        scheduleExactOrFallback(context, triggerAt, requestCode, intent)
    }

    fun cancelReminder(context: Context, reminderId: Long, knownAdvanceDays: List<Int> = emptyList()) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val mainRequestCode = (MAIN_REQUEST_OFFSET + (reminderId % 100_000L)).toInt()
        val mainIntent = Intent(context, AlarmReceiver::class.java).apply {
            action = ACTION_TRIGGER_ALARM
        }
        PendingIntent.getBroadcast(
            context,
            mainRequestCode,
            mainIntent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        )?.let { alarmManager.cancel(it); it.cancel() }

        // Cancel standard + custom advance slots
        val allDays = (listOf(1, 2, 3, 5, 7, 10, 14, 15, 20, 30, 45, 60) + knownAdvanceDays).distinct()
        for (d in allDays) {
            val code = advanceRequestCode(reminderId, d)
            PendingIntent.getBroadcast(
                context,
                code,
                mainIntent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
            )?.let { alarmManager.cancel(it); it.cancel() }
        }
    }

    private fun advanceRequestCode(reminderId: Long, daysBefore: Int): Int {
        return ADVANCE_REQUEST_OFFSET + ((reminderId % 5_000L).toInt() * 100) + (daysBefore % 100)
    }

    private fun scheduleExactOrFallback(
        context: Context,
        triggerAtMillis: Long,
        requestCode: Int,
        intent: Intent,
    ) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        try {
            if (canScheduleExactAlarms(context)) {
                val showIntent = PendingIntent.getActivity(
                    context,
                    requestCode + 1,
                    Intent(context, com.example.MainActivity::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                )
                val info = AlarmManager.AlarmClockInfo(triggerAtMillis, showIntent)
                alarmManager.setAlarmClock(info, pendingIntent)
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent,
                )
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent,
            )
        }
    }
}
