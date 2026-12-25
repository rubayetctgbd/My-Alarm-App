package com.example.data

import org.json.JSONArray
import org.json.JSONObject

data class BackupPayload(
    val reminders: List<ReminderEntity>,
    val history: List<ReminderHistoryEntity>,
    val customTasks: List<CustomTaskEntity>,
)

object BackupManager {
    fun exportToJson(
        reminders: List<ReminderEntity>,
        history: List<ReminderHistoryEntity>,
        customTasks: List<CustomTaskEntity>,
    ): String {
        val root = JSONObject()
        root.put("app", "My Alarm")
        root.put("version", 1)
        root.put("exportedAtMillis", System.currentTimeMillis())

        val remArray = JSONArray()
        for (r in reminders) {
            remArray.put(
                JSONObject().apply {
                    put("id", r.id)
                    put("categoryId", r.categoryId)
                    put("subcategoryNameBn", r.subcategoryNameBn)
                    put("subcategoryNameEn", r.subcategoryNameEn)
                    put("title", r.title)
                    put("description", r.description)
                    put("dateMillis", r.dateMillis)
                    put("hour", r.hour)
                    put("minute", r.minute)
                    put("nextTriggerMillis", r.nextTriggerMillis)
                    put("repeatType", r.repeatType)
                    put("selectedWeekdays", r.selectedWeekdays)
                    put("monthlyDay", r.monthlyDay)
                    put("yearlyMonth", r.yearlyMonth)
                    put("yearlyDay", r.yearlyDay)
                    put("customIntervalDays", r.customIntervalDays)
                    put("specificDatesCsv", r.specificDatesCsv)
                    put("voiceGender", r.voiceGender)
                    put("voiceStyle", r.voiceStyle)
                    put("customVoiceMessage", r.customVoiceMessage)
                    put("greetingEnabled", r.greetingEnabled)
                    put("voiceSpeed", r.voiceSpeed.toDouble())
                    put("voiceVolume", r.voiceVolume.toDouble())
                    put("repeatVoiceEnabled", r.repeatVoiceEnabled)
                    put("preferredVoiceName", r.preferredVoiceName)
                    put("advanceDaysCsv", r.advanceDaysCsv)
                    put("status", r.status)
                    put("isImportant", r.isImportant)
                    put("isFinancial", r.isFinancial)
                    if (r.amount != null) put("amount", r.amount)
                    put("recipient", r.recipient)
                    put("paymentReference", r.paymentReference)
                    put("isPaid", r.isPaid)
                    if (r.paidAtMillis != null) put("paidAtMillis", r.paidAtMillis)
                    put("medicineName", r.medicineName)
                    put("medicineDosage", r.medicineDosage)
                    put("foodTiming", r.foodTiming)
                    put("createdAtMillis", r.createdAtMillis)
                    put("updatedAtMillis", r.updatedAtMillis)
                },
            )
        }
        root.put("reminders", remArray)

        val histArray = JSONArray()
        for (h in history) {
            histArray.put(
                JSONObject().apply {
                    put("reminderId", h.reminderId)
                    put("categoryId", h.categoryId)
                    put("title", h.title)
                    put("actionType", h.actionType)
                    if (h.amount != null) put("amount", h.amount)
                    put("recipient", h.recipient)
                    put("paymentReference", h.paymentReference)
                    put("occurredAtMillis", h.occurredAtMillis)
                },
            )
        }
        root.put("history", histArray)

        val customArray = JSONArray()
        for (c in customTasks) {
            customArray.put(
                JSONObject().apply {
                    put("taskKey", c.taskKey)
                    put("categoryId", c.categoryId)
                    put("subcategoryId", c.subcategoryId)
                    put("titleBn", c.titleBn)
                    put("titleEn", c.titleEn)
                    put("isOverride", c.isOverride)
                    put("isFinancial", c.isFinancial)
                    put("isMedical", c.isMedical)
                    put("createdAtMillis", c.createdAtMillis)
                },
            )
        }
        root.put("customTasks", customArray)

        return root.toString(2)
    }

