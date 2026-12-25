package com.example.data

enum class AppLanguage(val code: String, val label: String) {
    BN("bn", "বাংলা"),
    EN("en", "English");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: BN
    }
}

enum class ThemeMode(val key: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromKey(key: String?): ThemeMode =
            entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}

enum class RepeatType(val labelBn: String, val labelEn: String) {
    ONCE("একবার", "Once"),
    DAILY("প্রতিদিন", "Daily"),
    WEEKLY("প্রতি সপ্তাহে", "Weekly"),
    SPECIFIC_WEEKDAYS("সপ্তাহের নির্দিষ্ট দিন", "Specific Weekdays"),
    BIWEEKLY("প্রতি ১৫ দিনে", "Every 15 Days"),
    MONTHLY("প্রতি মাসে", "Monthly"),
    EVERY_2_MONTHS("প্রতি ২ মাসে", "Every 2 Months"),
    EVERY_3_MONTHS("প্রতি ৩ মাসে", "Every 3 Months"),
    EVERY_6_MONTHS("প্রতি ৬ মাসে", "Every 6 Months"),
    YEARLY("প্রতি বছর", "Yearly"),
    SPECIFIC_DATES("নির্দিষ্ট তারিখগুলোতে", "Specific Dates"),
    CUSTOM_DAYS("কাস্টম পুনরাবৃত্তি", "Custom Interval");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.BN) labelBn else labelEn

    companion object {
        fun fromName(name: String?): RepeatType =
            entries.firstOrNull { it.name == name } ?: ONCE
    }
}

enum class VoiceGender(val labelBn: String, val labelEn: String) {
    MALE("পুরুষ কণ্ঠ", "Male Voice"),
    FEMALE("নারী কণ্ঠ", "Female Voice");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.BN) labelBn else labelEn

    companion object {
        fun fromName(name: String?): VoiceGender =
            entries.firstOrNull { it.name == name } ?: FEMALE
    }
}

enum class VoiceStyle(val labelBn: String, val labelEn: String) {
    SHORT("সংক্ষিপ্ত বার্তা", "Short Message"),
    DETAILED("বিস্তারিত বার্তা", "Detailed Message"),
    CUSTOM("নিজের লেখা বার্তা", "Custom Message");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.BN) labelBn else labelEn

    companion object {
        fun fromName(name: String?): VoiceStyle =
            entries.firstOrNull { it.name == name } ?: DETAILED
    }
}

enum class FoodTiming(val labelBn: String, val labelEn: String) {
    NONE("প্রযোজ্য নয়", "Not specified"),
    BEFORE_FOOD("খাবারের আগে", "Before food"),
    AFTER_FOOD("খাবারের পরে", "After food"),
    WITH_FOOD("খাবারের সাথে", "With food");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.BN) labelBn else labelEn

    companion object {
        fun fromName(name: String?): FoodTiming =
            entries.firstOrNull { it.name == name } ?: NONE
    }
}

enum class StoredStatus {
    UPCOMING,
    COMPLETED,
    PAUSED,
}

enum class DisplayStatus(val labelBn: String, val labelEn: String) {
    COMPLETED("সম্পন্ন হয়েছে", "Completed"),
    UPCOMING("বাকি আছে", "Upcoming"),
    OVERDUE("মেয়াদ উত্তীর্ণ", "Overdue"),
    PAUSED("বিরতিতে আছে", "Paused");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.BN) labelBn else labelEn
}

enum class HomeSectionFilter(val labelBn: String, val labelEn: String) {
    TODAY("আজকের কাজ", "Today"),
    TOMORROW("আগামীকালের কাজ", "Tomorrow"),
    THIS_WEEK("এই সপ্তাহের কাজ", "This Week"),
    THIS_MONTH("এই মাসের কাজ", "This Month"),
    IMPORTANT("গুরুত্বপূর্ণ কাজ", "Important"),
    PENDING("অসমাপ্ত কাজ", "Pending"),
    COMPLETED("সম্পন্ন কাজ", "Completed"),
    ALL("সব রিমাইন্ডার", "All Reminders"),
    OVERDUE("মেয়াদ উত্তীর্ণ", "Overdue");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.BN) labelBn else labelEn
}

data class CategoryDef(
    val id: String,
    val nameBn: String,
    val nameEn: String,
    val iconKey: String,
    val defaultRepeat: RepeatType,
    val isFinancialCategory: Boolean = false,
    val isMedicalCategory: Boolean = false,
    val subcategories: List<SubcategoryDef>,
) {
    fun name(lang: AppLanguage): String = if (lang == AppLanguage.BN) nameBn else nameEn
}

data class SubcategoryDef(
    val id: String,
    val nameBn: String,
    val nameEn: String,
    val tasks: List<TaskTemplate>,
) {
    fun name(lang: AppLanguage): String = if (lang == AppLanguage.BN) nameBn else nameEn
}

data class TaskTemplate(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val isFinancial: Boolean = false,
    val isMedical: Boolean = false,
    val isCustom: Boolean = false,
) {
    fun title(lang: AppLanguage): String = if (lang == AppLanguage.BN) titleBn else titleEn
}

data class AppSettings(
    val language: AppLanguage = AppLanguage.BN,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val defaultVoiceGender: VoiceGender = VoiceGender.FEMALE,
    val defaultVoiceStyle: VoiceStyle = VoiceStyle.DETAILED,
    val defaultVoiceSpeed: Float = 0.92f,
    val defaultVoiceVolume: Float = 1.0f,
    val greetingEnabled: Boolean = true,
    val repeatVoiceEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val preferredMaleVoiceName: String = "",
    val preferredFemaleVoiceName: String = "",
)
