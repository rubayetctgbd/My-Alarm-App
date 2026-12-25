package com.example.data

import java.text.DecimalFormat
import java.util.Calendar

object LocalizationUtils {
    private val bnDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    private val bnMonths = arrayOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর",
    )

    private val enMonths = arrayOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December",
    )

    private val bnDays = arrayOf(
        "রবিবার", "সোমবার", "মঙ্গলবার", "বুধবার", "বৃহস্পতিবার", "শুক্রবার", "শনিবার",
    )

    private val enDays = arrayOf(
        "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday",
    )

    val weekdayShortBn = listOf("সোম", "মঙ্গল", "বুধ", "বৃহঃ", "শুক্র", "শনি", "রবি")
    val weekdayShortEn = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    fun localizeDigits(input: String, lang: AppLanguage): String {
        if (lang != AppLanguage.BN) return input
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(bnDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun formatNumber(num: Int, lang: AppLanguage): String = localizeDigits(num.toString(), lang)

    fun formatCurrency(amount: Double, lang: AppLanguage): String {
        val df = DecimalFormat("#,##0.##")
        val formatted = df.format(amount)
        return if (lang == AppLanguage.BN) "৳${localizeDigits(formatted, lang)}" else "৳$formatted"
    }

    fun formatFullDateWithDay(timeMillis: Long, lang: AppLanguage): String {
        val cal = Calendar.getInstance().apply { timeInMillis = timeMillis }
        val dayName = if (lang == AppLanguage.BN) bnDays[cal.get(Calendar.DAY_OF_WEEK) - 1] else enDays[cal.get(Calendar.DAY_OF_WEEK) - 1]
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val month = if (lang == AppLanguage.BN) bnMonths[cal.get(Calendar.MONTH)] else enMonths[cal.get(Calendar.MONTH)]
        val year = cal.get(Calendar.YEAR)
        return if (lang == AppLanguage.BN) {
            "$dayName, ${localizeDigits("$day", lang)} $month ${localizeDigits("$year", lang)}"
        } else {
            "$dayName, $day $month $year"
        }
    }

    fun formatShortDate(timeMillis: Long, lang: AppLanguage): String {
        val cal = Calendar.getInstance().apply { timeInMillis = timeMillis }
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val month = if (lang == AppLanguage.BN) bnMonths[cal.get(Calendar.MONTH)] else enMonths[cal.get(Calendar.MONTH)].take(3)
        val year = cal.get(Calendar.YEAR)
        return if (lang == AppLanguage.BN) {
            "${localizeDigits("$day", lang)} $month ${localizeDigits("$year", lang)}"
        } else {
            "$day $month $year"
        }
    }

    fun formatDayMonth(timeMillis: Long, lang: AppLanguage): String {
        val cal = Calendar.getInstance().apply { timeInMillis = timeMillis }
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val month = if (lang == AppLanguage.BN) bnMonths[cal.get(Calendar.MONTH)] else enMonths[cal.get(Calendar.MONTH)].take(3)
        return "${formatNumber(day, lang)} $month"
    }

    fun monthName(monthOneBased: Int, lang: AppLanguage): String {
        val idx = (monthOneBased - 1).coerceIn(0, 11)
        return if (lang == AppLanguage.BN) bnMonths[idx] else enMonths[idx]
    }

    fun formatTime(hour: Int, minute: Int, lang: AppLanguage): String {
        val h12 = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        val mm = minute.toString().padStart(2, '0')
        if (lang == AppLanguage.BN) {
            val period = when (hour) {
                in 4..5 -> "ভোর"
                in 6..11 -> "সকাল"
                in 12..14 -> "দুপুর"
                in 15..17 -> "বিকেল"
                in 18..19 -> "সন্ধ্যা"
                else -> "রাত"
            }
            return "$period ${localizeDigits("$h12:$mm", lang)}"
        } else {
            val period = if (hour < 12) "AM" else "PM"
            return "$h12:$mm $period"
        }
    }

    fun formatTimeFromMillis(timeMillis: Long, lang: AppLanguage): String {
        val cal = Calendar.getInstance().apply { timeInMillis = timeMillis }
        return formatTime(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), lang)
    }

    fun greetingForNow(lang: AppLanguage, hourOfDay: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)): String {
        return if (lang == AppLanguage.BN) {
            when (hourOfDay) {
                in 4..11 -> "সুপ্রভাত, আজকের কাজে সাহায্য করতে প্রস্তুত"
                in 12..16 -> "শুভ দুপুর, আপনার কাজগুলো গুছিয়ে রাখুন"
                in 17..20 -> "শুভ সন্ধ্যা, বাকি কাজগুলো দেখে নিন"
                else -> "শুভ রাত্রি, আগামীকালের প্রস্তুতি নিন"
            }
        } else {
            when (hourOfDay) {
                in 4..11 -> "Good morning, ready to keep your day on track"
                in 12..16 -> "Good afternoon, stay calm and organized"
                in 17..20 -> "Good evening, review what remains today"
                else -> "Good night, prepare tomorrow with ease"
            }
        }
    }

    fun relativeDayLabel(targetMillis: Long, lang: AppLanguage, nowMillis: Long = System.currentTimeMillis()): String {
        val todayStart = RecurrenceCalculator.startOfDayMillis(nowMillis)
        val targetStart = RecurrenceCalculator.startOfDayMillis(targetMillis)
        val diffDays = ((targetStart - todayStart) / 86_400_000L).toInt()
        return when (diffDays) {
            0 -> if (lang == AppLanguage.BN) "আজ" else "Today"
            1 -> if (lang == AppLanguage.BN) "আগামীকাল" else "Tomorrow"
            -1 -> if (lang == AppLanguage.BN) "গতকাল" else "Yesterday"
            else -> formatDayMonth(targetMillis, lang)
        }
    }

    /**
     * Generates a polite, warm, human-sounding Bengali (or English) voice alarm script.
     * Strictly uses natural pausing with punctuation (দাঁড়ি / কমা).
     */
    fun buildVoiceMessage(
        title: String,
        voiceStyle: VoiceStyle,
        greetingEnabled: Boolean,
        customVoiceMessage: String,
        isAdvanceAlert: Boolean = false,
        advanceDaysBefore: Int = 0,
        medicineName: String = "",
        medicineDosage: String = "",
        foodTiming: FoodTiming = FoodTiming.NONE,
        amount: Double? = null,
        recipient: String = "",
        lang: AppLanguage = AppLanguage.BN,
    ): String {
        if (voiceStyle == VoiceStyle.CUSTOM && customVoiceMessage.isNotBlank()) {
            return if (greetingEnabled && !customVoiceMessage.contains("আসসালামু")) {
                val prefix = if (lang == AppLanguage.BN) "আসসালামু আলাইকুম। " else "Assalamu Alaikum. "
                prefix + customVoiceMessage.trim()
            } else {
                customVoiceMessage.trim()
            }
        }

        if (lang == AppLanguage.EN) {
            val greeting = if (greetingEnabled) "Assalamu Alaikum. " else ""
            if (isAdvanceAlert) {
                return "${greeting}Advance reminder: $title is due in $advanceDaysBefore day(s). Please prepare in advance."
            }
            return when (voiceStyle) {
                VoiceStyle.SHORT -> "${greeting}Reminder: $title."
                else -> "${greeting}Today it is time for $title. Do you remember? I am reminding you, please take care of it."
            }
        }

        val greeting = if (greetingEnabled) "আসসালামু আলাইকুম। " else ""
        if (isAdvanceAlert) {
            val dayBn = localizeDigits(advanceDaysBefore.toString(), AppLanguage.BN)
            return "${greeting}অগ্রিম রিমাইন্ডার। আর $dayBn দিন পরে আপনার $title করার তারিখ। অনুগ্রহ করে আগে থেকেই প্রস্তুতি নিয়ে রাখুন।"
        }

        val cleanTitle = title.trim()
        val extraMed = buildString {
            if (medicineName.isNotBlank()) {
                append(" ওষুধের নাম $medicineName।")
            }
            if (medicineDosage.isNotBlank()) {
                append(" নির্ধারিত মাত্রা $medicineDosage।")
            }
            if (foodTiming != FoodTiming.NONE) {
                append(" ${foodTiming.labelBn}।")
            }
        }
        val extraFinance = buildString {
            if (amount != null && amount > 0.0) {
                append(" পরিমাণ ${localizeDigits(DecimalFormat("#,##0.##").format(amount), AppLanguage.BN)} টাকা।")
            }
            if (recipient.isNotBlank()) {
                append(" প্রাপক $recipient।")
            }
        }

        return when (voiceStyle) {
            VoiceStyle.SHORT -> {
                if (extraMed.isNotBlank()) {
                    "${greeting}এখন আপনার $cleanTitle করার সময় হয়েছে।$extraMed"
                } else {
                    "${greeting}আপনার $cleanTitle করার সময় হয়েছে। দয়া করে মনে রাখবেন।"
                }
            }
            else -> {
                when {
                    cleanTitle.contains("ওষুধ") || cleanTitle.contains("ইনসুলিন") || cleanTitle.contains("ড্রপ") -> {
                        "${greeting}আজ আপনার $cleanTitle এর সময় হয়েছে।$extraMed আপনার মনে আছে তো? আমি আপনাকে মনে করিয়ে দিচ্ছি, দয়া করে নির্ধারিত নিয়ম মেনে কাজটি করে নিন।"
                    }
                    cleanTitle.contains("কিস্তি") -> {
                        "${greeting}আজ আপনার $cleanTitle পরিশোধের তারিখ।$extraFinance আপনার মনে আছে তো? দয়া করে সময়মতো কিস্তিটি পরিশোধ করুন।"
                    }
                    cleanTitle.contains("বিল") || cleanTitle.contains("ভাড়া") || cleanTitle.contains("বেতন") -> {
                        "${greeting}আজ আপনার $cleanTitle তারিখ।$extraFinance আপনার মনে আছে তো? আমি আপনাকে মনে করিয়ে দিচ্ছি, দয়া করে সময়মতো পরিশোধ করুন।"
                    }
                    cleanTitle.contains("ফোন") -> {
                        "${greeting}আজ আপনার $cleanTitle এর কথা ছিল। আপনার মনে আছে তো? আমি আপনাকে মনে করিয়ে দিচ্ছি, দয়া করে ফোনটি করে নিন।"
                    }
                    cleanTitle.contains("ডাক্তার") || cleanTitle.contains("অ্যাপয়েন্টমেন্ট") -> {
                        "${greeting}আজ আপনার $cleanTitle রয়েছে। নির্ধারিত সময়ে যাওয়ার প্রস্তুতি নিন।"
                    }
                    else -> {
                        "${greeting}আজ আপনার $cleanTitle করার তারিখ। আপনার মনে আছে তো? আমি আপনাকে মনে করিয়ে দিচ্ছি, দয়া করে কাজটি করে নিন।"
                    }
                }
            }
        }
    }

    fun buildVoiceMessageForReminder(
        reminder: ReminderEntity,
        lang: AppLanguage = AppLanguage.BN,
        isAdvanceAlert: Boolean = false,
        advanceDaysBefore: Int = 0,
    ): String {
        return buildVoiceMessage(
            title = reminder.title,
            voiceStyle = VoiceStyle.fromName(reminder.voiceStyle),
            greetingEnabled = reminder.greetingEnabled,
            customVoiceMessage = reminder.customVoiceMessage,
            isAdvanceAlert = isAdvanceAlert,
            advanceDaysBefore = advanceDaysBefore,
            medicineName = reminder.medicineName,
            medicineDosage = reminder.medicineDosage,
            foodTiming = FoodTiming.fromName(reminder.foodTiming),
            amount = reminder.amount,
            recipient = reminder.recipient,
            lang = lang,
        )
    }
}