    fun importFromJson(jsonString: String): BackupPayload {
        val root = JSONObject(jsonString)
        val reminders = mutableListOf<ReminderEntity>()
        val remArray = root.optJSONArray("reminders") ?: JSONArray()
        for (i in 0 until remArray.length()) {
            val o = remArray.getJSONObject(i)
            reminders.add(
                ReminderEntity(
                    id = 0L, // re-generate IDs safely on restore to avoid collisions
                    categoryId = o.optString("categoryId", "custom"),
                    subcategoryNameBn = o.optString("subcategoryNameBn", ""),
                    subcategoryNameEn = o.optString("subcategoryNameEn", ""),
                    title = o.getString("title"),
                    description = o.optString("description", ""),
                    dateMillis = o.optLong("dateMillis", System.currentTimeMillis()),
                    hour = o.optInt("hour", 8),
                    minute = o.optInt("minute", 0),
                    nextTriggerMillis = o.optLong("nextTriggerMillis", System.currentTimeMillis()),
                    repeatType = o.optString("repeatType", RepeatType.ONCE.name),
                    selectedWeekdays = o.optString("selectedWeekdays", ""),
                    monthlyDay = o.optInt("monthlyDay", 1),
                    yearlyMonth = o.optInt("yearlyMonth", 1),
                    yearlyDay = o.optInt("yearlyDay", 1),
                    customIntervalDays = o.optInt("customIntervalDays", 1),
                    specificDatesCsv = o.optString("specificDatesCsv", ""),
                    voiceGender = o.optString("voiceGender", VoiceGender.FEMALE.name),
                    voiceStyle = o.optString("voiceStyle", VoiceStyle.DETAILED.name),
                    customVoiceMessage = o.optString("customVoiceMessage", ""),
                    greetingEnabled = o.optBoolean("greetingEnabled", true),
                    voiceSpeed = o.optDouble("voiceSpeed", 0.92).toFloat(),
                    voiceVolume = o.optDouble("voiceVolume", 1.0).toFloat(),
                    repeatVoiceEnabled = o.optBoolean("repeatVoiceEnabled", true),
                    preferredVoiceName = o.optString("preferredVoiceName", ""),
                    advanceDaysCsv = o.optString("advanceDaysCsv", ""),
                    status = o.optString("status", StoredStatus.UPCOMING.name),
                    isImportant = o.optBoolean("isImportant", false),
                    isFinancial = o.optBoolean("isFinancial", false),
                    amount = if (o.has("amount") && !o.isNull("amount")) o.optDouble("amount") else null,
                    recipient = o.optString("recipient", ""),
                    paymentReference = o.optString("paymentReference", ""),
                    isPaid = o.optBoolean("isPaid", false),
                    paidAtMillis = if (o.has("paidAtMillis") && !o.isNull("paidAtMillis")) o.optLong("paidAtMillis") else null,
                    medicineName = o.optString("medicineName", ""),
                    medicineDosage = o.optString("medicineDosage", ""),
                    foodTiming = o.optString("foodTiming", FoodTiming.NONE.name),
                    createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis()),
                    updatedAtMillis = System.currentTimeMillis(),
                ),
            )
        }

        val history = mutableListOf<ReminderHistoryEntity>()
        val histArray = root.optJSONArray("history") ?: JSONArray()
        for (i in 0 until histArray.length()) {
            val o = histArray.getJSONObject(i)
            history.add(
                ReminderHistoryEntity(
                    reminderId = o.optLong("reminderId", 0L),
                    categoryId = o.optString("categoryId", "custom"),
                    title = o.optString("title", ""),
                    actionType = o.optString("actionType", "COMPLETED"),
                    amount = if (o.has("amount") && !o.isNull("amount")) o.optDouble("amount") else null,
                    recipient = o.optString("recipient", ""),
                    paymentReference = o.optString("paymentReference", ""),
                    occurredAtMillis = o.optLong("occurredAtMillis", System.currentTimeMillis()),
                ),
            )
        }

        val customTasks = mutableListOf<CustomTaskEntity>()
        val customArray = root.optJSONArray("customTasks") ?: JSONArray()
        for (i in 0 until customArray.length()) {
            val o = customArray.getJSONObject(i)
            customTasks.add(
                CustomTaskEntity(
                    taskKey = o.getString("taskKey"),
                    categoryId = o.optString("categoryId", "custom"),
                    subcategoryId = o.optString("subcategoryId", "custom_all"),
                    titleBn = o.optString("titleBn", ""),
                    titleEn = o.optString("titleEn", ""),
                    isOverride = o.optBoolean("isOverride", false),
                    isFinancial = o.optBoolean("isFinancial", false),
                    isMedical = o.optBoolean("isMedical", false),
                    createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis()),
                ),
            )
        }

        return BackupPayload(reminders, history, customTasks)
    }
}
