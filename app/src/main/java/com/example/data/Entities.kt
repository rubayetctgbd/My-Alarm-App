package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val categoryId: String,
    val subcategoryNameBn: String,
    val subcategoryNameEn: String,
    val title: String,
    val description: String = "",
    val dateMillis: Long,
    val hour: Int,
    val minute: Int,
    val nextTriggerMillis: Long,
    val repeatType: String = RepeatType.ONCE.name,
    /** Comma-separated ISO weekdays (1=Monday .. 7=Sunday). */
    val selectedWeekdays: String = "",
    val monthlyDay: Int = 1,
    val yearlyMonth: Int = 1,
    val yearlyDay: Int = 1,
    val customIntervalDays: Int = 1,
    /** Comma-separated yyyy-MM-dd strings for SPECIFIC_DATES. */
    val specificDatesCsv: String = "",
    val voiceGender: String = VoiceGender.FEMALE.name,
    val voiceStyle: String = VoiceStyle.DETAILED.name,
    val customVoiceMessage: String = "",
    val greetingEnabled: Boolean = true,
    val voiceSpeed: Float = 0.92f,
    val voiceVolume: Float = 1.0f,
    val repeatVoiceEnabled: Boolean = true,
    val preferredVoiceName: String = "",
    /** Comma-separated advance alert days before due date, e.g. "1,3,7". */
    val advanceDaysCsv: String = "",
    val status: String = StoredStatus.UPCOMING.name,
    val isImportant: Boolean = false,
    val isFinancial: Boolean = false,
    val amount: Double? = null,
    val recipient: String = "",
    val paymentReference: String = "",
    val isPaid: Boolean = false,
    val paidAtMillis: Long? = null,
    val medicineName: String = "",
    val medicineDosage: String = "",
    val foodTiming: String = FoodTiming.NONE.name,
    val snoozeUntilMillis: Long? = null,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis(),
) {
    fun effectiveDisplayStatus(nowMillis: Long = System.currentTimeMillis()): DisplayStatus {
        return when (status) {
            StoredStatus.COMPLETED.name -> DisplayStatus.COMPLETED
            StoredStatus.PAUSED.name -> DisplayStatus.PAUSED
            else -> {
                val target = snoozeUntilMillis ?: nextTriggerMillis
                if (target < nowMillis) DisplayStatus.OVERDUE else DisplayStatus.UPCOMING
            }
        }
    }

    fun parsedAdvanceDays(): List<Int> =
        advanceDaysCsv.split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .filter { it > 0 }
            .distinct()
            .sorted()

    fun parsedWeekdays(): Set<Int> =
        selectedWeekdays.split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .filter { it in 1..7 }
            .toSet()

    fun parsedSpecificDates(): List<String> =
        specificDatesCsv.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .sorted()
}

@Entity(tableName = "reminder_history")
data class ReminderHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val reminderId: Long,
    val categoryId: String,
    val title: String,
    val actionType: String, // "COMPLETED", "PAID", "DISMISSED_TODAY"
    val amount: Double? = null,
    val recipient: String = "",
    val paymentReference: String = "",
    val occurredAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "custom_tasks")
data class CustomTaskEntity(
    @PrimaryKey val taskKey: String,
    val categoryId: String,
    val subcategoryId: String,
    val titleBn: String,
    val titleEn: String,
    val isOverride: Boolean = false,
    val isFinancial: Boolean = false,
    val isMedical: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
)
