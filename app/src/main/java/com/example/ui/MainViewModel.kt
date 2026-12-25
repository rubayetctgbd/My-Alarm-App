package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.MyAlarmApp
import com.example.alarm.BengaliVoiceEngine
import com.example.alarm.VoiceEngineStatus
import com.example.data.AppLanguage
import com.example.data.AppSettings
import com.example.data.CategoryCatalog
import com.example.data.CategoryDef
import com.example.data.DisplayStatus
import com.example.data.HomeSectionFilter
import com.example.data.RecurrenceCalculator
import com.example.data.ReminderEntity
import com.example.data.ReminderHistoryEntity
import com.example.data.RepeatType
import com.example.data.StoredStatus
import com.example.data.ThemeMode
import com.example.data.VoiceGender
import com.example.data.VoiceStyle
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class SetupDraft(
    val editingId: Long = 0L,
    val categoryId: String = "daily",
    val subcategoryNameBn: String = "",
    val subcategoryNameEn: String = "",
    val title: String = "",
    val description: String = "",
    val dateMillis: Long = RecurrenceCalculator.startOfDayMillis(System.currentTimeMillis()),
    val hour: Int = (Calendar.getInstance().get(Calendar.HOUR_OF_DAY) + 1) % 24,
    val minute: Int = 0,
    val repeatType: RepeatType = RepeatType.ONCE,
    val selectedWeekdays: Set<Int> = emptySet(),
    val monthlyDay: Int = Calendar.getInstance().get(Calendar.DAY_OF_MONTH),
    val yearlyMonth: Int = Calendar.getInstance().get(Calendar.MONTH) + 1,
    val yearlyDay: Int = Calendar.getInstance().get(Calendar.DAY_OF_MONTH),
    val customIntervalDays: Int = 2,
    val specificDates: List<String> = emptyList(),
    val voiceGender: VoiceGender = VoiceGender.FEMALE,
    val voiceStyle: VoiceStyle = VoiceStyle.DETAILED,
    val customVoiceMessage: String = "",
    val greetingEnabled: Boolean = true,
    val voiceSpeed: Float = 0.92f,
    val voiceVolume: Float = 1.0f,
    val repeatVoiceEnabled: Boolean = true,
    val preferredVoiceName: String = "",
    val advanceDays: Set<Int> = emptySet(),
    val isImportant: Boolean = false,
    val isFinancial: Boolean = false,
    val amountText: String = "",
    val recipient: String = "",
    val paymentReference: String = "",
    val isMedical: Boolean = false,
    val medicineName: String = "",
    val medicineDosage: String = "",
    val foodTimingName: String = "NONE",
)

