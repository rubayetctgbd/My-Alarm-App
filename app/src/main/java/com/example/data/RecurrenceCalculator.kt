package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.min

/**
 * Pure JVM Calendar-based recurrence calculator compatible with API 24+
 * and timezone/DST changes.
 */
object RecurrenceCalculator {
    private val dateKeyFormat get() = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun startOfDayMillis(timeMillis: Long): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = timeMillis
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun endOfDayMillis(timeMillis: Long): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = timeMillis
        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        cal.set(Calendar.MILLISECOND, 999)
        return cal.timeInMillis
    }

    fun combineDateAndTime(dateMillis: Long, hour: Int, minute: Int): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = dateMillis
        cal.set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
        cal.set(Calendar.MINUTE, minute.coerceIn(0, 59))
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun formatDateKey(timeMillis: Long): String = dateKeyFormat.format(Date(timeMillis))

    fun parseDateKey(key: String): Long? {
        return try {
            dateKeyFormat.parse(key)?.time
        } catch (_: Exception) {
            null
        }
    }

    /** Convert Calendar.DAY_OF_WEEK (Sun=1..Sat=7) to ISO weekday (Mon=1..Sun=7). */
    fun toIsoWeekday(calendarDayOfWeek: Int): Int {
        return when (calendarDayOfWeek) {
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            Calendar.SATURDAY -> 6
            Calendar.SUNDAY -> 7
            else -> 1
        }
    }

    /**
     * Compute the next trigger timestamp >= nowMillis (or initial scheduled timestamp for ONCE).
     * When [strictlyAfterNow] is true, returns the next future occurrence strictly after [referenceMillis].
     */
    fun computeNextTriggerMillis(
        dateMillis: Long,
        hour: Int,
        minute: Int,
        repeatType: RepeatType,
        selectedWeekdays: Set<Int> = emptySet(),
        monthlyDay: Int = 1,
        yearlyMonth: Int = 1,
        yearlyDay: Int = 1,
        customIntervalDays: Int = 1,
        specificDates: List<String> = emptyList(),
        referenceMillis: Long = System.currentTimeMillis(),
        strictlyAfterNow: Boolean = false,
    ): Long {
        val threshold = if (strictlyAfterNow) referenceMillis + 1_000L else referenceMillis
        val baseCandidate = combineDateAndTime(dateMillis, hour, minute)

        return when (repeatType) {
            RepeatType.ONCE -> baseCandidate

            RepeatType.DAILY -> advanceByDays(baseCandidate, 1, threshold)

            RepeatType.WEEKLY -> advanceByDays(baseCandidate, 7, threshold)

            RepeatType.BIWEEKLY -> advanceByDays(baseCandidate, 15, threshold)

            RepeatType.CUSTOM_DAYS -> advanceByDays(baseCandidate, customIntervalDays.coerceAtLeast(1), threshold)

            RepeatType.SPECIFIC_WEEKDAYS -> {
                val days = if (selectedWeekdays.isEmpty()) {
                    val cal = Calendar.getInstance().apply { timeInMillis = baseCandidate }
                    setOf(toIsoWeekday(cal.get(Calendar.DAY_OF_WEEK)))
                } else {
                    selectedWeekdays
                }
                val cal = Calendar.getInstance()
                cal.timeInMillis = maxOf(startOfDayMillis(baseCandidate), startOfDayMillis(threshold))
                for (offset in 0..14) {
                    val checkCal = cal.clone() as Calendar
                    checkCal.add(Calendar.DAY_OF_YEAR, offset)
                    checkCal.set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
                    checkCal.set(Calendar.MINUTE, minute.coerceIn(0, 59))
                    checkCal.set(Calendar.SECOND, 0)
                    checkCal.set(Calendar.MILLISECOND, 0)
                    val iso = toIsoWeekday(checkCal.get(Calendar.DAY_OF_WEEK))
                    if (iso in days && checkCal.timeInMillis >= threshold) {
                        return checkCal.timeInMillis
                    }
                }
                advanceByDays(baseCandidate, 7, threshold)
            }

            RepeatType.MONTHLY -> advanceByMonths(baseCandidate, 1, monthlyDay.coerceIn(1, 31), hour, minute, threshold)

            RepeatType.EVERY_2_MONTHS -> advanceByMonths(baseCandidate, 2, monthlyDay.coerceIn(1, 31), hour, minute, threshold)

            RepeatType.EVERY_3_MONTHS -> advanceByMonths(baseCandidate, 3, monthlyDay.coerceIn(1, 31), hour, minute, threshold)

            RepeatType.EVERY_6_MONTHS -> advanceByMonths(baseCandidate, 6, monthlyDay.coerceIn(1, 31), hour, minute, threshold)

            RepeatType.YEARLY -> advanceYearly(yearlyMonth.coerceIn(1, 12), yearlyDay.coerceIn(1, 31), hour, minute, threshold)

            RepeatType.SPECIFIC_DATES -> {
                val futureDates = specificDates
                    .mapNotNull { parseDateKey(it) }
                    .map { combineDateAndTime(it, hour, minute) }
                    .sorted()
                futureDates.firstOrNull { it >= threshold } ?: futureDates.lastOrNull() ?: baseCandidate
            }
        }
    }

    fun computeNextOccurrenceAfterCompletion(
        reminder: ReminderEntity,
        nowMillis: Long = System.currentTimeMillis(),
    ): Long? {
        val repeat = RepeatType.fromName(reminder.repeatType)
        if (repeat == RepeatType.ONCE) return null
        if (repeat == RepeatType.SPECIFIC_DATES) {
            val next = reminder.parsedSpecificDates()
                .mapNotNull { parseDateKey(it) }
                .map { combineDateAndTime(it, reminder.hour, reminder.minute) }
                .sorted()
                .firstOrNull { it > maxOf(reminder.nextTriggerMillis, nowMillis) + 60_000L }
            return next
        }
        return computeNextTriggerMillis(
            dateMillis = reminder.dateMillis,
            hour = reminder.hour,
            minute = reminder.minute,
            repeatType = repeat,
            selectedWeekdays = reminder.parsedWeekdays(),
            monthlyDay = reminder.monthlyDay,
            yearlyMonth = reminder.yearlyMonth,
            yearlyDay = reminder.yearlyDay,
            customIntervalDays = reminder.customIntervalDays,
            specificDates = reminder.parsedSpecificDates(),
            referenceMillis = maxOf(reminder.nextTriggerMillis, nowMillis),
            strictlyAfterNow = true,
        )
    }

    private fun advanceByDays(baseMillis: Long, stepDays: Int, threshold: Long): Long {
        if (baseMillis >= threshold) return baseMillis
        val cal = Calendar.getInstance()
        cal.timeInMillis = baseMillis
        val diffDays = ((threshold - baseMillis) / 86_400_000L).toInt()
        val jumps = (diffDays / stepDays).coerceAtLeast(0)
        cal.add(Calendar.DAY_OF_YEAR, jumps * stepDays)
        var guard = 0
        while (cal.timeInMillis < threshold && guard < 10_000) {
            cal.add(Calendar.DAY_OF_YEAR, stepDays)
            guard++
        }
        return cal.timeInMillis
    }

    private fun advanceByMonths(
        baseMillis: Long,
        stepMonths: Int,
        targetDay: Int,
        hour: Int,
        minute: Int,
        threshold: Long,
    ): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = baseMillis
        setClampedDayOfMonth(cal, targetDay)
        cal.set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
        cal.set(Calendar.MINUTE, minute.coerceIn(0, 59))
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        var guard = 0
        while (cal.timeInMillis < threshold && guard < 600) {
            cal.set(Calendar.DAY_OF_MONTH, 1)
            cal.add(Calendar.MONTH, stepMonths)
            setClampedDayOfMonth(cal, targetDay)
            cal.set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            cal.set(Calendar.MINUTE, minute.coerceIn(0, 59))
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            guard++
        }
        return cal.timeInMillis
    }

    private fun advanceYearly(
        monthOneBased: Int,
        targetDay: Int,
        hour: Int,
        minute: Int,
        threshold: Long,
    ): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = threshold
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.MONTH, (monthOneBased - 1).coerceIn(0, 11))
        setClampedDayOfMonth(cal, targetDay)
        cal.set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
        cal.set(Calendar.MINUTE, minute.coerceIn(0, 59))
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        if (cal.timeInMillis < threshold) {
            cal.set(Calendar.DAY_OF_MONTH, 1)
            cal.add(Calendar.YEAR, 1)
            cal.set(Calendar.MONTH, (monthOneBased - 1).coerceIn(0, 11))
            setClampedDayOfMonth(cal, targetDay)
        }
        return cal.timeInMillis
    }

    private fun setClampedDayOfMonth(cal: Calendar, desiredDay: Int) {
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        cal.set(Calendar.DAY_OF_MONTH, min(desiredDay.coerceAtLeast(1), maxDay))
    }
}
