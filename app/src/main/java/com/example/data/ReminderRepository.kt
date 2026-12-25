package com.example.data

import android.content.Context
import com.example.alarm.AlarmScheduler
import kotlinx.coroutines.flow.Flow

class ReminderRepository(
    private val context: Context,
    private val dao: ReminderDao,
) {
    val allReminders: Flow<List<ReminderEntity>> = dao.observeAllReminders()
    val history: Flow<List<ReminderHistoryEntity>> = dao.observeHistory()
    val customTasks: Flow<List<CustomTaskEntity>> = dao.observeCustomTasks()

    fun observeReminderById(id: Long): Flow<ReminderEntity?> = dao.observeReminderById(id)

    suspend fun getReminderById(id: Long): ReminderEntity? = dao.getReminderById(id)

    suspend fun saveReminder(reminder: ReminderEntity): Long {
        val now = System.currentTimeMillis()
        val nextTrigger = RecurrenceCalculator.computeNextTriggerMillis(
            dateMillis = reminder.dateMillis,
            hour = reminder.hour,
            minute = reminder.minute,
            repeatType = RepeatType.fromName(reminder.repeatType),
            selectedWeekdays = reminder.parsedWeekdays(),
            monthlyDay = reminder.monthlyDay,
            yearlyMonth = reminder.yearlyMonth,
            yearlyDay = reminder.yearlyDay,
            customIntervalDays = reminder.customIntervalDays,
            specificDates = reminder.parsedSpecificDates(),
            referenceMillis = now,
            strictlyAfterNow = false,
        )
        val toSave = reminder.copy(
            nextTriggerMillis = nextTrigger,
            snoozeUntilMillis = null,
            updatedAtMillis = now,
            createdAtMillis = if (reminder.id == 0L) now else reminder.createdAtMillis,
        )
        val id = dao.insertReminder(toSave)
        val saved = toSave.copy(id = if (reminder.id == 0L) id else reminder.id)
        AlarmScheduler.scheduleReminder(context, saved)
        return saved.id
    }

    suspend fun deleteReminder(reminder: ReminderEntity) {
        AlarmScheduler.cancelReminder(context, reminder.id, reminder.parsedAdvanceDays())
        dao.deleteReminderById(reminder.id)
    }

    suspend fun pauseReminder(reminder: ReminderEntity) {
        AlarmScheduler.cancelReminder(context, reminder.id, reminder.parsedAdvanceDays())
        dao.updateReminder(
            reminder.copy(
                status = StoredStatus.PAUSED.name,
                snoozeUntilMillis = null,
                updatedAtMillis = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun resumeReminder(reminder: ReminderEntity) {
        val now = System.currentTimeMillis()
        val next = RecurrenceCalculator.computeNextTriggerMillis(
            dateMillis = reminder.dateMillis,
            hour = reminder.hour,
            minute = reminder.minute,
            repeatType = RepeatType.fromName(reminder.repeatType),
            selectedWeekdays = reminder.parsedWeekdays(),
            monthlyDay = reminder.monthlyDay,
            yearlyMonth = reminder.yearlyMonth,
            yearlyDay = reminder.yearlyDay,
            customIntervalDays = reminder.customIntervalDays,
            specificDates = reminder.parsedSpecificDates(),
            referenceMillis = now,
            strictlyAfterNow = false,
        )
        val updated = reminder.copy(
            status = StoredStatus.UPCOMING.name,
            nextTriggerMillis = next,
            snoozeUntilMillis = null,
            updatedAtMillis = now,
        )
        dao.updateReminder(updated)
        AlarmScheduler.scheduleReminder(context, updated)
    }

    suspend fun duplicateReminder(reminder: ReminderEntity): Long {
        val copy = reminder.copy(
            id = 0L,
            status = StoredStatus.UPCOMING.name,
            isPaid = false,
            paidAtMillis = null,
            snoozeUntilMillis = null,
            createdAtMillis = System.currentTimeMillis(),
            updatedAtMillis = System.currentTimeMillis(),
        )
        return saveReminder(copy)
    }

    suspend fun markCompleted(reminderId: Long) {
        val reminder = dao.getReminderById(reminderId) ?: return
        val now = System.currentTimeMillis()
        AlarmScheduler.cancelReminder(context, reminder.id, reminder.parsedAdvanceDays())

        dao.insertHistory(
            ReminderHistoryEntity(
                reminderId = reminder.id,
                categoryId = reminder.categoryId,
                title = reminder.title,
                actionType = if (reminder.isFinancial) "PAID" else "COMPLETED",
                amount = reminder.amount,
                recipient = reminder.recipient,
                paymentReference = reminder.paymentReference,
                occurredAtMillis = now,
            ),
        )

        val nextOccurrence = RecurrenceCalculator.computeNextOccurrenceAfterCompletion(reminder, now)
        if (nextOccurrence != null) {
            val rolled = reminder.copy(
                nextTriggerMillis = nextOccurrence,
                dateMillis = RecurrenceCalculator.startOfDayMillis(nextOccurrence),
                status = StoredStatus.UPCOMING.name,
                snoozeUntilMillis = null,
                isPaid = if (reminder.isFinancial) false else reminder.isPaid,
                updatedAtMillis = now,
            )
            dao.updateReminder(rolled)
            AlarmScheduler.scheduleReminder(context, rolled)
        } else {
            val done = reminder.copy(
                status = StoredStatus.COMPLETED.name,
                snoozeUntilMillis = null,
                isPaid = if (reminder.isFinancial) true else reminder.isPaid,
                paidAtMillis = if (reminder.isFinancial) now else reminder.paidAtMillis,
                updatedAtMillis = now,
            )
            dao.updateReminder(done)
        }
    }

    suspend fun markPaymentPaid(reminderId: Long) {
        markCompleted(reminderId)
    }

    suspend fun snoozeReminder(reminderId: Long, minutes: Int) {
        val reminder = dao.getReminderById(reminderId) ?: return
        val snoozeTarget = System.currentTimeMillis() + (minutes.coerceAtLeast(1) * 60_000L)
        dao.updateReminder(
            reminder.copy(
                status = StoredStatus.UPCOMING.name,
                snoozeUntilMillis = snoozeTarget,
                updatedAtMillis = System.currentTimeMillis(),
            ),
        )
        AlarmScheduler.scheduleSnooze(context, reminderId, minutes)
    }

    suspend fun dismissForToday(reminderId: Long) {
        val reminder = dao.getReminderById(reminderId) ?: return
        val now = System.currentTimeMillis()
        AlarmScheduler.cancelReminder(context, reminder.id, reminder.parsedAdvanceDays())
        dao.insertHistory(
            ReminderHistoryEntity(
                reminderId = reminder.id,
                categoryId = reminder.categoryId,
                title = reminder.title,
                actionType = "DISMISSED_TODAY",
                occurredAtMillis = now,
            ),
        )
        val nextOccurrence = RecurrenceCalculator.computeNextOccurrenceAfterCompletion(reminder, now)
        if (nextOccurrence != null) {
            val rolled = reminder.copy(
                nextTriggerMillis = nextOccurrence,
                dateMillis = RecurrenceCalculator.startOfDayMillis(nextOccurrence),
                status = StoredStatus.UPCOMING.name,
                snoozeUntilMillis = null,
                updatedAtMillis = now,
            )
            dao.updateReminder(rolled)
            AlarmScheduler.scheduleReminder(context, rolled)
        } else {
            dao.updateReminder(
                reminder.copy(
                    status = StoredStatus.COMPLETED.name,
                    snoozeUntilMillis = null,
                    updatedAtMillis = now,
                ),
            )
        }
    }

    suspend fun rescheduleAllActiveReminders() {
        val active = dao.getActiveRemindersOnce()
        for (r in active) {
            val next = if (r.snoozeUntilMillis != null && r.snoozeUntilMillis > System.currentTimeMillis()) {
                r.snoozeUntilMillis
            } else {
                RecurrenceCalculator.computeNextTriggerMillis(
                    dateMillis = r.dateMillis,
                    hour = r.hour,
                    minute = r.minute,
                    repeatType = RepeatType.fromName(r.repeatType),
                    selectedWeekdays = r.parsedWeekdays(),
                    monthlyDay = r.monthlyDay,
                    yearlyMonth = r.yearlyMonth,
                    yearlyDay = r.yearlyDay,
                    customIntervalDays = r.customIntervalDays,
                    specificDates = r.parsedSpecificDates(),
                    referenceMillis = System.currentTimeMillis(),
                    strictlyAfterNow = false,
                )
            }
            val updated = r.copy(nextTriggerMillis = next)
            if (updated.nextTriggerMillis != r.nextTriggerMillis) {
                dao.updateReminder(updated)
            }
            AlarmScheduler.scheduleReminder(context, updated)
        }
    }

    suspend fun saveCustomOrEditedTask(
        taskKey: String,
        categoryId: String,
        subcategoryId: String,
        titleBn: String,
        titleEn: String,
        isOverride: Boolean,
        isFinancial: Boolean = false,
        isMedical: Boolean = false,
    ) {
        dao.upsertCustomTask(
            CustomTaskEntity(
                taskKey = taskKey,
                categoryId = categoryId,
                subcategoryId = subcategoryId,
                titleBn = titleBn.trim(),
                titleEn = titleEn.trim().ifBlank { titleBn.trim() },
                isOverride = isOverride,
                isFinancial = isFinancial,
                isMedical = isMedical,
            ),
        )
    }

    suspend fun exportBackupJson(): String {
        return BackupManager.exportToJson(
            reminders = dao.getAllRemindersOnce(),
            history = dao.getAllHistoryOnce(),
            customTasks = dao.getAllCustomTasksOnce(),
        )
    }

    suspend fun importBackupJson(jsonString: String): Int {
        val payload = BackupManager.importFromJson(jsonString)
        var count = 0
        for (r in payload.reminders) {
            saveReminder(r.copy(id = 0L))
            count++
        }
        for (h in payload.history) {
            dao.insertHistory(h)
        }
        for (c in payload.customTasks) {
            dao.upsertCustomTask(c)
        }
        return count
    }

    suspend fun deleteAllData() {
        val existing = dao.getAllRemindersOnce()
        for (r in existing) {
            AlarmScheduler.cancelReminder(context, r.id, r.parsedAdvanceDays())
        }
        dao.deleteAllReminders()
        dao.deleteAllHistory()
        dao.deleteAllCustomTasks()
    }
}