data class DashboardStats(
    val todayTotal: Int = 0,
    val tomorrowTotal: Int = 0,
    val weekTotal: Int = 0,
    val monthTotal: Int = 0,
    val importantCount: Int = 0,
    val pendingCount: Int = 0,
    val completedCount: Int = 0,
    val overdueCount: Int = 0,
    val allCount: Int = 0,
    val upcomingBillsTotal: Double = 0.0,
    val paidBillsTotal: Double = 0.0,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val container = (application as MyAlarmApp).container
    private val repository = container.repository
    private val settingsStore = container.settingsDataStore
    val voiceEngine: BengaliVoiceEngine = container.previewVoiceEngine

    val settings: StateFlow<AppSettings> = settingsStore.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())

    val reminders: StateFlow<List<ReminderEntity>> = repository.allReminders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val history: StateFlow<List<ReminderHistoryEntity>> = repository.history
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val categories: StateFlow<List<CategoryDef>> = repository.customTasks
        .combine(MutableStateFlow(Unit)) { custom, _ ->
            CategoryCatalog.mergeWithCustomTasks(custom)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CategoryCatalog.allCategories)

    val voiceStatus: StateFlow<VoiceEngineStatus> = voiceEngine.status
    val isSpeaking: StateFlow<Boolean> = voiceEngine.isSpeaking

    private val _selectedHomeSection = MutableStateFlow(HomeSectionFilter.ALL)
    val selectedHomeSection: StateFlow<HomeSectionFilter> = _selectedHomeSection.asStateFlow()

    private val _setupDraft = MutableStateFlow(SetupDraft())
    val setupDraft: StateFlow<SetupDraft> = _setupDraft.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessage = _toastMessage.asSharedFlow()

    val stats: StateFlow<DashboardStats> = combine(reminders, history) { list, hist ->
        computeStats(list, hist)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardStats())

    private fun computeStats(list: List<ReminderEntity>, hist: List<ReminderHistoryEntity>): DashboardStats {
        val now = System.currentTimeMillis()
        val todayStart = RecurrenceCalculator.startOfDayMillis(now)
        val todayEnd = RecurrenceCalculator.endOfDayMillis(now)
        val tomorrowStart = todayStart + 86_400_000L
        val tomorrowEnd = todayEnd + 86_400_000L
        val weekEnd = todayEnd + (6 * 86_400_000L)
        val monthEnd = todayEnd + (30 * 86_400_000L)

        var today = 0
        var tomorrow = 0
        var week = 0
        var month = 0
        var important = 0
        var pending = 0
        var completed = 0
        var overdue = 0
        var upcomingBills = 0.0
        var paidBills = 0.0

        for (r in list) {
            val status = r.effectiveDisplayStatus(now)
            val target = r.snoozeUntilMillis ?: r.nextTriggerMillis
            when (status) {
                DisplayStatus.COMPLETED -> completed++
                DisplayStatus.OVERDUE -> {
                    overdue++
                    pending++
                }
                DisplayStatus.UPCOMING -> pending++
                DisplayStatus.PAUSED -> {}
            }
            if (r.isImportant && status != DisplayStatus.COMPLETED) important++
            if (target in todayStart..todayEnd && r.status != StoredStatus.PAUSED.name) today++
            if (target in tomorrowStart..tomorrowEnd && status == DisplayStatus.UPCOMING) tomorrow++
            if (target in todayStart..weekEnd && status == DisplayStatus.UPCOMING) week++
            if (target in todayStart..monthEnd && status == DisplayStatus.UPCOMING) month++

            if (r.isFinancial) {
                val amt = r.amount ?: 0.0
                if (status == DisplayStatus.COMPLETED || r.isPaid) {
                    paidBills += amt
                } else if (status != DisplayStatus.PAUSED) {
                    upcomingBills += amt
                }
            }
        }

        // Include recurring paid history amounts if not duplicated in active completed list
        val histPaid = hist.filter { it.actionType == "PAID" && (it.amount ?: 0.0) > 0.0 }.sumOf { it.amount ?: 0.0 }
        val finalPaid = maxOf(paidBills, histPaid)

        return DashboardStats(
            todayTotal = today,
            tomorrowTotal = tomorrow,
            weekTotal = week,
            monthTotal = month,
            importantCount = important,
            pendingCount = pending,
            completedCount = maxOf(completed, hist.count { it.actionType == "COMPLETED" || it.actionType == "PAID" }),
            overdueCount = overdue,
            allCount = list.size,
            upcomingBillsTotal = upcomingBills,
            paidBillsTotal = finalPaid,
        )
    }

    fun selectHomeSection(section: HomeSectionFilter) {
        _selectedHomeSection.value = section
    }

    fun prepareNewReminder(
        categoryId: String,
        subcategoryNameBn: String,
        subcategoryNameEn: String,
        title: String,
        isFinancial: Boolean,
        isMedical: Boolean,
    ) {
        val cat = CategoryCatalog.categoryById(categoryId)
        val s = settings.value
        val cal = Calendar.getInstance()
        val nextHour = (cal.get(Calendar.HOUR_OF_DAY) + 1) % 24
        val startDate = RecurrenceCalculator.startOfDayMillis(
            if (nextHour == 0) cal.timeInMillis + 86_400_000L else cal.timeInMillis,
        )
        _setupDraft.value = SetupDraft(
            editingId = 0L,
            categoryId = categoryId,
            subcategoryNameBn = subcategoryNameBn,
            subcategoryNameEn = subcategoryNameEn,
            title = title,
            dateMillis = startDate,
            hour = nextHour,
            minute = 0,
            repeatType = cat.defaultRepeat,
            monthlyDay = cal.get(Calendar.DAY_OF_MONTH),
            yearlyMonth = cal.get(Calendar.MONTH) + 1,
            yearlyDay = cal.get(Calendar.DAY_OF_MONTH),
            voiceGender = s.defaultVoiceGender,
            voiceStyle = s.defaultVoiceStyle,
            greetingEnabled = s.greetingEnabled,
            voiceSpeed = s.defaultVoiceSpeed,
            voiceVolume = s.defaultVoiceVolume,
            repeatVoiceEnabled = s.repeatVoiceEnabled,
            preferredVoiceName = if (s.defaultVoiceGender == VoiceGender.MALE) s.preferredMaleVoiceName else s.preferredFemaleVoiceName,
            advanceDays = if (isFinancial || cat.id == "yearly") setOf(1, 3, 7) else emptySet(),
            isImportant = isFinancial || isMedical || cat.id == "date_based",
            isFinancial = isFinancial || cat.isFinancialCategory,
            isMedical = isMedical || cat.isMedicalCategory,
        )
    }

    fun prepareEditReminder(reminder: ReminderEntity) {
        val cat = CategoryCatalog.categoryById(reminder.categoryId)
        _setupDraft.value = SetupDraft(
            editingId = reminder.id,
            categoryId = reminder.categoryId,
            subcategoryNameBn = reminder.subcategoryNameBn,
            subcategoryNameEn = reminder.subcategoryNameEn,
            title = reminder.title,
            description = reminder.description,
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
            voiceGender = VoiceGender.fromName(reminder.voiceGender),
            voiceStyle = VoiceStyle.fromName(reminder.voiceStyle),
            customVoiceMessage = reminder.customVoiceMessage,
            greetingEnabled = reminder.greetingEnabled,
            voiceSpeed = reminder.voiceSpeed,
            voiceVolume = reminder.voiceVolume,
            repeatVoiceEnabled = reminder.repeatVoiceEnabled,
            preferredVoiceName = reminder.preferredVoiceName,
            advanceDays = reminder.parsedAdvanceDays().toSet(),
            isImportant = reminder.isImportant,
            isFinancial = reminder.isFinancial,
            amountText = reminder.amount?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() } ?: "",
            recipient = reminder.recipient,
            paymentReference = reminder.paymentReference,
            isMedical = cat.isMedicalCategory || reminder.medicineName.isNotBlank() || reminder.medicineDosage.isNotBlank(),
            medicineName = reminder.medicineName,
            medicineDosage = reminder.medicineDosage,
            foodTimingName = reminder.foodTiming,
        )
    }

    fun updateDraft(transform: (SetupDraft) -> SetupDraft) {
        _setupDraft.value = transform(_setupDraft.value)
    }

    fun saveDraft(onSaved: () -> Unit) {
        val d = _setupDraft.value
        val trimmedTitle = d.title.trim()
        if (trimmedTitle.isEmpty()) {
            _toastMessage.tryEmit(
                if (settings.value.language == AppLanguage.BN) "কাজের নাম লিখুন" else "Please enter a task name",
            )
            return
        }
        viewModelScope.launch {
            val entity = ReminderEntity(
                id = d.editingId,
                categoryId = d.categoryId,
                subcategoryNameBn = d.subcategoryNameBn,
                subcategoryNameEn = d.subcategoryNameEn,
                title = trimmedTitle,
                description = d.description.trim(),
                dateMillis = d.dateMillis,
                hour = d.hour,
                minute = d.minute,
                nextTriggerMillis = d.dateMillis,
                repeatType = d.repeatType.name,
                selectedWeekdays = d.selectedWeekdays.sorted().joinToString(","),
                monthlyDay = d.monthlyDay,
                yearlyMonth = d.yearlyMonth,
                yearlyDay = d.yearlyDay,
                customIntervalDays = d.customIntervalDays.coerceAtLeast(1),
                specificDatesCsv = d.specificDates.sorted().joinToString(","),
                voiceGender = d.voiceGender.name,
                voiceStyle = d.voiceStyle.name,
                customVoiceMessage = d.customVoiceMessage.trim(),
                greetingEnabled = d.greetingEnabled,
                voiceSpeed = d.voiceSpeed,
                voiceVolume = d.voiceVolume,
                repeatVoiceEnabled = d.repeatVoiceEnabled,
                preferredVoiceName = d.preferredVoiceName,
                advanceDaysCsv = d.advanceDays.filter { it > 0 }.sorted().joinToString(","),
                status = StoredStatus.UPCOMING.name,
                isImportant = d.isImportant,
                isFinancial = d.isFinancial,
                amount = d.amountText.trim().toDoubleOrNull(),
                recipient = d.recipient.trim(),
                paymentReference = d.paymentReference.trim(),
                medicineName = d.medicineName.trim(),
                medicineDosage = d.medicineDosage.trim(),
                foodTiming = d.foodTimingName,
            )
            repository.saveReminder(entity)
            _toastMessage.tryEmit(
                if (settings.value.language == AppLanguage.BN) "রিমাইন্ডার সফলভাবে সংরক্ষণ হয়েছে" else "Reminder saved successfully",
            )
            onSaved()
        }
    }

    fun saveQuickCustomVoiceReminder(
        message: String,
        dateMillis: Long,
        hour: Int,
        minute: Int,
        voiceGender: VoiceGender,
        repeatType: RepeatType,
        onSaved: () -> Unit,
    ) {
        val clean = message.trim()
        if (clean.isEmpty()) {
            _toastMessage.tryEmit(
                if (settings.value.language == AppLanguage.BN) "অনুগ্রহ করে বার্তাটি লিখুন" else "Please enter your reminder message",
            )
            return
        }
        viewModelScope.launch {
            val s = settings.value
            val entity = ReminderEntity(
                categoryId = "custom",
                subcategoryNameBn = "কাস্টম ভয়েস রিমাইন্ডার",
                subcategoryNameEn = "Custom Voice Reminder",
                title = clean.take(60),
                description = clean,
                dateMillis = dateMillis,
                hour = hour,
                minute = minute,
                nextTriggerMillis = dateMillis,
                repeatType = repeatType.name,
                voiceGender = voiceGender.name,
                voiceStyle = VoiceStyle.CUSTOM.name,
                customVoiceMessage = clean,
                greetingEnabled = s.greetingEnabled,
                voiceSpeed = s.defaultVoiceSpeed,
                voiceVolume = s.defaultVoiceVolume,
                repeatVoiceEnabled = s.repeatVoiceEnabled,
                preferredVoiceName = if (voiceGender == VoiceGender.MALE) s.preferredMaleVoiceName else s.preferredFemaleVoiceName,
                status = StoredStatus.UPCOMING.name,
            )
            repository.saveReminder(entity)
            _toastMessage.tryEmit(
                if (s.language == AppLanguage.BN) "ভয়েস রিমাইন্ডার তৈরি হয়েছে" else "Voice reminder created",
            )
            onSaved()
        }
    }

    fun markCompleted(id: Long) {
        viewModelScope.launch {
            repository.markCompleted(id)
            _toastMessage.tryEmit(
                if (settings.value.language == AppLanguage.BN) "সম্পন্ন হিসেবে চিহ্নিত হয়েছে" else "Marked as completed",
            )
        }
    }

    fun markPaymentPaid(id: Long) {
        viewModelScope.launch {
            repository.markPaymentPaid(id)
            _toastMessage.tryEmit(
                if (settings.value.language == AppLanguage.BN) "পরিশোধিত হিসেবে সংরক্ষণ হয়েছে" else "Marked as paid",
            )
        }
    }

    fun snoozeReminder(id: Long, minutes: Int) {
        viewModelScope.launch {
            repository.snoozeReminder(id, minutes)
            _toastMessage.tryEmit(
                if (settings.value.language == AppLanguage.BN) "$minutes মিনিট পরে মনে করিয়ে দেবে" else "Snoozed for $minutes minutes",
            )
        }
    }

    fun pauseReminder(reminder: ReminderEntity) {
        viewModelScope.launch { repository.pauseReminder(reminder) }
    }

    fun resumeReminder(reminder: ReminderEntity) {
        viewModelScope.launch { repository.resumeReminder(reminder) }
    }

    fun duplicateReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            repository.duplicateReminder(reminder)
            _toastMessage.tryEmit(
                if (settings.value.language == AppLanguage.BN) "কপি তৈরি হয়েছে" else "Reminder duplicated",
            )
        }
    }

    fun deleteReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            repository.deleteReminder(reminder)
            _toastMessage.tryEmit(
                if (settings.value.language == AppLanguage.BN) "রিমাইন্ডার মুছে ফেলা হয়েছে" else "Reminder deleted",
            )
        }
    }

    fun addCustomTaskToCategory(
        categoryId: String,
        subcategoryId: String,
        titleBn: String,
        titleEn: String,
    ) {
        if (titleBn.isBlank()) return
        val key = "custom_${System.currentTimeMillis()}"
        val cat = CategoryCatalog.categoryById(categoryId)
        viewModelScope.launch {
            repository.saveCustomOrEditedTask(
                taskKey = key,
                categoryId = categoryId,
                subcategoryId = subcategoryId,
                titleBn = titleBn,
                titleEn = titleEn.ifBlank { titleBn },
                isOverride = false,
                isFinancial = cat.isFinancialCategory,
                isMedical = cat.isMedicalCategory,
            )
            _toastMessage.tryEmit(
                if (settings.value.language == AppLanguage.BN) "নতুন কাজ যোগ হয়েছে" else "Custom task added",
            )
        }
    }

    fun editTaskTemplateName(
        taskId: String,
        categoryId: String,
        subcategoryId: String,
        newTitleBn: String,
        newTitleEn: String,
    ) {
        if (newTitleBn.isBlank()) return
        viewModelScope.launch {
            repository.saveCustomOrEditedTask(
                taskKey = taskId,
                categoryId = categoryId,
                subcategoryId = subcategoryId,
                titleBn = newTitleBn,
                titleEn = newTitleEn.ifBlank { newTitleBn },
                isOverride = true,
            )
            _toastMessage.tryEmit(
                if (settings.value.language == AppLanguage.BN) "কাজের নাম আপডেট হয়েছে" else "Task name updated",
            )
        }
    }

    fun previewVoice(
        text: String,
        gender: VoiceGender,
        speed: Float = settings.value.defaultVoiceSpeed,
        volume: Float = settings.value.defaultVoiceVolume,
        preferredVoiceName: String = "",
    ) {
        val s = settings.value
        val resolvedVoice = preferredVoiceName.ifBlank {
            if (gender == VoiceGender.MALE) s.preferredMaleVoiceName else s.preferredFemaleVoiceName
        }
        voiceEngine.speak(
            text = text,
            gender = gender,
            speed = speed,
            volume = volume,
            preferredVoiceName = resolvedVoice,
            lang = s.language,
            useAlarmStream = false,
        )
    }

    fun stopVoicePreview() {
        voiceEngine.stop()
    }

    fun refreshVoiceEngines() {
        voiceEngine.refreshVoices()
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { settingsStore.setLanguage(language) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsStore.setThemeMode(mode) }
    }

    fun setDefaultVoiceGender(gender: VoiceGender) {
        viewModelScope.launch { settingsStore.setDefaultVoiceGender(gender) }
    }

    fun setDefaultVoiceStyle(style: VoiceStyle) {
        viewModelScope.launch { settingsStore.setDefaultVoiceStyle(style) }
    }

    fun setDefaultVoiceSpeed(speed: Float) {
        viewModelScope.launch { settingsStore.setDefaultVoiceSpeed(speed) }
    }

    fun setDefaultVoiceVolume(volume: Float) {
        viewModelScope.launch { settingsStore.setDefaultVoiceVolume(volume) }
    }

    fun setGreetingEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsStore.setGreetingEnabled(enabled) }
    }

    fun setRepeatVoiceEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsStore.setRepeatVoiceEnabled(enabled) }
    }

    fun setVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsStore.setVibrationEnabled(enabled) }
    }

    fun setPreferredMaleVoice(name: String) {
        viewModelScope.launch { settingsStore.setPreferredMaleVoice(name) }
    }

    fun setPreferredFemaleVoice(name: String) {
        viewModelScope.launch { settingsStore.setPreferredFemaleVoice(name) }
    }

    suspend fun exportBackupJson(): String = repository.exportBackupJson()

    fun importBackupJson(json: String) {
        viewModelScope.launch {
            try {
                val count = repository.importBackupJson(json)
                _toastMessage.tryEmit(
                    if (settings.value.language == AppLanguage.BN) {
                        "$count টি রিমাইন্ডার পুনরুদ্ধার হয়েছে"
                    } else {
                        "Restored $count reminders"
                    },
                )
            } catch (_: Exception) {
                _toastMessage.tryEmit(
                    if (settings.value.language == AppLanguage.BN) {
                        "ব্যাকআপ ফাইলটি পড়া যায়নি"
                    } else {
                        "Could not read backup file"
                    },
                )
            }
        }
    }

    fun deleteAllData() {
        viewModelScope.launch {
            repository.deleteAllData()
            _toastMessage.tryEmit(
                if (settings.value.language == AppLanguage.BN) "সব তথ্য মুছে ফেলা হয়েছে" else "All data deleted",
            )
        }
    }
}
